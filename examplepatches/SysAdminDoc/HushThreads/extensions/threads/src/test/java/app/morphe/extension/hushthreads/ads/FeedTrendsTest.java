/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.ads;

import static org.junit.Assert.assertFalse;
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

/** What the trends ticker's fetch and the welcome card's use case are told, by the switch. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class FeedTrendsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Cleared first as well, so a test that stopped half way, or another class, leaves nothing behind. */
    @Before public void startFromTheDefault() {
        restore();
    }

    @After public void restore() {
        PauseForTests.resume();
        Settings.HIDE_TRENDS.resetToDefault();
        HookStatus.clear();
    }

    /** The switch starts off, so a build patched with the defaults keeps Threads' ticker and card. */
    @Test public void theSwitchStartsOffAndThreadsDecides() {
        assertFalse("the switch starts off", Settings.HIDE_TRENDS.defaultValue);
        assertTrue(FeedTrends.ticker(1));
        assertFalse(FeedTrends.ticker(0));
        assertTrue(FeedTrends.welcomeCard());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(FamilyNames.HIDE_TRENDS + ": invoked 3"));
        assertTrue(report, report.contains(FeedTrends.LEFT_TO_THREADS + "switch off 3"));
        assertFalse(report, report.contains(FeedTrends.TICKER_HIDDEN));
        assertFalse(report, report.contains(FeedTrends.WELCOME_HIDDEN));
    }

    /** On, the ticker's fetch hears its server switch is off and the welcome card isn't asked for. */
    @Test public void onKeepsTheTickerAndTheWelcomeCardFromLoading() {
        Settings.HIDE_TRENDS.save(true);
        assertFalse(FeedTrends.ticker(1));
        assertFalse(FeedTrends.ticker(0));
        assertFalse(FeedTrends.welcomeCard());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(FamilyNames.HIDE_TRENDS + ": invoked 3"));
        assertTrue(report, report.contains(FeedTrends.TICKER_HIDDEN + " 1"));
        assertTrue(report, report.contains(FeedTrends.TICKER_OFF + " 1"));
        assertTrue(report, report.contains(FeedTrends.WELCOME_HIDDEN + " 1"));
    }

    /** Paused or in safe mode, the saved switch stays on and Threads' own answers stand. */
    @Test public void pauseAndSafeModeLeaveBothToThreads() {
        Settings.HIDE_TRENDS.save(true);
        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        assertTrue(FeedTrends.ticker(1));
        assertFalse(FeedTrends.ticker(0));
        assertTrue(FeedTrends.welcomeCard());
        assertTrue(Settings.HIDE_TRENDS.savedValue());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(FeedTrends.LEFT_TO_THREADS + "HushThreads paused 3"));
        PauseForTests.resume();

        // Safe mode is the pause a crash loop starts.
        PauseForTests.pause(HushThreadsPause.Reason.CRASH_LOOP);
        assertTrue(FeedTrends.ticker(1));
        assertTrue(FeedTrends.welcomeCard());
    }

    /** Before the settings can be read, Threads' answers stand and nothing is read. */
    @Test public void beforeTheSettingsAreReadyThreadsDecides() throws Exception {
        Settings.HIDE_TRENDS.save(true);
        SettingsContextRule.withoutContext(() -> {
            assertTrue(FeedTrends.ticker(1));
            assertTrue(FeedTrends.welcomeCard());
        });
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(FeedTrends.LEFT_TO_THREADS + "settings not ready 2"));
    }

    /** Both are asked when Threads fetches, at start or on a refresh, so the row says to restart. */
    @Test public void aChangeWaitsForARestart() {
        assertTrue(Settings.HIDE_TRENDS.rebootApp);
    }
}
