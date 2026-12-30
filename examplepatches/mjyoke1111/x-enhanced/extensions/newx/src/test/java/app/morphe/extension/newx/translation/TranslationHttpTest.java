package app.morphe.extension.newx.translation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.Test;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.GZIPOutputStream;

public final class TranslationHttpTest {
    @Test
    public void redactCredentialsMasksAuthorizationApiKeyHeadersExtraSecretAndQueryKeys() {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("authorization", "Bearer bearer-secret-123");
        headers.put("X-API-KEY", "sk-ant-secret-456");
        headers.put("X-Goog-Api-Key", "AIzaSySecret789");

        String raw = "Auth failed for bearer-secret-123, x-api-key=sk-ant-secret-456, "
                + "goog=AIzaSySecret789, extra=lt-secret-000, "
                + "url=https://generativelanguage.googleapis.com/v1beta/models/x?key=querySecretA&alt=json "
                + "and https://example.com/api?foo=1&KEY=querySecretB";

        String redacted = TranslationHttp.redactCredentials(raw, headers, "lt-secret-000");

        assertFalse(redacted.contains("bearer-secret-123"));
        assertFalse(redacted.contains("sk-ant-secret-456"));
        assertFalse(redacted.contains("AIzaSySecret789"));
        assertFalse(redacted.contains("lt-secret-000"));
        assertFalse(redacted.contains("querySecretA"));
        assertFalse(redacted.contains("querySecretB"));
        assertTrue(redacted.contains("?key=[redacted]&alt=json"));
        assertTrue(redacted.contains("&KEY=[redacted]"));
    }

    @Test
    public void redactCredentialsHandlesLowercaseHeadersAndNullOrEmptyInputs() {
        assertEquals("", TranslationHttp.redactCredentials(null, Collections.emptyMap(), null));
        assertEquals("", TranslationHttp.redactCredentials("", Collections.emptyMap(), "secret"));

        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("x-api-key", "ant-lower-key");
        headers.put("x-goog-api-key", "goog-lower-key");
        String redacted = TranslationHttp.redactCredentials(
                "Invalid keys ant-lower-key and goog-lower-key",
                headers,
                null
        );
        assertEquals("Invalid keys [redacted] and [redacted]", redacted);
    }

    @Test
    public void optNonNullStringAndRetryHelpersBehaveSafely() throws Exception {
        JSONObject json = new JSONObject("{\"empty\":null,\"value\":\"ok\"}");
        assertNull(TranslationHttp.optNonNullString(json, "empty"));
        assertEquals("default", TranslationHttp.optNonNullString(json, "empty", "default"));
        assertEquals("ok", TranslationHttp.optNonNullString(json, "value"));
        assertNull(TranslationHttp.optNonNullString(null, "value"));

        assertEquals(2000L, TranslationHttp.parseRetryAfterMs("2"));
        assertEquals(TranslationHttp.MAX_RETRY_DELAY_MS, TranslationHttp.parseRetryAfterMs("60"));
        assertEquals(-1L, TranslationHttp.parseRetryAfterMs("-5"));
        assertEquals(-1L, TranslationHttp.parseRetryAfterMs("abc"));

        assertTrue(TranslationHttp.isRetryableStatus(429));
        assertTrue(TranslationHttp.isRetryableStatus(503));
        assertFalse(TranslationHttp.isRetryableStatus(401));
        assertFalse(TranslationHttp.isRetryableStatus(403));
    }

