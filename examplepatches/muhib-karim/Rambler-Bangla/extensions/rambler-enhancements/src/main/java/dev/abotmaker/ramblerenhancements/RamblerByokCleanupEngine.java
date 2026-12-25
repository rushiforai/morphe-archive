/*
 * Tier 3B optional Neural GER / BYOK AI post-commit dictation cleanup engine.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.*;
import android.util.Log;
import android.view.inputmethod.*;
import org.json.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/** Tier 3B optional Neural GER / BYOK post-commit dictation cleanup engine (Gemini &amp; OpenAI-compatible/local endpoints). */
public final class RamblerByokCleanupEngine {
    private static final String TAG = "RamblerByokCleanup";
    public static final String PROVIDER_GEMINI = "gemini", PROVIDER_OPENAI_COMPAT = "openai_compat";
    public static final String DEFAULT_GEMINI_MODEL = "gemini-2.5-flash-lite", DEFAULT_GEMINI_BASE_URL = "https://generativelanguage.googleapis.com";
    public static final String DEFAULT_OPENAI_COMPAT_MODEL = "llama-3.3-70b-versatile", DEFAULT_OPENAI_COMPAT_ENDPOINT = "https://api.groq.com/openai/v1/chat/completions";
    public static final int CONNECT_TIMEOUT_MS = 1000, DEFAULT_READ_TIMEOUT_MS = 2500, MIN_READ_TIMEOUT_MS = 500, MAX_READ_TIMEOUT_MS = 15_000;
    public static final int LAYOUT_UNKNOWN = 0, LAYOUT_ALL_BANGLA = 1, LAYOUT_MIXED_BN_EN = 2, LAYOUT_ENGLISH_LATIN = 3;

    private static final int MAX_RESPONSE_BYTES = 256 * 1024, MAX_CUSTOM_PROMPT_CHARS = 400, SMALL_STRING_THRESHOLD = 10, SMALL_STRING_EXTRA_CHARS = 6;
    private static final double MIN_LENGTH_RATIO = 0.45, MAX_LENGTH_RATIO = 1.85;
    private static final String[] PROMPT_LEAKAGE_MARKERS = {
            "here is the corrected", "here's the corrected", "here is the cleaned", "here's the cleaned",
            "corrected text:", "cleaned text:", "revised text:", "refined text:", "output only the corrected",
            "system instruction", "as an ai", "as a language model", "i cannot fulfill", "i can't fulfill",
            "i'm sorry, but", "sure, here", "certainly, here"
    };
    private static final String[] CONVERSATIONAL_PREFIXES = {"sure:", "sure!", "certainly:", "certainly!", "here:", "output:", "result:"};
    private static final AtomicLong GENERATION = new AtomicLong(0L);
    private static final AtomicInteger WORKER_SEQ = new AtomicInteger(1);
    private static final ThreadPoolExecutor DEFAULT_EXECUTOR = createBoundedExecutor();
    private static volatile Executor executorOverrideForTesting;
    private static volatile HttpTransport transportOverrideForTesting;

    public static final class Config {
        public final boolean enabled;
        public final String provider, apiKey, model, endpointUrl, customPrompt;
        public final int timeoutMs;

        public Config(boolean enabled, String provider, String apiKey, String model, String endpointUrl, int timeoutMs, String customPrompt) {
            this.enabled = enabled; this.provider = normalizeProvider(provider); this.apiKey = sanitizeHeaderToken(apiKey);
            String defModel = PROVIDER_OPENAI_COMPAT.equals(this.provider) ? DEFAULT_OPENAI_COMPAT_MODEL : DEFAULT_GEMINI_MODEL;
            String tm = model == null ? "" : model.trim();
            this.model = tm.isEmpty() ? defModel : tm;
            this.endpointUrl = endpointUrl == null ? "" : endpointUrl.trim();
            this.timeoutMs = clampTimeoutMs(timeoutMs); this.customPrompt = sanitizeCustomPrompt(customPrompt);
        }
        public Config(boolean enabled, String provider, String apiKey, String model, String endpointUrl, int timeoutMs) {
            this(enabled, provider, apiKey, model, endpointUrl, timeoutMs, null);
        }
        public static Config forGemini(String apiKey, String model, int timeoutMs) { return new Config(true, PROVIDER_GEMINI, apiKey, model, "", timeoutMs, null); }
        public static Config forOpenAiCompat(String ep, String apiKey, String model, int timeoutMs) { return new Config(true, PROVIDER_OPENAI_COMPAT, apiKey, model, ep, timeoutMs, null); }
        public String resolveEndpointUrl() {
            return PROVIDER_OPENAI_COMPAT.equals(provider) ? (endpointUrl.isEmpty() ? DEFAULT_OPENAI_COMPAT_ENDPOINT : endpointUrl)
                    : resolveGeminiGenerateUrl(endpointUrl, model);
        }
    }

