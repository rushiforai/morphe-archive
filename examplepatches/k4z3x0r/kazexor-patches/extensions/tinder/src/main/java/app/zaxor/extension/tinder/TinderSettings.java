/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderSettings.java

package app.zaxor.extension.tinder;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.aurora.AuroraI18n;

public final class TinderSettings {

    private static final String PREFS_NAME = "zaxor_tinder_prefs";
    public static final String KEY_SAFE_MODE = "td_safe_mode";
    public static final String KEY_FLOATING_PILL = "td_floating_pill";
    public static final String KEY_DIMMER_ALPHA = "td_dimmer_alpha";
    public static final String KEY_CONFIRM_SUPER_LIKE = "td_confirm_super_like";
    public static final String KEY_PREVENT_ACCIDENTAL_BOOST = "td_prevent_accidental_boost";
    public static final String KEY_CONFIRM_LEFT_SWIPE = "td_confirm_left_swipe";
    public static final String KEY_CONFIRM_RIGHT_SWIPE = "td_confirm_right_swipe";
    public static final String KEY_SHOW_EXACT_DISTANCE_KM = "td_show_exact_distance_km";
    public static final String KEY_EXPAND_FULL_BIO = "td_expand_full_bio";
    public static final String KEY_INCOGNITO_CLIPBOARD = "td_incognito_clipboard";

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;
    private static final Set<String> APPLIED_PATCHES = ConcurrentHashMap.newKeySet();

    private TinderSettings() {}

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

    public static boolean isApplied(TinderPatchFeature feature) {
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

    public static boolean getFeatureEnabled(TinderPatchFeature feature) {
        if (feature == null) return false;
        SharedPreferences p = prefs;
        if (p == null) return feature.defaultEnabled;
        return p.getBoolean(feature.prefKey, feature.defaultEnabled);
    }

    public static void setFeatureEnabled(TinderPatchFeature feature, boolean enabled) {
        if (feature == null) return;
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(feature.prefKey, enabled).apply();
    }

    public static boolean isActive(TinderPatchFeature feature) {
        if (feature == null || !isApplied(feature)) return false;
        if (isSafeMode() && feature != TinderPatchFeature.BIOMETRIC_APP_LOCK) return false;
        return getFeatureEnabled(feature);
    }

    public static boolean isVietnamese() {
        return AuroraI18n.isVietnamese(AuroraI18n.getActiveLanguageMode());
    }

    public static int getDimmerAlpha() {
        SharedPreferences p = prefs;
        return p != null ? Math.max(10, Math.min(75, p.getInt(KEY_DIMMER_ALPHA, 30))) : 30;
    }

    public static boolean isConfirmSuperLikeEnabled() {
        if (isSafeMode() || !isApplied(TinderPatchFeature.SUPERLIKE_ACCIDENT_GUARD)) return false;
        SharedPreferences p = prefs;
        if (p != null && p.contains(KEY_CONFIRM_SUPER_LIKE)) {
            return p.getBoolean(KEY_CONFIRM_SUPER_LIKE, true);
        }
        return getFeatureEnabled(TinderPatchFeature.SUPERLIKE_ACCIDENT_GUARD);
    }

    public static void setConfirmSuperLikeEnabled(boolean enabled) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_CONFIRM_SUPER_LIKE, enabled).apply();
    }

    public static boolean isPreventAccidentalBoostEnabled() {
        if (isSafeMode() || !isApplied(TinderPatchFeature.SUPERLIKE_ACCIDENT_GUARD)) return false;
        SharedPreferences p = prefs;
        if (p != null && p.contains(KEY_PREVENT_ACCIDENTAL_BOOST)) {
            return p.getBoolean(KEY_PREVENT_ACCIDENTAL_BOOST, true);
        }
        return getFeatureEnabled(TinderPatchFeature.SUPERLIKE_ACCIDENT_GUARD);
    }

    public static void setPreventAccidentalBoostEnabled(boolean enabled) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_PREVENT_ACCIDENTAL_BOOST, enabled).apply();
    }

    public static boolean isConfirmLeftSwipeEnabled() {
        if (isSafeMode() || !isApplied(TinderPatchFeature.SUPERLIKE_ACCIDENT_GUARD)) return false;
        SharedPreferences p = prefs;
        return p != null && p.getBoolean(KEY_CONFIRM_LEFT_SWIPE, false);
    }

    public static void setConfirmLeftSwipeEnabled(boolean enabled) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_CONFIRM_LEFT_SWIPE, enabled).apply();
    }

    public static boolean isConfirmRightSwipeEnabled() {
        if (isSafeMode() || !isApplied(TinderPatchFeature.SUPERLIKE_ACCIDENT_GUARD)) return false;
        SharedPreferences p = prefs;
        return p != null && p.getBoolean(KEY_CONFIRM_RIGHT_SWIPE, false);
    }

    public static void setConfirmRightSwipeEnabled(boolean enabled) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_CONFIRM_RIGHT_SWIPE, enabled).apply();
    }

    public static boolean isShowExactDistanceKmEnabled() {
        if (isSafeMode() || !isApplied(TinderPatchFeature.QUICK_BIO_TRANSLATOR)) return false;
        SharedPreferences p = prefs;
        return p != null && p.getBoolean(KEY_SHOW_EXACT_DISTANCE_KM, false);
    }

    public static void setShowExactDistanceKmEnabled(boolean enabled) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_SHOW_EXACT_DISTANCE_KM, enabled).apply();
    }

    public static boolean isExpandFullBioPreviewEnabled() {
        if (isSafeMode() || !isApplied(TinderPatchFeature.QUICK_BIO_TRANSLATOR)) return false;
        SharedPreferences p = prefs;
        if (p != null && p.contains(KEY_EXPAND_FULL_BIO)) {
            return p.getBoolean(KEY_EXPAND_FULL_BIO, true);
        }
        return getFeatureEnabled(TinderPatchFeature.QUICK_BIO_TRANSLATOR);
    }

    public static void setExpandFullBioPreviewEnabled(boolean enabled) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_EXPAND_FULL_BIO, enabled).apply();
    }

    public static boolean isIncognitoClipboardEnabled() {
        if (isSafeMode() || !isApplied(TinderPatchFeature.LINK_SANITIZER)) return false;
        SharedPreferences p = prefs;
        return p != null && p.getBoolean(KEY_INCOGNITO_CLIPBOARD, false);
    }

    public static void setIncognitoClipboardEnabled(boolean enabled) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_INCOGNITO_CLIPBOARD, enabled).apply();
    }

    static void clearTestState() {
        APPLIED_PATCHES.clear();
        prefs = null;
        appContext = null;
    }
}
