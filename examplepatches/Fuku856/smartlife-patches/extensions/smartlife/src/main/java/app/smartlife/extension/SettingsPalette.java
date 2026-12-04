package app.smartlife.extension;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;

/**
 * Colors and sizes of the SmartLife Patches settings screen. They follow the app's light or dark
 * mode (the Activity's configuration, which the app's own dark-mode setting drives), and reuse
 * the app's window background and accent color when they fit.
 */
final class SettingsPalette {

    private static final int DARK_BACKGROUND = Color.BLACK;
    private static final int LIGHT_BACKGROUND = 0xFFF2F2F7;
    private static final int DARK_ACCENT = 0xFF4C9AFF;
    private static final int LIGHT_ACCENT = 0xFF1F6FEB;

    final boolean dark;
    final float density;
    /** Screen background, behind the cards. */
    final int background;
    /** Cards holding the setting rows. */
    final int surface;
    final int text;
    final int textSecondary;
    final int divider;
    final int accent;
    /** Text and icons drawn on top of {@link #accent}. */
    final int onAccent;
    /** Off-state switch track and slider track. */
    final int trackOff;
    /** Off-state switch outline and thumb. */
    final int outline;
    /** The restart bar, which stands out from the screen as in Material snackbars. */
    final int inverseSurface;
    final int inverseText;

    private SettingsPalette(Context context) {
        dark = isDark(context);
        density = context.getResources().getDisplayMetrics().density;

        Integer appBackground = appBackground(context, dark);
        if (dark) {
            background = appBackground != null ? appBackground : DARK_BACKGROUND;
            surface = blend(background, Color.WHITE, 0.10f);
            text = 0xFFF2F2F7;
            textSecondary = 0x99EBEBF5;
            divider = 0x1FFFFFFF;
            trackOff = blend(background, Color.WHITE, 0.20f);
            outline = 0xFF8E8E93;
            inverseSurface = 0xFFE5E5EA;
            inverseText = 0xFF1C1C1E;
        } else {
            background = appBackground != null ? appBackground : LIGHT_BACKGROUND;
            surface = Color.WHITE;
            text = 0xFF1C1C1E;
            textSecondary = 0x993C3C43;
            divider = 0x1F000000;
            trackOff = 0xFFE5E5EA;
            outline = 0xFF8E8E93;
            inverseSurface = 0xFF2C2C2E;
            inverseText = 0xFFF2F2F7;
        }

        Integer appAccent = appAccent(context, dark);
        accent = appAccent != null ? appAccent : (dark ? DARK_ACCENT : LIGHT_ACCENT);
        onAccent = luminance(accent) > 0.65f ? 0xFF1C1C1E : Color.WHITE;
    }

    static SettingsPalette from(Context context) {
        return new SettingsPalette(context);
    }

    int dp(float value) {
        return (int) (value * density + 0.5f);
    }

    static boolean isDark(Context context) {
        return (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    /**
     * The calling Activity's background color, so the screen looks like part of the app. Only a
     * plain color that matches the mode is used: dark enough in dark mode, light in light mode
     * (pure white is skipped there, since the white cards would vanish on it).
     */
    private static Integer appBackground(Context context, boolean dark) {
        try {
            Integer color = null;
            Activity activity = findActivity(context);
            if (activity != null && activity.getWindow() != null) {
                Drawable decor = activity.getWindow().getDecorView().getBackground();
                if (decor instanceof ColorDrawable) color = ((ColorDrawable) decor).getColor();
            }
            if (color == null) {
                TypedArray array = context.getTheme().obtainStyledAttributes(
                        new int[] {android.R.attr.windowBackground});
                try {
                    Drawable drawable = array.getDrawable(0);
                    if (drawable instanceof ColorDrawable) {
                        color = ((ColorDrawable) drawable).getColor();
                    }
                } finally {
                    array.recycle();
                }
            }
            if (color == null || Color.alpha(color) != 0xFF) return null;
            float l = luminance(color);
            if (dark ? l < 0.12f : (l > 0.85f && l < 0.985f)) return color;
        } catch (Throwable ignored) {
        }
        return null;
    }

    /**
     * The theme's accent color, or null when the theme has none or it would be hard to read on
     * the background. The attribute can hold a color or a reference to a color state list;
     * reading {@link TypedValue#data} of the latter gives a resource index, not a color.
     */
    private static Integer appAccent(Context context, boolean dark) {
        try {
            TypedValue value = new TypedValue();
            if (!context.getTheme().resolveAttribute(android.R.attr.colorAccent, value, true)) {
                return null;
            }
            int color;
            if (value.type >= TypedValue.TYPE_FIRST_COLOR_INT
                    && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                color = value.data;
            } else if (value.resourceId != 0) {
                color = context.getColorStateList(value.resourceId).getDefaultColor();
            } else {
                return null;
            }
            float l = luminance(color);
            if (Color.alpha(color) < 0xFF || (dark ? l < 0.30f : l > 0.80f)) return null;
            // Greys are not an accent.
            float[] hsv = new float[3];
            Color.colorToHSV(color, hsv);
            if (hsv[1] < 0.25f) return null;
            return color;
        } catch (Throwable ignored) {
        }
        return null;
    }

    static Activity findActivity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            Context base = ((ContextWrapper) context).getBaseContext();
            if (base == context) return null;
            context = base;
        }
        return null;
    }

    static float luminance(int color) {
        return (0.299f * Color.red(color) + 0.587f * Color.green(color)
                + 0.114f * Color.blue(color)) / 255f;
    }

    /** {@code from} mixed with {@code to} by {@code amount} (0 = from, 1 = to), opaque. */
    static int blend(int from, int to, float amount) {
        float inverse = 1f - amount;
        return Color.rgb(
                Math.round(Color.red(from) * inverse + Color.red(to) * amount),
                Math.round(Color.green(from) * inverse + Color.green(to) * amount),
                Math.round(Color.blue(from) * inverse + Color.blue(to) * amount));
    }

    /** Blends every channel, alpha included. */
    static int blendArgb(int from, int to, float amount) {
        float inverse = 1f - amount;
        return Color.argb(
                Math.round(Color.alpha(from) * inverse + Color.alpha(to) * amount),
                Math.round(Color.red(from) * inverse + Color.red(to) * amount),
                Math.round(Color.green(from) * inverse + Color.green(to) * amount),
                Math.round(Color.blue(from) * inverse + Color.blue(to) * amount));
    }

    static int withAlpha(int color, float alpha) {
        return (color & 0x00FFFFFF) | (Math.round(Color.alpha(color) * alpha) << 24);
    }
}
