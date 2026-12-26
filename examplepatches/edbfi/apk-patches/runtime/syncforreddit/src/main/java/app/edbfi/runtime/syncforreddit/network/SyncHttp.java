// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.network;

import app.edbfi.behaviour.net.http.Http;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * The extension's requests over the client Sync sends its own API requests with, so they follow Sync's DNS over HTTPS
 * setting and share its connections. That client adds no headers and keeps no cache.
 */
public final class SyncHttp implements Http.Transport {
    /** Sync's client, asked for with each request: Sync builds it as it starts, by its DNS over HTTPS setting. */
    public interface Client {
        OkHttpClient get();
    }

    /** Told of each request's call before it is sent, so that the app can cancel it. */
    interface Calls {
        void started(Call call);
    }

    private final Client client;
    private final Calls calls;

    public SyncHttp(Client client) {
        this(client, call -> {});
    }

    SyncHttp(Client client, Calls calls) {
        this.client = client;
        this.calls = calls;
    }

    @Override
    public Http.Reply send(String method, String url, Map<String, String> headers, byte[] body, int timeoutMs,
            int maxBytes) throws IOException {
        OkHttpClient sync = client.get();
        // An upload's long timeout is for sending it, not for reaching the server.
        OkHttpClient http = sync.newBuilder().followRedirects(false)
                .connectTimeout(Math.min(timeoutMs, sync.connectTimeoutMillis()), TimeUnit.MILLISECONDS)
                .readTimeout(timeoutMs, TimeUnit.MILLISECONDS).writeTimeout(timeoutMs, TimeUnit.MILLISECONDS).build();
        Request.Builder request = new Request.Builder();
        try {
            request.url(url).method(method, body == null ? null : RequestBody.create(body, null));
            for (Map.Entry<String, String> header : headers.entrySet()) request.header(header.getKey(), header.getValue());
        } catch (IllegalArgumentException refused) {
            // A URL or header OkHttp refuses.
            throw new IOException("Bad request to " + url, refused);
        }
        Call call = http.newCall(request.build());
        calls.started(call);
        try (Response response = call.execute()) {
            byte[] content = response.code() == 200 && maxBytes > 0 ? Http.read(response.body().byteStream(), maxBytes) : null;
            return Http.Reply.received(response.code(), content, response.headers().toMultimap());
        }
    }
}
