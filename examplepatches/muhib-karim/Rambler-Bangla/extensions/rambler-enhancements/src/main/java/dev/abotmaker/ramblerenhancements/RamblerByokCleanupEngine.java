/*
 * Tier 3B optional Neural GER / BYOK AI post-commit dictation cleanup engine.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tier 3B optional Neural GER / BYOK post-commit dictation cleanup engine (Gemini &amp;
 * OpenAI-compatible/local endpoints). Fail-closed on sensitive/incognito fields, non-HTTPS
 * non-loopback URLs, HTTP redirects, active selections, and caret drift.
 */
public final class RamblerByokCleanupEngine {
    private static final String TAG = "RamblerByokCleanup";

    public static final String PROVIDER_GEMINI = "gemini";
    public static final String PROVIDER_OPENAI_COMPAT = "openai_compat";

    public static final String DEFAULT_GEMINI_MODEL = "gemini-2.5-flash-lite";
    public static final String DEFAULT_GEMINI_BASE_URL = "https://generativelanguage.googleapis.com";
    public static final String DEFAULT_OPENAI_COMPAT_MODEL = "llama-3.3-70b-versatile";
    public static final String DEFAULT_OPENAI_COMPAT_ENDPOINT =
            "https://api.groq.com/openai/v1/chat/completions";

    public static final int CONNECT_TIMEOUT_MS = 1000;
    public static final int DEFAULT_READ_TIMEOUT_MS = 2500;
    public static final int MIN_READ_TIMEOUT_MS = 500;
    public static final int MAX_READ_TIMEOUT_MS = 15_000;

    public static final int LAYOUT_UNKNOWN = 0;
    public static final int LAYOUT_ALL_BANGLA = 1;
    public static final int LAYOUT_MIXED_BN_EN = 2;
    public static final int LAYOUT_ENGLISH_LATIN = 3;

    private static final int MAX_RESPONSE_BYTES = 256 * 1024;
    private static final int MAX_CUSTOM_PROMPT_CHARS = 400;
    private static final int SMALL_STRING_THRESHOLD = 10;
    private static final int SMALL_STRING_EXTRA_CHARS = 6;
    private static final double MIN_LENGTH_RATIO = 0.45;
    private static final double MAX_LENGTH_RATIO = 1.85;

    private static final String[] PROMPT_LEAKAGE_MARKERS = {
            "here is the corrected", "here's the corrected", "here is the cleaned", "here's the cleaned",
            "corrected text:", "cleaned text:", "revised text:", "refined text:",
            "output only the corrected", "system instruction", "as an ai", "as a language model",
            "i cannot fulfill", "i can't fulfill", "i'm sorry, but", "sure, here", "certainly, here"
    };

    private static final String[] CONVERSATIONAL_PREFIXES = {
            "sure:", "sure!", "certainly:", "certainly!", "here:", "output:", "result:"
    };

    private static final AtomicLong GENERATION = new AtomicLong(0L);
    private static final AtomicInteger WORKER_SEQ = new AtomicInteger(1);

    private static final ThreadPoolExecutor DEFAULT_EXECUTOR = createBoundedExecutor();
    private static volatile Executor executorOverrideForTesting;
    private static volatile HttpTransport transportOverrideForTesting;

    public static final class Config {
        public final boolean enabled;
        public final String provider, apiKey, model, endpointUrl, customPrompt;
        public final int timeoutMs;

        public Config(
                boolean enabled, String provider, String apiKey, String model,
                String endpointUrl, int timeoutMs, String customPrompt) {
            this.enabled = enabled;
            this.provider = normalizeProvider(provider);
            this.apiKey = sanitizeHeaderToken(apiKey);
            String defaultModel = PROVIDER_OPENAI_COMPAT.equals(this.provider)
                    ? DEFAULT_OPENAI_COMPAT_MODEL : DEFAULT_GEMINI_MODEL;
            String trimmedModel = model == null ? "" : model.trim();
            this.model = trimmedModel.isEmpty() ? defaultModel : trimmedModel;
            this.endpointUrl = endpointUrl == null ? "" : endpointUrl.trim();
            this.timeoutMs = clampTimeoutMs(timeoutMs);
            this.customPrompt = sanitizeCustomPrompt(customPrompt);
        }

