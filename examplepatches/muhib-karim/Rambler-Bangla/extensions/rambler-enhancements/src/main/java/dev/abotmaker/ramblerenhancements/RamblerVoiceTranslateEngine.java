/*
 * Universal Dictation Translation Engine (On-Device NMT Backend + Hard-Gated Cloud BYOK).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.view.inputmethod.EditorInfo;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Translates dictated text from source to target language. Enforces strict zero-network isolation
 * when Offline voice mode or {@link RamblerVoiceTranslateSettings#ENGINE_OFFLINE_ONNX} is active,
 * and fails closed on sensitive/incognito fields.
 */
public final class RamblerVoiceTranslateEngine {
    public static final String REASON_OK = "ok";
    public static final String REASON_SAME_LANGUAGE = "same_language";
    public static final String REASON_OFFLINE_PACK_MISSING = "offline_pack_missing";
    public static final String REASON_SENSITIVE_FIELD = "sensitive_or_incognito";
    public static final String REASON_CLOUD_BLOCKED_IN_OFFLINE_MODE = "cloud_blocked_offline_mode";
    public static final String REASON_EMPTY = "empty_text";
    public static final String REASON_BYOK_MISSING_KEY = "byok_missing_api_key";
    public static final String REASON_HTTP_ERROR = "http_error";
    public static final String REASON_LEAKAGE_REJECTED = "leakage_rejected";

    public interface OfflineTranslatorBackend {
        boolean isPairSupported(Context ctx, String sourceLang, String targetLang);
        String translate(Context ctx, String text, String sourceLang, String targetLang) throws Exception;
    }

    public static final class TranslationResult {
        public final boolean ok;
        public final String translatedText;
        public final String engineUsed;
        public final String reason;

        public TranslationResult(boolean ok, String translatedText, String engineUsed, String reason) {
            this.ok = ok;
            this.translatedText = translatedText == null ? "" : translatedText;
            this.engineUsed = engineUsed == null ? "" : engineUsed;
            this.reason = reason == null ? "" : reason;
        }
    }

    private static volatile OfflineTranslatorBackend offlineBackend;
    private static volatile RamblerByokCleanupEngine.HttpTransport httpTransportForTesting;

    private RamblerVoiceTranslateEngine() {}

    public static void setOfflineBackend(OfflineTranslatorBackend backend) {
        offlineBackend = backend;
    }

    public static OfflineTranslatorBackend getOfflineBackend() {
        OfflineTranslatorBackend override = offlineBackend;
        return override != null ? override : RamblerOfflineVoiceBackendClient.getInstance();
    }

    static void setHttpTransportForTesting(RamblerByokCleanupEngine.HttpTransport transport) {
        httpTransportForTesting = transport;
    }

    public static TranslationResult translateSync(
            Context ctx,
            EditorInfo editorInfo,
            String inputText,
            RamblerVoiceTranslateSettings.Snapshot translateCfg,
            boolean offlineVoiceModeActive) {
        if (RamblerTextPipeline.isSensitiveOrIncognitoField(editorInfo)) {
            return new TranslationResult(false, "", "", REASON_SENSITIVE_FIELD);
        }
        String text = inputText == null ? "" : inputText.trim();
        if (text.isEmpty()) {
            return new TranslationResult(false, "", "", REASON_EMPTY);
        }
        RamblerVoiceTranslateSettings.Snapshot cfg = translateCfg != null
                ? translateCfg : RamblerVoiceTranslateSettings.Snapshot.defaults();
        String src = cfg.sourceLang;
        String dst = cfg.targetLang;
        if (!"auto".equals(src) && src.equalsIgnoreCase(dst)) {
            return new TranslationResult(true, text, "identity", REASON_SAME_LANGUAGE);
        }
        if ("auto".equals(src)) {
            String detected = detectScriptHeuristic(text);
            if (detected != null && detected.equalsIgnoreCase(dst)) {
                return new TranslationResult(true, text, "identity", REASON_SAME_LANGUAGE);
            }
        }

        // Strict offline privacy gate: zero network calls allowed when Offline mode is selected.
        boolean strictOffline = offlineVoiceModeActive
                || RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX.equals(cfg.engine);
        String resolvedEngine = RamblerVoiceTranslateSettings.effectiveEngine(ctx, offlineVoiceModeActive);
        if (strictOffline && !RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX.equals(resolvedEngine)) {
            return new TranslationResult(false, "", "", REASON_CLOUD_BLOCKED_IN_OFFLINE_MODE);
        }

        if (RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX.equals(resolvedEngine) || strictOffline) {
            OfflineTranslatorBackend backend = getOfflineBackend();
            if (backend == null || !backend.isPairSupported(ctx, src, dst)) {
                return new TranslationResult(false, "", RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX,
                        REASON_OFFLINE_PACK_MISSING);
            }
            try {
                String out = backend.translate(ctx, text, src, dst);
                if (out == null || out.trim().isEmpty()) {
                    return new TranslationResult(false, "", RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX,
                            REASON_OFFLINE_PACK_MISSING);
                }
                return new TranslationResult(true, out.trim(),
                        RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX, REASON_OK);
            } catch (Throwable err) {
                return new TranslationResult(false, "", RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX,
                        REASON_OFFLINE_PACK_MISSING);
            }
        }

        return translateViaCloudByok(ctx, text, src, dst, resolvedEngine);
    }

