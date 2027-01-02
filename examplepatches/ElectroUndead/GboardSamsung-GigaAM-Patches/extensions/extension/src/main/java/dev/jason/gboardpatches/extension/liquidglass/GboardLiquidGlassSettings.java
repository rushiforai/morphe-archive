package dev.jason.gboardpatches.extension.liquidglass;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.concurrent.atomic.AtomicInteger;

import dev.jason.gboardpatches.extension.frostedglass.GboardFrostedGlassSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/** Persistent settings for Liquid Glass keycaps. */
public final class GboardLiquidGlassSettings {
    public static final String PREF_KEY_ENABLED = "pref_liquid_glass_enabled";
    public static final String PREF_KEY_EDGE_INTENSITY = "pref_liquid_glass_edge_intensity";
    public static final String PREF_KEY_TINT_INTENSITY = "pref_liquid_glass_tint_intensity";
    public static final String PREF_KEY_DISPERSION = "pref_liquid_glass_dispersion";
    public static final String PREF_KEY_LENS_ENABLED = "pref_liquid_glass_lens_enabled";
    public static final String PREF_KEY_JELLY_ENABLED = "pref_liquid_glass_jelly_enabled";
    public static final String PREF_KEY_TILT_LIGHT_ENABLED = "pref_liquid_glass_tilt_light_enabled";
    public static final String PREF_KEY_RELEASE_CLICK = "pref_liquid_glass_release_click";
    public static final String PREF_KEY_RELEASE_CLICK_STRENGTH = "pref_liquid_glass_release_click_strength";
    public static final String PREF_KEY_TRANSLATE_GLOW = "pref_liquid_glass_translate_glow";
    public static final String PREF_KEY_WARNING_DISMISSED = "pref_liquid_glass_warning_dismissed";
    private static final String PREF_KEY_TUNED_V20 = "pref_liquid_glass_tuned_v20";
    public static final String PREF_KEY_FROST = "pref_liquid_glass_frost";
    public static final String PREF_KEY_BACKDROP_OPACITY = "pref_liquid_glass_backdrop_opacity";
    public static final String PREF_KEY_POPUP_OPACITY_ENABLED = "pref_liquid_glass_popup_opacity_enabled";
    public static final String PREF_KEY_POPUP_OPACITY = "pref_liquid_glass_popup_opacity";
    public static final String PREF_KEY_THICKNESS = "pref_liquid_glass_thickness";
    public static final String PREF_KEY_DEPTH = "pref_liquid_glass_depth";
    public static final String PREF_KEY_REFRACTION = "pref_liquid_glass_refraction";
    public static final String PREF_KEY_PRESS_SQUISH = "pref_liquid_glass_press_squish";
    public static final String PREF_KEY_DENSE_GRID = "pref_liquid_glass_dense_grid";

    public static final boolean DEFAULT_ENABLED = false;
    public static final int DEFAULT_EDGE_INTENSITY = 92;
    public static final int DEFAULT_TINT_INTENSITY = 78;
    public static final int DEFAULT_DISPERSION = 64;
    public static final boolean DEFAULT_LENS_ENABLED = true;
    public static final boolean DEFAULT_JELLY_ENABLED = true;
    public static final boolean DEFAULT_TILT_LIGHT_ENABLED = false;
    public static final boolean DEFAULT_RELEASE_CLICK = false;
    public static final int DEFAULT_RELEASE_CLICK_STRENGTH = 35;
    public static final int MIN_RELEASE_CLICK_STRENGTH = 10;
    public static final int MAX_RELEASE_CLICK_STRENGTH = 100;
    public static final boolean DEFAULT_TRANSLATE_GLOW = true;
    public static final int DEFAULT_FROST = 45;
    public static final int DEFAULT_BACKDROP_OPACITY = 52;
    public static final boolean DEFAULT_POPUP_OPACITY_ENABLED = false;
    public static final int DEFAULT_POPUP_OPACITY = 95;
    public static final int DEFAULT_THICKNESS = 58;
    public static final int DEFAULT_DEPTH = 52;
    public static final int DEFAULT_REFRACTION = 48;
    public static final int DEFAULT_PRESS_SQUISH = 60;
    public static final boolean DEFAULT_DENSE_GRID = false;

