package dev.jason.gboardpatches.extension.frostedglass;

import android.content.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

public final class GboardFrostedGlassSettings {
    public static final String PREF_KEY_ENABLED = "pref_frosted_glass_enabled", PREF_KEY_BLUR_RADIUS_PX = "pref_frosted_glass_blur_radius_px";
    public static final String PREF_KEY_TRANSPARENCY_MODE = "pref_frosted_glass_transparency_mode", PREF_KEY_CUSTOM_OPACITY = "pref_frosted_glass_custom_opacity";
    public static final String PREF_KEY_KEY_TRANSPARENCY_MODE = "pref_frosted_glass_key_transparency_mode", PREF_KEY_KEY_CUSTOM_OPACITY = "pref_frosted_glass_key_custom_opacity";
    public static final String PREF_KEY_DAY_OVERRIDE_ENABLED = "pref_frosted_glass_day_override_enabled", PREF_KEY_DAY_TRANSPARENCY_MODE = "pref_frosted_glass_day_transparency_mode";
    public static final String PREF_KEY_DAY_CUSTOM_OPACITY = "pref_frosted_glass_day_custom_opacity", PREF_KEY_DAY_KEY_TRANSPARENCY_MODE = "pref_frosted_glass_day_key_transparency_mode";
    public static final String PREF_KEY_DAY_KEY_CUSTOM_OPACITY = "pref_frosted_glass_day_key_custom_opacity", PREF_KEY_SEAMLESS_NAV_BAR_ENABLED = "pref_seamless_nav_bar_enabled";
    public static final boolean DEFAULT_SEAMLESS_NAV_BAR_ENABLED = true, DEFAULT_ENABLED = false, DEFAULT_DAY_OVERRIDE_ENABLED = false;
    public static final String TRANSPARENCY_MODE_THEME = "theme", TRANSPARENCY_MODE_CUSTOM = "custom";
    public static final int DEFAULT_BLUR_STRENGTH = 20, DEFAULT_CUSTOM_OPACITY = 20, DEFAULT_DAY_CUSTOM_OPACITY = 15, MIN_BLUR_STRENGTH = 1, MAX_BLUR_STRENGTH = 100, MIN_BLUR_RADIUS_PX = 1, MAX_BLUR_RADIUS_PX = 160;
    private static final String PREF_KEY_HEADER_ALPHA = "pref_frosted_glass_header_alpha", PREF_KEY_BODY_ALPHA = "pref_frosted_glass_body_alpha", PREF_KEY_KEYTOP_ALPHA = "pref_frosted_glass_keytop_alpha";

    private GboardFrostedGlassSettings() {}
    public static boolean readEnabled(SharedPreferences p) { return readBool(p, PREF_KEY_ENABLED, DEFAULT_ENABLED); }
    public static boolean readDayOverrideEnabled(SharedPreferences p) { return readBool(p, PREF_KEY_DAY_OVERRIDE_ENABLED, DEFAULT_DAY_OVERRIDE_ENABLED); }
    public static boolean readSeamlessNavBarEnabled(SharedPreferences p) { return readBool(p, PREF_KEY_SEAMLESS_NAV_BAR_ENABLED, DEFAULT_SEAMLESS_NAV_BAR_ENABLED); }
    public static int readBlurStrength(SharedPreferences p) {
        if (p == null) return DEFAULT_BLUR_STRENGTH;
        try { Object r = p.getAll().get(PREF_KEY_BLUR_RADIUS_PX); return sanitizeBlurStrength(r instanceof Number n ? n.intValue() : Integer.parseInt(String.valueOf(r))); }
        catch (Throwable ignored) { return DEFAULT_BLUR_STRENGTH; }
    }
    public static String readTransparencyMode(SharedPreferences p) {
        return p != null && TRANSPARENCY_MODE_CUSTOM.equals(p.getString(PREF_KEY_TRANSPARENCY_MODE, TRANSPARENCY_MODE_THEME)) ? TRANSPARENCY_MODE_CUSTOM : TRANSPARENCY_MODE_THEME;
    }
    public static String readKeyTransparencyMode(SharedPreferences p) { return readMode(p, PREF_KEY_KEY_TRANSPARENCY_MODE); }
    public static String readDayTransparencyMode(SharedPreferences p) { return readMode(p, PREF_KEY_DAY_TRANSPARENCY_MODE); }
    public static String readDayKeyTransparencyMode(SharedPreferences p) { return readMode(p, PREF_KEY_DAY_KEY_TRANSPARENCY_MODE); }
    public static int readCustomOpacity(SharedPreferences p) { return readOpacity(p, PREF_KEY_CUSTOM_OPACITY, DEFAULT_CUSTOM_OPACITY); }
    public static int readKeyCustomOpacity(SharedPreferences p) { return readOpacity(p, PREF_KEY_KEY_CUSTOM_OPACITY, DEFAULT_CUSTOM_OPACITY); }
    public static int readDayCustomOpacity(SharedPreferences p) { return readOpacity(p, PREF_KEY_DAY_CUSTOM_OPACITY, DEFAULT_DAY_CUSTOM_OPACITY); }
    public static int readDayKeyCustomOpacity(SharedPreferences p) { return readOpacity(p, PREF_KEY_DAY_KEY_CUSTOM_OPACITY, DEFAULT_DAY_CUSTOM_OPACITY); }
    public static int sanitizeOpacity(int v) { return Math.max(0, Math.min(100, v)); }
    public static int sanitizeBlurStrength(int v) { return Math.max(MIN_BLUR_STRENGTH, Math.min(MAX_BLUR_STRENGTH, v)); }
    public static int blurStrengthToRadiusPx(int value) {
        return Math.round(MIN_BLUR_RADIUS_PX + (sanitizeBlurStrength(value) - MIN_BLUR_STRENGTH) * ((float) (MAX_BLUR_RADIUS_PX - MIN_BLUR_RADIUS_PX) / (MAX_BLUR_STRENGTH - MIN_BLUR_STRENGTH)));
    }

