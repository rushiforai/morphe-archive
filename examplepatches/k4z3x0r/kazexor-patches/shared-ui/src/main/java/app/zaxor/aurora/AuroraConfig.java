package app.zaxor.aurora;

import android.app.ActivityManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Persistent appearance, motion, adaptive visual performance, and productivity (Favorites / Recents)
 * configuration for the shared Aurora X0R futuristic UI engine across all patched applications.
 *
 * <p>Uses a dedicated private {@link SharedPreferences} file ({@code zaxor_aurora_ui_prefs}) so it
 * never collides with host-app or security-sensitive preferences, paired with a thread-safe in-memory
 * mirror for lock-free UI reads and pure-JVM unit tests.
 */
public final class AuroraConfig {
    public static final String PREFS_NAME = "zaxor_aurora_ui_prefs";
    public static final int JSON_SCHEMA_VERSION = 1;
    public static final int MAX_IMPORT_CHARS = 32_768;
    public static final int MAX_FAVORITES = 64;
    public static final int MAX_RECENTS = 16;

    // Adaptive visual performance modes (§8).
    public static final int PERF_ULTRA = 0;
    public static final int PERF_BALANCED = 1;
    public static final int PERF_PERFORMANCE = 2;
    public static final int PERF_MINIMAL = 3;
    public static final int PERF_CUSTOM = 4;

    // 14 built-in futuristic theme presets (§5).
    public static final int THEME_SYSTEM_AURORA = 0;
    public static final int THEME_APP_SIGNATURE = 1;
    public static final int THEME_AURORA_COSMOS = 2;
    public static final int THEME_AMOLED_OBSIDIAN = 3;
    public static final int THEME_FROSTED_DARK = 4;
    public static final int THEME_FROSTED_LIGHT = 5;
    public static final int THEME_CYBER_NEON = 6;
    public static final int THEME_HOLOGRAPHIC = 7;
    public static final int THEME_LUXURY_GOLD = 8;
    public static final int THEME_VIBRANT_SPECTRUM = 9;
    public static final int THEME_PASTEL_LIGHT = 10;
    public static final int THEME_MINIMAL_MONO = 11;
    public static final int THEME_SOLAR_LIGHT_GLASS = 12;
    public static final int THEME_NORDIC_FROST = 13;
    public static final int THEME_COUNT = 14;

    // Surface override modes.
    public static final int SURFACE_AUTO = 0;
    public static final int SURFACE_DARK = 1;
    public static final int SURFACE_LIGHT = 2;
    public static final int SURFACE_AMOLED = 3;

    // Density modes.
    public static final int DENSITY_COMPACT = 0;
    public static final int DENSITY_COMFORTABLE = 1;
    public static final int DENSITY_SPACIOUS = 2;

    // Icon medallion styles.
    public static final int ICON_SQUIRCLE_GLOW = 0;
    public static final int ICON_CIRCLE_FILL = 1;
    public static final int ICON_OUTLINE_MINIMAL = 2;
    public static final int ICON_HOLOGRAPHIC = 3;

    // Motion intensity.
    public static final int MOTION_OFF = 0;
    public static final int MOTION_SUBTLE = 1;
    public static final int MOTION_EXPRESSIVE = 2;

    // Preference keys.
    public static final String KEY_PERF_MODE = "aurora_perf_mode";
    public static final String KEY_THEME_PRESET = "aurora_theme_preset";
    public static final String KEY_SURFACE_MODE = "aurora_surface_mode";
    public static final String KEY_MATERIAL_YOU = "aurora_material_you";
    public static final String KEY_CUSTOM_ACCENT = "aurora_custom_accent";
    public static final String KEY_CUSTOM_SECONDARY = "aurora_custom_secondary";
    public static final String KEY_CUSTOM_BG = "aurora_custom_bg";
    public static final String KEY_CUSTOM_SURFACE = "aurora_custom_surface";
    public static final String KEY_TRANSPARENCY_PCT = "aurora_transparency_pct";
    public static final String KEY_GLASS_PCT = "aurora_glass_pct";
    public static final String KEY_BLUR_DP = "aurora_blur_dp";
    public static final String KEY_GLOW_PCT = "aurora_glow_pct";
    public static final String KEY_SHADOW_PCT = "aurora_shadow_pct";
    public static final String KEY_CORNER_RADIUS_DP = "aurora_corner_radius_dp";
    public static final String KEY_DENSITY = "aurora_density";
    public static final String KEY_ICON_STYLE = "aurora_icon_style";
    public static final String KEY_MOTION_SPEED_PCT = "aurora_motion_speed_pct";
    public static final String KEY_MOTION_INTENSITY = "aurora_motion_intensity";
    public static final String KEY_AMBIENT_EFFECTS = "aurora_ambient_effects";
    public static final String KEY_HAPTICS = "aurora_haptics";
    public static final String KEY_HIGH_REFRESH = "aurora_high_refresh";
    public static final String KEY_FAVORITES = "aurora_favorites";
    public static final String KEY_RECENTS = "aurora_recents";
    public static final String KEY_LANGUAGE_MODE = "aurora_language_mode";

