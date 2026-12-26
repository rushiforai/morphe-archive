// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.links;

import app.edbfi.behaviour.net.http.WebLinks;
import java.net.URI;
import java.util.Locale;

/** Reddit's own site, which the rules for its links and requests share. */
public final class RedditHost {
    private RedditHost() {}

    /** Whether the host, in any case, is reddit.com or a subdomain. */
    public static boolean matches(String host) {
        if (host == null) return false;
        String name = host.toLowerCase(Locale.ROOT);
        return name.equals("reddit.com") || name.endsWith(".reddit.com");
    }

    /** The link as a URI if it is a plain web link ({@link WebLinks#parse}) to reddit.com or a subdomain, else null. */
    public static URI parse(String link) {
        URI uri = WebLinks.parse(link);
        return uri != null && matches(WebLinks.host(uri)) ? uri : null;
    }
}
