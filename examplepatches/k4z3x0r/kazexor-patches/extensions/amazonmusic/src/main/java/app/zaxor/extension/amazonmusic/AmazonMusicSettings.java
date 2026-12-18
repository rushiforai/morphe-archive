/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/amazonmusic/src/main/java/app/zaxor/extension/amazonmusic/AmazonMusicSettings.java

package app.zaxor.extension.amazonmusic;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.aurora.AuroraI18n;

public final class AmazonMusicSettings {

    private static final String PREFS_NAME = "zaxor_amazonmusic_prefs";
    public static final String KEY_SAFE_MODE = "am_safe_mode";
    public static final String KEY_FLOATING_PILL = "am_floating_pill";
    public static final String KEY_DIMMER_ALPHA = "am_dimmer_alpha";
    public static final String KEY_EQ_PRESET = "am_eq_preset";
    public static final String KEY_BASS_STRENGTH = "am_bass_strength";
    public static final String KEY_LOUDNESS_GAIN_MB = "am_loudness_gain_mb";
    public static final String KEY_VOLUME_CEILING_PCT = "am_volume_ceiling_pct";

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;
    private static final Set<String> APPLIED_PATCHES = ConcurrentHashMap.newKeySet();
    private static final ConcurrentHashMap<String, Boolean> IN_MEMORY_OVERRIDES = new ConcurrentHashMap<>();

    private AmazonMusicSettings() {}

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

    public static boolean isApplied(AmazonMusicPatchFeature feature) {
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

    public static boolean getFeatureEnabled(AmazonMusicPatchFeature feature) {
        if (feature == null) return false;
        SharedPreferences p = prefs;
        if (p == null) {
            Boolean mem = IN_MEMORY_OVERRIDES.get(feature.prefKey);
            return mem != null ? mem : feature.defaultEnabled;
        }
        return p.getBoolean(feature.prefKey, feature.defaultEnabled);
    }

    public static void setFeatureEnabled(AmazonMusicPatchFeature feature, boolean enabled) {
        if (feature == null) return;
        IN_MEMORY_OVERRIDES.put(feature.prefKey, enabled);
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(feature.prefKey, enabled).apply();
    }

    public static boolean isActive(AmazonMusicPatchFeature feature) {
        if (feature == null || !isApplied(feature)) return false;
        if (isSafeMode() && feature != AmazonMusicPatchFeature.SETTINGS_HUB) return false;
        return getFeatureEnabled(feature);
    }

    public static int getDimmerAlpha() {
        SharedPreferences p = prefs;
        return p != null ? p.getInt(KEY_DIMMER_ALPHA, 32) : 32;
    }

    public static void setDimmerAlpha(int pct) {
        int clamped = Math.max(5, Math.min(75, pct));
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_DIMMER_ALPHA, clamped).apply();
    }

    public static int getEqPreset() {
        SharedPreferences p = prefs;
        return p != null ? p.getInt(KEY_EQ_PRESET, 0) : 0;
    }

    public static void setEqPreset(int preset) {
        int clamped = Math.max(0, Math.min(5, preset));
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_EQ_PRESET, clamped).apply();
    }

    public static int getBassStrength() {
        SharedPreferences p = prefs;
        return p != null ? p.getInt(KEY_BASS_STRENGTH, 0) : 0;
    }

    public static void setBassStrength(int strength) {
        int clamped = Math.max(0, Math.min(1000, strength));
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_BASS_STRENGTH, clamped).apply();
    }

    public static int getLoudnessGainMb() {
        SharedPreferences p = prefs;
        return p != null ? p.getInt(KEY_LOUDNESS_GAIN_MB, 0) : 0;
    }

    public static void setLoudnessGainMb(int gainMb) {
        int clamped = Math.max(0, Math.min(900, gainMb));
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_LOUDNESS_GAIN_MB, clamped).apply();
    }

    public static int getVolumeCeilingPct() {
        SharedPreferences p = prefs;
        return p != null ? p.getInt(KEY_VOLUME_CEILING_PCT, 85) : 85;
    }

    public static void setVolumeCeilingPct(int pct) {
        int clamped = Math.max(40, Math.min(100, pct));
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_VOLUME_CEILING_PCT, clamped).apply();
    }

    public static boolean isVietnamese() {
        return AuroraI18n.isVietnamese(AuroraI18n.getActiveLanguageMode());
    }

    static void resetForTesting() {
        APPLIED_PATCHES.clear();
        IN_MEMORY_OVERRIDES.clear();
        prefs = null;
        appContext = null;
    }
}
