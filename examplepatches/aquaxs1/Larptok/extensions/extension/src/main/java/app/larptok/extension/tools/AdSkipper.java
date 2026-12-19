package app.larptok.extension.tools;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import app.larptok.extension.LarptokLog;
import app.larptok.extension.LarptokSettings;
import app.larptok.extension.Reflect;

/**
 * Takes ads out of TikTok's feed lists before the feed reads them, so the next video simply
 * follows the one before. The checks are TikTok's own ad flags on the video (as Metra's Feed
 * filter reads them). Everything fails open: a failed check leaves the video in.
 */
public final class AdSkipper {
    public static final String KEY = "ad_skipper";

    private static final Object MISSING = new Object();
    private static final ConcurrentHashMap<String, Object> METHODS = new ConcurrentHashMap<String, Object>();
    private static volatile int skipped;
    private static volatile boolean announced;

    private AdSkipper() {
    }

    public static boolean enabled() {
        return LarptokSettings.get(KEY, true);
    }

    /** How many ads were taken out since TikTok started. */
    public static int skipped() {
        return skipped;
    }

    /** FeedItemList.getItems(): the For You list, filtered in place. */
    public static void filterFeed(Object feedItemList) {
        try {
            if (feedItemList == null || !enabled()) return;
            filterField(feedItemList, false);
        } catch (Throwable t) {
            LarptokLog.e("Ad skipper: feed", t);
        }
    }

    /** FollowFeedList.getItems(): the Following list, whose entries wrap the video. */
    public static void filterFollow(Object followFeedList) {
        try {
            if (followFeedList == null || !enabled()) return;
            filterField(followFeedList, true);
        } catch (Throwable t) {
            LarptokLog.e("Ad skipper: following", t);
        }
    }

    /** The mid-roll ad splice: true keeps the ad out (everything it splices in is an ad). */
    public static boolean dropMidAd(Object ad) {
        if (ad == null || !enabled()) return false;
        count(1);
        return true;
    }

    @SuppressWarnings("unchecked")
    private static void filterField(Object owner, boolean wrapped) throws Exception {
        Field field = Reflect.field(owner.getClass(), "items");
        if (field == null) return;
        Object value = field.get(owner);
        if (!(value instanceof List)) return;
        List<Object> items = (List<Object>) value;
        if (items.isEmpty()) return;
        if (!announced) {
            announced = true;
            Object first = wrapped ? call(items.get(0), "getAweme") : items.get(0);
            boolean check = first != null && METHODS.get(first.getClass().getName() + "#isAd") != MISSING
                    && call(first, "isAd") != null;
            LarptokLog.i("Ad skipper: watching the feed (" + items.size() + " videos, ad check "
                    + (check ? "ok" : "missing") + ")");
        }
        int ads = 0;
        for (Object item : items) {
            if (isAd(wrapped ? call(item, "getAweme") : item)) ads++;
        }
        if (ads == 0) return;
        try {
            Iterator<Object> it = items.iterator();
            while (it.hasNext()) {
                Object item = it.next();
                if (isAd(wrapped ? call(item, "getAweme") : item)) it.remove();
            }
        } catch (UnsupportedOperationException readOnly) {
            List<Object> kept = new ArrayList<Object>(items.size());
            for (Object item : items) {
                if (!isAd(wrapped ? call(item, "getAweme") : item)) kept.add(item);
            }
            field.set(owner, kept);
        }
        count(ads);
    }

    private static void count(int ads) {
        skipped += ads;
        LarptokLog.i("Ad skipper: " + ads + " ad(s) skipped (" + skipped + " since start)");
    }

    /** TikTok's own ad markers: ad, soft ad, raw ad data, promoted sound, or a post run as an ad. */
    static boolean isAd(Object aweme) {
        if (aweme == null) return false;
        try {
            if (Boolean.TRUE.equals(call(aweme, "isAd"))) return true;
            if (Boolean.TRUE.equals(call(aweme, "isSoftAd"))) return true;
            if (call(aweme, "getAwemeRawAd") != null) return true;
            if (Boolean.TRUE.equals(call(aweme, "isWithPromotionalMusic"))) return true;
            Object commerce = call(aweme, "getCommerceVideoAuthInfo");
            if (commerce != null && Boolean.TRUE.equals(call(commerce, "isPseudoAd"))
                    && call(commerce, "getPseudoAdData") != null) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /** A no-argument method call, the Method cached per class. Null when it is missing. */
    private static Object call(Object target, String name) {
        if (target == null) return null;
        String key = target.getClass().getName() + '#' + name;
        Object cached = METHODS.get(key);
        if (cached == null) {
            cached = MISSING;
            for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
                try {
                    Method method = type.getDeclaredMethod(name);
                    method.setAccessible(true);
                    cached = method;
                    break;
                } catch (NoSuchMethodException ignored) {
                } catch (Throwable t) {
                    break;
                }
            }
            METHODS.put(key, cached);
        }
        if (cached == MISSING) return null;
        try {
            return ((Method) cached).invoke(target);
        } catch (Throwable t) {
            return null;
        }
    }
}
