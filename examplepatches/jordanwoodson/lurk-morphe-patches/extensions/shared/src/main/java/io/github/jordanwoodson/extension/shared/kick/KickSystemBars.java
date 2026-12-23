package io.github.jordanwoodson.extension.shared.kick;

import android.graphics.Color;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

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

    /** The windows, by their outermost view, that are looked at again whenever they come to the front. */
    private static final Set<View> WATCHED = Collections.newSetFromMap(new WeakHashMap<>());

    private KickSystemBars() {
    }

    /**
     * Injection point: right after each call of React Native's WindowUtil.enableEdgeToEdge(Window), with the window
     * it was given: the activity's, from updateEdgeToEdgeFeatureFlag(Activity) in onCreate, and each modal's, from
     * ReactModalHostView.updateProperties(). Kick's own choice and a paused Lurk change nothing.
     */
    public static void navigationBar(Window window) {
        try {
            // The sheet and Window.setNavigationBarContrastEnforced came with Android 10; Kick runs on 7.
            if (window == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return;
            if (!restyled()) return;
            apply(window);
            watch(window);
        } catch (RuntimeException e) {
            Logger.d("system navigation bar: " + e);
        }
    }

    private static boolean restyled() {
        int style = Settings.getInt(KEY);
        return style == TRANSPARENT || style == BLACK;
    }

    /** React Native has made the bar's colour transparent by now, but the sheet only goes, or shows, on that colour. */
    @SuppressWarnings("deprecation")
    private static void apply(Window window) {
        window.setNavigationBarColor(Color.TRANSPARENT);
        window.setNavigationBarContrastEnforced(Settings.getInt(KEY) == BLACK);
        lightButtons(window);
    }

    /**
     * Styles the window again each time it comes to the front, in case something put its bar back: on a Samsung
     * phone with Android 17 the light sheet stayed (issue 127), which Android 17 itself doesn't do. The log says what
     * the window had.
     */
    private static void watch(Window window) {
        View decor = window.peekDecorView();
        if (decor == null || !WATCHED.add(decor)) return;
        WeakReference<Window> watched = new WeakReference<>(window);
        decor.getViewTreeObserver().addOnWindowFocusChangeListener(focused -> {
            Window current = watched.get();
            if (focused && current != null) again(current);
        });
    }

    @SuppressWarnings("deprecation")
    private static void again(Window window) {
        try {
            if (!restyled()) return;
            Logger.d("system navigation bar: choice " + Settings.getInt(KEY) + ", contrast " + window.isNavigationBarContrastEnforced()
                    + ", color #" + Integer.toHexString(window.getNavigationBarColor()) + ", " + Build.MANUFACTURER + " " + Build.VERSION.SDK_INT);
            apply(window);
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
