// extensions/tiktoklite/src/main/java/app/zaxor/extension/tiktoklite/TikTokLiteSettings.java
package app.zaxor.extension.tiktoklite;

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
public final class TikTokLiteSettings {
    public static final String PREFS_NAME = "zaxor_tiktoklite_patches";
    public static final String KEY_LANGUAGE = "ttl_language";
    public static final String KEY_MASTER_PAUSE = "ttl_master_pause";
    public static final String KEY_DIMMER_LEVEL = "ttl_dimmer_level";
    public static final String KEY_DIMMER_WARM = "ttl_dimmer_warm";
    public static final String KEY_KEEP_AWAKE = "ttl_keep_awake";
    public static final String KEY_MAX_REFRESH = "ttl_max_refresh";
    public static final String KEY_PILL_X = "ttl_pill_x";
    public static final String KEY_PILL_Y = "ttl_pill_y";
    private static final String KEY_UNDO_SNAPSHOT = "ttl_undo_snapshot";

    private static final Set<String> APPLIED = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static volatile SharedPreferences prefs;

    private TikTokLiteSettings() {}

    public static void markApplied(String id) {
        if (id != null && !id.isEmpty()) APPLIED.add(id);
    }

    public static void init(Context ctx) {
        if (ctx == null) return;
        try {
            if (android.os.Build.VERSION.SDK_INT >= 28 && android.os.Process.isIsolated()) return;
        } catch (Throwable ignored) { return; }
        Context app = ctx.getApplicationContext();
        Context target = app != null ? app : ctx;
        if (prefs == null) {
            synchronized (TikTokLiteSettings.class) {
                if (prefs == null) {
                    try { prefs = target.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE); }
                    catch (Throwable ignored) {}
                }
            }
        }
    }

    static void initForTests(SharedPreferences p) { prefs = p; }
    static void clearForTests() { APPLIED.clear(); prefs = null; }

    public static boolean isApplied(TikTokLitePatchFeature f) { return f != null && APPLIED.contains(f.featureId); }
    public static int getAppliedCount() { return APPLIED.size(); }

    public static boolean isMasterPaused() {
        SharedPreferences p = prefs;
        return p != null && p.getBoolean(KEY_MASTER_PAUSE, false);
    }

    public static void setMasterPaused(boolean v) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_MASTER_PAUSE, v).commit();
    }

    public static String getLanguage() {
        SharedPreferences p = prefs;
        return p == null ? "auto" : p.getString(KEY_LANGUAGE, "auto");
    }

    public static void setLanguage(String lang) {
        String clean = AuroraI18n.normalizeMode(lang);
        AuroraI18n.syncActiveLanguageMode(clean);
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_LANGUAGE, clean).commit();
    }

    public static boolean isFeatureToggledOn(TikTokLitePatchFeature f) {
        if (f == null) return false;
        SharedPreferences p = prefs;
        if (p == null) return f.defaultEnabled;
        return p.contains(f.prefKey) ? p.getBoolean(f.prefKey, f.defaultEnabled) : f.defaultEnabled;
    }

    public static boolean isFeatureActive(TikTokLitePatchFeature f) {
        if (f == null || !isApplied(f)) return false;
        if (TikTokLiteLogger.isSafeModeActive() || isMasterPaused()) return false;
        return isFeatureToggledOn(f);
    }

    public static void setFeatureEnabled(TikTokLitePatchFeature f, boolean on) {
        SharedPreferences p = prefs;
        if (p != null && f != null) p.edit().putBoolean(f.prefKey, on).commit();
    }

    public static int getActiveFeatureCount() {
        int c = 0;
        for (TikTokLitePatchFeature f : TikTokLitePatchFeature.values()) if (isFeatureActive(f)) c++;
        return c;
    }

    public static int getDimmerLevel() {
        SharedPreferences p = prefs;
        return p == null ? 0 : Math.max(0, Math.min(65, p.getInt(KEY_DIMMER_LEVEL, 0)));
    }
    public static void setDimmerLevel(int v) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_DIMMER_LEVEL, Math.max(0, Math.min(65, v))).commit();
    }
    public static boolean isDimmerWarm() {
        SharedPreferences p = prefs;
        return p == null || p.getBoolean(KEY_DIMMER_WARM, true);
    }
    public static void setDimmerWarm(boolean v) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_DIMMER_WARM, v).commit();
    }
    public static boolean isKeepAwakeEnabled() {
        SharedPreferences p = prefs;
        return p != null && p.getBoolean(KEY_KEEP_AWAKE, false);
    }
    public static void setKeepAwakeEnabled(boolean v) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_KEEP_AWAKE, v).commit();
    }
    public static boolean isMaxRefreshEnabled() {
        SharedPreferences p = prefs;
        return p == null || p.getBoolean(KEY_MAX_REFRESH, true);
    }
    public static void setMaxRefreshEnabled(boolean v) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_MAX_REFRESH, v).commit();
    }
    public static float getPillX() { SharedPreferences p = prefs; return p == null ? -1f : p.getFloat(KEY_PILL_X, -1f); }
    public static float getPillY() { SharedPreferences p = prefs; return p == null ? -1f : p.getFloat(KEY_PILL_Y, -1f); }
    public static void setPillPosition(float x, float y) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putFloat(KEY_PILL_X, x).putFloat(KEY_PILL_Y, y).commit();
    }

    public static void applyPreset(String preset) {
        SharedPreferences p = prefs;
        if (p == null) return;
        String prev = exportJson();
        SharedPreferences.Editor ed = p.edit().putString(KEY_UNDO_SNAPSHOT, prev).putBoolean(KEY_MASTER_PAUSE, false);
        for (TikTokLitePatchFeature f : TikTokLitePatchFeature.values()) {
            boolean on = "stock".equals(preset)
                    ? (f == TikTokLitePatchFeature.FLOATING_PILL_AND_DIAG)
                    : ("stealth".equals(preset) ? (f != TikTokLitePatchFeature.CLONE_PACKAGE_BRANDING) : f.defaultEnabled);
            ed.putBoolean(f.prefKey, on);
        }
        ed.commit();
    }

    public static boolean canUndo() {
        SharedPreferences p = prefs;
        return p != null && !p.getString(KEY_UNDO_SNAPSHOT, "").isEmpty();
    }

    public static boolean undo() {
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
            root.put("schema", "zaxor-tiktoklite-v1");
            root.put("language", getLanguage());
            root.put("masterPause", isMasterPaused());
            root.put("dimmerLevel", getDimmerLevel());
            root.put("dimmerWarm", isDimmerWarm());
            root.put("keepAwake", isKeepAwakeEnabled());
            root.put("maxRefresh", isMaxRefreshEnabled());
            JSONObject feats = new JSONObject();
            for (TikTokLitePatchFeature f : TikTokLitePatchFeature.values()) feats.put(f.featureId, isFeatureToggledOn(f));
            root.put("features", feats);
            return root.toString(2);
        } catch (Throwable ignored) { return "{}"; }
    }

    public static boolean importJson(String raw) {
        SharedPreferences p = prefs;
        if (p == null || raw == null || raw.isEmpty() || raw.length() > 65536) return false;
        try {
            JSONObject root = new JSONObject(raw);
            if (!"zaxor-tiktoklite-v1".equals(root.optString("schema", ""))) return false;
            Map<String, TikTokLitePatchFeature> byId = new HashMap<>();
            for (TikTokLitePatchFeature f : TikTokLitePatchFeature.values()) byId.put(f.featureId, f);
            SharedPreferences.Editor ed = p.edit();
            if (root.has("language")) ed.putString(KEY_LANGUAGE, AuroraI18n.normalizeMode(root.optString("language", "auto")));
            if (root.has("masterPause")) ed.putBoolean(KEY_MASTER_PAUSE, root.optBoolean("masterPause", false));
            if (root.has("dimmerLevel")) ed.putInt(KEY_DIMMER_LEVEL, Math.max(0, Math.min(65, root.optInt("dimmerLevel", 0))));
            if (root.has("dimmerWarm")) ed.putBoolean(KEY_DIMMER_WARM, root.optBoolean("dimmerWarm", true));
            if (root.has("keepAwake")) ed.putBoolean(KEY_KEEP_AWAKE, root.optBoolean("keepAwake", false));
            if (root.has("maxRefresh")) ed.putBoolean(KEY_MAX_REFRESH, root.optBoolean("maxRefresh", true));
            JSONObject feats = root.optJSONObject("features");
            if (feats != null) {
                Iterator<String> it = feats.keys();
                while (it.hasNext()) {
                    String id = it.next();
                    TikTokLitePatchFeature f = byId.get(id);
                    if (f != null) ed.putBoolean(f.prefKey, feats.optBoolean(id, f.defaultEnabled));
                }
            }
            return ed.commit();
        } catch (Throwable ignored) { return false; }
    }
}
