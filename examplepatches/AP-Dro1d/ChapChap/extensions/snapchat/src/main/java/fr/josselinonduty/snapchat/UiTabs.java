package fr.josselinonduty.snapchat;

import android.util.Log;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** UI helpers for the tab bar. Filtering is driven by runtime preferences plus optional patch bits. */
public final class UiTabs {
    private UiTabs() {}

    public static final int MAP = 1;
    public static final int STORIES = 2;
    public static final int SPOTLIGHT = 4;

    // 14.33.1.0 icon container ids, kept as a fallback if pageType= disappears from toString().
    private static final int ID_MAP = 0x7f0b1196;
    private static final int ID_STORIES = 0x7f0b1190;
    private static final int ID_SPOTLIGHT_A = 0x7f0b11a0;
    private static final int ID_SPOTLIGHT_B = 0x7f0b119e;

    private static final Pattern ENDS = Pattern.compile("sourcePageType=(\\w+), destinationPageType=(\\w+)");
    private static final Pattern PAGE_TYPE = Pattern.compile("\\bpageType=(\\w+)");

    private static int hidden;
    // The app's tab model getter returns a cached list; the bar controller relies on that
    // stability (a fresh list per call breaks the selected-tab icon). Cache per source list+mask.
    private static List<?> source;
    private static int sourceMask;
    private static List<Object> cached;
    // The pages in bar order, and every page object met by a transition, by name.
    private static final List<String> order = new ArrayList<>();
    private static final Map<String, Object> pages = new HashMap<>();

    public static synchronized void hide(int mask) {
        hidden |= mask;
    }

    private static int currentMask() {
        int mask = hidden;
        if (Prefs.getBool(Prefs.HIDE_MAP_TAB, false)) mask |= MAP;
        if (Prefs.getBool(Prefs.HIDE_STORIES_TAB, false)) mask |= STORIES;
        if (Prefs.getBool(Prefs.HIDE_SPOTLIGHT_TAB, false)) mask |= SPOTLIGHT;
        return mask;
    }

    public static synchronized List<Object> filter(List<?> tabs) {
        if (tabs == null) return null;
        int mask = currentMask();
        if (cached != null && tabs == source && mask == sourceMask) {
            return cached;
        }
        List<Object> kept = new ArrayList<>();
        order.clear();
        for (Object tab : tabs) {
            order.add(pageName(tab));
            if ((mask & maskOf(tab)) == 0) {
                kept.add(tab);
            }
        }
        source = tabs;
        sourceMask = mask;
        cached = Collections.unmodifiableList(kept);
        return cached;
    }

    private static String pageName(Object tab) {
        if (tab == null) return null;
        try {
            // The labels of the tab's toString() survive obfuscation, unlike its field names.
            Matcher page = PAGE_TYPE.matcher(tab.toString());
            return page.find() ? page.group(1) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int maskOf(Object tab) {
        String name = pageName(tab);
        if (name != null) return maskOfName(name);
        // 14.33.1.0 fallback: read field `b` (the tab's icon container id).
        try {
            Field f = tab.getClass().getDeclaredField("b");
            f.setAccessible(true);
            switch (f.getInt(tab)) {
                case ID_MAP:
                    return MAP;
                case ID_STORIES:
                    return STORIES;
                case ID_SPOTLIGHT_A:
                case ID_SPOTLIGHT_B:
                    return SPOTLIGHT;
                default:
                    return 0;
            }
        } catch (Throwable e) {
            Log.w("PatchSettings", "tab without a page type, kept: " + tab);
            return 0;
        }
    }

    private static int maskOfName(String name) {
        switch (name) {
            case "Map": return MAP;
            case "DiscoverFeed": return STORIES;
            case "Spotlight":
            // Takes Spotlight's place on some accounts.
            case "SEARCH_V2_FIFTH_TAB_MAIN_PAGE_TYPE": return SPOTLIGHT;
            default: return 0;
        }
    }

    /**
     * Called by patched bytecode when a page transition is built: a removed destination becomes the
     * next shown page in the direction of travel. A swipe knows its direction, whatever its source
     * (often unknown); without one, the source page stays.
     */
    public static synchronized Object redirect(Object gesture, Object from, Object to) {
        if (to == null) return null;
        String target = to.toString();
        pages.put(target, to);
        if (from != null) pages.put(from.toString(), from);
        int mask = currentMask();
        int index = order.indexOf(target);
        int step = direction(gesture, from, index);
        if ((mask & maskOfName(target)) == 0 || step == 0) {
            return to;
        }
        for (int i = index + step; i >= 0 && i < order.size(); i += step) {
            String name = order.get(i);
            Object page = pages.get(name);
            if (page != null && (mask & maskOfName(name)) == 0) {
                return page;
            }
        }
        return from != null ? from : to;
    }

    private static int direction(Object gesture, Object from, int target) {
        String name = String.valueOf(gesture);
        if (name.equals("LEFT_TO_RIGHT")) return -1;
        if (name.equals("RIGHT_TO_LEFT")) return 1;
        return from == null ? 0 : Integer.signum(target - order.indexOf(from.toString()));
    }

    private static boolean moves(Object transition) {
        if (transition == null) return false;
        Matcher ends = ENDS.matcher(transition.toString());
        if (!ends.find()) return true;
        boolean removed = (currentMask() & maskOfName(ends.group(2))) != 0;
        return !removed && !ends.group(1).equals(ends.group(2));
    }

    /** Drops a transition that stays on its page or ends on a removed one: a swipe at the bar's end. */
    public static synchronized Collection<?> moving(Collection<?> transitions) {
        List<Object> kept = new ArrayList<>();
        for (Object transition : transitions) {
            if (moves(transition)) kept.add(transition);
        }
        return kept.size() == transitions.size() ? transitions : kept;
    }
}
