/*
 * Rambler Bangla - Unlimited Google Translate chunking runtime for Gboard.
 * Ported and adapted from PixelBoard (Akshay Kadam, @Akshayykadam, GPL-3.0).
 */
package dev.abotmaker.ramblerenhancements;

import android.os.Handler;
import android.os.Looper;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Splits oversized Google Translate queries into URL-safe chunks and stitches translated responses
 * back together before invoking Gboard's callback on the main thread (minSdk 26+).
 */
public final class GboardTranslateRuntime {
    public static final int MAX_CHUNK_ENCODED_BYTES = 1400;
    private static final int FAST_ASCII_SKIP_LENGTH = MAX_CHUNK_ENCODED_BYTES / 9;
    private static final int STATUS_SUCCESS = 0, STATUS_ERROR = 1;
    private static final String SENTENCE_ENDS = ".!?\u0964\u0965\u061b\u061f";
    private static final String CJK_SENTENCE_ENDS = "\u3002\uff01\uff1f";

    private static final AtomicLong ACTIVE_GENERATION = new AtomicLong(0L);
    private static final ConcurrentHashMap<String, ResolvedHandles> HANDLE_CACHE =
            new ConcurrentHashMap<>();
    private static volatile Future<?> inFlightChunkFuture;

    private static final class MainHandlerHolder {
        static final Handler INSTANCE = new Handler(Looper.getMainLooper());
    }

