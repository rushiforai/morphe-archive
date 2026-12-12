package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.util.Log;

import me.toidicakhia.extension.locket.LocketSettings;

/** Applies the Disable haptic feedback switch when MainActivity is created. */
public final class LocketDisableHaptics {
    private LocketDisableHaptics() {
    }

    public static void apply(Activity activity) {
        if (activity != null && LocketSettings.isDisableHapticsEnabled()) {
            activity.getWindow().getDecorView().setHapticFeedbackEnabled(false);
            Log.i("LocketExtra", "Haptic feedback disabled on decor view");
        }
    }
}
