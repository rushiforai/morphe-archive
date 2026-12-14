/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/fblite/src/main/java/app/zaxor/extension/fblite/FbLiteSettings.java
// Java / Android API 26+ / Live-toggleable preference store with strict isApplied gating

package app.zaxor.extension.fblite;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class FbLiteSettings {

    private static final String PREFS_NAME = "kazexor_fblite_x0r_prefs";
    private static final String KEY_MASTER_PAUSE = "fblite_master_pause";
    private static final String KEY_FLOATING_PILL = "fblite_floating_pill";
    private static final String KEY_FONT_SCALE_PCT = "fblite_font_scale_pct";
    private static final String KEY_VEIL_ALPHA_PCT = "fblite_veil_alpha_pct";
    private static final String KEY_EAR_CEILING_PCT = "fblite_ear_ceiling_pct";
    private static final String KEY_KEYWORDS = "fblite_filter_keywords";
    private static final String KEY_PIN_HASH = "fblite_lock_pin";
    private static final String KEY_SEEK_STEP_SEC = "fblite_seek_step_sec";
    private static final String KEY_AUTO_NEXT_REEL = "fblite_auto_next_reel";
    private static final String KEY_FOCUS_LIMIT_MIN = "fblite_focus_limit_min";
    private static final String KEY_CACHE_LIMIT_MB = "fblite_cache_limit_mb";
    private static final String KEY_HIDDEN_TABS = "fblite_hidden_tabs";

    private static final Set<String> APPLIED_IDS = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final ConcurrentHashMap<String, Boolean> MEM_BOOLS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Integer> MEM_INTS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, String> MEM_STRINGS = new ConcurrentHashMap<>();

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;

    private FbLiteSettings() {}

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
        if (featureId != null && !featureId.isEmpty()) {
            APPLIED_IDS.add(featureId);
        }
    }

    public static boolean isApplied(FbLitePatchFeature f) {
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

    /** Floating X0R pill strictly defaults OFF (false); users opt in live inside Facebook Lite X0R Settings Hub. */
    public static boolean isFloatingPillEnabled() {
        return getBool(KEY_FLOATING_PILL, false);
    }

    public static void setFloatingPillEnabled(boolean enabled) {
        setBool(KEY_FLOATING_PILL, enabled);
    }

    public static boolean isFeatureEnabled(FbLitePatchFeature f) {
        if (f == null) return false;
        return getBool("feat_" + f.id, f.defaultEnabled);
    }

    public static void setFeatureEnabled(FbLitePatchFeature f, boolean enabled) {
        if (f == null) return;
        setBool("feat_" + f.id, enabled);
    }

    public static boolean isFeatureActive(FbLitePatchFeature f) {
        if (f == null) return false;
        if (isMasterPaused()) return false;
        if (!isApplied(f)) return false;
        return isFeatureEnabled(f);
    }

    public static int activeCount() {
        int count = 0;
        for (FbLitePatchFeature f : FbLitePatchFeature.values()) {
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

    public static String getFilterKeywords() {
        return getString(KEY_KEYWORDS, "");
    }

    public static void setFilterKeywords(String csv) {
        setString(KEY_KEYWORDS, csv != null ? csv.trim() : "");
    }

    public static String getLockPin() {
        return getString(KEY_PIN_HASH, "");
    }

    public static void setLockPin(String pin) {
        setString(KEY_PIN_HASH, pin != null ? pin.trim() : "");
    }

    public static int getSeekStepSeconds() {
        return clamp(getInt(KEY_SEEK_STEP_SEC, 10), 5, 30);
    }

    public static void setSeekStepSeconds(int sec) {
        setInt(KEY_SEEK_STEP_SEC, clamp(sec, 5, 30));
    }

    public static boolean isAutoNextReelEnabled() {
        return getBool(KEY_AUTO_NEXT_REEL, false);
    }

    public static void setAutoNextReelEnabled(boolean enabled) {
        setBool(KEY_AUTO_NEXT_REEL, enabled);
    }

    public static int getFocusLimitMinutes() {
        return clamp(getInt(KEY_FOCUS_LIMIT_MIN, 30), 5, 240);
    }

    public static void setFocusLimitMinutes(int mins) {
        setInt(KEY_FOCUS_LIMIT_MIN, clamp(mins, 5, 240));
    }

    public static int getCacheLimitMb() {
        return clamp(getInt(KEY_CACHE_LIMIT_MB, 150), 30, 1024);
    }

    public static void setCacheLimitMb(int mb) {
        setInt(KEY_CACHE_LIMIT_MB, clamp(mb, 30, 1024));
    }

    public static String getHiddenTabsCsv() {
        return getString(KEY_HIDDEN_TABS, "marketplace,reels,video");
    }

    public static void setHiddenTabsCsv(String csv) {
        setString(KEY_HIDDEN_TABS, csv != null ? csv.trim() : "");
    }

    public static boolean isVietnamese() {
        Locale loc = Locale.getDefault();
        return loc != null && "vi".equalsIgnoreCase(loc.getLanguage());
    }

    public static String exportProfileJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("app", "com.facebook.lite");
            root.put("schema", 1);
            root.put("master_pause", isMasterPaused());
            root.put("floating_pill", isFloatingPillEnabled());
            root.put("font_scale_pct", getFontScalePercent());
            root.put("veil_alpha_pct", getVeilAlphaPercent());
            root.put("ear_ceiling_pct", getEarCeilingPercent());
            root.put("keywords", getFilterKeywords());
            JSONObject feats = new JSONObject();
            for (FbLitePatchFeature f : FbLitePatchFeature.values()) {
                feats.put(f.id, isFeatureEnabled(f));
            }
            root.put("features", feats);
            return root.toString(2);
        } catch (Throwable ignored) {
            return "{}";
        }
    }

    public static boolean importProfileJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) return false;
        try {
            JSONObject root = new JSONObject(raw);
            if (root.has("master_pause")) setMasterPaused(root.optBoolean("master_pause", false));
            if (root.has("floating_pill")) setFloatingPillEnabled(root.optBoolean("floating_pill", false));
            if (root.has("font_scale_pct")) setFontScalePercent(root.optInt("font_scale_pct", 100));
            if (root.has("veil_alpha_pct")) setVeilAlphaPercent(root.optInt("veil_alpha_pct", 28));
            if (root.has("ear_ceiling_pct")) setEarCeilingPercent(root.optInt("ear_ceiling_pct", 75));
            if (root.has("keywords")) setFilterKeywords(root.optString("keywords", ""));
            JSONObject feats = root.optJSONObject("features");
            if (feats != null) {
                for (FbLitePatchFeature f : FbLitePatchFeature.values()) {
                    if (feats.has(f.id)) {
                        setFeatureEnabled(f, feats.optBoolean(f.id, f.defaultEnabled));
                    }
                }
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void resetForTests() {
        APPLIED_IDS.clear();
        MEM_BOOLS.clear();
        MEM_INTS.clear();
        MEM_STRINGS.clear();
        prefs = null;
        appContext = null;
    }

    private static boolean getBool(String key, boolean defVal) {
        Boolean cached = MEM_BOOLS.get(key);
        if (cached != null) return cached;
        SharedPreferences p = prefs;
        if (p != null) {
            try {
                boolean v = p.getBoolean(key, defVal);
                MEM_BOOLS.put(key, v);
                return v;
            } catch (Throwable ignored) {
            }
        }
        return defVal;
    }

    private static void setBool(String key, boolean val) {
        MEM_BOOLS.put(key, val);
        SharedPreferences p = prefs;
        if (p != null) {
            try {
                p.edit().putBoolean(key, val).apply();
            } catch (Throwable ignored) {
            }
        }
    }

    private static int getInt(String key, int defVal) {
        Integer cached = MEM_INTS.get(key);
        if (cached != null) return cached;
        SharedPreferences p = prefs;
        if (p != null) {
            try {
                int v = p.getInt(key, defVal);
                MEM_INTS.put(key, v);
                return v;
            } catch (Throwable ignored) {
            }
        }
        return defVal;
    }

    private static void setInt(String key, int val) {
        MEM_INTS.put(key, val);
        SharedPreferences p = prefs;
        if (p != null) {
            try {
                p.edit().putInt(key, val).apply();
            } catch (Throwable ignored) {
            }
        }
    }

    private static String getString(String key, String defVal) {
        String cached = MEM_STRINGS.get(key);
        if (cached != null) return cached;
        SharedPreferences p = prefs;
        if (p != null) {
            try {
                String v = p.getString(key, defVal);
                if (v != null) {
                    MEM_STRINGS.put(key, v);
                    return v;
                }
            } catch (Throwable ignored) {
            }
        }
        return defVal;
    }

    private static void setString(String key, String val) {
        if (val != null) MEM_STRINGS.put(key, val);
        SharedPreferences p = prefs;
        if (p != null) {
            try {
                p.edit().putString(key, val).apply();
            } catch (Throwable ignored) {
            }
        }
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