    private static TranslationResult translateViaCloudByok(
            Context ctx, String text, String src, String dst, String engineId) {
        if (ctx == null) {
            return new TranslationResult(false, "", engineId, REASON_BYOK_MISSING_KEY);
        }
        String apiKey = RamblerEnhancementsSettings.readByokApiKey(ctx).trim();
        if (apiKey.isEmpty()) {
            return new TranslationResult(false, "", engineId, REASON_BYOK_MISSING_KEY);
        }
        String targetName = RamblerVoiceTranslateSettings.displayName(dst);
        String srcName = "auto".equals(src) ? "the detected spoken language"
                : RamblerVoiceTranslateSettings.displayName(src);
        String prompt = "Translate accurately from " + srcName + " to " + targetName
                + ". Output ONLY the natural translation with zero explanations, quotes, or prefixes:\n\n" + text;

        String model = RamblerEnhancementsSettings.readByokModel(ctx);
        String endpoint = RamblerEnhancementsSettings.readByokEndpoint(ctx);
        int timeoutMs = RamblerEnhancementsSettings.readByokTimeoutMs(ctx);

        RamblerByokCleanupEngine.HttpTransport tx = httpTransportForTesting;
        if (tx == null) {
            tx = createDefaultTransport();
        }
        try {
            if (RamblerVoiceTranslateSettings.ENGINE_GEMINI_BYOK.equals(engineId)) {
                String safeModel = model == null || model.trim().isEmpty()
                        ? RamblerByokCleanupEngine.DEFAULT_GEMINI_MODEL : model.trim();
                String url = RamblerByokCleanupEngine.DEFAULT_GEMINI_BASE_URL
                        + "/v1beta/models/" + safeModel + ":generateContent";
                JSONObject req = new JSONObject();
                JSONArray contents = new JSONArray();
                JSONObject userMsg = new JSONObject();
                JSONArray parts = new JSONArray();
                parts.put(new JSONObject().put("text", prompt));
                userMsg.put("parts", parts);
                contents.put(userMsg);
                req.put("contents", contents);
                Map<String, String> headers = new LinkedHashMap<>();
                headers.put("Content-Type", "application/json");
                headers.put("x-goog-api-key", RamblerByokCleanupEngine.sanitizeHeaderToken(apiKey));
                RamblerByokCleanupEngine.HttpResponse resp = tx.postJson(
                        url, headers, req.toString(),
                        RamblerByokCleanupEngine.CONNECT_TIMEOUT_MS, timeoutMs);
                if (resp == null || resp.statusCode < 200 || resp.statusCode >= 300) {
                    return new TranslationResult(false, "", engineId, REASON_HTTP_ERROR);
                }
                String extracted = extractGeminiText(resp.body);
                return finalizeCloudOutput(extracted, engineId);
            } else {
                String safeModel = model == null || model.trim().isEmpty()
                        ? RamblerByokCleanupEngine.DEFAULT_OPENAI_COMPAT_MODEL : model.trim();
                String safeEndpoint = endpoint == null || endpoint.trim().isEmpty()
                        ? RamblerByokCleanupEngine.DEFAULT_OPENAI_COMPAT_ENDPOINT : endpoint.trim();
                if (!RamblerByokCleanupEngine.isAllowedEndpoint(safeEndpoint)) {
                    return new TranslationResult(false, "", engineId, REASON_HTTP_ERROR);
                }
                JSONObject req = new JSONObject();
                req.put("model", safeModel);
                JSONArray msgs = new JSONArray();
                msgs.put(new JSONObject().put("role", "system")
                        .put("content", "You are a translator. Return ONLY the translated text."));
                msgs.put(new JSONObject().put("role", "user").put("content", prompt));
                req.put("messages", msgs);
                req.put("temperature", 0.1);
                Map<String, String> headers = new LinkedHashMap<>();
                headers.put("Content-Type", "application/json");
                headers.put("Authorization", "Bearer " + RamblerByokCleanupEngine.sanitizeHeaderToken(apiKey));
                RamblerByokCleanupEngine.HttpResponse resp = tx.postJson(
                        safeEndpoint, headers, req.toString(),
                        RamblerByokCleanupEngine.CONNECT_TIMEOUT_MS, timeoutMs);
                if (resp == null || resp.statusCode < 200 || resp.statusCode >= 300) {
                    return new TranslationResult(false, "", engineId, REASON_HTTP_ERROR);
                }
                String extracted = extractOpenAiText(resp.body);
                return finalizeCloudOutput(extracted, engineId);
            }
        } catch (Throwable err) {
            return new TranslationResult(false, "", engineId, REASON_HTTP_ERROR);
        }
    }

