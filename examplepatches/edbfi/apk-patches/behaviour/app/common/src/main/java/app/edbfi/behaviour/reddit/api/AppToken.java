// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.api;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Which requests take Reddit's app-only token when no account is logged in. The apps gave it only to
 * oauth.reddit.com/api/v1/ and sent everything else to www.reddit.com without a token, which Reddit now refuses (403).
 * With this, every Reddit API request carries the token, and rif sends it to oauth.reddit.com, as it does for a
 * logged-in account. The token request itself never does: it would ask for a token to get a token.
 */
public final class AppToken {
    private static final String TOKEN_PATH = "/api/v1/access_token";
    /** Reddit hosts that serve no API, as rif itself lists them. */
    private static final Set<String> NOT_API =
            new HashSet<>(Arrays.asList("about.reddit.com", "blog.reddit.com", "code.reddit.com",
                    "static.reddit.com", "thumbs.reddit.com"));

    private AppToken() {}

    /** Whether a request to this URL, given as its parts, takes the app-only token. */
    public static boolean usesAppToken(String scheme, String host, String path) {
        if (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme)) return false;
        if (host == null) return false;
        String name = host.toLowerCase(Locale.ROOT);
        if (!name.equals("reddit.com") && !name.endsWith(".reddit.com")) return false;
        if (NOT_API.contains(name)) return false;
        return path == null || !path.startsWith(TOKEN_PATH);
    }
}
