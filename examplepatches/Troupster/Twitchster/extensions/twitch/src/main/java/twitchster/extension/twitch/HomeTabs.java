package twitchster.extension.twitch;

import android.util.Log;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Home's tabs (Following, Live, Clips) are one list of DiscoveryFeedPage models, and Home
 * opens on Live when it is not told which page to open. Twitch keeps these model names, so
 * they are read by name here. The same places in Twitch's code are the ones ViolaTV found
 * (GPLv3, see NOTICE).
 */
@SuppressWarnings("unused")
public final class HomeTabs {
    private static final String LOCATION_PAGE = "tv.twitch.android.models.feed.DiscoveryFeedPage$FeedLocationPage";
    private static final String FOLLOWING_PAGE = "tv.twitch.android.models.feed.DiscoveryFeedPage$FollowingPage";

    private static volatile Method feedLocation;

    private HomeTabs() {
    }

    /** Injection point: the list of Home's tabs, without the Live pages. */
    public static List<?> pages(List<?> pages) {
        try {
            if (pages == null || !Settings.on(Settings.REMOVE_LIVE)) return pages;
            List<Object> kept = new ArrayList<>();
            for (Object page : pages) {
                if (!isLive(page, false)) kept.add(page);
            }
            Diagnostics.tabLists.incrementAndGet();
            Diagnostics.lastTabs = pages.size() + " to " + kept.size();
            return kept.isEmpty() || kept.size() == pages.size() ? pages : kept;
        } catch (Throwable t) {
            Log.w(Tweaks.TAG, "home tabs failed", t);
            return pages;
        }
    }

    /** Injection point: the page Home opens on. Twitch's default, Live, becomes Following. */
    public static Object opening(Object page) {
        try {
            Diagnostics.openings.incrementAndGet();
            Diagnostics.lastOpening = page == null ? "null" : page.getClass().getSimpleName() + (isLive(page, true) ? " live" : "");
            if (Settings.on(Settings.REMOVE_LIVE) && isLive(page, true)) {
                Object following = Class.forName(FOLLOWING_PAGE).getField("INSTANCE").get(null);
                if (following != null) return following;
            }
        } catch (Throwable t) {
            Log.w(Tweaks.TAG, "home opening page failed", t);
        }
        return page;
    }

    /** Whether a page is the Live tab; with [exact] false also a Live category or collection page. */
    private static boolean isLive(Object page, boolean exact) throws Exception {
        if (page == null || !LOCATION_PAGE.equals(page.getClass().getName())) return false;
        Method method = feedLocation;
        if (method == null) feedLocation = method = page.getClass().getMethod("getFeedLocation");
        Object location = method.invoke(page);
        if (location == null) return false;
        String name = location.getClass().getName();
        name = name.substring(name.lastIndexOf('$') + 1);
        return name.equals("Live") || (!exact && (name.equals("LiveCategory") || name.equals("LiveCollection")));
    }
}
