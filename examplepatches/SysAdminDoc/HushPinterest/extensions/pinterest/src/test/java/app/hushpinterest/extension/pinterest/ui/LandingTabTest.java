/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.PatchFamilyForTests;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * Opening tab: a start from the icon carries a mark from the launcher activity to the main screen,
 * and the main screen's pending tab reader fills the chosen tab in only for that mark.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class LandingTabTest {
    @Rule public final SettingsContextRule context = new SettingsContextRule();

    /** Pinterest's sign-in check and bottom bar, as the stubs answer them in the patched app. */
    private static final class FakeHost implements LandingTab.Host {
        boolean signedIn = true;
        /** The tabs the bar holds, in order. */
        List<String> bar = new ArrayList<>(List.of("HOME", "SEARCH", "CREATE", "NOTIFICATIONS", "PROFILE"));
        final List<String> asked = new ArrayList<>();

        @Override public boolean signedIn() {
            return signedIn;
        }

        @Override public int tabIndex(Object activity, String tab) {
            asked.add(tab);
            return bar.indexOf(tab);
        }
    }

    /** An activity holding [intent] as its own, the way a created screen does. */
    private static final class Screen extends Activity {
        private final Intent intent;

        Screen(Intent intent) {
            this.intent = intent;
        }

        @Override public Intent getIntent() {
            return intent;
        }
    }

    private FakeHost host;

    @Before public void setUp() {
        HookStatus.clear();
        host = new FakeHost();
        LandingTab.hostForTests = host;
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.LANDING_TAB));
        LandingTab.TAB.save(LandingTab.SAVED);
    }

    @After public void restore() {
        LandingTab.hostForTests = null;
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
        LandingTab.TAB.resetToDefault();
        Settings.HIDE_NAV_SEARCH.resetToDefault();
        Settings.HIDE_NAV_NOTIFICATIONS.resetToDefault();
        HookStatus.clear();
    }

    private static Intent launcher() {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        return intent;
    }

    /** The launcher activity's create, then the main screen built with the extras it handed over. */
    private static Intent startFrom(Intent launch, boolean settingsRequested) {
        LandingTab.onLauncherCreate(new Screen(launch), settingsRequested);
        Intent main = new Intent();
        Bundle extras = launch.getExtras();
        if (extras != null) main.putExtras(extras);
        return main;
    }

    private static boolean marked(Intent intent) {
        return intent.hasExtra(LandingTab.MARK);
    }

    // The launcher activity's side.

    @Test public void aStartFromTheIconIsMarked() {
        Intent launch = launcher();
        LandingTab.onLauncherCreate(new Screen(launch), false);
        assertTrue(marked(launch));
    }

    @Test public void aSettingsRequestIsNeverMarked() {
        Intent launch = launcher();
        LandingTab.onLauncherCreate(new Screen(launch), true);
        assertFalse("the settings shortcut, App info and the restart into settings", marked(launch));
    }

    @Test public void linksSharesAndOtherEntriesAreNeverMarked() {
        Intent link = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.pinterest.com/pin/1/"));
        LandingTab.onLauncherCreate(new Screen(link), false);
        assertFalse("a VIEW link", marked(link));
        Intent withData = launcher().setData(Uri.parse("pinterest://board/1"));
        LandingTab.onLauncherCreate(new Screen(withData), false);
        assertFalse("a launcher intent carrying a link", marked(withData));
        Intent noCategory = new Intent(Intent.ACTION_MAIN);
        LandingTab.onLauncherCreate(new Screen(noCategory), false);
        assertFalse("MAIN without the launcher category, such as a notification's", marked(noCategory));
        Intent share = new Intent(Intent.ACTION_SEND).setType("text/plain");
        LandingTab.onLauncherCreate(new Screen(share), false);
        assertFalse("a share into Pinterest", marked(share));
    }

    @Test public void aTaskBroughtBackFromRecentsIsNeverMarked() {
        Intent recents = launcher().addFlags(Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY);
        LandingTab.onLauncherCreate(new Screen(recents), false);
        assertFalse(marked(recents));
    }

    @Test public void signedOutIsNeverMarked() {
        host.signedIn = false;
        Intent launch = launcher();
        LandingTab.onLauncherCreate(new Screen(launch), false);
        assertFalse("sign-in comes first", marked(launch));
    }

    @Test public void pinterestsChoiceIsNeverMarked() {
        LandingTab.TAB.save("");
        Intent launch = launcher();
        LandingTab.onLauncherCreate(new Screen(launch), false);
        assertFalse(marked(launch));
    }

    @Test public void aTabNameOutsideTheListCountsAsPinterestsChoice() {
        LandingTab.TAB.save("CREATE");
        Intent launch = launcher();
        LandingTab.onLauncherCreate(new Screen(launch), false);
        assertFalse(marked(launch));
    }

    @Test public void pausedMarksNothing() {
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        Intent launch = launcher();
        LandingTab.onLauncherCreate(new Screen(launch), false);
        assertFalse(marked(launch));
    }

    @Test public void aBuildWithoutTheHookMarksNothing() {
        PatchFamilyForTests.capabilities(EnumSet.noneOf(PatchFamily.Capability.class));
        Intent launch = launcher();
        LandingTab.onLauncherCreate(new Screen(launch), false);
        assertFalse(marked(launch));
    }

    @Test public void aMarkSentFromOutsideIsTakenOff() {
        Intent forged = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.pinterest.com/"));
        forged.putExtra(LandingTab.MARK, true);
        LandingTab.onLauncherCreate(new Screen(forged), false);
        assertFalse(marked(forged));
        Intent shortcut = launcher().putExtra(LandingTab.MARK, true);
        LandingTab.onLauncherCreate(new Screen(shortcut), true);
        assertFalse(marked(shortcut));
    }

    // The main screen's side.

    @Test public void aMarkedFreshStartOpensOnTheChosenTab() {
        Intent main = startFrom(launcher(), false);
        LandingTab.beforePendingTab(new Screen(main), main);
        assertEquals("PROFILE", main.getStringExtra(LandingTab.PENDING_TAB));
        assertFalse("the mark is spent", marked(main));
        assertEquals(List.of("PROFILE"), host.asked);
        assertEquals(1, counted(LandingTab.OPENED));
    }

    @Test public void searchAndNotificationsCanBeChosenToo() {
        for (String tab : new String[] {LandingTab.SEARCH, LandingTab.NOTIFICATIONS}) {
            LandingTab.TAB.save(tab);
            Intent main = startFrom(launcher(), false);
            LandingTab.beforePendingTab(new Screen(main), main);
            assertEquals(tab, main.getStringExtra(LandingTab.PENDING_TAB));
        }
    }

    @Test public void anUnmarkedIntentIsLeftAlone() {
        Intent main = startFrom(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.pinterest.com/pin/1/")), false);
        LandingTab.beforePendingTab(new Screen(main), main);
        assertNull(main.getStringExtra(LandingTab.PENDING_TAB));
        assertTrue("no bar lookup without a mark", host.asked.isEmpty());
    }

    @Test public void aNewIntentForAScreenAlreadyOpenIsLeftAlone() {
        Intent created = startFrom(launcher(), false);
        Intent arriving = startFrom(launcher(), false);
        LandingTab.beforePendingTab(new Screen(created), arriving);
        assertNull("the screen keeps the tab it shows", arriving.getStringExtra(LandingTab.PENDING_TAB));
        assertFalse("the mark is spent anyway", marked(arriving));
    }

    @Test public void aTabPinterestAlreadyAskedForWins() {
        Intent main = startFrom(launcher(), false);
        main.putExtra(LandingTab.PENDING_TAB, "NOTIFICATIONS");
        LandingTab.beforePendingTab(new Screen(main), main);
        assertEquals("NOTIFICATIONS", main.getStringExtra(LandingTab.PENDING_TAB));
        assertFalse(marked(main));
    }

    @Test public void aDeepLinkIsLeftAlone() {
        Intent main = startFrom(launcher(), false);
        main.putExtra(LandingTab.DEEPLINK, true);
        LandingTab.beforePendingTab(new Screen(main), main);
        assertNull(main.getStringExtra(LandingTab.PENDING_TAB));
    }

    @Test public void aHiddenTabKeepsPinterestsStart() {
        LandingTab.TAB.save(LandingTab.SEARCH);
        Settings.HIDE_NAV_SEARCH.save(true);
        Intent main = startFrom(launcher(), false);
        LandingTab.beforePendingTab(new Screen(main), main);
        assertNull("Pinterest would add the hidden tab back", main.getStringExtra(LandingTab.PENDING_TAB));
        LandingTab.TAB.save(LandingTab.NOTIFICATIONS);
        Settings.HIDE_NAV_NOTIFICATIONS.save(true);
        main = startFrom(launcher(), false);
        LandingTab.beforePendingTab(new Screen(main), main);
        assertNull(main.getStringExtra(LandingTab.PENDING_TAB));
    }

    @Test public void aTabTheBarDoesntHoldKeepsPinterestsStart() {
        host.bar.remove("NOTIFICATIONS");
        LandingTab.TAB.save(LandingTab.NOTIFICATIONS);
        Intent main = startFrom(launcher(), false);
        LandingTab.beforePendingTab(new Screen(main), main);
        assertNull("Pinterest adds a tab its bar doesn't have", main.getStringExtra(LandingTab.PENDING_TAB));
        assertEquals(0, counted(LandingTab.OPENED));
    }

    @Test public void aChoiceClearedBeforeTheScreenReadsItKeepsPinterestsStart() {
        Intent main = startFrom(launcher(), false);
        LandingTab.TAB.save("");
        LandingTab.beforePendingTab(new Screen(main), main);
        assertNull(main.getStringExtra(LandingTab.PENDING_TAB));
    }

    @Test public void theMarkOpensTheTabOnlyOnce() {
        Intent main = startFrom(launcher(), false);
        Screen screen = new Screen(main);
        LandingTab.beforePendingTab(screen, main);
        main.removeExtra(LandingTab.PENDING_TAB);
        LandingTab.beforePendingTab(screen, main);
        assertNull("a deep link bringing the screen back reads the same intent", main.getStringExtra(LandingTab.PENDING_TAB));
        assertEquals(1, counted(LandingTab.OPENED));
    }

    @Test public void aFailingBarLookupIsReportedAndKeepsPinterestsStart() {
        LandingTab.hostForTests = new LandingTab.Host() {
            @Override public boolean signedIn() {
                return true;
            }

            @Override public int tabIndex(Object activity, String tab) {
                throw new IllegalStateException("no bar");
            }
        };
        Intent main = startFrom(launcher(), false);
        LandingTab.beforePendingTab(new Screen(main), main);
        assertNull(main.getStringExtra(LandingTab.PENDING_TAB));
        assertTrue(String.join("\n", HookStatus.report()), String.join("\n", HookStatus.report()).contains("opening tab"));
    }

    /** How many times the navigation family counted [what], from the report a support export carries. */
    private static long counted(String what) {
        for (String line : HookStatus.report()) {
            if (!line.startsWith(FamilyNames.HIDE_NAVIGATION_BUTTONS + ":")) continue;
            int at = line.indexOf("Counted: ");
            if (at < 0) return 0;
            for (String count : line.substring(at + "Counted: ".length()).split(", ")) {
                int space = count.lastIndexOf(' ');
                if (count.substring(0, space).equals(what)) return Long.parseLong(count.substring(space + 1));
            }
        }
        return 0;
    }
}
