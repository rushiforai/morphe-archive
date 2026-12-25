package com.zboard.extension.config;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * 100% offline configuration store for Z-Board.
 * Supports SharedPreferences persistence and JSON export/import backup & restore.
 * Zero AI keys, zero analytics, zero network fields.
 */
public final class ZBoardConfig {
    private static final String PREFS_NAME = "zboard_tweaks_prefs";
    private static final String KEY_JSON = "config_json";

    public enum ThemeMode { AUTO, DARK, LIGHT, OLED }
    public enum MotionPreset { ONEPLUS_SNAPPY, ZBOARD_LIQUID, CLASSIC_FLAT }

    // 1. Glass & Theme
    public ThemeMode themeMode = ThemeMode.AUTO;
    public int blurRadiusPx = 28;        // [0..60]
    public float glassOpacity = 0.82f;   // [0.40..1.00]
    public float cornerRadiusDp = 24f;   // [0..36]
    public boolean contourGlow = true;
    public boolean monetEnterKey = true;
    public String customEnterHex = "";

    // 1b. Correction Tab Theme
    public boolean correctionThemeEnabled = true;
    public String correctionTabMode = "FOLLOW_GLASS"; // FOLLOW_GLASS, DARK, LIGHT, OLED_BLACK
    public boolean correctionHighlightAccent = true;

    // 2. Motion & Haptics
    public MotionPreset motionPreset = MotionPreset.ONEPLUS_SNAPPY;
    public int bouncePercent = 65;       // [0..100]
    public boolean nearbyKeyGlow = true;
    public boolean oHapticsEnabled = true;
    public int hapticPulseMs = 14;       // [5..40]

    // 3. Calculator & Toolbar
    public boolean inlineCalculator = true;
    public boolean calcCapsuleContourGlow = true;
    public boolean calcGlowShimmer = true;
    public boolean calcShowEqualsPrefix = true;
    public boolean calcHapticOnTap = true;
    public boolean persistentEmojiRow = true;
    public float toolbarHeightScale = 1.0f; // [0.85..1.25]

    // 4. Fonts & Emoji Packs
    public String activeKeycapFont = "system";
    public float keycapFontScale = 1.0f;    // [0.85..1.15]
    public String activeEmojiPack = "system";

    public void clamp() {
        blurRadiusPx = clampInt(blurRadiusPx, 0, 60);
        glassOpacity = clampFloat(glassOpacity, 0.40f, 1.00f);
        cornerRadiusDp = clampFloat(cornerRadiusDp, 0f, 36f);
        bouncePercent = clampInt(bouncePercent, 0, 100);
        hapticPulseMs = clampInt(hapticPulseMs, 5, 40);
        toolbarHeightScale = clampFloat(toolbarHeightScale, 0.85f, 1.25f);
        keycapFontScale = clampFloat(keycapFontScale, 0.85f, 1.15f);
        if (themeMode == null) themeMode = ThemeMode.AUTO;
        if (motionPreset == null) motionPreset = MotionPreset.ONEPLUS_SNAPPY;
        if (activeKeycapFont == null || activeKeycapFont.isEmpty()) activeKeycapFont = "system";
        if (activeEmojiPack == null || activeEmojiPack.isEmpty()) activeEmojiPack = "system";
        if (customEnterHex == null) customEnterHex = "";
    }

    public String toJson() {
        clamp();
        JSONObject o = new JSONObject();
        try {
            o.put("themeMode", themeMode.name());
            o.put("blurRadiusPx", blurRadiusPx);
            o.put("glassOpacity", (double) glassOpacity);
            o.put("cornerRadiusDp", (double) cornerRadiusDp);
            o.put("contourGlow", contourGlow);
            o.put("monetEnterKey", monetEnterKey);
            o.put("customEnterHex", customEnterHex);
            o.put("correctionThemeEnabled", correctionThemeEnabled);
            o.put("correctionTabMode", correctionTabMode);
            o.put("correctionHighlightAccent", correctionHighlightAccent);
            o.put("motionPreset", motionPreset.name());
            o.put("bouncePercent", bouncePercent);
            o.put("nearbyKeyGlow", nearbyKeyGlow);
            o.put("oHapticsEnabled", oHapticsEnabled);
            o.put("hapticPulseMs", hapticPulseMs);
            o.put("inlineCalculator", inlineCalculator);
            o.put("calcCapsuleContourGlow", calcCapsuleContourGlow);
            o.put("calcGlowShimmer", calcGlowShimmer);
            o.put("calcShowEqualsPrefix", calcShowEqualsPrefix);
            o.put("calcHapticOnTap", calcHapticOnTap);
            o.put("persistentEmojiRow", persistentEmojiRow);
            o.put("toolbarHeightScale", (double) toolbarHeightScale);
            o.put("activeKeycapFont", activeKeycapFont);
            o.put("keycapFontScale", (double) keycapFontScale);
            o.put("activeEmojiPack", activeEmojiPack);
        } catch (JSONException ignored) {
        }
        return o.toString();
    }

