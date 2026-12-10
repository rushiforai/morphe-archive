/*
 * Forked from https://github.com/k4z3x0r/kazexor-patches at ffe474f0 (GPL-3.0),
 * extensions/threads/src/main/java/app/zaxor/extension/threads/feed/VideoLooping.java,
 * modified for HushThreads, 2026.
 *
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * https://github.com/k4z3x0r/kazexor-patches
 *
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Changed for HushThreads: Pause and safe mode hand looping back to Threads, each outcome is
 * counted for the diagnostic report, and the MediaPlayer stand-in is left out.
 */
package app.morphe.extension.hushthreads.feed;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.Setting;

/**
 * Whether a video starts over when it reaches its end.
 *
 * <p>Instagram's video player, which plays every Threads video, is told once per video whether to
 * loop. The hook sits on that answer. With the switch on, a video Threads would loop plays once
 * and stops on its last frame. Off, paused or before the settings are ready, Threads' own answer
 * goes back unchanged.
 */
public final class VideoLooping {
    static final String STOPPED = "stopped a video from looping";
    /** Prefix for a refusal's count label; one label per fixed reason from offBecause(). */
    static final String LEFT_TO_THREADS = "left looping to Threads: ";
    /** The outcome last logged. Threads asks for each video it plays, so a log line marks a change. */
    private static volatile String lastLogged;

    private VideoLooping() { }

    /**
     * Called with whether Threads wants the video to loop, first thing in the player's setLooping.
     * Only a loop is a question: false stays false, uncounted. A failure hands back Threads' answer,
     * as it would be unpatched.
     */
    public static boolean loop(boolean threads) {
        if (!threads) return false;
        try {
            HookStatus.invoked(FamilyNames.VIDEO_LOOPING);
            String off = offBecause();
            HookStatus.counted(FamilyNames.VIDEO_LOOPING, off == null ? STOPPED : LEFT_TO_THREADS + off);
            String outcome = off == null ? "videos play once" : "Threads loops videos itself, " + off;
            if (!outcome.equals(lastLogged)) {
                lastLogged = outcome;
                Logger.printDebug(() -> "Video looping: " + outcome);
            }
            return off != null;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.VIDEO_LOOPING, "video looping", failure);
            return true;
        }
    }

    /** Why the switch doesn't apply now, or null when it's on. Reads no setting before they're ready. */
    private static String offBecause() {
        if (!Utils.settingsReady()) return "settings not ready";
        if (!Settings.DISABLE_VIDEO_LOOPING.get()) return Setting.isPaused() ? "HushThreads paused" : "switch off";
        return null;
    }
}