    @Test
    public void configuresKeepAlivePropertiesAndTightenedTimeouts() throws Exception {
        assertEquals(6_000, TranslationHttp.CONNECT_TIMEOUT_MILLIS);
        assertEquals(8_000, TranslationHttp.READ_TIMEOUT_MILLIS);
        assertEquals(30_000, TranslationHttp.POST_READ_TIMEOUT_MILLIS);
        assertEquals("true", System.getProperty("http.keepAlive"));
        assertEquals("12", System.getProperty("http.maxConnections"));

        HttpURLConnection defaultHeadersConn = TranslationHttp.open(
                "GET",
                "http://127.0.0.1:1/test",
                Collections.emptyMap(),
                TranslationHttp.READ_TIMEOUT_MILLIS
        );
        try {
            assertEquals(6_000, defaultHeadersConn.getConnectTimeout());
            assertEquals(8_000, defaultHeadersConn.getReadTimeout());
            assertEquals("gzip", defaultHeadersConn.getRequestProperty("Accept-Encoding"));
        } finally {
            defaultHeadersConn.disconnect();
        }

        HttpURLConnection customEncodingConn = TranslationHttp.open(
                "GET",
                "http://127.0.0.1:1/test",
                Collections.singletonMap("accept-encoding", "identity"),
                TranslationHttp.POST_READ_TIMEOUT_MILLIS
        );
        try {
            assertEquals(30_000, customEncodingConn.getReadTimeout());
            assertEquals("identity", customEncodingConn.getRequestProperty("Accept-Encoding"));
        } finally {
            customEncodingConn.disconnect();
        }
    }

    @Test
    public void fastFailModeBypassesRetriesAndRestoresThreadLocalSafely() throws Exception {
        assertFalse(TranslationHttp.isFastFailActive());

        AtomicInteger fastFailAttempts = new AtomicInteger();
        TranslationHttp.HttpStatusException thrown = assertThrows(
                TranslationHttp.HttpStatusException.class,
                () -> TranslationHttp.runWithFastFail(true, () -> {
                    assertTrue(TranslationHttp.isFastFailActive());
                    String nested = TranslationHttp.runWithFastFail(false, () -> {
                        assertFalse(TranslationHttp.isFastFailActive());
                        return "nested-ok";
                    });
                    assertEquals("nested-ok", nested);
                    assertTrue(TranslationHttp.isFastFailActive());

                    return TranslationHttp.executeWithRetry(() -> {
                        fastFailAttempts.incrementAndGet();
                        throw new TranslationHttp.HttpStatusException(429, 3_000L, "rate limited");
                    });
                })
        );
        assertEquals(429, thrown.statusCode);
        assertEquals(1, fastFailAttempts.get());
        assertFalse(TranslationHttp.isFastFailActive());

        // Outside fast-fail, retryable statuses still retry once.
        AtomicInteger retryAttempts = new AtomicInteger();
        String recovered = TranslationHttp.executeWithRetry(() -> {
            if (retryAttempts.incrementAndGet() == 1) {
                throw new TranslationHttp.HttpStatusException(503, 1L, "busy");
            }
            return "recovered";
        });
        assertEquals("recovered", recovered);
        assertEquals(2, retryAttempts.get());

        // Non-retryable status does not retry even outside fast-fail.
        AtomicInteger nonRetryAttempts = new AtomicInteger();
        assertThrows(
                TranslationHttp.HttpStatusException.class,
                () -> TranslationHttp.executeWithRetry(() -> {
                    nonRetryAttempts.incrementAndGet();
                    throw new TranslationHttp.HttpStatusException(400, 1L, "bad request");
                })
        );
        assertEquals(1, nonRetryAttempts.get());
    }