        public Config(
                boolean enabled, String provider, String apiKey, String model,
                String endpointUrl, int timeoutMs) {
            this(enabled, provider, apiKey, model, endpointUrl, timeoutMs, null);
        }

        public static Config forGemini(String apiKey, String model, int timeoutMs) {
            return new Config(true, PROVIDER_GEMINI, apiKey, model, "", timeoutMs, null);
        }

        public static Config forOpenAiCompat(
                String endpointUrl, String apiKey, String model, int timeoutMs) {
            return new Config(true, PROVIDER_OPENAI_COMPAT, apiKey, model, endpointUrl, timeoutMs, null);
        }

        public String resolveEndpointUrl() {
            if (PROVIDER_OPENAI_COMPAT.equals(provider)) {
                return endpointUrl.isEmpty() ? DEFAULT_OPENAI_COMPAT_ENDPOINT : endpointUrl;
            }
            return resolveGeminiGenerateUrl(endpointUrl, model);
        }
    }

    public static final class HttpResponse {
        public final int statusCode;
        public final String body;

        public HttpResponse(int statusCode, String body) {
            this.statusCode = statusCode;
            this.body = body == null ? "" : body;
        }
    }

    public interface HttpTransport {
        HttpResponse postJson(
                String url, Map<String, String> headers, String jsonBody,
                int connectTimeoutMs, int readTimeoutMs) throws IOException;
    }

    public interface RefineCallback {
        void onComplete(boolean replaced, String refinedText, String reason);
    }

    private static final HttpTransport DEFAULT_TRANSPORT = (url, headers, jsonBody, connectMs, readMs) ->
            executeHttpPost(
                    url, headers, "application/json; charset=UTF-8",
                    jsonBody == null ? new byte[0] : jsonBody.getBytes(StandardCharsets.UTF_8),
                    Math.max(100, connectMs), Math.max(100, readMs),
                    "Blocked disallowed cleanup endpoint.");

    private RamblerByokCleanupEngine() {}

    static HttpResponse executeHttpPost(
            String url, Map<String, String> headers, String contentType, byte[] payload,
            int connectTimeoutMs, int readTimeoutMs, String blockedMessage) throws IOException {
        if (!isAllowedEndpoint(url)) throw new IOException(blockedMessage);
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setInstanceFollowRedirects(false);
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(connectTimeoutMs);
        conn.setReadTimeout(readTimeoutMs);
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", contentType);
        conn.setRequestProperty("Accept", "application/json");
        conn.setRequestProperty("User-Agent", "Rambler-Bangla");
        if (headers != null) {
            headers.forEach((k, v) -> {
                if (k != null && v != null) conn.setRequestProperty(k, v);
            });
        }
        byte[] body = payload == null ? new byte[0] : payload;
        conn.setFixedLengthStreamingMode(body.length);
        try {
            try (OutputStream out = conn.getOutputStream()) {
                out.write(body);
                out.flush();
            }
            int code = conn.getResponseCode();
            InputStream stream = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
            return new HttpResponse(code, readCappedUtf8(stream, MAX_RESPONSE_BYTES));
        } finally {
            conn.disconnect();
        }
    }

    static String resolveGeminiGenerateUrl(String endpointOverride, String model) {
        String encoded = urlEncodePathSegment(model);
        String trimmed = endpointOverride == null ? "" : endpointOverride.trim();
        if (!trimmed.isEmpty()) {
            if (trimmed.contains(":generateContent")) return trimmed;
            String base = trimmed.endsWith("/") ? trimmed.substring(0, trimmed.length() - 1) : trimmed;
            return base + "/v1beta/models/" + encoded + ":generateContent";
        }
        return DEFAULT_GEMINI_BASE_URL + "/v1beta/models/" + encoded + ":generateContent";
    }

