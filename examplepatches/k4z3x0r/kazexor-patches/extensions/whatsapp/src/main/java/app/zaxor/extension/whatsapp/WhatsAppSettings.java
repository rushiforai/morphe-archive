// extensions/whatsapp/src/main/java/app/zaxor/extension/whatsapp/WhatsAppSettings.java
// Java / Android API 26+ / Thread-safe preferences, Quick Profiles + atomic Undo & allowlist JSON Backup

package app.zaxor.extension.whatsapp;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@SuppressWarnings("unused")
public final class WhatsAppSettings {

    public static final String PREFS_NAME = "zaxor_whatsapp_patches";
    public static final String KEY_LANGUAGE = "whatsapp_language";
    public static final String KEY_MASTER_PAUSE = "whatsapp_master_pause";
    public static final String KEY_DIMMER_LEVEL = "whatsapp_dimmer_level";
    public static final String KEY_DIMMER_WARM = "whatsapp_dimmer_warm";
    public static final String KEY_PILL_X = "whatsapp_pill_x";
    public static final String KEY_PILL_Y = "whatsapp_pill_y";

    private static final String KEY_UNDO_SNAPSHOT = "whatsapp_profile_undo_snapshot";
    private static final int MAX_JSON_CHARS = 64 * 1024;
    private static final int MAX_JSON_FEATURES = 128;

    private static final Set<String> APPLIED_FEATURES = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Map<String, String> PATCH_DEFAULTS = new ConcurrentHashMap<>();

    private static volatile SharedPreferences prefs;

