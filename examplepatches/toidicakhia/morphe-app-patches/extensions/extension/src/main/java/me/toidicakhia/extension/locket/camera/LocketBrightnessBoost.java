package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.view.WindowManager;

import me.toidicakhia.extension.locket.LocketSettings;

/** Applies the Camera brightness boost switch to the main window. */
public final class LocketBrightnessBoost {

    private static float previousBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
    private static boolean applied;

    private LocketBrightnessBoost() {
    }

    public static void apply(Activity activity) {
        if (activity == null) {
            return;
        }
        WindowManager.LayoutParams attributes = activity.getWindow().getAttributes();
        if (!LocketSettings.isPaused() && LocketSettings.isCameraBrightnessBoostEnabled()) {
            if (!applied) {
                previousBrightness = attributes.screenBrightness;
                applied = true;
            }
            attributes.screenBrightness = 1.0f;
        } else {
            if (!applied) {
                return;
            }
            attributes.screenBrightness = previousBrightness;
            applied = false;
        }
        activity.getWindow().setAttributes(attributes);
    }
}
