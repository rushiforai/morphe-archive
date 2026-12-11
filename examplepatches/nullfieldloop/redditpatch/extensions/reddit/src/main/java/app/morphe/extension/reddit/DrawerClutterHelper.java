/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import java.util.Iterator;
import java.util.List;

/**
 * Filters clutter sections (Games on Reddit, Reddit Pro, Recently Visited, Resources,
 * Reddit Ads, Earn, Reddit Premium) out of the community sidebar drawer list.
 */
public final class DrawerClutterHelper {
    private static final String[] BLOCKED_MARKERS = new String[] {
        "GAMES_ON_REDDIT",
        "REDDIT_PRO",
        "RECENTLY_VISITED",
        "REDDIT_ADS",
        "REDDIT_PREMIUM",
        "games_on_reddit",
        "reddit_pro",
        "recently_visited",
    };

    private DrawerClutterHelper() {}

    public static void filterDrawerItems(List<?> items) {
        if (items == null || items.isEmpty()) return;
        Iterator<?> it = items.iterator();
        while (it.hasNext()) {
            Object item = it.next();
            if (item != null && isBlockedItem(item.toString())) {
                it.remove();
            }
        }
    }

    static boolean isBlockedItem(String repr) {
        if (repr == null || repr.isEmpty()) return false;
        for (String marker : BLOCKED_MARKERS) {
            if (repr.contains(marker)) {
                return true;
            }
        }
        return false;
    }
}
