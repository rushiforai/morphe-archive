package app.bettercord.ai;

import android.content.Context;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.common.internal.CommonComponentRegistrar;
import com.google.mlkit.common.sdkinternal.MlKitContext;
import com.google.mlkit.genai.common.DownloadCallback;
import com.google.mlkit.genai.common.FeatureStatus;
import com.google.mlkit.genai.common.GenAiException;
import com.google.mlkit.genai.prompt.Candidate;
import com.google.mlkit.genai.prompt.CountTokensResponse;
import com.google.mlkit.genai.prompt.GenerateContentRequest;
import com.google.mlkit.genai.prompt.GenerateContentResponse;
import com.google.mlkit.genai.prompt.Generation;
import com.google.mlkit.genai.prompt.GenerationConfig;
import com.google.mlkit.genai.prompt.GenerativeModel;
import com.google.mlkit.genai.prompt.ModelConfig;
import com.google.mlkit.genai.prompt.ModelPreference;
import com.google.mlkit.genai.prompt.ModelReleaseStage;
import com.google.mlkit.genai.prompt.SystemInstruction;
import com.google.mlkit.genai.prompt.TextPart;
import com.google.mlkit.genai.prompt.java.GenerativeModelFutures;

import org.json.JSONObject;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.TimeUnit;

/**
 * Self-contained on-device Gemini Nano bridge (ML Kit GenAI Prompt API via Android AICore).
 * Bootstraps MlKitContext explicitly because Morphe removes extension ContentProviders.
 */
public final class GeminiNanoBridge {
    private static final Object CLIENT_LOCK = new Object();
    private static final Object DOWNLOAD_LOCK = new Object();
    private static final Object GENERATE_LOCK = new Object();
    private static final long STATUS_TIMEOUT_SEC = 10L;
    private static final long META_TIMEOUT_SEC = 2L;
    private static final long GENERATE_TIMEOUT_SEC = 60L;

    private static final AtomicInteger clientGeneration = new AtomicInteger(0);
    private static boolean mlKitInitialized;
    private static volatile GenerativeModel model;
    private static volatile GenerativeModelFutures modelFutures;
    private static volatile boolean downloading;
    private static volatile boolean warmedUp;
    private static volatile int downloadPercent = -1;
    private static volatile int cachedTokenLimit = -1;
    private static volatile int cachedSystemPromptSupport = -1; // -1 unknown, 0 no, 1 yes
    private static volatile long lastSysPromptProbeMs = 0L;
    private static volatile String cachedBaseModel = "Gemini Nano";
    private static volatile String lastError = "";
    private static volatile String lastStatus = "unknown";

    private static void resetClientIfDead(Throwable t) {
        if (t == null) return;
        String msg = String.valueOf(formatThrowable(t)).toLowerCase(java.util.Locale.US);
        if (msg.contains("dead") || msg.contains("binder") || msg.contains("disconnected") || msg.contains("closed")) {
            close();
        }
    }

    private GeminiNanoBridge() {
    }

    private static GenerativeModelFutures ensureClient(Context context) {
        GenerativeModelFutures existing = modelFutures;
        if (existing != null) {
            return existing;
        }
        if (context == null) {
            return null;
        }
        synchronized (CLIENT_LOCK) {
            if (modelFutures != null) {
                return modelFutures;
            }
            Context appCtx = context.getApplicationContext();
            if (appCtx == null) {
                appCtx = context;
            }
            if (!mlKitInitialized) {
                MlKitContext.initializeIfNeeded(appCtx, Collections.singletonList(new CommonComponentRegistrar()));
                mlKitInitialized = true;
            }
            if (modelFutures == null) {
                model = Generation.INSTANCE.getClient();
                modelFutures = GenerativeModelFutures.from(model);
                try {
                    Integer status = awaitFuture(modelFutures.checkStatus(), STATUS_TIMEOUT_SEC);
                    if (status != null && status == FeatureStatus.UNAVAILABLE) {
                        ModelConfig.Builder modelConfigBuilder = new ModelConfig.Builder();
                        modelConfigBuilder.setReleaseStage(ModelReleaseStage.PREVIEW);
                        modelConfigBuilder.setPreference(ModelPreference.FAST);
                        ModelConfig previewConfig = modelConfigBuilder.build();
                        GenerationConfig.Builder generationConfigBuilder = new GenerationConfig.Builder();
                        generationConfigBuilder.setModelConfig(previewConfig);
                        GenerationConfig generationConfig = generationConfigBuilder.build();
                        GenerativeModel previewModel = Generation.INSTANCE.getClient(generationConfig);
                        model = previewModel;
                        modelFutures = GenerativeModelFutures.from(previewModel);
                    }
                } catch (Exception ignored) {
                    // Keep the stable client when availability probing fails.
                }
            }
            return modelFutures;
        }
    }

