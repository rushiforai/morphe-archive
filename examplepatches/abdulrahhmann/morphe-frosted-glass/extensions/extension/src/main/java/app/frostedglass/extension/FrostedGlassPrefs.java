package app.frostedglass.extension;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Persistent in-app settings for Universal Frosted Glass, including presets
 * and compact clipboard export/import across patched apps.
 */
final class FrostedGlassPrefs {

    private static final String PREFS_NAME = "frosted_glass_prefs";
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_BLUR_RADIUS = "blur_radius";
    private static final String KEY_OPACITY_PERCENT = "opacity_percent";
    private static final String KEY_TINT_COLOR = "tint_color";
    private static final String KEY_SHOW_WALLPAPER = "show_wallpaper";
    private static final String KEY_USE_LOCKSCREEN = "use_lockscreen_wallpaper";
    private static final String KEY_SHOW_FLOATING_BUTTON = "show_floating_button";
    private static final String KEY_BUTTON_Y_FRACTION = "button_y_fraction";
    private static final String KEY_DIMMER_PERCENT = "dimmer_percent";
    private static final String KEY_GRAIN_ENABLED = "grain_enabled";
    private static final String KEY_AUTO_ACCENT = "auto_accent";
    private static final String KEY_GLASS_BORDERS = "glass_borders";

    static final int DEFAULT_BLUR_RADIUS = 45;
    static final int MAX_BLUR_RADIUS = 160;
    static final int DEFAULT_OPACITY_PERCENT = 25;
    static final int DEFAULT_TINT_COLOR = 0x3310141C;
    static final int MIN_DIMMER = -60;
    static final int MAX_DIMMER = 30;
    static final int DEFAULT_DIMMER = -10;

    static final String[] TINT_NAMES = {
            "Dark", "Midnight", "Light", "Smoke", "Ocean", "Clear"
    };
    static final int[] TINT_COLORS = {
            0x3310141C,
            0x59080A0F,
            0x40F2F5FA,
            0x401A1614,
            0x400B1C2C,
            0x00000000
    };

    static final String[] PRESET_NAMES = {
            "iOS Frost", "HyperOS Dark", "Acrylic Light", "Midnight Glass"
    };

    private FrostedGlassPrefs() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    static boolean isEnabled(Context context) {
        return prefs(context).getBoolean(KEY_ENABLED, true);
    }

    static void setEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    static int getBlurRadius(Context context) {
        int v = prefs(context).getInt(KEY_BLUR_RADIUS, DEFAULT_BLUR_RADIUS);
        return Math.max(0, Math.min(MAX_BLUR_RADIUS, v));
    }

    static void setBlurRadius(Context context, int radiusPx) {
        prefs(context).edit().putInt(KEY_BLUR_RADIUS, Math.max(0, Math.min(MAX_BLUR_RADIUS, radiusPx))).apply();
    }

    static int getOpacityPercent(Context context) {
        int v = prefs(context).getInt(KEY_OPACITY_PERCENT, DEFAULT_OPACITY_PERCENT);
        return Math.max(0, Math.min(100, v));
    }

    static void setOpacityPercent(Context context, int percent) {
        prefs(context).edit().putInt(KEY_OPACITY_PERCENT, Math.max(0, Math.min(100, percent))).apply();
    }

    static int getTintColor(Context context) {
        return prefs(context).getInt(KEY_TINT_COLOR, DEFAULT_TINT_COLOR);
    }

    static void setTintColor(Context context, int color) {
        prefs(context).edit().putInt(KEY_TINT_COLOR, color).apply();
    }

    static int getDimmerPercent(Context context) {
        int v = prefs(context).getInt(KEY_DIMMER_PERCENT, DEFAULT_DIMMER);
        return Math.max(MIN_DIMMER, Math.min(MAX_DIMMER, v));
    }

    static void setDimmerPercent(Context context, int percent) {
        prefs(context).edit().putInt(KEY_DIMMER_PERCENT, Math.max(MIN_DIMMER, Math.min(MAX_DIMMER, percent))).apply();
    }