    @Test
    public void getDecompressesGzipBodyAndRespectsExplicitAcceptEncoding() throws Exception {
        byte[] gzipped = gzip("{\"msg\":\"こんにちは\"}");
        AtomicReference<String> seenAcceptEncoding = new AtomicReference<>();

        try (ServerSocket server = new ServerSocket(0, 5, InetAddress.getLoopbackAddress())) {
            server.setSoTimeout(5_000);
            AtomicReference<Throwable> serverFailure = new AtomicReference<>();
            Thread serverThread = new Thread(() -> {
                try (Socket client = server.accept()) {
                    client.setSoTimeout(5_000);
                    BufferedInputStream in = new BufferedInputStream(client.getInputStream());
                    Map<String, String> req = readHttpRequestHeaders(in);
                    seenAcceptEncoding.set(req.get("accept-encoding"));
                    OutputStream out = client.getOutputStream();
                    String headers = "HTTP/1.1 200 OK\r\n"
                            + "Content-Encoding: GZIP\r\n"
                            + "Content-Length: " + gzipped.length + "\r\n"
                            + "Connection: close\r\n\r\n";
                    out.write(headers.getBytes(StandardCharsets.US_ASCII));
                    out.write(gzipped);
                    out.flush();
                } catch (Throwable error) {
                    serverFailure.set(error);
                }
            }, "test-http-gzip");
            serverThread.setDaemon(true);
            serverThread.start();

            String result = TranslationHttp.get(
                    "http://127.0.0.1:" + server.getLocalPort() + "/gzip",
                    Collections.emptyMap()
            );
            serverThread.join(5_000);
            assertNull(serverFailure.get());
            assertEquals("{\"msg\":\"こんにちは\"}", result);
            assertTrue(seenAcceptEncoding.get() != null && seenAcceptEncoding.get().contains("gzip"));
        }

        try (ServerSocket server = new ServerSocket(0, 5, InetAddress.getLoopbackAddress())) {
            server.setSoTimeout(5_000);
            AtomicReference<Throwable> serverFailure = new AtomicReference<>();
            Thread serverThread = new Thread(() -> {
                try (Socket client = server.accept()) {
                    client.setSoTimeout(5_000);
                    BufferedInputStream in = new BufferedInputStream(client.getInputStream());
                    Map<String, String> req = readHttpRequestHeaders(in);
                    seenAcceptEncoding.set(req.get("accept-encoding"));
                    byte[] body = "plain-ok".getBytes(StandardCharsets.UTF_8);
                    OutputStream out = client.getOutputStream();
                    String headers = "HTTP/1.1 200 OK\r\n"
                            + "Content-Length: " + body.length + "\r\n"
                            + "Connection: close\r\n\r\n";
                    out.write(headers.getBytes(StandardCharsets.US_ASCII));
                    out.write(body);
                    out.flush();
                } catch (Throwable error) {
                    serverFailure.set(error);
                }
            }, "test-http-identity");
            serverThread.setDaemon(true);
            serverThread.start();

            String result = TranslationHttp.get(
                    "http://127.0.0.1:" + server.getLocalPort() + "/plain",
                    Collections.singletonMap("Accept-Encoding", "identity")
            );
            serverThread.join(5_000);
            assertNull(serverFailure.get());
            assertEquals("plain-ok", result);
            assertEquals("identity", seenAcceptEncoding.get());
        }
    }

