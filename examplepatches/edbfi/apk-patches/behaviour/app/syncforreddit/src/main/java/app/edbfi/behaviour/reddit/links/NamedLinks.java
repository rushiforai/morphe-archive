// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.links;

import app.edbfi.behaviour.net.http.WebLinks;
import java.net.URI;
import java.util.regex.Pattern;

/**
 * Links to a subreddit, user or multireddit in a form Sync doesn't know. It takes only the question mark out before it
 * matches the whole link, so what follows the name, as in {@code reddit.com/r/pics/?utm_source=share}, made it another
 * kind of link. Its patterns also know subreddits and users only on reddit.com, www and m, and subreddits only over
 * https.
 */
public final class NamedLinks {
    /**
     * Reddit's addresses for the same pages: reddit.com, www, m, old, new, i, amp, and two letters with or without a
     * region, which are np, sh and languages such as de or pt-br. Not its other hosts, such as oauth or preview.
     */
    private static final Pattern SAME_SITE =
            Pattern.compile("((www|m|old|new|i|amp|[a-z]{2}(-[a-z]{2})?)\\.)?reddit\\.com");

    private NamedLinks() {}

    /** The link up to its query or fragment, on https://www.reddit.com if on any of Reddit's addresses for it. */
    public static String plain(String link) {
        String stripped = strip(link);
        URI uri = RedditHost.parse(stripped);
        if (uri == null || !SAME_SITE.matcher(WebLinks.host(uri)).matches()) return stripped;
        return "https://www.reddit.com" + uri.getRawPath();
    }

    /**
     * Sync also passes names here, of subreddits and of its own feeds, such as {@code subs-search######cats}. Those stay
     * whole: only a link has a slash before its first {@code ?} or {@code #}.
     */
    private static String strip(String link) {
        if (link == null) return null;
        for (int at = 0; at < link.length(); at++) {
            char next = link.charAt(at);
            if (next == '?' || next == '#') return link.lastIndexOf('/', at) < 0 ? link : link.substring(0, at);
        }
        return link;
    }
}
