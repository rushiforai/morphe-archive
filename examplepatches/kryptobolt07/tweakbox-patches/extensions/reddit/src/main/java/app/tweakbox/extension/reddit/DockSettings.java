package app.tweakbox.extension.reddit;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The navigation bar's saved layout: every tab Tweakbox can place, in order, each on or off. Nothing saved means the
 * bar Reddit builds, which {@link Dock} remembers as {@link #reddit}.
 */
final class DockSettings {
    /** Tabs that can be placed, by Reddit's tab names. Home first, as Reddit opens on it. */
    static final List<String> TABS = Arrays.asList(
            "Home", "Communities", "Answers", "Games", "Post", "Chat", "UnifiedInbox", "Profile",
            "Settings", "Search", "Popular", "Latest", "News", "Explore",
            "Saved", "History", "Hidden", "Upvoted", "Downvoted", "CustomFeeds", "Drafts");
    static final String HOME = "Home";
    /** Tabs that fit Reddit's bar with their labels. */
    static final int MAX_SHOWN = 6;
    private static final String FILE = "tweakbox_dock";
    private static final String LAYOUT = "layout";

    /** Reddit's own bar, as last built. */
    static volatile List<String> reddit = Arrays.asList("Home", "Communities", "Post", "UnifiedInbox", "Profile");

    private DockSettings() {}

    /** One tab in the layout. */
    static final class Tab {
        final String name;
        boolean on;

        Tab(String name, boolean on) {
            this.name = name;
            this.on = on;
        }
    }

    /** The saved layout, or Reddit's bar followed by the other tabs switched off. */
    static List<Tab> layout(Context context) {
        String saved = preferences(context).getString(LAYOUT, null);
        return normalize(saved == null ? defaults() : parse(saved));
    }

    /** Appends missing tabs switched off, keeps Home on, and trims enabled tabs past {@link #MAX_SHOWN}. */
    static List<Tab> normalize(List<Tab> tabs) {
        for (String name : TABS) if (find(tabs, name) == null) tabs.add(new Tab(name, false));
        Tab home = find(tabs, HOME);
        if (home != null) home.on = true;
        // Home counts first, then tabs in order, up to what fits.
        int shown = home != null ? 1 : 0;
        for (Tab tab : tabs) {
            if (tab == home || !tab.on) continue;
            if (shown < MAX_SHOWN) shown++;
            else tab.on = false;
        }
        // Restore older layouts without stranding the user outside the editor.
        if (!find(tabs, "Profile").on && !find(tabs, "Settings").on) {
            if (shown == MAX_SHOWN) {
                for (int i = tabs.size() - 1; i >= 0; i--) {
                    Tab tab = tabs.get(i);
                    if (tab != home && tab.on) {
                        tab.on = false;
                        break;
                    }
                }
            }
            find(tabs, "Profile").on = true;
        }
        return tabs;
    }

    static boolean route(String name) {
        return "Profile".equals(name) || "Settings".equals(name);
    }

    static boolean lastRoute(List<Tab> tabs, Tab selected) {
        if (!route(selected.name)) return false;
        for (Tab tab : tabs) if (tab != selected && tab.on && route(tab.name)) return false;
        return true;
    }

    static boolean customized(Context context) {
        return preferences(context).contains(LAYOUT);
    }

    static void save(Context context, List<Tab> tabs) {
        StringBuilder value = new StringBuilder();
        for (Tab tab : tabs) {
            if (value.length() > 0) value.append(',');
            value.append(tab.name).append(':').append(tab.on || HOME.equals(tab.name) ? '1' : '0');
        }
        preferences(context).edit().putString(LAYOUT, value.toString()).apply();
    }

    static void reset(Context context) {
        preferences(context).edit().remove(LAYOUT).apply();
    }

    /** Names of the tabs that are on, in order. */
    static List<String> shown(Context context) {
        List<String> names = new ArrayList<>();
        for (Tab tab : layout(context)) if (tab.on) names.add(tab.name);
        return names;
    }

    static List<Tab> defaults() {
        List<Tab> tabs = new ArrayList<>();
        for (String name : reddit) if (TABS.contains(name)) tabs.add(new Tab(name, true));
        return tabs;
    }

    static List<Tab> parse(String saved) {
        List<Tab> tabs = new ArrayList<>();
        for (String part : saved.split(",")) {
            int colon = part.indexOf(':');
            if (colon <= 0) continue;
            String name = part.substring(0, colon);
            if (TABS.contains(name) && find(tabs, name) == null) tabs.add(new Tab(name, part.endsWith(":1")));
        }
        return tabs;
    }

    static Tab find(List<Tab> tabs, String name) {
        for (Tab tab : tabs) if (tab.name.equals(name)) return tab;
        return null;
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }
}