    public static final int MIN_EDGE_INTENSITY = 20;
    public static final int MAX_EDGE_INTENSITY = 100;
    public static final int MIN_TINT_INTENSITY = 20;
    public static final int MAX_TINT_INTENSITY = 100;
    public static final int MIN_DISPERSION = 0;
    public static final int MAX_DISPERSION = 100;
    public static final int MIN_PERCENT = 0;
    public static final int MAX_PERCENT = 100;

    private static final AtomicInteger CONFIG_VERSION = new AtomicInteger(1);

    private GboardLiquidGlassSettings() {
    }

    public static int getConfigVersion() {
        return CONFIG_VERSION.get();
    }

    public static void invalidateCache() {
        CONFIG_VERSION.incrementAndGet();
    }

    public static boolean isEnabled(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                prefs -> readBoolean(prefs, PREF_KEY_ENABLED, DEFAULT_ENABLED),
                DEFAULT_ENABLED);
    }

    public static boolean readEnabled(SharedPreferences preferences) {
        return readBoolean(preferences, PREF_KEY_ENABLED, DEFAULT_ENABLED);
    }

    public static boolean writeEnabled(Context context, boolean enabled) {
        if (context == null) return false;
        SharedPreferences prefs = GboardPatchesSettings.preferences(context);
        if (prefs == null) return false;
        boolean ok = prefs.edit().putBoolean(PREF_KEY_ENABLED, enabled).commit();
        if (ok) {
            CONFIG_VERSION.incrementAndGet();
            if (enabled) {
                GboardFrostedGlassSettings.writeEnabledInternal(context, false);
                GboardFrostedGlassSettings.writeAmoledBlackEnabledInternal(context, false);
            }
            dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.log(
                    "Mode", "liquidGlass=" + enabled + (enabled ? " (disabled frosted & amoled)" : ""));
        }
        return ok;
    }

    public static boolean writeEnabledInternal(Context context, boolean enabled) {
        if (context == null) return false;
        SharedPreferences prefs = GboardPatchesSettings.preferences(context);
        boolean ok = prefs != null && prefs.edit().putBoolean(PREF_KEY_ENABLED, enabled).commit();
        if (ok) {
            CONFIG_VERSION.incrementAndGet();
        }
        return ok;
    }

    public static int readEdgeIntensity(SharedPreferences preferences) {
        return clamp(readInt(preferences, PREF_KEY_EDGE_INTENSITY, DEFAULT_EDGE_INTENSITY),
                MIN_EDGE_INTENSITY, MAX_EDGE_INTENSITY);
    }

    public static boolean writeEdgeIntensity(Context context, int value) {
        return writeInt(context, PREF_KEY_EDGE_INTENSITY,
                clamp(value, MIN_EDGE_INTENSITY, MAX_EDGE_INTENSITY));
    }

    public static int readTintIntensity(SharedPreferences preferences) {
        return clamp(readInt(preferences, PREF_KEY_TINT_INTENSITY, DEFAULT_TINT_INTENSITY),
                MIN_TINT_INTENSITY, MAX_TINT_INTENSITY);
    }

    public static boolean writeTintIntensity(Context context, int value) {
        return writeInt(context, PREF_KEY_TINT_INTENSITY,
                clamp(value, MIN_TINT_INTENSITY, MAX_TINT_INTENSITY));
    }

    public static int readDispersion(SharedPreferences preferences) {
        return clamp(readInt(preferences, PREF_KEY_DISPERSION, DEFAULT_DISPERSION),
                MIN_DISPERSION, MAX_DISPERSION);
    }

    public static boolean writeDispersion(Context context, int value) {
        return writeInt(context, PREF_KEY_DISPERSION,
                clamp(value, MIN_DISPERSION, MAX_DISPERSION));
    }

    public static boolean readLensEnabled(SharedPreferences preferences) {
        return readBoolean(preferences, PREF_KEY_LENS_ENABLED, DEFAULT_LENS_ENABLED);
    }

    public static boolean writeLensEnabled(Context context, boolean enabled) {
        return writeBoolean(context, PREF_KEY_LENS_ENABLED, enabled);
    }

    public static boolean readJellyEnabled(SharedPreferences preferences) {
        return readBoolean(preferences, PREF_KEY_JELLY_ENABLED, DEFAULT_JELLY_ENABLED);
    }

    public static boolean writeJellyEnabled(Context context, boolean enabled) {
        return writeBoolean(context, PREF_KEY_JELLY_ENABLED, enabled);
    }

    public static boolean readTiltLightEnabled(SharedPreferences preferences) {
        return readBoolean(preferences, PREF_KEY_TILT_LIGHT_ENABLED, DEFAULT_TILT_LIGHT_ENABLED);
    }

    public static boolean writeTiltLightEnabled(Context context, boolean enabled) {
        return writeBoolean(context, PREF_KEY_TILT_LIGHT_ENABLED, enabled);
    }

    public static boolean readReleaseClick(SharedPreferences preferences) {
        return readBoolean(preferences, PREF_KEY_RELEASE_CLICK, DEFAULT_RELEASE_CLICK);
    }

    public static boolean writeReleaseClick(Context context, boolean enabled) {
        return writeBoolean(context, PREF_KEY_RELEASE_CLICK, enabled);
    }

    public static int readReleaseClickStrength(SharedPreferences preferences) {
        return clamp(readInt(preferences, PREF_KEY_RELEASE_CLICK_STRENGTH, DEFAULT_RELEASE_CLICK_STRENGTH),
                MIN_RELEASE_CLICK_STRENGTH, MAX_RELEASE_CLICK_STRENGTH);
    }

    public static boolean writeReleaseClickStrength(Context context, int value) {
        return writeInt(context, PREF_KEY_RELEASE_CLICK_STRENGTH, clamp(value, MIN_RELEASE_CLICK_STRENGTH, MAX_RELEASE_CLICK_STRENGTH));
    }

    public static boolean isTranslateGlowEnabled(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context, GboardLiquidGlassSettings::readTranslateGlow, DEFAULT_TRANSLATE_GLOW);
    }

    public static boolean readTranslateGlow(SharedPreferences preferences) {
        return readBoolean(preferences, PREF_KEY_TRANSLATE_GLOW, DEFAULT_TRANSLATE_GLOW);
    }

    public static boolean writeTranslateGlow(Context context, boolean enabled) {
        return writeBoolean(context, PREF_KEY_TRANSLATE_GLOW, enabled);
    }

    public static boolean readWarningDismissed(SharedPreferences preferences) {
        return readBoolean(preferences, PREF_KEY_WARNING_DISMISSED, false);
    }

    public static boolean isWarningDismissed(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context, GboardLiquidGlassSettings::readWarningDismissed, false);
    }

    public static boolean writeWarningDismissed(Context context, boolean dismissed) {
        return writeBoolean(context, PREF_KEY_WARNING_DISMISSED, dismissed);
    }

    public static int readFrost(SharedPreferences preferences) {
        return clamp(readInt(preferences, PREF_KEY_FROST, DEFAULT_FROST), MIN_PERCENT, MAX_PERCENT);
    }

    public static boolean writeFrost(Context context, int value) {
        return writeInt(context, PREF_KEY_FROST, clamp(value, MIN_PERCENT, MAX_PERCENT));
    }

    public static int readBackdropOpacity(SharedPreferences preferences) {
        return clamp(readInt(preferences, PREF_KEY_BACKDROP_OPACITY, DEFAULT_BACKDROP_OPACITY),
                MIN_PERCENT, MAX_PERCENT);
    }

    public static boolean writeBackdropOpacity(Context context, int value) {
        return writeInt(context, PREF_KEY_BACKDROP_OPACITY, clamp(value, MIN_PERCENT, MAX_PERCENT));
    }

    public static boolean readPopupOpacityEnabled(SharedPreferences preferences) {
        return readBoolean(preferences, PREF_KEY_POPUP_OPACITY_ENABLED, DEFAULT_POPUP_OPACITY_ENABLED);
    }

    public static boolean writePopupOpacityEnabled(Context context, boolean enabled) {
        return writeBoolean(context, PREF_KEY_POPUP_OPACITY_ENABLED, enabled);
    }

    public static int readPopupOpacity(SharedPreferences preferences) {
        return clamp(readInt(preferences, PREF_KEY_POPUP_OPACITY, DEFAULT_POPUP_OPACITY),
                MIN_PERCENT, MAX_PERCENT);
    }

    public static boolean writePopupOpacity(Context context, int value) {
        return writeInt(context, PREF_KEY_POPUP_OPACITY, clamp(value, MIN_PERCENT, MAX_PERCENT));
    }

    public static int readThickness(SharedPreferences preferences) {
        return clamp(readInt(preferences, PREF_KEY_THICKNESS, DEFAULT_THICKNESS), MIN_PERCENT, MAX_PERCENT);
    }

    public static boolean writeThickness(Context context, int value) {
        return writeInt(context, PREF_KEY_THICKNESS, clamp(value, MIN_PERCENT, MAX_PERCENT));
    }

    public static int readDepth(SharedPreferences preferences) {
        return clamp(readInt(preferences, PREF_KEY_DEPTH, DEFAULT_DEPTH), MIN_PERCENT, MAX_PERCENT);
    }

    public static boolean writeDepth(Context context, int value) {
        return writeInt(context, PREF_KEY_DEPTH, clamp(value, MIN_PERCENT, MAX_PERCENT));
    }

    public static int readRefraction(SharedPreferences preferences) {
        return clamp(readInt(preferences, PREF_KEY_REFRACTION, DEFAULT_REFRACTION), MIN_PERCENT, MAX_PERCENT);
    }

    public static boolean writeRefraction(Context context, int value) {
        return writeInt(context, PREF_KEY_REFRACTION, clamp(value, MIN_PERCENT, MAX_PERCENT));
    }

    public static int readPressSquish(SharedPreferences preferences) {
        return clamp(readInt(preferences, PREF_KEY_PRESS_SQUISH, DEFAULT_PRESS_SQUISH), MIN_PERCENT, MAX_PERCENT);
    }

    public static boolean writePressSquish(Context context, int value) {
        return writeInt(context, PREF_KEY_PRESS_SQUISH, clamp(value, MIN_PERCENT, MAX_PERCENT));
    }

    public static boolean readDenseGrid(SharedPreferences preferences) {
        return readBoolean(preferences, PREF_KEY_DENSE_GRID, DEFAULT_DENSE_GRID);
    }

    public static boolean writeDenseGrid(Context context, boolean enabled) {
        return writeBoolean(context, PREF_KEY_DENSE_GRID, enabled);
    }

    public static boolean resetToDefaults(Context context) {
        if (context == null) return false;
        SharedPreferences prefs = GboardPatchesSettings.preferences(context);
        if (prefs == null) return false;
        boolean ok = prefs.edit()
                .putInt(PREF_KEY_EDGE_INTENSITY, DEFAULT_EDGE_INTENSITY)
                .putInt(PREF_KEY_TINT_INTENSITY, DEFAULT_TINT_INTENSITY)
                .putInt(PREF_KEY_DISPERSION, DEFAULT_DISPERSION)
                .putBoolean(PREF_KEY_LENS_ENABLED, DEFAULT_LENS_ENABLED)
                .putBoolean(PREF_KEY_JELLY_ENABLED, DEFAULT_JELLY_ENABLED)
                .putBoolean(PREF_KEY_TILT_LIGHT_ENABLED, DEFAULT_TILT_LIGHT_ENABLED)
                .putBoolean(PREF_KEY_RELEASE_CLICK, DEFAULT_RELEASE_CLICK)
                .putInt(PREF_KEY_RELEASE_CLICK_STRENGTH, DEFAULT_RELEASE_CLICK_STRENGTH)
                .putBoolean(PREF_KEY_TRANSLATE_GLOW, DEFAULT_TRANSLATE_GLOW)
                .putBoolean(PREF_KEY_WARNING_DISMISSED, false)
                .putInt(PREF_KEY_FROST, DEFAULT_FROST)
                .putInt(PREF_KEY_BACKDROP_OPACITY, DEFAULT_BACKDROP_OPACITY)
                .putBoolean(PREF_KEY_POPUP_OPACITY_ENABLED, DEFAULT_POPUP_OPACITY_ENABLED)
                .putInt(PREF_KEY_POPUP_OPACITY, DEFAULT_POPUP_OPACITY)
                .putInt(PREF_KEY_THICKNESS, DEFAULT_THICKNESS)
                .putInt(PREF_KEY_DEPTH, DEFAULT_DEPTH)
                .putInt(PREF_KEY_REFRACTION, DEFAULT_REFRACTION)
                .putInt(PREF_KEY_PRESS_SQUISH, DEFAULT_PRESS_SQUISH)
                .putBoolean(PREF_KEY_DENSE_GRID, DEFAULT_DENSE_GRID)
                .commit();
        if (ok) {
            CONFIG_VERSION.incrementAndGet();
        }
        return ok;
    }

    public static void ensureDefaults(SharedPreferences preferences) {
        if (preferences == null) return;
        SharedPreferences.Editor editor = preferences.edit();
        boolean changed = false;
        if (!preferences.contains(PREF_KEY_TUNED_V20)) {
            editor.putInt(PREF_KEY_EDGE_INTENSITY, DEFAULT_EDGE_INTENSITY)
                    .putInt(PREF_KEY_TINT_INTENSITY, DEFAULT_TINT_INTENSITY)
                    .putInt(PREF_KEY_DISPERSION, DEFAULT_DISPERSION)
                    .putInt(PREF_KEY_FROST, DEFAULT_FROST)
                    .putInt(PREF_KEY_BACKDROP_OPACITY, DEFAULT_BACKDROP_OPACITY)
                    .putBoolean(PREF_KEY_POPUP_OPACITY_ENABLED, DEFAULT_POPUP_OPACITY_ENABLED)
                    .putInt(PREF_KEY_POPUP_OPACITY, DEFAULT_POPUP_OPACITY)
                    .putInt(PREF_KEY_THICKNESS, DEFAULT_THICKNESS)
                    .putInt(PREF_KEY_DEPTH, DEFAULT_DEPTH)
                    .putInt(PREF_KEY_REFRACTION, DEFAULT_REFRACTION)
                    .putInt(PREF_KEY_PRESS_SQUISH, DEFAULT_PRESS_SQUISH)
                    .putBoolean(PREF_KEY_TUNED_V20, true);
            changed = true;
        }
        if (!preferences.contains(PREF_KEY_ENABLED)) { editor.putBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED); changed = true; }
        if (!preferences.contains(PREF_KEY_EDGE_INTENSITY)) { editor.putInt(PREF_KEY_EDGE_INTENSITY, DEFAULT_EDGE_INTENSITY); changed = true; }
        if (!preferences.contains(PREF_KEY_TINT_INTENSITY)) { editor.putInt(PREF_KEY_TINT_INTENSITY, DEFAULT_TINT_INTENSITY); changed = true; }
        if (!preferences.contains(PREF_KEY_DISPERSION)) { editor.putInt(PREF_KEY_DISPERSION, DEFAULT_DISPERSION); changed = true; }
        if (!preferences.contains(PREF_KEY_LENS_ENABLED)) { editor.putBoolean(PREF_KEY_LENS_ENABLED, DEFAULT_LENS_ENABLED); changed = true; }
        if (!preferences.contains(PREF_KEY_JELLY_ENABLED)) { editor.putBoolean(PREF_KEY_JELLY_ENABLED, DEFAULT_JELLY_ENABLED); changed = true; }
        if (!preferences.contains(PREF_KEY_TILT_LIGHT_ENABLED)) { editor.putBoolean(PREF_KEY_TILT_LIGHT_ENABLED, DEFAULT_TILT_LIGHT_ENABLED); changed = true; }
        if (!preferences.contains(PREF_KEY_RELEASE_CLICK)) { editor.putBoolean(PREF_KEY_RELEASE_CLICK, DEFAULT_RELEASE_CLICK); changed = true; }
        if (!preferences.contains(PREF_KEY_RELEASE_CLICK_STRENGTH)) { editor.putInt(PREF_KEY_RELEASE_CLICK_STRENGTH, DEFAULT_RELEASE_CLICK_STRENGTH); changed = true; }
        if (!preferences.contains(PREF_KEY_TRANSLATE_GLOW)) { editor.putBoolean(PREF_KEY_TRANSLATE_GLOW, DEFAULT_TRANSLATE_GLOW)
                .putBoolean(PREF_KEY_WARNING_DISMISSED, false); changed = true; }
        if (!preferences.contains(PREF_KEY_FROST)) { editor.putInt(PREF_KEY_FROST, DEFAULT_FROST); changed = true; }
        if (!preferences.contains(PREF_KEY_BACKDROP_OPACITY)) { editor.putInt(PREF_KEY_BACKDROP_OPACITY, DEFAULT_BACKDROP_OPACITY); changed = true; }
        if (!preferences.contains(PREF_KEY_POPUP_OPACITY_ENABLED)) { editor.putBoolean(PREF_KEY_POPUP_OPACITY_ENABLED, DEFAULT_POPUP_OPACITY_ENABLED); changed = true; }
        if (!preferences.contains(PREF_KEY_POPUP_OPACITY)) { editor.putInt(PREF_KEY_POPUP_OPACITY, DEFAULT_POPUP_OPACITY); changed = true; }
        if (!preferences.contains(PREF_KEY_THICKNESS)) { editor.putInt(PREF_KEY_THICKNESS, DEFAULT_THICKNESS); changed = true; }
        if (!preferences.contains(PREF_KEY_DEPTH)) { editor.putInt(PREF_KEY_DEPTH, DEFAULT_DEPTH); changed = true; }
        if (!preferences.contains(PREF_KEY_REFRACTION)) { editor.putInt(PREF_KEY_REFRACTION, DEFAULT_REFRACTION); changed = true; }
        if (!preferences.contains(PREF_KEY_PRESS_SQUISH)) { editor.putInt(PREF_KEY_PRESS_SQUISH, DEFAULT_PRESS_SQUISH); changed = true; }
        if (!preferences.contains(PREF_KEY_DENSE_GRID)) { editor.putBoolean(PREF_KEY_DENSE_GRID, DEFAULT_DENSE_GRID); changed = true; }
        if (changed) {
            editor.apply();
        }
    }

    private static boolean readBoolean(SharedPreferences preferences, String key, boolean fallback) {
        if (preferences == null) return fallback;
        Object raw = preferences.getAll().get(key);
        if (raw instanceof Boolean value) return value;
        if (raw instanceof String text) {
            if ("true".equalsIgnoreCase(text)) return true;
            if ("false".equalsIgnoreCase(text)) return false;
        }
        return fallback;
    }

    private static boolean writeBoolean(Context context, String key, boolean value) {
        if (context == null) return false;
        SharedPreferences prefs = GboardPatchesSettings.preferences(context);
        boolean ok = prefs != null && prefs.edit().putBoolean(key, value).commit();
        if (ok) {
            CONFIG_VERSION.incrementAndGet();
        }
        return ok;
    }

    private static int readInt(SharedPreferences preferences, String key, int fallback) {
        if (preferences == null) return fallback;
        Object raw = preferences.getAll().get(key);
        if (raw instanceof Number number) return number.intValue();
        try {
            return Integer.parseInt(String.valueOf(raw));
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static boolean writeInt(Context context, String key, int value) {
        if (context == null) return false;
        SharedPreferences prefs = GboardPatchesSettings.preferences(context);
        boolean ok = prefs != null && prefs.edit().putInt(key, value).commit();
        if (ok) {
            CONFIG_VERSION.incrementAndGet();
        }
        return ok;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
