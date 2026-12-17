/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookSettings.java
// Java / Android API 26+ / Strict isApplied-gated preferences for Facebook X0R

package app.zaxor.extension.facebook;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.aurora.AuroraI18n;

public final class FacebookSettings {

    private static final String PREFS_NAME = "zaxor_facebook_prefs";
    public static final String KEY_SAFE_MODE = "fb_safe_mode";
    public static final String KEY_FLOATING_PILL = "fb_floating_pill";
    public static final String KEY_KEYWORDS = "fb_muted_keywords";
    public static final String KEY_DIMMER_ALPHA = "fb_dimmer_alpha";
    public static final String KEY_VOLUME_CEILING = "fb_volume_ceiling";
    public static final String KEY_DOOMSCROLL_MIN = "fb_doomscroll_min";

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;
    private static final Set<String> APPLIED_PATCHES = ConcurrentHashMap.newKeySet();
    private static final ConcurrentHashMap<String, Boolean> IN_MEMORY_OVERRIDES = new ConcurrentHashMap<>();

    private FacebookSettings() {}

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

    public static boolean isApplied(FacebookPatchFeature feature) {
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

    public static boolean getFeatureEnabled(FacebookPatchFeature feature) {
        if (feature == null) return false;
        SharedPreferences p = prefs;
        if (p == null) {
            Boolean mem = IN_MEMORY_OVERRIDES.get(feature.prefKey);
            return mem != null ? mem : feature.defaultEnabled;
        }
        return p.getBoolean(feature.prefKey, feature.defaultEnabled);
    }

    public static void setFeatureEnabled(FacebookPatchFeature feature, boolean enabled) {
        if (feature == null) return;
        IN_MEMORY_OVERRIDES.put(feature.prefKey, enabled);
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(feature.prefKey, enabled).apply();
    }

    public static boolean isActive(FacebookPatchFeature feature) {
        if (feature == null || !isApplied(feature)) return false;
        if (isSafeMode() && feature != FacebookPatchFeature.BIOMETRIC_APP_LOCK) return false;
        return getFeatureEnabled(feature);
    }

    public static boolean isVietnamese() {
        return AuroraI18n.isVietnamese(AuroraI18n.getActiveLanguageMode());
    }

    public static String getMutedKeywords() {
        SharedPreferences p = prefs;
        return p != null ? p.getString(KEY_KEYWORDS, "") : "";
    }

    public static void setMutedKeywords(String csv) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_KEYWORDS, csv != null ? csv.trim() : "").apply();
    }

    public static int getDimmerAlpha() {
        SharedPreferences p = prefs;
        return p != null ? Math.max(10, Math.min(75, p.getInt(KEY_DIMMER_ALPHA, 30))) : 30;
    }

    public static void setDimmerAlpha(int alpha) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_DIMMER_ALPHA, Math.max(10, Math.min(75, alpha))).apply();
    }

    public static int getVolumeCeilingPercent() {
        SharedPreferences p = prefs;
        return p != null ? Math.max(10, Math.min(100, p.getInt(KEY_VOLUME_CEILING, 60))) : 60;
    }

    public static void setVolumeCeilingPercent(int pct) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_VOLUME_CEILING, Math.max(10, Math.min(100, pct))).apply();
    }

    public static int getDoomscrollMinutes() {
        SharedPreferences p = prefs;
        return p != null ? Math.max(5, Math.min(180, p.getInt(KEY_DOOMSCROLL_MIN, 30))) : 30;
    }

    public static void setDoomscrollMinutes(int mins) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_DOOMSCROLL_MIN, Math.max(5, Math.min(180, mins))).apply();
    }

    static void clearTestState() {
        APPLIED_PATCHES.clear();
        IN_MEMORY_OVERRIDES.clear();
        prefs = null;
        appContext = null;
    }
}
