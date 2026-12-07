package fr.jakubiak.extension.theme;

import android.app.Activity;
import android.app.UiModeManager;
import android.content.Context;
import android.os.Build;
import android.view.Window;
import android.view.WindowInsetsController;

@SuppressWarnings("unused")
public final class SystemBars {
    private static final String SCHEME = "rmtheme:";
    private static final int BARS = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
            | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;

    private SystemBars() {
    }

    /**
     * Injection point: Qt opening a URL, the only call the app's UI can make into Java. Handles
     * {@code rmtheme:<theme>}, where theme 0 is the light one.
     *
     * @return whether the URL was a theme change and must not be opened.
     */
    public static boolean apply(Context context, String url) {
        if (url == null || !url.startsWith(SCHEME)) return false;
        if (!(context instanceof Activity)) return true;

        final Activity activity = (Activity) context;
        final boolean light = url.equals(SCHEME + "0");
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                // Makes Android use the matching resources for this app, whatever the system uses.
                if (Build.VERSION.SDK_INT >= 31) {
                    activity.getSystemService(UiModeManager.class).setApplicationNightMode(
                            light ? UiModeManager.MODE_NIGHT_NO : UiModeManager.MODE_NIGHT_YES);
                }
                Window window = activity.getWindow();
                // Without Android's scrim the navigation bar shows the app's own background.
                window.setNavigationBarContrastEnforced(false);
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) controller.setSystemBarsAppearance(light ? BARS : 0, BARS);
            }
        });
        return true;
    }
}