    private static final ConcurrentHashMap<String, Object> MEM = new ConcurrentHashMap<>();
    private static volatile boolean hydrated;

    public int perfMode = PERF_BALANCED;
    public int themePreset = THEME_APP_SIGNATURE;
    public int surfaceMode = SURFACE_AUTO;
    public boolean materialYou = false;
    public int customAccent = 0;
    public int customSecondary = 0;
    public int customBg = 0;
    public int customSurface = 0;
    public int transparencyPct = 14;
    public int glassPct = 68;
    public int blurDp = 12;
    public int glowPct = 55;
    public int shadowPct = 50;
    public int cornerRadiusDp = 20;
    public int density = DENSITY_COMFORTABLE;
    public int iconStyle = ICON_SQUIRCLE_GLOW;
    public int motionSpeedPct = 100;
    public int motionIntensity = MOTION_EXPRESSIVE;
    public boolean ambientEffects = true;
    public boolean haptics = true;
    public boolean highRefreshRate = true;

    public AuroraConfig() { }

    public AuroraConfig copy() {
        AuroraConfig c = new AuroraConfig();
        c.perfMode = perfMode;
        c.themePreset = themePreset;
        c.surfaceMode = surfaceMode;
        c.materialYou = materialYou;
        c.customAccent = customAccent;
        c.customSecondary = customSecondary;
        c.customBg = customBg;
        c.customSurface = customSurface;
        c.transparencyPct = transparencyPct;
        c.glassPct = glassPct;
        c.blurDp = blurDp;
        c.glowPct = glowPct;
        c.shadowPct = shadowPct;
        c.cornerRadiusDp = cornerRadiusDp;
        c.density = density;
        c.iconStyle = iconStyle;
        c.motionSpeedPct = motionSpeedPct;
        c.motionIntensity = motionIntensity;
        c.ambientEffects = ambientEffects;
        c.haptics = haptics;
        c.highRefreshRate = highRefreshRate;
        return c;
    }

    /** Applies the preset defaults of an Adaptive Performance Mode to effective runtime values. */
    public int effectiveTransparencyPct() {
        switch (perfMode) {
            case PERF_ULTRA: return 18;
            case PERF_BALANCED: return 12;
            case PERF_PERFORMANCE: return 4;
            case PERF_MINIMAL: return 0;
            default: return clamp(transparencyPct, 0, 40);
        }
    }

    public int effectiveGlassPct() {
        switch (perfMode) {
            case PERF_ULTRA: return 92;
            case PERF_BALANCED: return 68;
            case PERF_PERFORMANCE: return 28;
            case PERF_MINIMAL: return 0;
            default: return clamp(glassPct, 0, 100);
        }
    }

    public int effectiveBlurDp() {
        switch (perfMode) {
            case PERF_ULTRA: return 18;
            case PERF_BALANCED: return 10;
            case PERF_PERFORMANCE: return 0;
            case PERF_MINIMAL: return 0;
            default: return clamp(blurDp, 0, 24);
        }
    }

    public int effectiveGlowPct() {
        switch (perfMode) {
            case PERF_ULTRA: return 85;
            case PERF_BALANCED: return 52;
            case PERF_PERFORMANCE: return 15;
            case PERF_MINIMAL: return 0;
            default: return clamp(glowPct, 0, 100);
        }
    }

    public int effectiveShadowPct() {
        switch (perfMode) {
            case PERF_ULTRA: return 75;
            case PERF_BALANCED: return 48;
            case PERF_PERFORMANCE: return 18;
            case PERF_MINIMAL: return 0;
            default: return clamp(shadowPct, 0, 100);
        }
    }

    public int effectiveMotionSpeedPct() {
        switch (perfMode) {
            case PERF_ULTRA: return 100;
            case PERF_BALANCED: return 110;
            case PERF_PERFORMANCE: return 150;
            case PERF_MINIMAL: return 0;
            default: return normalizeMotionSpeed(motionSpeedPct);
        }
    }

    public int effectiveMotionIntensity() {
        switch (perfMode) {
            case PERF_ULTRA: return MOTION_EXPRESSIVE;
            case PERF_BALANCED: return MOTION_EXPRESSIVE;
            case PERF_PERFORMANCE: return MOTION_SUBTLE;
            case PERF_MINIMAL: return MOTION_OFF;
            default: return clamp(motionIntensity, MOTION_OFF, MOTION_EXPRESSIVE);
        }
    }