    public static ZBoardConfig fromJson(String json) {
        ZBoardConfig cfg = new ZBoardConfig();
        if (json == null || json.trim().isEmpty()) {
            return cfg;
        }
        try {
            JSONObject o = new JSONObject(json);
            cfg.themeMode = parseEnum(ThemeMode.class, o.optString("themeMode"), ThemeMode.AUTO);
            cfg.blurRadiusPx = o.optInt("blurRadiusPx", cfg.blurRadiusPx);
            cfg.glassOpacity = (float) o.optDouble("glassOpacity", cfg.glassOpacity);
            cfg.cornerRadiusDp = (float) o.optDouble("cornerRadiusDp", cfg.cornerRadiusDp);
            cfg.contourGlow = o.optBoolean("contourGlow", cfg.contourGlow);
            cfg.monetEnterKey = o.optBoolean("monetEnterKey", cfg.monetEnterKey);
            cfg.customEnterHex = o.optString("customEnterHex", cfg.customEnterHex);
            cfg.correctionThemeEnabled = o.optBoolean("correctionThemeEnabled", cfg.correctionThemeEnabled);
            cfg.correctionTabMode = o.optString("correctionTabMode", cfg.correctionTabMode);
            cfg.correctionHighlightAccent = o.optBoolean("correctionHighlightAccent", cfg.correctionHighlightAccent);
            cfg.motionPreset = parseEnum(MotionPreset.class, o.optString("motionPreset"), MotionPreset.ONEPLUS_SNAPPY);
            cfg.bouncePercent = o.optInt("bouncePercent", cfg.bouncePercent);
            cfg.nearbyKeyGlow = o.optBoolean("nearbyKeyGlow", cfg.nearbyKeyGlow);
            cfg.oHapticsEnabled = o.optBoolean("oHapticsEnabled", cfg.oHapticsEnabled);
            cfg.hapticPulseMs = o.optInt("hapticPulseMs", cfg.hapticPulseMs);
            cfg.inlineCalculator = o.optBoolean("inlineCalculator", cfg.inlineCalculator);
            cfg.calcCapsuleContourGlow = o.optBoolean("calcCapsuleContourGlow", cfg.calcCapsuleContourGlow);
            cfg.calcGlowShimmer = o.optBoolean("calcGlowShimmer", cfg.calcGlowShimmer);
            cfg.calcShowEqualsPrefix = o.optBoolean("calcShowEqualsPrefix", cfg.calcShowEqualsPrefix);
            cfg.calcHapticOnTap = o.optBoolean("calcHapticOnTap", cfg.calcHapticOnTap);
            cfg.persistentEmojiRow = o.optBoolean("persistentEmojiRow", cfg.persistentEmojiRow);
            cfg.toolbarHeightScale = (float) o.optDouble("toolbarHeightScale", cfg.toolbarHeightScale);
            cfg.activeKeycapFont = o.optString("activeKeycapFont", cfg.activeKeycapFont);
            cfg.keycapFontScale = (float) o.optDouble("keycapFontScale", cfg.keycapFontScale);
            cfg.activeEmojiPack = o.optString("activeEmojiPack", cfg.activeEmojiPack);
        } catch (JSONException ignored) {
        }
        cfg.clamp();
        return cfg;
    }

    public static ZBoardConfig load(Context context) {
        if (context == null) return new ZBoardConfig();
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return fromJson(prefs.getString(KEY_JSON, null));
    }

    public void save(Context context) {
        if (context == null) return;
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_JSON, toJson()).apply();
    }

    public static void resetDefaults(Context context) {
        new ZBoardConfig().save(context);
    }

    private static int clampInt(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private static float clampFloat(float v, float min, float max) {
        if (Float.isNaN(v) || Float.isInfinite(v)) return min;
        return Math.max(min, Math.min(max, v));
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> cls, String name, E fallback) {
        if (name == null || name.isEmpty()) return fallback;
        try {
            return Enum.valueOf(cls, name);
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}
