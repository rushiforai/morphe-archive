/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.feed;

import android.content.Context;
import java.util.ArrayList;
import java.util.List;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/** Removes sponsored items from the Timeline feed. */
public final class FeedAds {
    private FeedAds() { }

    public static List filterFeedAds(List items) {
        if (!isFeedAdsHidden(ZaloEnv.appContext(Patch.HIDE_FEED_ADS)) || items == null || items.isEmpty()) return items;
        ArrayList filtered = new ArrayList(items.size());
        for (Object item : items) {
            if (!isFeedAdItem(item)) filtered.add(item);
        }
        return filtered;
    }

    private static boolean isFeedAdItem(Object item) {
        try {
            return item != null && item.getClass().getField("c").getInt(item) == 0x51;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.HIDE_FEED_ADS, "FeedAds", "feed item type unavailable (field c)", failure);
            return false;
        }
    }

    static boolean isFeedAdsHidden(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_FEED_ADS, false);
    }
}
