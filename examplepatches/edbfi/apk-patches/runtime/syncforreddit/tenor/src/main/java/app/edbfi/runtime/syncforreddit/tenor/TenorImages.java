// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.tenor;

import app.edbfi.behaviour.tenor.api.TenorLinks;
import app.edbfi.behaviour.tenor.api.TenorThumbnails;
import app.edbfi.runtime.net.http.Http;
import app.edbfi.runtime.syncforreddit.imageserver.ImageServer;
import app.edbfi.runtime.syncforreddit.imageserver.RecentFailures;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Runs in Sync's image client, after its own interceptor. Sync loads a Tenor link's preview from its developer's image
 * server ({@link ImageServer#PREFIX}), which refuses it (401). The preview comes from Tenor instead
 * ({@link TenorThumbnails}); a Tenor link with none fails here, so nothing asks that server or loads a page.
 */
public final class TenorImages implements Interceptor {
    static final String PREFIX = ImageServer.PREFIX;
    static final int TIMEOUT_MS = 10_000;

    /** Tenor over HTTPS on the calling thread, outside Sync's clients: the system's User-Agent, no cache. */
    public static final TenorThumbnails.Transport TENOR = (method, url, followRedirects) -> {
        if (!url.startsWith("https://tenor.com/")) throw new IllegalArgumentException("Not Tenor: " + url);
        Map<String, String> headers = new HashMap<>();
        headers.put("User-Agent", Http.systemUserAgent());
        // Never follows a redirect, whatever the caller asks, so the host check above covers every request. Too large
        // a body is Tenor's answer.
        Http.Reply reply = Http.answer(method, url, headers, null, false, TIMEOUT_MS, TenorThumbnails.MAX_BODY_BYTES);
        return new TenorThumbnails.Reply(reply.status, reply.body, reply.headers);
    };

    private final TenorThumbnails.Transport transport;
    private final RecentFailures failed = new RecentFailures();

    /** Answers Tenor links' previews through {@code transport}: {@link #TENOR}, or a fake in tests. */
    public TenorImages(TenorThumbnails.Transport transport) {
        this.transport = transport;
    }

    /** Adds Tenor previews to Sync's image client as it is built, on both of its paths (with and without DNS over HTTPS). */
    public static void addTo(OkHttpClient.Builder builder) {
        builder.addInterceptor(new TenorImages(TENOR));
    }

    /** Throws only IOException: anything else thrown here would crash Sync on OkHttp's thread. */
    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        String url = request.url().toString();
        if (!url.startsWith(PREFIX)) return chain.proceed(request);
        String link = url.substring(PREFIX.length());
        if (!TenorLinks.handles(link)) return chain.proceed(request);
        if (failed.has(url)) throw new IOException("Tenor preview failed recently: " + url);
        try {
            String image = TenorThumbnails.thumbnail(link, transport);
            // Sync's interceptor set the User-Agent it sends Reddit; Tenor gets the system's own.
            Response response = chain.proceed(request.newBuilder().url(image).header("User-Agent", Http.systemUserAgent()).build());
            // Glide fails on any other answer: don't ask Tenor again each time the preview scrolls into view.
            if (response.code() / 100 != 2) failed.add(url);
            return response;
        } catch (IOException lost) {
            // A lost connection is tried again when the preview next shows.
            throw lost;
        } catch (RuntimeException answer) {
            // Tenor's answer: nothing to show, a malformed or too large reply, an image OkHttp refuses.
            failed.add(url);
            throw new IOException("Tenor preview failed: " + url, answer);
        }
    }
}
