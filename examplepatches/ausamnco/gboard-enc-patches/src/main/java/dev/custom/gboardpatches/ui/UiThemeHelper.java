package dev.custom.gboardpatches.ui;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.DisplayMetrics;

/**
 * Adaptive Light/Dark theme palette helper for custom Gboard settings dialogs.
 * Prevents white-on-white text in Light Mode while keeping high-contrast Material styling in Dark Mode.
 */
public final class UiThemeHelper {

    private UiThemeHelper() {}

    public static boolean isDarkMode(Context context) {
        if (context == null) return true;
        try {
            int nightModeFlags = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
            if (nightModeFlags == Configuration.UI_MODE_NIGHT_YES) {
                return true;
            }
            if (nightModeFlags == Configuration.UI_MODE_NIGHT_NO) {
                return false;
            }
        } catch (Throwable ignored) {}

        // Fallback: inspect primary text color luminance from current theme
        try {
            TypedArray ta = context.obtainStyledAttributes(new int[] { android.R.attr.textColorPrimary });
            int color = ta.getColor(0, Color.WHITE);
            ta.recycle();
            int luminance = (Color.red(color) * 299 + Color.green(color) * 587 + Color.blue(color) * 114) / 1000;
            return luminance > 128;
        } catch (Throwable ignored) {}

        return true;
    }

    public static int primaryText(Context context) {
        return isDarkMode(context) ? 0xFFF1F3F4 : 0xFF1F1F1F;
    }

    public static int secondaryText(Context context) {
        return isDarkMode(context) ? 0xFFBDC1C6 : 0xFF5F6368;
    }

    public static int mutedText(Context context) {
        return isDarkMode(context) ? 0xFF9AA0A6 : 0xFF70757A;
    }

    public static int accentColor(Context context) {
        return isDarkMode(context) ? 0xFF4FC3F7 : 0xFF1A73E8;
    }

    public static int chipFill(Context context, boolean selected) {
        if (selected) {
            return isDarkMode(context) ? 0xFF1E3A5F : 0xFFD2E3FC;
        }
        return isDarkMode(context) ? 0xFF2E333D : 0xFFF1F3F4;
    }

    public static int chipStroke(Context context, boolean selected) {
        if (selected) {
            return accentColor(context);
        }
        return isDarkMode(context) ? 0xFF4A5160 : 0xFFDADCE0;
    }

    public static int chipText(Context context, boolean selected) {
        if (selected) {
            return isDarkMode(context) ? 0xFFE8F0FE : 0xFF174EA6;
        }
        return primaryText(context);
    }

    public static int previewSurface(Context context) {
        return isDarkMode(context) ? 0xFF1B1F26 : 0xFFE8EAED;
    }

    public static GradientDrawable makePillDrawable(Context context, boolean selected, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(chipFill(context, selected));
        gd.setCornerRadius(dpToPx(context, radiusDp));
        gd.setStroke(dpToPx(context, selected ? 2 : 1), chipStroke(context, selected));
        return gd;
    }

    public static int dpToPx(Context context, int dp) {
        if (context == null) return dp * 3;
        DisplayMetrics dm = context.getResources().getDisplayMetrics();
        return Math.round(dp * dm.density);
    }
}