    @Test
    public void reusesKeepAliveSocketOn2xxAndDisconnectsWithRedactedErrorOnNon2xx() throws Exception {
        try (ServerSocket server = new ServerSocket(0, 5, InetAddress.getLoopbackAddress())) {
            server.setSoTimeout(5_000);
            AtomicInteger acceptCount = new AtomicInteger();
            AtomicInteger requestCount = new AtomicInteger();
            AtomicReference<Throwable> serverFailure = new AtomicReference<>();

            Thread serverThread = new Thread(() -> {
                try (Socket client = server.accept()) {
                    acceptCount.incrementAndGet();
                    client.setSoTimeout(5_000);
                    BufferedInputStream in = new BufferedInputStream(client.getInputStream());
                    OutputStream out = client.getOutputStream();
                    for (int i = 0; i < 2; i++) {
                        Map<String, String> req = readHttpRequestHeaders(in);
                        if (req == null) break;
                        int count = requestCount.incrementAndGet();
                        byte[] body = ("ok-" + count).getBytes(StandardCharsets.UTF_8);
                        String headers = "HTTP/1.1 200 OK\r\n"
                                + "Content-Length: " + body.length + "\r\n"
                                + "Connection: " + (i == 0 ? "keep-alive" : "close") + "\r\n\r\n";
                        out.write(headers.getBytes(StandardCharsets.US_ASCII));
                        out.write(body);
                        out.flush();
                    }
                } catch (Throwable error) {
                    serverFailure.set(error);
                }
            }, "test-http-keepalive");
            serverThread.setDaemon(true);
            serverThread.start();

            String baseUrl = "http://127.0.0.1:" + server.getLocalPort();
            assertEquals("ok-1", TranslationHttp.get(baseUrl + "/one", Collections.emptyMap()));
            assertEquals("ok-2", TranslationHttp.postRawJson(baseUrl + "/two", Collections.emptyMap(), "{\"q\":\"hi\"}", null));
            serverThread.join(5_000);
            assertNull(serverFailure.get());
            assertEquals(1, acceptCount.get());
            assertEquals(2, requestCount.get());
        }

        // Verify non-2xx error body is decoded, credentials redacted, and HttpStatusException thrown.
        byte[] gzErr = gzip("bad token secret-token-xyz");
        try (ServerSocket server = new ServerSocket(0, 5, InetAddress.getLoopbackAddress())) {
            server.setSoTimeout(5_000);
            AtomicReference<Throwable> serverFailure = new AtomicReference<>();
            Thread serverThread = new Thread(() -> {
                try (Socket client = server.accept()) {
                    client.setSoTimeout(5_000);
                    BufferedInputStream in = new BufferedInputStream(client.getInputStream());
                    readHttpRequestHeaders(in);
                    OutputStream out = client.getOutputStream();
                    String headers = "HTTP/1.1 404 Not Found\r\n"
                            + "Content-Encoding: gzip\r\n"
                            + "Content-Length: " + gzErr.length + "\r\n"
                            + "Connection: close\r\n\r\n";
                    out.write(headers.getBytes(StandardCharsets.US_ASCII));
                    out.write(gzErr);
                    out.flush();
                } catch (Throwable error) {
                    serverFailure.set(error);
                }
            }, "test-http-error");
            serverThread.setDaemon(true);
            serverThread.start();

            TranslationHttp.HttpStatusException statusEx = assertThrows(
                    TranslationHttp.HttpStatusException.class,
                    () -> TranslationHttp.get(
                            "http://127.0.0.1:" + server.getLocalPort() + "/err",
                            Collections.singletonMap("Authorization", "Bearer secret-token-xyz")
                    )
            );
            serverThread.join(5_000);
            assertNull(serverFailure.get());
            assertEquals(404, statusEx.statusCode);
            assertFalse(statusEx.getMessage().contains("secret-token-xyz"));
            assertTrue(statusEx.getMessage().contains("[redacted]"));
        }
    }

    private static byte[] gzip(String text) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (GZIPOutputStream gz = new GZIPOutputStream(bytes)) {
            gz.write(text.getBytes(StandardCharsets.UTF_8));
        }
        return bytes.toByteArray();
    }

    private static Map<String, String> readHttpRequestHeaders(BufferedInputStream in) throws IOException {
        String requestLine = readAsciiLine(in);
        if (requestLine == null) return null;
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put(":request-line", requestLine);
        String line;
        while ((line = readAsciiLine(in)) != null && !line.isEmpty()) {
            int colon = line.indexOf(':');
            if (colon > 0) {
                headers.put(
                        line.substring(0, colon).trim().toLowerCase(Locale.ROOT),
                        line.substring(colon + 1).trim()
                );
            }
        }
        String contentLength = headers.get("content-length");
        if (contentLength != null) {
            int len = Integer.parseInt(contentLength);
            byte[] body = new byte[len];
            int offset = 0;
            while (offset < len) {
                int read = in.read(body, offset, len - offset);
                if (read < 0) break;
                offset += read;
            }
        }
        return headers;
    }

    private static String readAsciiLine(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int b;
        while ((b = in.read()) != -1) {
            if (b == '\n') break;
            if (b != '\r') out.write(b);
        }
        if (b == -1 && out.size() == 0) return null;
        return out.toString(StandardCharsets.US_ASCII.name());
    }
}