    private static final class ExecutorHolder {
        static final ExecutorService INSTANCE = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "Rambler-TranslateChunk");
            thread.setDaemon(true);
            return thread;
        });
    }

    private GboardTranslateRuntime() {}

    /** Entry point injected at start of Gboard's {@code ThrottledTranslator} execute method. */
    public static boolean translateIfNeeded(
            Object translator, Object request, Object callback, String metadataSpec) {
        if (!RamblerDynamicConfig.FEATURE_UNLIMITED_TRANSLATE
                || !RamblerFlagRuntime.isUnlimitedTranslateEnabled()
                || translator == null || request == null || callback == null || metadataSpec == null) {
            return false;
        }
        try {
            ResolvedHandles handles = resolveHandles(
                    translator.getClass(), request.getClass(), callback.getClass(), metadataSpec);
            if (handles == null || !(handles.reqQueryField.get(request) instanceof String query)) {
                return false;
            }
            if (!needsChunking(query)) {
                // Cancel older oversized translation so it cannot overwrite short queries.
                ACTIVE_GENERATION.incrementAndGet();
                cancelInFlightChunk();
                return false;
            }
            long generation = ACTIVE_GENERATION.incrementAndGet();
            cancelInFlightChunk();

            List<Chunk> chunks = splitIntoChunks(query, MAX_CHUNK_ENCODED_BYTES);
            if (chunks.size() <= 1) return false;
            ExecutorHolder.INSTANCE.execute(
                    () -> executeChunked(translator, request, callback, handles, chunks, generation));
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void executeChunked(Object translator, Object originalRequest, Object callback,
            ResolvedHandles handles, List<Chunk> chunks, long generation) {
        try {
            StringBuilder combinedText = new StringBuilder();
            List<Object> detectedLanguages = null;

            for (Chunk chunk : chunks) {
                if (generation != ACTIVE_GENERATION.get()) return;
                Object chunkRequest = cloneRequestWithQuery(originalRequest, handles, chunk.text);
                Object futureObj = handles.translateFutureMethod.invoke(translator, chunkRequest);
                if (!(futureObj instanceof Future<?> chunkFuture)) {
                    dispatchResult(callback, handles, handles.resultConstructor.newInstance(STATUS_ERROR), generation);
                    return;
                }
                inFlightChunkFuture = chunkFuture;
                Object chunkResult;
                try {
                    chunkResult = chunkFuture.get();
                } finally {
                    if (inFlightChunkFuture == chunkFuture) inFlightChunkFuture = null;
                }
                if (generation != ACTIVE_GENERATION.get()) return;
                if (chunkResult == null) {
                    dispatchResult(callback, handles, handles.resultConstructor.newInstance(STATUS_ERROR), generation);
                    return;
                }
                if (handles.resultStatusField.getInt(chunkResult) != STATUS_SUCCESS) {
                    dispatchResult(callback, handles, chunkResult, generation);
                    return;
                }
                Object translatedObj = handles.resultTextField.get(chunkResult);
                if (translatedObj != null) combinedText.append(translatedObj);
                combinedText.append(chunk.trailingSeparator);

                if (detectedLanguages == null
                        && handles.resultLangsField.get(chunkResult) instanceof List<?> langs
                        && !langs.isEmpty()) {
                    detectedLanguages = new ArrayList<>(langs);
                }
            }

            if (generation != ACTIVE_GENERATION.get()) return;
            Object finalResult = handles.resultConstructor.newInstance(STATUS_SUCCESS);
            handles.resultStatusField.setInt(finalResult, STATUS_SUCCESS);
            handles.resultTextField.set(finalResult, combinedText.toString());
            if (detectedLanguages != null
                    && handles.resultLangsField.get(finalResult) instanceof List<?> targetLangs) {
                @SuppressWarnings("unchecked")
                List<Object> mutableLangs = (List<Object>) targetLangs;
                mutableLangs.clear();
                mutableLangs.addAll(detectedLanguages);
            }
            dispatchResult(callback, handles, finalResult, generation);
        } catch (CancellationException | InterruptedException ex) {
            if (ex instanceof InterruptedException) Thread.currentThread().interrupt();
        } catch (Throwable ignored) {
            if (generation == ACTIVE_GENERATION.get()) {
                try {
                    dispatchResult(callback, handles,
                            handles.resultConstructor.newInstance(STATUS_ERROR), generation);
                } catch (Throwable ignoredSecondary) {}
            }
        }
    }

    private static void dispatchResult(
            Object callback, ResolvedHandles handles, Object result, long generation) {
        MainHandlerHolder.INSTANCE.post(() -> {
            if (generation != ACTIVE_GENERATION.get()) return;
            try { handles.callbackMethod.invoke(callback, result); } catch (Throwable ignored) {}
        });
    }

    private static Object cloneRequestWithQuery(
            Object originalRequest, ResolvedHandles handles, String chunkQuery) throws Exception {
        Object clone = handles.requestConstructor.newInstance(handles.builderConstructor.newInstance());
        for (Field field : handles.requestFields) {
            field.set(clone, field.equals(handles.reqQueryField) ? chunkQuery : field.get(originalRequest));
        }
        return clone;
    }

    private static void cancelInFlightChunk() {
        Future<?> future = inFlightChunkFuture;
        if (future != null && !future.isDone()) future.cancel(true);
    }

    public static boolean needsChunking(String query) {
        return query != null && query.length() > FAST_ASCII_SKIP_LENGTH
                && estimateEncodedBytes(query) > MAX_CHUNK_ENCODED_BYTES;
    }

    public static int estimateEncodedBytes(String text) {
        if (text == null || text.isEmpty()) return 0;
        int total = 0;
        for (int i = 0, len = text.length(); i < len; i++) total += charEncodedBytes(text.charAt(i));
        return total;
    }

    private static int charEncodedBytes(char ch) {
        if ((ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z') || (ch >= '0' && ch <= '9')
                || ch == '-' || ch == '_' || ch == '.' || ch == '~') {
            return 1;
        }
        if (ch <= 0x7F) return 3;
        if (ch <= 0x7FF || Character.isHighSurrogate(ch) || Character.isLowSurrogate(ch)) return 6;
        return 9;
    }

    /** Splits {@code text} into URL-encoded-byte-bounded chunks preserving boundaries &amp; surrogates. */
    public static List<Chunk> splitIntoChunks(String text, int maxEncodedBytes) {
        List<Chunk> chunks = new ArrayList<>();
        if (text == null || text.isEmpty()) return chunks;
        if (maxEncodedBytes <= 0) throw new IllegalArgumentException("maxEncodedBytes must be > 0");
        int length = text.length(), start = 0;

        while (start < length) {
            int encoded = 0, end = start;
            while (end < length) {
                char c = text.charAt(end);
                boolean pair = Character.isHighSurrogate(c) && end + 1 < length
                        && Character.isLowSurrogate(text.charAt(end + 1));
                int charBytes = charEncodedBytes(c) + (pair ? charEncodedBytes(text.charAt(end + 1)) : 0);
                if (encoded + charBytes > maxEncodedBytes && end > start) break;
                encoded += charBytes;
                end += pair ? 2 : 1;
            }
            if (end >= length) {
                chunks.add(new Chunk(text.substring(start, length), ""));
                break;
            }
            int splitPoint = chooseSplitPoint(text, start, end);
            int contentEnd = splitPoint;
            while (contentEnd > start && Character.isWhitespace(text.charAt(contentEnd - 1))) {
                contentEnd--;
            }
            if (contentEnd == start) {
                chunks.add(new Chunk(text.substring(start, splitPoint), ""));
            } else {
                chunks.add(new Chunk(
                        text.substring(start, contentEnd), text.substring(contentEnd, splitPoint)));
            }
            start = splitPoint;
        }
        return chunks;
    }

    private static int chooseSplitPoint(String text, int start, int maxEnd) {
        int minPreferred = start + (maxEnd - start) / 2;
        for (int i = maxEnd; i > minPreferred; i--) {
            if (text.charAt(i - 1) == '\n') return i;
        }
        for (int i = maxEnd; i > minPreferred; i--) {
            char c = text.charAt(i - 1);
            if ((Character.isWhitespace(c) && i - 2 >= start
                    && SENTENCE_ENDS.indexOf(text.charAt(i - 2)) >= 0)
                    || CJK_SENTENCE_ENDS.indexOf(c) >= 0) {
                return i;
            }
        }
        for (int i = maxEnd; i > minPreferred; i--) {
            if (Character.isWhitespace(text.charAt(i - 1))) return i;
        }
        return (maxEnd > start + 1 && Character.isHighSurrogate(text.charAt(maxEnd - 1)))
                ? maxEnd - 1 : maxEnd;
    }

    private static ResolvedHandles resolveHandles(
            Class<?> translatorClass, Class<?> requestClass, Class<?> callbackClass, String metadataSpec) {
        String cacheKey = translatorClass.getName() + "|" + callbackClass.getName() + "|" + metadataSpec;
        ResolvedHandles cached = HANDLE_CACHE.get(cacheKey);
        if (cached != null) return cached;
        // Format: futureMethod|reqQueryField|builderBinaryName|callbackMethod|resultBinaryName|statusField|textField|langsField
        String[] parts = metadataSpec.split("\\|");
        if (parts.length != 8) return null;
        try {
            ResolvedHandles resolved = new ResolvedHandles(translatorClass, requestClass, callbackClass, parts);
            HANDLE_CACHE.putIfAbsent(cacheKey, resolved);
            return resolved;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Method resolveMethod(Class<?> startClass, String name, Class<?> paramType)
            throws NoSuchMethodException {
        for (Class<?> c = startClass; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, paramType);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {}
        }
        Method m = startClass.getMethod(name, paramType);
        m.setAccessible(true);
        return m;
    }

    private static Field declaredField(Class<?> cls, String name) throws NoSuchFieldException {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    private static Constructor<?> declaredCtor(Class<?> cls, Class<?>... params)
            throws NoSuchMethodException {
        Constructor<?> c = cls.getDeclaredConstructor(params);
        c.setAccessible(true);
        return c;
    }

    public static final class Chunk {
        public final String text, trailingSeparator;

        public Chunk(String text, String trailingSeparator) {
            this.text = text;
            this.trailingSeparator = trailingSeparator;
        }
    }

    private static final class ResolvedHandles {
        final Method translateFutureMethod, callbackMethod;
        final Field reqQueryField, resultStatusField, resultTextField, resultLangsField;
        final Field[] requestFields;
        final Constructor<?> builderConstructor, requestConstructor, resultConstructor;

        ResolvedHandles(Class<?> translatorClass, Class<?> requestClass,
                Class<?> callbackClass, String[] parts) throws Throwable {
            ClassLoader loader = translatorClass.getClassLoader();
            Class<?> builderClass = Class.forName(parts[2], false, loader);
            Class<?> resultClass = Class.forName(parts[4], false, loader);

            this.translateFutureMethod = resolveMethod(translatorClass, parts[0], requestClass);
            this.reqQueryField = declaredField(requestClass, parts[1]);
            List<Field> instanceFields = new ArrayList<>();
            for (Field f : requestClass.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers())) {
                    f.setAccessible(true);
                    instanceFields.add(f);
                }
            }
            this.requestFields = instanceFields.toArray(new Field[0]);
            this.builderConstructor = declaredCtor(builderClass);
            this.requestConstructor = declaredCtor(requestClass, builderClass);
            this.callbackMethod = resolveMethod(callbackClass, parts[3], resultClass);
            this.resultConstructor = declaredCtor(resultClass, int.class);
            this.resultStatusField = declaredField(resultClass, parts[5]);
            this.resultTextField = declaredField(resultClass, parts[6]);
            this.resultLangsField = declaredField(resultClass, parts[7]);
        }
    }
}