    private WhatsAppSettings() {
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
        Context app = context.getApplicationContext();
        Context target = app != null ? app : context;
        if (prefs == null) {
            synchronized (WhatsAppSettings.class) {
                if (prefs == null) {
                    prefs = target.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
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

    public static boolean isApplied(WhatsAppPatchFeature f) {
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
        String clean = app.zaxor.aurora.AuroraI18n.normalizeMode(lang);
        app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(clean);
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_LANGUAGE, clean).commit();
    }

    public static boolean isFeatureToggledOn(WhatsAppPatchFeature f) {
        if (f == null) return false;
        SharedPreferences p = prefs;
        if (p == null) return f.defaultEnabled;
        return p.contains(f.prefKey) ? p.getBoolean(f.prefKey, f.defaultEnabled) : f.defaultEnabled;
    }

    public static boolean isFeatureActive(WhatsAppPatchFeature f) {
        if (f == null || !isApplied(f)) return false;
        if (!f.isSecurityCritical() && (isMasterPaused() || WhatsAppLogger.isSafeModeActive())) return false;
        return isFeatureToggledOn(f);
    }

    public static void setFeatureEnabled(WhatsAppPatchFeature f, boolean enabled) {
        if (f == null) return;
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(f.prefKey, enabled).commit();
    }

    public static int getActiveFeatureCount() {
        int count = 0;
        boolean pausedOrSafe = isMasterPaused() || WhatsAppLogger.isSafeModeActive();
        for (WhatsAppPatchFeature f : WhatsAppPatchFeature.values()) {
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
        if ("ghost_mode".equals(profileId)) {
            ed.putBoolean(WhatsAppPatchFeature.HIDE_READ_RECEIPTS.prefKey, true);
            ed.putBoolean(WhatsAppPatchFeature.HIDE_TYPING_INDICATOR.prefKey, true);
            ed.putBoolean(WhatsAppPatchFeature.FREEZE_LAST_SEEN.prefKey, true);
            ed.putBoolean(WhatsAppPatchFeature.KEEP_DELETED_MESSAGES.prefKey, true);
            ed.putBoolean(WhatsAppPatchFeature.BLOCK_FALCO_TELEMETRY.prefKey, true);
        } else if ("clean_chat".equals(profileId)) {
            ed.putBoolean(WhatsAppPatchFeature.REMOVE_META_AI.prefKey, true);
            ed.putBoolean(WhatsAppPatchFeature.HD_MEDIA_QUALITY.prefKey, true);
            ed.putBoolean(WhatsAppPatchFeature.SANITIZE_SHARING_LINKS.prefKey, true);
            ed.putBoolean(WhatsAppPatchFeature.DOUBLE_BACK_EXIT.prefKey, true);
        } else if ("night_oled".equals(profileId)) {
            ed.putBoolean(WhatsAppPatchFeature.AMOLED_THEME.prefKey, true);
            ed.putBoolean(WhatsAppPatchFeature.SCREEN_COMFORT_DIMMER.prefKey, true);
            ed.putInt(KEY_DIMMER_LEVEL, 28);
            ed.putBoolean(KEY_DIMMER_WARM, true);
            ed.putBoolean(WhatsAppPatchFeature.HIGH_REFRESH_RATE.prefKey, true);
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
            root.put("schema", "zaxor-whatsapp-settings-v1");
            root.put("version", BuildConfig.BUNDLE_VERSION);
            root.put(KEY_LANGUAGE, getLanguage());
            root.put(KEY_DIMMER_LEVEL, getDimmerLevel());
            root.put(KEY_DIMMER_WARM, isDimmerWarm());
            JSONObject features = new JSONObject();
            for (WhatsAppPatchFeature f : WhatsAppPatchFeature.values()) {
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
            if (!"zaxor-whatsapp-settings-v1".equals(root.optString("schema"))) return false;
            if (root.has("features") && !(root.opt("features") instanceof JSONObject)) return false;

            Map<String, Boolean> validated = new HashMap<>();
            Set<String> allowed = new HashSet<>();
            for (WhatsAppPatchFeature f : WhatsAppPatchFeature.values()) {
                if (!f.isSecurityCritical() && !f.isBuildTimeOnly()) allowed.add(f.prefKey);
            }
            JSONObject features = root.optJSONObject("features");
            if (features != null) {
                if (features.length() > MAX_JSON_FEATURES) return false;
                Iterator<String> it = features.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    if (!allowed.contains(k)) continue;
                    Object v = features.opt(k);
                    if (v instanceof Boolean) validated.put(k, (Boolean) v);
                }
            }
            if (p != null) {
                SharedPreferences.Editor ed = p.edit();
                String lang = root.optString(KEY_LANGUAGE, "").trim().toLowerCase(Locale.ROOT);
                if (!lang.isEmpty()) {
                    String norm = app.zaxor.aurora.AuroraI18n.normalizeMode(lang);
                    ed.putString(KEY_LANGUAGE, norm);
                    app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(norm);
                }
                if (root.opt(KEY_DIMMER_LEVEL) instanceof Integer) {
                    ed.putInt(KEY_DIMMER_LEVEL, Math.max(0, Math.min(65, (Integer) root.opt(KEY_DIMMER_LEVEL))));
                }
                if (root.opt(KEY_DIMMER_WARM) instanceof Boolean) {
                    ed.putBoolean(KEY_DIMMER_WARM, (Boolean) root.opt(KEY_DIMMER_WARM));
                }
                for (Map.Entry<String, Boolean> e : validated.entrySet()) ed.putBoolean(e.getKey(), e.getValue());
                ed.commit();
            }
            return true;
        } catch (Throwable e) {
            return false;
        }
    }

    public static void resetDefaults() {
        SharedPreferences p = prefs;
        if (p == null) return;
        SharedPreferences.Editor ed = p.edit();
        ed.putBoolean(KEY_MASTER_PAUSE, false);
        ed.putInt(KEY_DIMMER_LEVEL, 0);
        ed.putBoolean(KEY_DIMMER_WARM, true);
        ed.remove(KEY_UNDO_SNAPSHOT);
        for (WhatsAppPatchFeature f : WhatsAppPatchFeature.values()) {
            if (!f.isSecurityCritical() && !f.isBuildTimeOnly()) ed.putBoolean(f.prefKey, f.defaultEnabled);
        }
        ed.commit();
    }
}
