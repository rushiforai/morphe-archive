package app.larptok.extension.tools;

import app.larptok.extension.LarptokLog;
import app.larptok.extension.LarptokSettings;

/** Stops a video at its end instead of playing it again: the player's setLooping asks here. */
public final class VideoLoop {
    public static final String KEY = "stop_video_loop";

    private VideoLoop() {
    }

    public static boolean stopped() {
        return LarptokSettings.get(KEY, false);
    }

    private static volatile boolean logged;

    public static boolean looping(boolean requested) {
        if (!requested || !stopped()) return requested;
        if (!logged) {
            logged = true;
            LarptokLog.i("No video loop: the player will stop at the end");
        }
        return false;
    }
}
