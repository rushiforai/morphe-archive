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
public class SeenReceiptsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Cleared first as well, so a test that stopped half way, or another class, leaves nothing behind. */
    @Before public void startClean() {
        restore();
    }

    @After public void restore() {
        PauseForTests.resume();
        Settings.HIDE_SEEN.resetToDefault();
        HookStatus.clear();
    }

    /** The patch is in the default selection with its switch off, so a default build sends receipts as Threads does. */
    @Test public void theSwitchStartsOffAndThreadsSendsAsBefore() {
        assertFalse("the switch starts on", Settings.HIDE_SEEN.defaultValue);
        assertFalse(SeenReceipts.hold());
        String report = report();
        assertTrue(report, report.contains(FamilyNames.HIDE_SEEN + ": invoked 1"));
        assertFalse(report, report.contains(SeenReceipts.HELD));
    }

    /** While it's on no receipt goes out, and each one kept back is counted. */
    @Test public void onNoReceiptGoesOut() {
        Settings.HIDE_SEEN.save(true);
        assertTrue(SeenReceipts.hold());
        assertTrue(SeenReceipts.hold());
        String report = report();
        assertTrue(report, report.contains(FamilyNames.HIDE_SEEN + ": invoked 2"));
        assertTrue(report, report.contains(SeenReceipts.HELD + " 2"));
        assertEquals(Collections.emptyList(), HookStatus.missing(FamilyNames.HIDE_SEEN));
    }

    /** Each receipt reads the switch, so turning it off lets the next one out and no restart is asked for. */
    @Test public void aChangeNeedsNoRestart() {
        assertFalse(Settings.HIDE_SEEN.rebootApp);
        Settings.HIDE_SEEN.save(true);
        assertTrue(SeenReceipts.hold());
        Settings.HIDE_SEEN.save(false);
        assertFalse(SeenReceipts.hold());
    }

    /** Paused or in safe mode, the saved switch stays on and Threads sends the receipt. */
    @Test public void pauseAndSafeModeSendAsBefore() {
        Settings.HIDE_SEEN.save(true);
        for (HushThreadsPause.Reason reason : new HushThreadsPause.Reason[] {
                HushThreadsPause.Reason.SWITCH, HushThreadsPause.Reason.CRASH_LOOP }) {
            PauseForTests.pause(reason);
            assertFalse(reason.name(), SeenReceipts.hold());
            assertTrue(reason.name(), Settings.HIDE_SEEN.savedValue());
            PauseForTests.resume();
        }
        assertFalse(report().contains(SeenReceipts.HELD));
    }

    /** A failure in here sends the receipt as Threads would and names the hook on the diagnostics. */
    @Test public void aFailureSendsAsBefore() {
        assertFalse(SeenReceipts.holdWhen(() -> {
            throw new IllegalStateException("no settings");
        }));
        List<String> missing = HookStatus.missing(FamilyNames.HIDE_SEEN);
        assertEquals(1, missing.size());
        assertTrue(missing.get(0), missing.get(0).contains(SeenReceipts.SEND));
        assertTrue(missing.get(0), missing.get(0).contains("IllegalStateException"));
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }
}
