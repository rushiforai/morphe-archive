package app.template.extension.zalo.feed;

import android.content.Context;
import java.util.ArrayList;
import java.util.List;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.settings.NezumiSettings;
import app.template.extension.zalo.shared.ZaloEnv;

/** Removes sponsored items and the Zalo Video tray from the Timeline feed. */
public final class FeedAds {
    private static final int TYPE_AD = 0x51;
    private static final int TYPE_ZALO_VIDEO = 78;

    private FeedAds() { }

    public static List filterFeedItems(List items) {
        if (items == null || items.isEmpty()) return items;
        Context context = ZaloEnv.appContext(Patch.HIDE_FEED_ADS);
        boolean hideAds = NezumiSettings.isApplied("attachFeedAds")
            && NezumiPrefs.bool(context, NezumiPrefs.HIDE_FEED_ADS, false);
        boolean hideVideo = NezumiSettings.isApplied("attachFeedZaloVideo")
            && NezumiPrefs.bool(context, NezumiPrefs.HIDE_ZALO_VIDEO_IN_FEED, true);
        if (!hideAds && !hideVideo) return items;
        ArrayList filtered = new ArrayList(items.size());
        for (Object item : items) {
            int type = typeOf(item);
            if ((hideAds && type == TYPE_AD) || (hideVideo && type == TYPE_ZALO_VIDEO)) continue;
            filtered.add(item);
        }
        return filtered;
    }

    /** The feed item's view type (field c), or -1 when unavailable. */
    private static int typeOf(Object item) {
        try {
            return item == null ? -1 : item.getClass().getField("c").getInt(item);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.HIDE_FEED_ADS, "FeedAds", "feed item type unavailable (field c)", failure);
            return -1;
        }
    }
}
