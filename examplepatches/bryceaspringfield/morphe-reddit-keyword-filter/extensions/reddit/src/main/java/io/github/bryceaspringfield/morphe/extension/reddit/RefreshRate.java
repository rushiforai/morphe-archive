package io.github.bryceaspringfield.morphe.extension.reddit;

import static io.github.bryceaspringfield.morphe.extension.reddit.FilterSettings.SCREEN_REFRESH_RATE;
import static io.github.bryceaspringfield.morphe.extension.reddit.FilterSettings.getString;

import android.app.Activity;
import android.os.Build;
import android.util.Log;
import android.view.Display;
import android.view.Window;

@SuppressWarnings({"unused", "deprecation"})
public final class RefreshRate {

    private RefreshRate() {
    }

    public static void apply(Activity activity) {
        try {
            if (activity == null) return;
            Window window = activity.getWindow();
            android.view.WindowManager.LayoutParams attributes = window == null ? null : window.getAttributes();
            if (attributes == null || window == null) return;
            float target = target();
            if (target <= 0) {
                if (Build.VERSION.SDK_INT >= 30) attributes.preferredDisplayModeId = 0;
                attributes.preferredRefreshRate = 0;
                window.setAttributes(attributes);
                return;
            }
            Display display = activity.getDisplay();
            if (display == null) return;
            Integer modeId = closestModeId(display, target);
            if (modeId != null && Build.VERSION.SDK_INT >= 30) {
                attributes.preferredDisplayModeId = modeId;
                attributes.preferredRefreshRate = 0;
            } else {
                attributes.preferredRefreshRate = target;
                if (Build.VERSION.SDK_INT >= 30) attributes.preferredDisplayModeId = 0;
            }
            window.setAttributes(attributes);
        } catch (Exception ex) {
            Log.e(FilterSettings.TAG, "Could not set the screen refresh rate", ex);
        }
    }

    private static float target() {
        try {
            float rate = Float.parseFloat(getString(SCREEN_REFRESH_RATE, "default").trim());
            return rate > 0 ? rate : -1;
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private static Integer closestModeId(Display display, float target) {
        Display.Mode[] modes = display.getSupportedModes();
        if (modes == null || modes.length == 0) return null;
        Display.Mode closest = null;
        float best = -1;
        for (Display.Mode mode : modes) {
            if (mode == null) continue;
            float distance = Math.abs(mode.getRefreshRate() - target);
            if (closest == null || distance < best) {
                closest = mode;
                best = distance;
            }
        }
        return closest == null ? null : closest.getModeId();
    }
}
