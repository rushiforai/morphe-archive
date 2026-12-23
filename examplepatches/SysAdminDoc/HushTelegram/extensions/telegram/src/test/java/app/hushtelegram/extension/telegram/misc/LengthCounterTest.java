/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.Settings;

/** What Telegram's counter shows where it would have stayed hidden. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class LengthCounterTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before @After public void clear() {
        Settings.LENGTH_COUNTER.resetToDefault();
        PauseForTests.resume();
    }

    @Test public void itCountsFromTheFirstCharacterAndLeavesAnEmptyBoxAlone() {
        Settings.LENGTH_COUNTER.save(true);
        assertEquals(1, LengthCounter.shown(1));
        assertEquals(4096, LengthCounter.shown(4096));
        assertEquals("1", LengthCounter.caption(1));
        assertEquals("1024", LengthCounter.caption(1024));
        assertEquals("nothing typed, nothing shown", -1, LengthCounter.shown(0));
        assertNull(LengthCounter.caption(0));
    }

    @Test public void offOrPausedTheCounterHidesAsItAlwaysDid() {
        assertEquals(-1, LengthCounter.shown(12));
        assertNull(LengthCounter.caption(12));
        Settings.LENGTH_COUNTER.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertEquals(-1, LengthCounter.shown(12));
        assertNull(LengthCounter.caption(12));
    }
}
