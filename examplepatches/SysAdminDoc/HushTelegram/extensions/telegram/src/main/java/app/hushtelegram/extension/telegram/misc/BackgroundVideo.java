/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.Activity;
import android.os.Build;

import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Pause videos when you leave Telegram. Telegram 13.4 pauses the video open in its viewer itself when
 * the app is left without picture in picture. A round video, or a video a chat plays with sound, runs
 * in the player voice messages and music use, and that one goes on behind the next app.
 *
 * <p>Once the last of Telegram's screens is off, the player is asked what it has, and a video in it is
 * paused the way its own pause button does it. Nothing starts it again but a tap: Telegram's note to
 * carry on after a call or another app's sound is dropped with it. Voice messages and music go on, and
 * so does a video that's playing on a TV. Off by default.
 */
public final class BackgroundVideo {
    private BackgroundVideo() {}

    /** Telegram's screens that are showing. The next screen starts before the one it covers stops. Main thread only. */
    private static final Set<Activity> SHOWING = Collections.newSetFromMap(new WeakHashMap<>());

    static boolean active() {
        HookStatus.invoked(FamilyNames.KEEP_VIDEOS_MUTED);
        try {
            return Utils.settingsReady() && Settings.PAUSE_BACKGROUND_VIDEO.get() && PatchFamily.Capability.BACKGROUND_VIDEO.installed();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_VIDEOS_MUTED, "background video switch", failure);
            return false;
        }
    }

    /** One of Telegram's screens is about to show. */
    public static void screenStarted(Activity screen) {
        SHOWING.add(screen);
    }

    /** One of Telegram's screens is off: covered, left, or gone with the phone's screen. */
    public static void screenStopped(Activity screen) {
        SHOWING.remove(screen);
        // A screen that's being rebuilt, after a turn for one, is back in a moment.
        if (!SHOWING.isEmpty() || screen.isChangingConfigurations() || !active()) return;
        try {
            if (stillSeen(screen)) return;
            Object message = playing();
            if (message == null || !video(message) || casting()) return;
            forgetFocus();
            if (!paused() && pause(message)) HookStatus.counted(FamilyNames.KEEP_VIDEOS_MUTED, "background video paused");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_VIDEOS_MUTED, "background video", failure);
        }
    }

    /** A small window or half the screen can be told to stop while it's still in sight. Telegram's viewer plays on there as well. */
    private static boolean stillSeen(Activity screen) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && (screen.isInMultiWindowMode() || screen.isInPictureInPictureMode());
    }

    static void resetForTests() {
        SHOWING.clear();
    }

    // Stubs. The patch writes their bodies.

    /** The message in Telegram's player for sound, playing or paused. */
    @Nullable
    public static Object playing() { return null; }

    /** Whether a message is a round video or a video. */
    public static boolean video(Object message) { return false; }

    /** Whether Telegram is playing on a TV or speaker. */
    public static boolean casting() { return false; }

    /** Drops the player's note to carry on once another app's sound or a call is over. */
    public static void forgetFocus() {}

    /** Whether the player is paused, or still waiting for the file. */
    public static boolean paused() { return true; }

    /** The player's own pause. */
    public static boolean pause(Object message) { return false; }
}
