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
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tier 3B optional Neural Generative Error Correction (GER) / Bring-Your-Own-Key (BYOK)
 * post-commit cleanup engine for Rambler Bangla dictation.
 *
 * <p>Supported providers:
 * <ul>
 *   <li>{@link #PROVIDER_GEMINI}: Google Gemini {@code generateContent} HTTPS API
 *       (default model {@link #DEFAULT_GEMINI_MODEL}).</li>
 *   <li>{@link #PROVIDER_OPENAI_COMPAT}: OpenAI-compatible {@code /v1/chat/completions}
 *       endpoint (Groq, OpenAI, OpenRouter, or a local on-device Neural GER HTTP server on
 *       {@code http://127.0.0.1} / {@code http://localhost}).</li>
 * </ul>
 *
 * <p>Security &amp; privacy invariants (fail-closed):
 * <ul>
 *   <li>Never runs when {@link RamblerTextPipeline#isSensitiveOrIncognitoField(EditorInfo)}
 *       returns {@code true}.</li>
 *   <li>Strictly enforces {@link #isAllowedEndpoint(String)} (HTTPS-only, except loopback
 *       {@code http://127.0.0.1} and {@code http://localhost}) and disables HTTP redirects.</li>
 *   <li>Never logs API keys, authorization headers, or user dictation text.</li>
 *   <li>Applies post-commit replacement atomically on the main thread ONLY if the user has no
 *       active selection, the active field has not changed, and the text immediately before
 *       the caret still matches the committed span.</li>
 * </ul>
 */
public final class RamblerByokCleanupEngine {
    private static final String TAG = "RamblerByokCleanup";

    public static final String PROVIDER_GEMINI = "gemini";
    public static final String PROVIDER_OPENAI_COMPAT = "openai_compat";

    public static final String DEFAULT_GEMINI_MODEL = "gemini-2.5-flash-lite";
    public static final String DEFAULT_GEMINI_BASE_URL =
            "https://generativelanguage.googleapis.com";
    public static final String DEFAULT_OPENAI_COMPAT_MODEL = "llama-3.3-70b-versatile";
    public static final String DEFAULT_OPENAI_COMPAT_ENDPOINT =
            "https://api.groq.com/openai/v1/chat/completions";

    public static final int CONNECT_TIMEOUT_MS = 1000;
    public static final int DEFAULT_READ_TIMEOUT_MS = 2500;
    public static final int MIN_READ_TIMEOUT_MS = 500;
    public static final int MAX_READ_TIMEOUT_MS = 15_000;

    /** Matches {@code GboardRamblerScriptFix.classifyActiveKeyboard} layout constants. */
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
            "here is the corrected",
            "here's the corrected",
            "here is the cleaned",
            "here's the cleaned",
            "corrected text:",
            "cleaned text:",
            "revised text:",
            "refined text:",
            "output only the corrected",
            "system instruction",
            "as an ai",
            "as a language model",
            "i cannot fulfill",
            "i can't fulfill",
            "i'm sorry, but",
            "sure, here",
            "certainly, here"
    };

    private static final String[] CONVERSATIONAL_PREFIXES = {
            "sure:",
            "sure!",
            "certainly:",
            "certainly!",
            "here:",
            "output:",
            "result:"
    };

    private static final AtomicLong GENERATION = new AtomicLong(0L);
    private static final AtomicInteger WORKER_SEQ = new AtomicInteger(1);

    private static final ThreadPoolExecutor DEFAULT_EXECUTOR = createBoundedExecutor();
    private static volatile Executor executorOverrideForTesting;
    private static volatile HttpTransport transportOverrideForTesting;

    /** Immutable configuration for a Tier 3B BYOK / Neural GER request. */
    public static final class Config {
        public final boolean enabled;
        public final String provider;
        public final String apiKey;
        public final String model;
        public final String endpointUrl;
        public final int timeoutMs;
        public final String customPrompt;

        public Config(
                boolean enabled,
                String provider,
                String apiKey,
                String model,
                String endpointUrl,
                int timeoutMs,
                String customPrompt) {
            this.enabled = enabled;
            this.provider = normalizeProvider(provider);
            this.apiKey = sanitizeHeaderToken(apiKey);
            String defaultModel = PROVIDER_OPENAI_COMPAT.equals(this.provider)
                    ? DEFAULT_OPENAI_COMPAT_MODEL
                    : DEFAULT_GEMINI_MODEL;
            String trimmedModel = model == null ? "" : model.trim();
            this.model = trimmedModel.isEmpty() ? defaultModel : trimmedModel;
            this.endpointUrl = endpointUrl == null ? "" : endpointUrl.trim();
            this.timeoutMs = clampTimeoutMs(timeoutMs);
            this.customPrompt = sanitizeCustomPrompt(customPrompt);
        }

        public Config(
                boolean enabled,
                String provider,
                String apiKey,
                String model,
                String endpointUrl,
                int timeoutMs) {
            this(enabled, provider, apiKey, model, endpointUrl, timeoutMs, null);
        }

        public static Config forGemini(String apiKey, String model, int timeoutMs) {
            return new Config(true, PROVIDER_GEMINI, apiKey, model, "", timeoutMs, null);
        }

        public static Config forOpenAiCompat(
                String endpointUrl, String apiKey, String model, int timeoutMs) {
            return new Config(
                    true, PROVIDER_OPENAI_COMPAT, apiKey, model, endpointUrl, timeoutMs, null);
        }

        /** Resolves the target request URL for this provider without embedding API keys. */
        public String resolveEndpointUrl() {
            if (PROVIDER_OPENAI_COMPAT.equals(provider)) {
                return endpointUrl.isEmpty() ? DEFAULT_OPENAI_COMPAT_ENDPOINT : endpointUrl;
            }
            if (!endpointUrl.isEmpty()) {
                if (endpointUrl.contains(":generateContent")) {
                    return endpointUrl;
                }
                String base = endpointUrl.endsWith("/")
                        ? endpointUrl.substring(0, endpointUrl.length() - 1)
                        : endpointUrl;
                return base + "/v1beta/models/" + urlEncodePathSegment(model) + ":generateContent";
            }
            return DEFAULT_GEMINI_BASE_URL
                    + "/v1beta/models/"
                    + urlEncodePathSegment(model)
                    + ":generateContent";
        }
    }

    /** Minimal HTTP response container returned by {@link HttpTransport}. */
    public static final class HttpResponse {
        public final int statusCode;
        public final String body;

        public HttpResponse(int statusCode, String body) {
            this.statusCode = statusCode;
            this.body = body == null ? "" : body;
        }
    }

    /** Injectable HTTP POST transport for deterministic offline unit testing. */
    public interface HttpTransport {
        HttpResponse postJson(
                String url,
                Map<String, String> headers,
                String jsonBody,
                int connectTimeoutMs,
                int readTimeoutMs) throws IOException;
    }

    /** Optional completion listener for {@link #schedulePostCommitRefine}. */
    public interface RefineCallback {
        void onComplete(boolean replaced, String refinedText, String reason);
    }

    private static final HttpTransport DEFAULT_TRANSPORT = new HttpTransport() {
        @Override
        public HttpResponse postJson(
                String url,
                Map<String, String> headers,
                String jsonBody,
                int connectTimeoutMs,
                int readTimeoutMs) throws IOException {
            if (!isAllowedEndpoint(url)) {
                throw new IOException("Blocked disallowed cleanup endpoint.");
            }
            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(Math.max(100, connectTimeoutMs));
            conn.setReadTimeout(Math.max(100, readTimeoutMs));
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("User-Agent", "Rambler-Bangla");
            if (headers != null) {
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    if (entry.getKey() != null && entry.getValue() != null) {
                        conn.setRequestProperty(entry.getKey(), entry.getValue());
                    }
                }
            }
            byte[] payload = jsonBody == null
                    ? new byte[0]
                    : jsonBody.getBytes(StandardCharsets.UTF_8);
            conn.setFixedLengthStreamingMode(payload.length);
            try {
                try (OutputStream out = conn.getOutputStream()) {
                    out.write(payload);
                    out.flush();
                }
                int code = conn.getResponseCode();
                InputStream stream = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
                String respBody = readCappedUtf8(stream, MAX_RESPONSE_BYTES);
                return new HttpResponse(code, respBody);
            } finally {
                conn.disconnect();
            }
        }
    };

    private RamblerByokCleanupEngine() {
    }

    private static ThreadPoolExecutor createBoundedExecutor() {
        ThreadFactory factory = new ThreadFactory() {
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(
                        r, "rambler-byok-ger-" + WORKER_SEQ.getAndIncrement());
                t.setDaemon(true);
                return t;
            }
        };
        ThreadPoolExecutor exec = new ThreadPoolExecutor(
                1,
                1,
                30L,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<Runnable>(4),
                factory,
                new ThreadPoolExecutor.DiscardOldestPolicy());
        exec.allowCoreThreadTimeOut(true);
        return exec;
    }

    public static HttpTransport defaultHttpTransport() {
        return DEFAULT_TRANSPORT;
    }

    static void setHttpTransportForTesting(HttpTransport transport) {
        transportOverrideForTesting = transport;
    }

    static void setExecutorForTesting(Executor executor) {
        executorOverrideForTesting = executor;
    }

    static void resetForTesting() {
        GENERATION.incrementAndGet();
        transportOverrideForTesting = null;
        executorOverrideForTesting = null;
    }

    /** Cancels any in-flight post-commit refinement so it will not mutate the editor. */
    public static void cancelPending() {
        GENERATION.incrementAndGet();
    }

    /**
     * Strict endpoint validation:
     * <ul>
     *   <li>Allows {@code https://} URLs with a valid non-empty host and no userinfo.</li>
     *   <li>Allows cleartext {@code http://} ONLY for {@code 127.0.0.1} or {@code localhost}
     *       (on-device local Neural GER server).</li>
     *   <li>Rejects all other {@code http://}, {@code file://}, malformed, whitespace,
     *       control-character, or userinfo-spoofed URLs.</li>
     * </ul>
     */
    public static boolean isAllowedEndpoint(String rawUrl) {
        if (rawUrl == null) {
            return false;
        }
        String trimmed = rawUrl.trim();
        if (trimmed.isEmpty() || containsControlOrWhitespace(trimmed)) {
            return false;
        }
        final URI uri;
        final URL url;
        try {
            uri = new URI(trimmed);
            url = new URL(trimmed);
        } catch (Exception malformed) {
            return false;
        }
        String scheme = uri.getScheme();
        String host = uri.getHost();
        if (scheme == null || host == null || host.isEmpty()) {
            return false;
        }
        if (uri.getUserInfo() != null || url.getUserInfo() != null) {
            return false;
        }
        String urlHost = url.getHost();
        if (urlHost == null || !host.equalsIgnoreCase(urlHost)) {
            return false;
        }
        int port = uri.getPort();
        if (port != -1 && (port < 1 || port > 65535)) {
            return false;
        }
        String lowerScheme = scheme.toLowerCase(Locale.US);
        String lowerHost = host.toLowerCase(Locale.US);
        if ("https".equals(lowerScheme)) {
            return isValidHostChars(lowerHost);
        }
        if ("http".equals(lowerScheme)) {
            return "127.0.0.1".equals(lowerHost) || "localhost".equals(lowerHost);
        }
        return false;
    }

    public static boolean isLoopbackEndpoint(String rawUrl) {
        if (!isAllowedEndpoint(rawUrl)) {
            return false;
        }
        try {
            URI uri = new URI(rawUrl.trim());
            String host = uri.getHost();
            if (host == null) {
                return false;
            }
            String lower = host.toLowerCase(Locale.US);
            return "127.0.0.1".equals(lower) || "localhost".equals(lower);
        } catch (Exception ignored) {
            return false;
        }
    }

    /** Builds the GER cleanup system instruction tailored to the active Gboard layout mode. */
    public static String buildSystemPrompt(int activeLayoutMode, String customPrompt) {
        StringBuilder sb = new StringBuilder(320);
        sb.append("You are an ASR dictation cleanup filter for Bangladeshi Bangla and English. ");
        sb.append("Fix speech-recognition homophones, spacing, and punctuation while keeping the speaker's exact meaning. ");
        if (activeLayoutMode == LAYOUT_ALL_BANGLA) {
            sb.append("Active keyboard is All Bangla: write natural Bangladeshi Bengali Unicode script (বাংলা) with Bangla punctuation (।, ?, ,). ");
        } else if (activeLayoutMode == LAYOUT_MIXED_BN_EN) {
            sb.append("Active keyboard is Mixed Bangla + English: keep Bangla words in Bengali Unicode and natural English loanwords/tech terms in English spelling. ");
        } else if (activeLayoutMode == LAYOUT_ENGLISH_LATIN) {
            sb.append("Active keyboard is English / Latin: keep Latin script with clean English or Banglish spelling and punctuation. ");
        } else {
            sb.append("Preserve the speaker's script (Bengali, English, or natural code-switching). ");
        }
        sb.append("Do not answer questions, do not add explanations, and do not use markdown or code fences. ");
        sb.append("Return ONLY the corrected text.");
        String extra = sanitizeCustomPrompt(customPrompt);
        if (!extra.isEmpty()) {
            sb.append(" User preference: ").append(extra);
        }
        return sb.toString();
    }

    /** Builds a Google Gemini {@code generateContent} JSON request body. */
    public static String buildGeminiRequestBody(String committedText, int activeLayoutMode) {
        return buildGeminiRequestBody(committedText, activeLayoutMode, null);
    }

    /** Builds a Google Gemini {@code generateContent} JSON request body with optional guidance. */
    public static String buildGeminiRequestBody(
            String committedText, int activeLayoutMode, String customPrompt) {
        try {
            JSONObject root = new JSONObject();

            JSONObject sysPart = new JSONObject();
            sysPart.put("text", buildSystemPrompt(activeLayoutMode, customPrompt));
            JSONArray sysParts = new JSONArray();
            sysParts.put(sysPart);
            JSONObject sysInstruction = new JSONObject();
            sysInstruction.put("parts", sysParts);
            root.put("systemInstruction", sysInstruction);

            JSONObject userPart = new JSONObject();
            userPart.put("text", committedText == null ? "" : committedText);
            JSONArray userParts = new JSONArray();
            userParts.put(userPart);
            JSONObject userContent = new JSONObject();
            userContent.put("role", "user");
            userContent.put("parts", userParts);
            JSONArray contents = new JSONArray();
            contents.put(userContent);
            root.put("contents", contents);

            JSONObject genConfig = new JSONObject();
            genConfig.put("temperature", 0.1);
            genConfig.put("maxOutputTokens", 512);
            root.put("generationConfig", genConfig);

            return root.toString();
        } catch (JSONException e) {
            throw new IllegalStateException("Failed to build Gemini JSON body", e);
        }
    }

    /** Parses the candidate text from a Gemini {@code generateContent} JSON response. */
    public static String parseGeminiResponse(String responseJson) {
        if (responseJson == null || responseJson.trim().isEmpty()) {
            return null;
        }
        try {
            JSONObject root = new JSONObject(responseJson);
            JSONArray candidates = root.optJSONArray("candidates");
            if (candidates == null || candidates.length() == 0) {
                return null;
            }
            JSONObject first = candidates.optJSONObject(0);
            if (first == null) {
                return null;
            }
            JSONObject content = first.optJSONObject("content");
            if (content == null) {
                return null;
            }
            JSONArray parts = content.optJSONArray("parts");
            if (parts == null || parts.length() == 0) {
                return null;
            }
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < parts.length(); i++) {
                JSONObject part = parts.optJSONObject(i);
                if (part == null) {
                    continue;
                }
                String text = part.optString("text", "");
                if (!text.isEmpty()) {
                    sb.append(text);
                }
            }
            String normalized = normalizeNfcTrimmed(sb.toString());
            return normalized.isEmpty() ? null : normalized;
        } catch (JSONException ignored) {
            return null;
        }
    }

    /** Builds an OpenAI-compatible {@code /v1/chat/completions} JSON request body. */
    public static String buildOpenAiRequestBody(
            String model, String committedText, int activeLayoutMode) {
        return buildOpenAiRequestBody(model, committedText, activeLayoutMode, null);
    }

    /** Builds an OpenAI-compatible {@code /v1/chat/completions} JSON request body. */
    public static String buildOpenAiRequestBody(
            String model, String committedText, int activeLayoutMode, String customPrompt) {
        try {
            String resolvedModel = (model == null || model.trim().isEmpty())
                    ? DEFAULT_OPENAI_COMPAT_MODEL
                    : model.trim();
            JSONObject root = new JSONObject();
            root.put("model", resolvedModel);
            root.put("temperature", 0.1);
            root.put("max_tokens", 512);

            JSONArray messages = new JSONArray();
            JSONObject sysMsg = new JSONObject();
            sysMsg.put("role", "system");
            sysMsg.put("content", buildSystemPrompt(activeLayoutMode, customPrompt));
            messages.put(sysMsg);

            JSONObject userMsg = new JSONObject();
            userMsg.put("role", "user");
            userMsg.put("content", committedText == null ? "" : committedText);
            messages.put(userMsg);

            root.put("messages", messages);
            return root.toString();
        } catch (JSONException e) {
            throw new IllegalStateException("Failed to build OpenAI-compatible JSON body", e);
        }
    }

    /** Parses the assistant message text from an OpenAI-compatible chat completions JSON response. */
    public static String parseOpenAiResponse(String responseJson) {
        if (responseJson == null || responseJson.trim().isEmpty()) {
            return null;
        }
        try {
            JSONObject root = new JSONObject(responseJson);
            JSONArray choices = root.optJSONArray("choices");
            if (choices == null || choices.length() == 0) {
                return null;
            }
            JSONObject first = choices.optJSONObject(0);
            if (first == null) {
                return null;
            }
            String text = "";
            JSONObject message = first.optJSONObject("message");
            if (message != null) {
                text = message.optString("content", "");
            }
            if (text.trim().isEmpty()) {
                text = first.optString("text", "");
            }
            String normalized = normalizeNfcTrimmed(text);
            return normalized.isEmpty() ? null : normalized;
        } catch (JSONException ignored) {
            return null;
        }
    }

    /**
     * Sanity guard on model refinement output:
     * <ul>
     *   <li>Both original and refined must be non-empty after trimming.</li>
     *   <li>Normalized to Unicode NFC before comparison.</li>
     *   <li>Length must stay within {@code [0.45x, 1.85x]} of original (with a small-string floor
     *       for very short phrases {@code <= 10} code points).</li>
     *   <li>Rejects markdown code fences and prompt-leakage / conversational wrapper phrases.</li>
     * </ul>
     */
    public static boolean isAcceptableRefinement(String original, String refined) {
        if (original == null || refined == null) {
            return false;
        }
        String origNorm = normalizeNfcTrimmed(original);
        String refNorm = normalizeNfcTrimmed(refined);
        if (origNorm.isEmpty() || refNorm.isEmpty()) {
            return false;
        }
        if (refNorm.contains("```") && !origNorm.contains("```")) {
            return false;
        }
        String origLower = origNorm.toLowerCase(Locale.US);
        String refLower = refNorm.toLowerCase(Locale.US);
        for (String marker : PROMPT_LEAKAGE_MARKERS) {
            if (refLower.contains(marker) && !origLower.contains(marker)) {
                return false;
            }
        }
        if (origNorm.indexOf('\n') < 0 && refNorm.indexOf('\n') >= 0) {
            int firstNl = refNorm.indexOf('\n');
            String firstLine = refLower.substring(0, firstNl).trim();
            for (String prefix : CONVERSATIONAL_PREFIXES) {
                if (firstLine.startsWith(prefix)) {
                    return false;
                }
            }
            if (firstLine.endsWith(":")) {
                return false;
            }
        }
        int origLen = origNorm.codePointCount(0, origNorm.length());
        int refLen = refNorm.codePointCount(0, refNorm.length());
        int minLen = Math.max(1, (int) Math.floor(origLen * MIN_LENGTH_RATIO));
        int maxLen = (int) Math.ceil(origLen * MAX_LENGTH_RATIO);
        if (origLen <= SMALL_STRING_THRESHOLD) {
            maxLen = Math.max(maxLen, origLen + SMALL_STRING_EXTRA_CHARS);
        }
        return refLen >= minLen && refLen <= maxLen;
    }

    /**
     * Synchronously calls the configured BYOK / Neural GER endpoint and validates the result.
     * Returns an NFC-normalized refined string preserving edge whitespace, or {@code null} on
     * any validation failure, network error, or rejected refinement.
     */
    public static String refineSync(
            String committedText, int activeLayoutMode, Config cfg) {
        HttpTransport transport = transportOverrideForTesting != null
                ? transportOverrideForTesting
                : DEFAULT_TRANSPORT;
        return refineSync(committedText, activeLayoutMode, cfg, transport);
    }

    /** Synchronously calls the configured provider via an explicit {@link HttpTransport}. */
    public static String refineSync(
            String committedText,
            int activeLayoutMode,
            Config cfg,
            HttpTransport transport) {
        if (cfg == null || !cfg.enabled || transport == null) {
            return null;
        }
        if (committedText == null || committedText.trim().isEmpty()) {
            return null;
        }
        String endpoint = cfg.resolveEndpointUrl();
        if (!isAllowedEndpoint(endpoint)) {
            return null;
        }
        boolean loopback = isLoopbackEndpoint(endpoint);
        if (!loopback && cfg.apiKey.isEmpty()) {
            return null;
        }
        Map<String, String> headers = new LinkedHashMap<String, String>();
        final String requestBody;
        if (PROVIDER_OPENAI_COMPAT.equals(cfg.provider)) {
            if (!cfg.apiKey.isEmpty()) {
                headers.put("Authorization", "Bearer " + cfg.apiKey);
            }
            requestBody = buildOpenAiRequestBody(
                    cfg.model, committedText.trim(), activeLayoutMode, cfg.customPrompt);
        } else {
            if (!cfg.apiKey.isEmpty()) {
                headers.put("x-goog-api-key", cfg.apiKey);
            }
            requestBody = buildGeminiRequestBody(
                    committedText.trim(), activeLayoutMode, cfg.customPrompt);
        }

        final HttpResponse response;
        try {
            response = transport.postJson(
                    endpoint,
                    Collections.unmodifiableMap(headers),
                    requestBody,
                    CONNECT_TIMEOUT_MS,
                    cfg.timeoutMs);
        } catch (IOException networkErr) {
            Log.w(TAG, "BYOK cleanup request failed (" + networkErr.getClass().getSimpleName() + ")");
            return null;
        }
        if (response == null || response.statusCode < 200 || response.statusCode >= 300) {
            int status = response == null ? -1 : response.statusCode;
            Log.w(TAG, "BYOK cleanup HTTP status " + status);
            return null;
        }
        String parsed = PROVIDER_OPENAI_COMPAT.equals(cfg.provider)
                ? parseOpenAiResponse(response.body)
                : parseGeminiResponse(response.body);
        if (parsed == null || !isAcceptableRefinement(committedText, parsed)) {
            return null;
        }
        return preserveSingleEdgeSpaces(committedText, parsed);
    }

    /**
     * Atomically replaces {@code committedText} immediately before the cursor with
     * {@code refinedText}. Declines safely if an active text selection exists or if the text
     * before the caret no longer equals {@code committedText}.
     */
    public static boolean applyAtomicPostCommitReplacement(
            InputConnection ic, String committedText, String refinedText) {
        if (ic == null
                || committedText == null
                || committedText.isEmpty()
                || refinedText == null
                || refinedText.isEmpty()) {
            return false;
        }
        String normalizedRefined = Normalizer.normalize(refinedText, Normalizer.Form.NFC);
        if (committedText.equals(normalizedRefined)) {
            return false;
        }
        if (!isAcceptableRefinement(committedText, normalizedRefined)) {
            return false;
        }
        CharSequence selected = ic.getSelectedText(0);
        if (selected != null && selected.length() > 0) {
            return false;
        }
        CharSequence before = ic.getTextBeforeCursor(committedText.length(), 0);
        if (before == null || !committedText.equals(before.toString())) {
            return false;
        }
        ic.beginBatchEdit();
        try {
            boolean deleted = ic.deleteSurroundingText(committedText.length(), 0);
            if (!deleted) {
                return false;
            }
            return ic.commitText(normalizedRefined, 1);
        } finally {
            ic.endBatchEdit();
        }
    }

    /**
     * Schedules a non-blocking post-commit BYOK / Neural GER refinement on a bounded single-thread
     * daemon executor, then atomically updates the editor on the main thread if the caret and
     * active field are still intact.
     *
     * @return {@code true} if the refinement job was scheduled, {@code false} if skipped
     *         (disabled, sensitive/incognito field, invalid endpoint, or missing credentials).
     */
    public static boolean schedulePostCommitRefine(
            Context ctx,
            InputMethodService ims,
            EditorInfo info,
            String committedText,
            int activeLayoutMode,
            Config cfg) {
        return schedulePostCommitRefine(
                ctx, ims, info, committedText, activeLayoutMode, cfg, null);
    }

    /** Schedules post-commit refinement with an optional completion callback. */
    public static boolean schedulePostCommitRefine(
            Context ctx,
            final InputMethodService ims,
            final EditorInfo info,
            final String committedText,
            final int activeLayoutMode,
            final Config cfg,
            final RefineCallback callback) {
        if (ims == null || cfg == null || !cfg.enabled) {
            notifyCallback(callback, false, null, "disabled");
            return false;
        }
        if (RamblerTextPipeline.isSensitiveOrIncognitoField(info)) {
            notifyCallback(callback, false, null, "sensitive_or_incognito");
            return false;
        }
        if (committedText == null || committedText.trim().isEmpty()) {
            notifyCallback(callback, false, null, "empty_text");
            return false;
        }
        String endpoint = cfg.resolveEndpointUrl();
        if (!isAllowedEndpoint(endpoint)) {
            notifyCallback(callback, false, null, "disallowed_endpoint");
            return false;
        }
        if (!isLoopbackEndpoint(endpoint) && cfg.apiKey.isEmpty()) {
            notifyCallback(callback, false, null, "missing_api_key");
            return false;
        }

        final long token = GENERATION.incrementAndGet();
        final HttpTransport transport = transportOverrideForTesting != null
                ? transportOverrideForTesting
                : DEFAULT_TRANSPORT;
        final Executor executor = executorOverrideForTesting != null
                ? executorOverrideForTesting
                : DEFAULT_EXECUTOR;
        final Handler mainHandler = new Handler(Looper.getMainLooper());

        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (GENERATION.get() != token) {
                    postCallback(mainHandler, callback, false, null, "superseded");
                    return;
                }
                if (RamblerTextPipeline.isSensitiveOrIncognitoField(info)) {
                    postCallback(mainHandler, callback, false, null, "sensitive_or_incognito");
                    return;
                }
                final String refined = refineSync(committedText, activeLayoutMode, cfg, transport);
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
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (GENERATION.get() != token) {
                            notifyCallback(callback, false, null, "superseded");
                            return;
                        }
                        EditorInfo liveInfo = ims.getCurrentInputEditorInfo();
                        if (RamblerTextPipeline.isSensitiveOrIncognitoField(info)
                                || liveInfo == null
                                || RamblerTextPipeline.isSensitiveOrIncognitoField(liveInfo)
                                || !isSameEditorField(info, liveInfo)) {
                            notifyCallback(callback, false, null, "field_changed_or_sensitive");
                            return;
                        }
                        InputConnection ic = ims.getCurrentInputConnection();
                        boolean applied = applyAtomicPostCommitReplacement(
                                ic, committedText, refined);
                        notifyCallback(
                                callback,
                                applied,
                                applied ? refined : null,
                                applied ? "replaced" : "caret_or_selection_changed");
                    }
                });
            }
        });
        return true;
    }

    static String sanitizeHeaderToken(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(trimmed.length());
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c == '\r' || c == '\n' || c < 0x20 || c == 0x7f) {
                continue;
            }
            sb.append(c);
        }
        return sb.toString();
    }

    static boolean isSameEditorField(EditorInfo expected, EditorInfo current) {
        if (expected == null || current == null) {
            return expected == current;
        }
        if (expected == current) {
            return true;
        }
        String pkgA = expected.packageName == null ? "" : expected.packageName;
        String pkgB = current.packageName == null ? "" : current.packageName;
        return pkgA.equals(pkgB)
                && expected.fieldId == current.fieldId
                && expected.inputType == current.inputType;
    }

    private static void postCallback(
            Handler mainHandler,
            final RefineCallback callback,
            final boolean replaced,
            final String refinedText,
            final String reason) {
        if (callback == null) {
            return;
        }
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                notifyCallback(callback, replaced, refinedText, reason);
            }
        });
    }

    private static void notifyCallback(
            RefineCallback callback, boolean replaced, String refinedText, String reason) {
        if (callback != null) {
            try {
                callback.onComplete(replaced, refinedText, reason);
            } catch (Throwable ignored) {
            }
        }
    }

    private static String normalizeProvider(String raw) {
        if (raw == null) {
            return PROVIDER_GEMINI;
        }
        String lower = raw.trim().toLowerCase(Locale.US);
        if (PROVIDER_OPENAI_COMPAT.equals(lower)
                || "openai".equals(lower)
                || "groq".equals(lower)
                || "local".equals(lower)) {
            return PROVIDER_OPENAI_COMPAT;
        }
        return PROVIDER_GEMINI;
    }

    private static int clampTimeoutMs(int timeoutMs) {
        if (timeoutMs <= 0) {
            return DEFAULT_READ_TIMEOUT_MS;
        }
        return Math.max(MIN_READ_TIMEOUT_MS, Math.min(MAX_READ_TIMEOUT_MS, timeoutMs));
    }

    private static String sanitizeCustomPrompt(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim().replace('\r', ' ').replace('\n', ' ');
        if (trimmed.length() > MAX_CUSTOM_PROMPT_CHARS) {
            return trimmed.substring(0, MAX_CUSTOM_PROMPT_CHARS);
        }
        return trimmed;
    }

    private static String normalizeNfcTrimmed(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        return Normalizer.normalize(trimmed, Normalizer.Form.NFC);
    }

    private static String preserveSingleEdgeSpaces(String original, String refinedTrimmed) {
        boolean leadingSpace = !original.isEmpty() && original.charAt(0) == ' ';
        boolean trailingSpace = original.length() > 1
                && original.charAt(original.length() - 1) == ' ';
        StringBuilder sb = new StringBuilder(refinedTrimmed.length() + 2);
        if (leadingSpace) {
            sb.append(' ');
        }
        sb.append(refinedTrimmed);
        if (trailingSpace) {
            sb.append(' ');
        }
        return sb.toString();
    }

    private static boolean containsControlOrWhitespace(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c <= 0x20 || c == 0x7F) {
                return true;
            }
        }
        return false;
    }

    private static boolean isValidHostChars(String host) {
        if (host == null || host.isEmpty()) {
            return false;
        }
        char first = host.charAt(0);
        char last = host.charAt(host.length() - 1);
        if (first == '.' || first == '-' || last == '.' || last == '-') {
            return false;
        }
        for (int i = 0; i < host.length(); i++) {
            char c = host.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z')
                    || (c >= '0' && c <= '9')
                    || c == '.'
                    || c == '-'
                    || c == ':'
                    || c == '['
                    || c == ']';
            if (!ok) {
                return false;
            }
        }
        return true;
    }

    private static String urlEncodePathSegment(String segment) {
        try {
            return URLEncoder.encode(segment, "UTF-8").replace("+", "%20");
        } catch (UnsupportedEncodingException impossible) {
            return segment;
        }
    }

    private static String readCappedUtf8(InputStream stream, int maxBytes) throws IOException {
        if (stream == null) {
            return "";
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (InputStream in = new BufferedInputStream(stream)) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) {
                if (out.size() + n > maxBytes) {
                    int remaining = maxBytes - out.size();
                    if (remaining > 0) {
                        out.write(buf, 0, remaining);
                    }
                    break;
                }
                out.write(buf, 0, n);
            }
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }
}
