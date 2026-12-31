package me.toidicakhia.extension.tv360;

import android.app.Activity;
import android.view.WindowManager;

/**
 * Small runtime helpers for the TV360 patches.
 */
public final class Tv360Helper {

    private Tv360Helper() {}

    /** Keeps the screen on while the home/player activity is in the foreground. */
    public static void keepScreenOn(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            if (activity.getWindow() != null) {
                activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
        } catch (Throwable ignored) {
        }
    }
}
