/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/duolingo/src/main/java/app/zaxor/extension/duolingo/DuolingoSettings.java

package app.zaxor.extension.duolingo;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.aurora.AuroraI18n;

public final class DuolingoSettings {

    private static final String PREFS_NAME = "zaxor_duolingo_prefs";
    public static final String KEY_SAFE_MODE = "dl_safe_mode";
    public static final String KEY_FLOATING_PILL = "dl_floating_pill";
    public static final String KEY_DIMMER_ALPHA = "dl_dimmer_alpha";
    public static final String KEY_SCRIPT_SCALE_PCT = "dl_script_scale_pct";
    public static final String KEY_LOUDNESS_GAIN_MB = "dl_loudness_gain_mb";
    public static final String KEY_POMODORO_MINUTES = "dl_pomodoro_minutes";

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;
    private static final Set<String> APPLIED_PATCHES = ConcurrentHashMap.newKeySet();
    private static final java.util.Map<String, Boolean> TEST_OVERRIDES = new ConcurrentHashMap<>();

    private DuolingoSettings() {}

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
        if (prefs == null) {
            prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
    }

    public static void markApplied(String featureId) {
        if (featureId != null && !featureId.isEmpty()) {
            APPLIED_PATCHES.add(featureId);
        }
    }

    public static boolean isApplied(DuolingoPatchFeature feature) {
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

    public static boolean getFeatureEnabled(DuolingoPatchFeature feature) {
        if (feature == null) return false;
        SharedPreferences p = prefs;
        if (p == null) {
            Boolean override = TEST_OVERRIDES.get(feature.prefKey);
            return override != null ? override : feature.defaultEnabled;
        }
        return p.getBoolean(feature.prefKey, feature.defaultEnabled);
    }

    public static void setFeatureEnabled(DuolingoPatchFeature feature, boolean enabled) {
        if (feature == null) return;
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putBoolean(feature.prefKey, enabled).apply();
        } else {
            TEST_OVERRIDES.put(feature.prefKey, enabled);
        }
    }

    public static boolean isActive(DuolingoPatchFeature feature) {
        if (feature == null || !isApplied(feature)) return false;
        if (isSafeMode() && feature != DuolingoPatchFeature.BIOMETRIC_APP_LOCK) return false;
        return getFeatureEnabled(feature);
    }

    public static boolean isVietnamese() {
        return AuroraI18n.isVietnamese(AuroraI18n.getActiveLanguageMode());
    }

    public static int getDimmerAlpha() {
        SharedPreferences p = prefs;
        return p != null ? Math.max(10, Math.min(75, p.getInt(KEY_DIMMER_ALPHA, 30))) : 30;
    }

    public static int getScriptScalePercent() {
        SharedPreferences p = prefs;
        int raw = p != null ? p.getInt(KEY_SCRIPT_SCALE_PCT, 125) : 125;
        return DuolingoStudyStudio.clampScriptScalePercent(raw);
    }

    public static void setScriptScalePercent(int pct) {
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putInt(KEY_SCRIPT_SCALE_PCT, DuolingoStudyStudio.clampScriptScalePercent(pct)).apply();
        }
    }

    public static int getLoudnessGainMb() {
        SharedPreferences p = prefs;
        int raw = p != null ? p.getInt(KEY_LOUDNESS_GAIN_MB, 500) : 500;
        return DuolingoStudyStudio.clampGainMb(raw);
    }

    public static void setLoudnessGainMb(int gainMb) {
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putInt(KEY_LOUDNESS_GAIN_MB, DuolingoStudyStudio.clampGainMb(gainMb)).apply();
        }
    }

    public static int getPomodoroMinutes() {
        SharedPreferences p = prefs;
        int raw = p != null ? p.getInt(KEY_POMODORO_MINUTES, 20) : 20;
        return raw == 25 ? 25 : 20;
    }

    public static void setPomodoroMinutes(int minutes) {
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putInt(KEY_POMODORO_MINUTES, minutes == 25 ? 25 : 20).apply();
        }
    }

    static void clearTestState() {
        APPLIED_PATCHES.clear();
        TEST_OVERRIDES.clear();
        prefs = null;
        appContext = null;
    }
}
