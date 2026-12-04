// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

/**
 * Turns the app's "Other discussions" listing into a Reddit search for the link.
 * {@code app.edbfi.behaviour.reddit.api.OtherDiscussions} holds the rule.
 */
public final class OtherDiscussions {
    private OtherDiscussions() {}

    /** Called with each listing key the posts URL builder gets. Returns the search key, or the key unchanged. */
    public static String asSearch(String key) {
        return app.edbfi.behaviour.reddit.api.OtherDiscussions.asSearch(key);
    }
}
