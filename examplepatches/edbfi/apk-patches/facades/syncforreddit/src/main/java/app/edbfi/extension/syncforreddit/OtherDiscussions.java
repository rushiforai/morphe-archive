// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import app.reseam.runtime.Export;

/**
 * Turns the app's "Other discussions" listing into a Reddit search for the link.
 * {@code app.edbfi.behaviour.syncforreddit.network.OtherDiscussions} holds the rule.
 */
public final class OtherDiscussions {
    private OtherDiscussions() {}

    /** Called with each listing key the posts URL builder gets. Returns the search key, or the key unchanged. */
    @Export
    public static String asSearch(String key) {
        return app.edbfi.behaviour.syncforreddit.network.OtherDiscussions.asSearch(key);
    }
}
