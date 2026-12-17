/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/waze/src/main/java/app/zaxor/extension/waze/WazeSettings.java

package app.zaxor.extension.waze;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.aurora.AuroraI18n;

public final class WazeSettings {

    private static final String PREFS_NAME = "zaxor_waze_prefs";
    public static final String KEY_SAFE_MODE = "wz_safe_mode";
    public static final String KEY_FLOATING_PILL = "wz_floating_pill";
    public static final String KEY_DIMMER_ALPHA = "wz_dimmer_alpha";
    public static final String KEY_AUDIO_PARTNER_PKG = "wz_audio_partner_pkg";
    public static final String KEY_MAP_SKIN_MODE = "wz_map_skin_mode";

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;
    private static final Set<String> APPLIED_PATCHES = ConcurrentHashMap.newKeySet();
    private static final ConcurrentHashMap<String, Boolean> TEST_BOOL_PREFS = new ConcurrentHashMap<>();

    private WazeSettings() {}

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

    public static boolean isApplied(WazePatchFeature feature) {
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

    public static boolean getFeatureEnabled(WazePatchFeature feature) {
        if (feature == null) return false;
        SharedPreferences p = prefs;
        if (p == null) {
            Boolean v = TEST_BOOL_PREFS.get(feature.prefKey);
            return v != null ? v : feature.defaultEnabled;
        }
        return p.getBoolean(feature.prefKey, feature.defaultEnabled);
    }

    public static void setFeatureEnabled(WazePatchFeature feature, boolean enabled) {
        if (feature == null) return;
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putBoolean(feature.prefKey, enabled).apply();
        } else {
            TEST_BOOL_PREFS.put(feature.prefKey, enabled);
        }
    }

    public static boolean isActive(WazePatchFeature feature) {
        if (feature == null || !isApplied(feature)) return false;
        if (isSafeMode() && feature != WazePatchFeature.BIOMETRIC_APP_LOCK) return false;
        return getFeatureEnabled(feature);
    }

    public static boolean isVietnamese() {
        return AuroraI18n.isVietnamese(AuroraI18n.getActiveLanguageMode());
    }

    public static int getDimmerAlpha() {
        SharedPreferences p = prefs;
        return p != null ? Math.max(10, Math.min(75, p.getInt(KEY_DIMMER_ALPHA, 30))) : 30;
    }

    public static String getCustomAudioPartnerPackage() {
        SharedPreferences p = prefs;
        return p != null ? p.getString(KEY_AUDIO_PARTNER_PKG, "com.google.android.apps.youtube.music")
                : "com.google.android.apps.youtube.music";
    }

    public static void setCustomAudioPartnerPackage(String pkg) {
        SharedPreferences p = prefs;
        if (p != null && pkg != null && !pkg.trim().isEmpty()) {
            p.edit().putString(KEY_AUDIO_PARTNER_PKG, pkg.trim()).apply();
        }
    }

    public static String getMapSkinOverride() {
        SharedPreferences p = prefs;
        return p != null ? p.getString(KEY_MAP_SKIN_MODE, "night") : "night";
    }

    public static void setMapSkinOverride(String skin) {
        SharedPreferences p = prefs;
        if (p != null && skin != null && !skin.trim().isEmpty()) {
            p.edit().putString(KEY_MAP_SKIN_MODE, skin.trim()).apply();
        }
    }

    public static Context getAppContext() {
        return appContext;
    }

    static void clearTestState() {
        APPLIED_PATCHES.clear();
        TEST_BOOL_PREFS.clear();
        prefs = null;
        appContext = null;
    }
}