    public boolean effectiveAmbientEnabled() {
        switch (perfMode) {
            case PERF_ULTRA: return true;
            case PERF_BALANCED: return true;
            case PERF_PERFORMANCE: return false;
            case PERF_MINIMAL: return false;
            default: return ambientEffects;
        }
    }

    public boolean isAgslShaderEligible() {
        return perfMode == PERF_ULTRA || (perfMode == PERF_CUSTOM && ambientEffects && effectiveGlassPct() >= 50);
    }

    /**
     * Picks the default visual performance profile when the user has not explicitly saved one:
     * automatically prefers {@link #PERF_PERFORMANCE} on Android 7.x (API 24–25) or low-RAM devices
     * so legacy hardware stays smooth while modern devices enjoy {@link #PERF_BALANCED}.
     */
    public static int defaultPerfModeForDevice(int sdkInt, boolean isLowRamDevice) {
        if (isLowRamDevice || (sdkInt > 0 && sdkInt < 26)) {
            return PERF_PERFORMANCE;
        }
        return PERF_BALANCED;
    }

    /** Human-readable Android platform release name covering Android 7.0 (API 24) through Android 18 (API 38). */
    public static String androidReleaseLabel(int sdkInt) {
        switch (sdkInt) {
            case 24: return "Android 7.0";
            case 25: return "Android 7.1";
            case 26: return "Android 8.0";
            case 27: return "Android 8.1";
            case 28: return "Android 9";
            case 29: return "Android 10";
            case 30: return "Android 11";
            case 31: return "Android 12";
            case 32: return "Android 12L";
            case 33: return "Android 13";
            case 34: return "Android 14";
            case 35: return "Android 15";
            case 36: return "Android 16";
            case 37: return "Android 17";
            case 38: return "Android 18";
            default: return sdkInt > 38 ? ("Android " + (sdkInt - 20)) : ("API " + sdkInt);
        }
    }