    private static ThreadPoolExecutor createBoundedExecutor() {
        ThreadPoolExecutor exec = new ThreadPoolExecutor(
                1, 1, 30L, TimeUnit.SECONDS, new LinkedBlockingQueue<>(4),
                r -> {
                    Thread t = new Thread(r, "rambler-byok-ger-" + WORKER_SEQ.getAndIncrement());
                    t.setDaemon(true);
                    return t;
                },
                new ThreadPoolExecutor.DiscardOldestPolicy());
        exec.allowCoreThreadTimeOut(true);
        return exec;
    }

    public static HttpTransport defaultHttpTransport() { return DEFAULT_TRANSPORT; }
    static void setHttpTransportForTesting(HttpTransport transport) { transportOverrideForTesting = transport; }
    static void setExecutorForTesting(Executor executor) { executorOverrideForTesting = executor; }

    static void resetForTesting() {
        GENERATION.incrementAndGet();
        transportOverrideForTesting = null;
        executorOverrideForTesting = null;
    }

    public static void cancelPending() { GENERATION.incrementAndGet(); }

    public static boolean isAllowedEndpoint(String rawUrl) {
        if (rawUrl == null) return false;
        String trimmed = rawUrl.trim();
        if (trimmed.isEmpty() || containsControlOrWhitespace(trimmed)) return false;
        try {
            URI uri = new URI(trimmed);
            URL url = new URL(trimmed);
            String scheme = uri.getScheme(), host = uri.getHost(), urlHost = url.getHost();
            int port = uri.getPort();
            if (scheme == null || host == null || host.isEmpty()
                    || uri.getUserInfo() != null || url.getUserInfo() != null
                    || urlHost == null || !host.equalsIgnoreCase(urlHost)
                    || (port != -1 && (port < 1 || port > 65535))) {
                return false;
            }
            String lowerHost = host.toLowerCase(Locale.US);
            return switch (scheme.toLowerCase(Locale.US)) {
                case "https" -> isValidHostChars(lowerHost);
                case "http" -> isLoopbackHost(lowerHost);
                default -> false;
            };
        } catch (Exception malformed) {
            return false;
        }
    }

    public static boolean isLoopbackEndpoint(String rawUrl) {
        if (!isAllowedEndpoint(rawUrl)) return false;
        try {
            String host = new URI(rawUrl.trim()).getHost();
            return host != null && isLoopbackHost(host.toLowerCase(Locale.US));
        } catch (Exception ignored) {
            return false;
        }
    }

    private static boolean isLoopbackHost(String lowerHost) {
        return "127.0.0.1".equals(lowerHost) || "localhost".equals(lowerHost);
    }

    public static String buildSystemPrompt(int activeLayoutMode, String customPrompt) {
        String layoutRule = switch (activeLayoutMode) {
            case LAYOUT_ALL_BANGLA ->
                    "Active keyboard is All Bangla: write natural Bangladeshi Bengali Unicode script (বাংলা) with Bangla punctuation (।, ?, ,). ";
            case LAYOUT_MIXED_BN_EN ->
                    "Active keyboard is Mixed Bangla + English: keep Bangla words in Bengali Unicode and natural English loanwords/tech terms in English spelling. ";
            case LAYOUT_ENGLISH_LATIN ->
                    "Active keyboard is English / Latin: keep Latin script with clean English or Banglish spelling and punctuation. ";
            default -> "Preserve the speaker's script (Bengali, English, or natural code-switching). ";
        };
        String base = "You are an ASR dictation cleanup filter for Bangladeshi Bangla and English. "
                + "Fix speech-recognition homophones, spacing, and punctuation while keeping the speaker's exact meaning. "
                + layoutRule
                + "Do not answer questions, do not add explanations, and do not use markdown or code fences. "
                + "Return ONLY the corrected text.";
        String extra = sanitizeCustomPrompt(customPrompt);
        return extra.isEmpty() ? base : base + " User preference: " + extra;
    }