    public static void ensureDefaults(SharedPreferences p) {
        if (p == null) return; SharedPreferences.Editor ed = p.edit(); boolean dirty = false;
        if (!p.contains(PREF_KEY_ENABLED)) {
            ed.putBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED).putString(PREF_KEY_BLUR_RADIUS_PX, Integer.toString(DEFAULT_BLUR_STRENGTH))
                    .putString(PREF_KEY_TRANSPARENCY_MODE, TRANSPARENCY_MODE_THEME).putInt(PREF_KEY_CUSTOM_OPACITY, DEFAULT_CUSTOM_OPACITY); dirty = true;
        } else if (!p.contains(PREF_KEY_BLUR_RADIUS_PX)) { ed.putString(PREF_KEY_BLUR_RADIUS_PX, Integer.toString(DEFAULT_BLUR_STRENGTH)); dirty = true; }
        for (String k : new String[] {PREF_KEY_TRANSPARENCY_MODE, PREF_KEY_KEY_TRANSPARENCY_MODE}) if (!p.contains(k)) { ed.putString(k, TRANSPARENCY_MODE_THEME); dirty = true; }
        for (String k : new String[] {PREF_KEY_CUSTOM_OPACITY, PREF_KEY_KEY_CUSTOM_OPACITY}) if (!p.contains(k)) { ed.putInt(k, DEFAULT_CUSTOM_OPACITY); dirty = true; }
        if (dirty) ed.apply();
    }

    public static boolean writeEnabled(Context c, boolean v) { return c != null && editor(c).putBoolean(PREF_KEY_ENABLED, v).commit(); }
    public static boolean writeBlurStrength(Context c, int s) { return c != null && editor(c).putString(PREF_KEY_BLUR_RADIUS_PX, Integer.toString(sanitizeBlurStrength(s))).commit(); }
    public static boolean writeTransparencyMode(Context c, String m) { return writeMode(c, PREF_KEY_TRANSPARENCY_MODE, m); }
    public static boolean writeKeyTransparencyMode(Context c, String m) { return writeMode(c, PREF_KEY_KEY_TRANSPARENCY_MODE, m); }
    public static boolean writeCustomOpacity(Context c, int o) { return writeOpacity(c, PREF_KEY_CUSTOM_OPACITY, o); }
    public static boolean writeKeyCustomOpacity(Context c, int o) { return writeOpacity(c, PREF_KEY_KEY_CUSTOM_OPACITY, o); }
    public static boolean writeDayOverrideEnabled(Context c, boolean v) { return c != null && editor(c).putBoolean(PREF_KEY_DAY_OVERRIDE_ENABLED, v).commit(); }
    public static boolean writeDayTransparencyMode(Context c, String m) { return writeMode(c, PREF_KEY_DAY_TRANSPARENCY_MODE, m); }
    public static boolean writeDayCustomOpacity(Context c, int o) { return writeOpacity(c, PREF_KEY_DAY_CUSTOM_OPACITY, o); }
    public static boolean writeDayKeyTransparencyMode(Context c, String m) { return writeMode(c, PREF_KEY_DAY_KEY_TRANSPARENCY_MODE, m); }
    public static boolean writeDayKeyCustomOpacity(Context c, int o) { return writeOpacity(c, PREF_KEY_DAY_KEY_CUSTOM_OPACITY, o); }
    public static boolean writeSeamlessNavBarEnabled(Context c, boolean v) { return c != null && editor(c).putBoolean(PREF_KEY_SEAMLESS_NAV_BAR_ENABLED, v).commit(); }

    private static boolean readBool(SharedPreferences p, String k, boolean def) {
        Object r = p == null ? null : p.getAll().get(k);
        if (r instanceof Boolean b) return b;
        if (r instanceof String s) { if ("true".equalsIgnoreCase(s)) return true; if ("false".equalsIgnoreCase(s)) return false; }
        return def;
    }
    private static String readMode(SharedPreferences p, String k) { return p != null && TRANSPARENCY_MODE_CUSTOM.equals(p.getAll().get(k)) ? TRANSPARENCY_MODE_CUSTOM : TRANSPARENCY_MODE_THEME; }
    private static int readOpacity(SharedPreferences p, String k, int fb) {
        if (p == null) return fb;
        try { Object r = p.getAll().get(k); return sanitizeOpacity(r instanceof Number n ? n.intValue() : Integer.parseInt(String.valueOf(r))); } catch (Throwable ignored) { return fb; }
    }
    private static boolean writeMode(Context c, String k, String m) {
        return c != null && editor(c).putString(k, TRANSPARENCY_MODE_CUSTOM.equals(m) ? TRANSPARENCY_MODE_CUSTOM : TRANSPARENCY_MODE_THEME).commit();
    }
    private static boolean writeOpacity(Context c, String k, int opacity) {
        if (c == null) return false; SharedPreferences.Editor ed = editor(c).putInt(k, sanitizeOpacity(opacity));
        if (PREF_KEY_CUSTOM_OPACITY.equals(k)) {
            String alpha = Integer.toString(Math.round((100 - sanitizeOpacity(opacity)) * 255f / 100f));
            ed.putString(PREF_KEY_HEADER_ALPHA, alpha).putString(PREF_KEY_BODY_ALPHA, alpha).putString(PREF_KEY_KEYTOP_ALPHA, alpha);
        }
        return ed.commit();
    }
    private static SharedPreferences.Editor editor(Context c) { return GboardPatchesSettings.preferences(c).edit(); }
}
