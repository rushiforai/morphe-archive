package io.github.sabopura.violatv.layout;

import java.util.ArrayList;
import java.util.List;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Patched;

/**
 * Home's shared hooks (the core feature "home tabs"): Twitch makes Home's tabs from one list, and a method
 * takes one hook, so the features that take a tab off (Hide parts of Home: Live; Hide Clips: Clips) work
 * through this one. Each reads its own switch.
 *
 * Taking a page off moves the pages after it, and Home finds the page to open by its place in the list.
 * So Clips stays when Home is opened on it (a link to a clip in Home's Clips), and the page Twitch falls
 * back to is looked up again in the shorter list. Live is Twitch's own choice whenever nothing is asked for,
 * so opening on Live keeps nothing: Home then opens on its first page.
 */
public final class HomeTabs {
    private static final int FEATURE = Features.CORE_HOME_TABS;
    static final String LOCATION_PAGE = "tv.twitch.android.models.feed.DiscoveryFeedPage$FeedLocationPage";

    enum Kind { LIVE, CLIPS, OTHER }

    private static volatile Patched patched;
    private static volatile boolean openingOnClips;
    /** The last list of tabs Twitch made and the one Home got instead, for the fallback page. */
    private static volatile Object lastProvider;
    private static volatile List<?> lastMade;
    private static volatile List<?> lastShown;

    private HomeTabs() {
    }

    /** Hook (ReplaceReturn of the page Home opens on): remembers whether it is Clips. */
    public static Object opening(Object page) {
        try {
            openingOnClips = kind(page) == Kind.CLIPS;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return page;
    }

    /** Hook (ReplaceReturn of Home's tab list, signed in or out): the list without the tabs the features hide. */
    public static List<?> pages(Object provider, List<?> pages) {
        try {
            boolean live = applied(Features.INTERFACE_HIDE_HOME_SECTIONS) && HomeSections.hidesLiveTab();
            boolean clips = applied(Features.INTERFACE_HIDE_CLIPS) && Clips.hidesHomeTab();
            List<Object> shown = kept(pages, live, clips);
            // Signed out, Home has only Live and Clips: with both hidden it would have no page at all. Live stays then,
            // Home's own page; Clips still goes, as its switch says (it stayed with Live, 2026-12-01, Q3-3).
            if (shown.isEmpty()) shown = kept(pages, false, clips);
            List<?> result = shown.isEmpty() || shown.size() == pages.size() ? pages : shown;
            lastProvider = provider;
            lastMade = pages;
            lastShown = result;
            return result;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return pages;
        }
    }

    /** [pages] without Live's ([live]) and Clips' ([clips]) pages; Clips stays while Home opens on it. */
    private static List<Object> kept(List<?> pages, boolean live, boolean clips) {
        List<Object> shown = new ArrayList<>();
        for (Object page : pages) {
            Kind kind = kind(page);
            boolean hidden = kind == Kind.LIVE ? live : kind == Kind.CLIPS && clips && !openingOnClips;
            if (!hidden) shown.add(page);
        }
        return shown;
    }

    /**
     * Hook (ReplaceReturn of the place of Home's fallback page, which Home opens when the page it was asked
     * for is not there): the same page's place in the shorter list, or the first page when it was hidden.
     */
    public static int firstPage(Object provider, int index) {
        try {
            List<?> made = lastMade, shown = lastShown;
            if (provider != lastProvider || made == null || shown == null || index < 0 || index >= made.size()) return index;
            return Math.max(shown.indexOf(made.get(index)), 0);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return index;
        }
    }

    /** Which tab a page of Home is: a page of a feed location (Live, Clips, or one of their categories) or another. */
    static Kind kind(Object page) {
        if (page == null || !LOCATION_PAGE.equals(page.getClass().getName())) return Kind.OTHER;
        Object location = locationOf(page);
        if (location == null) return Kind.OTHER;
        String name = location.getClass().getName();
        switch (name.substring(name.lastIndexOf('$') + 1)) {
            case "Live":
            case "LiveCategory":
            case "LiveCollection":
                return Kind.LIVE;
            case "Clips":
            case "ClipsCategory":
                return Kind.CLIPS;
            default:
                return Kind.OTHER;
        }
    }

    /** Whether the patch put [feature] in (read from the ledger once). */
    static boolean applied(int feature) {
        Patched known = patched;
        if (known == null) patched = known = Patched.read();
        return known.applied(feature);
    }

    /** Bridge: the page's feed location (FeedLocationPage.getFeedLocation()). */
    static Object locationOf(Object page) {
        return null;
    }
}
