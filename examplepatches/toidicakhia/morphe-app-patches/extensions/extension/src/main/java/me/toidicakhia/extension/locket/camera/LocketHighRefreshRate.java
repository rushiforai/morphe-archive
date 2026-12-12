package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.content.Context;
import android.hardware.display.DisplayManager;
import android.util.Log;
import android.view.Display;

import me.toidicakhia.extension.locket.LocketSettings;

/** Applies the High refresh rate switch when MainActivity is created. */
public final class LocketHighRefreshRate {
    private LocketHighRefreshRate() {
    }

    public static void apply(Activity activity) {
        if (activity == null || !LocketSettings.isHighRefreshRateEnabled()) {
            return;
        }
        DisplayManager manager = (DisplayManager)
                activity.getSystemService(Context.DISPLAY_SERVICE);
        if (manager == null) {
            return;
        }
        Display display = manager.getDisplay(Display.DEFAULT_DISPLAY);
        if (display == null) {
            return;
        }
        Display.Mode best = null;
        for (Display.Mode mode : display.getSupportedModes()) {
            if (best == null || mode.getRefreshRate() > best.getRefreshRate()) {
                best = mode;
            }
        }
        if (best != null) {
            android.view.WindowManager.LayoutParams attributes = activity.getWindow().getAttributes();
            attributes.preferredDisplayModeId = best.getModeId();
            activity.getWindow().setAttributes(attributes);
            Log.i("LocketExtra", "Preferred display mode " + best.getModeId()
                    + " at " + best.getRefreshRate() + " Hz");
        }
    }
}