    public static String buildGeminiRequestBody(String committedText, int activeLayoutMode) {
        return buildGeminiRequestBody(committedText, activeLayoutMode, null);
    }

    public static String buildGeminiRequestBody(
            String committedText, int activeLayoutMode, String customPrompt) {
        try {
            return new JSONObject()
                    .put("systemInstruction", new JSONObject().put("parts",
                            new JSONArray().put(new JSONObject().put("text",
                                    buildSystemPrompt(activeLayoutMode, customPrompt)))))
                    .put("contents", new JSONArray().put(new JSONObject()
                            .put("role", "user")
                            .put("parts", new JSONArray().put(
                                    new JSONObject().put("text", committedText == null ? "" : committedText)))))
                    .put("generationConfig", new JSONObject().put("temperature", 0.1).put("maxOutputTokens", 512))
                    .toString();
        } catch (JSONException e) {
            throw new IllegalStateException("Failed to build Gemini JSON body", e);
        }
    }

    public static String parseGeminiResponse(String responseJson) {
        if (responseJson == null || responseJson.trim().isEmpty()) return null;
        try {
            JSONArray candidates = new JSONObject(responseJson).optJSONArray("candidates");
            JSONObject first = (candidates != null && candidates.length() > 0) ? candidates.optJSONObject(0) : null;
            JSONObject content = first != null ? first.optJSONObject("content") : null;
            JSONArray parts = content != null ? content.optJSONArray("parts") : null;
            if (parts == null || parts.length() == 0) return null;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < parts.length(); i++) {
                JSONObject part = parts.optJSONObject(i);
                if (part != null) sb.append(part.optString("text", ""));
            }
            String normalized = normalizeNfcTrimmed(sb.toString());
            return normalized.isEmpty() ? null : normalized;
        } catch (JSONException ignored) {
            return null;
        }
    }

    public static String buildOpenAiRequestBody(String model, String committedText, int activeLayoutMode) {
        return buildOpenAiRequestBody(model, committedText, activeLayoutMode, null);
    }

    public static String buildOpenAiRequestBody(
            String model, String committedText, int activeLayoutMode, String customPrompt) {
        try {
            String resolvedModel = (model == null || model.trim().isEmpty())
                    ? DEFAULT_OPENAI_COMPAT_MODEL : model.trim();
            JSONArray messages = new JSONArray()
                    .put(new JSONObject().put("role", "system")
                            .put("content", buildSystemPrompt(activeLayoutMode, customPrompt)))
                    .put(new JSONObject().put("role", "user")
                            .put("content", committedText == null ? "" : committedText));
            return new JSONObject()
                    .put("model", resolvedModel).put("temperature", 0.1)
                    .put("max_tokens", 512).put("messages", messages).toString();
        } catch (JSONException e) {
            throw new IllegalStateException("Failed to build OpenAI-compatible JSON body", e);
        }
    }

    public static String parseOpenAiResponse(String responseJson) {
        if (responseJson == null || responseJson.trim().isEmpty()) return null;
        try {
            JSONArray choices = new JSONObject(responseJson).optJSONArray("choices");
            JSONObject first = (choices != null && choices.length() > 0) ? choices.optJSONObject(0) : null;
            if (first == null) return null;
            JSONObject message = first.optJSONObject("message");
            String text = message != null ? message.optString("content", "") : "";
            if (text.trim().isEmpty()) text = first.optString("text", "");
            String normalized = normalizeNfcTrimmed(text);
            return normalized.isEmpty() ? null : normalized;
        } catch (JSONException ignored) {
            return null;
        }
    }

    public static boolean isAcceptableRefinement(String original, String refined) {
        if (original == null || refined == null) return false;
        String origNorm = normalizeNfcTrimmed(original);
        String refNorm = normalizeNfcTrimmed(refined);
        if (origNorm.isEmpty() || refNorm.isEmpty()) return false;
        if (refNorm.contains("```") && !origNorm.contains("```")) return false;
        String origLower = origNorm.toLowerCase(Locale.US);
        String refLower = refNorm.toLowerCase(Locale.US);
        for (String marker : PROMPT_LEAKAGE_MARKERS) {
            if (refLower.contains(marker) && !origLower.contains(marker)) return false;
        }
        int firstNl = refNorm.indexOf('\n');
        if (origNorm.indexOf('\n') < 0 && firstNl >= 0) {
            String firstLine = refLower.substring(0, firstNl).trim();
            if (firstLine.endsWith(":")) return false;
            for (String prefix : CONVERSATIONAL_PREFIXES) {
                if (firstLine.startsWith(prefix)) return false;
            }
        }
        int origLen = origNorm.codePointCount(0, origNorm.length());
        int refLen = refNorm.codePointCount(0, refNorm.length());
        int minLen = Math.max(1, (int) Math.floor(origLen * MIN_LENGTH_RATIO));
        int maxLen = (int) Math.ceil(origLen * MAX_LENGTH_RATIO);
        if (origLen <= SMALL_STRING_THRESHOLD) maxLen = Math.max(maxLen, origLen + SMALL_STRING_EXTRA_CHARS);
        return refLen >= minLen && refLen <= maxLen;
    }

    public static String refineSync(String committedText, int activeLayoutMode, Config cfg) {
        return refineSync(committedText, activeLayoutMode, cfg,
                transportOverrideForTesting != null ? transportOverrideForTesting : DEFAULT_TRANSPORT);
    }

    public static String refineSync(
            String committedText, int activeLayoutMode, Config cfg, HttpTransport transport) {
        if (cfg == null || !cfg.enabled || transport == null
                || committedText == null || committedText.trim().isEmpty()) {
            return null;
        }
        String endpoint = cfg.resolveEndpointUrl();
        if (!isAllowedEndpoint(endpoint) || (!isLoopbackEndpoint(endpoint) && cfg.apiKey.isEmpty())) {
            return null;
        }
        boolean isOpenAi = PROVIDER_OPENAI_COMPAT.equals(cfg.provider);
        Map<String, String> headers = new LinkedHashMap<>();
        if (!cfg.apiKey.isEmpty()) {
            headers.put(isOpenAi ? "Authorization" : "x-goog-api-key",
                    isOpenAi ? "Bearer " + cfg.apiKey : cfg.apiKey);
        }
        String requestBody = isOpenAi
                ? buildOpenAiRequestBody(cfg.model, committedText.trim(), activeLayoutMode, cfg.customPrompt)
                : buildGeminiRequestBody(committedText.trim(), activeLayoutMode, cfg.customPrompt);
        final HttpResponse response;
        try {
            response = transport.postJson(
                    endpoint, Collections.unmodifiableMap(headers), requestBody,
                    CONNECT_TIMEOUT_MS, cfg.timeoutMs);
        } catch (IOException networkErr) {
            Log.w(TAG, "BYOK cleanup request failed (" + networkErr.getClass().getSimpleName() + ")");
            return null;
        }
        if (response == null || response.statusCode < 200 || response.statusCode >= 300) {
            Log.w(TAG, "BYOK cleanup HTTP status " + (response == null ? -1 : response.statusCode));
            return null;
        }
        String parsed = isOpenAi ? parseOpenAiResponse(response.body) : parseGeminiResponse(response.body);
        return (parsed != null && isAcceptableRefinement(committedText, parsed))
                ? preserveSingleEdgeSpaces(committedText, parsed) : null;
    }

    public static boolean applyAtomicPostCommitReplacement(
            InputConnection ic, String committedText, String refinedText) {
        if (ic == null || committedText == null || committedText.isEmpty()
                || refinedText == null || refinedText.isEmpty()) {
            return false;
        }
        String normalizedRefined = Normalizer.normalize(refinedText, Normalizer.Form.NFC);
        if (committedText.equals(normalizedRefined)
                || !isAcceptableRefinement(committedText, normalizedRefined)) {
            return false;
        }
        CharSequence selected = ic.getSelectedText(0);
        if (selected != null && selected.length() > 0) return false;
        CharSequence before = ic.getTextBeforeCursor(committedText.length(), 0);
        if (before == null || !committedText.equals(before.toString())) return false;
        ic.beginBatchEdit();
        try {
            return ic.deleteSurroundingText(committedText.length(), 0)
                    && ic.commitText(normalizedRefined, 1);
        } finally {
            ic.endBatchEdit();
        }
    }

    public static boolean schedulePostCommitRefine(
            Context ctx, InputMethodService ims, EditorInfo info,
            String committedText, int activeLayoutMode, Config cfg) {
        return schedulePostCommitRefine(ctx, ims, info, committedText, activeLayoutMode, cfg, null);
    }

    public static boolean schedulePostCommitRefine(
            Context ctx, InputMethodService ims, EditorInfo info, String committedText,
            int activeLayoutMode, Config cfg, RefineCallback callback) {
        String rejectReason = validateScheduleRequest(ims, info, committedText, cfg);
        if (rejectReason != null) {
            notifyCallback(callback, false, null, rejectReason);
            return false;
        }
        long token = GENERATION.incrementAndGet();
        HttpTransport tx = transportOverrideForTesting != null ? transportOverrideForTesting : DEFAULT_TRANSPORT;
        Executor exec = executorOverrideForTesting != null ? executorOverrideForTesting : DEFAULT_EXECUTOR;
        Handler mainHandler = new Handler(Looper.getMainLooper());

        exec.execute(() -> {
            if (GENERATION.get() != token) {
                postCallback(mainHandler, callback, false, null, "superseded");
                return;
            }
            if (RamblerTextPipeline.isSensitiveOrIncognitoField(info)) {
                postCallback(mainHandler, callback, false, null, "sensitive_or_incognito");
                return;
            }
            String refined = refineSync(committedText, activeLayoutMode, cfg, tx);
            if (GENERATION.get() != token) {
                postCallback(mainHandler, callback, false, null, "superseded");
                return;
            }
            if (refined == null) {
                postCallback(mainHandler, callback, false, null, "no_acceptable_refinement");
                return;
            }
            if (committedText.equals(refined)) {
                postCallback(mainHandler, callback, false, refined, "unchanged");
                return;
            }
            mainHandler.post(() -> {
                if (GENERATION.get() != token) {
                    notifyCallback(callback, false, null, "superseded");
                    return;
                }
                EditorInfo liveInfo = ims.getCurrentInputEditorInfo();
                if (RamblerTextPipeline.isSensitiveOrIncognitoField(info) || liveInfo == null
                        || RamblerTextPipeline.isSensitiveOrIncognitoField(liveInfo)
                        || !isSameEditorField(info, liveInfo)) {
                    notifyCallback(callback, false, null, "field_changed_or_sensitive");
                    return;
                }
                boolean applied = applyAtomicPostCommitReplacement(
                        ims.getCurrentInputConnection(), committedText, refined);
                notifyCallback(callback, applied, applied ? refined : null,
                        applied ? "replaced" : "caret_or_selection_changed");
            });
        });
        return true;
    }

    private static String validateScheduleRequest(
            InputMethodService ims, EditorInfo info, String committedText, Config cfg) {
        if (ims == null || cfg == null || !cfg.enabled) return "disabled";
        if (RamblerTextPipeline.isSensitiveOrIncognitoField(info)) return "sensitive_or_incognito";
        if (committedText == null || committedText.trim().isEmpty()) return "empty_text";
        String endpoint = cfg.resolveEndpointUrl();
        if (!isAllowedEndpoint(endpoint)) return "disallowed_endpoint";
        return (!isLoopbackEndpoint(endpoint) && cfg.apiKey.isEmpty()) ? "missing_api_key" : null;
    }

    static String sanitizeHeaderToken(String raw) {
        if (raw == null) return "";
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(trimmed.length());
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c != '\r' && c != '\n' && c >= 0x20 && c != 0x7f) sb.append(c);
        }
        return sb.toString();
    }

    static boolean isSameEditorField(EditorInfo expected, EditorInfo current) {
        if (expected == null || current == null) return expected == current;
        if (expected == current) return true;
        String pkgA = expected.packageName == null ? "" : expected.packageName;
        String pkgB = current.packageName == null ? "" : current.packageName;
        return pkgA.equals(pkgB)
                && expected.fieldId == current.fieldId
                && expected.inputType == current.inputType;
    }

    private static void postCallback(
            Handler mainHandler, RefineCallback callback,
            boolean replaced, String refinedText, String reason) {
        if (callback != null) mainHandler.post(() -> notifyCallback(callback, replaced, refinedText, reason));
    }

    private static void notifyCallback(
            RefineCallback callback, boolean replaced, String refinedText, String reason) {
        if (callback == null) return;
        try { callback.onComplete(replaced, refinedText, reason); } catch (Throwable ignored) {}
    }

    private static String normalizeProvider(String raw) {
        if (raw == null) return PROVIDER_GEMINI;
        return switch (raw.trim().toLowerCase(Locale.US)) {
            case PROVIDER_OPENAI_COMPAT, "openai", "groq", "local" -> PROVIDER_OPENAI_COMPAT;
            default -> PROVIDER_GEMINI;
        };
    }

    private static int clampTimeoutMs(int timeoutMs) {
        return timeoutMs <= 0 ? DEFAULT_READ_TIMEOUT_MS
                : Math.max(MIN_READ_TIMEOUT_MS, Math.min(MAX_READ_TIMEOUT_MS, timeoutMs));
    }

    private static String sanitizeCustomPrompt(String raw) {
        if (raw == null) return "";
        String trimmed = raw.trim().replace('\r', ' ').replace('\n', ' ');
        return trimmed.length() > MAX_CUSTOM_PROMPT_CHARS
                ? trimmed.substring(0, MAX_CUSTOM_PROMPT_CHARS) : trimmed;
    }

    private static String normalizeNfcTrimmed(String raw) {
        if (raw == null) return "";
        String trimmed = raw.trim();
        return trimmed.isEmpty() ? "" : Normalizer.normalize(trimmed, Normalizer.Form.NFC);
    }

    private static String preserveSingleEdgeSpaces(String original, String refinedTrimmed) {
        boolean lead = !original.isEmpty() && original.charAt(0) == ' ';
        boolean trail = original.length() > 1 && original.charAt(original.length() - 1) == ' ';
        return (lead ? " " : "") + refinedTrimmed + (trail ? " " : "");
    }

    private static boolean containsControlOrWhitespace(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c <= 0x20 || c == 0x7F) return true;
        }
        return false;
    }

    private static boolean isValidHostChars(String host) {
        if (host == null || host.isEmpty()) return false;
        char first = host.charAt(0), last = host.charAt(host.length() - 1);
        if (first == '.' || first == '-' || last == '.' || last == '-') return false;
        for (int i = 0; i < host.length(); i++) {
            char c = host.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')
                    || c == '.' || c == '-' || c == ':' || c == '[' || c == ']')) {
                return false;
            }
        }
        return true;
    }

    private static String urlEncodePathSegment(String segment) {
        try { return URLEncoder.encode(segment, "UTF-8").replace("+", "%20"); }
        catch (UnsupportedEncodingException impossible) { return segment; }
    }

    private static String readCappedUtf8(InputStream stream, int maxBytes) throws IOException {
        if (stream == null) return "";
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (InputStream in = new BufferedInputStream(stream)) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) {
                if (out.size() + n > maxBytes) {
                    int remaining = maxBytes - out.size();
                    if (remaining > 0) out.write(buf, 0, remaining);
                    break;
                }
                out.write(buf, 0, n);
            }
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }
}
