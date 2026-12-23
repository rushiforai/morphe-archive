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
import app.hushtelegram.extension.telegram.settings.Settings;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class SlowerPhoneTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void reset() { restore(); }
    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.SLOWER_PHONE);
        Settings.SLOWER_PHONE.resetToDefault();
        Settings.ALLOW_CHAT_BLUR.resetToDefault();
        HookStatus.clear();
    }

    @Test public void offByDefaultTelegramRatesThePhone() {
        assertFalse(Settings.SLOWER_PHONE.get());
        assertEquals(SlowerPhone.STOCK, SlowerPhone.performanceClass());
        assertTrue(String.join("\n", HookStatus.report()).contains(FamilyNames.ALLOW_CHAT_BLUR));
    }

    @Test public void onThePhoneRatesAsLow() {
        Settings.SLOWER_PHONE.save(true);
        assertEquals(0, SlowerPhone.performanceClass());
    }

    @Test public void theChatBlurSwitchStillLetsTheSlowPhoneBlur() {
        // Telegram asks the blur switch before its rating, so the blur stays with both on.
        Settings.SLOWER_PHONE.save(true);
        Settings.ALLOW_CHAT_BLUR.save(true);
        assertEquals(SlowerPhone.LOW, SlowerPhone.performanceClass());
        assertTrue(ChatBlur.allowed());
    }

    @Test public void pausingAnEarlyStartOrAnUnreadableSwitchLeavesTheRatingToTelegram() {
        Settings.SLOWER_PHONE.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertEquals(reason.name(), SlowerPhone.STOCK, SlowerPhone.performanceClass());
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertEquals(SlowerPhone.STOCK, SlowerPhone.performanceClass()));
        SettingReadsForTests.breakReads(Settings.SLOWER_PHONE);
        assertEquals(SlowerPhone.STOCK, SlowerPhone.performanceClass());
        assertFalse(HookStatus.missing(FamilyNames.ALLOW_CHAT_BLUR).isEmpty());
    }
}
