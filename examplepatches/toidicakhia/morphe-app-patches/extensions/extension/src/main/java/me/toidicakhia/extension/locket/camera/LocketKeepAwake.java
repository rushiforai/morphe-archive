package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.view.WindowManager;

import me.toidicakhia.extension.locket.LocketSettings;

/** Applies the Keep screen awake switch to the main window. */
public final class LocketKeepAwake {
    private LocketKeepAwake() {
    }

    public static void apply(Activity activity) {
        if (activity == null) {
            return;
        }
        if (!LocketSettings.isPaused() && LocketSettings.isKeepScreenAwakeEnabled()) {
            activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else {
            activity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
    }
}