    public static final class HttpResponse {
        public final int statusCode; public final String body;
        public HttpResponse(int statusCode, String body) { this.statusCode = statusCode; this.body = body == null ? "" : body; }
    }
    public interface HttpTransport { HttpResponse postJson(String url, Map<String, String> headers, String jsonBody, int connectMs, int readMs) throws IOException; }
    public interface RefineCallback { void onComplete(boolean replaced, String refinedText, String reason); }

    private static final HttpTransport DEFAULT_TRANSPORT = (url, headers, jsonBody, connectMs, readMs) -> executeHttpPost(
            url, headers, "application/json; charset=UTF-8", jsonBody == null ? new byte[0] : jsonBody.getBytes(StandardCharsets.UTF_8),
            Math.max(100, connectMs), Math.max(100, readMs), "Blocked disallowed cleanup endpoint.");

    private RamblerByokCleanupEngine() {}

    static HttpResponse executeHttpPost(String url, Map<String, String> headers, String contentType, byte[] payload,
            int connectTimeoutMs, int readTimeoutMs, String blockedMessage) throws IOException {
        if (!isAllowedEndpoint(url)) throw new IOException(blockedMessage);
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setInstanceFollowRedirects(false); conn.setRequestMethod("POST");
        conn.setConnectTimeout(connectTimeoutMs); conn.setReadTimeout(readTimeoutMs); conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", contentType); conn.setRequestProperty("Accept", "application/json");
        conn.setRequestProperty("User-Agent", "Rambler-Bangla");
        if (headers != null) headers.forEach((k, v) -> { if (k != null && v != null) conn.setRequestProperty(k, v); });
        byte[] body = payload == null ? new byte[0] : payload;
        conn.setFixedLengthStreamingMode(body.length);
        try {
            try (OutputStream out = conn.getOutputStream()) { out.write(body); out.flush(); }
            int code = conn.getResponseCode();
            return new HttpResponse(code, readCappedUtf8(code >= 400 ? conn.getErrorStream() : conn.getInputStream(), MAX_RESPONSE_BYTES));
        } finally { conn.disconnect(); }
    }

    static HttpResponse executeHttpGet(String url, Map<String, String> headers,
            int connectTimeoutMs, int readTimeoutMs, String blockedMessage) throws IOException {
        if (!isAllowedEndpoint(url)) throw new IOException(blockedMessage);
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setInstanceFollowRedirects(false); conn.setRequestMethod("GET");
        conn.setConnectTimeout(connectTimeoutMs); conn.setReadTimeout(readTimeoutMs);
        conn.setRequestProperty("Accept", "application/json");
        conn.setRequestProperty("User-Agent", "Rambler-Bangla");
        if (headers != null) headers.forEach((k, v) -> { if (k != null && v != null) conn.setRequestProperty(k, v); });
        try {
            int code = conn.getResponseCode();
            return new HttpResponse(code, readCappedUtf8(code >= 400 ? conn.getErrorStream() : conn.getInputStream(), MAX_RESPONSE_BYTES));
        } finally { conn.disconnect(); }
    }

