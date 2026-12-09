/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.feed;

import android.media.MediaPlayer;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;
import app.zaxor.extension.threads.shared.settings.StringSetting;

/**
 * Controls default video audio state across HeroServicePlayer and MediaPlayer:
 * Start unmuted (tap still mutes), Always unmuted, Always muted, or Default.
 */
public final class VideoAudio {
    public static final String MODE_DEFAULT = "default";
    public static final String MODE_START_UNMUTED = "start_unmuted";
    public static final String MODE_ALWAYS_UNMUTED = "always_unmuted";
    public static final String MODE_ALWAYS_MUTED = "always_muted";

    public static final StringSetting AUDIO_MODE =
            new StringSetting("zaxor_threads_video_audio_mode", MODE_START_UNMUTED, false);

    /** Tracks players whose initial muted call has already been upgraded in start_unmuted mode. */
    private static final Map<Object, Boolean> SEEN_PLAYERS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private VideoAudio() {
    }

    /** Pure mode evaluation suitable for unit tests and runtime player hooks. */
    public static float resolveVolume(Object player, float requested) {
        try {
            if (app.zaxor.extension.threads.settings.SettingsStatus.threadsMeteredMediaGuard()
                    && app.zaxor.extension.threads.system.ThreadsWaveVController.isCurrentNetworkMetered()) {
                float guarded = app.zaxor.extension.threads.system.ThreadsWaveVController
                        .resolveMeteredVideoVolume(requested, true);
                if (guarded <= 0.0f && requested > 0.0f) return 0.0f;
            }
            HookStatus.invoked(FamilyNames.DEFAULT_VIDEO_AUDIO);
            if (!Utils.settingsReady() || !Settings.DEFAULT_VIDEO_AUDIO.get()) return requested;
            String mode = AUDIO_MODE.get();
            if (mode == null || MODE_DEFAULT.equals(mode)) return requested;
            if (MODE_ALWAYS_MUTED.equals(mode)) {
                if (requested > 0.0f) {
                    HookStatus.counted(FamilyNames.DEFAULT_VIDEO_AUDIO, "videos forced muted");
                }
                return 0.0f;
            }
            if (MODE_ALWAYS_UNMUTED.equals(mode)) {
                if (requested < 1.0f) {
                    HookStatus.counted(FamilyNames.DEFAULT_VIDEO_AUDIO, "videos forced unmuted");
                }
                return 1.0f;
            }
            if (MODE_START_UNMUTED.equals(mode)) {
                if (player == null) return requested <= 0.01f ? 1.0f : requested;
                synchronized (SEEN_PLAYERS) {
                    if (!SEEN_PLAYERS.containsKey(player)) {
                        SEEN_PLAYERS.put(player, Boolean.TRUE);
                        if (requested <= 0.01f) {
                            HookStatus.counted(FamilyNames.DEFAULT_VIDEO_AUDIO, "videos started unmuted");
                            return 1.0f;
                        }
                    }
                }
            }
            return requested;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.DEFAULT_VIDEO_AUDIO, "resolveVolume", t);
            return requested;
        }
    }

    public static void setMediaPlayerVolume(MediaPlayer player, float left, float right) {
        if (player == null) return;
        float resolvedLeft = resolveVolume(player, left);
        float resolvedRight = (Math.abs(left - right) < 0.001f) ? resolvedLeft : resolveVolume(player, right);
        player.setVolume(resolvedLeft, resolvedRight);
    }

    static void clearSeenForTests() {
        SEEN_PLAYERS.clear();
    }
}
