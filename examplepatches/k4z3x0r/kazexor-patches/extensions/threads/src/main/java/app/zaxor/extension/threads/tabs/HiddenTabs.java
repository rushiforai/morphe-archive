/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.tabs;

import java.util.ArrayList;
import java.util.List;

import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;

/**
 * Filters selected navigation tabs (Search, Create, Activity, Messages) out of Threads' bottom
 * navigation bar while always preserving Home and Profile so Settings remain reachable.
 */
public final class HiddenTabs {
    static final String HOME_TAB = "home_tab";
    static final String PROFILE_TAB = "my_profile_tab";
    static final String SEARCH_TAB = "search_tab";
    static final String ACTIVITY_TAB = "activity_feed_tab";
    static final String INBOX_TAB = "inbox_tab";

    private HiddenTabs() {
    }

    /** Pure predicate determining whether a tab name should be hidden under current switches. */
    public static boolean shouldHideTabName(String name) {
        if (name == null || name.isEmpty()) return false;
        // Home and Profile are unconditionally protected so the user can never lock themselves out.
        if (HOME_TAB.equals(name) || PROFILE_TAB.equals(name)) return false;
        if (SEARCH_TAB.equals(name)) return Settings.HIDE_TAB_SEARCH.get();
        if (ACTIVITY_TAB.equals(name)) return Settings.HIDE_TAB_ACTIVITY.get();
        if (INBOX_TAB.equals(name)) return Settings.HIDE_TAB_INBOX.get();
        if ("create".equals(name) || name.startsWith("create?")) return Settings.HIDE_TAB_CREATE.get();
        return false;
    }

    /**
     * Filters the bottom bar's tab list right before the tab row loop reads {@code List.size()}
     * and {@code List.get(i)}. Returns the original list untouched when no tabs are hidden or if
     * filtering would empty the bar.
     */
    public static List<?> filterTabs(List<?> tabs) {
        if (tabs == null || tabs.isEmpty()) return tabs;
        try {
            HookStatus.invoked(FamilyNames.HIDE_NAVIGATION_TABS);
            if (!Utils.settingsReady()) return tabs;
            if (!Settings.HIDE_TAB_SEARCH.get()
                    && !Settings.HIDE_TAB_CREATE.get()
                    && !Settings.HIDE_TAB_ACTIVITY.get()
                    && !Settings.HIDE_TAB_INBOX.get()) {
                return tabs;
            }
            List<Object> kept = new ArrayList<>(tabs.size());
            int hidden = 0;
            for (Object item : tabs) {
                String name = tabName(item);
                if (shouldHideTabName(name)) {
                    hidden++;
                } else {
                    kept.add(item);
                }
            }
            if (hidden == 0 || kept.isEmpty()) return tabs;
            HookStatus.counted(FamilyNames.HIDE_NAVIGATION_TABS, "navigation tabs hidden");
            return kept;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.HIDE_NAVIGATION_TABS, "filterTabs", t);
            return tabs;
        }
    }

    /** Rewritten by HideNavigationTabsPatch to read the tab item's id name string. */
    static String tabName(Object tab) {
        return null;
    }
}
