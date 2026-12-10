package io.github.forsigh.waze.extension.audioapps.settings;

import android.app.Activity;
import android.os.Build;

/**
 * Keeps Waze counting itself as in the foreground while a panel screen is open.
 *
 * <p>Waze only counts its own activities when it decides whether it is in the background. Our
 * screens are plain activities, so opening one stopped MainActivity, Waze believed it had been sent
 * to the background, and its background timeout closed the whole app after about four minutes
 * spent in the panel. A translucent window leaves the activity below started (paused, not
 * stopped), so Waze stays in the foreground. Every panel screen paints its own opaque background,
 * so nothing changes on screen. Pressing Home still stops both, and Waze's own timeout applies as
 * usual.
 */
final class KeepWazeForeground {

    private KeepWazeForeground() {
    }

    static void apply(Activity activity) {
        // Public from Android 11. On Android 10 the panel keeps its previous behaviour.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                activity.setTranslucent(true);
            } catch (Throwable ignored) {
                // The panel must open even if the system refuses the conversion.
            }
        }
    }
}
