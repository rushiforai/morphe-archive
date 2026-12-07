/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.feed;

import android.media.MediaPlayer;

import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;

/** Prevents HeroServicePlayer and MediaPlayer from looping videos endlessly when enabled. */
public final class VideoLooping {
    private VideoLooping() {
    }

    public static boolean shouldLoop(boolean requested) {
        try {
            HookStatus.invoked(FamilyNames.DISABLE_VIDEO_LOOPING);
            if (!requested || !Utils.settingsReady() || !Settings.DISABLE_VIDEO_LOOPING.get()) return requested;
            HookStatus.counted(FamilyNames.DISABLE_VIDEO_LOOPING, "video loops stopped");
            return false;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.DISABLE_VIDEO_LOOPING, "setLooping", t);
            return requested;
        }
    }

    public static void setMediaPlayerLooping(MediaPlayer player, boolean requested) {
        if (player == null) return;
        player.setLooping(shouldLoop(requested));
    }
}