    private static <T> T awaitFuture(ListenableFuture<T> future, long timeoutSec) throws Exception {
        try {
            return future.get(timeoutSec, TimeUnit.SECONDS);
        } catch (InterruptedException ie) {
            try { future.cancel(true); } catch (Throwable ignored) { }
            Thread.currentThread().interrupt();
            throw ie;
        } catch (Throwable t) {
            try { future.cancel(true); } catch (Throwable ignored) { }
            throw t;
        }
    }

    private static void probeReadyMetadata(GenerativeModelFutures futures) {
        if (futures == null) return;
        try {
            String name = awaitFuture(futures.getBaseModelName(), META_TIMEOUT_SEC);
            if (name != null && !name.trim().isEmpty()) {
                cachedBaseModel = name.trim();
            }
        } catch (Throwable ignored) { }
        try {
            Integer lim = awaitFuture(futures.getTokenLimit(), META_TIMEOUT_SEC);
            if (lim != null && lim > 0) {
                cachedTokenLimit = lim;
            }
        } catch (Throwable ignored) { }
        if (!warmedUp) {
            warmedUp = true;
            try { futures.warmup(); } catch (Throwable ignored) { }
        }
        long nowMs = System.currentTimeMillis();
        if (cachedSystemPromptSupport <= 0 && (nowMs - lastSysPromptProbeMs) > 30000L) {
            lastSysPromptProbeMs = nowMs;
            try {
                Boolean sp = awaitFuture(futures.isSystemPromptAvailable(), META_TIMEOUT_SEC);
                cachedSystemPromptSupport = Boolean.TRUE.equals(sp) ? 1 : 0;
            } catch (Throwable ignored) {
                cachedSystemPromptSupport = 0;
            }
        }
    }

    public static String checkStatusJson(Context context) {
        try {
            GenerativeModelFutures futures = ensureClient(context);
            if (futures == null) {
                return resultJson(false, "unavailable", -1, "ML Kit client null");
            }
            Integer raw = awaitFuture(futures.checkStatus(), STATUS_TIMEOUT_SEC);
            int status = raw != null ? raw : FeatureStatus.UNAVAILABLE;
            if (status == FeatureStatus.AVAILABLE) {
                downloading = false;
                downloadPercent = 100;
                lastError = "";
                lastStatus = "available";
                probeReadyMetadata(futures);
                return resultJson(true, "available", status, "");
            }
            if (status == FeatureStatus.DOWNLOADABLE) {
                downloading = false;
                if (downloadPercent == 100) downloadPercent = -1;
                lastError = "";
                lastStatus = "downloadable";
                return resultJson(false, "downloadable", status, "");
            }
            if (status == FeatureStatus.DOWNLOADING) {
                downloading = true;
                lastStatus = "downloading";
                return resultJson(false, "downloading", status, "");
            }
            downloading = false;
            lastStatus = "unavailable";
            return resultJson(false, "unavailable", status, lastError != null ? lastError : "");
        } catch (Throwable t) {
            downloading = false;
            int code = extractErrorCode(t);
            String msg = formatThrowable(t);
            resetClientIfDead(t);
            lastError = msg;
            lastStatus = "unavailable";
            return resultJson(false, "unavailable", code, msg);
        }
    }

