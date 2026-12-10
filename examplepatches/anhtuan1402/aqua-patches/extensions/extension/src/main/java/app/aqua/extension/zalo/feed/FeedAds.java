package app.aqua.extension.zalo.feed;

import android.content.Context;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

import app.aqua.extension.zalo.settings.AquaPrefs;
import app.aqua.extension.zalo.shared.ZaloEnv;

/** Removes sponsored items from the Timeline feed. */
@SuppressWarnings("unused")
public final class FeedAds {
    private static final String TAG = "AquaFeedAds";

    private FeedAds() { }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static List filterFeedAds(List items) {
        if (!isFeedAdsHidden(ZaloEnv.appContext()) || items == null || items.isEmpty()) return items;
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
            Log.w(TAG, "Feed item type unavailable", failure);
            return false;
        }
    }

    static boolean isFeedAdsHidden(Context context) {
        return AquaPrefs.bool(context, AquaPrefs.HIDE_FEED_ADS, AquaPrefs.DEFAULT_HIDE_FEED_ADS);
    }
}
