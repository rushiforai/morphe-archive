package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.content.Context;
import android.hardware.display.DisplayManager;
import android.util.Log;
import android.view.Display;

import me.toidicakhia.extension.locket.LocketSettings;

/** Applies the High refresh rate switch to the main window. */
public final class LocketHighRefreshRate {

    private static int previousModeId;
    private static boolean applied;

    private LocketHighRefreshRate() {
    }

    public static void apply(Activity activity) {
        if (activity == null) {
            return;
        }
        if (LocketSettings.isPaused() || !LocketSettings.isHighRefreshRateEnabled()) {
            if (applied) {
                android.view.WindowManager.LayoutParams attributes =
                        activity.getWindow().getAttributes();
                attributes.preferredDisplayModeId = previousModeId;
                activity.getWindow().setAttributes(attributes);
                applied = false;
            }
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
        Display.Mode current = display.getMode();
        Display.Mode best = null;
        for (Display.Mode mode : display.getSupportedModes()) {
            // Switching modes can also switch resolution; only consider
            // modes at the panel's current size.
            if (current != null && (mode.getPhysicalWidth() != current.getPhysicalWidth()
                    || mode.getPhysicalHeight() != current.getPhysicalHeight())) {
                continue;
            }
            if (best == null || mode.getRefreshRate() > best.getRefreshRate()) {
                best = mode;
            }
        }
        if (best != null) {
            android.view.WindowManager.LayoutParams attributes = activity.getWindow().getAttributes();
            if (!applied) {
                previousModeId = attributes.preferredDisplayModeId;
                applied = true;
            }
            attributes.preferredDisplayModeId = best.getModeId();
            activity.getWindow().setAttributes(attributes);
            Log.i("LocketExtra", "Preferred display mode " + best.getModeId()
                    + " at " + best.getRefreshRate() + " Hz");
        }
    }
}
