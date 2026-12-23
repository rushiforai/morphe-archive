/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.tabs;

import static app.morphe.extension.hushthreads.tabs.ActivityBadgeForTests.DOT;
import static app.morphe.extension.hushthreads.tabs.ActivityBadgeForTests.NONE;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.SettingsContextRule;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.HushThreadsPause;
import app.morphe.extension.shared.settings.PauseForTests;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ActivityBadgeTest {
    /** A count of three, the other badge Threads draws. */
    private static final Object THREE = new Object();

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Cleared first as well, so a test that stopped half way, or another class, leaves nothing behind. */
    @Before public void startFromTheDefault() {
        restore();
    }

    @After public void restore() {
        PauseForTests.resume();
        Settings.HIDE_ACTIVITY_BADGE.resetToDefault();
        HookStatus.clear();
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }

    /** The switch starts off, so a default build leaves Threads' badge on Activity. */
    @Test public void theSwitchStartsOffAndLeavesTheBadge() {
        assertFalse(Settings.HIDE_ACTIVITY_BADGE.defaultValue);
        assertSame(DOT, ActivityBadge.decide(ActivityBadge.ACTIVITY_TAB, NONE, DOT));
        assertTrue(report(), report().contains(ActivityBadge.LEFT_TO_THREADS + "switch off 1"));
    }

    /** On, a dot and a count on Activity both become Threads' own "no badge". */
    @Test public void onHidesTheDotAndTheCount() {
        Settings.HIDE_ACTIVITY_BADGE.save(true);
        assertSame(NONE, ActivityBadge.decide(ActivityBadge.ACTIVITY_TAB, NONE, DOT));
        assertSame(NONE, ActivityBadge.decide(ActivityBadge.ACTIVITY_TAB, NONE, THREE));
        assertTrue(ActivityBadgeForTests.hidesTheActivityDot());
        String report = report();
        assertTrue(report, report.contains(FamilyNames.HIDE_ACTIVITY_BADGE + ": invoked 3"));
        assertTrue(report, report.contains(ActivityBadge.HIDDEN + " 3"));
    }

    /** Every other tab keeps its badge, Messages above all, and isn't counted as Activity. */
    @Test public void otherTabsKeepTheirBadges() {
        Settings.HIDE_ACTIVITY_BADGE.save(true);
        for (String tab : new String[] {"ig_text_feed_slide_inbox", "ig_text_feed_timeline",
                "ig_text_feed_self_profile", "ig_text_search_nullstate", null}) {
            assertSame(String.valueOf(tab), THREE, ActivityBadge.decide(tab, NONE, THREE));
        }
        assertFalse(report(), report().contains(FamilyNames.HIDE_ACTIVITY_BADGE + ": invoked"));
    }

    /** Activity with nothing on it stays that way, counted apart from a hidden badge. */
    @Test public void noBadgeStaysNoBadge() {
        Settings.HIDE_ACTIVITY_BADGE.save(true);
        assertSame(NONE, ActivityBadge.decide(ActivityBadge.ACTIVITY_TAB, NONE, NONE));
        String report = report();
        assertTrue(report, report.contains(ActivityBadge.NONE + " 1"));
        assertFalse(report, report.contains(ActivityBadge.HIDDEN));
    }

    /** Paused or in safe mode, the saved switch stays on and Threads' badge comes back. */
    @Test public void pauseAndSafeModeLeaveTheBadgeToThreads() {
        Settings.HIDE_ACTIVITY_BADGE.save(true);
        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        assertSame(DOT, ActivityBadge.decide(ActivityBadge.ACTIVITY_TAB, NONE, DOT));
        assertTrue(Settings.HIDE_ACTIVITY_BADGE.savedValue());
        assertTrue(report(), report().contains(ActivityBadge.LEFT_TO_THREADS + "HushThreads paused 1"));
        PauseForTests.resume();

        // Safe mode is the pause a crash loop starts.
        PauseForTests.pause(HushThreadsPause.Reason.CRASH_LOOP);
        assertSame(DOT, ActivityBadge.decide(ActivityBadge.ACTIVITY_TAB, NONE, DOT));
        assertTrue(Settings.HIDE_ACTIVITY_BADGE.savedValue());
    }

    /**
     * Unpatched, the reads answer nothing, so the hook hands back whatever Threads had: a build
     * where the patch couldn't write them in loses nothing.
     */
    @Test public void withoutThreadsReadsTheBadgeStays() {
        Settings.HIDE_ACTIVITY_BADGE.save(true);
        assertSame(DOT, ActivityBadge.badge(new Object(), DOT));
        assertSame(DOT, ActivityBadge.decide(ActivityBadge.ACTIVITY_TAB, null, DOT));
    }

    /** The bar keeps what it drew until something on it changes, so a change waits for a restart. */
    @Test public void aChangeNeedsARestart() {
        assertTrue(Settings.HIDE_ACTIVITY_BADGE.rebootApp);
    }
}
