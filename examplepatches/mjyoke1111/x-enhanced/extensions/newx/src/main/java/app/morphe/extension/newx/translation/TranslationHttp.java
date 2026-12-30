package app.morphe.extension.newx.translation;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;

/**
 * HTTP for the translation providers. Failures name only the host, so request URLs and
 * credentials never reach exception messages.
 */
final class TranslationHttp {
    static final long MAX_RETRY_DELAY_MS = 3_000L;
    static final long DEFAULT_RETRY_DELAY_MS = 1_000L;
    static final int CONNECT_TIMEOUT_MILLIS = 6_000;
    static final int READ_TIMEOUT_MILLIS = 8_000;
    // LLM-backed endpoints answer much more slowly than the translate services.
    static final int POST_READ_TIMEOUT_MILLIS = 30_000;

    private static final String UTF_8 = StandardCharsets.UTF_8.name();
    private static final int MAX_RESPONSE_CHARS = 2 * 1024 * 1024;
    private static final int ERROR_READ_CHARS = 1024;
    private static final int MAX_ERROR_CHARS = 200;
    private static final Pattern QUERY_KEY_PATTERN =
            Pattern.compile("([?&]key=)[^&\\s\"'<>]+", Pattern.CASE_INSENSITIVE);
    private static final ThreadLocal<Boolean> FAST_FAIL_MODE = new ThreadLocal<>();

    static {
        if (System.getProperty("http.keepAlive") == null) {
            System.setProperty("http.keepAlive", "true");
        }
        if (System.getProperty("http.maxConnections") == null) {
            System.setProperty("http.maxConnections", "12");
        }
    }

    static final class HttpStatusException extends IOException {
        final int statusCode;
        final long retryAfterMs;

        HttpStatusException(int statusCode, long retryAfterMs, String message) {
            super(message);
            this.statusCode = statusCode;
            this.retryAfterMs = retryAfterMs;
        }
    }

    @FunctionalInterface
    interface IoSupplier<T> {
        T get() throws IOException;
    }

    private TranslationHttp() {
    }

    static boolean isFastFailActive() {
        return Boolean.TRUE.equals(FAST_FAIL_MODE.get());
    }

    static <T> T runWithFastFail(boolean fastFail, IoSupplier<T> action) throws IOException {
        Boolean previous = FAST_FAIL_MODE.get();
        FAST_FAIL_MODE.set(fastFail ? Boolean.TRUE : Boolean.FALSE);
        try {
            return action.get();
        } finally {
            if (previous == null) {
                FAST_FAIL_MODE.remove();
            } else {
                FAST_FAIL_MODE.set(previous);
            }
        }
    }

    static String optNonNullString(JSONObject object, String key) {
        if (object == null || key == null || object.isNull(key)) return null;
        return object.optString(key, null);
    }

    static String optNonNullString(JSONObject object, String key, String fallback) {
        String value = optNonNullString(object, key);
        return value == null ? fallback : value;
    }

    static boolean isRetryableStatus(int statusCode) {
        return statusCode == 429 || statusCode == 502 || statusCode == 503 || statusCode == 504;
    }

    static long parseRetryAfterMs(String headerValue) {
        if (headerValue == null) return -1L;
        String trimmed = headerValue.trim();
        if (trimmed.isEmpty()) return -1L;
        try {
            long seconds = Long.parseLong(trimmed);
            if (seconds < 0L) return -1L;
            long millis = seconds > (MAX_RETRY_DELAY_MS / 1000L) ? MAX_RETRY_DELAY_MS : seconds * 1000L;
            return Math.min(millis, MAX_RETRY_DELAY_MS);
        } catch (NumberFormatException ignored) {
            return -1L;
        }
    }

