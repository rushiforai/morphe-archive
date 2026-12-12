/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-11
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.morphe.extension.youtube.patches.voiceovertranslation;

import androidx.annotation.Nullable;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Consumer;

import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Chat completions calls to the custom OpenAI-compatible provider, shared by the voice over
 * translation and by the caption translation. Blocking: call it off the main thread.
 */
public final class OpenAiChatClient {

    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int TEST_READ_TIMEOUT_MS = 30_000;
    // The answer of the test is one word, so a larger body is not a chat completion that is worth reading.
    private static final int TEST_MAX_READ_BYTES = 32 * 1024;
    // Server text fills the test dialog, so it is cut here.
    private static final int TEST_TEXT_MAX_CHARS = 300;

    /**
     * Some gateways sit behind a firewall that rejects a request without a browser style
     * User-Agent (Cloudflare answers HTTP 403 "error code: 1010").
     */
    private static final String USER_AGENT = "Mozilla/5.0 (Linux; Android) RVX-Patches";

    private OpenAiChatClient() {
    }

    /** A request that got no usable answer. */
    public static final class ChatException extends IOException {
        /** HTTP status of the answer, or 0 when there was none (no connection, bad response body). */
        public final int httpStatus;
        /** Error text of the server, empty if it sent none. The API key is already removed. */
        public final String detail;
        public final long retryAfterMs;

        ChatException(String message, int httpStatus, String detail, long retryAfterMs, @Nullable Throwable cause) {
            super(message, cause);
            this.httpStatus = httpStatus;
            this.detail = detail;
            this.retryAfterMs = retryAfterMs;
        }

        /** Unauthorized, forbidden and similar answers do not change by asking again. */
        public boolean isRetryable() {
            return httpStatus == 0 || httpStatus == 408 || httpStatus == 429 || httpStatus >= 500;
        }
    }

    /** The saved settings of the custom provider, known to be usable. */
    public static final class CustomConfig {
        final String endpointUrl;
        final String apiKey;
        final String model;

        private CustomConfig(String endpointUrl, String apiKey, String model) {
            this.endpointUrl = endpointUrl;
            this.apiKey = apiKey;
            this.model = model;
        }

        String hostForLog() {
            return OpenAiChatProtocol.hostForLog(endpointUrl);
        }
    }

    /**
     * @return the string key that names what is wrong with the custom provider settings, or null
     * when they are usable. The API key is optional for servers that need none.
     */
    @Nullable
    public static String customConfigProblem() {
        if (OpenAiChatProtocol.buildChatCompletionsUrl(Settings.GOOGLE_VOT_CUSTOM_BASE_URL.get()) == null) {
            return "morphe_vot_custom_base_url_invalid";
        }
        if (Settings.GOOGLE_VOT_CUSTOM_MODEL.get().trim().isEmpty()) return "morphe_vot_custom_model_missing";
        return null;
    }

    /** @return the saved custom provider settings; call only when {@link #customConfigProblem()} is null. */
    static CustomConfig readCustomConfig() {
        String endpointUrl = OpenAiChatProtocol.buildChatCompletionsUrl(Settings.GOOGLE_VOT_CUSTOM_BASE_URL.get());
        if (endpointUrl == null) throw new IllegalStateException("Custom base URL is not valid");

        return new CustomConfig(endpointUrl,
                Settings.GOOGLE_VOT_CUSTOM_API_KEY.get().trim(),
                Settings.GOOGLE_VOT_CUSTOM_MODEL.get().trim());
    }

