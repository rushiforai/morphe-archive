/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.extension.pinedrama.inbox;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.PausedProcess;
import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

/**
 * On OPPO, OnePlus and realme phones a re-signed TikTok got no notifications (Hushfeed #496), and
 * PineDrama has the same OPPO push adapter. It asks the extension before it answers whether the
 * phone has OPPO's push and before it registers there. The answer is yes, skip it, so PineDrama
 * lists Google's push like on any other phone, and the diagnostic report says so. Pause hands the
 * adapter back to PineDrama.
 */
@RunWith(RobolectricTestRunner.class)
public class OppoPushTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @After
    public void tearDown() {
        PausedProcess.set(false);
        HookStatus.clear();
    }

    @Test
    public void oppoPushIsSkippedAndTheReportSaysSo() {
        HookStatus.clear();
        assertTrue("PineDrama's OPPO push adapter wasn't told to skip OPPO's push", OppoPush.skipOppoPush());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(OppoPush.FAMILY + ": 1 found, 0 missing"));
    }

    @Test
    public void pauseLeavesOppoPushToPineDrama() {
        PausedProcess.set(true);
        assertFalse("a paused HushPine still skipped OPPO's push", OppoPush.skipOppoPush());
    }
}
