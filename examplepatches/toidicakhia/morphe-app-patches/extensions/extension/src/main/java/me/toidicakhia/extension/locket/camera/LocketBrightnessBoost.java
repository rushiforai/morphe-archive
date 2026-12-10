package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.view.WindowManager;

import me.toidicakhia.extension.locket.LocketSettings;

/** Applies the Camera brightness boost switch when MainActivity is created. */
public final class LocketBrightnessBoost {
    private LocketBrightnessBoost() {
    }

    public static void apply(Activity activity) {
        if (activity != null && LocketSettings.isCameraBrightnessBoostEnabled()) {
            WindowManager.LayoutParams attributes = activity.getWindow().getAttributes();
            attributes.screenBrightness = 1.0f;
            activity.getWindow().setAttributes(attributes);
        }
    }
}