    static boolean isGrainEnabled(Context context) {
        return prefs(context).getBoolean(KEY_GRAIN_ENABLED, true);
    }

    static void setGrainEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_GRAIN_ENABLED, enabled).apply();
    }

    static boolean isAutoAccent(Context context) {
        return prefs(context).getBoolean(KEY_AUTO_ACCENT, false);
    }

    static void setAutoAccent(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_AUTO_ACCENT, enabled).apply();
    }

    static boolean isGlassBorders(Context context) {
        return prefs(context).getBoolean(KEY_GLASS_BORDERS, true);
    }

    static void setGlassBorders(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_GLASS_BORDERS, enabled).apply();
    }

    static boolean isShowWallpaper(Context context) {
        return prefs(context).getBoolean(KEY_SHOW_WALLPAPER, true);
    }

    static void setShowWallpaper(Context context, boolean show) {
        prefs(context).edit().putBoolean(KEY_SHOW_WALLPAPER, show).apply();
    }

    static boolean isUseLockscreenWallpaper(Context context) {
        return prefs(context).getBoolean(KEY_USE_LOCKSCREEN, true);
    }

    static void setUseLockscreenWallpaper(Context context, boolean useLockscreen) {
        prefs(context).edit().putBoolean(KEY_USE_LOCKSCREEN, useLockscreen).apply();
    }

    static boolean isShowFloatingButton(Context context) {
        return prefs(context).getBoolean(KEY_SHOW_FLOATING_BUTTON, true);
    }

    static void setShowFloatingButton(Context context, boolean show) {
        prefs(context).edit().putBoolean(KEY_SHOW_FLOATING_BUTTON, show).apply();
    }

    static float getButtonYFraction(Context context) {
        float v = prefs(context).getFloat(KEY_BUTTON_Y_FRACTION, 0.45f);
        return Math.max(0.08f, Math.min(0.88f, v));
    }

    static void setButtonYFraction(Context context, float fraction) {
        prefs(context).edit().putFloat(KEY_BUTTON_Y_FRACTION, Math.max(0.08f, Math.min(0.88f, fraction))).apply();
    }

    static void applyPreset(Context context, int presetIndex) {
        SharedPreferences.Editor ed = prefs(context).edit().putBoolean(KEY_ENABLED, true);
        switch (presetIndex) {
            case 0: // iOS Frost
                ed.putInt(KEY_BLUR_RADIUS, 55)
                        .putInt(KEY_OPACITY_PERCENT, 22)
                        .putInt(KEY_TINT_COLOR, 0x3310141C)
                        .putInt(KEY_DIMMER_PERCENT, -8)
                        .putBoolean(KEY_GRAIN_ENABLED, true)
                        .putBoolean(KEY_AUTO_ACCENT, true)
                        .putBoolean(KEY_GLASS_BORDERS, true);
                break;
            case 1: // HyperOS Dark
                ed.putInt(KEY_BLUR_RADIUS, 70)
                        .putInt(KEY_OPACITY_PERCENT, 30)
                        .putInt(KEY_TINT_COLOR, 0x480A0D14)
                        .putInt(KEY_DIMMER_PERCENT, -22)
                        .putBoolean(KEY_GRAIN_ENABLED, true)
                        .putBoolean(KEY_AUTO_ACCENT, false)
                        .putBoolean(KEY_GLASS_BORDERS, true);
                break;
            case 2: // Acrylic Light
                ed.putInt(KEY_BLUR_RADIUS, 60)
                        .putInt(KEY_OPACITY_PERCENT, 28)
                        .putInt(KEY_TINT_COLOR, 0x48F2F5FA)
                        .putInt(KEY_DIMMER_PERCENT, 12)
                        .putBoolean(KEY_GRAIN_ENABLED, true)
                        .putBoolean(KEY_AUTO_ACCENT, false)
                        .putBoolean(KEY_GLASS_BORDERS, true);
                break;
            case 3: // Midnight Glass
                ed.putInt(KEY_BLUR_RADIUS, 40)
                        .putInt(KEY_OPACITY_PERCENT, 20)
                        .putInt(KEY_TINT_COLOR, 0x59080A0F)
                        .putInt(KEY_DIMMER_PERCENT, -38)
                        .putBoolean(KEY_GRAIN_ENABLED, false)
                        .putBoolean(KEY_AUTO_ACCENT, false)
                        .putBoolean(KEY_GLASS_BORDERS, false);
                break;
            default:
                break;
        }
        ed.apply();
    }

    /**
     * Serializes current glass settings into a compact portable string for clipboard sharing.
     */
    static String exportConfig(Context context) {
        return "FG1:"
                + getBlurRadius(context) + ","
                + getOpacityPercent(context) + ","
                + Integer.toHexString(getTintColor(context)) + ","
                + getDimmerPercent(context) + ","
                + (isGrainEnabled(context) ? 1 : 0) + ","
                + (isAutoAccent(context) ? 1 : 0) + ","
                + (isGlassBorders(context) ? 1 : 0) + ","
                + (isUseLockscreenWallpaper(context) ? 1 : 0);
    }

    /**
     * Imports a previously exported FG1:... string. Returns true if valid and applied.
     */
    static boolean importConfig(Context context, String raw) {
        if (raw == null) {
            return false;
        }
        String trimmed = raw.trim();
        if (!trimmed.startsWith("FG1:")) {
            return false;
        }
        try {
            String[] parts = trimmed.substring(4).split(",");
            if (parts.length < 8) {
                return false;
            }
            int blur = Integer.parseInt(parts[0].trim());
            int opacity = Integer.parseInt(parts[1].trim());
            int tint = (int) Long.parseLong(parts[2].trim(), 16);
            int dimmer = Integer.parseInt(parts[3].trim());
            boolean grain = "1".equals(parts[4].trim());
            boolean autoAccent = "1".equals(parts[5].trim());
            boolean borders = "1".equals(parts[6].trim());
            boolean lockscreen = "1".equals(parts[7].trim());

            prefs(context).edit()
                    .putBoolean(KEY_ENABLED, true)
                    .putInt(KEY_BLUR_RADIUS, Math.max(0, Math.min(MAX_BLUR_RADIUS, blur)))
                    .putInt(KEY_OPACITY_PERCENT, Math.max(0, Math.min(100, opacity)))
                    .putInt(KEY_TINT_COLOR, tint)
                    .putInt(KEY_DIMMER_PERCENT, Math.max(MIN_DIMMER, Math.min(MAX_DIMMER, dimmer)))
                    .putBoolean(KEY_GRAIN_ENABLED, grain)
                    .putBoolean(KEY_AUTO_ACCENT, autoAccent)
                    .putBoolean(KEY_GLASS_BORDERS, borders)
                    .putBoolean(KEY_USE_LOCKSCREEN, lockscreen)
                    .apply();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static void reset(Context context) {
        prefs(context).edit()
                .putBoolean(KEY_ENABLED, true)
                .putInt(KEY_BLUR_RADIUS, DEFAULT_BLUR_RADIUS)
                .putInt(KEY_OPACITY_PERCENT, DEFAULT_OPACITY_PERCENT)
                .putInt(KEY_TINT_COLOR, DEFAULT_TINT_COLOR)
                .putInt(KEY_DIMMER_PERCENT, DEFAULT_DIMMER)
                .putBoolean(KEY_GRAIN_ENABLED, true)
                .putBoolean(KEY_AUTO_ACCENT, false)
                .putBoolean(KEY_GLASS_BORDERS, true)
                .putBoolean(KEY_SHOW_WALLPAPER, true)
                .putBoolean(KEY_USE_LOCKSCREEN, true)
                .putBoolean(KEY_SHOW_FLOATING_BUTTON, true)
                .apply();
    }
}
