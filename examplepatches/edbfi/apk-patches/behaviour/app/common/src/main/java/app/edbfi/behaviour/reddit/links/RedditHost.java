// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.links;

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
}