    static String resolveGeminiGenerateUrl(String endpointOverride, String model) {
        String encoded = urlEncodePathSegment(model), trimmed = endpointOverride == null ? "" : endpointOverride.trim();
        if (trimmed.contains(":generateContent")) return trimmed;
        String base = trimmed.isEmpty() ? DEFAULT_GEMINI_BASE_URL : (trimmed.endsWith("/") ? trimmed.substring(0, trimmed.length() - 1) : trimmed);
        return base + "/v1beta/models/" + encoded + ":generateContent";
    }

    private static ThreadPoolExecutor createBoundedExecutor() {
        ThreadPoolExecutor exec = new ThreadPoolExecutor(1, 1, 30L, TimeUnit.SECONDS, new LinkedBlockingQueue<>(4),
                r -> { Thread t = new Thread(r, "rambler-byok-ger-" + WORKER_SEQ.getAndIncrement()); t.setDaemon(true); return t; },
                new ThreadPoolExecutor.DiscardOldestPolicy());
        exec.allowCoreThreadTimeOut(true);
        return exec;
    }

    public static HttpTransport defaultHttpTransport() { return DEFAULT_TRANSPORT; }
    static void setHttpTransportForTesting(HttpTransport t) { transportOverrideForTesting = t; }
    static void setExecutorForTesting(Executor e) { executorOverrideForTesting = e; }
    static void resetForTesting() { GENERATION.incrementAndGet(); transportOverrideForTesting = null; executorOverrideForTesting = null; }
    public static void cancelPending() { GENERATION.incrementAndGet(); }

    public static boolean isAllowedEndpoint(String rawUrl) {
        if (rawUrl == null) return false;
        String trimmed = rawUrl.trim();
        if (trimmed.isEmpty() || containsControlOrWhitespace(trimmed)) return false;
        try {
            URI uri = new URI(trimmed); URL url = new URL(trimmed);
            String scheme = uri.getScheme(), host = uri.getHost(), urlHost = url.getHost(); int port = uri.getPort();
            if (scheme == null || host == null || host.isEmpty() || uri.getUserInfo() != null || url.getUserInfo() != null
                    || urlHost == null || !host.equalsIgnoreCase(urlHost) || (port != -1 && (port < 1 || port > 65535))) return false;
            String lowerHost = host.toLowerCase(Locale.US);
            return "https".equalsIgnoreCase(scheme) ? isValidHostChars(lowerHost) : ("http".equalsIgnoreCase(scheme) && isLoopbackHost(lowerHost));
        } catch (Exception ignored) { return false; }
    }

    public static boolean isLoopbackEndpoint(String rawUrl) {
        if (!isAllowedEndpoint(rawUrl)) return false;
        try { String host = new URI(rawUrl.trim()).getHost(); return host != null && isLoopbackHost(host.toLowerCase(Locale.US)); }
        catch (Exception ignored) { return false; }
    }
    private static boolean isLoopbackHost(String host) { return "127.0.0.1".equals(host) || "localhost".equals(host); }

    public static String buildSystemPrompt(int activeLayoutMode, String customPrompt) {
        String layoutRule = switch (activeLayoutMode) {
            case LAYOUT_ALL_BANGLA -> "Active keyboard is All Bangla: write natural Bangladeshi Bengali Unicode script (বাংলা) with Bangla punctuation (।, ?, ,). ";
            case LAYOUT_MIXED_BN_EN -> "Active keyboard is Mixed Bangla + English: keep Bangla words in Bengali Unicode and natural English loanwords/tech terms in English spelling. ";
            case LAYOUT_ENGLISH_LATIN -> "Active keyboard is English / Latin: keep Latin script with clean English or Banglish spelling and punctuation. ";
            default -> "Preserve the speaker's script (Bengali, English, or natural code-switching). ";
        };
        String base = "You are an ASR dictation cleanup filter for Bangladeshi Bangla and English. Fix speech-recognition homophones, spacing, and punctuation while keeping the speaker's exact meaning. "
                + layoutRule + "Do not answer questions, do not add explanations, and do not use markdown or code fences. Return ONLY the corrected text.";
        String extra = sanitizeCustomPrompt(customPrompt);
        return extra.isEmpty() ? base : base + " User preference: " + extra;
    }

