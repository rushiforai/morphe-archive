/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.notifications;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import java.util.Arrays;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.SettingsContextRule;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.HushThreadsPause;
import app.morphe.extension.shared.settings.PauseForTests;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class NotificationPromptsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Cleared first as well, so a test that stopped half way, or another class, leaves nothing behind. */
    @Before public void startFromTheDefault() {
        restore();
    }

    @After public void restore() {
        PauseForTests.resume();
        Settings.HIDE_NOTIFICATION_PROMPTS.resetToDefault();
        HookStatus.clear();
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }

    /** The switch starts off, so a default build lets Threads show its prompts as it always did. */
    @Test public void theSwitchStartsOffAndLeavesThePromptsToThreads() {
        assertFalse("the switch starts on", Settings.HIDE_NOTIFICATION_PROMPTS.defaultValue);
        assertTrue(NotificationPrompts.activity(1));
        assertTrue(NotificationPrompts.promotion(1));
        String report = report();
        assertTrue(report, report.contains(FamilyNames.HIDE_NOTIFICATION_PROMPTS + ": invoked 2"));
        assertTrue(report, report.contains(NotificationPrompts.LEFT_TO_THREADS + "switch off 2"));
        assertFalse(report, report.contains(NotificationPrompts.HELD_BACK_ACTIVITY));
        assertFalse(report, report.contains(NotificationPrompts.HELD_BACK));
    }

    /** On, a prompt Threads would show in Activity or as a promotion is held back, and each one counts. */
    @Test public void onHoldsBackEveryPromptThreadsWouldShow() {
        Settings.HIDE_NOTIFICATION_PROMPTS.save(true);
        assertFalse(NotificationPrompts.activity(1));
        assertFalse(NotificationPrompts.activity(1));
        assertFalse(NotificationPrompts.promotion(1));
        String report = report();
        assertTrue(report, report.contains(FamilyNames.HIDE_NOTIFICATION_PROMPTS + ": invoked 3"));
        assertTrue(report, report.contains(NotificationPrompts.HELD_BACK_ACTIVITY + " 2"));
        assertTrue(report, report.contains(NotificationPrompts.HELD_BACK + " 1"));
        assertFalse(report, report.contains("threw"));
    }

    /** Where Threads already says no, the answer stays no, and it isn't counted as held back. */
    @Test public void aPromptThreadsWouldntShowStaysAway() {
        for (boolean on : Arrays.asList(false, true)) {
            Settings.HIDE_NOTIFICATION_PROMPTS.save(on);
            assertFalse(NotificationPrompts.activity(0));
            assertFalse(NotificationPrompts.promotion(0));
        }
        String report = report();
        assertTrue(report, report.contains(NotificationPrompts.NO_PROMPT + " 4"));
        assertFalse(report, report.contains(NotificationPrompts.HELD_BACK_ACTIVITY));
        assertFalse(report, report.contains(NotificationPrompts.HELD_BACK));
    }

    /** Paused or in safe mode, the saved switch stays on and Threads shows its prompts again. */
    @Test public void pauseAndSafeModeLeaveThePromptsToThreads() {
        Settings.HIDE_NOTIFICATION_PROMPTS.save(true);
        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        assertTrue(NotificationPrompts.activity(1));
        assertTrue(NotificationPrompts.promotion(1));
        assertTrue(Settings.HIDE_NOTIFICATION_PROMPTS.savedValue());
        String report = report();
        assertTrue(report, report.contains(NotificationPrompts.LEFT_TO_THREADS + "HushThreads paused 2"));
        PauseForTests.resume();

        // Safe mode is the pause a crash loop starts.
        PauseForTests.pause(HushThreadsPause.Reason.CRASH_LOOP);
        assertTrue(NotificationPrompts.activity(1));
        assertTrue(NotificationPrompts.promotion(1));
        assertTrue(Settings.HIDE_NOTIFICATION_PROMPTS.savedValue());
    }

    /** A failure inside the hook hands Threads its own answer, and the report names the hook. */
    @Test @Config(shadows = ThrowingSettingsRead.class, instrumentedPackages = "app.morphe.extension.shared")
    public void aFailureLeavesThreadsItsAnswer() {
        Settings.HIDE_NOTIFICATION_PROMPTS.save(true);
        try {
            ThrowingSettingsRead.fail = true;
            assertTrue(NotificationPrompts.activity(1));
            assertFalse(NotificationPrompts.activity(0));
            assertTrue(NotificationPrompts.promotion(1));
            assertFalse(NotificationPrompts.promotion(0));
        } finally {
            ThrowingSettingsRead.fail = false;
        }
        assertEquals(Arrays.asList(
                "a working 'Activity notification prompt' hook (it threw " + IllegalStateException.class.getName() + ")",
                "a working 'notification prompt filter' hook (it threw " + IllegalStateException.class.getName() + ")"),
                HookStatus.missing(FamilyNames.HIDE_NOTIFICATION_PROMPTS));
    }

    /** Threads asks each time it decides on a prompt, so the switch needs no restart. */
    @Test public void aChangeNeedsNoRestart() {
        assertFalse(Settings.HIDE_NOTIFICATION_PROMPTS.rebootApp);
        Settings.HIDE_NOTIFICATION_PROMPTS.save(true);
        assertFalse(NotificationPrompts.promotion(1));
        Settings.HIDE_NOTIFICATION_PROMPTS.save(false);
        assertTrue(NotificationPrompts.promotion(1));
    }

    @Implements(Utils.class)
    public static class ThrowingSettingsRead {
        static boolean fail;

        @Implementation
        protected static boolean settingsReady() {
            if (fail) throw new IllegalStateException("settings unavailable");
            return true;
        }
    }
}
