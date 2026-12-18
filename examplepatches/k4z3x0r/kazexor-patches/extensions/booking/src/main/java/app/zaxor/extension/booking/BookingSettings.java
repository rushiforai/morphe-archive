/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/booking/src/main/java/app/zaxor/extension/booking/BookingSettings.java

package app.zaxor.extension.booking;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.aurora.AuroraI18n;

public final class BookingSettings {

    private static final String PREFS_NAME = "zaxor_booking_prefs";
    public static final String KEY_SAFE_MODE = "bk_safe_mode";
    public static final String KEY_FLOATING_PILL = "bk_floating_pill";
    public static final String KEY_DIMMER_ALPHA = "bk_dimmer_alpha";
    public static final String KEY_REMEMBERED_SORT_ID = "bk_remembered_sort_id";
    public static final String KEY_SPOOF_COUNTRY = "bk_spoof_country";

    private static volatile String memoryRememberedSortId = null;
    private static volatile String memorySpoofCountry = "sg";
    private static final java.util.Map<String, Boolean> MEMORY_FEATURE_OVERRIDES = new ConcurrentHashMap<>();

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;
    private static final Set<String> APPLIED_PATCHES = ConcurrentHashMap.newKeySet();

    private BookingSettings() {}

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

    public static boolean isApplied(BookingPatchFeature feature) {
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

    public static boolean getFeatureEnabled(BookingPatchFeature feature) {
        if (feature == null) return false;
        SharedPreferences p = prefs;
        if (p == null) {
            Boolean ov = MEMORY_FEATURE_OVERRIDES.get(feature.prefKey);
            return ov != null ? ov : feature.defaultEnabled;
        }
        return p.getBoolean(feature.prefKey, feature.defaultEnabled);
    }

    public static void setFeatureEnabled(BookingPatchFeature feature, boolean enabled) {
        if (feature == null) return;
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putBoolean(feature.prefKey, enabled).apply();
        } else {
            MEMORY_FEATURE_OVERRIDES.put(feature.prefKey, enabled);
        }
    }

    public static boolean isActive(BookingPatchFeature feature) {
        if (feature == null || !isApplied(feature)) return false;
        if (isSafeMode() && feature != BookingPatchFeature.BIOMETRIC_APP_LOCK) return false;
        return getFeatureEnabled(feature);
    }

    public static boolean isVietnamese() {
        return AuroraI18n.isVietnamese(AuroraI18n.getActiveLanguageMode());
    }

    public static int getDimmerAlpha() {
        SharedPreferences p = prefs;
        return p != null ? Math.max(10, Math.min(75, p.getInt(KEY_DIMMER_ALPHA, 30))) : 30;
    }

    public static String getRememberedSortId() {
        SharedPreferences p = prefs;
        if (p != null) {
            String stored = p.getString(KEY_REMEMBERED_SORT_ID, null);
            if (stored != null && !stored.isEmpty()) return stored;
        }
        return memoryRememberedSortId;
    }

    public static void setRememberedSortId(String sortId) {
        if (sortId == null || sortId.isEmpty()) return;
        memoryRememberedSortId = sortId;
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_REMEMBERED_SORT_ID, sortId).apply();
    }

    public static String getSpoofCountryCode() {
        SharedPreferences p = prefs;
        if (p != null) {
            String stored = p.getString(KEY_SPOOF_COUNTRY, null);
            if (stored != null && !stored.isEmpty()) return stored;
        }
        return memorySpoofCountry;
    }

    public static void setSpoofCountryCode(String code) {
        if (code == null || code.trim().length() != 2) return;
        String clean = code.trim().toLowerCase(java.util.Locale.US);
        memorySpoofCountry = clean;
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_SPOOF_COUNTRY, clean).apply();
    }

    static void clearTestState() {
        APPLIED_PATCHES.clear();
        MEMORY_FEATURE_OVERRIDES.clear();
        prefs = null;
        appContext = null;
        memoryRememberedSortId = null;
        memorySpoofCountry = "sg";
    }
}
