/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailSettings.java
// Java / Android API 26+ / Thread-safe preferences, Quick Profiles + Undo, App Lock grace & non-sensitive JSON Backup

package app.zaxor.extension.gmail;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.aurora.AuroraI18n;

@SuppressWarnings("unused")
public final class GmailSettings {

    public static final String PREFS_NAME = "zaxor_gmail_patches";
    public static final String KEY_LANGUAGE = "gmail_language";
    public static final String KEY_MASTER_PAUSE = "gmail_master_pause";
    public static final String KEY_DIMMER_LEVEL = "gmail_dimmer_level";
    public static final String KEY_DIMMER_WARM = "gmail_dimmer_warm";
    public static final String KEY_KEEP_AWAKE = "gmail_keep_awake";
    public static final String KEY_MAX_REFRESH = "gmail_max_refresh";
    public static final String KEY_LOCK_GRACE_SEC = "gmail_lock_grace_sec";
    public static final String KEY_PILL_X = "gmail_pill_x";
    public static final String KEY_PILL_Y = "gmail_pill_y";

    private static final String KEY_UNDO_SNAPSHOT = "gmail_profile_undo_snapshot";
    private static final int MAX_JSON_CHARS = 64 * 1024;
    private static final int MAX_JSON_FEATURES = 128;

    private static final Set<String> EXPORT_EXCLUDED_FEATURES;
    private static final Set<String> SECURITY_EXEMPT_FEATURES;
    static {
        Set<String> s = new HashSet<>();
        s.add(GmailPatchFeature.BIOMETRIC_APP_LOCK.featureId);
        EXPORT_EXCLUDED_FEATURES = Collections.unmodifiableSet(s);
        Set<String> sec = new HashSet<>();
        sec.add(GmailPatchFeature.BIOMETRIC_APP_LOCK.featureId);
        sec.add(GmailPatchFeature.PRIVACY_RECENTS_SHIELD.featureId);
        SECURITY_EXEMPT_FEATURES = Collections.unmodifiableSet(sec);
    }

    private static final Set<String> APPLIED_FEATURES = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Map<String, String> PATCH_DEFAULTS = new ConcurrentHashMap<>();
    private static volatile SharedPreferences prefs;
    private static volatile Context appContext;

    private GmailSettings() {
    }

    public static void markApplied(String featureId) {
        if (featureId != null && !featureId.isEmpty()) APPLIED_FEATURES.add(featureId);
    }

    public static void applyPatchDefault(String keyEqValue) {
        if (keyEqValue == null) return;
        int eq = keyEqValue.indexOf('=');
        if (eq <= 0) return;
        String k = keyEqValue.substring(0, eq).trim();
        String v = keyEqValue.substring(eq + 1).trim();
        if (!k.isEmpty()) PATCH_DEFAULTS.put(k, v);
    }

