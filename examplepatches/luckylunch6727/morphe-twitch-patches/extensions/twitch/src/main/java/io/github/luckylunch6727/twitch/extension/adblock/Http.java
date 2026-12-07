package io.github.luckylunch6727.twitch.extension.adblock;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/** Small blocking HTTP helper for the extra requests of the ad blocker. Never call on the main thread. */
final class Http {
    private static final int TIMEOUT_MS = 6_000;
    private static final int MAX_BYTES = 2 * 1024 * 1024;

    private Http() {
    }

    static String get(String url, Proxy proxy) throws IOException {
        return request("GET", url, null, null, proxy);
    }

    static String postJson(String url, String json, Map<String, String> headers) throws IOException {
        return request("POST", url, json, headers, null);
    }

    private static String request(String method, String url, String body, Map<String, String> headers,
                                  Proxy proxy) throws IOException {
        if (!url.startsWith("https://") && !url.startsWith("http://")) throw new IOException("bad scheme");
        HttpURLConnection connection = (HttpURLConnection) (proxy == null
                ? new URL(url).openConnection()
                : new URL(url).openConnection(proxy));
        try {
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setRequestMethod(method);
            connection.setInstanceFollowRedirects(true);
            if (headers != null) {
                for (Map.Entry<String, String> header : headers.entrySet()) {
                    connection.setRequestProperty(header.getKey(), header.getValue());
                }
            }
            if (body != null) {
                byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setFixedLengthStreamingMode(bytes.length);
                try (OutputStream output = connection.getOutputStream()) {
                    output.write(bytes);
                }
            }
            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) throw new IOException("HTTP " + status);
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                byte[] buffer = new byte[16 * 1024];
                int read;
                while ((read = input.read(buffer)) != -1) {
                    output.write(buffer, 0, read);
                    if (output.size() > MAX_BYTES) throw new IOException("response too large");
                }
                return new String(output.toByteArray(), StandardCharsets.UTF_8);
            }
        } finally {
            connection.disconnect();
        }
    }

    /** "host:port" to an HTTP proxy, or null if the text is not valid. */
    static Proxy parseHttpProxy(String text) {
        if (text == null) return null;
        String value = text.trim();
        if (value.startsWith("http://")) value = value.substring(7);
        if (value.endsWith("/")) value = value.substring(0, value.length() - 1);
        int colon = value.lastIndexOf(':');
        if (colon <= 0) return null;
        try {
            int port = Integer.parseInt(value.substring(colon + 1));
            if (port <= 0 || port > 65535) return null;
            return new Proxy(Proxy.Type.HTTP, InetSocketAddress.createUnresolved(value.substring(0, colon), port));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
