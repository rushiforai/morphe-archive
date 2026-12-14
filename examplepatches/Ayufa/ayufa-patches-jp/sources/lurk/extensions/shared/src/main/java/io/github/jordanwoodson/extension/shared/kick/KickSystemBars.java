package io.github.jordanwoodson.extension.shared.kick;

import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * System navigation bar: what Android draws behind its Back, Home and Recents buttons over Kick.
 *
 * <p>Kick's windows already reach under the bar, with a transparent bar colour. What is seen there is Android's
 * own protection for buttons on a transparent bar ("contrast enforced", React Native's default): a translucent
 * white sheet when the app started in the light system theme, a translucent black one in the dark theme. Kick's
 * screens are dark in both. Transparent takes the sheet away; Black translucent keeps Android's dark sheet in
 * either theme. Both ask for the light buttons, which is what a dark screen needs. Gesture navigation has no sheet
 * to begin with, and the insets Kick lays its screens out by aren't touched.
 */
@SuppressWarnings("unused")
public final class KickSystemBars {
    static final String KEY = "system_navigation_bar";
    static final int TRANSPARENT = 1;
    static final int BLACK = 2;

    private KickSystemBars() {
    }

    /**
     * Injection point: right after each call of React Native's WindowUtil.enableEdgeToEdge(Window), with the window
     * it was given: the activity's, from updateEdgeToEdgeFeatureFlag(Activity) in onCreate, and each modal's, from
     * ReactModalHostView.updateProperties(). Kick's own choice and a paused Lurk change nothing.
     */
    public static void navigationBar(Window window) {
        try {
            // Window.setNavigationBarContrastEnforced is Android 10's, and Kick's minimum.
            if (window == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return;
            int style = Settings.getInt(KEY);
            if (style != TRANSPARENT && style != BLACK) return;
            window.setNavigationBarContrastEnforced(style == BLACK);
            lightButtons(window);
        } catch (RuntimeException e) {
            Logger.d("system navigation bar: " + e);
        }
    }

    /** Light buttons for a dark screen: clears the "light navigation bar" appearance, which means dark buttons. */
    @SuppressWarnings("deprecation")
    private static void lightButtons(Window window) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.setSystemBarsAppearance(0, WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
            }
        } else {
            View decor = window.getDecorView();
            decor.setSystemUiVisibility(decor.getSystemUiVisibility() & ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        }
    }
}
