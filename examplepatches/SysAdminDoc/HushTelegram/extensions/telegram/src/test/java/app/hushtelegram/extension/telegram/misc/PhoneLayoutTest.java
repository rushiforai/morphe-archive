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
public class PhoneLayoutTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void reset() { restore(); }
    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.PHONE_LAYOUT);
        Settings.PHONE_LAYOUT.resetToDefault();
        PhoneLayout.reset();
        HookStatus.clear();
    }

    @Test public void offByDefaultATabletKeepsTelegramsLayout() {
        assertFalse(Settings.PHONE_LAYOUT.get());
        assertEquals(0, PhoneLayout.forced(0));
        assertTrue(String.join("\n", HookStatus.report()).contains(FamilyNames.ALLOW_CHAT_BLUR));
    }

    @Test public void onATabletTakesThePhoneLayout() {
        Settings.PHONE_LAYOUT.save(true);
        assertEquals(1, PhoneLayout.forced(0));
        assertTrue(String.join("\n", HookStatus.report()).contains(PhoneLayout.KEPT));
    }

    @Test public void telegramsOwnFlagStillGivesThePhoneLayoutWithTheSwitchOff() {
        assertEquals(1, PhoneLayout.forced(1));
    }

    @Test public void theAnswerHoldsUntilTelegramRestartsSoNothingEndsUpHalfTablet() {
        assertEquals(0, PhoneLayout.forced(0));
        Settings.PHONE_LAYOUT.save(true);
        assertEquals("a switch turned on mid-run waits for the restart", 0, PhoneLayout.forced(0));
        PhoneLayout.reset();
        assertEquals(1, PhoneLayout.forced(0));
        Settings.PHONE_LAYOUT.save(false);
        assertEquals("a switch turned off mid-run waits for the restart", 1, PhoneLayout.forced(0));
    }

    @Test public void beforeTheSettingsCanBeReadTelegramAnswersAndTheFirstReadableAskSettlesIt() {
        Settings.PHONE_LAYOUT.save(true);
        SettingsContextRule.withoutContext(() -> assertEquals(0, PhoneLayout.forced(0)));
        assertEquals("an early ask isn't kept", 1, PhoneLayout.forced(0));
    }

    @Test public void pausedOrUnreadableTheTabletKeepsTelegramsLayout() {
        Settings.PHONE_LAYOUT.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            PhoneLayout.reset();
            assertEquals(reason.name(), 0, PhoneLayout.forced(0));
            PauseForTests.resume();
        }
        PhoneLayout.reset();
        SettingReadsForTests.breakReads(Settings.PHONE_LAYOUT);
        assertEquals(0, PhoneLayout.forced(0));
        assertFalse(HookStatus.missing(FamilyNames.ALLOW_CHAT_BLUR).isEmpty());
    }
}
