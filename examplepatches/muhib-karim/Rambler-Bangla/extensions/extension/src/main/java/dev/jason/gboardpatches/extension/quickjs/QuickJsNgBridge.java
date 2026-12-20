package dev.jason.gboardpatches.extension.quickjs;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.*;
import javax.net.ssl.*;
import org.json.*;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSettings;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeStorage;

public final class QuickJsNgBridge {
    public static final String INTERNAL_UI_CHOICE_PREFIX = "\u0000__rambler_ui_choice__:";
    private static final int DEFAULT_HTTP_RESPONSE_LIMIT_BYTES = GboardTopRowSwipeSettings.DEFAULT_RESPONSE_BODY_LIMIT_BYTES;
    private static final int DEFAULT_MEMORY_LIMIT_BYTES = GboardTopRowSwipeSettings.DEFAULT_MEMORY_LIMIT_BYTES;
    private static final int DEFAULT_MAX_STACK_BYTES = GboardTopRowSwipeSettings.DEFAULT_MAX_STACK_BYTES;
    private static final String DEFAULT_ACCEPT_HEADER = "*/*", DEFAULT_USER_AGENT = "GboardPatches-QuickJS/1",
            DEFAULT_TEXT_BODY_CONTENT_TYPE = "text/plain; charset=utf-8";
    private static final int MAX_RAW_HTTP_LINE_BYTES = 16 * 1024, MAX_RAW_HTTP_HEADER_COUNT = 128, MAX_RAW_HTTP_HEADER_BYTES = 64 * 1024;
    static final int MAX_HTTP_TIMEOUT_MS = GboardTopRowSwipeSettings.MAX_TIMEOUT_MS, MAX_HTTP_REDIRECTS = 5;

    private static final ThreadLocal<HostEnvironment> CURRENT_HOST = new ThreadLocal<>();
    private static final ThreadLocal<ExecutionScope> CURRENT_EXECUTION_SCOPE = new ThreadLocal<>();
    private static final ConcurrentHashMap<Object, ExecutionScope> ACTIVE_EXECUTION_SCOPES = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Thread, ActiveIoRegistration> ACTIVE_IO_CANCELLERS = new ConcurrentHashMap<>();

    public interface HostEnvironment {
        String getClipboard();
        boolean setClipboard(String text);
        String getTextBeforeCursor(int maxChars);
        String getTextAfterCursor(int maxChars);
        boolean deleteBeforeCursor(int count);
        boolean deleteAfterCursor(int count);
        boolean moveCursor(int offset);
        boolean commitText(String text);
        String storageGet(String key);
        void storageSet(String key, String value);
        boolean storageRemove(String key);
        void storageClear();
        String[] storageKeys();
        int[] storageInfo();
        default boolean showToast(String message) { throw new IllegalStateException("showToast host unavailable"); }
        default String getEditorInfoJson() { throw new IllegalStateException("getEditorInfo host unavailable"); }
        default String getAllText() { throw new IllegalStateException("getAllText host unavailable"); }
        default boolean replaceAllText(String text) { throw new IllegalStateException("replaceAllText host unavailable"); }
        default boolean performEditorAction(int actionId) { throw new IllegalStateException("performEditorAction host unavailable"); }
        default boolean selectAll() { throw new IllegalStateException("selectAll host unavailable"); }
        default boolean openUrl(String url) { throw new IllegalStateException("openUrl host unavailable"); }
        default String showSingleChoice(String title, String[] options, int defaultIndex) { throw new IllegalStateException("showSingleChoice host unavailable"); }
        default String[] showMultiChoice(String title, String[] options, int[] defaultSelectedIndices) { throw new IllegalStateException("showMultiChoice host unavailable"); }
    }

    private QuickJsNgBridge() {}

    public static NativeEvalResult nativeEvaluate(String script, long timeoutMs) {
        return nativeEvaluate(script, timeoutMs, DEFAULT_MEMORY_LIMIT_BYTES, DEFAULT_MAX_STACK_BYTES, DEFAULT_HTTP_RESPONSE_LIMIT_BYTES, null);
    }
    public static NativeEvalResult nativeEvaluate(String script, long timeoutMs, long memoryLimitBytes, long maxStackBytes, int responseBodyLimitBytes) {
        return nativeEvaluate(script, timeoutMs, memoryLimitBytes, maxStackBytes, responseBodyLimitBytes, null);
    }
    public static NativeEvalResult nativeEvaluate(String script, long timeoutMs, long memoryLimitBytes, long maxStackBytes,
            int responseBodyLimitBytes, HostEnvironment hostEnvironment) {
        QuickJsNgLibraryLoader.load();
        HostEnvironment previous = CURRENT_HOST.get();
        CURRENT_HOST.set(hostEnvironment);
        try { return nativeEvaluateLoaded(script, timeoutMs, memoryLimitBytes, maxStackBytes, responseBodyLimitBytes); }
        finally { if (previous != null) CURRENT_HOST.set(previous); else CURRENT_HOST.remove(); }
    }
    private static native NativeEvalResult nativeEvaluateLoaded(String script, long timeoutMs, long memoryLimitBytes, long maxStackBytes, int responseBodyLimitBytes);

