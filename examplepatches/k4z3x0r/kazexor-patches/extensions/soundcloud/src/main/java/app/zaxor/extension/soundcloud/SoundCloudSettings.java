/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudSettings.java

package app.zaxor.extension.soundcloud;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.aurora.AuroraI18n;

public final class SoundCloudSettings {

    private static final String PREFS_NAME = "zaxor_soundcloud_prefs";
    public static final String KEY_SAFE_MODE = "sc_safe_mode";
    public static final String KEY_FLOATING_PILL = "sc_floating_pill";
    public static final String KEY_DIMMER_ALPHA = "sc_dimmer_alpha";
    public static final String KEY_SPEED_X100 = "sc_speed_x100";
    public static final String KEY_PITCH_MODE = "sc_pitch_mode";
    public static final String KEY_EQ_PRESET = "sc_eq_preset";
    public static final String KEY_BASS_STRENGTH = "sc_bass_strength";
    public static final String KEY_LOUDNESS_GAIN_MB = "sc_loudness_gain_mb";
    public static final String KEY_VOLUME_CEILING_PCT = "sc_volume_ceiling_pct";
    public static final String KEY_ICON_ALIAS = "sc_icon_alias";
    public static final String KEY_SHARE_INCLUDE_TIMESTAMP = "sc_share_include_timestamp";
    public static final String KEY_APPFEATURES_ENHANCED_UX = "sc_appfeatures_enhanced_ux";
    public static final String KEY_ACCENT_COLOR_ARGB = "sc_accent_color_argb";
    public static final int DEFAULT_ACCENT_ARGB = 0xFFFF5500;

    public static final int PITCH_MODE_LOCK = 0;
    public static final int PITCH_MODE_VINYL_LINKED = 1;

    public static final String ICON_CLASSIC = "classic";
    public static final String ICON_SUNSET = "sunset";
    public static final String ICON_LAVENDER = "lavender";

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;
    private static final Set<String> APPLIED_PATCHES = ConcurrentHashMap.newKeySet();
    private static final ConcurrentHashMap<String, Boolean> IN_MEMORY_OVERRIDES = new ConcurrentHashMap<>();
    private static volatile int inMemoryAccentArgb = DEFAULT_ACCENT_ARGB;

    private SoundCloudSettings() {}

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
        if (prefs == null) {
            prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
    }

    public static Context getAppContext() {
        return appContext;
    }

    public static void markApplied(String featureId) {
        if (featureId != null && !featureId.isEmpty()) {
            APPLIED_PATCHES.add(featureId);
        }
    }

    public static boolean isApplied(SoundCloudPatchFeature feature) {
        return feature != null && APPLIED_PATCHES.contains(feature.id);
    }

    public static int getAppliedCount() {
        return APPLIED_PATCHES.size();
    }

    public static Set<String> getAppliedSnapshot() {
        return Collections.unmodifiableSet(APPLIED_PATCHES);
    }

    public static boolean isSafeMode() {
        SharedPreferences p = prefs;
        return p != null && p.getBoolean(KEY_SAFE_MODE, false);
    }

