/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.feed;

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

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class InterestPromptsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Cleared first as well, so a test that stopped half way, or another class, leaves nothing behind. */
    @Before public void startFromTheDefault() {
        restore();
    }

    @After public void restore() {
        PauseForTests.resume();
        Settings.HIDE_INTEREST_PROMPTS.resetToDefault();
        HookStatus.clear();
    }

    /** The switch starts on, like the other feed filters, so a default build hides the card. */
    @Test public void theSwitchStartsOnAndHidesTheCard() {
        assertTrue("the switch starts off", Settings.HIDE_INTEREST_PROMPTS.defaultValue);
        assertFalse(InterestPrompts.show());
        assertFalse(InterestPrompts.show());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(FamilyNames.HIDE_INTEREST_PROMPTS + ": invoked 2"));
        assertTrue(report, report.contains(InterestPrompts.HIDDEN + " 2"));
    }

    /** Off, Threads draws its card. */
    @Test public void offLeavesTheCard() {
        Settings.HIDE_INTEREST_PROMPTS.save(false);
        assertTrue(InterestPrompts.show());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(InterestPrompts.LEFT_TO_THREADS + "switch off 1"));
        assertFalse(report, report.contains(InterestPrompts.HIDDEN));
    }

    /** Paused or in safe mode, the saved switch stays on and Threads' card comes back. */
    @Test public void pauseAndSafeModeLeaveTheCardToThreads() {
        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        assertTrue(InterestPrompts.show());
        assertTrue(Settings.HIDE_INTEREST_PROMPTS.savedValue());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(InterestPrompts.LEFT_TO_THREADS + "HushThreads paused 1"));
        PauseForTests.resume();

        // Safe mode is the pause a crash loop starts.
        PauseForTests.pause(HushThreadsPause.Reason.CRASH_LOOP);
        assertTrue(InterestPrompts.show());
        assertTrue(Settings.HIDE_INTEREST_PROMPTS.savedValue());
    }

    /** Threads asks each time it draws a post, so the switch needs no restart. */
    @Test public void aChangeNeedsNoRestart() {
        assertFalse(Settings.HIDE_INTEREST_PROMPTS.rebootApp);
    }
}
