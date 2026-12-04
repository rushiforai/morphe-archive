// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import app.edbfi.behaviour.tenor.api.TenorThumbnails;
import java.util.HashMap;
import java.util.Map;

/**
 * Thumbnails for Tenor links in comments and posts, which the app loaded from its developer's image server
 * ({@link ImageServer}). {@link TenorThumbnails} holds the rules; this is its switch and transport.
 */
public final class Tenor {
    /** Tenor over HTTP, sent the system's own User-Agent, with a capped body. */
    static final TenorThumbnails.Transport TENOR = (method, url, followRedirects) -> {
        Map<String, String> headers = new HashMap<>();
        headers.put("User-Agent", Http.systemUserAgent());
        Http.Reply reply = Http.send(method, url, headers, null, followRedirects, Http.TIMEOUT_MS,
                TenorThumbnails::read);
        return new TenorThumbnails.Reply(reply.status, reply.body, reply.headers);
    };

    private Tenor() {}

    /** Turned on by the "Fix Tenor previews" patch. */
    public static boolean isEnabled() {
        return false;
    }
}