    public static String getClipboardForScript() { return nonNull(requireHost("getClipboard").getClipboard()); }
    public static boolean setClipboardForScript(String text) { return requireHost("setClipboard").setClipboard(nonNull(text)); }
    public static String getTextBeforeCursorForScript(int maxChars) { return nonNull(requireHost("getTextBeforeCursor").getTextBeforeCursor(clampEditorCount(maxChars, 1000))); }
    public static String getTextAfterCursorForScript(int maxChars) { return nonNull(requireHost("getTextAfterCursor").getTextAfterCursor(clampEditorCount(maxChars, 1000))); }
    public static boolean deleteBeforeCursorForScript(int count) { return requireHost("deleteBeforeCursor").deleteBeforeCursor(clampEditorCount(count, 0)); }
    public static boolean deleteAfterCursorForScript(int count) { return requireHost("deleteAfterCursor").deleteAfterCursor(clampEditorCount(count, 0)); }
    public static boolean moveCursorForScript(int offset) { return requireHost("moveCursor").moveCursor(Math.max(-16384, Math.min(16384, offset))); }
    public static boolean commitTextForScript(String text) { return requireHost("commitText").commitText(nonNull(text)); }

    public static String storageGetForScript(String key) {
        if (key != null && key.startsWith(INTERNAL_UI_CHOICE_PREFIX)) return handleInternalUiChoiceRequest(key.substring(INTERNAL_UI_CHOICE_PREFIX.length()));
        return requireHost("storage.get").storageGet(key);
    }

    public static void storageSetForScript(String key, String value) {
        if (key != null && key.startsWith(INTERNAL_UI_CHOICE_PREFIX)) throw new IllegalArgumentException("Reserved storage key prefix");
        requireHost("storage.set").storageSet(key, nonNull(value));
    }

    public static boolean storageRemoveForScript(String key) {
        return !(key != null && key.startsWith(INTERNAL_UI_CHOICE_PREFIX)) && requireHost("storage.remove").storageRemove(key);
    }

    private static String handleInternalUiChoiceRequest(String payloadJson) {
        try {
            JSONObject request = new JSONObject(payloadJson != null ? payloadJson : "{}");
            String kind = request.optString("kind", ""), title = request.optString("title", "");
            JSONArray optionsJson = request.optJSONArray("options");
            if (optionsJson == null || optionsJson.length() == 0) throw new IllegalArgumentException("Choice dialog requires a non-empty options array");
            String[] options = new String[optionsJson.length()];
            for (int i = 0; i < options.length; i++) options[i] = optionsJson.isNull(i) ? "" : optionsJson.optString(i, "");
            JSONObject response = new JSONObject();
            if ("single".equals(kind)) {
                String chosen = requireHost("showSingleChoice").showSingleChoice(title, options, request.optInt("defaultIndex", -1));
                response.put("cancelled", chosen == null);
                if (chosen != null) response.put("value", chosen);
                return response.toString();
            }
            if ("multi".equals(kind)) {
                HostEnvironment env = requireHost("showMultiChoice");
                JSONArray defJson = request.optJSONArray("defaultSelected");
                int[] defIdx = new int[defJson != null ? defJson.length() : 0];
                for (int i = 0; i < defIdx.length; i++) defIdx[i] = defJson.optInt(i, -1);
                String[] chosen = env.showMultiChoice(title, options, defIdx);
                response.put("cancelled", chosen == null);
                if (chosen != null) {
                    JSONArray values = new JSONArray();
                    for (String item : chosen) values.put(nonNull(item));
                    response.put("values", values);
                }
                return response.toString();
            }
            throw new IllegalArgumentException("Unsupported choice dialog kind: " + kind);
        } catch (RuntimeException e) { throw e; }
        catch (Throwable t) { throw new IllegalStateException(t.getMessage() != null ? t.getMessage() : "Choice dialog failed", t); }
    }

    public static void storageClearForScript() { requireHost("storage.clear").storageClear(); }
    public static String[] storageKeysForScript() { String[] k = requireHost("storage.keys").storageKeys(); return k != null ? k : new String[0]; }
    public static int[] storageInfoForScript() { int[] i = requireHost("storage.info").storageInfo(); return i != null && i.length >= 3 ? i : new int[]{0, 0, 0}; }
    public static boolean showToastForScript(String msg) { return requireHost("showToast").showToast(nonNull(msg)); }
    public static String getEditorInfoJsonForScript() { String j = requireHost("getEditorInfo").getEditorInfoJson(); return j != null && !j.isEmpty() ? j : "{}"; }
    public static String getAllTextForScript() { return nonNull(requireHost("getAllText").getAllText()); }
    public static boolean replaceAllTextForScript(String text) { return requireHost("replaceAllText").replaceAllText(nonNull(text)); }
    public static boolean performEditorActionForScript(int actionId) { return requireHost("performEditorAction").performEditorAction(actionId); }
    public static boolean selectAllForScript() { return requireHost("selectAll").selectAll(); }
    public static boolean openUrlForScript(String url) { validateExternalUrl(url); return requireHost("openUrl").openUrl(url.trim()); }

    public static String formatDateForScript(boolean hasTimestamp, long timestampMs, String pattern, String timeZoneId) {
        SimpleDateFormat formatter = new SimpleDateFormat((pattern != null && !pattern.isEmpty()) ? pattern : "yyyy-MM-dd HH:mm:ss", Locale.US);
        formatter.setTimeZone(timeZoneId != null && !timeZoneId.trim().isEmpty() ? TimeZone.getTimeZone(timeZoneId.trim()) : TimeZone.getDefault());
        return formatter.format(new Date(hasTimestamp ? timestampMs : System.currentTimeMillis()));
    }

    public static String base64EncodeForScript(String text) { return Base64.getEncoder().encodeToString(nonNull(text).getBytes(StandardCharsets.UTF_8)); }

    public static String base64DecodeForScript(String encoded) {
        String trimmed = encoded != null ? encoded.trim() : "";
        if (trimmed.isEmpty()) return "";
        try { return new String(Base64.getDecoder().decode(trimmed), StandardCharsets.UTF_8); }
        catch (IllegalArgumentException e) { return new String(Base64.getUrlDecoder().decode(trimmed), StandardCharsets.UTF_8); }
    }

