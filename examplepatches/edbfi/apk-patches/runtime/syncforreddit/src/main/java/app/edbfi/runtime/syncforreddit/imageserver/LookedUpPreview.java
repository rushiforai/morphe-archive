// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.imageserver;

import app.edbfi.behaviour.net.http.Http;
import app.edbfi.runtime.previews.RecentFailures;
import java.io.IOException;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * A preview Sync loads from its developer's image server, which refuses it (401), looked up at the service it is from
 * instead. Runs in Sync's image client, after its own interceptor. The lookup goes over {@code transport}: Sync's API
 * client, so its DNS over HTTPS setting applies, with no cookies or cache. The image goes through the rest of the image
 * client, and Glide caches it under the preview's URL, so each preview is looked up once.
 */
public abstract class LookedUpPreview implements Interceptor {
    /**
     * The time a lookup's request gets to connect, and for each read. Nearly every preview's call is to the image
     * server's host, and OkHttp runs five at once per host: a service that hangs must not hold the other previews up,
     * with up to two requests each. The image itself is larger and keeps the image client's own timeouts.
     */
    protected static final int TIMEOUT_MS = 4_000;

    private final Http.Transport transport;
    private final RecentFailures failed = new RecentFailures();

    protected LookedUpPreview(Http.Transport transport) {
        this.transport = transport;
    }

    /** What to look up for an image's URL, or null for one that isn't this service's preview. */
    protected abstract String link(String url);

    /**
     * The URL of the link's image, asked for over {@code transport}. Throws IOException only for a lost connection:
     * any other exception is the service's answer, and is remembered.
     */
    protected abstract String image(String link, Http.Transport transport) throws Exception;

    /** Throws only IOException: anything else thrown here would crash Sync on OkHttp's thread. */
    @Override
    public final Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        String url = request.url().toString();
        String link = link(url);
        if (link == null) return chain.proceed(request);
        if (failed.has(url)) throw new IOException("Preview failed recently: " + url);
        try {
            String image = image(link, (method, to, headers, body, followRedirects, timeoutMs, maxBytes) -> {
                checkWanted(chain);
                return transport.send(method, to, headers, body, followRedirects, timeoutMs, maxBytes);
            });
            checkWanted(chain);
            // Sync's interceptor set the User-Agent it sends Reddit; the service gets the system's own.
            Response response = chain.proceed(request.newBuilder().url(image).header("User-Agent", Http.systemUserAgent()).build());
            // Glide fails on any other answer: don't ask again each time the preview scrolls into view.
            if (response.code() / 100 != 2) failed.add(url);
            return response;
        } catch (IOException lost) {
            // A lost connection is tried again when the preview next shows.
            throw lost;
        } catch (Exception answer) {
            // Nothing to show, a malformed or too large reply, a bad link, or an image URL OkHttp refuses.
            failed.add(url);
            throw new IOException("Preview failed: " + url, answer);
        }
    }

    /** Glide's cancelling stops the image, but not a lookup's request already sent: at least nothing more is sent. */
    private static void checkWanted(Chain chain) throws IOException {
        if (chain.call().isCanceled()) throw new IOException("Canceled");
    }
}
