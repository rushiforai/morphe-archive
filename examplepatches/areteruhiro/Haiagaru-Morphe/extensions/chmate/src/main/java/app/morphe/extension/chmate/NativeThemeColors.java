package app.morphe.extension.chmate;

import android.content.Context;
import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Color;

/** Filled at patch time from ChMate's selected theme, including custom themes. */
public final class NativeThemeColors {
    private NativeThemeColors() { }

    // Order: window, text, primary, dialog, progress, progress background, list.
    // Unsupported builds retain the existing system-based Compose theme.
    public static int[] colors(Context context) { return null; }

    /** Match standalone backup screens to ChMate's selected palette. */
    public static void applyActivityTheme(Activity activity) {
        int[] palette;
        try { palette = colors(activity); }
        catch (RuntimeException unavailable) { palette = null; }
        boolean dark;
        if (palette != null && palette.length > 0) {
            dark = Color.luminance(palette[0]) < 0.5f;
        } else {
            dark = (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        }
        activity.setTheme(dark ? android.R.style.Theme_Material_NoActionBar
                : android.R.style.Theme_Material_Light_NoActionBar);
    }
}
