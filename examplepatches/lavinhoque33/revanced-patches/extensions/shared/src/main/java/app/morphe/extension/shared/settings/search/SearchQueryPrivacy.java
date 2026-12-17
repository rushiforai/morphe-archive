/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.settings.search;

/** Once a nonempty draft is local-only, editing it or changing models does not make it shareable. */
final class SearchQueryPrivacy {
    // Also read immediately before a legacy cloud request writes its body.
    private volatile boolean localOnly;

    void onQueryChanged(String query, boolean onDeviceSelected) {
        if (query.isEmpty()) {
            reset();
        } else if (onDeviceSelected) {
            protect();
        }
    }

    void protect() {
        localOnly = true;
    }

    void reset() {
        localOnly = false;
    }

    boolean mayShare() {
        return !localOnly;
    }
}
