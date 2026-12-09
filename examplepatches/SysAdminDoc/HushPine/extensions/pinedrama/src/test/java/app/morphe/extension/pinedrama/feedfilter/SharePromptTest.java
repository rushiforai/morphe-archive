/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.extension.pinedrama.feedfilter;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import app.morphe.extension.shared.settings.PausedProcess;
import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.pinedrama.settings.Settings;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * The share button's prompt to send a video to friends. Every trigger PineDrama has for it goes
 * through one method, so the switch answers for all of them, the like included.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class SharePromptTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private boolean before;

    @Before public void setUp() {
        before = Settings.HIDE_SHARE_GUIDE.get();
    }

    @After public void tearDown() {
        PausedProcess.set(false);
        Settings.HIDE_SHARE_GUIDE.save(before);
    }

    @Test public void everyTriggerIsHiddenWithTheSwitchOn() {
        Settings.HIDE_SHARE_GUIDE.save(true);
        for (String trigger : new String[]{"like", "2s", "loop2", "promote", "", null}) {
            assertTrue(String.valueOf(trigger), CardFilters.shouldHideSharePrompt(trigger));
        }
    }

    @Test public void thePromptShowsWithTheSwitchOff() {
        Settings.HIDE_SHARE_GUIDE.save(false);
        assertFalse(CardFilters.shouldHideSharePrompt("like"));
    }

    @Test public void pausedHushPineLeavesThePromptAlone() {
        Settings.HIDE_SHARE_GUIDE.save(true);
        PausedProcess.set(true);
        assertFalse(CardFilters.shouldHideSharePrompt("like"));
    }
}