    /**
     * Sends the request body and returns the connection with the request written, ready to read.
     * An empty API key sends no Authorization header, which local servers need.
     * Redirects are not followed: a gateway that redirects an https POST to http cannot be followed
     * safely, and the status code is a clearer error than the exception a followed redirect gives.
     */
    static HttpURLConnection openConnection(String url, String apiKey, byte[] body, int readTimeoutMs)
            throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
        conn.setReadTimeout(readTimeoutMs);
        conn.setInstanceFollowRedirects(false);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept", "application/json");
        conn.setRequestProperty("User-Agent", USER_AGENT);
        if (!apiKey.isEmpty()) conn.setRequestProperty("Authorization", "Bearer " + apiKey);
        conn.setRequestProperty("Accept-Encoding", "identity");
        // No streaming mode: a small body is buffered, and a rejected request (401) is then answered
        // with its status instead of an exception about retrying a streamed body.
        conn.setDoOutput(true);
        try (OutputStream os = conn.getOutputStream()) {
            os.write(body);
        }
        return conn;
    }

    /** The error body of a non-success answer. Android throws from getInputStream() for those. */
    static String readErrorBody(HttpURLConnection conn) {
        try (InputStream es = conn.getErrorStream()) {
            if (es == null) return "";

            StringBuilder body = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(es, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) body.append(line);
            }
            return body.toString();
        } catch (Exception ignored) {
            return "";
        }
    }

    /** Seconds the server asked to wait, as milliseconds. 0 when absent or not a number. */
    static long retryAfterMs(HttpURLConnection conn) {
        String header = conn.getHeaderField("Retry-After");
        if (header == null) return 0;
        try {
            return Math.max(0, Long.parseLong(header.trim())) * 1000;
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    /**
     * What the connection test of the custom provider found. Holds no API key: every text in it has the key
     * removed and is cut to a length that fits a dialog.
     */
    public static final class ConnectionTestResult {
        public final String model;
        public final String host;
        /** HTTP status of the answer, or 0 when there was none (no connection, answer not readable). */
        public final int httpStatus;
        public final long latencyMs;
        /**
         * True when the server answered with a chat completion. A 200 answer that is not one is no success, and
         * its {@link #text} is the start of that answer.
         */
        public final boolean success;
        /** The model's reply when {@link #success}, otherwise the error text. Empty if there is none. */
        public final String text;

        ConnectionTestResult(String model, String host, int httpStatus, long latencyMs, boolean success,
                             String text) {
            this.model = model;
            this.host = host;
            this.httpStatus = httpStatus;
            this.latencyMs = latencyMs;
            this.success = success;
            this.text = text;
        }
    }

    /**
     * Sends one small chat completions request with the saved custom provider settings and reports what came
     * back. Blocking: call it off the main thread, and only when {@link #customConfigProblem()} is null.
     * Never throws for a failing server: the failure is the result.
     */
    public static ConnectionTestResult testConnection() {
        CustomConfig config = readCustomConfig();
        final long startNanos = System.nanoTime();
        int status = 0;
        HttpURLConnection conn = null;
        try {
            byte[] body = OpenAiChatProtocol.buildConnectionTestBody(config.model)
                    .toString().getBytes(StandardCharsets.UTF_8);
            conn = openConnection(config.endpointUrl, config.apiKey, body, TEST_READ_TIMEOUT_MS);
            status = conn.getResponseCode();
            String reply = readBounded(status == HttpURLConnection.HTTP_OK
                    ? conn.getInputStream() : conn.getErrorStream(), TEST_MAX_READ_BYTES);

            return testResultFromReply(config, status, elapsedMs(startNanos), reply);
        } catch (Exception ex) {
            String reason = OpenAiChatProtocol.describeFailure(ex, config.apiKey, TEST_TEXT_MAX_CHARS);
            return newTestResult(config, status, elapsedMs(startNanos), false, reason);
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    /**
     * A result whose model and host have the API key removed too: a key pasted into the model field by mistake
     * is not shown, and the result holds no copy of it.
     */
    private static ConnectionTestResult newTestResult(CustomConfig config, int status, long latencyMs,
                                                      boolean success, String text) {
        return new ConnectionTestResult(OpenAiChatProtocol.redactKey(config.model, config.apiKey),
                OpenAiChatProtocol.redactKey(config.hostForLog(), config.apiKey), status, latencyMs, success, text);
    }

    private static long elapsedMs(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }

    /** Up to {@code maxBytes} of a body, or an empty string for no body. */
    private static String readBounded(@Nullable InputStream stream, int maxBytes) throws IOException {
        if (stream == null) return "";

        try (InputStream in = stream) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[2048];
            int read;
            while (bytes.size() < maxBytes && (read = in.read(buffer, 0, Math.min(buffer.length,
                    maxBytes - bytes.size()))) != -1) {
                bytes.write(buffer, 0, read);
            }
            return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    /** Turns the status and body of a test request's answer into a result. Contains no networking. */
    static ConnectionTestResult testResultFromReply(CustomConfig config, int status, long latencyMs, String body) {
        if (status == HttpURLConnection.HTTP_OK) {
            try {
                String content = OpenAiChatProtocol.parseMessageContent(body);
                String reply = OpenAiChatProtocol.truncate(
                        OpenAiChatProtocol.redactKey(content, config.apiKey).trim(), TEST_TEXT_MAX_CHARS);
                return newTestResult(config, status, latencyMs, true, reply);
            } catch (JSONException ex) {
                return newTestResult(config, status, latencyMs, false, describeErrorBody(body, config.apiKey));
            }
        }

        return newTestResult(config, status, latencyMs, false, describeErrorBody(body, config.apiKey));
    }

    /** The error text of an answer body without the key: the server's message, or else the start of the body. */
    private static String describeErrorBody(String body, String apiKey) {
        String redactedBody = OpenAiChatProtocol.redactKey(body, apiKey);
        String message = OpenAiChatProtocol.parseErrorMessage(redactedBody);
        // Parsing unescapes the text, so the key can be in it again.
        message = message.isEmpty() ? redactedBody : OpenAiChatProtocol.redactKey(message, apiKey);

        String oneLine = message.replaceAll("\\s+", " ").trim();
        return OpenAiChatProtocol.truncate(oneLine, TEST_TEXT_MAX_CHARS);
    }

    /**
     * Translates lines with the custom provider in one non-streamed request.
     *
     * @param onConnection called with the open connection so the caller can disconnect it to cancel.
     * @return one entry per line, null where the model returned nothing usable for it.
     * @throws ChatException if the provider could not be reached or did not answer with a translation.
     */
    public static List<String> translateLines(List<String> lines, String targetLang, int readTimeoutMs,
                                              Consumer<HttpURLConnection> onConnection) throws ChatException {
        CustomConfig config = readCustomConfig();
        try {
            JSONObject body = OpenAiChatProtocol.buildCustomBody(config.model, lines, targetLang);
            HttpURLConnection conn = openConnection(config.endpointUrl, config.apiKey,
                    body.toString().getBytes(StandardCharsets.UTF_8), readTimeoutMs);
            onConnection.accept(conn);
            try {
                return readTranslatedLines(conn, config, lines.size());
            } finally {
                conn.disconnect();
            }
        } catch (ChatException ex) {
            throw ex;
        } catch (IOException | JSONException ex) {
            String reason = OpenAiChatProtocol.describeFailure(ex, config.apiKey, 150);
            throw new ChatException("Custom request failed: " + reason, 0, reason, 0, ex);
        }
    }

    private static List<String> readTranslatedLines(HttpURLConnection conn, CustomConfig config, int lineCount)
            throws IOException, JSONException {
        final int code = conn.getResponseCode();
        if (code != HttpURLConnection.HTTP_OK) {
            String detail = OpenAiChatProtocol.redactKey(
                    OpenAiChatProtocol.parseErrorMessage(readErrorBody(conn)), config.apiKey);
            throw new ChatException("Custom HTTP status: " + code + (detail.isEmpty() ? "" : " " + detail),
                    code, detail, retryAfterMs(conn), null);
        }

        String content = OpenAiChatProtocol.parseMessageContent(Requester.parseString(conn));
        return OpenAiChatProtocol.parseNumberedOutput(content, lineCount);
    }
}