    public static String buildGeminiRequestBody(String text, int mode) { return buildGeminiRequestBody(text, mode, null); }
    public static String buildGeminiRequestBody(String committedText, int activeLayoutMode, String customPrompt) {
        try {
            return new JSONObject()
                    .put("systemInstruction", new JSONObject().put("parts", new JSONArray().put(new JSONObject().put("text", buildSystemPrompt(activeLayoutMode, customPrompt)))))
                    .put("contents", new JSONArray().put(new JSONObject().put("role", "user").put("parts", new JSONArray().put(new JSONObject().put("text", committedText == null ? "" : committedText)))))
                    .put("generationConfig", new JSONObject().put("temperature", 0.1).put("maxOutputTokens", 512)).toString();
        } catch (JSONException e) { throw new IllegalStateException("Failed to build Gemini JSON body", e); }
    }

    public static String parseGeminiResponse(String responseJson) {
        if (responseJson == null || responseJson.trim().isEmpty()) return null;
        try {
            JSONArray cands = new JSONObject(responseJson).optJSONArray("candidates");
            JSONObject first = (cands != null && cands.length() > 0) ? cands.optJSONObject(0) : null, content = first != null ? first.optJSONObject("content") : null;
            JSONArray parts = content != null ? content.optJSONArray("parts") : null;
            if (parts == null || parts.length() == 0) return null;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < parts.length(); i++) { JSONObject p = parts.optJSONObject(i); if (p != null) sb.append(p.optString("text", "")); }
            String norm = RamblerBanglaAiSettings.normalizeNfcTrimmed(sb.toString());
            return norm.isEmpty() ? null : norm;
        } catch (JSONException ignored) { return null; }
    }

    public static String buildOpenAiRequestBody(String model, String text, int mode) { return buildOpenAiRequestBody(model, text, mode, null); }
    public static String buildOpenAiRequestBody(String model, String committedText, int activeLayoutMode, String customPrompt) {
        try {
            String resolved = (model == null || model.trim().isEmpty()) ? DEFAULT_OPENAI_COMPAT_MODEL : model.trim();
            JSONArray msgs = new JSONArray().put(new JSONObject().put("role", "system").put("content", buildSystemPrompt(activeLayoutMode, customPrompt)))
                    .put(new JSONObject().put("role", "user").put("content", committedText == null ? "" : committedText));
            return new JSONObject().put("model", resolved).put("temperature", 0.1).put("max_tokens", 512).put("messages", msgs).toString();
        } catch (JSONException e) { throw new IllegalStateException("Failed to build OpenAI-compatible JSON body", e); }
    }

    public static String parseOpenAiResponse(String responseJson) {
        if (responseJson == null || responseJson.trim().isEmpty()) return null;
        try {
            JSONArray choices = new JSONObject(responseJson).optJSONArray("choices");
            JSONObject first = (choices != null && choices.length() > 0) ? choices.optJSONObject(0) : null;
            if (first == null) return null;
            JSONObject msg = first.optJSONObject("message");
            String text = msg != null ? msg.optString("content", "") : "";
            if (text.trim().isEmpty()) text = first.optString("text", "");
            String norm = RamblerBanglaAiSettings.normalizeNfcTrimmed(text);
            return norm.isEmpty() ? null : norm;
        } catch (JSONException ignored) { return null; }
    }

    public static boolean isAcceptableRefinement(String original, String refined) {
        if (original == null || refined == null) return false;
        String origNorm = RamblerBanglaAiSettings.normalizeNfcTrimmed(original), refNorm = RamblerBanglaAiSettings.normalizeNfcTrimmed(refined);
        if (origNorm.isEmpty() || refNorm.isEmpty() || (refNorm.contains("```") && !origNorm.contains("```"))) return false;
        String origLower = origNorm.toLowerCase(Locale.US), refLower = refNorm.toLowerCase(Locale.US);
        for (String marker : PROMPT_LEAKAGE_MARKERS) if (refLower.contains(marker) && !origLower.contains(marker)) return false;
        int firstNl = refNorm.indexOf('\n');
        if (origNorm.indexOf('\n') < 0 && firstNl >= 0) {
            String firstLine = refLower.substring(0, firstNl).trim();
            if (firstLine.endsWith(":")) return false;
            for (String p : CONVERSATIONAL_PREFIXES) if (firstLine.startsWith(p)) return false;
        }
        int origLen = origNorm.codePointCount(0, origNorm.length()), refLen = refNorm.codePointCount(0, refNorm.length());
        int minLen = Math.max(1, (int) Math.floor(origLen * MIN_LENGTH_RATIO)), maxLen = (int) Math.ceil(origLen * MAX_LENGTH_RATIO);
        if (origLen <= SMALL_STRING_THRESHOLD) maxLen = Math.max(maxLen, origLen + SMALL_STRING_EXTRA_CHARS);
        return refLen >= minLen && refLen <= maxLen;
    }

    public static String refineSync(String text, int mode, Config cfg) {
        return refineSync(text, mode, cfg, transportOverrideForTesting != null ? transportOverrideForTesting : DEFAULT_TRANSPORT);
    }

    public static String refineSync(String committedText, int activeLayoutMode, Config cfg, HttpTransport transport) {
        if (cfg == null || !cfg.enabled || transport == null || committedText == null || committedText.trim().isEmpty()) return null;
        String endpoint = cfg.resolveEndpointUrl();
        if (!isAllowedEndpoint(endpoint) || (!isLoopbackEndpoint(endpoint) && cfg.apiKey.isEmpty())) return null;
        boolean isOpenAi = PROVIDER_OPENAI_COMPAT.equals(cfg.provider);
        Map<String, String> headers = new LinkedHashMap<>();
        if (!cfg.apiKey.isEmpty()) headers.put(isOpenAi ? "Authorization" : "x-goog-api-key", isOpenAi ? "Bearer " + cfg.apiKey : cfg.apiKey);
        String body = isOpenAi ? buildOpenAiRequestBody(cfg.model, committedText.trim(), activeLayoutMode, cfg.customPrompt)
                : buildGeminiRequestBody(committedText.trim(), activeLayoutMode, cfg.customPrompt);
        final HttpResponse resp;
        try { resp = transport.postJson(endpoint, Collections.unmodifiableMap(headers), body, CONNECT_TIMEOUT_MS, cfg.timeoutMs); }
        catch (IOException err) { Log.w(TAG, "BYOK cleanup request failed (" + err.getClass().getSimpleName() + ")"); return null; }
        if (resp == null || resp.statusCode < 200 || resp.statusCode >= 300) { Log.w(TAG, "BYOK cleanup HTTP status " + (resp == null ? -1 : resp.statusCode)); return null; }
        String parsed = isOpenAi ? parseOpenAiResponse(resp.body) : parseGeminiResponse(resp.body);
        return (parsed != null && isAcceptableRefinement(committedText, parsed)) ? preserveSingleEdgeSpaces(committedText, parsed) : null;
    }

    public static boolean applyAtomicPostCommitReplacement(InputConnection ic, String committedText, String refinedText) {
        if (ic == null || committedText == null || committedText.isEmpty() || refinedText == null || refinedText.isEmpty()) return false;
        String norm = Normalizer.normalize(refinedText, Normalizer.Form.NFC);
        if (committedText.equals(norm) || !isAcceptableRefinement(committedText, norm)) return false;
        return replaceEditorTail(ic, committedText, norm);
    }

    /** Atomically replaces {@code expectedBefore} with {@code replacement} without same-language length-ratio guards. */
    public static boolean applyAtomicTextSwap(InputConnection ic, String expectedBefore, String replacement) {
        if (ic == null || expectedBefore == null || expectedBefore.isEmpty() || replacement == null || replacement.isEmpty()) return false;
        String norm = Normalizer.normalize(replacement, Normalizer.Form.NFC);
        if (expectedBefore.equals(norm)) return false;
        return replaceEditorTail(ic, expectedBefore, norm);
    }

    // Batch edits don't roll back a successful delete when the subsequent commit fails.
    // Select and recheck the exact suffix so commitText is the only text mutation.
    static boolean replaceEditorTail(InputConnection ic, String expectedBefore, String replacement) {
        CharSequence sel = ic.getSelectedText(0), before = ic.getTextBeforeCursor(expectedBefore.length(), 0);
        if ((sel != null && sel.length() > 0) || before == null || !expectedBefore.equals(before.toString())) return false;
        int end = cursorOffset(ic);
        if (end < expectedBefore.length()) return false;
        ic.beginBatchEdit();
        boolean selected = false, committed = false;
        try {
            ic.finishComposingText();
            selected = ic.setSelection(end - expectedBefore.length(), end);
            if (!selected) return false;
            CharSequence live = ic.getSelectedText(0);
            if (live == null || !expectedBefore.contentEquals(live)) return false;
            committed = ic.commitText(replacement, 1);
            return committed;
        } finally {
            try { if (selected && !committed) ic.setSelection(end, end); }
            finally { ic.endBatchEdit(); }
        }
    }

    private static int cursorOffset(InputConnection ic) {
        if (Build.VERSION.SDK_INT >= 31) {
            SurroundingText around = ic.getSurroundingText(0, 0, 0);
            if (around != null && around.getOffset() >= 0) {
                return around.getSelectionStart() == around.getSelectionEnd()
                        ? around.getOffset() + around.getSelectionStart() : -1;
            }
        }
        ExtractedTextRequest request = new ExtractedTextRequest();
        request.hintMaxChars = 1;
        ExtractedText extracted = ic.getExtractedText(request, 0);
        if (extracted == null || extracted.startOffset < 0 || extracted.selectionStart < 0
                || extracted.selectionStart != extracted.selectionEnd) return -1;
        return extracted.startOffset + extracted.selectionStart;
    }

    public static boolean schedulePostCommitRefine(Context ctx, InputMethodService ims, EditorInfo info, String text, int mode, Config cfg) {
        return schedulePostCommitRefine(ctx, ims, info, text, mode, cfg, null);
    }

    public static boolean schedulePostCommitRefine(Context ctx, InputMethodService ims, EditorInfo info, String committedText, int activeLayoutMode, Config cfg, RefineCallback callback) {
        String reject = validateScheduleRequest(ims, info, committedText, cfg);
        if (reject != null) { notifyCallback(callback, false, null, reject); return false; }
        long token = GENERATION.incrementAndGet();
        HttpTransport tx = transportOverrideForTesting != null ? transportOverrideForTesting : DEFAULT_TRANSPORT;
        Executor exec = executorOverrideForTesting != null ? executorOverrideForTesting : DEFAULT_EXECUTOR;
        Handler h = new Handler(Looper.getMainLooper());
        exec.execute(() -> {
            if (GENERATION.get() != token) { postCb(h, callback, false, null, "superseded"); return; }
            if (RamblerTextPipeline.isSensitiveOrIncognitoField(info)) { postCb(h, callback, false, null, "sensitive_or_incognito"); return; }
            String refined = refineSync(committedText, activeLayoutMode, cfg, tx);
            if (GENERATION.get() != token) { postCb(h, callback, false, null, "superseded"); return; }
            if (refined == null) { postCb(h, callback, false, null, "no_acceptable_refinement"); return; }
            if (committedText.equals(refined)) { postCb(h, callback, false, refined, "unchanged"); return; }
            h.post(() -> {
                if (GENERATION.get() != token) { notifyCallback(callback, false, null, "superseded"); return; }
                EditorInfo live = ims.getCurrentInputEditorInfo();
                if (RamblerTextPipeline.isSensitiveOrIncognitoField(info) || live == null || RamblerTextPipeline.isSensitiveOrIncognitoField(live) || !isSameEditorField(info, live)) {
                    notifyCallback(callback, false, null, "field_changed_or_sensitive"); return;
                }
                boolean applied = applyAtomicPostCommitReplacement(ims.getCurrentInputConnection(), committedText, refined);
                notifyCallback(callback, applied, applied ? refined : null, applied ? "replaced" : "caret_or_selection_changed");
            });
        });
        return true;
    }

    private static String validateScheduleRequest(InputMethodService ims, EditorInfo info, String text, Config cfg) {
        if (ims == null || cfg == null || !cfg.enabled) return "disabled";
        if (RamblerTextPipeline.isSensitiveOrIncognitoField(info)) return "sensitive_or_incognito";
        if (text == null || text.trim().isEmpty()) return "empty_text";
        String ep = cfg.resolveEndpointUrl();
        if (!isAllowedEndpoint(ep)) return "disallowed_endpoint";
        return (!isLoopbackEndpoint(ep) && cfg.apiKey.isEmpty()) ? "missing_api_key" : null;
    }

    static String sanitizeHeaderToken(String raw) {
        if (raw == null) return "";
        String t = raw.trim(); if (t.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(t.length());
        for (int i = 0; i < t.length(); i++) { char c = t.charAt(i); if (c != '\r' && c != '\n' && c >= 0x20 && c != 0x7f) sb.append(c); }
        return sb.toString();
    }
    static boolean isSameEditorField(EditorInfo a, EditorInfo b) {
        if (a == null || b == null) return a == b;
        if (a == b) return true;
        return (a.packageName == null ? "" : a.packageName).equals(b.packageName == null ? "" : b.packageName) && a.fieldId == b.fieldId && a.inputType == b.inputType;
    }
    private static void postCb(Handler h, RefineCallback cb, boolean r, String t, String rs) { if (cb != null) h.post(() -> notifyCallback(cb, r, t, rs)); }
    private static void notifyCallback(RefineCallback cb, boolean r, String t, String rs) { if (cb != null) try { cb.onComplete(r, t, rs); } catch (Throwable ignored) {} }
    private static String normalizeProvider(String raw) {
        if (raw == null) return PROVIDER_GEMINI;
        return switch (raw.trim().toLowerCase(Locale.US)) { case PROVIDER_OPENAI_COMPAT, "openai", "groq", "local" -> PROVIDER_OPENAI_COMPAT; default -> PROVIDER_GEMINI; };
    }
    private static int clampTimeoutMs(int ms) { return ms <= 0 ? DEFAULT_READ_TIMEOUT_MS : Math.max(MIN_READ_TIMEOUT_MS, Math.min(MAX_READ_TIMEOUT_MS, ms)); }
    private static String sanitizeCustomPrompt(String raw) {
        if (raw == null) return "";
        String t = raw.trim().replace('\r', ' ').replace('\n', ' ');
        return t.length() > MAX_CUSTOM_PROMPT_CHARS ? t.substring(0, MAX_CUSTOM_PROMPT_CHARS) : t;
    }
    private static String preserveSingleEdgeSpaces(String orig, String trimmed) {
        return ((!orig.isEmpty() && orig.charAt(0) == ' ') ? " " : "") + trimmed + ((orig.length() > 1 && orig.charAt(orig.length() - 1) == ' ') ? " " : "");
    }
    private static boolean containsControlOrWhitespace(String s) { for (int i = 0; i < s.length(); i++) if (s.charAt(i) <= 0x20 || s.charAt(i) == 0x7F) return true; return false; }
    private static boolean isValidHostChars(String h) {
        if (h == null || h.isEmpty()) return false;
        char f = h.charAt(0), l = h.charAt(h.length() - 1);
        if (f == '.' || f == '-' || l == '.' || l == '-') return false;
        for (int i = 0; i < h.length(); i++) { char c = h.charAt(i); if (!((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '.' || c == '-' || c == ':' || c == '[' || c == ']')) return false; }
        return true;
    }
    private static String urlEncodePathSegment(String s) { try { return URLEncoder.encode(s, "UTF-8").replace("+", "%20"); } catch (UnsupportedEncodingException e) { return s; } }
    private static String readCappedUtf8(InputStream stream, int maxBytes) throws IOException {
        if (stream == null) return "";
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (InputStream in = new BufferedInputStream(stream)) {
            byte[] buf = new byte[4096];
            for (int n; (n = in.read(buf)) != -1; ) {
                if (out.size() + n > maxBytes) { int rem = maxBytes - out.size(); if (rem > 0) out.write(buf, 0, rem); break; }
                out.write(buf, 0, n);
            }
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }
}
