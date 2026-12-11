package org.ungoogled.car;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/** Small blocking HTTP calls to the DuoAuto server. */
final class CarHubHttp {
    private static final int TIMEOUT_MS = 10_000;

    static final class Response {
        final int code;
        final byte[] body;

        Response(int code, byte[] body) {
            this.code = code;
            this.body = body;
        }

        String text() {
            return new String(body, StandardCharsets.UTF_8);
        }
    }

    private CarHubHttp() {
    }

    static Response postJson(String url, String json, String timestamp, String signature) throws IOException {
        return post(url, json.getBytes(StandardCharsets.UTF_8), Map.of(
                "Content-Type", "application/json; charset=utf-8",
                "X-Timestamp", timestamp,
                "X-Signature", signature));
    }

    static Response postProbe(String url, byte[] envelope, String timestamp, String deviceId) throws IOException {
        return post(url, envelope, Map.of(
                "Content-Type", "application/octet-stream",
                "X-Timestamp", timestamp,
                "X-Device-Id", deviceId,
                "X-Protocol-Version", "2"));
    }

    static byte[] get(String url, int maxBytes) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            if (connection.getResponseCode() != 200) throw new IOException("HTTP " + connection.getResponseCode());
            return read(connection.getInputStream(), maxBytes);
        } finally {
            connection.disconnect();
        }
    }

    private static Response post(String url, byte[] body, Map<String, String> headers) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setDoOutput(true);
            connection.setFixedLengthStreamingMode(body.length);
            for (Map.Entry<String, String> header : headers.entrySet()) {
                connection.setRequestProperty(header.getKey(), header.getValue());
            }
            try (OutputStream out = connection.getOutputStream()) {
                out.write(body);
            }
            int code = connection.getResponseCode();
            InputStream in = code >= 400 ? connection.getErrorStream() : connection.getInputStream();
            return new Response(code, in == null ? new byte[0] : read(in, 256 * 1024));
        } finally {
            connection.disconnect();
        }
    }

    private static byte[] read(InputStream in, int maxBytes) throws IOException {
        try (InputStream stream = in) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int n;
            while ((n = stream.read(buffer)) >= 0) {
                out.write(buffer, 0, n);
                if (out.size() > maxBytes) throw new IOException("response too large");
            }
            return out.toByteArray();
        }
    }
}
