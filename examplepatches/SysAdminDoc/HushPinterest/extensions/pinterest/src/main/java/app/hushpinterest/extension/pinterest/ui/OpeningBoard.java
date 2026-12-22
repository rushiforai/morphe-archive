/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.app.Activity;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.LongSupplier;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.shared.ResourceType;
import app.hushpinterest.extension.shared.ResourceUtils;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.StringSetting;

/**
 * Opening board (#67): the board tab Home opens on when Pinterest starts from its icon, in place of
 * All. Home's row of tabs is a TabLayout Pinterest fills once the board tabs come from its server,
 * and it starts on All. Pinterest has no route for picking a board tab at start, so after an icon
 * start that opens on Home ({@link LandingTab} marks it), this waits for the row to show a tab
 * named like the chosen board and taps it, once. It gives up when the person picks a tab first,
 * when the screen goes, or after {@link #WAIT_MS}.
 */
public final class OpeningBoard {
    private OpeningBoard() {}

    /** The board tab's name as Home's row of tabs shows it. Empty leaves Home on All. */
    public static final StringSetting BOARD = new StringSetting("hushpinterest_opening_board", "", false, false);

    /** How long after the start the tab may still come. Board tabs load after Home shows. */
    static final long WAIT_MS = 20_000;

    /** Home's row of tabs, a TabLayout whose first child holds one view per tab. */
    static final String TABS = "home_feed_view_pager_tab_layout";

    static final String OPENED = "opening board chosen";

    /** The row's id in a test's views, which have no Pinterest resources to name it. */
    static volatile Integer tabsIdForTests;

    static volatile LongSupplier clock = SystemClock::uptimeMillis;

    /** The chosen board's name, trimmed, or empty: also while paused and in a build without the opening tab hook. */
    static String chosen() {
        if (!Utils.settingsReady() || !PatchFamily.Capability.LANDING_TAB.installed()) return "";
        String board = BOARD.get();
        return board == null ? "" : board.trim();
    }

    /** Waits on [activity]'s views for the chosen board's tab. Nothing when no board is chosen. */
    static void await(Activity activity) {
        String board = chosen();
        if (board.isEmpty() || activity.getWindow() == null) return;
        View root = activity.getWindow().getDecorView();
        Watch watch = new Watch(activity, root, board, clock.getAsLong() + WAIT_MS);
        root.getViewTreeObserver().addOnGlobalLayoutListener(watch);
    }

    /** The views of the tabs in Home's row, in order, or empty when the row isn't there. */
    static List<View> tabs(View root) {
        List<View> tabs = new ArrayList<>();
        Integer forced = tabsIdForTests;
        int id = forced != null ? forced : ResourceUtils.getIdentifier(root.getContext(), ResourceType.ID, TABS);
        View row = id == 0 ? null : root.findViewById(id);
        if (!(row instanceof ViewGroup) || !visibleTo(row, root) || ((ViewGroup) row).getChildCount() == 0) return tabs;
        View strip = ((ViewGroup) row).getChildAt(0);
        if (!(strip instanceof ViewGroup)) return tabs;
        ViewGroup group = (ViewGroup) strip;
        for (int index = 0; index < group.getChildCount(); index++) tabs.add(group.getChildAt(index));
        return tabs;
    }

    /** True while [view] and every ancestor up to [root] are visible (not hidden by a switched tab). */
    private static boolean visibleTo(View view, View root) {
        for (View at = view; at != null; ) {
            if (at.getVisibility() != View.VISIBLE) return false;
            if (at == root) return true;
            at = at.getParent() instanceof View ? (View) at.getParent() : null;
        }
        return true;
    }

    /** The first text a tab shows: its board's name, or All for the first. */
    @Nullable
    static String label(View view) {
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            return TextUtils.isEmpty(text) ? null : text.toString().trim();
        }
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) {
            String found = label(group.getChildAt(index));
            if (found != null) return found;
        }
        return null;
    }

    private static final class Watch implements ViewTreeObserver.OnGlobalLayoutListener {
        private final Activity activity;
        private final View root;
        private final String board;
        private final long until;
        private boolean done;

        Watch(Activity activity, View root, String board, long until) {
            this.activity = activity;
            this.root = root;
            this.board = board.toLowerCase(Locale.ROOT);
            this.until = until;
        }

        @Override public void onGlobalLayout() {
            if (done) return;
            try {
                if (activity.isFinishing() || activity.isDestroyed() || clock.getAsLong() > until) {
                    stop("opening board not found");
                    return;
                }
                List<View> tabs = tabs(root);
                for (int index = 1; index < tabs.size(); index++) {
                    // The person picked a tab before the board's came: Home stays where they put it.
                    if (tabs.get(index).isSelected()) {
                        stop("opening board left, another tab was picked");
                        return;
                    }
                }
                for (int index = 1; index < tabs.size(); index++) {
                    String name = label(tabs.get(index));
                    if (name == null || !board.equals(name.toLowerCase(Locale.ROOT))) continue;
                    tabs.get(index).performClick();
                    stop(OPENED);
                    return;
                }
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.HIDE_NAVIGATION_BUTTONS, "opening board", failure);
                stop(null);
            }
        }

        private void stop(@Nullable String what) {
            done = true;
            if (what != null) HookStatus.counted(FamilyNames.HIDE_NAVIGATION_BUTTONS, what);
            ViewTreeObserver observer = root.getViewTreeObserver();
            if (observer.isAlive()) observer.removeOnGlobalLayoutListener(this);
        }
    }
}
