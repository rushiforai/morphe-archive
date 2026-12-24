// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.tenor;

import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.tenor.api.TenorLinks;
import app.edbfi.behaviour.tenor.api.TenorThumbnails;
import app.edbfi.runtime.syncforreddit.imageserver.ImageServer;
import app.edbfi.runtime.syncforreddit.imageserver.LookedUpPreview;
import app.edbfi.runtime.syncforreddit.network.SyncHttp;
import java.io.IOException;
import java.util.Collections;
import okhttp3.OkHttpClient;

/**
 * Previews of Tenor links, from Tenor ({@link TenorThumbnails}). A Tenor link with none fails here, so nothing asks
 * Sync's image server or loads a page.
 */
public final class TenorImages extends LookedUpPreview {
    static final String PREFIX = ImageServer.PREFIX;

    /** Asks Tenor for its links' previews over {@code transport}: {@link SyncHttp}, or a fake in tests. */
    public TenorImages(Http.Transport transport) {
        super(transport);
    }

    /**
     * Adds Tenor previews to Sync's image client as it is built, on both of its paths (with and without DNS over HTTPS).
     * Tenor is asked with Sync's {@code client}: the rest of the image client would follow a share link's redirect.
     */
    public static void addTo(OkHttpClient.Builder builder, SyncHttp.Client client) {
        builder.addInterceptor(new TenorImages(new SyncHttp(client)));
    }

    @Override
    protected String link(String url) {
        if (!url.startsWith(PREFIX)) return null;
        String link = url.substring(PREFIX.length());
        return TenorLinks.handles(link) ? link : null;
    }

    @Override
    protected String image(String link, Http.Transport transport) throws IOException {
        // Never follows a redirect, whatever the caller asks, so ask's host check covers every request.
        return TenorThumbnails.thumbnail(link, (method, url, followRedirects) -> ask(transport, method, url));
    }

    /** One request to Tenor, sent only the system's User-Agent. Too large a body is Tenor's answer. */
    static Http.Reply ask(Http.Transport transport, String method, String url) throws IOException {
        if (!url.startsWith("https://tenor.com/")) throw new IllegalArgumentException("Not Tenor: " + url);
        return Http.answer(transport, method, url, Collections.singletonMap("User-Agent", Http.systemUserAgent()), false,
                TIMEOUT_MS, TenorThumbnails.MAX_BODY_BYTES);
    }
}
