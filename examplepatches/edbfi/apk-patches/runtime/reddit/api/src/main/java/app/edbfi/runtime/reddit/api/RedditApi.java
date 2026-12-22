// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.reddit.api;

import app.edbfi.behaviour.reddit.api.AppToken;
import app.edbfi.behaviour.reddit.api.MoreComments;
import app.edbfi.runtime.net.http.Http;
import app.edbfi.runtime.net.http.Redirects;
import java.io.IOException;
import java.net.URI;
import java.util.Map;

/**
 * Reddit API pages the extensions read themselves with the app's token, such as a post's page or a comment's: a GET
 * whose every hop must be an https Reddit API URL on the one host the app sent the token to.
 */
public final class RedditApi {
    /** Redirects followed by hand, at most. */
    public static final int MAX_REDIRECTS = 5;
    /** A page's size, at most: a comment page of {@code limit=500} can run to several megabytes. */
    public static final int MAX_BYTES = 16 * 1024 * 1024;

    private RedditApi() {}

    /**
     * A GET of {@code url} on {@code host} with {@code headers}, the app's token among them. Redirects are followed
     * only to {@link #allowed} URLs; anything else throws IOException before it is sent.
     */
    public static Http.Reply get(Http.Transport transport, String url, String host, Map<String, String> headers,
            int timeoutMs) throws IOException {
        if (!allowed(url, host)) throw new IOException("Not a Reddit API URL on " + host + ": " + url);
        return Redirects.get(transport, url, headers, on(host), MAX_REDIRECTS, timeoutMs, MAX_BYTES);
    }

    /**
     * Whether {@code url} is an https URL on {@code host}, without user info, on the default port, that takes Reddit's
     * token.
     */
    public static boolean allowed(String url, String host) {
        return Redirects.allowed(url, on(host));
    }

    private static Redirects.Allowed on(final String host) {
        return new Redirects.Allowed() {
            @Override
            public boolean allows(URI uri) {
                return host != null && host.equalsIgnoreCase(uri.getHost())
                        && AppToken.usesAppToken(uri.getScheme(), uri.getHost(), uri.getPath());
            }
        };
    }

    /** A comment page's reply, with the rate limit Reddit reported. */
    public static MoreComments.Page commentPage(Http.Reply reply) {
        return new MoreComments.Page(reply.status, reply.header("X-Ratelimit-Remaining"),
                reply.header("X-Ratelimit-Reset"), reply.body);
    }
}