    public static void init(Context context) {
        if (context == null) return;
        try {
            if (android.os.Build.VERSION.SDK_INT >= 28 && android.os.Process.isIsolated()) return;
        } catch (Throwable ignored) {
            return;
        }
        Context app = context.getApplicationContext();
        Context target = app != null ? app : context;
        appContext = target;
        if (prefs == null) {
            synchronized (GmailSettings.class) {
                if (prefs == null) {
                    try {
                        prefs = target.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
    }

    public static Context getAppContext() {
        return appContext;
    }

    static void initForTests(SharedPreferences testPrefs) {
        prefs = testPrefs;
    }

    static void clearForTests() {
        APPLIED_FEATURES.clear();
        PATCH_DEFAULTS.clear();
        prefs = null;
        appContext = null;
    }

    public static boolean isApplied(GmailPatchFeature f) {
        return f != null && APPLIED_FEATURES.contains(f.featureId);
    }

    public static int getAppliedCount() {
        return APPLIED_FEATURES.size();
    }

    public static boolean isMasterPaused() {
        SharedPreferences p = prefs;
        return p != null && p.getBoolean(KEY_MASTER_PAUSE, false);
    }

    public static void setMasterPaused(boolean paused) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_MASTER_PAUSE, paused).commit();
    }

    public static String getLanguage() {
        SharedPreferences p = prefs;
        String def = PATCH_DEFAULTS.getOrDefault(KEY_LANGUAGE, "auto");
        return p == null ? def : p.getString(KEY_LANGUAGE, def);
    }

    public static void setLanguage(String lang) {
        String clean = AuroraI18n.normalizeMode(lang);
        AuroraI18n.syncActiveLanguageMode(clean);
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_LANGUAGE, clean).commit();
    }

    public static boolean isFeatureToggledOn(GmailPatchFeature f) {
        if (f == null) return false;
        SharedPreferences p = prefs;
        if (p == null) return f.defaultEnabled;
        return p.contains(f.prefKey) ? p.getBoolean(f.prefKey, f.defaultEnabled) : f.defaultEnabled;
    }

    public static boolean isActive(GmailPatchFeature f) {
        return isFeatureActive(f);
    }

    public static boolean isFeatureActive(GmailPatchFeature f) {
        if (f == null) return false;
        boolean securityExempt = SECURITY_EXEMPT_FEATURES.contains(f.featureId);
        if (!securityExempt && (GmailLogger.isSafeModeActive() || isMasterPaused())) return false;
        if (!APPLIED_FEATURES.isEmpty() && !isApplied(f)) return false;
        return isFeatureToggledOn(f);
    }

    public static void setFeatureEnabled(GmailPatchFeature f, boolean enabled) {
        if (f == null) return;
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(f.prefKey, enabled).commit();
    }

    public static int getActiveFeatureCount() {
        int c = 0;
        for (GmailPatchFeature f : GmailPatchFeature.values()) {
            if (isApplied(f) && !GmailLogger.isSafeModeActive() && !isMasterPaused() && isFeatureToggledOn(f)) {
                c++;
            }
        }
        return c;
    }

    public static int getDimmerLevel() {
        SharedPreferences p = prefs;
        int raw = p == null ? 0 : p.getInt(KEY_DIMMER_LEVEL, 0);
        return Math.max(0, Math.min(65, raw));
    }

    public static void setDimmerLevel(int level) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_DIMMER_LEVEL, Math.max(0, Math.min(65, level))).commit();
    }

    public static boolean isDimmerWarm() {
        SharedPreferences p = prefs;
        return p == null || p.getBoolean(KEY_DIMMER_WARM, true);
    }

    public static void setDimmerWarm(boolean warm) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_DIMMER_WARM, warm).commit();
    }

    public static boolean isKeepAwakeEnabled() {
        SharedPreferences p = prefs;
        return p != null && p.getBoolean(KEY_KEEP_AWAKE, false);
    }

    public static void setKeepAwakeEnabled(boolean keep) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_KEEP_AWAKE, keep).commit();
    }

    public static boolean isMaxRefreshEnabled() {
        SharedPreferences p = prefs;
        return p == null || p.getBoolean(KEY_MAX_REFRESH, true);
    }

    public static void setMaxRefreshEnabled(boolean enabled) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_MAX_REFRESH, enabled).commit();
    }

    public static int getLockGraceSeconds() {
        SharedPreferences p = prefs;
        int raw = p == null ? 60 : p.getInt(KEY_LOCK_GRACE_SEC, 60);
        return Math.max(0, Math.min(600, raw));
    }

    public static void setLockGraceSeconds(int seconds) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_LOCK_GRACE_SEC, Math.max(0, Math.min(600, seconds))).commit();
    }

    public static float getPillX() {
        SharedPreferences p = prefs;
        return p == null ? -1f : p.getFloat(KEY_PILL_X, -1f);
    }

    public static float getPillY() {
        SharedPreferences p = prefs;
        return p == null ? -1f : p.getFloat(KEY_PILL_Y, -1f);
    }

    public static void setPillPosition(float x, float y) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putFloat(KEY_PILL_X, x).putFloat(KEY_PILL_Y, y).commit();
    }

    public enum QuickProfile {
        RECOMMENDED("Balanced", "Cân bằng"),
        CLEAN_INBOX("Zero-Clutter Inbox", "Hộp thư siêu sạch"),
        MAX_PRIVACY("Max Privacy Shield", "Riêng tư tối đa"),
        STOCK_SAFE("Stock Safe", "Nguyên bản");

        public final String en;
        public final String vi;

        QuickProfile(String en, String vi) {
            this.en = en;
            this.vi = vi;
        }
    }

    public static void applyProfile(QuickProfile profile) {
        SharedPreferences p = prefs;
        if (p == null || profile == null) return;
        String prev = exportJson();
        SharedPreferences.Editor ed = p.edit();
        ed.putString(KEY_UNDO_SNAPSHOT, prev);
        ed.putBoolean(KEY_MASTER_PAUSE, false);
        for (GmailPatchFeature f : GmailPatchFeature.values()) {
            if (EXPORT_EXCLUDED_FEATURES.contains(f.featureId)) continue;
            boolean on;
            switch (profile) {
                case RECOMMENDED:
                    on = f.defaultEnabled;
                    break;
                case CLEAN_INBOX:
                    on = f.defaultEnabled
                            || f == GmailPatchFeature.HIDE_MEET_CHAT_TABS
                            || f == GmailPatchFeature.SQUARE_AVATARS;
                    break;
                case MAX_PRIVACY:
                    on = f.defaultEnabled
                            || f == GmailPatchFeature.EXTERNAL_LINK_GUARD
                            || f == GmailPatchFeature.PRIVACY_RECENTS_SHIELD;
                    break;
                case STOCK_SAFE:
                default:
                    on = (f == GmailPatchFeature.FLOATING_PILL_AND_DIAG);
                    break;
            }
            ed.putBoolean(f.prefKey, on);
        }
        ed.commit();
    }

    public static boolean canUndoProfile() {
        SharedPreferences p = prefs;
        return p != null && !p.getString(KEY_UNDO_SNAPSHOT, "").isEmpty();
    }

    public static boolean undoLastProfile() {
        SharedPreferences p = prefs;
        if (p == null) return false;
        String snap = p.getString(KEY_UNDO_SNAPSHOT, "");
        if (snap.isEmpty()) return false;
        boolean ok = importJson(snap);
        if (ok) p.edit().putString(KEY_UNDO_SNAPSHOT, "").commit();
        return ok;
    }

    public static String exportJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-gmail-v1");
            root.put("language", getLanguage());
            root.put("masterPause", isMasterPaused());
            root.put("dimmerLevel", getDimmerLevel());
            root.put("dimmerWarm", isDimmerWarm());
            root.put("keepAwake", isKeepAwakeEnabled());
            root.put("maxRefresh", isMaxRefreshEnabled());
            JSONObject feats = new JSONObject();
            for (GmailPatchFeature f : GmailPatchFeature.values()) {
                if (EXPORT_EXCLUDED_FEATURES.contains(f.featureId)) continue;
                feats.put(f.featureId, isFeatureToggledOn(f));
            }
            root.put("features", feats);
            return root.toString(2);
        } catch (Throwable e) {
            return "{}";
        }
    }

    public static boolean importJson(String raw) {
        SharedPreferences p = prefs;
        if (p == null || raw == null || raw.isEmpty() || raw.length() > MAX_JSON_CHARS) return false;
        try {
            JSONObject root = new JSONObject(raw);
            if (!"zaxor-gmail-v1".equals(root.optString("schema", ""))) return false;

            Map<String, GmailPatchFeature> byId = new HashMap<>();
            for (GmailPatchFeature f : GmailPatchFeature.values()) {
                if (!EXPORT_EXCLUDED_FEATURES.contains(f.featureId)) {
                    byId.put(f.featureId, f);
                }
            }

            SharedPreferences.Editor ed = p.edit();
            String importedLang = null;
            if (root.has("language")) {
                importedLang = AuroraI18n.normalizeMode(root.optString("language", "auto"));
                ed.putString(KEY_LANGUAGE, importedLang);
            }
            // Security invariant: masterPause is never imported from untrusted JSON
            if (root.has("dimmerLevel")) ed.putInt(KEY_DIMMER_LEVEL, Math.max(0, Math.min(65, root.optInt("dimmerLevel", 0))));
            if (root.has("dimmerWarm")) ed.putBoolean(KEY_DIMMER_WARM, root.optBoolean("dimmerWarm", true));
            if (root.has("keepAwake")) ed.putBoolean(KEY_KEEP_AWAKE, root.optBoolean("keepAwake", false));
            if (root.has("maxRefresh")) ed.putBoolean(KEY_MAX_REFRESH, root.optBoolean("maxRefresh", true));

            JSONObject feats = root.optJSONObject("features");
            if (feats != null) {
                int count = 0;
                Iterator<String> it = feats.keys();
                while (it.hasNext() && count < MAX_JSON_FEATURES) {
                    String id = it.next();
                    GmailPatchFeature f = byId.get(id);
                    if (f != null) {
                        ed.putBoolean(f.prefKey, feats.optBoolean(id, f.defaultEnabled));
                        count++;
                    }
                }
            }
            boolean ok = ed.commit();
            if (ok && importedLang != null) {
                AuroraI18n.syncActiveLanguageMode(importedLang);
            }
            return ok;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