    private static boolean isLowRamDevice(Context context) {
        if (context == null) return false;
        try {
            ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            return am != null && am.isLowRamDevice();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static AuroraConfig load(Context context) {
        ensureHydrated(context);
        int defaultPerf = defaultPerfModeForDevice(Build.VERSION.SDK_INT, isLowRamDevice(context));
        AuroraConfig c = new AuroraConfig();
        c.perfMode = clamp(getInt(KEY_PERF_MODE, defaultPerf), PERF_ULTRA, PERF_CUSTOM);
        c.themePreset = clamp(getInt(KEY_THEME_PRESET, THEME_APP_SIGNATURE), 0, THEME_COUNT - 1);
        c.surfaceMode = clamp(getInt(KEY_SURFACE_MODE, SURFACE_AUTO), SURFACE_AUTO, SURFACE_AMOLED);
        c.materialYou = getBool(KEY_MATERIAL_YOU, false);
        c.customAccent = getInt(KEY_CUSTOM_ACCENT, 0);
        c.customSecondary = getInt(KEY_CUSTOM_SECONDARY, 0);
        c.customBg = getInt(KEY_CUSTOM_BG, 0);
        c.customSurface = getInt(KEY_CUSTOM_SURFACE, 0);
        c.transparencyPct = clamp(getInt(KEY_TRANSPARENCY_PCT, 14), 0, 40);
        c.glassPct = clamp(getInt(KEY_GLASS_PCT, 68), 0, 100);
        c.blurDp = clamp(getInt(KEY_BLUR_DP, 12), 0, 24);
        c.glowPct = clamp(getInt(KEY_GLOW_PCT, 55), 0, 100);
        c.shadowPct = clamp(getInt(KEY_SHADOW_PCT, 50), 0, 100);
        c.cornerRadiusDp = clamp(getInt(KEY_CORNER_RADIUS_DP, 20), 8, 28);
        c.density = clamp(getInt(KEY_DENSITY, DENSITY_COMFORTABLE), DENSITY_COMPACT, DENSITY_SPACIOUS);
        c.iconStyle = clamp(getInt(KEY_ICON_STYLE, ICON_SQUIRCLE_GLOW), ICON_SQUIRCLE_GLOW, ICON_HOLOGRAPHIC);
        c.motionSpeedPct = normalizeMotionSpeed(getInt(KEY_MOTION_SPEED_PCT, 100));
        c.motionIntensity = clamp(getInt(KEY_MOTION_INTENSITY, MOTION_EXPRESSIVE), MOTION_OFF, MOTION_EXPRESSIVE);
        c.ambientEffects = getBool(KEY_AMBIENT_EFFECTS, true);
        c.haptics = getBool(KEY_HAPTICS, true);
        c.highRefreshRate = getBool(KEY_HIGH_REFRESH, true);
        return c;
    }

    public void save(Context context) {
        MEM.put(KEY_PERF_MODE, clamp(perfMode, PERF_ULTRA, PERF_CUSTOM));
        MEM.put(KEY_THEME_PRESET, clamp(themePreset, 0, THEME_COUNT - 1));
        MEM.put(KEY_SURFACE_MODE, clamp(surfaceMode, SURFACE_AUTO, SURFACE_AMOLED));
        MEM.put(KEY_MATERIAL_YOU, materialYou);
        MEM.put(KEY_CUSTOM_ACCENT, customAccent);
        MEM.put(KEY_CUSTOM_SECONDARY, customSecondary);
        MEM.put(KEY_CUSTOM_BG, customBg);
        MEM.put(KEY_CUSTOM_SURFACE, customSurface);
        MEM.put(KEY_TRANSPARENCY_PCT, clamp(transparencyPct, 0, 40));
        MEM.put(KEY_GLASS_PCT, clamp(glassPct, 0, 100));
        MEM.put(KEY_BLUR_DP, clamp(blurDp, 0, 24));
        MEM.put(KEY_GLOW_PCT, clamp(glowPct, 0, 100));
        MEM.put(KEY_SHADOW_PCT, clamp(shadowPct, 0, 100));
        MEM.put(KEY_CORNER_RADIUS_DP, clamp(cornerRadiusDp, 8, 28));
        MEM.put(KEY_DENSITY, clamp(density, DENSITY_COMPACT, DENSITY_SPACIOUS));
        MEM.put(KEY_ICON_STYLE, clamp(iconStyle, ICON_SQUIRCLE_GLOW, ICON_HOLOGRAPHIC));
        MEM.put(KEY_MOTION_SPEED_PCT, normalizeMotionSpeed(motionSpeedPct));
        MEM.put(KEY_MOTION_INTENSITY, clamp(motionIntensity, MOTION_OFF, MOTION_EXPRESSIVE));
        MEM.put(KEY_AMBIENT_EFFECTS, ambientEffects);
        MEM.put(KEY_HAPTICS, haptics);
        MEM.put(KEY_HIGH_REFRESH, highRefreshRate);
        SharedPreferences sp = prefs(context);
        if (sp != null) {
            sp.edit()
                .putInt(KEY_PERF_MODE, (Integer) MEM.get(KEY_PERF_MODE))
                .putInt(KEY_THEME_PRESET, (Integer) MEM.get(KEY_THEME_PRESET))
                .putInt(KEY_SURFACE_MODE, (Integer) MEM.get(KEY_SURFACE_MODE))
                .putBoolean(KEY_MATERIAL_YOU, materialYou)
                .putInt(KEY_CUSTOM_ACCENT, customAccent)
                .putInt(KEY_CUSTOM_SECONDARY, customSecondary)
                .putInt(KEY_CUSTOM_BG, customBg)
                .putInt(KEY_CUSTOM_SURFACE, customSurface)
                .putInt(KEY_TRANSPARENCY_PCT, (Integer) MEM.get(KEY_TRANSPARENCY_PCT))
                .putInt(KEY_GLASS_PCT, (Integer) MEM.get(KEY_GLASS_PCT))
                .putInt(KEY_BLUR_DP, (Integer) MEM.get(KEY_BLUR_DP))
                .putInt(KEY_GLOW_PCT, (Integer) MEM.get(KEY_GLOW_PCT))
                .putInt(KEY_SHADOW_PCT, (Integer) MEM.get(KEY_SHADOW_PCT))
                .putInt(KEY_CORNER_RADIUS_DP, (Integer) MEM.get(KEY_CORNER_RADIUS_DP))
                .putInt(KEY_DENSITY, (Integer) MEM.get(KEY_DENSITY))
                .putInt(KEY_ICON_STYLE, (Integer) MEM.get(KEY_ICON_STYLE))
                .putInt(KEY_MOTION_SPEED_PCT, (Integer) MEM.get(KEY_MOTION_SPEED_PCT))
                .putInt(KEY_MOTION_INTENSITY, (Integer) MEM.get(KEY_MOTION_INTENSITY))
                .putBoolean(KEY_AMBIENT_EFFECTS, ambientEffects)
                .putBoolean(KEY_HAPTICS, haptics)
                .putBoolean(KEY_HIGH_REFRESH, highRefreshRate)
                .apply();
        }
    }

    public static void resetAppearance(Context context) {
        AuroraConfig fresh = new AuroraConfig();
        fresh.perfMode = defaultPerfModeForDevice(Build.VERSION.SDK_INT, isLowRamDevice(context));
        fresh.save(context);
    }

    /** Copies effective mode-derived values into raw fields before switching to PERF_CUSTOM. */
    public void snapshotEffectiveToCustom() {
        if (perfMode == PERF_CUSTOM) return;
        transparencyPct = effectiveTransparencyPct();
        glassPct = effectiveGlassPct();
        blurDp = effectiveBlurDp();
        glowPct = effectiveGlowPct();
        shadowPct = effectiveShadowPct();
        motionSpeedPct = effectiveMotionSpeedPct();
        motionIntensity = effectiveMotionIntensity();
        ambientEffects = effectiveAmbientEnabled();
        perfMode = PERF_CUSTOM;
    }

    /** Cycles quick surface look directly from the Hub header: Auto -> Dark -> AMOLED -> Light. */
    public static AuroraConfig cycleSurfaceMode(Context context) {
        AuroraConfig c = load(context);
        switch (c.surfaceMode) {
            case SURFACE_AUTO: c.surfaceMode = SURFACE_DARK; break;
            case SURFACE_DARK: c.surfaceMode = SURFACE_AMOLED; break;
            case SURFACE_AMOLED: c.surfaceMode = SURFACE_LIGHT; break;
            default: c.surfaceMode = SURFACE_AUTO; break;
        }
        c.save(context);
        return c;
    }

    // --- Favorites & Recents (per-app productivity state) ---

    public static boolean isValidFeatureId(String id) {
        if (id == null || id.isEmpty() || id.length() > 96) return false;
        for (int i = 0; i < id.length(); i++) {
            char ch = id.charAt(i);
            boolean ok = (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z')
                || (ch >= '0' && ch <= '9') || ch == '_' || ch == '-' || ch == '.';
            if (!ok) return false;
        }
        return true;
    }

    public static Set<String> getFavorites(Context context) {
        ensureHydrated(context);
        String raw = getString(KEY_FAVORITES, "");
        return parseCsvSet(raw, MAX_FAVORITES);
    }

    public static boolean isFavorite(Context context, String featureId) {
        return isValidFeatureId(featureId) && getFavorites(context).contains(featureId);
    }

    public static boolean toggleFavorite(Context context, String featureId) {
        if (!isValidFeatureId(featureId)) return false;
        LinkedHashSet<String> set = new LinkedHashSet<>(getFavorites(context));
        boolean added;
        if (set.contains(featureId)) {
            set.remove(featureId);
            added = false;
        } else {
            if (set.size() >= MAX_FAVORITES) {
                String first = set.iterator().next();
                set.remove(first);
            }
            set.add(featureId);
            added = true;
        }
        putString(context, KEY_FAVORITES, joinCsv(set));
        return added;
    }

    public static List<String> getRecents(Context context) {
        ensureHydrated(context);
        String raw = getString(KEY_RECENTS, "");
        return new ArrayList<>(parseCsvSet(raw, MAX_RECENTS));
    }

    public static void recordRecent(Context context, String featureId) {
        if (!isValidFeatureId(featureId)) return;
        List<String> list = getRecents(context);
        list.remove(featureId);
        list.add(0, featureId);
        while (list.size() > MAX_RECENTS) {
            list.remove(list.size() - 1);
        }
        putString(context, KEY_RECENTS, joinCsv(list));
    }

    // --- Portable JSON Export / Import (zero external dependencies) ---

    public static String exportJson(Context context) {
        return load(context).toJson();
    }

    public String toJson() {
        StringBuilder sb = new StringBuilder(512);
        sb.append("{\"format\":\"zaxor-aurora-ui\",\"schema\":").append(JSON_SCHEMA_VERSION);
        appendInt(sb, KEY_PERF_MODE, perfMode);
        appendInt(sb, KEY_THEME_PRESET, themePreset);
        appendInt(sb, KEY_SURFACE_MODE, surfaceMode);
        appendBool(sb, KEY_MATERIAL_YOU, materialYou);
        appendInt(sb, KEY_CUSTOM_ACCENT, customAccent);
        appendInt(sb, KEY_CUSTOM_SECONDARY, customSecondary);
        appendInt(sb, KEY_CUSTOM_BG, customBg);
        appendInt(sb, KEY_CUSTOM_SURFACE, customSurface);
        appendInt(sb, KEY_TRANSPARENCY_PCT, transparencyPct);
        appendInt(sb, KEY_GLASS_PCT, glassPct);
        appendInt(sb, KEY_BLUR_DP, blurDp);
        appendInt(sb, KEY_GLOW_PCT, glowPct);
        appendInt(sb, KEY_SHADOW_PCT, shadowPct);
        appendInt(sb, KEY_CORNER_RADIUS_DP, cornerRadiusDp);
        appendInt(sb, KEY_DENSITY, density);
        appendInt(sb, KEY_ICON_STYLE, iconStyle);
        appendInt(sb, KEY_MOTION_SPEED_PCT, motionSpeedPct);
        appendInt(sb, KEY_MOTION_INTENSITY, motionIntensity);
        appendBool(sb, KEY_AMBIENT_EFFECTS, ambientEffects);
        appendBool(sb, KEY_HAPTICS, haptics);
        appendBool(sb, KEY_HIGH_REFRESH, highRefreshRate);
        sb.append('}');
        return sb.toString();
    }

    /** Parses and strictly clamps a flat Aurora JSON payload without persisting (fail-closed on schema). */
    public static AuroraConfig parseJsonOrNull(String raw) {
        if (raw == null || raw.length() > MAX_IMPORT_CHARS) return null;
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return null;
        if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) return null;
        Map<String, String> flat = parseFlatJsonObject(trimmed);
        if (!"zaxor-aurora-ui".equals(flat.get("format"))) return null;
        int schema = parseInt(flat.get("schema"), -1);
        if (schema != JSON_SCHEMA_VERSION) return null;
        AuroraConfig c = new AuroraConfig();
        c.perfMode = clamp(parseInt(flat.get(KEY_PERF_MODE), PERF_BALANCED), PERF_ULTRA, PERF_CUSTOM);
        c.themePreset = clamp(parseInt(flat.get(KEY_THEME_PRESET), THEME_APP_SIGNATURE), 0, THEME_COUNT - 1);
        c.surfaceMode = clamp(parseInt(flat.get(KEY_SURFACE_MODE), SURFACE_AUTO), SURFACE_AUTO, SURFACE_AMOLED);
        c.materialYou = parseBool(flat.get(KEY_MATERIAL_YOU), false);
        c.customAccent = normalizeOpaqueOrZero(parseInt(flat.get(KEY_CUSTOM_ACCENT), 0));
        c.customSecondary = normalizeOpaqueOrZero(parseInt(flat.get(KEY_CUSTOM_SECONDARY), 0));
        c.customBg = normalizeOpaqueOrZero(parseInt(flat.get(KEY_CUSTOM_BG), 0));
        c.customSurface = normalizeOpaqueOrZero(parseInt(flat.get(KEY_CUSTOM_SURFACE), 0));
        c.transparencyPct = clamp(parseInt(flat.get(KEY_TRANSPARENCY_PCT), 14), 0, 40);
        c.glassPct = clamp(parseInt(flat.get(KEY_GLASS_PCT), 68), 0, 100);
        c.blurDp = clamp(parseInt(flat.get(KEY_BLUR_DP), 12), 0, 24);
        c.glowPct = clamp(parseInt(flat.get(KEY_GLOW_PCT), 55), 0, 100);
        c.shadowPct = clamp(parseInt(flat.get(KEY_SHADOW_PCT), 50), 0, 100);
        c.cornerRadiusDp = clamp(parseInt(flat.get(KEY_CORNER_RADIUS_DP), 20), 8, 28);
        c.density = clamp(parseInt(flat.get(KEY_DENSITY), DENSITY_COMFORTABLE), DENSITY_COMPACT, DENSITY_SPACIOUS);
        c.iconStyle = clamp(parseInt(flat.get(KEY_ICON_STYLE), ICON_SQUIRCLE_GLOW), ICON_SQUIRCLE_GLOW, ICON_HOLOGRAPHIC);
        c.motionSpeedPct = normalizeMotionSpeed(parseInt(flat.get(KEY_MOTION_SPEED_PCT), 100));
        c.motionIntensity = clamp(parseInt(flat.get(KEY_MOTION_INTENSITY), MOTION_EXPRESSIVE), MOTION_OFF, MOTION_EXPRESSIVE);
        c.ambientEffects = parseBool(flat.get(KEY_AMBIENT_EFFECTS), true);
        c.haptics = parseBool(flat.get(KEY_HAPTICS), true);
        c.highRefreshRate = parseBool(flat.get(KEY_HIGH_REFRESH), true);
        return c;
    }

    public static boolean importJson(Context context, String raw) {
        AuroraConfig parsed = parseJsonOrNull(raw);
        if (parsed == null) return false;
        parsed.save(context);
        return true;
    }

    public static boolean hasLanguageModeStored(Context context) {
        ensureHydrated(context);
        return MEM.containsKey(KEY_LANGUAGE_MODE);
    }

    public static String getLanguageMode(Context context) {
        ensureHydrated(context);
        return AuroraI18n.normalizeMode(getString(KEY_LANGUAGE_MODE, AuroraI18n.LANG_AUTO));
    }

    public static void setLanguageMode(Context context, String mode) {
        String norm = AuroraI18n.normalizeMode(mode);
        putString(context, KEY_LANGUAGE_MODE, norm);
        AuroraI18n.syncActiveLanguageMode(norm);
    }

    /** Clears in-memory cache for pure-JVM unit tests. */
    public static void clearForTests() {
        MEM.clear();
        hydrated = false;
    }

    public static String perfModeLabel(int mode, boolean vi) {
        return perfModeLabel(mode, AuroraI18n.resolveForAurora(vi));
    }

    public static String perfModeLabel(int mode, String lang) {
        String eff = AuroraI18n.resolveEffective(lang);
        switch (mode) {
            case PERF_ULTRA:
                return AuroraI18n.s(eff, AuroraGlobalStrings.K_PERF_ULTRA);
            case PERF_BALANCED:
                return AuroraI18n.s(eff, AuroraGlobalStrings.K_PERF_BALANCED);
            case PERF_PERFORMANCE:
                return AuroraI18n.s(eff, AuroraGlobalStrings.K_PERF_PERFORMANCE);
            case PERF_MINIMAL:
                return AuroraI18n.s(eff, AuroraGlobalStrings.K_PERF_MINIMAL);
            case PERF_CUSTOM:
                return AuroraI18n.s(eff, AuroraGlobalStrings.K_PERF_CUSTOM);
            default:
                return AuroraI18n.s(eff, AuroraGlobalStrings.K_PERF_BALANCED);
        }
    }

    public static String themePresetName(int preset, boolean vi) {
        return themePresetName(preset, AuroraI18n.resolveForAurora(vi));
    }

    public static String themePresetName(int preset, String lang) {
        String eff = AuroraI18n.resolveEffective(lang);
        switch (preset) {
            case THEME_SYSTEM_AURORA:
                return AuroraI18n.s(eff, AuroraGlobalStrings.K_THEME_SYSTEM_AURORA);
            case THEME_APP_SIGNATURE:
                return AuroraI18n.s(eff, AuroraGlobalStrings.K_THEME_APP_SIGNATURE);
            case THEME_AURORA_COSMOS:
                return AuroraI18n.s(eff, AuroraGlobalStrings.K_THEME_AURORA_COSMOS);
            case THEME_AMOLED_OBSIDIAN:
                return AuroraI18n.s(eff, AuroraGlobalStrings.K_THEME_AMOLED_OBSIDIAN);
            case THEME_FROSTED_DARK:
                return AuroraI18n.s(eff, AuroraGlobalStrings.K_THEME_FROSTED_DARK);
            case THEME_FROSTED_LIGHT:
                return AuroraI18n.s(eff, AuroraGlobalStrings.K_THEME_FROSTED_LIGHT);
            case THEME_CYBER_NEON:
                return AuroraI18n.s(eff, AuroraGlobalStrings.K_THEME_CYBER_NEON);
            case THEME_HOLOGRAPHIC:
                return AuroraI18n.s(eff, AuroraGlobalStrings.K_THEME_HOLOGRAPHIC);
            case THEME_LUXURY_GOLD:
                return AuroraI18n.s(eff, AuroraGlobalStrings.K_THEME_LUXURY_GOLD);
            case THEME_VIBRANT_SPECTRUM:
                return AuroraI18n.s(eff, AuroraGlobalStrings.K_THEME_VIBRANT_SPECTRUM);
            case THEME_PASTEL_LIGHT:
                return AuroraI18n.s(eff, AuroraGlobalStrings.K_THEME_PASTEL_LIGHT);
            case THEME_MINIMAL_MONO:
                return AuroraI18n.s(eff, AuroraGlobalStrings.K_THEME_MINIMAL_MONO);
            case THEME_SOLAR_LIGHT_GLASS:
                return AuroraI18n.s(eff, AuroraGlobalStrings.K_THEME_SOLAR_LIGHT);
            case THEME_NORDIC_FROST:
                return AuroraI18n.s(eff, AuroraGlobalStrings.K_THEME_NORDIC_FROST);
            default:
                return "Aurora";
        }
    }

    public static String formatHexRgb(int color) {
        return String.format(Locale.US, "#%06X", color & 0xFFFFFF);
    }

    public static int parseHexColorOrZero(String input) {
        if (input == null) return 0;
        String s = input.trim();
        if (s.startsWith("#")) s = s.substring(1);
        if (s.length() != 6) return 0;
        int rgb = 0;
        for (int i = 0; i < 6; i++) {
            char ch = s.charAt(i);
            int d;
            if (ch >= '0' && ch <= '9') d = ch - '0';
            else if (ch >= 'a' && ch <= 'f') d = 10 + (ch - 'a');
            else if (ch >= 'A' && ch <= 'F') d = 10 + (ch - 'A');
            else return 0;
            rgb = (rgb << 4) | d;
        }
        return 0xFF000000 | (rgb & 0xFFFFFF);
    }

    private static int normalizeOpaqueOrZero(int color) {
        return color == 0 ? 0 : (0xFF000000 | (color & 0xFFFFFF));
    }

    // --- Internals ---

    private static SharedPreferences prefs(Context context) {
        if (context == null) return null;
        try {
            Context app = context.getApplicationContext();
            return (app != null ? app : context).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void ensureHydrated(Context context) {
        if (hydrated || context == null) return;
        SharedPreferences sp = prefs(context);
        if (sp == null) return;
        try {
            Map<String, ?> all = sp.getAll();
            if (all != null) {
                for (Map.Entry<String, ?> e : all.entrySet()) {
                    if (e.getKey() != null && e.getValue() != null) {
                        MEM.putIfAbsent(e.getKey(), e.getValue());
                    }
                }
            }
            hydrated = true;
        } catch (Throwable ignored) { }
    }

    private static int getInt(String key, int def) {
        Object v = MEM.get(key);
        return v instanceof Number ? ((Number) v).intValue() : def;
    }

    private static boolean getBool(String key, boolean def) {
        Object v = MEM.get(key);
        return v instanceof Boolean ? (Boolean) v : def;
    }

    private static String getString(String key, String def) {
        Object v = MEM.get(key);
        return v instanceof String ? (String) v : def;
    }

    private static void putString(Context context, String key, String val) {
        MEM.put(key, val == null ? "" : val);
        SharedPreferences sp = prefs(context);
        if (sp != null) {
            sp.edit().putString(key, val == null ? "" : val).apply();
        }
    }

    private static int normalizeMotionSpeed(int pct) {
        if (pct <= 0) return 0;
        if (pct <= 65) return 50;
        if (pct <= 125) return 100;
        return 150;
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static Set<String> parseCsvSet(String raw, int limit) {
        Set<String> out = new LinkedHashSet<>();
        if (raw == null || raw.isEmpty()) return out;
        String[] parts = raw.split(",");
        for (String p : parts) {
            if (out.size() >= limit) break;
            String s = p.trim();
            if (isValidFeatureId(s)) out.add(s);
        }
        return out;
    }

    private static String joinCsv(Iterable<String> items) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (String s : items) {
            if (!first) sb.append(',');
            sb.append(s);
            first = false;
        }
        return sb.toString();
    }

    private static void appendInt(StringBuilder sb, String k, int v) {
        sb.append(",\"").append(k).append("\":").append(v);
    }

    private static void appendBool(StringBuilder sb, String k, boolean v) {
        sb.append(",\"").append(k).append("\":").append(v);
    }

    private static Map<String, String> parseFlatJsonObject(String json) {
        Map<String, String> map = new LinkedHashMap<>();
        int n = json.length();
        int i = 1;
        while (i < n - 1) {
            while (i < n - 1 && (json.charAt(i) <= ' ' || json.charAt(i) == ',')) i++;
            if (i >= n - 1 || json.charAt(i) != '"') break;
            int kStart = ++i;
            while (i < n - 1 && json.charAt(i) != '"') i++;
            if (i >= n - 1) break;
            String key = json.substring(kStart, i++);
            while (i < n - 1 && (json.charAt(i) <= ' ' || json.charAt(i) == ':')) i++;
            if (i >= n - 1) break;
            if (json.charAt(i) == '"') {
                int vStart = ++i;
                while (i < n - 1 && json.charAt(i) != '"') i++;
                if (i >= n - 1) break;
                map.put(key, json.substring(vStart, i++));
            } else {
                int vStart = i;
                while (i < n - 1 && json.charAt(i) != ',' && json.charAt(i) != '}') i++;
                map.put(key, json.substring(vStart, i).trim());
            }
            if (map.size() > 64) break;
        }
        return map;
    }

    private static int parseInt(String s, int def) {
        if (s == null || s.isEmpty()) return def;
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException ignored) {
            return def;
        }
    }

    private static boolean parseBool(String s, boolean def) {
        if ("true".equalsIgnoreCase(s)) return true;
        if ("false".equalsIgnoreCase(s)) return false;
        return def;
    }
}
