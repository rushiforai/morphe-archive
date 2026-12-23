/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.misc;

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

import java.util.Collections;
import java.util.List;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.SettingsContextRule;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.HushThreadsPause;
import app.morphe.extension.shared.settings.PauseForTests;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class TypingStatusTest {
    private static final int START = 1;
    private static final int STOP = 0;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Cleared first as well, so a test that stopped half way, or another class, leaves nothing behind. */
    @Before public void startClean() {
        restore();
    }

    @After public void restore() {
        PauseForTests.resume();
        Settings.HIDE_TYPING.resetToDefault();
        HookStatus.clear();
        TypingStatus.forgetForTests();
    }

    /** The patch is in the default selection with its switch off, so a default build shows you typing as Threads does. */
    @Test public void theSwitchStartsOffAndThreadsSendsAsBefore() {
        assertFalse("the switch starts on", Settings.HIDE_TYPING.defaultValue);
        assertFalse(TypingStatus.hold(START));
        assertFalse(TypingStatus.hold(STOP));
        String report = report();
        assertTrue(report, report.contains(FamilyNames.HIDE_TYPING + ": invoked 2"));
        assertFalse(report, report.contains(TypingStatus.HELD));
    }

    /** On from the start, neither the starts nor the stops that follow them go out, and the starts are counted. */
    @Test public void onNothingAboutTypingGoesOut() {
        Settings.HIDE_TYPING.save(true);
        assertTrue(TypingStatus.hold(START));
        assertTrue(TypingStatus.hold(STOP));
        assertTrue(TypingStatus.hold(START));
        String report = report();
        assertTrue(report, report.contains(FamilyNames.HIDE_TYPING + ": invoked 3"));
        assertTrue(report, report.contains(TypingStatus.HELD + " 2"));
        assertEquals(Collections.emptyList(), HookStatus.missing(FamilyNames.HIDE_TYPING));
    }

    /** Turned on halfway through a message, the stop still goes out, so the chat doesn't keep showing you typing. */
    @Test public void aStopFollowsAStartThatWentOut() {
        assertFalse(TypingStatus.hold(START));
        Settings.HIDE_TYPING.save(true);
        assertTrue(TypingStatus.hold(START));
        assertFalse(TypingStatus.hold(STOP));
        // The first stop only schedules the one that's sent, so the second has to pass as well.
        assertFalse(TypingStatus.hold(STOP));
    }

    /** Any flag but zero is a start: the dex hands over a boolean's own register. */
    @Test public void anyFlagButZeroIsAStart() {
        Settings.HIDE_TYPING.save(true);
        assertTrue(TypingStatus.hold(-1));
        assertTrue(report(), report().contains(TypingStatus.HELD + " 1"));
    }

    /** Paused or in safe mode, the saved switch stays on and Threads sends the indicator. */
    @Test public void pauseAndSafeModeSendAsBefore() {
        Settings.HIDE_TYPING.save(true);
        for (HushThreadsPause.Reason reason : new HushThreadsPause.Reason[] {
                HushThreadsPause.Reason.SWITCH, HushThreadsPause.Reason.CRASH_LOOP }) {
            PauseForTests.pause(reason);
            assertFalse(reason.name(), TypingStatus.hold(START));
            assertFalse(reason.name(), TypingStatus.hold(STOP));
            assertTrue(reason.name(), Settings.HIDE_TYPING.savedValue());
            PauseForTests.resume();
        }
        assertFalse(report().contains(TypingStatus.HELD));
    }

    /** A failure in here sends the indicator as Threads would, names the hook on the diagnostics and lets its stop out. */
    @Test public void aFailureSendsAsBefore() {
        assertFalse(TypingStatus.holdWhen(START, () -> {
            throw new IllegalStateException("no settings");
        }));
        List<String> missing = HookStatus.missing(FamilyNames.HIDE_TYPING);
        assertEquals(1, missing.size());
        assertTrue(missing.get(0), missing.get(0).contains(TypingStatus.SEND));
        assertTrue(missing.get(0), missing.get(0).contains("IllegalStateException"));
        assertFalse(TypingStatus.holdWhen(STOP, () -> true));
    }

    /** Each start reads the switch, so no restart is asked for. */
    @Test public void aChangeNeedsNoRestart() {
        assertFalse(Settings.HIDE_TYPING.rebootApp);
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }
}