    public static void setSafeMode(boolean enabled) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_SAFE_MODE, enabled).apply();
    }

    public static boolean isFloatingPillEnabled() {
        SharedPreferences p = prefs;
        return p != null && p.getBoolean(KEY_FLOATING_PILL, false);
    }

    public static void setFloatingPillEnabled(boolean enabled) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_FLOATING_PILL, enabled).apply();
    }

    public static boolean getFeatureEnabled(SoundCloudPatchFeature feature) {
        if (feature == null) return false;
        SharedPreferences p = prefs;
        if (p == null) {
            Boolean mem = IN_MEMORY_OVERRIDES.get(feature.prefKey);
            return mem != null ? mem : feature.defaultEnabled;
        }
        return p.getBoolean(feature.prefKey, feature.defaultEnabled);
    }

    public static void setFeatureEnabled(SoundCloudPatchFeature feature, boolean enabled) {
        if (feature == null) return;
        IN_MEMORY_OVERRIDES.put(feature.prefKey, enabled);
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(feature.prefKey, enabled).apply();
    }

    public static boolean isActive(SoundCloudPatchFeature feature) {
        if (feature == null || !isApplied(feature)) return false;
        if (isSafeMode() && feature != SoundCloudPatchFeature.BIOMETRIC_APP_LOCK) return false;
        return getFeatureEnabled(feature);
    }

    public static boolean isVietnamese() {
        return AuroraI18n.isVietnamese(AuroraI18n.getActiveLanguageMode());
    }

    public static int getDimmerAlpha() {
        SharedPreferences p = prefs;
        return p != null ? Math.max(10, Math.min(75, p.getInt(KEY_DIMMER_ALPHA, 30))) : 30;
    }

    public static int getPlaybackSpeedX100() {
        SharedPreferences p = prefs;
        return p != null ? Math.max(50, Math.min(250, p.getInt(KEY_SPEED_X100, 100))) : 100;
    }

    public static void setPlaybackSpeedX100(int speedX100) {
        int clamped = Math.max(50, Math.min(250, speedX100));
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_SPEED_X100, clamped).apply();
    }

    public static int getPitchMode() {
        SharedPreferences p = prefs;
        int mode = p != null ? p.getInt(KEY_PITCH_MODE, PITCH_MODE_LOCK) : PITCH_MODE_LOCK;
        return mode == PITCH_MODE_VINYL_LINKED ? PITCH_MODE_VINYL_LINKED : PITCH_MODE_LOCK;
    }

    public static void setPitchMode(int mode) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_PITCH_MODE, mode == PITCH_MODE_VINYL_LINKED ? PITCH_MODE_VINYL_LINKED : PITCH_MODE_LOCK).apply();
    }

    public static int getEqPreset() {
        SharedPreferences p = prefs;
        return p != null ? Math.max(0, Math.min(4, p.getInt(KEY_EQ_PRESET, 0))) : 0;
    }

    public static void setEqPreset(int preset) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_EQ_PRESET, Math.max(0, Math.min(4, preset))).apply();
    }

    public static int getBassStrength() {
        SharedPreferences p = prefs;
        return p != null ? Math.max(0, Math.min(1000, p.getInt(KEY_BASS_STRENGTH, 0))) : 0;
    }

    public static void setBassStrength(int strength) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_BASS_STRENGTH, Math.max(0, Math.min(1000, strength))).apply();
    }

    public static int getLoudnessGainMb() {
        SharedPreferences p = prefs;
        return p != null ? Math.max(0, Math.min(1000, p.getInt(KEY_LOUDNESS_GAIN_MB, 0))) : 0;
    }

    public static void setLoudnessGainMb(int gainMb) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_LOUDNESS_GAIN_MB, Math.max(0, Math.min(1000, gainMb))).apply();
    }

    public static int getVolumeCeilingPercent() {
        SharedPreferences p = prefs;
        return p != null ? Math.max(15, Math.min(100, p.getInt(KEY_VOLUME_CEILING_PCT, 75))) : 75;
    }

    public static String getIconAlias() {
        SharedPreferences p = prefs;
        String v = p != null ? p.getString(KEY_ICON_ALIAS, ICON_CLASSIC) : ICON_CLASSIC;
        if (ICON_SUNSET.equals(v) || ICON_LAVENDER.equals(v)) return v;
        return ICON_CLASSIC;
    }

    public static void setIconAlias(String alias) {
        SharedPreferences p = prefs;
        if (p != null && alias != null) p.edit().putString(KEY_ICON_ALIAS, alias).apply();
    }

    public static boolean isIncludeTimestampOnShare() {
        SharedPreferences p = prefs;
        return p != null && p.getBoolean(KEY_SHARE_INCLUDE_TIMESTAMP, false);
    }

    public static void setIncludeTimestampOnShare(boolean enabled) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_SHARE_INCLUDE_TIMESTAMP, enabled).apply();
    }

    public static boolean isEnhancedAppFeaturesUxEnabled() {
        SharedPreferences p = prefs;
        return p == null || p.getBoolean(KEY_APPFEATURES_ENHANCED_UX, true);
    }

    public static void setEnhancedAppFeaturesUxEnabled(boolean enabled) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_APPFEATURES_ENHANCED_UX, enabled).apply();
    }

    public static int getCustomAccentArgb() {
        SharedPreferences p = prefs;
        return p != null ? p.getInt(KEY_ACCENT_COLOR_ARGB, inMemoryAccentArgb) : inMemoryAccentArgb;
    }

    public static void setCustomAccentArgb(int argb) {
        inMemoryAccentArgb = argb;
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_ACCENT_COLOR_ARGB, argb).apply();
    }

    static void clearTestState() {
        APPLIED_PATCHES.clear();
        IN_MEMORY_OVERRIDES.clear();
        inMemoryAccentArgb = DEFAULT_ACCENT_ARGB;
        prefs = null;
        appContext = null;
    }
}
