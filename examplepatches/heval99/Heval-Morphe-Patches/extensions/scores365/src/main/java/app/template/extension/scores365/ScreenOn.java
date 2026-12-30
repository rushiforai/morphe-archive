package app.template.extension.scores365;

import android.app.Activity;
import android.view.Window;
import android.view.WindowManager;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * Runtime hooks of "Keep screen on during matches" (feature scores365.keep_screen_on). Both answer
 * the stock behaviour when the switch is off or on any error.
 */
@SuppressWarnings("unused")
public final class ScreenOn {

    static final String FEATURE = "scores365.keep_screen_on";

    private ScreenOn() { }

    /** Patched into the start of GameCenterBaseActivity.onResume: keep the screen on while the switch is on. */
    public static void keepScreenOn(Activity activity) {
        try {
            if (activity == null || !HevalSettings.isEnabled(FEATURE)) return;
            Window window = activity.getWindow();
            if (window != null) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } catch (Throwable failure) {
            // Stock: the screen follows the system timeout.
        }
    }

    /**
     * Patched into the start of GameCenterBaseActivity.onPause. Clears the flag whatever the switch
     * says, so turning the switch off never leaves the screen on.
     */
    public static void releaseScreen(Activity activity) {
        try {
            if (activity == null) return;
            Window window = activity.getWindow();
            if (window != null) window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } catch (Throwable failure) {
            // Nothing to restore.
        }
    }
}
