/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramSettings.java
// Java / Android API 26+ / Live-toggleable preference store with strict isApplied gating

package app.zaxor.extension.instagram;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class InstagramSettings {

    private static final String PREFS_NAME = "kazexor_instagram_x0r_prefs";
    private static final String KEY_MASTER_PAUSE = "ig_master_pause";
    private static final String KEY_FLOATING_PILL = "ig_floating_pill";
    private static final String KEY_FONT_SCALE_PCT = "ig_font_scale_pct";
    private static final String KEY_VEIL_ALPHA_PCT = "ig_veil_alpha_pct";
    private static final String KEY_EAR_CEILING_PCT = "ig_ear_ceiling_pct";
    private static final String KEY_DOOMSCROLL_LIMIT_MIN = "ig_doomscroll_limit_min";
    private static final String KEY_CURFEW_START_HOUR = "ig_curfew_start_hour";
    private static final String KEY_CURFEW_END_HOUR = "ig_curfew_end_hour";
    private static final String KEY_PROXY_SPEC = "ig_proxy_spec";
    private static final String KEY_TARGET_REFRESH_HZ = "ig_target_refresh_hz";

    private static final Set<String> APPLIED_IDS = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final ConcurrentHashMap<String, Boolean> MEM_BOOLS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Integer> MEM_INTS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, String> MEM_STRINGS = new ConcurrentHashMap<>();

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;

    private InstagramSettings() {}

    public static void init(Context ctx) {
        if (ctx == null) return;
        appContext = ctx.getApplicationContext();
        if (appContext == null) appContext = ctx;
        app.zaxor.aurora.AuroraFlagLabStore.registerContext(appContext);
        try {
            prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
        }
    }

    public static Context getAppContext() {
        return appContext;
    }

    public static void markApplied(String featureId) {
        InstagramPatchFeature feature = InstagramPatchFeature.byId(featureId);
        if (feature != null && feature.hasRuntimeControl()) APPLIED_IDS.add(feature.id);
    }

    public static boolean isApplied(InstagramPatchFeature f) {
        return f != null && APPLIED_IDS.contains(f.id);
    }

    public static int appliedCount() {
        return APPLIED_IDS.size();
    }

    public static boolean isMasterPaused() {
        return getBool(KEY_MASTER_PAUSE, false);
    }

    public static void setMasterPaused(boolean paused) {
        setBool(KEY_MASTER_PAUSE, paused);
    }

    /** Floating X0R pill strictly defaults OFF (false); users opt in live inside Instagram X0R Settings Hub. */
    public static boolean isFloatingPillEnabled() {
        return getBool(KEY_FLOATING_PILL, false);
    }

    public static void setFloatingPillEnabled(boolean enabled) {
        setBool(KEY_FLOATING_PILL, enabled);
    }

    public static boolean isFeatureEnabled(InstagramPatchFeature f) {
        if (f == null) return false;
        return getBool("feat_" + f.id, f.defaultEnabled);
    }

    public static void setFeatureEnabled(InstagramPatchFeature f, boolean enabled) {
        if (f == null) return;
        setBool("feat_" + f.id, enabled);
    }

    public static boolean isFeatureActive(InstagramPatchFeature f) {
        if (f == null) return false;
        if (isMasterPaused()) return false;
        if (!isApplied(f)) return false;
        return isFeatureEnabled(f);
    }

    public static int activeCount() {
        int count = 0;
        for (InstagramPatchFeature f : InstagramPatchFeature.values()) {
            if (isFeatureActive(f)) count++;
        }
        return count;
    }

    public static int getFontScalePercent() {
        return clamp(getInt(KEY_FONT_SCALE_PCT, 100), 75, 140);
    }

    public static void setFontScalePercent(int pct) {
        setInt(KEY_FONT_SCALE_PCT, clamp(pct, 75, 140));
    }

    public static int getVeilAlphaPercent() {
        return clamp(getInt(KEY_VEIL_ALPHA_PCT, 28), 5, 70);
    }

    public static void setVeilAlphaPercent(int pct) {
        setInt(KEY_VEIL_ALPHA_PCT, clamp(pct, 5, 70));
    }

    public static int getEarCeilingPercent() {
        return clamp(getInt(KEY_EAR_CEILING_PCT, 75), 35, 100);
    }

    public static void setEarCeilingPercent(int pct) {
        setInt(KEY_EAR_CEILING_PCT, clamp(pct, 35, 100));
    }

    public static int getDoomscrollLimitMinutes() {
        return clamp(getInt(KEY_DOOMSCROLL_LIMIT_MIN, 30), 5, 240);
    }

    public static void setDoomscrollLimitMinutes(int mins) {
        setInt(KEY_DOOMSCROLL_LIMIT_MIN, clamp(mins, 5, 240));
    }

    public static int getCurfewStartHour() {
        return clamp(getInt(KEY_CURFEW_START_HOUR, 23), 0, 23);
    }

    public static int getCurfewEndHour() {
        return clamp(getInt(KEY_CURFEW_END_HOUR, 6), 0, 23);
    }

    public static void setCurfewWindow(int startHour, int endHour) {
        setInt(KEY_CURFEW_START_HOUR, clamp(startHour, 0, 23));
        setInt(KEY_CURFEW_END_HOUR, clamp(endHour, 0, 23));
    }

    public static String getProxySpec() {
        return getString(KEY_PROXY_SPEC, "");
    }

    public static void setProxySpec(String spec) {
        setString(KEY_PROXY_SPEC, spec != null ? spec.trim() : "");
    }

    /** Target refresh rate in Hz: 0 = Auto/Max, 60, 90, or 120. */
    public static int getTargetRefreshHz() {
        int hz = getInt(KEY_TARGET_REFRESH_HZ, 0);
        if (hz == 60 || hz == 90 || hz == 120) return hz;
        return 0;
    }

    public static void setTargetRefreshHz(int hz) {
        int normalized = (hz == 60 || hz == 90 || hz == 120) ? hz : 0;
        setInt(KEY_TARGET_REFRESH_HZ, normalized);
    }

    public static boolean isVietnamese() {
        try {
            return "vi".equalsIgnoreCase(Locale.getDefault().getLanguage());
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String exportProfileJson() {
        try {
            JSONObject obj = new JSONObject();
            obj.put("schema", "kazexor-ig-x0r-v1");
            obj.put("masterPause", isMasterPaused());
            obj.put("fontScalePct", getFontScalePercent());
            obj.put("veilAlphaPct", getVeilAlphaPercent());
            obj.put("earCeilingPct", getEarCeilingPercent());
            obj.put("doomscrollLimitMin", getDoomscrollLimitMinutes());
            obj.put("targetRefreshHz", getTargetRefreshHz());
            JSONObject feats = new JSONObject();
            for (InstagramPatchFeature f : InstagramPatchFeature.values()) {
                if (f.hasRuntimeControl()) feats.put(f.id, isFeatureEnabled(f));
            }
            obj.put("features", feats);
            return obj.toString(2);
        } catch (Throwable ignored) {
            return "{}";
        }
    }

    public static int importProfileJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) return 0;
        int imported = 0;
        try {
            JSONObject obj = new JSONObject(raw);
            if (obj.has("masterPause")) {
                setMasterPaused(obj.optBoolean("masterPause", false));
                imported++;
            }
            if (obj.has("fontScalePct")) {
                setFontScalePercent(obj.optInt("fontScalePct", 100));
                imported++;
            }
            if (obj.has("veilAlphaPct")) {
                setVeilAlphaPercent(obj.optInt("veilAlphaPct", 28));
                imported++;
            }
            if (obj.has("earCeilingPct")) {
                setEarCeilingPercent(obj.optInt("earCeilingPct", 75));
                imported++;
            }
            if (obj.has("doomscrollLimitMin")) {
                setDoomscrollLimitMinutes(obj.optInt("doomscrollLimitMin", 30));
                imported++;
            }
            if (obj.has("targetRefreshHz")) {
                setTargetRefreshHz(obj.optInt("targetRefreshHz", 0));
                imported++;
            }
            JSONObject feats = obj.optJSONObject("features");
            if (feats != null) {
                for (InstagramPatchFeature f : InstagramPatchFeature.values()) {
                    if (f.hasRuntimeControl() && feats.has(f.id)) {
                        setFeatureEnabled(f, feats.optBoolean(f.id, f.defaultEnabled));
                        imported++;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return imported;
    }

    public static void clearTestState() {
        APPLIED_IDS.clear();
        MEM_BOOLS.clear();
        MEM_INTS.clear();
        MEM_STRINGS.clear();
        prefs = null;
        appContext = null;
    }

    private static boolean getBool(String key, boolean def) {
        Boolean mem = MEM_BOOLS.get(key);
        if (mem != null) return mem;
        SharedPreferences sp = prefs;
        if (sp != null) {
            try {
                boolean v = sp.getBoolean(key, def);
                MEM_BOOLS.put(key, v);
                return v;
            } catch (Throwable ignored) {
            }
        }
        return def;
    }

    private static void setBool(String key, boolean value) {
        MEM_BOOLS.put(key, value);
        SharedPreferences sp = prefs;
        if (sp != null) {
            try {
                sp.edit().putBoolean(key, value).apply();
            } catch (Throwable ignored) {
            }
        }
    }

    static int getInt(String key, int def) {
        Integer mem = MEM_INTS.get(key);
        if (mem != null) return mem;
        SharedPreferences sp = prefs;
        if (sp != null) {
            try {
                int v = sp.getInt(key, def);
                MEM_INTS.put(key, v);
                return v;
            } catch (Throwable ignored) {
            }
        }
        return def;
    }

    static void setInt(String key, int value) {
        MEM_INTS.put(key, value);
        SharedPreferences sp = prefs;
        if (sp != null) {
            try {
                sp.edit().putInt(key, value).apply();
            } catch (Throwable ignored) {
            }
        }
    }

    static String getString(String key, String def) {
        String mem = MEM_STRINGS.get(key);
        if (mem != null) return mem;
        SharedPreferences sp = prefs;
        if (sp != null) {
            try {
                String v = sp.getString(key, def);
                if (v != null) MEM_STRINGS.put(key, v);
                return v != null ? v : def;
            } catch (Throwable ignored) {
            }
        }
        return def;
    }

    static void setString(String key, String value) {
        MEM_STRINGS.put(key, value != null ? value : "");
        SharedPreferences sp = prefs;
        if (sp != null) {
            try {
                sp.edit().putString(key, value != null ? value : "").apply();
            } catch (Throwable ignored) {
            }
        }
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