    public static String startDownloadJson(Context context) {
        synchronized (DOWNLOAD_LOCK) {
            if (downloading) {
                return resultJson(false, "downloading", FeatureStatus.DOWNLOADING, "");
            }
            try {
                final GenerativeModelFutures futures = ensureClient(context);
                if (futures == null) {
                    return resultJson(false, "unavailable", -1, "ML Kit client null");
                }
                Integer raw = awaitFuture(futures.checkStatus(), STATUS_TIMEOUT_SEC);
                int cur = raw != null ? raw : FeatureStatus.UNAVAILABLE;
                if (cur == FeatureStatus.AVAILABLE) {
                    downloading = false;
                    downloadPercent = 100;
                    lastStatus = "available";
                    probeReadyMetadata(futures);
                    return resultJson(true, "available", cur, "");
                }
                if (cur == FeatureStatus.DOWNLOADING) {
                    downloading = true;
                    lastStatus = "downloading";
                    return resultJson(false, "downloading", FeatureStatus.DOWNLOADING, "");
                }
                if (cur != FeatureStatus.DOWNLOADABLE) {
                    lastStatus = "unavailable";
                    return resultJson(false, "unavailable", cur, "Device AICore reports status=" + cur);
                }
                final int gen = clientGeneration.get();
                downloading = true;
                downloadPercent = 0;
                lastError = "";
                lastStatus = "downloading";
                final long[] totalBytes = new long[]{0L};
                futures.download(new DownloadCallback() {
                    @Override
                    public void onDownloadStarted(long bytesToDownload) {
                        if (clientGeneration.get() != gen) return;
                        totalBytes[0] = bytesToDownload;
                        downloadPercent = 0;
                    }

                    @Override
                    public void onDownloadProgress(long totalBytesDownloaded) {
                        if (clientGeneration.get() != gen) return;
                        if (totalBytes[0] > 0L) {
                            int pct = (int) Math.min(99L, (totalBytesDownloaded * 100L) / totalBytes[0]);
                            downloadPercent = pct;
                        }
                    }

                    @Override
                    public void onDownloadCompleted() {
                        if (clientGeneration.get() != gen) return;
                        downloading = false;
                        downloadPercent = 100;
                        lastError = "";
                        lastStatus = "available";
                        probeReadyMetadata(futures);
                    }

                    @Override
                    public void onDownloadFailed(GenAiException e) {
                        if (clientGeneration.get() != gen) return;
                        downloading = false;
                        downloadPercent = -1;
                        lastError = formatThrowable(e);
                        lastStatus = "unavailable";
                    }
                });
                return resultJson(false, "downloading", FeatureStatus.DOWNLOADING, "");
            } catch (Throwable t) {
                downloading = false;
                downloadPercent = -1;
                lastError = formatThrowable(t);
                lastStatus = "unavailable";
                return resultJson(false, "unavailable", extractErrorCode(t), lastError);
            }
        }
    }

    private static int clampHighBoundary(String s, int idx) {
        if (idx > 0 && idx < s.length() && Character.isLowSurrogate(s.charAt(idx))) {
            return idx - 1;
        }
        return idx;
    }

    private static int clampLowBoundary(String s, int idx) {
        if (idx > 0 && idx < s.length() && Character.isLowSurrogate(s.charAt(idx))) {
            return idx + 1;
        }
        return idx;
    }

