// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.network;

import app.edbfi.runtime.net.http.Http;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * The extension's requests over the client Sync sends its own API requests with, so they follow Sync's DNS over HTTPS
 * setting and share its connections. That client adds no headers and keeps no cache.
 */
public final class SyncHttp implements Http.Transport {
    /** Sync's client, asked for again each time: Sync makes a new one when its DNS over HTTPS setting changes. */
    public interface Client {
        OkHttpClient get();
    }

    private final Client client;

    SyncHttp(Client client) {
        this.client = client;
    }

    @Override
    public Http.Reply send(String method, String url, Map<String, String> headers, byte[] body, boolean followRedirects,
            int timeoutMs, int maxBytes) throws IOException {
        OkHttpClient http = client.get().newBuilder().followRedirects(followRedirects).followSslRedirects(followRedirects)
                .connectTimeout(timeoutMs, TimeUnit.MILLISECONDS).readTimeout(timeoutMs, TimeUnit.MILLISECONDS)
                .writeTimeout(timeoutMs, TimeUnit.MILLISECONDS).build();
        Request.Builder request = new Request.Builder();
        try {
            request.url(url).method(method, body == null ? null : RequestBody.create(body, null));
            for (Map.Entry<String, String> header : headers.entrySet()) request.header(header.getKey(), header.getValue());
        } catch (IllegalArgumentException refused) {
            // A URL or header OkHttp refuses.
            throw new IOException("Bad request to " + url, refused);
        }
        try (Response response = http.newCall(request.build()).execute()) {
            // The body of a redirect the caller follows itself is never read.
            boolean redirect = !followRedirects && response.isRedirect() && response.header("Location") != null;
            return redirect ? reply(response, new byte[0]) : reply(response, maxBytes);
        }
    }

    /** The whole answer, with every value of each header. Throws {@link Http.TooLarge} for a body over the limit. */
    static Http.Reply reply(Response response, int maxBytes) throws IOException {
        return reply(response, Http.read(response.body().byteStream(), maxBytes));
    }

    private static Http.Reply reply(Response response, byte[] body) {
        Map<String, List<String>> fields = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        fields.putAll(response.headers().toMultimap());
        Map<String, String> first = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Map.Entry<String, List<String>> field : fields.entrySet()) first.put(field.getKey(), field.getValue().get(0));
        return new Http.Reply(response.code(), body, first, fields);
    }
}
