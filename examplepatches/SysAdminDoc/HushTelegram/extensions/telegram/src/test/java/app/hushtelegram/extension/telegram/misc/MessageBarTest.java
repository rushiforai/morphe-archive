/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.view.View;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.BooleanSetting;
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
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class MessageBarTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static BooleanSetting[] switches() {
        return new BooleanSetting[]{Settings.HIDE_GIFT_BUTTON, Settings.HIDE_COMMANDS_BUTTON, Settings.HIDE_SILENT_BELL,
                Settings.HIDE_AI_BUTTONS};
    }

    @Before public void reset() { restore(); }
    @After public void restore() {
        PauseForTests.resume();
        for (BooleanSetting each : switches()) {
            SettingReadsForTests.mend(each);
            each.resetToDefault();
        }
        HookStatus.clear();
    }

    /** The gift, the slash and the bell as they'd show where Telegram wants all three. */
    private static String showing() {
        return (MessageBar.gift(1) ? "gift " : "") + (MessageBar.slash(0) ? "" : "slash ") + (MessageBar.bell(1) ? "bell" : "");
    }

    @Test public void offByDefaultEveryButtonShowsWhereTelegramShowsIt() {
        for (BooleanSetting each : switches()) assertFalse(each.key, each.get());
        assertEquals("gift slash bell", showing());
        assertFalse(MessageBar.gift(0));
        assertFalse(MessageBar.bell(0));
        assertTrue(String.join("\n", HookStatus.report()).contains(FamilyNames.HIDE_SEND_AS));
    }

    @Test public void eachSwitchHidesItsOwnButtonOnly() {
        Settings.HIDE_GIFT_BUTTON.save(true);
        assertEquals("slash bell", showing());
        Settings.HIDE_GIFT_BUTTON.resetToDefault();
        Settings.HIDE_COMMANDS_BUTTON.save(true);
        assertEquals("gift bell", showing());
        Settings.HIDE_COMMANDS_BUTTON.resetToDefault();
        Settings.HIDE_SILENT_BELL.save(true);
        assertEquals("gift slash ", showing());
        String report = String.join("\n", HookStatus.report());
        for (String line : new String[]{"gift button hidden", "bot commands button hidden", "channel bell hidden"}) {
            assertTrue(line + " in " + report, report.contains(line));
        }
    }

    @Test public void aButtonTelegramHidesStaysHiddenAndIsntCounted() {
        for (BooleanSetting each : switches()) each.save(true);
        assertFalse(MessageBar.gift(0));
        assertFalse(MessageBar.bell(0));
        // The chat has the Menu button, so Telegram's own check hides the slash.
        assertFalse(MessageBar.slash(1));
        assertFalse(MessageBar.ai(0));
        MessageBar.aiView(null);
        assertFalse(String.join("\n", HookStatus.report()).contains("hidden"));
    }

    /** What an AI button does: whether one Telegram decides on shows, and what becomes of one just added. */
    private static String ai() {
        View added = new View(RuntimeEnvironment.getApplication());
        MessageBar.aiView(added);
        return (MessageBar.ai(1) ? "shown " : "") + (added.getVisibility() == View.VISIBLE ? "added" : added.getVisibility() == View.GONE ? "gone" : "?");
    }

    @Test public void theAiSwitchHidesTheAiButtonsAndNothingElse() {
        assertEquals("shown added", ai());
        Settings.HIDE_AI_BUTTONS.save(true);
        assertEquals("gone", ai());
        assertEquals("gift slash bell", showing());
        assertTrue(String.join("\n", HookStatus.report()).contains("AI button hidden"));
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertEquals(reason.name(), "shown added", ai());
            PauseForTests.resume();
        }
        SettingReadsForTests.breakReads(Settings.HIDE_AI_BUTTONS);
        assertEquals("shown added", ai());
        assertFalse(HookStatus.missing(FamilyNames.HIDE_SEND_AS).isEmpty());
    }

    @Test public void theOtherSwitchesKeepTheAiButtons() {
        for (BooleanSetting each : switches()) if (each != Settings.HIDE_AI_BUTTONS) each.save(true);
        assertEquals("shown added", ai());
    }

    @Test public void pausingAnEarlyStartOrAnUnreadableSwitchKeepsTheButtons() {
        for (BooleanSetting each : switches()) each.save(true);
        assertEquals("", showing());
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertEquals(reason.name(), "gift slash bell", showing());
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertEquals("gift slash bell", showing()));
        for (BooleanSetting each : switches()) SettingReadsForTests.breakReads(each);
        assertEquals("gift slash bell", showing());
        assertFalse(HookStatus.missing(FamilyNames.HIDE_SEND_AS).isEmpty());
    }
}