    private static TranslationResult finalizeCloudOutput(String raw, String engineId) {
        if (raw == null || raw.trim().isEmpty()) {
            return new TranslationResult(false, "", engineId, REASON_HTTP_ERROR);
        }
        String cleaned = raw.trim();
        String lower = cleaned.toLowerCase(Locale.US);
        if (lower.startsWith("translation:") || lower.startsWith("here is the translation")) {
            return new TranslationResult(false, "", engineId, REASON_LEAKAGE_REJECTED);
        }
        return new TranslationResult(true, cleaned, engineId, REASON_OK);
    }

    private static String extractGeminiText(String json) throws JSONException {
        JSONObject root = new JSONObject(json);
        JSONArray cands = root.optJSONArray("candidates");
        if (cands == null || cands.length() == 0) return null;
        JSONObject content = cands.getJSONObject(0).optJSONObject("content");
        if (content == null) return null;
        JSONArray parts = content.optJSONArray("parts");
        if (parts == null || parts.length() == 0) return null;
        return parts.getJSONObject(0).optString("text", null);
    }

    private static String extractOpenAiText(String json) throws JSONException {
        JSONObject root = new JSONObject(json);
        JSONArray choices = root.optJSONArray("choices");
        if (choices == null || choices.length() == 0) return null;
        JSONObject msg = choices.getJSONObject(0).optJSONObject("message");
        return msg == null ? null : msg.optString("content", null);
    }

    static String detectScriptHeuristic(String text) {
        if (text == null || text.isEmpty()) return null;
        int bn = 0, ar = 0, hi = 0, cjk = 0, ja = 0, ko = 0, latin = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '\u0980' && c <= '\u09FF') bn++;
            else if (c >= '\u0600' && c <= '\u06FF') ar++;
            else if (c >= '\u0900' && c <= '\u097F') hi++;
            else if ((c >= '\u3040' && c <= '\u30FF')) ja++;
            else if (c >= '\uAC00' && c <= '\uD7AF') ko++;
            else if (c >= '\u4E00' && c <= '\u9FFF') cjk++;
            else if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')
                    || (c >= '\u00C0' && c <= '\u024F')) latin++;
        }
        int total = bn + ar + hi + ja + ko + cjk + latin;
        if (total == 0) return null;
        if (bn * 2 >= total) return "bn";
        if (ar * 2 >= total) return "ar";
        if (hi * 2 >= total) return "hi";
        if (ja > 0 && (ja + cjk) * 2 >= total) return "ja";
        if (ko * 2 >= total) return "ko";
        if (cjk * 2 >= total) return "zh";
        // Pure Latin script is shared across EN/FR/ES/DE/Banglish; return null so sourceLang="auto" routes cleanly.
        return null;
    }

    private static RamblerByokCleanupEngine.HttpTransport createDefaultTransport() {
        return (urlStr, headers, jsonBody, connectTimeoutMs, readTimeoutMs) -> {
            java.net.URL url = new java.net.URL(urlStr);
            java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(connectTimeoutMs);
            conn.setReadTimeout(readTimeoutMs);
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            for (Map.Entry<String, String> h : headers.entrySet()) {
                conn.setRequestProperty(h.getKey(), h.getValue());
            }
            byte[] bodyBytes = jsonBody == null
                    ? new byte[0] : jsonBody.getBytes(StandardCharsets.UTF_8);
            try (java.io.OutputStream os = conn.getOutputStream()) {
                os.write(bodyBytes);
            }
            int code = conn.getResponseCode();
            java.io.InputStream is = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
            String respBody = readBounded(is, 256 * 1024);
            conn.disconnect();
            return new RamblerByokCleanupEngine.HttpResponse(code, respBody);
        };
    }

    private static String readBounded(java.io.InputStream is, int maxBytes) throws java.io.IOException {
        if (is == null) return "";
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        try (java.io.BufferedInputStream in = new java.io.BufferedInputStream(is)) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) {
                int rem = maxBytes - out.size();
                if (rem <= 0) break;
                out.write(buf, 0, Math.min(n, rem));
            }
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }
}
