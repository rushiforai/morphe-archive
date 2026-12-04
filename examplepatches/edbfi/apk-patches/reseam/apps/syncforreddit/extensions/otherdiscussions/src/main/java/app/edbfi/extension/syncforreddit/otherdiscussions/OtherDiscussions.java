// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.syncforreddit.otherdiscussions;

import android.util.Log;
import app.reseam.runtime.Export;

/**
 * Turns Sync's "Other discussions" listing into a Reddit search for the link.
 * {@code app.edbfi.behaviour.reddit.api.OtherDiscussions} holds the rule.
 */
public final class OtherDiscussions {
    private static final String TAG = "edbfi";

    private OtherDiscussions() {}

    /**
     * Called first by Sync's posts URL builder with each of its listing keys. Returns the search key, or the key
     * unchanged. Never throws.
     */
    @Export
    public static String asSearch(String key) {
        try {
            return app.edbfi.behaviour.reddit.api.OtherDiscussions.asSearch(key);
        } catch (RuntimeException error) {
            Log.w(TAG, "Fix Other discussions failed", error);
            return key;
        }
    }
}