    public static String sha256ForScript(String text) { return hashHex("SHA-256", text); }
    public static String md5ForScript(String text) { return hashHex("MD5", text); }
    public static String uuidForScript() { return UUID.randomUUID().toString(); }

    public static String httpFetchJsonForScript(String method, String url, String[] headerNames, String[] headerValues,
            String body, long timeoutMs, int responseBodyLimitBytes) throws IOException {
        return serializeHttpFetchJson(executeHttpForScript(method, url, normalizedHeaders(headersFromArrays(headerNames, headerValues)),
                body, timeoutMs, sanitizeResponseBodyLimitBytes(responseBodyLimitBytes)));
    }

    public static void validateExternalUrl(String url) {
        if (url == null || url.trim().isEmpty()) throw new IllegalArgumentException("URL must not be empty");
        String trimmed = url.trim(), lower = trimmed.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) throw new IllegalArgumentException("Only http:// and https:// URLs are allowed");
        try {
            URL parsed = new URL(trimmed);
            if (parsed.getHost() == null || parsed.getHost().isEmpty()) throw new IllegalArgumentException("URL must include a host");
        } catch (IOException e) { throw new IllegalArgumentException("Invalid URL: " + e.getMessage(), e); }
    }

    public static String serializeEditorInfoJson(String packageName, int inputType, int imeOptions,
            boolean isPassword, boolean isMultiLine, String hintText) {
        return "{\"packageName\":\"" + GboardTopRowSwipeStorage.escapeJson(packageName)
                + "\",\"inputType\":" + inputType + ",\"imeOptions\":" + imeOptions
                + ",\"isPassword\":" + isPassword + ",\"isMultiLine\":" + isMultiLine
                + ",\"hintText\":\"" + GboardTopRowSwipeStorage.escapeJson(hintText) + "\"}";
    }

    private static String nonNull(String text) { return text != null ? text : ""; }

    private static String hashHex(String algorithm, String text) {
        try { return QuickJsNgLibraryLoader.toHex(MessageDigest.getInstance(algorithm).digest(nonNull(text).getBytes(StandardCharsets.UTF_8))); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException(algorithm + " unavailable", e); }
    }

    private static String serializeHttpFetchJson(HttpResponseData data) {
        int est = data.body != null ? data.body.length() : 0;
        StringBuilder b = new StringBuilder(Math.min(est + 256, GboardTopRowSwipeSettings.MAX_RESPONSE_BODY_LIMIT_BYTES * 2));
        b.append("{\"status\":").append(data.statusCode).append(",\"ok\":").append(data.statusCode >= 200 && data.statusCode < 300).append(",\"headers\":{");
        boolean first = true;
        if (data.headers != null) {
            for (Map.Entry<String, String> entry : data.headers.entrySet()) {
                if (entry.getKey() == null || entry.getKey().isEmpty()) continue;
                if (!first) b.append(',');
                first = false;
                b.append('"'); GboardTopRowSwipeStorage.appendEscapedJson(b, entry.getKey());
                b.append("\":\""); GboardTopRowSwipeStorage.appendEscapedJson(b, entry.getValue()); b.append('"');
            }
        }
        b.append("},\"body\":\""); GboardTopRowSwipeStorage.appendEscapedJson(b, data.body);
        return b.append("\"}").toString();
    }

    private static final class HttpResponseData {
        final int statusCode; final LinkedHashMap<String, String> headers; final String body;
        HttpResponseData(int statusCode, LinkedHashMap<String, String> headers, String body) {
            this.statusCode = statusCode; this.headers = headers != null ? headers : new LinkedHashMap<>(); this.body = nonNull(body);
        }
    }

    private static HostEnvironment requireHost(String apiName) {
        HostEnvironment env = CURRENT_HOST.get();
        if (env == null) throw new IllegalStateException(apiName + " host unavailable");
        return env;
    }

    private static final class ExecutionScope {
        final Object token; final Thread thread; final ExecutionScope previous; volatile boolean cancelled;
        ExecutionScope(Object token, Thread thread, ExecutionScope previous) { this.token = token; this.thread = thread; this.previous = previous; }
    }

    private static final class ActiveIoRegistration {
        final Object executionToken; final Runnable canceller; final AtomicBoolean cancelled = new AtomicBoolean(false);
        ActiveIoRegistration(Object executionToken, Runnable canceller) { this.executionToken = executionToken; this.canceller = canceller; }
        void cancelOnce() { if (cancelled.compareAndSet(false, true)) { try { canceller.run(); } catch (Throwable ignored) {} } }
    }

    public static void beginExecutionScope(Object executionToken) {
        if (executionToken == null) return;
        ExecutionScope scope = new ExecutionScope(executionToken, Thread.currentThread(), CURRENT_EXECUTION_SCOPE.get());
        CURRENT_EXECUTION_SCOPE.set(scope);
        ACTIVE_EXECUTION_SCOPES.put(executionToken, scope);
    }

    public static void endExecutionScope(Object executionToken) {
        if (executionToken == null) return;
        ACTIVE_EXECUTION_SCOPES.remove(executionToken);
        ACTIVE_IO_CANCELLERS.computeIfPresent(Thread.currentThread(), (k, reg) -> reg.executionToken == executionToken ? null : reg);
        ExecutionScope current = CURRENT_EXECUTION_SCOPE.get();
        if (current != null && current.token == executionToken) {
            if (current.previous != null) CURRENT_EXECUTION_SCOPE.set(current.previous); else CURRENT_EXECUTION_SCOPE.remove();
        }
    }

    public static void cancelActiveIoForThread(Thread thread) {
        ActiveIoRegistration reg = thread != null ? ACTIVE_IO_CANCELLERS.remove(thread) : null;
        if (reg != null) reg.cancelOnce();
    }

    public static void cancelActiveIoForThread(Thread thread, Object executionToken) {
        if (executionToken == null) { cancelActiveIoForThread(thread); return; }
        ExecutionScope scope = ACTIVE_EXECUTION_SCOPES.get(executionToken);
        if (scope != null) scope.cancelled = true;
        Thread target = thread != null ? thread : (scope != null ? scope.thread : null);
        if (target == null) return;
        ActiveIoRegistration[] matched = new ActiveIoRegistration[1];
        ACTIVE_IO_CANCELLERS.computeIfPresent(target, (k, reg) -> {
            if (reg.executionToken == executionToken) { matched[0] = reg; return null; }
            return reg;
        });
        if (matched[0] != null) matched[0].cancelOnce();
    }

    public static void cancelActiveIoForExecution(Object executionToken) {
        ExecutionScope scope = executionToken != null ? ACTIVE_EXECUTION_SCOPES.get(executionToken) : null;
        if (scope != null) { scope.cancelled = true; cancelActiveIoForThread(scope.thread, executionToken); }
    }

    private static void throwIfCancelled(ActiveIoRegistration registration) throws IOException {
        ExecutionScope scope = CURRENT_EXECUTION_SCOPE.get();
        if (Thread.currentThread().isInterrupted() || (scope != null && scope.cancelled)
                || (registration != null && registration.cancelled.get())) throw new IOException("HTTP request cancelled");
    }

    private static ActiveIoRegistration registerActiveIoCanceller(Runnable canceller) throws IOException {
        Thread current = Thread.currentThread();
        ExecutionScope scope = CURRENT_EXECUTION_SCOPE.get();
        ActiveIoRegistration reg = new ActiveIoRegistration(scope != null ? scope.token : null, canceller);
        ACTIVE_IO_CANCELLERS.put(current, reg);
        if (current.isInterrupted() || (scope != null && scope.cancelled)) {
            ACTIVE_IO_CANCELLERS.remove(current, reg);
            reg.cancelOnce();
            throw new IOException("HTTP request cancelled");
        }
        return reg;
    }

    private static void clearActiveIoCanceller(ActiveIoRegistration reg) {
        if (reg != null) ACTIVE_IO_CANCELLERS.remove(Thread.currentThread(), reg);
    }

    private static int clampEditorCount(int v, int defNeg) { return v < 0 ? defNeg : Math.min(v, 16384); }

    public static String httpGetForScript(String url, long timeoutMs) throws IOException { return httpGetForScript(url, timeoutMs, DEFAULT_HTTP_RESPONSE_LIMIT_BYTES); }
    public static String httpGetForScript(String url, long timeoutMs, int limit) throws IOException { return httpRequestForScript("GET", url, (Map<String, String>) null, null, timeoutMs, limit); }
    public static String httpPostForScript(String url, String body, long timeoutMs) throws IOException { return httpPostForScript(url, body, timeoutMs, DEFAULT_HTTP_RESPONSE_LIMIT_BYTES); }
    public static String httpPostForScript(String url, String body, long timeoutMs, int limit) throws IOException { return httpRequestForScript("POST", url, null, nonNull(body), timeoutMs, limit); }
    public static String httpRequestForScript(String m, String url, Map<String, String> h, String b, long t) throws IOException { return httpRequestForScript(m, url, h, b, t, DEFAULT_HTTP_RESPONSE_LIMIT_BYTES); }
    public static String httpRequestForScript(String m, String url, Map<String, String> h, String b, long t, int limit) throws IOException {
        return httpRequestForScript(m, url, normalizedHeaders(h), b, t, sanitizeResponseBodyLimitBytes(limit));
    }
    public static String httpRequestForScript(String m, String url, String[] hn, String[] hv, String b, long t) throws IOException { return httpRequestForScript(m, url, hn, hv, b, t, DEFAULT_HTTP_RESPONSE_LIMIT_BYTES); }
    public static String httpRequestForScript(String m, String url, String[] hn, String[] hv, String b, long t, int limit) throws IOException {
        return httpRequestForScript(m, url, normalizedHeaders(headersFromArrays(hn, hv)), b, t, sanitizeResponseBodyLimitBytes(limit));
    }

    private static String httpRequestForScript(String method, String url, LinkedHashMap<String, String> headers,
            String body, long timeoutMs, int responseBodyLimitBytes) throws IOException {
        HttpResponseData data = executeHttpForScript(method, url, headers, body, timeoutMs, responseBodyLimitBytes);
        if (data.statusCode < 200 || data.statusCode >= 300) throw new IOException("HTTP " + data.statusCode + ": " + data.body);
        return data.body;
    }

    private static HttpResponseData executeHttpForScript(String method, String url, LinkedHashMap<String, String> headers,
            String body, long timeoutMs, int responseBodyLimitBytes) throws IOException {
        String currentMethod = normalizedMethod(method), currentBody = body;
        URL currentUrl = validatedHttpUrl(url);
        LinkedHashMap<String, String> currentHeaders = headers != null ? new LinkedHashMap<>(headers) : null;
        if (currentBody != null && "GET".equals(currentMethod)) throw new IOException("HTTP GET request must not include a body");
        for (int redirects = 0; ; redirects++) {
            throwIfCancelled(null);
            HttpResponseData response = "PATCH".equals(currentMethod)
                    ? rawHttpRequestForScript(currentMethod, currentUrl, currentHeaders, currentBody, timeoutMs, responseBodyLimitBytes)
                    : executeSingleHttpUrlConnectionHop(currentMethod, currentUrl, currentHeaders, currentBody, timeoutMs, responseBodyLimitBytes);
            if (!isRedirectStatus(response.statusCode)) return response;
            String location = headerValue(response.headers, "location");
            if (location == null || location.trim().isEmpty()) return response;
            if (redirects >= MAX_HTTP_REDIRECTS) throw new IOException("HTTP redirect limit exceeded (max " + MAX_HTTP_REDIRECTS + ")");
            URL nextUrl = resolveAndValidateRedirectUrl(currentUrl, location);
            if (!sameOrigin(currentUrl, nextUrl) && currentHeaders != null) {
                removeHeaderIgnoreCase(currentHeaders, "Authorization");
                removeHeaderIgnoreCase(currentHeaders, "Cookie");
            }
            if (response.statusCode == 303 || ((response.statusCode == 301 || response.statusCode == 302) && "POST".equals(currentMethod))) {
                currentMethod = "GET"; currentBody = null;
                if (currentHeaders != null) removeHeaderIgnoreCase(currentHeaders, "Content-Type");
            }
            currentUrl = nextUrl;
        }
    }

    private static HttpResponseData executeSingleHttpUrlConnectionHop(String normalizedMethod, URL parsedUrl,
            LinkedHashMap<String, String> headers, String body, long timeoutMs, int responseBodyLimitBytes) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) parsedUrl.openConnection();
        ActiveIoRegistration registration = registerActiveIoCanceller(conn::disconnect);
        try {
            int timeout = timeoutMillis(timeoutMs);
            conn.setConnectTimeout(timeout); conn.setReadTimeout(timeout); conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod(normalizedMethod); conn.setRequestProperty("Accept", DEFAULT_ACCEPT_HEADER);
            conn.setRequestProperty("User-Agent", DEFAULT_USER_AGENT);
            boolean hasBody = body != null;
            if (hasBody && "GET".equals(normalizedMethod)) throw new IOException("HTTP GET request must not include a body");
            if (hasBody && !containsHeader(headers, "Content-Type")) conn.setRequestProperty("Content-Type", DEFAULT_TEXT_BODY_CONTENT_TYPE);
            if (headers != null) for (Map.Entry<String, String> e : headers.entrySet()) conn.setRequestProperty(e.getKey(), e.getValue());
            throwIfCancelled(registration);
            if (hasBody) {
                byte[] bodyBytes = body.getBytes(StandardCharsets.UTF_8);
                conn.setDoOutput(true); conn.setFixedLengthStreamingMode(bodyBytes.length);
                try (OutputStream os = conn.getOutputStream()) { os.write(bodyBytes); }
            }
            int statusCode = conn.getResponseCode();
            return new HttpResponseData(statusCode, extractResponseHeaders(conn),
                    isRedirectStatus(statusCode) ? "" : readResponseBody(conn, statusCode, responseBodyLimitBytes));
        } finally {
            clearActiveIoCanceller(registration);
            conn.disconnect();
        }
    }

    private static boolean isRedirectStatus(int c) { return c == 301 || c == 302 || c == 303 || c == 307 || c == 308; }

    static URL resolveAndValidateRedirectUrl(URL baseUrl, String location) throws IOException {
        if (location == null || location.trim().isEmpty()) throw new IOException("Empty HTTP redirect Location");
        String trimmed = location.trim();
        for (int i = 0; i < trimmed.length(); i++) {
            char ch = trimmed.charAt(i);
            if (ch <= 0x20 || ch == 0x7F) throw new IOException("HTTP redirect Location contains invalid character");
        }
        URL validated = validatedHttpUrl(new URL(baseUrl, trimmed).toExternalForm());
        if ("https".equals(lowerOrEmpty(baseUrl.getProtocol())) && !"https".equals(lowerOrEmpty(validated.getProtocol()))) {
            throw new IOException("Blocked HTTPS to HTTP redirect downgrade");
        }
        return validated;
    }

    private static boolean sameOrigin(URL first, URL second) {
        if (first == null || second == null) return false;
        int p1 = first.getPort() >= 0 ? first.getPort() : first.getDefaultPort();
        int p2 = second.getPort() >= 0 ? second.getPort() : second.getDefaultPort();
        return lowerOrEmpty(first.getProtocol()).equals(lowerOrEmpty(second.getProtocol()))
                && lowerOrEmpty(first.getHost()).equals(lowerOrEmpty(second.getHost())) && p1 == p2;
    }

    private static String lowerOrEmpty(String s) { return s != null ? s.toLowerCase(Locale.ROOT) : ""; }

    private static void removeHeaderIgnoreCase(Map<String, String> headers, String name) {
        if (headers != null && name != null) headers.keySet().removeIf(e -> e != null && e.equalsIgnoreCase(name));
    }

    private static LinkedHashMap<String, String> extractResponseHeaders(HttpURLConnection conn) {
        LinkedHashMap<String, String> out = new LinkedHashMap<>();
        Map<String, List<String>> raw = conn.getHeaderFields();
        if (raw == null || raw.isEmpty()) return out;
        for (Map.Entry<String, List<String>> entry : raw.entrySet()) {
            String key = entry.getKey();
            if (key == null || key.trim().isEmpty()) continue;
            List<String> values = entry.getValue();
            String joined = "";
            if (values != null && values.size() == 1) joined = nonNull(values.get(0));
            else if (values != null && values.size() > 1) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < values.size(); i++) { if (i > 0) sb.append(", "); if (values.get(i) != null) sb.append(values.get(i)); }
                joined = sb.toString();
            }
            out.put(key.trim().toLowerCase(Locale.ROOT), joined);
        }
        return out;
    }

    private static String normalizedMethod(String value) throws IOException {
        if (value == null || value.trim().isEmpty()) throw new IOException("HTTP method must not be empty");
        String method = value.trim().toUpperCase(Locale.ROOT);
        if ("GET".equals(method) || "POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method) || "DELETE".equals(method)) return method;
        throw new IOException("Unsupported HTTP method: " + method);
    }

    private static URL validatedHttpUrl(String value) throws IOException {
        if (value == null || value.trim().isEmpty()) throw new IOException("HTTP URL must not be empty");
        URL url = new URL(value);
        String protocol = lowerOrEmpty(url.getProtocol());
        if (!"http".equals(protocol) && !"https".equals(protocol)) throw new IOException("Unsupported HTTP URL scheme: " + protocol);
        if (url.getHost() == null || url.getHost().trim().isEmpty()) throw new IOException("HTTP URL must include a host");
        String file = url.getFile();
        if (file != null) for (int i = 0; i < file.length(); i++) {
            char ch = file.charAt(i);
            if (ch <= 0x20 || ch == 0x7F) throw new IOException("HTTP URL contains invalid whitespace or control character");
        }
        return url;
    }

    static int timeoutMillis(long timeoutMs) throws IOException {
        if (timeoutMs <= 0L) throw new IOException("HTTP timeout must be positive");
        return timeoutMs > MAX_HTTP_TIMEOUT_MS ? MAX_HTTP_TIMEOUT_MS : (int) timeoutMs;
    }

    private static LinkedHashMap<String, String> headersFromArrays(String[] names, String[] values) throws IOException {
        if (names == null && values == null) return null;
        if (names == null || values == null || names.length != values.length) throw new IOException("HTTP headers must use matching name/value arrays");
        LinkedHashMap<String, String> headers = new LinkedHashMap<>();
        for (int i = 0; i < names.length; i++) headers.put(names[i], values[i]);
        return headers;
    }

    private static LinkedHashMap<String, String> normalizedHeaders(Map<String, String> headers) throws IOException {
        if (headers == null || headers.isEmpty()) return null;
        LinkedHashMap<String, String> normalized = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            String name = entry.getKey();
            if (name == null || name.trim().isEmpty()) throw new IOException("HTTP header name must not be empty");
            String normalizedName = name.trim(), value = nonNull(entry.getValue());
            validateHeaderName(normalizedName);
            for (int i = 0; i < value.length(); i++) {
                char ch = value.charAt(i);
                if (ch < 0x20 || ch == 0x7F) throw new IOException("Invalid HTTP header value");
            }
            normalized.put(normalizedName, value);
        }
        return normalized;
    }

    private static boolean containsHeader(Map<String, String> headers, String name) {
        if (headers != null && name != null) for (String h : headers.keySet()) if (name.equalsIgnoreCase(h)) return true;
        return false;
    }

    private static HttpResponseData rawHttpRequestForScript(String method, URL url, Map<String, String> headers,
            String body, long timeoutMs, int responseBodyLimitBytes) throws IOException {
        int timeout = timeoutMillis(timeoutMs);
        byte[] bodyBytes = body != null ? body.getBytes(StandardCharsets.UTF_8) : null;
        AtomicReference<Socket> activeSocketRef = new AtomicReference<>();
        ActiveIoRegistration reg = registerActiveIoCanceller(() -> closeQuietly(activeSocketRef.get()));
        try (Socket socket = openSocket(url, timeout, activeSocketRef, reg)) {
            writeRawHttpRequest(socket.getOutputStream(), method, url, headers, bodyBytes);
            return readRawHttpResponse(socket.getInputStream(), responseBodyLimitBytes);
        } finally {
            clearActiveIoCanceller(reg);
            activeSocketRef.set(null);
        }
    }

    private static Socket openSocket(URL url, int timeoutMillis, AtomicReference<Socket> activeSocketRef,
            ActiveIoRegistration registration) throws IOException {
        String protocol = lowerOrEmpty(url.getProtocol());
        int port = url.getPort() >= 0 ? url.getPort() : ("https".equals(protocol) ? 443 : 80);
        Socket plainSocket = new Socket();
        activeSocketRef.set(plainSocket);
        SSLSocket sslSocket = null;
        try {
            throwIfCancelled(registration);
            plainSocket.connect(new InetSocketAddress(url.getHost(), port), timeoutMillis);
            plainSocket.setSoTimeout(timeoutMillis);
            if (!"https".equals(protocol)) return plainSocket;
            sslSocket = (SSLSocket) ((SSLSocketFactory) SSLSocketFactory.getDefault()).createSocket(plainSocket, url.getHost(), port, true);
            activeSocketRef.set(sslSocket);
            throwIfCancelled(registration);
            sslSocket.setSoTimeout(timeoutMillis);
            SSLParameters sslParams = sslSocket.getSSLParameters();
            sslParams.setEndpointIdentificationAlgorithm("HTTPS");
            sslSocket.setSSLParameters(sslParams);
            sslSocket.startHandshake();
            return sslSocket;
        } catch (IOException | RuntimeException failure) {
            closeQuietly(sslSocket != null ? sslSocket : plainSocket);
            throw failure;
        }
    }

    private static void closeQuietly(Socket socket) { if (socket != null) { try { socket.close(); } catch (IOException ignored) {} } }

    private static void validateHeaderName(String name) throws IOException {
        if (name == null || name.isEmpty()) throw new IOException("Invalid HTTP header name");
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (!((c >= '0' && c <= '9') || (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')
                    || "!#$%&'*+-.^_`|~".indexOf(c) >= 0)) throw new IOException("Invalid HTTP header name");
        }
    }

    private static void writeRawHttpRequest(OutputStream rawOutput, String method, URL url,
            Map<String, String> headers, byte[] bodyBytes) throws IOException {
        BufferedOutputStream out = new BufferedOutputStream(rawOutput);
        String path = (url.getFile() == null || url.getFile().isEmpty()) ? "/" : url.getFile();
        LinkedHashMap<String, String> reqHeaders = new LinkedHashMap<>();
        reqHeaders.put("Host", hostHeaderValue(url)); reqHeaders.put("Accept", DEFAULT_ACCEPT_HEADER);
        reqHeaders.put("User-Agent", DEFAULT_USER_AGENT); reqHeaders.put("Connection", "close");
        if (bodyBytes != null) {
            if (!containsHeader(headers, "Content-Type")) reqHeaders.put("Content-Type", DEFAULT_TEXT_BODY_CONTENT_TYPE);
            reqHeaders.put("Content-Length", Integer.toString(bodyBytes.length));
        }
        if (headers != null) {
            for (Map.Entry<String, String> h : headers.entrySet()) {
                String n = h.getKey();
                if (n == null || "connection".equalsIgnoreCase(n) || "content-length".equalsIgnoreCase(n) || "host".equalsIgnoreCase(n)) continue;
                removeHeaderIgnoreCase(reqHeaders, n);
                reqHeaders.put(n, h.getValue());
            }
        }
        out.write((method + " " + path + " HTTP/1.1\r\n").getBytes(StandardCharsets.ISO_8859_1));
        for (Map.Entry<String, String> h : reqHeaders.entrySet()) {
            out.write((h.getKey() + ": " + h.getValue() + "\r\n").getBytes(StandardCharsets.ISO_8859_1));
        }
        out.write("\r\n".getBytes(StandardCharsets.ISO_8859_1));
        if (bodyBytes != null) out.write(bodyBytes);
        out.flush();
    }

    private static String hostHeaderValue(URL url) {
        if (url == null || url.getHost() == null) return "";
        int port = url.getPort();
        return (port < 0 || port == url.getDefaultPort()) ? url.getHost() : url.getHost() + ":" + port;
    }

    private static HttpResponseData readRawHttpResponse(InputStream rawInput, int responseBodyLimitBytes) throws IOException {
        BufferedInputStream input = new BufferedInputStream(rawInput);
        String statusLine = readAsciiLine(input);
        if (statusLine == null || statusLine.isEmpty()) throw new IOException("HTTP response missing status line");
        String[] parts = statusLine.split(" ", 3);
        if (parts.length < 2) throw new IOException("Malformed HTTP status line: " + statusLine);
        int statusCode;
        try { statusCode = Integer.parseInt(parts[1]); }
        catch (NumberFormatException e) { throw new IOException("Malformed HTTP status code: " + statusLine, e); }
        LinkedHashMap<String, String> headers = new LinkedHashMap<>();
        String line; int count = 0, bytes = statusLine.length();
        while ((line = readAsciiLine(input)) != null && !line.isEmpty()) {
            if (++count > MAX_RAW_HTTP_HEADER_COUNT || (bytes += line.length()) > MAX_RAW_HTTP_HEADER_BYTES) {
                throw new IOException("HTTP response headers exceeded limit");
            }
            int colon = line.indexOf(':');
            if (colon <= 0) continue;
            String k = line.substring(0, colon).trim().toLowerCase(Locale.ROOT), v = line.substring(colon + 1).trim(), prev = headers.get(k);
            headers.put(k, prev != null && !prev.isEmpty() ? prev + ", " + v : v);
        }
        byte[] bodyBytes = (statusCode == 204 || statusCode == 304) ? new byte[0] : readResponseBody(input, headers, responseBodyLimitBytes);
        return new HttpResponseData(statusCode, headers, new String(bodyBytes, StandardCharsets.UTF_8));
    }

    private static String readAsciiLine(InputStream input) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int cur;
        while ((cur = input.read()) != -1) {
            if (cur == '\r') {
                while (true) {
                    int next = input.read();
                    if (next == '\n') return out.toString("ISO-8859-1");
                    appendLineByte(out, '\r');
                    if (next == -1) return out.toString("ISO-8859-1");
                    if (next != '\r') { appendLineByte(out, next); break; }
                }
                continue;
            }
            if (cur == '\n') return out.toString("ISO-8859-1");
            appendLineByte(out, cur);
        }
        return out.size() == 0 ? null : out.toString("ISO-8859-1");
    }

    private static void appendLineByte(ByteArrayOutputStream out, int b) throws IOException {
        if (out.size() + 1 > MAX_RAW_HTTP_LINE_BYTES) throw new IOException("HTTP header line exceeded limit");
        out.write(b);
    }

    private static byte[] readResponseBody(InputStream input, Map<String, String> headers, int responseBodyLimitBytes) throws IOException {
        String te = headerValue(headers, "transfer-encoding");
        if (te != null && te.toLowerCase(Locale.ROOT).contains("chunked")) return readChunkedBody(input, responseBodyLimitBytes);
        String cl = headerValue(headers, "content-length");
        if (cl != null) {
            long len = parseContentLengthHeader(cl);
            if (len > responseBodyLimitBytes) throw new IOException("HTTP response exceeded " + responseBodyLimitBytes + " bytes");
            ByteArrayOutputStream out = new ByteArrayOutputStream((int) len);
            streamFixedLength(input, out, (int) len, responseBodyLimitBytes);
            return out.toByteArray();
        }
        return readStreamWithLimit(input, 4096, responseBodyLimitBytes);
    }

    static long parseContentLengthHeader(String rawValue) throws IOException {
        if (rawValue == null) throw new IOException("Malformed HTTP Content-Length: null");
        long agreed = -1L;
        for (String part : rawValue.split(",", -1)) {
            String t = part.trim();
            if (t.isEmpty()) throw new IOException("Malformed HTTP Content-Length: " + rawValue);
            for (int i = 0; i < t.length(); i++) if (t.charAt(i) < '0' || t.charAt(i) > '9') throw new IOException("Malformed HTTP Content-Length: " + rawValue);
            long parsed;
            try { parsed = Long.parseLong(t); }
            catch (NumberFormatException e) { throw new IOException("Malformed HTTP Content-Length: " + rawValue, e); }
            if (parsed < 0L) throw new IOException("HTTP Content-Length must not be negative");
            if (agreed < 0L) agreed = parsed; else if (agreed != parsed) throw new IOException("Conflicting HTTP Content-Length values: " + rawValue);
        }
        if (agreed < 0L) throw new IOException("Malformed HTTP Content-Length: " + rawValue);
        return agreed;
    }

    private static String headerValue(Map<String, String> headers, String name) {
        return (headers == null || headers.isEmpty() || name == null) ? null : headers.get(name.toLowerCase(Locale.ROOT));
    }

    private static void streamFixedLength(InputStream input, ByteArrayOutputStream output, int contentLength, int responseBodyLimitBytes) throws IOException {
        if (contentLength < 0) throw new IOException("HTTP Content-Length must not be negative");
        if ((long) output.size() + (long) contentLength > (long) responseBodyLimitBytes) throw new IOException("HTTP response exceeded " + responseBodyLimitBytes + " bytes");
        byte[] buf = new byte[4096];
        for (int remaining = contentLength; remaining > 0; ) {
            int read = input.read(buf, 0, Math.min(buf.length, remaining));
            if (read == -1) throw new IOException("HTTP response ended before Content-Length bytes arrived");
            if (read > 0) {
                if (output.size() + read > responseBodyLimitBytes) throw new IOException("HTTP response exceeded " + responseBodyLimitBytes + " bytes");
                output.write(buf, 0, read);
                remaining -= read;
            }
        }
    }

    private static byte[] readChunkedBody(InputStream input, int responseBodyLimitBytes) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        while (true) {
            String sizeLine = readAsciiLine(input);
            if (sizeLine == null) throw new IOException("HTTP chunked response ended unexpectedly");
            int sep = sizeLine.indexOf(';');
            long chunkLen;
            try { chunkLen = Long.parseLong((sep >= 0 ? sizeLine.substring(0, sep) : sizeLine).trim(), 16); }
            catch (NumberFormatException e) { throw new IOException("Malformed HTTP chunk size: " + sizeLine, e); }
            if (chunkLen < 0L) throw new IOException("Malformed HTTP chunk size: " + sizeLine);
            if (chunkLen == 0L) {
                int count = 0, bytes = 0;
                for (String t = readAsciiLine(input); t != null && !t.isEmpty(); t = readAsciiLine(input)) {
                    if (++count > MAX_RAW_HTTP_HEADER_COUNT || (bytes += t.length()) > MAX_RAW_HTTP_HEADER_BYTES) {
                        throw new IOException("HTTP chunked trailers exceeded limit");
                    }
                }
                return out.toByteArray();
            }
            if (chunkLen > responseBodyLimitBytes - out.size()) throw new IOException("HTTP response exceeded " + responseBodyLimitBytes + " bytes");
            streamFixedLength(input, out, (int) chunkLen, responseBodyLimitBytes);
            if (readAsciiLine(input) == null) throw new IOException("HTTP chunked response missing chunk terminator");
        }
    }

    private static byte[] readStreamWithLimit(InputStream stream, int initialCapacity, int limitBytes) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(initialCapacity);
        byte[] buf = new byte[4096];
        for (int total = 0, read; (read = stream.read(buf)) != -1; ) {
            if ((total += read) > limitBytes) throw new IOException("HTTP response exceeded " + limitBytes + " bytes");
            out.write(buf, 0, read);
        }
        return out.toByteArray();
    }

    private static String readResponseBody(HttpURLConnection conn, int statusCode, int responseBodyLimitBytes) throws IOException {
        long declared = conn.getContentLengthLong();
        if (declared > responseBodyLimitBytes) throw new IOException("HTTP response exceeded " + responseBodyLimitBytes + " bytes");
        InputStream in = statusCode >= 400 ? conn.getErrorStream() : conn.getInputStream();
        if (in == null) return "";
        try (InputStream stream = in) {
            int initCap = (declared > 0 && declared <= responseBodyLimitBytes) ? (int) Math.min(declared, 64 * 1024) : 4096;
            return new String(readStreamWithLimit(stream, initCap, responseBodyLimitBytes), StandardCharsets.UTF_8);
        }
    }

    private static int sanitizeResponseBodyLimitBytes(int limit) {
        return Math.max(GboardTopRowSwipeSettings.MIN_RESPONSE_BODY_LIMIT_BYTES, Math.min(limit, GboardTopRowSwipeSettings.MAX_RESPONSE_BODY_LIMIT_BYTES));
    }

    public static final class NativeEvalResult {
        public final boolean success; final byte[] valueUtf8, errorUtf8; public final boolean timedOut;
        public NativeEvalResult(boolean success, byte[] valueUtf8, byte[] errorUtf8, boolean timedOut) {
            this.success = success; this.valueUtf8 = valueUtf8; this.errorUtf8 = errorUtf8; this.timedOut = timedOut;
        }
        public String valueString() { return valueUtf8 != null ? new String(valueUtf8, StandardCharsets.UTF_8) : null; }
        public String errorString() { return errorUtf8 != null ? new String(errorUtf8, StandardCharsets.UTF_8) : null; }
    }
}