    private static String fitPromptToBudget(GenerativeModelFutures futures, String prompt, float temp) {
        int limit = cachedTokenLimit;
        if (limit <= 0) {
            try {
                Integer lim = awaitFuture(futures.getTokenLimit(), META_TIMEOUT_SEC);
                if (lim != null && lim > 0) {
                    limit = lim;
                    cachedTokenLimit = lim;
                }
            } catch (Throwable ignored) { }
        }
        if (limit <= 128) {
            return prompt;
        }
        int safeTokens = Math.max(128, limit - 96);
        String candidate = prompt;
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                GenerateContentRequest.Builder b = GenerateContentRequest.Companion.builder(new TextPart(candidate));
                b.setTemperature(temp);
                CountTokensResponse cnt = awaitFuture(futures.countTokens(b.build()), META_TIMEOUT_SEC);
                int total = cnt != null ? cnt.getTotalTokens() : 0;
                if (total <= safeTokens || total <= 0) {
                    return candidate;
                }
                int targetLen = (int) ((candidate.length() * (long) safeTokens * 9L) / (total * 10L));
                if (targetLen <= 12) {
                    targetLen = Math.min(candidate.length() - 1, Math.max(16, safeTokens * 2));
                }
                int markerLen = 5;
                if (targetLen + markerLen >= candidate.length()) {
                    return candidate;
                }
                int budget = targetLen - markerLen;
                int headLen = clampHighBoundary(candidate, Math.min(budget / 3, Math.min(candidate.length() / 3, 500)));
                int tailLen = Math.max(0, budget - headLen);
                int tailStart = clampLowBoundary(candidate, candidate.length() - tailLen);
                if (tailStart <= headLen) {
                    int end = clampHighBoundary(candidate, Math.max(1, targetLen));
                    candidate = candidate.substring(0, end);
                } else {
                    String next = candidate.substring(0, headLen) + "\n...\n" + candidate.substring(tailStart);
                    if (next.length() >= candidate.length()) {
                        return candidate;
                    }
                    candidate = next;
                }
            } catch (Throwable ignored) {
                return candidate;
            }
        }
        return candidate;
    }

    public static String generateJson(Context context, String prompt, float temperature) {
        return generateJson(context, prompt, "", temperature, 0);
    }

    public static String generateJson(Context context, String prompt, String systemPrompt, float temperature, int maxOutputTokens) {
        if (prompt == null || prompt.trim().isEmpty()) {
            return genError("Prompt is empty", -1);
        }
        synchronized (GENERATE_LOCK) {
            ListenableFuture<GenerateContentResponse> future = null;
            int gen = clientGeneration.get();
            try {
                GenerativeModelFutures futures = ensureClient(context);
                if (futures == null) {
                    return genError("ML Kit client null", -1);
                }
                Integer raw = awaitFuture(futures.checkStatus(), STATUS_TIMEOUT_SEC);
                if (raw == null || raw != FeatureStatus.AVAILABLE) {
                    return genError("Gemini Nano not ready (status=" + raw + ")", raw != null ? raw : -1);
                }
                // GenerateContentRequest.Builder strictly requires temperature in [0.0f, 1.0f].
                float temp = (!Float.isNaN(temperature) && temperature >= 0.0f) ? Math.min(1.0f, temperature) : 0.25f;
                int clampedMaxOut = maxOutputTokens > 0 ? Math.max(32, Math.min(512, maxOutputTokens)) : 0;
                String cleanSys = systemPrompt != null ? systemPrompt.trim() : "";
                boolean useSysInst = !cleanSys.isEmpty() && cachedSystemPromptSupport == 1;
                String combined = (!useSysInst && !cleanSys.isEmpty()) ? (cleanSys + "\n\n" + prompt) : prompt;
                String fittedPrompt = fitPromptToBudget(futures, combined, temp);

                GenerateContentRequest.Builder builder = useSysInst
                        ? GenerateContentRequest.Companion.builder(new SystemInstruction(cleanSys), new TextPart(fittedPrompt))
                        : GenerateContentRequest.Companion.builder(new TextPart(fittedPrompt));
                builder.setTemperature(temp);
                if (clampedMaxOut > 0) {
                    builder.setMaxOutputTokens(clampedMaxOut);
                }

                GenerateContentResponse resp;
                try {
                    future = futures.generateContent(builder.build());
                    resp = awaitFuture(future, GENERATE_TIMEOUT_SEC);
                } catch (Throwable firstErr) {
                    if (firstErr instanceof InterruptedException) throw firstErr;
                    if (future != null) {
                        try { future.cancel(true); } catch (Throwable ignored) { }
                    }
                    // Fallback to plain String prompt API if SystemInstruction or optional parameters are unsupported on this AICore build.
                    String plainCombined = !cleanSys.isEmpty() ? (cleanSys + "\n\n" + prompt) : prompt;
                    String plainFitted = fitPromptToBudget(futures, plainCombined, 0.25f);
                    future = futures.generateContent(plainFitted);
                    resp = awaitFuture(future, GENERATE_TIMEOUT_SEC);
                }
                if (clientGeneration.get() != gen) {
                    return genError("Gemini Nano client reset during generation", -2);
                }
                String text = extractText(resp);
                if (text.isEmpty()) {
                    return genError("Gemini Nano returned an empty response", -2);
                }
                lastError = "";
                JSONObject out = new JSONObject();
                out.put("ok", true);
                out.put("text", text);
                out.put("model", cachedBaseModel != null && !cachedBaseModel.isEmpty() ? cachedBaseModel : "Gemini Nano");
                return out.toString();
            } catch (Throwable t) {
                if (future != null) {
                    try { future.cancel(true); } catch (Throwable ignored) { }
                }
                String errMsg = formatThrowable(t);
                resetClientIfDead(t);
                lastError = errMsg;
                return genError(errMsg, extractErrorCode(t));
            }
        }
    }

    public static void close() {
        synchronized (CLIENT_LOCK) {
            clientGeneration.incrementAndGet();
            downloading = false;
            warmedUp = false;
            downloadPercent = -1;
            cachedTokenLimit = -1;
            cachedSystemPromptSupport = -1;
            lastSysPromptProbeMs = 0L;
            cachedBaseModel = "Gemini Nano";
            lastStatus = "unknown";
            lastError = "";
            modelFutures = null;
            GenerativeModel cur = model;
            model = null;
            if (cur != null) {
                try { cur.close(); } catch (Throwable ignored) { }
            }
        }
    }

    private static String extractText(GenerateContentResponse response) {
        if (response == null) return "";
        List<Candidate> candidates = response.getCandidates();
        if (candidates == null || candidates.isEmpty()) return "";
        Candidate first = candidates.get(0);
        if (first == null) return "";
        String t = first.getText();
        return t != null ? t.trim() : "";
    }

    private static int extractErrorCode(Throwable t) {
        Throwable cur = t;
        for (int depth = 0; cur != null && depth < 20; depth++) {
            if (cur instanceof GenAiException) {
                return ((GenAiException) cur).getErrorCode();
            }
            cur = cur.getCause();
        }
        return -1;
    }

    private static String formatThrowable(Throwable t) {
        if (t == null) return "Unknown error";
        Throwable cur = t;
        String fallback = null;
        for (int depth = 0; cur != null && depth < 20; depth++) {
            String m = cur.getMessage();
            if (m != null && !m.isEmpty()) fallback = m;
            if (cur.getCause() == null) break;
            cur = cur.getCause();
        }
        String msg = cur.getMessage();
        if (msg != null && !msg.isEmpty()) return msg;
        return fallback != null ? fallback : cur.getClass().getSimpleName();
    }

    private static String resultJson(boolean available, String status, int code, String error) {
        try {
            JSONObject obj = new JSONObject();
            obj.put("ok", true);
            obj.put("available", available);
            obj.put("status", status);
            obj.put("code", code);
            obj.put("downloading", downloading);
            obj.put("progress", downloadPercent);
            obj.put("tokenLimit", cachedTokenLimit);
            obj.put("systemPrompt", cachedSystemPromptSupport == 1);
            obj.put("baseModel", cachedBaseModel != null ? cachedBaseModel : "Gemini Nano");
            obj.put("model", cachedBaseModel != null && !cachedBaseModel.isEmpty() ? cachedBaseModel : "Gemini Nano");
            if (error != null && !error.isEmpty()) obj.put("error", error);
            else if (lastError != null && !lastError.isEmpty() && !available) obj.put("error", lastError);
            return obj.toString();
        } catch (Throwable t) {
            return "{\"ok\":false,\"available\":false,\"status\":\"unavailable\"}";
        }
    }

    private static String genError(String error, int code) {
        try {
            JSONObject obj = new JSONObject();
            obj.put("ok", false);
            obj.put("error", error != null ? error : "Gemini Nano error");
            obj.put("code", code);
            return obj.toString();
        } catch (Throwable t) {
            return "{\"ok\":false,\"error\":\"Gemini Nano error\"}";
        }
    }
}
