/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import androidx.annotation.Nullable;

import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;

/**
 * Hide the For you tab (#30). The dashboard's row of tabs (Following, For you, Your tags and the
 * rest) is drawn from Tumblr's saved list of tabs, less the ones marked hidden in Tumblr's own tab
 * settings. Tumblr offers no way to hide For you there. The patch asks {@link #hidden} for each tab
 * as that list is filtered, so with the switch on the row is built as if For you were hidden. The
 * saved list isn't changed, so Tumblr's tab settings and what it sends back to the server stay as
 * they were, and turning the switch off brings the tab back.
 *
 * <p>For you is told from the other tabs by what Tumblr's own description of a tab says, the text
 * its {@code toString} builds: its id and logging id are {@code stuff_for_you} and its posts come
 * from {@code /v2/tabs/for_you}, the same two facts Hide followed blogs in For you goes by.
 */
public final class DashboardTabs {
    /** What the report counts each time For you is left out of the row. */
    static final String HIDDEN = "For you tab hidden";

    /** For you's id and logging id as the description writes them, each ended by its separator. */
    private static final String ID = "Tab(id=stuff_for_you,";
    private static final String LOGGING_ID = ", loggingId=stuff_for_you,";
    /** Where For you's posts come from. */
    private static final String ADDRESS = "/tabs/for_you";

    private DashboardTabs() {
    }

    /**
     * Injected where Tumblr filters its saved tabs down to the ones the dashboard shows, with the tab
     * and Tumblr's own answer for whether it's hidden (0 or 1). Answers true to leave the tab out:
     * Tumblr's answer, or true for For you while the switch is on. Never throws.
     */
    public static boolean hidden(@Nullable Object tab, int hidden) {
        try {
            if (hidden != 0) return true;
            if (tab == null || !on() || !forYou(String.valueOf(tab))) return false;
            HookStatus.counted(FamilyNames.HIDE_FOR_YOU_TAB, HIDDEN);
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_FOR_YOU_TAB, "dashboard tabs", failure);
            return hidden != 0;
        }
    }

    /** Whether [description], what a tab says of itself, is For you's: by either id, or by its address. */
    static boolean forYou(@Nullable String description) {
        return description != null && description.startsWith("Tab(")
                && (description.startsWith(ID) || description.contains(LOGGING_ID) || description.contains(ADDRESS));
    }

    private static boolean on() {
        if (!Utils.settingsReady() || !PatchFamily.Capability.FOR_YOU_TAB.installed()) return false;
        HookStatus.invoked(FamilyNames.HIDE_FOR_YOU_TAB);
        return Settings.HIDE_FOR_YOU_TAB.get();
    }
}
