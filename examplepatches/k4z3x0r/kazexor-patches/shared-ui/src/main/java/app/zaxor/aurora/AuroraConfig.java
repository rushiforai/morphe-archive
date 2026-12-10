/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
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
import java.util.zip.CRC32;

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
    public static final String SHARE_CODE_PREFIX = "X0R1-";
    private static final int SHARE_CODE_PAYLOAD_BYTES = 28;
    private static final int SHARE_CODE_TOTAL_BYTES = SHARE_CODE_PAYLOAD_BYTES + 4;
    private static final char[] B64URL_ALPHABET =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_".toCharArray();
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

    // Five primary Aurora X0R v3.5 appearance modes (§14).
    public static final int APPEARANCE_FOLLOW_SYSTEM = 0;
    public static final int APPEARANCE_AURORA_FROST = 1;
    public static final int APPEARANCE_MIDNIGHT_AURORA = 2;
    public static final int APPEARANCE_OBSIDIAN_AMOLED = 3;
    public static final int APPEARANCE_PERSONAL_CUSTOM = 4;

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

    // Patch Banner presentation styles (§14.2).
    public static final int BANNER_STYLE_GLASS = 0;
    public static final int BANNER_STYLE_COMPACT = 1;
    public static final int BANNER_STYLE_MINIMAL = 2;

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
    public static final String KEY_FAVORITE_LANGUAGES = "aurora_favorite_languages";
    public static final String KEY_RECENT_LANGUAGES = "aurora_recent_languages";
    public static final String KEY_SAFE_RECOVERY = "aurora_safe_recovery";
    public static final String KEY_BANNER_STYLE = "aurora_banner_style";
    public static final String KEY_BANNER_GLOW = "aurora_banner_glow";

    private static final Object STATE_LOCK = new Object();
    private static final ConcurrentHashMap<String, Object> MEM = new ConcurrentHashMap<>();
    private static volatile boolean hydrated;

    public int perfMode = PERF_BALANCED;
    public int themePreset = THEME_SYSTEM_AURORA;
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
    public int bannerStyle = BANNER_STYLE_GLASS;
    public boolean bannerGlow = true;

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
        c.bannerStyle = bannerStyle;
        c.bannerGlow = bannerGlow;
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
        c.themePreset = clamp(getInt(KEY_THEME_PRESET, THEME_SYSTEM_AURORA), 0, THEME_COUNT - 1);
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
        c.bannerStyle = clamp(getInt(KEY_BANNER_STYLE, BANNER_STYLE_GLASS), BANNER_STYLE_GLASS, BANNER_STYLE_MINIMAL);
        c.bannerGlow = getBool(KEY_BANNER_GLOW, true);
        return c;
    }

    public void save(Context context) {
        final int cPerf = clamp(perfMode, PERF_ULTRA, PERF_CUSTOM);
        final int cTheme = clamp(themePreset, 0, THEME_COUNT - 1);
        final int cSurf = clamp(surfaceMode, SURFACE_AUTO, SURFACE_AMOLED);
        final int cTrans = clamp(transparencyPct, 0, 40);
        final int cGlass = clamp(glassPct, 0, 100);
        final int cBlur = clamp(blurDp, 0, 24);
        final int cGlow = clamp(glowPct, 0, 100);
        final int cShadow = clamp(shadowPct, 0, 100);
        final int cCorner = clamp(cornerRadiusDp, 8, 28);
        final int cDensity = clamp(density, DENSITY_COMPACT, DENSITY_SPACIOUS);
        final int cIcon = clamp(iconStyle, ICON_SQUIRCLE_GLOW, ICON_HOLOGRAPHIC);
        final int cMotionSpd = normalizeMotionSpeed(motionSpeedPct);
        final int cMotionInt = clamp(motionIntensity, MOTION_OFF, MOTION_EXPRESSIVE);
        final int cBannerStyle = clamp(bannerStyle, BANNER_STYLE_GLASS, BANNER_STYLE_MINIMAL);
        synchronized (STATE_LOCK) {
            MEM.put(KEY_PERF_MODE, cPerf);
            MEM.put(KEY_THEME_PRESET, cTheme);
            MEM.put(KEY_SURFACE_MODE, cSurf);
            MEM.put(KEY_MATERIAL_YOU, materialYou);
            MEM.put(KEY_CUSTOM_ACCENT, customAccent);
            MEM.put(KEY_CUSTOM_SECONDARY, customSecondary);
            MEM.put(KEY_CUSTOM_BG, customBg);
            MEM.put(KEY_CUSTOM_SURFACE, customSurface);
            MEM.put(KEY_TRANSPARENCY_PCT, cTrans);
            MEM.put(KEY_GLASS_PCT, cGlass);
            MEM.put(KEY_BLUR_DP, cBlur);
            MEM.put(KEY_GLOW_PCT, cGlow);
            MEM.put(KEY_SHADOW_PCT, cShadow);
            MEM.put(KEY_CORNER_RADIUS_DP, cCorner);
            MEM.put(KEY_DENSITY, cDensity);
            MEM.put(KEY_ICON_STYLE, cIcon);
            MEM.put(KEY_MOTION_SPEED_PCT, cMotionSpd);
            MEM.put(KEY_MOTION_INTENSITY, cMotionInt);
            MEM.put(KEY_AMBIENT_EFFECTS, ambientEffects);
            MEM.put(KEY_HAPTICS, haptics);
            MEM.put(KEY_HIGH_REFRESH, highRefreshRate);
            MEM.put(KEY_BANNER_STYLE, cBannerStyle);
            MEM.put(KEY_BANNER_GLOW, bannerGlow);
            SharedPreferences sp = prefs(context);
            if (sp != null) {
                sp.edit()
                    .putInt(KEY_PERF_MODE, cPerf)
                    .putInt(KEY_THEME_PRESET, cTheme)
                    .putInt(KEY_SURFACE_MODE, cSurf)
                    .putBoolean(KEY_MATERIAL_YOU, materialYou)
                    .putInt(KEY_CUSTOM_ACCENT, customAccent)
                    .putInt(KEY_CUSTOM_SECONDARY, customSecondary)
                    .putInt(KEY_CUSTOM_BG, customBg)
                    .putInt(KEY_CUSTOM_SURFACE, customSurface)
                    .putInt(KEY_TRANSPARENCY_PCT, cTrans)
                    .putInt(KEY_GLASS_PCT, cGlass)
                    .putInt(KEY_BLUR_DP, cBlur)
                    .putInt(KEY_GLOW_PCT, cGlow)
                    .putInt(KEY_SHADOW_PCT, cShadow)
                    .putInt(KEY_CORNER_RADIUS_DP, cCorner)
                    .putInt(KEY_DENSITY, cDensity)
                    .putInt(KEY_ICON_STYLE, cIcon)
                    .putInt(KEY_MOTION_SPEED_PCT, cMotionSpd)
                    .putInt(KEY_MOTION_INTENSITY, cMotionInt)
                    .putBoolean(KEY_AMBIENT_EFFECTS, ambientEffects)
                    .putBoolean(KEY_HAPTICS, haptics)
                    .putBoolean(KEY_HIGH_REFRESH, highRefreshRate)
                    .putInt(KEY_BANNER_STYLE, cBannerStyle)
                    .putBoolean(KEY_BANNER_GLOW, bannerGlow)
                    .apply();
            }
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
        synchronized (STATE_LOCK) {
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
        synchronized (STATE_LOCK) {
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
    }

    public static List<String> getRecents(Context context) {
        ensureHydrated(context);
        String raw = getString(KEY_RECENTS, "");
        return new ArrayList<>(parseCsvSet(raw, MAX_RECENTS));
    }

    public static void recordRecent(Context context, String featureId) {
        if (!isValidFeatureId(featureId)) return;
        synchronized (STATE_LOCK) {
            List<String> list = getRecents(context);
            list.remove(featureId);
            list.add(0, featureId);
            while (list.size() > MAX_RECENTS) {
                list.remove(list.size() - 1);
            }
            putString(context, KEY_RECENTS, joinCsv(list));
        }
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
        appendInt(sb, KEY_BANNER_STYLE, clamp(bannerStyle, BANNER_STYLE_GLASS, BANNER_STYLE_MINIMAL));
        appendBool(sb, KEY_BANNER_GLOW, bannerGlow);
        sb.append('}');
        return sb.toString();
    }

    /** Exports a compact 48-character CRC32-verified cross-app theme share code ({@code X0R1-...}). */
    public static String exportShareCode(Context context) {
        return load(context).toShareCode();
    }

    /** Encodes all 21 Aurora theme/motion parameters into a compact CRC32-verified {@code X0R1-...} code. */
    public String toShareCode() {
        byte[] buf = new byte[SHARE_CODE_TOTAL_BYTES];
        int p = 0;
        buf[p++] = (byte) JSON_SCHEMA_VERSION;
        buf[p++] = (byte) clamp(perfMode, PERF_ULTRA, PERF_CUSTOM);
        buf[p++] = (byte) clamp(themePreset, 0, THEME_COUNT - 1);
        buf[p++] = (byte) clamp(surfaceMode, SURFACE_AUTO, SURFACE_AMOLED);
        int flags = (materialYou ? 1 : 0)
            | (ambientEffects ? 2 : 0)
            | (haptics ? 4 : 0)
            | (highRefreshRate ? 8 : 0);
        buf[p++] = (byte) flags;
        buf[p++] = (byte) clamp(transparencyPct, 0, 40);
        buf[p++] = (byte) clamp(glassPct, 0, 100);
        buf[p++] = (byte) clamp(blurDp, 0, 24);
        buf[p++] = (byte) clamp(glowPct, 0, 100);
        buf[p++] = (byte) clamp(shadowPct, 0, 100);
        buf[p++] = (byte) clamp(cornerRadiusDp, 8, 28);
        buf[p++] = (byte) (((clamp(density, DENSITY_COMPACT, DENSITY_SPACIOUS) & 0x03) << 4)
            | ((clamp(iconStyle, ICON_SQUIRCLE_GLOW, ICON_HOLOGRAPHIC) & 0x03) << 2)
            | (clamp(motionIntensity, MOTION_OFF, MOTION_EXPRESSIVE) & 0x03));
        p = writeRgb24(buf, p, customAccent);
        p = writeRgb24(buf, p, customSecondary);
        p = writeRgb24(buf, p, customBg);
        p = writeRgb24(buf, p, customSurface);
        int colorPresence = (customAccent != 0 ? 1 : 0)
            | (customSecondary != 0 ? 2 : 0)
            | (customBg != 0 ? 4 : 0)
            | (customSurface != 0 ? 8 : 0);
        buf[p++] = (byte) colorPresence;
        buf[p++] = (byte) (normalizeMotionSpeed(motionSpeedPct) & 0xFF);
        buf[p++] = (byte) ((clamp(bannerStyle, BANNER_STYLE_GLASS, BANNER_STYLE_MINIMAL) & 0x03)
            | (bannerGlow ? 0 : 4));
        buf[p++] = 0;
        CRC32 crc = new CRC32();
        crc.update(buf, 0, SHARE_CODE_PAYLOAD_BYTES);
        long cval = crc.getValue();
        buf[p++] = (byte) ((cval >>> 24) & 0xFF);
        buf[p++] = (byte) ((cval >>> 16) & 0xFF);
        buf[p++] = (byte) ((cval >>> 8) & 0xFF);
        buf[p] = (byte) (cval & 0xFF);
        return SHARE_CODE_PREFIX + encodeBase64Url(buf);
    }

    /** Decodes and strictly verifies a compact {@code X0R1-...} theme share code (fail-closed on CRC mismatch). */
    public static AuroraConfig decodeShareCodeOrNull(String raw) {
        if (raw == null || raw.length() > 128) return null;
        String trimmed = raw.trim();
        if (!trimmed.startsWith(SHARE_CODE_PREFIX)) return null;
        byte[] buf = decodeBase64Url(trimmed.substring(SHARE_CODE_PREFIX.length()));
        if (buf == null || buf.length != SHARE_CODE_TOTAL_BYTES) return null;
        CRC32 crc = new CRC32();
        crc.update(buf, 0, SHARE_CODE_PAYLOAD_BYTES);
        long expected = crc.getValue();
        long actual = (((long) (buf[28] & 0xFF)) << 24)
            | (((long) (buf[29] & 0xFF)) << 16)
            | (((long) (buf[30] & 0xFF)) << 8)
            | ((long) (buf[31] & 0xFF));
        if (expected != actual) return null;
        if ((buf[0] & 0xFF) != JSON_SCHEMA_VERSION) return null;
        AuroraConfig c = new AuroraConfig();
        c.perfMode = clamp(buf[1] & 0xFF, PERF_ULTRA, PERF_CUSTOM);
        c.themePreset = clamp(buf[2] & 0xFF, 0, THEME_COUNT - 1);
        c.surfaceMode = clamp(buf[3] & 0xFF, SURFACE_AUTO, SURFACE_AMOLED);
        int flags = buf[4] & 0xFF;
        c.materialYou = (flags & 1) != 0;
        c.ambientEffects = (flags & 2) != 0;
        c.haptics = (flags & 4) != 0;
        c.highRefreshRate = (flags & 8) != 0;
        c.transparencyPct = clamp(buf[5] & 0xFF, 0, 40);
        c.glassPct = clamp(buf[6] & 0xFF, 0, 100);
        c.blurDp = clamp(buf[7] & 0xFF, 0, 24);
        c.glowPct = clamp(buf[8] & 0xFF, 0, 100);
        c.shadowPct = clamp(buf[9] & 0xFF, 0, 100);
        c.cornerRadiusDp = clamp(buf[10] & 0xFF, 8, 28);
        int packed = buf[11] & 0xFF;
        c.density = clamp((packed >>> 4) & 0x03, DENSITY_COMPACT, DENSITY_SPACIOUS);
        c.iconStyle = clamp((packed >>> 2) & 0x03, ICON_SQUIRCLE_GLOW, ICON_HOLOGRAPHIC);
        c.motionIntensity = clamp(packed & 0x03, MOTION_OFF, MOTION_EXPRESSIVE);
        int colorPresence = buf[24] & 0xFF;
        c.customAccent = (colorPresence & 1) != 0 ? readRgb24Opaque(buf, 12) : 0;
        c.customSecondary = (colorPresence & 2) != 0 ? readRgb24Opaque(buf, 15) : 0;
        c.customBg = (colorPresence & 4) != 0 ? readRgb24Opaque(buf, 18) : 0;
        c.customSurface = (colorPresence & 8) != 0 ? readRgb24Opaque(buf, 21) : 0;
        c.motionSpeedPct = normalizeMotionSpeed(buf[25] & 0xFF);
        int bannerPacked = buf[26] & 0xFF;
        c.bannerStyle = clamp(bannerPacked & 0x03, BANNER_STYLE_GLASS, BANNER_STYLE_MINIMAL);
        c.bannerGlow = (bannerPacked & 4) == 0;
        return c;
    }

    private static int writeRgb24(byte[] buf, int pos, int argb) {
        buf[pos++] = (byte) ((argb >>> 16) & 0xFF);
        buf[pos++] = (byte) ((argb >>> 8) & 0xFF);
        buf[pos++] = (byte) (argb & 0xFF);
        return pos;
    }

    private static int readRgb24Opaque(byte[] buf, int pos) {
        return 0xFF000000
            | ((buf[pos] & 0xFF) << 16)
            | ((buf[pos + 1] & 0xFF) << 8)
            | (buf[pos + 2] & 0xFF);
    }

    private static String encodeBase64Url(byte[] data) {
        StringBuilder out = new StringBuilder((data.length * 4 + 2) / 3);
        int i = 0;
        while (i < data.length) {
            int b0 = data[i++] & 0xFF;
            int b1 = i < data.length ? (data[i++] & 0xFF) : -1;
            int b2 = i < data.length ? (data[i++] & 0xFF) : -1;
            out.append(B64URL_ALPHABET[b0 >>> 2]);
            out.append(B64URL_ALPHABET[((b0 & 0x03) << 4) | (b1 >= 0 ? (b1 >>> 4) : 0)]);
            if (b1 >= 0) {
                out.append(B64URL_ALPHABET[((b1 & 0x0F) << 2) | (b2 >= 0 ? (b2 >>> 6) : 0)]);
            }
            if (b2 >= 0) {
                out.append(B64URL_ALPHABET[b2 & 0x3F]);
            }
        }
        return out.toString();
    }

    private static int b64UrlVal(char c) {
        if (c >= 'A' && c <= 'Z') return c - 'A';
        if (c >= 'a' && c <= 'z') return 26 + (c - 'a');
        if (c >= '0' && c <= '9') return 52 + (c - '0');
        if (c == '-') return 62;
        if (c == '_') return 63;
        return -1;
    }

    private static byte[] decodeBase64Url(String s) {
        if (s == null || s.isEmpty()) return null;
        int len = s.length();
        int rem = len & 3;
        if (rem == 1) return null;
        int outLen = (len / 4) * 3 + (rem == 2 ? 1 : (rem == 3 ? 2 : 0));
        byte[] out = new byte[outLen];
        int o = 0;
        int i = 0;
        while (i < len) {
            int c0 = b64UrlVal(s.charAt(i++));
            int c1 = b64UrlVal(s.charAt(i++));
            int c2 = i < len ? b64UrlVal(s.charAt(i++)) : -2;
            int c3 = i < len ? b64UrlVal(s.charAt(i++)) : -2;
            if (c0 < 0 || c1 < 0 || c2 == -1 || c3 == -1) return null;
            out[o++] = (byte) ((c0 << 2) | (c1 >>> 4));
            if (c2 >= 0 && o < outLen) {
                out[o++] = (byte) (((c1 & 0x0F) << 4) | (c2 >>> 2));
            }
            if (c3 >= 0 && o < outLen) {
                out[o++] = (byte) (((c2 & 0x03) << 6) | c3);
            }
        }
        return out;
    }

    /** Parses and strictly clamps either a flat Aurora JSON payload or a compact {@code X0R1-...} share code. */
    public static AuroraConfig parseJsonOrNull(String raw) {
        if (raw == null || raw.length() > MAX_IMPORT_CHARS) return null;
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return null;
        if (trimmed.startsWith(SHARE_CODE_PREFIX)) {
            return decodeShareCodeOrNull(trimmed);
        }
        if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) return null;
        Map<String, String> flat = parseFlatJsonObject(trimmed);
        if (!"zaxor-aurora-ui".equals(flat.get("format"))) return null;
        int schema = parseInt(flat.get("schema"), -1);
        if (schema != JSON_SCHEMA_VERSION) return null;
        AuroraConfig c = new AuroraConfig();
        c.perfMode = clamp(parseInt(flat.get(KEY_PERF_MODE), PERF_BALANCED), PERF_ULTRA, PERF_CUSTOM);
        c.themePreset = clamp(parseInt(flat.get(KEY_THEME_PRESET), THEME_SYSTEM_AURORA), 0, THEME_COUNT - 1);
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
        c.bannerStyle = clamp(parseInt(flat.get(KEY_BANNER_STYLE), BANNER_STYLE_GLASS), BANNER_STYLE_GLASS, BANNER_STYLE_MINIMAL);
        c.bannerGlow = parseBool(flat.get(KEY_BANNER_GLOW), true);
        return c;
    }

    public static boolean importJson(Context context, String raw) {
        AuroraConfig parsed = parseJsonOrNull(raw);
        if (parsed == null) return false;
        parsed.save(context);
        return true;
    }

    /** Returns true when this configuration automatically follows live Android Light/Dark mode. */
    public boolean isFollowSystem() {
        return surfaceMode == SURFACE_AUTO
            && customBg == 0
            && (themePreset == THEME_SYSTEM_AURORA || themePreset == THEME_MINIMAL_MONO);
    }

    /** Resolves which of the 5 flagship Aurora X0R v3.5 Appearance Modes best matches this config. */
    public int resolveAppearanceMode() {
        if (customAccent != 0 || customSecondary != 0 || customBg != 0 || customSurface != 0) {
            return APPEARANCE_PERSONAL_CUSTOM;
        }
        if (surfaceMode == SURFACE_AMOLED || themePreset == THEME_AMOLED_OBSIDIAN) {
            return APPEARANCE_OBSIDIAN_AMOLED;
        }
        if (isFollowSystem()) {
            return APPEARANCE_FOLLOW_SYSTEM;
        }
        if (surfaceMode == SURFACE_LIGHT
                || themePreset == THEME_FROSTED_LIGHT
                || themePreset == THEME_PASTEL_LIGHT
                || themePreset == THEME_SOLAR_LIGHT_GLASS) {
            return APPEARANCE_AURORA_FROST;
        }
        if (surfaceMode == SURFACE_DARK
                || themePreset == THEME_FROSTED_DARK
                || themePreset == THEME_APP_SIGNATURE
                || themePreset == THEME_AURORA_COSMOS
                || themePreset == THEME_NORDIC_FROST) {
            return APPEARANCE_MIDNIGHT_AURORA;
        }
        return APPEARANCE_PERSONAL_CUSTOM;
    }

    /** Applies one of the 5 flagship Aurora X0R v3.5 Appearance Modes cleanly. */
    public void applyAppearanceMode(int mode) {
        switch (mode) {
            case APPEARANCE_FOLLOW_SYSTEM:
                themePreset = THEME_SYSTEM_AURORA;
                surfaceMode = SURFACE_AUTO;
                customAccent = 0;
                customSecondary = 0;
                customBg = 0;
                customSurface = 0;
                break;
            case APPEARANCE_AURORA_FROST:
                themePreset = THEME_FROSTED_LIGHT;
                surfaceMode = SURFACE_LIGHT;
                customAccent = 0;
                customSecondary = 0;
                customBg = 0;
                customSurface = 0;
                break;
            case APPEARANCE_MIDNIGHT_AURORA:
                themePreset = THEME_FROSTED_DARK;
                surfaceMode = SURFACE_DARK;
                customAccent = 0;
                customSecondary = 0;
                customBg = 0;
                customSurface = 0;
                break;
            case APPEARANCE_OBSIDIAN_AMOLED:
                themePreset = THEME_AMOLED_OBSIDIAN;
                surfaceMode = SURFACE_AMOLED;
                customAccent = 0;
                customSecondary = 0;
                customBg = 0;
                customSurface = 0;
                break;
            case APPEARANCE_PERSONAL_CUSTOM:
            default:
                if (perfMode != PERF_CUSTOM) {
                    snapshotEffectiveToCustom();
                }
                if (customAccent == 0) {
                    customAccent = 0xFF38BDF8;
                }
                break;
        }
    }

    public static boolean isSafeRecoveryMode(Context context) {
        ensureHydrated(context);
        return getBool(KEY_SAFE_RECOVERY, false);
    }

    public static void setSafeRecoveryMode(Context context, boolean enabled) {
        MEM.put(KEY_SAFE_RECOVERY, enabled);
        SharedPreferences sp = prefs(context);
        if (sp != null) {
            sp.edit().putBoolean(KEY_SAFE_RECOVERY, enabled).apply();
        }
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
        if (!AuroraI18n.LANG_AUTO.equals(norm)) {
            recordRecentLanguage(context, norm);
        }
    }

    public static Set<String> getFavoriteLanguages(Context context) {
        ensureHydrated(context);
        String raw = getString(KEY_FAVORITE_LANGUAGES, "");
        if (raw.isEmpty()) return Collections.emptySet();
        LinkedHashSet<String> set = new LinkedHashSet<>();
        for (String part : raw.split(",")) {
            String t = part.trim();
            if (!t.isEmpty()) set.add(t);
        }
        return Collections.unmodifiableSet(set);
    }

    public static boolean isFavoriteLanguage(Context context, String code) {
        return code != null && getFavoriteLanguages(context).contains(code);
    }

    public static boolean toggleFavoriteLanguage(Context context, String code) {
        if (code == null || code.trim().isEmpty()) return false;
        synchronized (STATE_LOCK) {
            LinkedHashSet<String> set = new LinkedHashSet<>(getFavoriteLanguages(context));
            boolean added;
            if (set.contains(code)) {
                set.remove(code);
                added = false;
            } else {
                set.add(code);
                added = true;
            }
            putString(context, KEY_FAVORITE_LANGUAGES, joinCsv(set));
            return added;
        }
    }

    public static List<String> getRecentLanguages(Context context) {
        ensureHydrated(context);
        String raw = getString(KEY_RECENT_LANGUAGES, "");
        if (raw.isEmpty()) return Collections.emptyList();
        ArrayList<String> list = new ArrayList<>();
        for (String part : raw.split(",")) {
            String t = part.trim();
            if (!t.isEmpty() && !list.contains(t)) list.add(t);
        }
        return Collections.unmodifiableList(list);
    }

    public static void recordRecentLanguage(Context context, String code) {
        if (code == null || code.trim().isEmpty() || AuroraI18n.LANG_AUTO.equals(code)) return;
        synchronized (STATE_LOCK) {
            ArrayList<String> list = new ArrayList<>(getRecentLanguages(context));
            list.remove(code);
            list.add(0, code);
            while (list.size() > 8) list.remove(list.size() - 1);
            putString(context, KEY_RECENT_LANGUAGES, joinCsv(list));
        }
    }

    /** Clears in-memory cache for pure-JVM unit tests. */
    public static void clearForTests() {
        synchronized (STATE_LOCK) {
            MEM.clear();
            hydrated = false;
        }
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
        synchronized (STATE_LOCK) {
            if (hydrated) return;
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
