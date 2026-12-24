package dev.arch.gboardairewrite;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.inputmethod.EditorInfo;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Invokes Gboard's native Google AI Rewrite backend ({@code GenAiGrpcClient} / {@code oso})
 * headlessly using Gboard's own authentication, gRPC transport, and response parser.
 */
public final class NativeRewriteBridge {
    private static final String TAG = "GboardAiRewrite";
    private static final long REQUEST_TIMEOUT_SECONDS = 20L;

    public interface RewriteCallback {
        void onSuccess(String rewrittenText);

        void onError(String message);

        void onCancelled();
    }

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final ExecutorService EXECUTOR = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "gboard-one-tap-rewrite");
        t.setDaemon(true);
        return t;
    });

    private static final AtomicReference<Future<?>> IN_FLIGHT_FUTURE = new AtomicReference<>(null);
    private static volatile Handles cachedHandles;
    private static volatile Object cachedGrpcClient;
    private static volatile String lastRunSummary = "No rewrites run in this session yet";

    public static void recordRunStatus(String engineLabel, long elapsedMs, String note) {
        String label = engineLabel == null ? "Unknown" : engineLabel;
        String detail = note == null ? "" : note.trim();
        lastRunSummary = elapsedMs > 0
                ? label + " (" + elapsedMs + " ms)" + (detail.isEmpty() ? "" : " - " + detail)
                : label + (detail.isEmpty() ? "" : " - " + detail);
    }

    public static String readLastRunSummary() {
        return lastRunSummary;
    }

    private NativeRewriteBridge() {
    }

    public static void cancelInFlight() {
        RamblerS3RewriteClient.cancelInFlight();
        Future<?> future = IN_FLIGHT_FUTURE.getAndSet(null);
        if (future != null && !future.isDone()) {
            try {
                future.cancel(true);
            } catch (Throwable ignored) {
                // Ignore cancellation race.
            }
        }
    }

    public static void executeRewrite(
            Context context,
            AiRewriteSessionManager.TextSnapshot snapshot,
            String instruction,
            RewriteCallback callback) {
        if (context == null || snapshot == null || callback == null) {
            return;
        }
        cancelInFlight();

        final Context appContext = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        final String backend = PromptConfigStore.readRewriteBackend(appContext);
        final String style = PromptConfigStore.readRewriteStyle(appContext);
        final String instrPreview = instruction == null ? "" : instruction.trim();
        Log.i(TAG, "Executing AI Rewrite: backend=" + backend
                + " style=" + style
                + " instrLen=" + instrPreview.length()
                + " instr=" + (instrPreview.length() > 64
                        ? instrPreview.substring(0, 64) + "..."
                        : instrPreview));

        if (PromptConfigStore.BACKEND_RAMBLER_TTS.equals(backend)) {
            boolean started = RamblerS3RewriteClient.executeRewrite(
                    appContext,
                    snapshot,
                    instruction,
                    callback,
                    () -> executeWritingToolsRewrite(
                            appContext, snapshot, instruction, style, callback));
            if (started) {
                return;
            }
            Log.w(TAG, "Rambler S3 unavailable; falling back to Google Writing Tools");
        }

        executeWritingToolsRewrite(appContext, snapshot, instruction, style, callback);
    }

    private static void executeWritingToolsRewrite(
            Context appContext,
            AiRewriteSessionManager.TextSnapshot snapshot,
            String instruction,
            String style,
            RewriteCallback callback) {
        final String formattedPrompt = PromptBuilder.buildRewritePrompt(
                snapshot.fullText, instruction, style);

        EXECUTOR.execute(() -> {
            final long wtStart = SystemClock.elapsedRealtime();
            Future<?> rpcFuture = null;
            try {
                ClassLoader loader = appContext.getClassLoader();
                Handles handles = resolveHandles(loader);
                Object client = getOrCreateClient(handles);
                Object message = handles.messageTextFactory.invoke(null, formattedPrompt);
                Object messageList = handles.listOfMethod.invoke(null, message);
                Object futureObj = handles.promptMethod.invoke(
                        client, appContext, messageList, snapshot.editorInfo, null);

                if (!(futureObj instanceof Future<?>)) {
                    postError(snapshot, callback, "AI Rewrite returned unexpected response type");
                    return;
                }
                rpcFuture = (Future<?>) futureObj;
                if (!AiRewriteSessionManager.isSnapshotStillValid(snapshot)) {
                    rpcFuture.cancel(true);
                    postCancelled(callback);
                    return;
                }
                IN_FLIGHT_FUTURE.set(rpcFuture);

                Object result = rpcFuture.get(REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS);
                IN_FLIGHT_FUTURE.compareAndSet(rpcFuture, null);

                if (!AiRewriteSessionManager.isSnapshotStillValid(snapshot)) {
                    postCancelled(callback);
                    return;
                }
                if (!(result instanceof List<?> responses) || responses.isEmpty()) {
                    postError(snapshot, callback, "Empty response from Google AI Rewrite");
                    return;
                }

                Object first = responses.get(0);
                if (first == null) {
                    postError(snapshot, callback, "Empty response from Google AI Rewrite");
                    return;
                }

                String statusName = readStatusName(handles, first);
                if (statusName != null && !"NO_ERROR".equals(statusName)) {
                    Log.w(TAG, "Google AI Rewrite returned non-OK status: " + statusName);
                    if ("CANCELLED".equals(statusName)) {
                        postCancelled(callback);
                    } else {
                        postError(snapshot, callback, formatStatusError(statusName));
                    }
                    return;
                }

                Object rawObj = handles.responseTextField.get(first);
                String rawText = rawObj instanceof String ? (String) rawObj : null;
                String[] nativeDrafts = invokeNativeParseDrafts(handles, rawText);
                String rewritten = PromptBuilder.extractRewrittenDraft(
                        rawText, nativeDrafts, instruction);

                if (rewritten == null || rewritten.trim().isEmpty()) {
                    Log.w(TAG, "Empty draft extracted; rawLen="
                            + (rawText == null ? -1 : rawText.length()));
                    postError(snapshot, callback, "Could not extract rewritten text");
                    return;
                }

                long wtMs = SystemClock.elapsedRealtime() - wtStart;
                recordRunStatus("Writing Tools", wtMs, "OK");
                postSuccess(snapshot, callback, rewritten);
            } catch (InterruptedException err) {
                Thread.currentThread().interrupt();
                postCancelled(callback);
            } catch (TimeoutException err) {
                if (rpcFuture != null) {
                    rpcFuture.cancel(true);
                }
                recordRunStatus("Writing Tools", SystemClock.elapsedRealtime() - wtStart, "Timed out");
                postError(snapshot, callback, "AI Rewrite timed out");
            } catch (Throwable err) {
                if (rpcFuture != null && rpcFuture.isCancelled()) {
                    postCancelled(callback);
                    return;
                }
                Log.w(TAG, "AI Rewrite failed", err);
                String msg = err.getCause() != null && err.getCause().getMessage() != null
                        ? err.getCause().getMessage()
                        : err.getMessage();
                recordRunStatus("Writing Tools", SystemClock.elapsedRealtime() - wtStart,
                        msg != null ? msg : "Error");
                postError(snapshot, callback,
                        msg != null && !msg.trim().isEmpty()
                                ? "AI Rewrite failed: " + msg
                                : "AI Rewrite failed");
            } finally {
                if (rpcFuture != null) {
                    IN_FLIGHT_FUTURE.compareAndSet(rpcFuture, null);
                }
            }
        });
    }

    static void postSuccess(
            AiRewriteSessionManager.TextSnapshot snapshot,
            RewriteCallback callback,
            String rewritten) {
        MAIN_HANDLER.post(() -> {
            if (!AiRewriteSessionManager.isSnapshotStillValid(snapshot)) {
                callback.onCancelled();
                return;
            }
            try {
                callback.onSuccess(rewritten);
            } finally {
                AiRewriteSessionManager.clearActiveRequest(snapshot.requestId);
            }
        });
    }

    static void postError(
            AiRewriteSessionManager.TextSnapshot snapshot,
            RewriteCallback callback,
            String message) {
        MAIN_HANDLER.post(() -> {
            AiRewriteSessionManager.clearActiveRequest(snapshot.requestId);
            callback.onError(message);
        });
    }

    static void postCancelled(RewriteCallback callback) {
        MAIN_HANDLER.post(callback::onCancelled);
    }

    private static String readStatusName(Handles handles, Object response) {
        try {
            Object status = handles.responseStatusField.get(response);
            return status instanceof Enum<?> e ? e.name() : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String formatStatusError(String statusName) {
        return switch (statusName) {
            case "TIMEOUT" -> "AI Rewrite timed out";
            case "NO_OR_EMPTY_RESPONSE" -> "No rewrite returned";
            case "FILTERED_BEFORE_REQUEST",
                 "FILTERED_OUT_BY_MODEL_SAFETY_RESPONSE",
                 "FILTERED_OUT_BY_POST_PROCESSOR" -> "Text filtered by Google AI safety check";
            case "SAME_WITH_REQUEST" -> "Text already looks good";
            default -> "AI Rewrite unavailable (" + statusName + ")";
        };
    }

    private static String[] invokeNativeParseDrafts(Handles handles, String rawText) {
        if (handles.nativeParseDraftsMethod == null || rawText == null) {
            return null;
        }
        try {
            Object parsed = handles.nativeParseDraftsMethod.invoke(null, rawText);
            return parsed instanceof String[] arr ? arr : null;
        } catch (Throwable err) {
            Log.w(TAG, "nativeParseResponseDrafts failed; using fallback extractor", err);
            return null;
        }
    }

    private static synchronized Object getOrCreateClient(Handles handles) throws Throwable {
        if (cachedGrpcClient != null && handles.grpcClientClass.isInstance(cachedGrpcClient)) {
            return cachedGrpcClient;
        }
        Object metrics = handles.metricsSingletonMethod.invoke(null);
        if (metrics == null) {
            throw new IllegalStateException("Gboard metrics singleton is null");
        }
        Object client = handles.grpcClientCtor.newInstance(metrics);
        cachedGrpcClient = client;
        return client;
    }

    private static synchronized Handles resolveHandles(ClassLoader loader) throws Throwable {
        if (cachedHandles != null && cachedHandles.loader == loader) {
            return cachedHandles;
        }
        Handles resolved = Handles.resolve(loader);
        cachedHandles = resolved;
        return resolved;
    }

    private static final class Handles {
        final ClassLoader loader;
        final Class<?> grpcClientClass;
        final Constructor<?> grpcClientCtor;
        final Method promptMethod;
        final Method metricsSingletonMethod;
        final Method messageTextFactory;
        final Method listOfMethod;
        final Field responseTextField;
        final Field responseStatusField;
        final Method nativeParseDraftsMethod;

        Handles(
                ClassLoader loader,
                Class<?> grpcClientClass,
                Constructor<?> grpcClientCtor,
                Method promptMethod,
                Method metricsSingletonMethod,
                Method messageTextFactory,
                Method listOfMethod,
                Field responseTextField,
                Field responseStatusField,
                Method nativeParseDraftsMethod) {
            this.loader = loader;
            this.grpcClientClass = grpcClientClass;
            this.grpcClientCtor = grpcClientCtor;
            this.promptMethod = promptMethod;
            this.metricsSingletonMethod = metricsSingletonMethod;
            this.messageTextFactory = messageTextFactory;
            this.listOfMethod = listOfMethod;
            this.responseTextField = responseTextField;
            this.responseStatusField = responseStatusField;
            this.nativeParseDraftsMethod = nativeParseDraftsMethod;
        }

        static Handles resolve(ClassLoader loader) throws Throwable {
            Class<?> grpcClientClass = Class.forName(
                    AiRewriteDynamicConfig.GENAI_GRPC_CLIENT_CLASS, false, loader);
            Class<?> metricsSingletonClass = Class.forName(
                    AiRewriteDynamicConfig.METRICS_SINGLETON_CLASS, false, loader);
            Method metricsSingletonMethod = metricsSingletonClass.getDeclaredMethod(
                    AiRewriteDynamicConfig.METRICS_SINGLETON_METHOD);
            metricsSingletonMethod.setAccessible(true);

            Class<?> metricsType = metricsSingletonMethod.getReturnType();
            Constructor<?> grpcClientCtor = grpcClientClass.getDeclaredConstructor(metricsType);
            grpcClientCtor.setAccessible(true);

            Class<?> listClass = Class.forName(
                    AiRewriteDynamicConfig.IMMUTABLE_LIST_CLASS, false, loader);
            Method listOfMethod = listClass.getMethod(
                    AiRewriteDynamicConfig.IMMUTABLE_LIST_OF_METHOD, Object.class);
            listOfMethod.setAccessible(true);

            Method promptMethod = findPromptMethod(
                    grpcClientClass, AiRewriteDynamicConfig.GENAI_CLIENT_PROMPT_METHOD, listClass);
            if (promptMethod == null) {
                throw new NoSuchMethodException("GenAiGrpcClient prompt method not found");
            }

            Class<?> messageClass = Class.forName(
                    AiRewriteDynamicConfig.GENAI_MESSAGE_CLASS, false, loader);
            Method messageTextFactory = messageClass.getDeclaredMethod(
                    AiRewriteDynamicConfig.GENAI_MESSAGE_TEXT_FACTORY, String.class);
            messageTextFactory.setAccessible(true);

            Class<?> responseClass = Class.forName(
                    AiRewriteDynamicConfig.RESPONSE_CLASS, false, loader);
            Field responseTextField = responseClass.getDeclaredField(
                    AiRewriteDynamicConfig.RESPONSE_TEXT_FIELD);
            responseTextField.setAccessible(true);
            Field responseStatusField = responseClass.getDeclaredField(
                    AiRewriteDynamicConfig.RESPONSE_STATUS_FIELD);
            responseStatusField.setAccessible(true);

            Method nativeParseDraftsMethod = null;
            try {
                Class<?> prompterClass = Class.forName(
                        AiRewriteDynamicConfig.NATIVE_PROMPTER_CLASS, true, loader);
                nativeParseDraftsMethod = prompterClass.getDeclaredMethod(
                        AiRewriteDynamicConfig.NATIVE_PARSE_DRAFTS_METHOD, String.class);
                nativeParseDraftsMethod.setAccessible(true);
            } catch (Throwable err) {
                Log.w(TAG, "Native draft parser unavailable; will use XML extractor", err);
            }

            return new Handles(
                    loader,
                    grpcClientClass,
                    grpcClientCtor,
                    promptMethod,
                    metricsSingletonMethod,
                    messageTextFactory,
                    listOfMethod,
                    responseTextField,
                    responseStatusField,
                    nativeParseDraftsMethod);
        }

        private static Method findPromptMethod(Class<?> cls, String name, Class<?> listClass) {
            for (Method m : cls.getDeclaredMethods()) {
                if (!m.getName().equals(name)) {
                    continue;
                }
                Class<?>[] p = m.getParameterTypes();
                if (p.length == 4
                        && p[0] == Context.class
                        && p[1].isAssignableFrom(listClass)
                        && p[2] == EditorInfo.class) {
                    m.setAccessible(true);
                    return m;
                }
            }
            return null;
        }
    }
}
