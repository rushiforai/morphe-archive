package app.frostedglass.extension;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Persistent in-app settings for Universal iOS Liquid Glass, including authentic iOS 26
 * presets and compact clipboard export/import (supports both LG2 and legacy FG1 configs).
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

    // iOS 26 Liquid Glass optical settings
    private static final String KEY_REFRACTION_PERCENT = "liquid_refraction_percent";
    private static final String KEY_SPECULAR_PERCENT = "liquid_specular_percent";
    private static final String KEY_DISPERSION_ENABLED = "liquid_dispersion_enabled";
    private static final String KEY_TILT_MOTION = "liquid_tilt_motion";
    private static final String KEY_ALL_SURFACES = "liquid_all_surfaces";

    static final int DEFAULT_BLUR_RADIUS = 42;
    static final int MAX_BLUR_RADIUS = 160;
    static final int DEFAULT_OPACITY_PERCENT = 22;
    static final int DEFAULT_TINT_COLOR = 0x24141822;
    static final int MIN_DIMMER = -60;
    static final int MAX_DIMMER = 30;
    static final int DEFAULT_DIMMER = -6;
    static final int DEFAULT_REFRACTION_PERCENT = 68;
    static final int DEFAULT_SPECULAR_PERCENT = 78;

    static final String[] TINT_NAMES = {
            "Clear", "Obsidian", "Ice", "Ocean", "Smoke", "Amethyst"
    };
    static final int[] TINT_COLORS = {
            0x18FFFFFF,
            0x3A0B0F18,
            0x36EEF4FF,
            0x300D2238,
            0x321B1816,
            0x2E1D1536
    };

    static final String[] PRESET_NAMES = {
            "iOS Clear", "iOS Dark", "iOS Tinted", "Ultra Crystal", "Frost Classic"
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

    static int getRefractionPercent(Context context) {
        int v = prefs(context).getInt(KEY_REFRACTION_PERCENT, DEFAULT_REFRACTION_PERCENT);
        return Math.max(0, Math.min(100, v));
    }

    static void setRefractionPercent(Context context, int percent) {
        prefs(context).edit().putInt(KEY_REFRACTION_PERCENT, Math.max(0, Math.min(100, percent))).apply();
    }

    static int getSpecularPercent(Context context) {
        int v = prefs(context).getInt(KEY_SPECULAR_PERCENT, DEFAULT_SPECULAR_PERCENT);
        return Math.max(0, Math.min(100, v));
    }

    static void setSpecularPercent(Context context, int percent) {
        prefs(context).edit().putInt(KEY_SPECULAR_PERCENT, Math.max(0, Math.min(100, percent))).apply();
    }

    static boolean isDispersionEnabled(Context context) {
        return prefs(context).getBoolean(KEY_DISPERSION_ENABLED, true);
    }

    static void setDispersionEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_DISPERSION_ENABLED, enabled).apply();
    }

    static boolean isTiltMotionEnabled(Context context) {
        return prefs(context).getBoolean(KEY_TILT_MOTION, true);
    }

    static void setTiltMotionEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_TILT_MOTION, enabled).apply();
    }

    static boolean isAllSurfacesEnabled(Context context) {
        return prefs(context).getBoolean(KEY_ALL_SURFACES, true);
    }

    static void setAllSurfacesEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_ALL_SURFACES, enabled).apply();
    }

    static boolean isGrainEnabled(Context context) {
        return prefs(context).getBoolean(KEY_GRAIN_ENABLED, false);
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
            case 0: // iOS Clear (signature iOS 26 Clear Liquid Glass)
                ed.putInt(KEY_BLUR_RADIUS, 40)
                        .putInt(KEY_OPACITY_PERCENT, 18)
                        .putInt(KEY_TINT_COLOR, 0x18FFFFFF)
                        .putInt(KEY_DIMMER_PERCENT, -4)
                        .putInt(KEY_REFRACTION_PERCENT, 72)
                        .putInt(KEY_SPECULAR_PERCENT, 85)
                        .putBoolean(KEY_DISPERSION_ENABLED, true)
                        .putBoolean(KEY_TILT_MOTION, true)
                        .putBoolean(KEY_ALL_SURFACES, true)
                        .putBoolean(KEY_GRAIN_ENABLED, false)
                        .putBoolean(KEY_AUTO_ACCENT, false)
                        .putBoolean(KEY_GLASS_BORDERS, true);
                break;
            case 1: // iOS Dark (iOS 26 Dark Liquid Glass)
                ed.putInt(KEY_BLUR_RADIUS, 48)
                        .putInt(KEY_OPACITY_PERCENT, 26)
                        .putInt(KEY_TINT_COLOR, 0x3A0B0F18)
                        .putInt(KEY_DIMMER_PERCENT, -22)
                        .putInt(KEY_REFRACTION_PERCENT, 68)
                        .putInt(KEY_SPECULAR_PERCENT, 80)
                        .putBoolean(KEY_DISPERSION_ENABLED, true)
                        .putBoolean(KEY_TILT_MOTION, true)
                        .putBoolean(KEY_ALL_SURFACES, true)
                        .putBoolean(KEY_GRAIN_ENABLED, false)
                        .putBoolean(KEY_AUTO_ACCENT, false)
                        .putBoolean(KEY_GLASS_BORDERS, true);
                break;
            case 2: // iOS Tinted (Adaptive wallpaper-tinted Liquid Glass)
                ed.putInt(KEY_BLUR_RADIUS, 46)
                        .putInt(KEY_OPACITY_PERCENT, 24)
                        .putInt(KEY_TINT_COLOR, 0x2E1D1536)
                        .putInt(KEY_DIMMER_PERCENT, -8)
                        .putInt(KEY_REFRACTION_PERCENT, 74)
                        .putInt(KEY_SPECULAR_PERCENT, 82)
                        .putBoolean(KEY_DISPERSION_ENABLED, true)
                        .putBoolean(KEY_TILT_MOTION, true)
                        .putBoolean(KEY_ALL_SURFACES, true)
                        .putBoolean(KEY_GRAIN_ENABLED, false)
                        .putBoolean(KEY_AUTO_ACCENT, true)
                        .putBoolean(KEY_GLASS_BORDERS, true);
                break;
            case 3: // Ultra Crystal (Maximum optical lensing & prism dispersion)
                ed.putInt(KEY_BLUR_RADIUS, 28)
                        .putInt(KEY_OPACITY_PERCENT, 14)
                        .putInt(KEY_TINT_COLOR, 0x14FFFFFF)
                        .putInt(KEY_DIMMER_PERCENT, 4)
                        .putInt(KEY_REFRACTION_PERCENT, 96)
                        .putInt(KEY_SPECULAR_PERCENT, 95)
                        .putBoolean(KEY_DISPERSION_ENABLED, true)
                        .putBoolean(KEY_TILT_MOTION, true)
                        .putBoolean(KEY_ALL_SURFACES, true)
                        .putBoolean(KEY_GRAIN_ENABLED, false)
                        .putBoolean(KEY_AUTO_ACCENT, false)
                        .putBoolean(KEY_GLASS_BORDERS, true);
                break;
            case 4: // Frost Classic (Soft calm frosted acrylic)
                ed.putInt(KEY_BLUR_RADIUS, 68)
                        .putInt(KEY_OPACITY_PERCENT, 30)
                        .putInt(KEY_TINT_COLOR, 0x3A0B0F18)
                        .putInt(KEY_DIMMER_PERCENT, -16)
                        .putInt(KEY_REFRACTION_PERCENT, 28)
                        .putInt(KEY_SPECULAR_PERCENT, 45)
                        .putBoolean(KEY_DISPERSION_ENABLED, false)
                        .putBoolean(KEY_TILT_MOTION, false)
                        .putBoolean(KEY_ALL_SURFACES, true)
                        .putBoolean(KEY_GRAIN_ENABLED, true)
                        .putBoolean(KEY_AUTO_ACCENT, false)
                        .putBoolean(KEY_GLASS_BORDERS, true);
                break;
            default:
                break;
        }
        ed.apply();
    }

    /**
     * Serializes current Liquid Glass settings into a compact portable LG2 string.
     */
    static String exportConfig(Context context) {
        return "LG2:"
                + getBlurRadius(context) + ","
                + getOpacityPercent(context) + ","
                + Integer.toHexString(getTintColor(context)) + ","
                + getDimmerPercent(context) + ","
                + (isGrainEnabled(context) ? 1 : 0) + ","
                + (isAutoAccent(context) ? 1 : 0) + ","
                + (isGlassBorders(context) ? 1 : 0) + ","
                + (isUseLockscreenWallpaper(context) ? 1 : 0) + ","
                + getRefractionPercent(context) + ","
                + getSpecularPercent(context) + ","
                + (isDispersionEnabled(context) ? 1 : 0) + ","
                + (isTiltMotionEnabled(context) ? 1 : 0) + ","
                + (isAllSurfacesEnabled(context) ? 1 : 0);
    }

    /**
     * Imports either an LG2:... or legacy FG1:... config string.
     */
    static boolean importConfig(Context context, String raw) {
        if (raw == null) {
            return false;
        }
        String trimmed = raw.trim();
        boolean isLg2 = trimmed.startsWith("LG2:");
        boolean isFg1 = trimmed.startsWith("FG1:");
        if (!isLg2 && !isFg1) {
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

            SharedPreferences.Editor ed = prefs(context).edit()
                    .putBoolean(KEY_ENABLED, true)
                    .putInt(KEY_BLUR_RADIUS, Math.max(0, Math.min(MAX_BLUR_RADIUS, blur)))
                    .putInt(KEY_OPACITY_PERCENT, Math.max(0, Math.min(100, opacity)))
                    .putInt(KEY_TINT_COLOR, tint)
                    .putInt(KEY_DIMMER_PERCENT, Math.max(MIN_DIMMER, Math.min(MAX_DIMMER, dimmer)))
                    .putBoolean(KEY_GRAIN_ENABLED, grain)
                    .putBoolean(KEY_AUTO_ACCENT, autoAccent)
                    .putBoolean(KEY_GLASS_BORDERS, borders)
                    .putBoolean(KEY_USE_LOCKSCREEN, lockscreen);

            if (isLg2 && parts.length >= 13) {
                int refract = Integer.parseInt(parts[8].trim());
                int spec = Integer.parseInt(parts[9].trim());
                boolean disp = "1".equals(parts[10].trim());
                boolean tilt = "1".equals(parts[11].trim());
                boolean allSurf = "1".equals(parts[12].trim());
                ed.putInt(KEY_REFRACTION_PERCENT, Math.max(0, Math.min(100, refract)))
                        .putInt(KEY_SPECULAR_PERCENT, Math.max(0, Math.min(100, spec)))
                        .putBoolean(KEY_DISPERSION_ENABLED, disp)
                        .putBoolean(KEY_TILT_MOTION, tilt)
                        .putBoolean(KEY_ALL_SURFACES, allSurf);
            }
            ed.apply();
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
                .putInt(KEY_REFRACTION_PERCENT, DEFAULT_REFRACTION_PERCENT)
                .putInt(KEY_SPECULAR_PERCENT, DEFAULT_SPECULAR_PERCENT)
                .putBoolean(KEY_DISPERSION_ENABLED, true)
                .putBoolean(KEY_TILT_MOTION, true)
                .putBoolean(KEY_ALL_SURFACES, true)
                .putBoolean(KEY_GRAIN_ENABLED, false)
                .putBoolean(KEY_AUTO_ACCENT, false)
                .putBoolean(KEY_GLASS_BORDERS, true)
                .putBoolean(KEY_SHOW_WALLPAPER, true)
                .putBoolean(KEY_USE_LOCKSCREEN, true)
                .putBoolean(KEY_SHOW_FLOATING_BUTTON, true)
                .apply();
    }
}
