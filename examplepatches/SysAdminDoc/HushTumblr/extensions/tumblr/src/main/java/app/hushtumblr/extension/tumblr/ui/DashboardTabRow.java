/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import android.view.View;

import androidx.annotation.Nullable;

import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;

/**
 * Hide the dashboard tab row (#32). The dashboard's header holds its row of tabs (Following, For you
 * and the rest) under the top bar, or beside the logo in the classic header, with a button at the
 * end of the row that opens Tumblr's own tab settings. The patch hands the row to {@link #hideRow}
 * as the dashboard's view is made, and asks {@link #skipEditButton} before Tumblr shows that button.
 * With the switch on the row is gone, whatever tabs it holds, and so is the button, so the header
 * closes up round the top bar and the logo. The pages behind the tabs are untouched and still swipe.
 *
 * <p>The row is hidden once, as the view is made, and the button is set up the first time the
 * dashboard comes up, so a change shows after a restart.
 */
public final class DashboardTabRow {
    /** What the report counts each time the row is hidden. */
    static final String HIDDEN = "tab row hidden";
    /** What the report counts each time Tumblr is told to leave the button that edits the tabs alone. */
    static final String BUTTON = "edit tabs button kept hidden";

    private DashboardTabRow() {
    }

    /**
     * Injected right after the dashboard's view is made and it gets its row of tabs. Hides the row
     * while the switch is on, and leaves it as Tumblr made it otherwise. Never throws.
     */
    public static void hideRow(@Nullable View tabs) {
        // Tumblr can make the dashboard while it starts, before HushTumblr may read a switch.
        if (tabs == null || !Utils.settingsReady()) return;
        try {
            if (!on()) return;
            tabs.setVisibility(View.GONE);
            HookStatus.counted(FamilyNames.HIDE_DASHBOARD_TAB_ROW, HIDDEN);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_DASHBOARD_TAB_ROW, "tab row", failure);
        }
    }

    /**
     * Injected first thing in the method that shows the button that edits the dashboard's tabs, and
     * its tip. True while the switch is on: the method returns at once, and the button stays hidden,
     * as the dashboard's layout starts it. False with the switch off, paused, or before HushTumblr
     * has its settings, and Tumblr shows the button as usual. Never throws.
     */
    public static boolean skipEditButton() {
        if (!Utils.settingsReady()) return false;
        try {
            if (!on()) return false;
            HookStatus.counted(FamilyNames.HIDE_DASHBOARD_TAB_ROW, BUTTON);
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_DASHBOARD_TAB_ROW, "edit tabs button", failure);
            return false;
        }
    }

    private static boolean on() {
        if (!PatchFamily.Capability.DASHBOARD_TAB_ROW.installed()) return false;
        HookStatus.invoked(FamilyNames.HIDE_DASHBOARD_TAB_ROW);
        return Settings.HIDE_DASHBOARD_TAB_ROW.get();
    }
}
