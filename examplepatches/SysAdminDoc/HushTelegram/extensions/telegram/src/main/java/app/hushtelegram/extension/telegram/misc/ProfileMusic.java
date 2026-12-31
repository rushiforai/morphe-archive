/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Keep my music playing when I tap a profile's track. A tap on the music row of somebody's profile
 * stops what's playing and plays their track in its place. With the switch on and something
 * playing, the tap opens the player on what's already playing instead. With nothing playing, or a
 * paused track, the profile's track starts as it always did.
 */
public final class ProfileMusic {
    private ProfileMusic() {}

    /**
     * Asked by the profile's music tap just before Telegram stops the player and plays the
     * profile's track: whether to leave the player alone and only open it. [playing] is the
     * message the player holds, or null, and [paused] is non-zero while that's paused.
     */
    public static boolean keepPlaying(Object playing, int paused) {
        if (playing == null || paused != 0 || !on()) return false;
        HookStatus.counted(FamilyNames.VOICE_ONE_AT_A_TIME, "profile track left for what's playing");
        return true;
    }

    static boolean on() {
        try {
            return Utils.settingsReady() && Settings.PROFILE_MUSIC_KEEPS_PLAYING.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.VOICE_ONE_AT_A_TIME, "profile music switch", failure);
            return false;
        }
    }
}
