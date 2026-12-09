// extensions/brave/src/main/java/app/zaxor/extension/brave/BraveSettings.java
// Java / Android API 26+ / Thread-safe preferences, Quick Profiles + atomic Undo & allowlist JSON Backup

package app.zaxor.extension.brave;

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
public final class BraveSettings {

    public static final String PREFS_NAME = "zaxor_brave_patches";
    public static final String KEY_LANGUAGE = "brave_language";
    public static final String KEY_MASTER_PAUSE = "brave_master_pause";
    public static final String KEY_DIMMER_LEVEL = "brave_dimmer_level";
    public static final String KEY_DIMMER_WARM = "brave_dimmer_warm";
    public static final String KEY_KEEP_AWAKE = "brave_keep_awake";
    public static final String KEY_PILL_X = "brave_pill_x";
    public static final String KEY_PILL_Y = "brave_pill_y";

    private static final String KEY_UNDO_SNAPSHOT = "brave_profile_undo_snapshot";
    private static final int MAX_JSON_CHARS = 64 * 1024;
    private static final int MAX_JSON_FEATURES = 128;

    private static final Set<String> APPLIED_FEATURES = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Map<String, String> PATCH_DEFAULTS = new ConcurrentHashMap<>();

    private static volatile SharedPreferences prefs;

