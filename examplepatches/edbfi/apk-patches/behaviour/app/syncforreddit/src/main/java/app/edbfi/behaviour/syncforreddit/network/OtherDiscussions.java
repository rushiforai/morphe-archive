// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.syncforreddit.network;

/**
 * Turns Sync's "Other discussions" listing into a Reddit search for the link. Reddit refuses the endpoints that list a
 * link's posts ({@code submit.json?url=}, {@code api/info?url=}), but its search still finds them with
 * {@code url:<link>}.
 */
public final class OtherDiscussions {
    private static final String SEEN = "seen###";
    // Sync's search key with no subreddit: search###<subreddit>###<query>.
    private static final String SEARCH = "search######url:";

    private OtherDiscussions() {}

    /**
     * Called with each listing key Sync's posts URL builder gets. {@code seen###<link>}, whose link Sync URL-encoded,
     * becomes the search {@code url:<link>}, still encoded once; every other key is returned as it was.
     * Never throws.
     */
    public static String asSearch(String key) {
        if (key == null || !key.regionMatches(true, 0, SEEN, 0, SEEN.length())) return key;
        String link = key.substring(SEEN.length());
        return link.isEmpty() ? key : SEARCH + link;
    }
}
