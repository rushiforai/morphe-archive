package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.util.Log;

import me.toidicakhia.extension.locket.LocketSettings;

/** Applies the Disable haptic feedback switch to the decor view. */
public final class LocketDisableHaptics {
    private LocketDisableHaptics() {
    }

    public static void apply(Activity activity) {
        if (activity == null) {
            return;
        }
        boolean disabled = !LocketSettings.isPaused() && LocketSettings.isDisableHapticsEnabled();
        activity.getWindow().getDecorView().setHapticFeedbackEnabled(!disabled);
        Log.i("LocketExtra", "Haptic feedback "
                + (disabled ? "disabled" : "enabled") + " on decor view");
    }
}