    static void prewarmConnection(String url) {
        if (url == null || url.isEmpty()) return;
        try {
            HttpURLConnection connection = open("GET", url, null, 3_000);
            connection.setConnectTimeout(3_000);
            int status = connection.getResponseCode();
            if (status >= HttpURLConnection.HTTP_OK && status < HttpURLConnection.HTTP_MULT_CHOICE) {
                try (InputStream stream = connection.getInputStream()) {
                    if (stream != null) {
                        byte[] buf = new byte[1024];
                        while (stream.read(buf) != -1) {
                            // Drain stream so HttpURLConnection returns the keep-alive TLS socket to the pool.
                        }
                    }
                }
            } else {
                try (InputStream err = connection.getErrorStream()) {
                    if (err != null) {
                        byte[] buf = new byte[512];
                        while (err.read(buf) != -1) {
                            // Drain error stream.
                        }
                    }
                } finally {
                    connection.disconnect();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    static String get(String url, Map<String, String> headers) throws IOException {
        return executeWithRetry(() -> {
            HttpURLConnection connection = open("GET", url, headers, READ_TIMEOUT_MILLIS);
            try {
                return read(connection, headers, null);
            } catch (IOException | RuntimeException | Error failure) {
                connection.disconnect();
                throw failure;
            }
        });
    }

    static String postJson(String url, Map<String, String> headers, JSONObject body) throws IOException {
        return postRawJson(url, headers, body.toString(), optNonNullString(body, "api_key"));
    }

    static String postJsonArray(String url, Map<String, String> headers, JSONArray body) throws IOException {
        return postRawJson(url, headers, body.toString(), null);
    }

    static String postRawJson(
            String url,
            Map<String, String> headers,
            String payload,
            String extraSecret
    ) throws IOException {
        return executeWithRetry(() -> post(
                url,
                headers,
                "application/json; charset=UTF-8",
                payload,
                POST_READ_TIMEOUT_MILLIS,
                extraSecret
        ));
    }

    static String postForm(String url, Map<String, String> headers, Map<String, String> form) throws IOException {
        return postEncodedForm(url, headers, form.entrySet(), form.get("api_key"));
    }

    static String postFormPairs(
            String url,
            Map<String, String> headers,
            List<Map.Entry<String, String>> formFields
    ) throws IOException {
        return postEncodedForm(url, headers, formFields, findFormApiKey(formFields));
    }

    private static String postEncodedForm(
            String url,
            Map<String, String> headers,
            Iterable<Map.Entry<String, String>> formFields,
            String extraSecret
    ) throws IOException {
        StringBuilder encoded = new StringBuilder();
        if (formFields != null) {
            for (Map.Entry<String, String> field : formFields) {
                if (field == null || field.getKey() == null) continue;
                String value = field.getValue() == null ? "" : field.getValue();
                if (encoded.length() > 0) encoded.append('&');
                encoded.append(URLEncoder.encode(field.getKey(), UTF_8))
                        .append('=')
                        .append(URLEncoder.encode(value, UTF_8));
            }
        }
        String payload = encoded.toString();
        return executeWithRetry(() -> post(
                url,
                headers,
                "application/x-www-form-urlencoded; charset=UTF-8",
                payload,
                READ_TIMEOUT_MILLIS,
                extraSecret
        ));
    }

    private static String findFormApiKey(List<Map.Entry<String, String>> formFields) {
        if (formFields == null) return null;
        for (Map.Entry<String, String> field : formFields) {
            if (field != null && "api_key".equals(field.getKey())) {
                return field.getValue();
            }
        }
        return null;
    }

    static String executeWithRetry(IoSupplier<String> action) throws IOException {
        try {
            return action.get();
        } catch (HttpStatusException exception) {
            if (isFastFailActive() || !isRetryableStatus(exception.statusCode)) {
                throw exception;
            }
            long delayMs = exception.retryAfterMs > 0L
                    ? Math.min(exception.retryAfterMs, MAX_RETRY_DELAY_MS)
                    : DEFAULT_RETRY_DELAY_MS;
            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw exception;
            }
            return action.get();
        }
    }

    private static String post(
            String url,
            Map<String, String> headers,
            String contentType,
            String body,
            int readTimeoutMillis,
            String extraSecret
    ) throws IOException {
        HttpURLConnection connection = open("POST", url, headers, readTimeoutMillis);
        try {
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", contentType);
            byte[] payload = body.getBytes(StandardCharsets.UTF_8);
            connection.setFixedLengthStreamingMode(payload.length);
            try (OutputStream output = connection.getOutputStream()) {
                output.write(payload);
            }
            return read(connection, headers, extraSecret);
        } catch (IOException | RuntimeException | Error failure) {
            connection.disconnect();
            throw failure;
        }
    }

    static HttpURLConnection open(
            String method,
            String url,
            Map<String, String> headers,
            int readTimeoutMillis
    ) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setRequestMethod(method);
        connection.setConnectTimeout(CONNECT_TIMEOUT_MILLIS);
        connection.setReadTimeout(readTimeoutMillis);
        boolean hasAcceptEncoding = false;
        if (headers != null) {
            for (Map.Entry<String, String> header : headers.entrySet()) {
                String key = header.getKey();
                if (key == null) continue;
                if ("accept-encoding".equalsIgnoreCase(key)) {
                    hasAcceptEncoding = true;
                }
                connection.setRequestProperty(key, header.getValue());
            }
        }
        if (!hasAcceptEncoding) {
            connection.setRequestProperty("Accept-Encoding", "gzip");
        }
        return connection;
    }

    private static String read(
            HttpURLConnection connection,
            Map<String, String> headers,
            String extraSecret
    ) throws IOException {
        int status = connection.getResponseCode();
        if (status < HttpURLConnection.HTTP_OK || status >= HttpURLConnection.HTTP_MULT_CHOICE) {
            long retryAfterMs = parseRetryAfterMs(connection.getHeaderField("Retry-After"));
            String host = connection.getURL().getHost();
            String body = errorBody(connection, headers, extraSecret);
            connection.disconnect();
            throw new HttpStatusException(
                    status,
                    retryAfterMs,
                    host + " returned HTTP " + status + ": " + body
            );
        }
        return readBody(connection.getInputStream(), isGzipEncoding(connection));
    }

    private static boolean isGzipEncoding(HttpURLConnection connection) {
        String encoding = connection.getHeaderField("Content-Encoding");
        return encoding != null && encoding.toLowerCase(Locale.ROOT).contains("gzip");
    }

    private static String errorBody(
            HttpURLConnection connection,
            Map<String, String> headers,
            String extraSecret
    ) {
        InputStream rawStream = connection.getErrorStream();
        if (rawStream == null) return "";
        boolean gzip = isGzipEncoding(connection);
        try (InputStream stream = rawStream;
             InputStream decoded = gzip ? new GZIPInputStream(stream) : null;
             BufferedReader reader = new BufferedReader(new InputStreamReader(
                     decoded != null ? decoded : stream, StandardCharsets.UTF_8))) {
            char[] buffer = new char[ERROR_READ_CHARS];
            int count = reader.read(buffer);
            if (count < 0) return "";
            // Redact before truncating so a credential cannot survive by straddling the cut.
            String body = redactCredentials(new String(buffer, 0, count), headers, extraSecret);
            return body.length() > MAX_ERROR_CHARS ? body.substring(0, MAX_ERROR_CHARS) : body;
        } catch (IOException exception) {
            return "";
        }
    }

    static String redactCredentials(String text, Map<String, String> headers, String extraSecret) {
        if (text == null || text.isEmpty()) return "";
        String redacted = text;
        if (headers != null) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue();
                if (key == null || value == null) continue;
                String trimmed = value.trim();
                if (trimmed.isEmpty()) continue;
                if ("authorization".equalsIgnoreCase(key)) {
                    String credential = trimmed.substring(trimmed.lastIndexOf(' ') + 1);
                    if (!credential.isEmpty()) {
                        redacted = redacted.replace(credential, "[redacted]");
                    }
                    if (!trimmed.equals(credential)) {
                        redacted = redacted.replace(trimmed, "[redacted]");
                    }
                } else if ("x-api-key".equalsIgnoreCase(key) || "x-goog-api-key".equalsIgnoreCase(key)) {
                    redacted = redacted.replace(trimmed, "[redacted]");
                }
            }
        }
        if (extraSecret != null && !extraSecret.isEmpty()) {
            redacted = redacted.replace(extraSecret, "[redacted]");
        }
        redacted = QUERY_KEY_PATTERN.matcher(redacted).replaceAll("$1[redacted]");
        return redacted;
    }

    private static String readBody(InputStream rawStream, boolean gzip) throws IOException {
        try (InputStream stream = rawStream) {
            if (gzip) {
                try (GZIPInputStream gzipStream = new GZIPInputStream(stream)) {
                    return readUtf8(gzipStream);
                }
            }
            return readUtf8(stream);
        }
    }

    private static String readUtf8(InputStream stream) throws IOException {
        StringBuilder response = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            char[] buffer = new char[4096];
            int count;
            while ((count = reader.read(buffer)) != -1) {
                if (response.length() + count > MAX_RESPONSE_CHARS) {
                    throw new IOException("Translation response exceeded the size limit");
                }
                response.append(buffer, 0, count);
            }
        }
        return response.toString();
    }
}
