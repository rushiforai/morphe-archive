/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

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

/** Keep my music playing when I tap a profile's track: the answer the profile's music tap gets. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ProfileMusicTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** A message the player holds, as the hook passes it on. */
    private static final Object SONG = new Object();

    @Before public void reset() {
        restore();
    }

    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.PROFILE_MUSIC_KEEPS_PLAYING);
        Settings.PROFILE_MUSIC_KEEPS_PLAYING.resetToDefault();
        HookStatus.clear();
    }

    @Test public void offByDefaultATapPlaysTheProfilesTrackAsTelegramDoes() {
        assertFalse(Settings.PROFILE_MUSIC_KEEPS_PLAYING.get());
        assertFalse(ProfileMusic.keepPlaying(SONG, 0));
    }

    @Test public void onWhatsPlayingKeepsPlayingAndNothingOrAPausedTrackGivesWayToTheProfiles() {
        Settings.PROFILE_MUSIC_KEEPS_PLAYING.save(true);
        assertTrue("a playing track was replaced", ProfileMusic.keepPlaying(SONG, 0));
        assertTrue(String.join("\n", HookStatus.report()).contains("profile track left for what's playing"));
        assertFalse("with nothing playing the profile's track didn't start", ProfileMusic.keepPlaying(null, 0));
        assertFalse("a paused track held the profile's back", ProfileMusic.keepPlaying(SONG, 1));
    }

    @Test public void pausedHushTelegramAndAnUnreadableSwitchLeaveTelegramsTap() {
        Settings.PROFILE_MUSIC_KEEPS_PLAYING.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertFalse(reason.name(), ProfileMusic.keepPlaying(SONG, 0));
            PauseForTests.resume();
        }
        SettingReadsForTests.breakReads(Settings.PROFILE_MUSIC_KEEPS_PLAYING);
        assertFalse(ProfileMusic.keepPlaying(SONG, 0));
        assertTrue(String.join("\n", HookStatus.report()).contains(FamilyNames.VOICE_ONE_AT_A_TIME));
    }
}
