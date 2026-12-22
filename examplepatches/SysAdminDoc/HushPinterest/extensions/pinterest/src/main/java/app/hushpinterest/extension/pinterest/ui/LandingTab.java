/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.app.Activity;
import android.content.Intent;

import androidx.annotation.Nullable;

import java.util.Arrays;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.StringSetting;

/**
 * Opening tab: the bottom bar tab Pinterest opens on when it's started from its icon.
 *
 * <p>Pinterest has a route for this already. Its launcher activity hands its intent's extras to the
 * main screen, and a main screen built fresh, with no saved state and no deep link, selects the tab
 * named in {@code com.pinterest.EXTRA_PENDING_TAB}. The launcher activity marks a start from the icon
 * here, and the main screen's pending-tab reader fills the chosen tab in only when that mark is on
 * the intent the screen was created with and nothing else asked for a tab. Links, notifications,
 * sign-in, the settings shortcut, the restart into settings and a screen coming back to the front
 * never carry the mark, so they open where they lead. A start that opens on Home with the mark
 * waits for {@link OpeningBoard}'s board tab.
 */
public final class LandingTab {
    private LandingTab() {}

    /** The chosen tab, one of {@link #TABS}. Empty leaves the start to Pinterest. */
    public static final StringSetting TAB = new StringSetting("hushpinterest_landing_tab", "", false, false);

    /** Pinterest's names for its bottom bar tabs. Its Profile tab is the one labeled Saved. */
    public static final String SAVED = "PROFILE";
    public static final String SEARCH = "SEARCH";
    public static final String NOTIFICATIONS = "NOTIFICATIONS";
    public static final String[] TABS = {"", SAVED, SEARCH, NOTIFICATIONS};

    static final String MARK = "app.hushpinterest.extension.pinterest.LANDING_TAB";
    static final String PENDING_TAB = "com.pinterest.EXTRA_PENDING_TAB";
    static final String DEEPLINK = "com.pinterest.EXTRA_IS_DEEPLINK";
    static final String OPENED = "opening tab chosen";

    /** Stands in for Pinterest's sign-in check and bottom bar, which only the patched app has. */
    interface Host {
        boolean signedIn();
        int tabIndex(Object activity, String tab);
    }

    @Nullable static volatile Host hostForTests;

    /**
     * Called as Pinterest's launcher activity is created, after the settings entry has looked at its
     * intent. Marks a start from the icon when a tab is chosen, the person is signed in and nothing
     * asked for the settings screen. Any mark already on the intent is taken off first, so one sent
     * from outside never counts.
     */
    public static void onLauncherCreate(Activity activity, boolean settingsRequested) {
        try {
            Intent intent = activity.getIntent();
            if (intent == null) return;
            intent.removeExtra(MARK);
            if (settingsRequested || !fromLauncher(intent) || chosen().isEmpty() && OpeningBoard.chosen().isEmpty()
                    || !isSignedIn()) {
                return;
            }
            intent.putExtra(MARK, true);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_NAVIGATION_BUTTONS, "opening tab", failure);
        }
    }

    /**
     * Called first thing as the main screen reads a pending tab from [intent], which it does once it
     * is built fresh, for every new intent, and when a deep link brings it back. The mark is spent
     * here whatever happens next.
     */
    public static void beforePendingTab(Activity activity, Intent intent) {
        HookStatus.invoked(FamilyNames.HIDE_NAVIGATION_BUTTONS);
        try {
            if (intent == null || !intent.hasExtra(MARK)) return;
            intent.removeExtra(MARK);
            // A new intent reaches the reader before the screen takes it, so this is false there.
            if (activity == null || intent != activity.getIntent()) return;
            String pending = intent.getStringExtra(PENDING_TAB);
            if (pending != null && !pending.isEmpty()) return;
            if (intent.getBooleanExtra(DEEPLINK, false)) return;
            String tab = chosen();
            // Opening board (#67) picks Home's board tab once Home opens, so only a start on Home waits for it.
            if (tab.isEmpty()) OpeningBoard.await(activity);
            if (tab.isEmpty() || InterfaceControls.hideNavigation(tab)) return;
            // Pinterest adds a tab its bar doesn't have, so a tab that isn't there is left alone.
            if (index(activity, tab) < 0) return;
            intent.putExtra(PENDING_TAB, tab);
            HookStatus.counted(FamilyNames.HIDE_NAVIGATION_BUTTONS, OPENED);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_NAVIGATION_BUTTONS, "opening tab", failure);
        }
    }

    /**
     * The chosen tab, or empty for Pinterest's own: also empty while HushPinterest is paused, before
     * its settings load, and in a build without this hook.
     */
    static String chosen() {
        if (!Utils.settingsReady() || !PatchFamily.Capability.LANDING_TAB.installed()) return "";
        String tab = TAB.get();
        return tab == null || tab.isEmpty() || !Arrays.asList(TABS).contains(tab) ? "" : tab;
    }

    /** A start from the app's icon: not a link, a shortcut, or a task brought back from Recents. */
    static boolean fromLauncher(Intent intent) {
        return Intent.ACTION_MAIN.equals(intent.getAction())
                && intent.hasCategory(Intent.CATEGORY_LAUNCHER)
                && intent.getData() == null
                && (intent.getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) == 0;
    }

    private static boolean isSignedIn() {
        Host host = hostForTests;
        return host != null ? host.signedIn() : signedIn();
    }

    private static int index(Activity activity, String tab) {
        Host host = hostForTests;
        return host != null ? host.tabIndex(activity, tab) : tabIndex(activity, tab);
    }

    /** Rewritten to answer Pinterest's own signed-in check, the one its main screen asks before a pending tab. */
    private static boolean signedIn() { return false; }

    /** Rewritten to ask the main screen's bottom bar where [tab] sits: its place, or -1 when it isn't there. */
    private static int tabIndex(Object activity, String tab) { return -1; }
}
