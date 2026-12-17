/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/threads/src/main/java/app/zaxor/extension/threads/ThreadsSettings.java

package app.zaxor.extension.threads;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.aurora.AuroraI18n;

public final class ThreadsSettings {

    private static final String PREFS_NAME = "zaxor_threads_prefs";
    public static final String KEY_SAFE_MODE = "th_safe_mode";
    public static final String KEY_FLOATING_PILL = "th_floating_pill";
    public static final String KEY_DIMMER_ALPHA = "th_dimmer_alpha";
    public static final String KEY_SPOILER_KEYWORDS = "th_spoiler_keywords";
    public static final String KEY_SIM_REGION = "th_sim_region";
    public static final String KEY_COMMENT_FILTER_KEYWORDS = "th_comment_filter_keywords";
    public static final String KEY_FONT_STYLE = "th_font_style";
    public static final String KEY_HIDDEN_POST_BUTTONS = "th_hidden_post_buttons";

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;
    private static final Set<String> APPLIED_PATCHES = ConcurrentHashMap.newKeySet();

    private ThreadsSettings() {}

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

    public static boolean isApplied(ThreadsPatchFeature feature) {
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

    public static boolean getFeatureEnabled(ThreadsPatchFeature feature) {
        if (feature == null) return false;
        SharedPreferences p = prefs;
        if (p == null) return feature.defaultEnabled;
        return p.getBoolean(feature.prefKey, feature.defaultEnabled);
    }

    public static void setFeatureEnabled(ThreadsPatchFeature feature, boolean enabled) {
        if (feature == null) return;
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(feature.prefKey, enabled).apply();
    }

    public static boolean isActive(ThreadsPatchFeature feature) {
        if (feature == null || !isApplied(feature)) return false;
        if (isSafeMode() && feature != ThreadsPatchFeature.BIOMETRIC_APP_LOCK) return false;
        return getFeatureEnabled(feature);
    }

    public static boolean isVietnamese() {
        return AuroraI18n.isVietnamese(AuroraI18n.getActiveLanguageMode());
    }

    public static int getDimmerAlpha() {
        SharedPreferences p = prefs;
        return p != null ? Math.max(10, Math.min(75, p.getInt(KEY_DIMMER_ALPHA, 30))) : 30;
    }

    public static Context getAppContext() {
        return appContext;
    }

    public static String getSpoilerKeywords() {
        SharedPreferences p = prefs;
        return p != null ? p.getString(KEY_SPOILER_KEYWORDS, "") : "";
    }

    public static void setSpoilerKeywords(String csv) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_SPOILER_KEYWORDS, csv != null ? csv.trim() : "").apply();
    }

    public static String getSimRegionIso() {
        SharedPreferences p = prefs;
        String v = p != null ? p.getString(KEY_SIM_REGION, "us") : "us";
        if (v == null || v.trim().length() != 2) return "us";
        return v.trim().toLowerCase(java.util.Locale.US);
    }

    public static void setSimRegionIso(String iso) {
        SharedPreferences p = prefs;
        String clean = (iso != null && iso.trim().length() == 2) ? iso.trim().toLowerCase(java.util.Locale.US) : "us";
        if (p != null) p.edit().putString(KEY_SIM_REGION, clean).apply();
    }

    public static String getCommentFilterKeywords() {
        SharedPreferences p = prefs;
        return p != null ? p.getString(KEY_COMMENT_FILTER_KEYWORDS, "") : "";
    }

    public static void setCommentFilterKeywords(String csv) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_COMMENT_FILTER_KEYWORDS, csv != null ? csv.trim() : "").apply();
    }

    public static int getFontStyle() {
        SharedPreferences p = prefs;
        return p != null ? Math.max(0, Math.min(3, p.getInt(KEY_FONT_STYLE, 0))) : 0;
    }

    public static void setFontStyle(int style) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_FONT_STYLE, Math.max(0, Math.min(3, style))).apply();
    }

    public static String getHiddenPostButtons() {
        SharedPreferences p = prefs;
        return p != null ? p.getString(KEY_HIDDEN_POST_BUTTONS, "share,repost") : "share,repost";
    }

    public static void setHiddenPostButtons(String csv) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_HIDDEN_POST_BUTTONS, csv != null ? csv.trim().toLowerCase(java.util.Locale.US) : "").apply();
    }

    static void clearTestState() {
        APPLIED_PATCHES.clear();
        prefs = null;
        appContext = null;
    }
}
