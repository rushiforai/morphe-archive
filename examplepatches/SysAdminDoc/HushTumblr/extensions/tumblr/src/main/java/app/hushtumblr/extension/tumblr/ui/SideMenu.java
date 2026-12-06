/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import androidx.annotation.Nullable;

import java.util.List;

import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.BooleanSetting;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;

/**
 * Which rows Tumblr's side menu lists while Hide the side menu leaves it in place.
 *
 * <p>Tumblr 47.3.0.110's new dashboard header has a menu button that opens a side drawer. One
 * method builds the drawer's rows into a list, one {@code List.add} per row, and the drawer lists
 * Explore, Communities, Activity, TumblrMart and Go Premium whatever the tab and TumblrMart
 * switches say. The patch swaps the {@code add} of each of those five rows for the matching hook
 * here, which adds the row unless the switch that hides that place elsewhere is on: Hide the
 * Explore tab, Hide the Communities tab, Hide the Notifications tab (the drawer calls it
 * Activity) and Hide the diamond and TumblrMart for the last two. A switch whose patch isn't in the
 * build leaves its row alone.
 *
 * <p>The rows are built with the header, so a change shows once Tumblr restarts. With Hide the
 * side menu on there's no drawer to build, and none of this is asked.
 */
public final class SideMenu {
    private SideMenu() {}

    static final String ROW_LEFT_OUT = "side menu row left out";

    /** Replaces the {@code add} of the drawer's Explore row. Never throws. */
    public static boolean explore(@Nullable List<Object> rows, @Nullable Object row) {
        return add(rows, row, PatchFamily.HIDE_EXPLORE_TAB, Settings.HIDE_EXPLORE_TAB);
    }

    /** Replaces the {@code add} of the drawer's Communities row. Never throws. */
    public static boolean communities(@Nullable List<Object> rows, @Nullable Object row) {
        return add(rows, row, PatchFamily.HIDE_COMMUNITIES_TAB, Settings.HIDE_COMMUNITIES_TAB);
    }

    /** Replaces the {@code add} of the drawer's Activity row, the Notifications tab's place. Never throws. */
    public static boolean activity(@Nullable List<Object> rows, @Nullable Object row) {
        return add(rows, row, PatchFamily.HIDE_NOTIFICATIONS_TAB, Settings.HIDE_NOTIFICATIONS_TAB);
    }

    /** Replaces the {@code add} of the drawer's TumblrMart row. Never throws. */
    public static boolean tumblrMart(@Nullable List<Object> rows, @Nullable Object row) {
        return add(rows, row, PatchFamily.HIDE_TUMBLRMART, Settings.HIDE_TUMBLRMART);
    }

    /** Replaces the {@code add} of the drawer's Premium row, Go Premium or, for a member, Premium. Never throws. */
    public static boolean premium(@Nullable List<Object> rows, @Nullable Object row) {
        return add(rows, row, PatchFamily.HIDE_TUMBLRMART, Settings.HIDE_TUMBLRMART);
    }

    /**
     * Adds [row] to [rows] the way Tumblr's own call would, unless [family] is in this build and
     * [setting] is on. Before the settings are ready, while paused, in a build without the row
     * hook and when anything here fails, the row is added.
     */
    static boolean add(@Nullable List<Object> rows, @Nullable Object row, PatchFamily family, BooleanSetting setting) {
        if (rows == null) return false;
        if (leaveOut(family, setting)) return false;
        return rows.add(row);
    }

    private static boolean leaveOut(PatchFamily family, BooleanSetting setting) {
        if (!Utils.settingsReady()) return false;
        try {
            if (!PatchFamily.Capability.SIDE_MENU_ROWS.installed()) return false;
            HookStatus.invoked(FamilyNames.HIDE_SIDE_MENU);
            if (!family.inBuild() || !setting.get()) return false;
            HookStatus.counted(FamilyNames.HIDE_SIDE_MENU, ROW_LEFT_OUT);
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_SIDE_MENU, "side menu row", failure);
            return false;
        }
    }
}