    private BraveSettings() {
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
        if (prefs == null) {
            synchronized (BraveSettings.class) {
                if (prefs == null) {
                    try {
                        prefs = target.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
    }

    static void initForTests(SharedPreferences testPrefs) {
        prefs = testPrefs;
    }

    static void clearForTests() {
        APPLIED_FEATURES.clear();
        PATCH_DEFAULTS.clear();
        prefs = null;
    }

    public static boolean isApplied(BravePatchFeature f) {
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

    public static boolean isFeatureToggledOn(BravePatchFeature f) {
        if (f == null) return false;
        SharedPreferences p = prefs;
        if (p == null) return f.defaultEnabled;
        return p.contains(f.prefKey) ? p.getBoolean(f.prefKey, f.defaultEnabled) : f.defaultEnabled;
    }

    public static boolean isFeatureActive(BravePatchFeature f) {
        if (f == null || !isApplied(f)) return false;
        if (!f.isSecurityCritical() && (isMasterPaused() || BraveLogger.isSafeModeActive())) return false;
        return isFeatureToggledOn(f);
    }

    public static void setFeatureEnabled(BravePatchFeature f, boolean enabled) {
        if (f == null) return;
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(f.prefKey, enabled).commit();
    }

    public static int getActiveFeatureCount() {
        int count = 0;
        boolean pausedOrSafe = isMasterPaused() || BraveLogger.isSafeModeActive();
        for (BravePatchFeature f : BravePatchFeature.values()) {
            if (!isApplied(f)) continue;
            if (f.isBuildTimeOnly()) count++;
            else if (f.isSecurityCritical() && isFeatureToggledOn(f)) count++;
            else if (!pausedOrSafe && isFeatureToggledOn(f)) count++;
        }
        return count;
    }

    public static int getDimmerLevel() {
        SharedPreferences p = prefs;
        int val = p != null ? p.getInt(KEY_DIMMER_LEVEL, 0) : 0;
        return Math.max(0, Math.min(65, val));
    }

    public static void setDimmerLevel(int level) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_DIMMER_LEVEL, Math.max(0, Math.min(65, level))).apply();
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

    public static float getPillX(float def) {
        SharedPreferences p = prefs;
        return p != null ? p.getFloat(KEY_PILL_X, def) : def;
    }

    public static float getPillY(float def) {
        SharedPreferences p = prefs;
        return p != null ? p.getFloat(KEY_PILL_Y, def) : def;
    }

    public static void savePillPosition(float x, float y) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putFloat(KEY_PILL_X, x).putFloat(KEY_PILL_Y, y).apply();
    }

    public static boolean hasProfileUndoSnapshot() {
        SharedPreferences p = prefs;
        return p != null && !p.getString(KEY_UNDO_SNAPSHOT, "").isEmpty();
    }

    public static boolean applyQuickProfile(String profileId) {
        SharedPreferences p = prefs;
        if (p == null || profileId == null) return false;
        String snapshot = exportJson();
        SharedPreferences.Editor ed = p.edit();
        ed.putString(KEY_UNDO_SNAPSHOT, snapshot);
        if ("stealth_fortress".equals(profileId)) {
            ed.putBoolean(BravePatchFeature.BLOCK_TELEMETRY.prefKey, true);
            ed.putBoolean(BravePatchFeature.STRIP_TRACKING_PARAMS.prefKey, true);
            ed.putBoolean(BravePatchFeature.BLOCK_MOTION_SENSORS.prefKey, true);
            ed.putBoolean(BravePatchFeature.STOP_CONTENT_CAPTURE.prefKey, true);
            ed.putBoolean(BravePatchFeature.STOP_PROMO_NOTIFICATIONS.prefKey, true);
            ed.putBoolean(BravePatchFeature.STOP_BACKGROUND_WAKEUPS.prefKey, true);
        } else if ("clean_minimal".equals(profileId)) {
            ed.putBoolean(BravePatchFeature.DISABLE_ADS.prefKey, true);
            ed.putBoolean(BravePatchFeature.CLEAN_NEW_TAB.prefKey, true);
            ed.putBoolean(BravePatchFeature.TURN_OFF_BRAVE_NEWS.prefKey, true);
            ed.putBoolean(BravePatchFeature.STRIP_MENU_BLOAT.prefKey, true);
            ed.putBoolean(BravePatchFeature.BLOCK_POPUPS_RATINGS.prefKey, true);
            ed.putBoolean(BravePatchFeature.KEEP_TABS_LOADED.prefKey, true);
        } else if ("night_oled".equals(profileId)) {
            ed.putBoolean(BravePatchFeature.AMOLED_BLACK_THEME.prefKey, true);
            ed.putBoolean(BravePatchFeature.FORCE_MAX_REFRESH_RATE.prefKey, true);
            ed.putBoolean(BravePatchFeature.DISPLAY_COMFORT.prefKey, true);
            ed.putInt(KEY_DIMMER_LEVEL, 26);
            ed.putBoolean(KEY_DIMMER_WARM, true);
        } else {
            return false;
        }
        return ed.commit();
    }

    public static boolean undoLastQuickProfile() {
        SharedPreferences p = prefs;
        if (p == null) return false;
        String snap = p.getString(KEY_UNDO_SNAPSHOT, "");
        if (snap == null || snap.isEmpty()) return false;
        boolean ok = importJson(snap);
        if (ok) p.edit().remove(KEY_UNDO_SNAPSHOT).commit();
        return ok;
    }

    public static String exportJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-brave-settings-v1");
            root.put("version", BuildConfig.BUNDLE_VERSION);
            root.put(KEY_LANGUAGE, getLanguage());
            root.put(KEY_DIMMER_LEVEL, getDimmerLevel());
            root.put(KEY_DIMMER_WARM, isDimmerWarm());
            root.put(KEY_KEEP_AWAKE, isKeepAwakeEnabled());
            JSONObject features = new JSONObject();
            for (BravePatchFeature f : BravePatchFeature.values()) {
                if (f.isSecurityCritical() || f.isBuildTimeOnly()) continue;
                features.put(f.prefKey, isFeatureToggledOn(f));
            }
            root.put("features", features);
            return root.toString(2);
        } catch (Throwable e) {
            return "{}";
        }
    }

    public static boolean importJson(String jsonText) {
        if (jsonText == null || jsonText.length() > MAX_JSON_CHARS || jsonText.trim().isEmpty()) return false;
        SharedPreferences p = prefs;
        try {
            JSONObject root = new JSONObject(jsonText);
            if (!"zaxor-brave-settings-v1".equals(root.optString("schema"))) return false;
            if (root.has("features") && !(root.opt("features") instanceof JSONObject)) return false;

            Map<String, Boolean> validated = new HashMap<>();
            Set<String> allowed = new HashSet<>();
            for (BravePatchFeature f : BravePatchFeature.values()) {
                if (!f.isSecurityCritical() && !f.isBuildTimeOnly()) allowed.add(f.prefKey);
            }
            JSONObject features = root.optJSONObject("features");
            if (features != null) {
                int count = 0;
                Iterator<String> keys = features.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    if (++count > MAX_JSON_FEATURES) return false;
                    if (!allowed.contains(k)) continue;
                    Object val = features.opt(k);
                    if (!(val instanceof Boolean)) return false;
                    validated.put(k, (Boolean) val);
                }
            }
            String lang = root.optString(KEY_LANGUAGE, "");
            if (!lang.isEmpty() && !AuroraI18n.isSupportedMode(lang)) return false;

            if (p == null) return false;
            SharedPreferences.Editor ed = p.edit();
            if (!lang.isEmpty()) ed.putString(KEY_LANGUAGE, AuroraI18n.normalizeMode(lang));
            if (root.has(KEY_DIMMER_LEVEL)) {
                ed.putInt(KEY_DIMMER_LEVEL, Math.max(0, Math.min(65, root.optInt(KEY_DIMMER_LEVEL, 0))));
            }
            if (root.has(KEY_DIMMER_WARM) && root.opt(KEY_DIMMER_WARM) instanceof Boolean) {
                ed.putBoolean(KEY_DIMMER_WARM, root.optBoolean(KEY_DIMMER_WARM, true));
            }
            if (root.has(KEY_KEEP_AWAKE) && root.opt(KEY_KEEP_AWAKE) instanceof Boolean) {
                ed.putBoolean(KEY_KEEP_AWAKE, root.optBoolean(KEY_KEEP_AWAKE, false));
            }
            for (Map.Entry<String, Boolean> e : validated.entrySet()) {
                ed.putBoolean(e.getKey(), e.getValue());
            }
            return ed.commit();
        } catch (Throwable e) {
            return false;
        }
    }
}
