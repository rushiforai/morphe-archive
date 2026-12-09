/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** View Thread on every reply in a group without a linked channel (#161). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ViewThreadTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void reset() {
        restore();
        PatchFamilyForTests.installed(PatchFamily.Capability.VIEW_THREAD);
    }

    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.MESSAGE_MENU_VIEW_THREAD);
        Settings.MESSAGE_MENU_VIEW_THREAD.resetToDefault();
        PatchFamilyForTests.resetCapabilities();
        HookStatus.clear();
    }

    @Test public void offByDefaultSoOnlyAGroupWithALinkedChannelGetsTelegramsRow() {
        assertFalse(Settings.MESSAGE_MENU_VIEW_THREAD.get());
        assertEquals(0, ViewThread.linked(0));
        assertEquals(1, ViewThread.linked(1));
    }

    @Test public void withTheSwitchOnEveryGroupGoesOnToTelegramsOwnThreadChecks() {
        Settings.MESSAGE_MENU_VIEW_THREAD.save(true);
        assertEquals(1, ViewThread.linked(0));
        assertEquals("a linked channel stays Telegram's answer", 1, ViewThread.linked(1));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("view thread checked"));
    }

    @Test public void aBuildWithoutThePatchsPartKeepsTelegramsAnswer() {
        Settings.MESSAGE_MENU_VIEW_THREAD.save(true);
        PatchFamilyForTests.installed();
        assertEquals(0, ViewThread.linked(0));
    }

    @Test public void pausingOrAnEarlyStartKeepsTelegramsAnswer() {
        Settings.MESSAGE_MENU_VIEW_THREAD.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertEquals(reason.name(), 0, ViewThread.linked(0));
            PauseForTests.resume();
            assertEquals(reason.name(), 1, ViewThread.linked(0));
        }
        SettingsContextRule.withoutContext(() -> assertEquals(0, ViewThread.linked(0)));
    }

    @Test public void anUnreadableSwitchKeepsTelegramsAnswerAndReportsIt() {
        Settings.MESSAGE_MENU_VIEW_THREAD.save(true);
        SettingReadsForTests.breakReads(Settings.MESSAGE_MENU_VIEW_THREAD);
        assertEquals(0, ViewThread.linked(0));
        assertEquals(1, ViewThread.linked(1));
        assertFalse(HookStatus.missing(FamilyNames.MESSAGE_MENU_REPEAT).isEmpty());
    }
}
