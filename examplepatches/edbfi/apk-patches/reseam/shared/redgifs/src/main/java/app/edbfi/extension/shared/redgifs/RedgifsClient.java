// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.shared.redgifs;

import app.edbfi.behaviour.redgifs.api.RedgifsApi;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Redgifs' API over HTTPS on the calling thread, outside the apps' own clients: no certificate pins, no cache, no
 * cookies, and only the headers {@link RedgifsApi} gives.
 */
public final class RedgifsClient implements RedgifsApi.Transport {
    static final int MAX_RESPONSE_BYTES = 1024 * 1024;

    private final int timeoutMs;

    /** {@code timeoutMs} applies to the connection and to each read. */
    public RedgifsClient(int timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    @Override
    public RedgifsApi.Reply get(String url, Map<String, String> headers, boolean followRedirects) throws IOException {
        if (!url.startsWith(RedgifsApi.API + "/")) throw new IllegalArgumentException("Not Redgifs' API: " + url);
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setRequestMethod("GET");
            connection.setInstanceFollowRedirects(followRedirects);
            connection.setConnectTimeout(timeoutMs);
            connection.setReadTimeout(timeoutMs);
            connection.setUseCaches(false);
            for (Map.Entry<String, String> header : headers.entrySet()) {
                connection.setRequestProperty(header.getKey(), header.getValue());
            }
            int status = connection.getResponseCode();
            Map<String, String> replyHeaders = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
            for (Map.Entry<String, List<String>> header : connection.getHeaderFields().entrySet()) {
                if (header.getKey() != null && !header.getValue().isEmpty()) {
                    replyHeaders.put(header.getKey(), header.getValue().get(0));
                }
            }
            InputStream body = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
            return new RedgifsApi.Reply(status, body == null ? new byte[0] : read(body), replyHeaders);
        } finally {
            connection.disconnect();
        }
    }

    /** The whole body. Too large a one is a refusal, not a lost connection, so it isn't IOException. */
    static byte[] read(InputStream input) throws IOException {
        try (InputStream stream = input) {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            int count;
            while ((count = stream.read(chunk)) >= 0) {
                if (buffer.size() + count > MAX_RESPONSE_BYTES) {
                    throw new IllegalStateException("Redgifs response exceeded the size limit");
                }
                buffer.write(chunk, 0, count);
            }
            return buffer.toByteArray();
        }
    }
}
