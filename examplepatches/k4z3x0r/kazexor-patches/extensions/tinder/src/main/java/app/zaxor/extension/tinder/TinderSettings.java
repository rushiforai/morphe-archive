// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderSettings.java
// Java / Android API 26+ / Thread-safe preferences, strict positive allowlist JSON backup, Quick Profiles + atomic Undo

package app.zaxor.extension.tinder;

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

@SuppressWarnings("unused")
public final class TinderSettings {

    public static final String PREFS_NAME = "zaxor_tinder_patches";
    public static final String KEY_LANGUAGE = "tinder_language";
    public static final String KEY_MASTER_PAUSE = "tinder_master_pause";
    public static final String KEY_DIMMER_LEVEL = "tinder_dimmer_level";
    public static final String KEY_DIMMER_WARM = "tinder_dimmer_warm";
    public static final String KEY_ORIENTATION_MODE = "tinder_orientation_mode";
    public static final int ORIENT_PORTRAIT = 0;
    public static final int ORIENT_SENSOR_PORTRAIT = 1;
    public static final int ORIENT_FULL_SENSOR = 2;
    public static final String KEY_PILL_X = "tinder_pill_x";
    public static final String KEY_PILL_Y = "tinder_pill_y";
    public static final String KEY_REAL_VERSION_CODE = "tinder_real_version_code";
    public static final String KEY_RECENTS_WITH_LOCK = "tinder_lock_recents_shield";
    public static final String KEY_SESSION_TIMER_MIN = "tinder_session_timer_min";
    public static final int DEFAULT_SESSION_TIMER_MIN = 30;
    public static final String KEY_BRIGHTNESS_PCT = "tinder_brightness_pct";
    public static final String KEY_FONT_SCALE_PCT = "tinder_font_scale_pct";

    // Security keys strictly EXCLUDED from JSON backup/restore and Quick Profiles Undo
    public static final String KEY_PIN_HASH = "tinder_applock_pin_hash";
    public static final String KEY_PIN_SALT = "tinder_applock_pin_salt";
    public static final String KEY_PIN_ATTEMPTS = "tinder_applock_attempts";
    public static final String KEY_PIN_LOCKOUT_UNTIL = "tinder_applock_lockout_until";
    public static final String KEY_PIN_LOCKOUT_ELAPSED = "tinder_applock_lockout_elapsed";
    public static final String KEY_PIN_LOCKOUT_BOOT = "tinder_applock_lockout_boot";
    public static final String KEY_LOCK_TIMEOUT_SEC = "tinder_applock_timeout_sec";

    private static final String KEY_UNDO_SNAPSHOT = "tinder_profile_undo_snapshot";
    private static final int MAX_JSON_CHARS = 64 * 1024;
    private static final int MAX_JSON_FEATURES = 128;

    private static final Set<String> APPLIED_FEATURES = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Map<String, String> PATCH_DEFAULTS = new ConcurrentHashMap<>();

    private static volatile SharedPreferences prefs;

    private TinderSettings() {
    }

    public static void markApplied(String featureId) {
        if (featureId != null && !featureId.isEmpty()) {
            APPLIED_FEATURES.add(featureId);
        }
    }

    public static void applyPatchDefault(String keyEqValue) {
        if (keyEqValue == null) return;
        int eq = keyEqValue.indexOf('=');
        if (eq <= 0) return;
        String k = keyEqValue.substring(0, eq).trim();
        String v = keyEqValue.substring(eq + 1).trim();
        if (!k.isEmpty()) {
            PATCH_DEFAULTS.put(k, v);
        }
    }

    private static volatile Context appContext;

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        Context target = app != null ? app : context;
        appContext = target;
        if (prefs == null) {
            synchronized (TinderSettings.class) {
                if (prefs == null) {
                    prefs = target.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                }
            }
        }
    }

    static void initForTests(SharedPreferences testPrefs) {
        prefs = testPrefs;
    }

    public static SharedPreferences getPrefs() {
        return prefs;
    }

    public static boolean isApplied(String featureId) {
        return featureId != null && APPLIED_FEATURES.contains(featureId);
    }

    public static boolean isApplied(TinderPatchFeature feature) {
        return feature != null && APPLIED_FEATURES.contains(feature.featureId);
    }

    public static int getAppliedCount() {
        return APPLIED_FEATURES.size();
    }

    public static Set<String> getAppliedFeatureIds() {
        return Collections.unmodifiableSet(new HashSet<>(APPLIED_FEATURES));
    }

    public static boolean isMasterPaused() {
        SharedPreferences p = prefs;
        return p != null && p.getBoolean(KEY_MASTER_PAUSE, false);
    }

    public static void setMasterPaused(boolean paused) {
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putBoolean(KEY_MASTER_PAUSE, paused).commit();
        }
    }

    public static String getLanguage() {
        SharedPreferences p = prefs;
        String def = PATCH_DEFAULTS.getOrDefault(KEY_LANGUAGE, "auto");
        if (p == null) return def;
        return p.getString(KEY_LANGUAGE, def);
    }

    public static void setLanguage(String lang) {
        String clean = app.zaxor.aurora.AuroraI18n.normalizeMode(lang);
        app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(clean);
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putString(KEY_LANGUAGE, clean).commit();
        }
    }

    public static int getRealVersionCode() {
        String raw = PATCH_DEFAULTS.get(KEY_REAL_VERSION_CODE);
        if (raw != null) {
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException ignored) {
            }
        }
        SharedPreferences p = prefs;
        return p != null ? p.getInt(KEY_REAL_VERSION_CODE, 0) : 0;
    }

    /**
     * Raw toggle state without Master Pause or Safe Mode masking (used by UI switches and security checks).
     */
    public static boolean isFeatureToggledOn(TinderPatchFeature feature) {
        if (feature == null) return false;
        SharedPreferences p = prefs;
        if (p == null) return feature.defaultEnabled;
        if (p.contains(feature.prefKey)) {
            return p.getBoolean(feature.prefKey, feature.defaultEnabled);
        }
        return feature.defaultEnabled;
    }

    /**
     * Effective runtime feature check: enforces applied state, Master Pause & Safe Mode
     * (security-critical features BIOMETRIC_APP_LOCK and PRIVACY_RECENTS_SHIELD remain immune).
     */
    public static boolean isFeatureActive(TinderPatchFeature feature) {
        if (feature == null || !isApplied(feature)) return false;
        if (!feature.isSecurityCritical()) {
            if (isMasterPaused() || TinderLogger.isSafeModeActive()) {
                return false;
            }
        }
        return isFeatureToggledOn(feature);
    }

    public static void setFeatureEnabled(TinderPatchFeature feature, boolean enabled) {
        if (feature == null) return;
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putBoolean(feature.prefKey, enabled).commit();
        }
    }

    public static int getActiveFeatureCount() {
        int count = 0;
        boolean pausedOrSafe = isMasterPaused() || TinderLogger.isSafeModeActive();
        for (TinderPatchFeature f : TinderPatchFeature.values()) {
            if (!isApplied(f)) continue;
            if (f.isBuildTimeOnly()) {
                count++;
            } else if (f.isSecurityCritical()) {
                if (isFeatureToggledOn(f)) count++;
            } else if (!pausedOrSafe && isFeatureToggledOn(f)) {
                count++;
            }
        }
        return count;
    }

    public static int getDimmerLevel() {
        SharedPreferences p = prefs;
        int val = p != null ? p.getInt(KEY_DIMMER_LEVEL, 0) : 0;
        return Math.max(0, Math.min(65, val));
    }

    public static void setDimmerLevel(int level) {
        int clamped = Math.max(0, Math.min(65, level));
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putInt(KEY_DIMMER_LEVEL, clamped).apply();
        }
    }

    public static boolean isDimmerWarm() {
        SharedPreferences p = prefs;
        return p == null || p.getBoolean(KEY_DIMMER_WARM, true);
    }

    public static void setDimmerWarm(boolean warm) {
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putBoolean(KEY_DIMMER_WARM, warm).commit();
        }
    }

    public static int getOrientationMode() {
        SharedPreferences p = prefs;
        int m = p != null ? p.getInt(KEY_ORIENTATION_MODE, ORIENT_PORTRAIT) : ORIENT_PORTRAIT;
        return Math.max(ORIENT_PORTRAIT, Math.min(ORIENT_FULL_SENSOR, m));
    }

    public static void setOrientationMode(int mode) {
        int clamped = Math.max(ORIENT_PORTRAIT, Math.min(ORIENT_FULL_SENSOR, mode));
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putInt(KEY_ORIENTATION_MODE, clamped).commit();
        }
    }

    public static int getBrightnessPct() {
        SharedPreferences p = prefs;
        int raw = p != null ? p.getInt(KEY_BRIGHTNESS_PCT, 88) : 88;
        return Math.max(50, Math.min(100, raw));
    }

    public static void setBrightnessPct(int pct) {
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putInt(KEY_BRIGHTNESS_PCT, Math.max(50, Math.min(100, pct))).commit();
        }
    }

    public static int getFontScalePct() {
        SharedPreferences p = prefs;
        int raw = p != null ? p.getInt(KEY_FONT_SCALE_PCT, 100) : 100;
        return Math.max(85, Math.min(130, raw));
    }

    public static void setFontScalePct(int pct) {
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putInt(KEY_FONT_SCALE_PCT, Math.max(85, Math.min(130, pct))).commit();
        }
    }

    public static float getPillX(float defaultVal) {
        SharedPreferences p = prefs;
        return p != null ? p.getFloat(KEY_PILL_X, defaultVal) : defaultVal;
    }

    public static float getPillY(float defaultVal) {
        SharedPreferences p = prefs;
        return p != null ? p.getFloat(KEY_PILL_Y, defaultVal) : defaultVal;
    }

    public static void savePillPosition(float x, float y) {
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putFloat(KEY_PILL_X, x).putFloat(KEY_PILL_Y, y).apply();
        }
    }

    public static boolean isRecentsShieldWithLockEnabled() {
        SharedPreferences p = prefs;
        return p == null || p.getBoolean(KEY_RECENTS_WITH_LOCK, true);
    }

    public static void setRecentsShieldWithLockEnabled(boolean enabled) {
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putBoolean(KEY_RECENTS_WITH_LOCK, enabled).commit();
        }
    }

    public static int getLockTimeoutSeconds() {
        SharedPreferences p = prefs;
        int sec = p != null ? p.getInt(KEY_LOCK_TIMEOUT_SEC, 0) : 0;
        return Math.max(0, Math.min(300, sec));
    }

    public static int getSessionTimerMinutes() {
        SharedPreferences p = prefs;
        int mins = p != null ? p.getInt(KEY_SESSION_TIMER_MIN, DEFAULT_SESSION_TIMER_MIN) : DEFAULT_SESSION_TIMER_MIN;
        return Math.max(10, Math.min(120, mins));
    }

    public static void setSessionTimerMinutes(int minutes) {
        int clamped = Math.max(10, Math.min(120, minutes));
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putInt(KEY_SESSION_TIMER_MIN, clamped).commit();
        }
    }

    public static void setLockTimeoutSeconds(int seconds) {
        int clamped = Math.max(0, Math.min(300, seconds));
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putInt(KEY_LOCK_TIMEOUT_SEC, clamped).commit();
        }
    }

    // ---- Quick Profiles with Atomic Undo (never mutates security-critical keys!) ----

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
        if ("stealth".equals(profileId)) {
            ed.putBoolean(TinderPatchFeature.BLOCK_SCREENSHOT_DETECTION.prefKey, true);
            ed.putBoolean(TinderPatchFeature.GHOST_TYPING_INDICATOR.prefKey, true);
            ed.putBoolean(TinderPatchFeature.BLOCK_TRACKERS.prefKey, true);
            ed.putBoolean(TinderPatchFeature.SANITIZE_SHARING_LINKS.prefKey, true);
            ed.putBoolean(TinderPatchFeature.DOUBLE_BACK_EXIT.prefKey, true);
        } else if ("clean_deck".equals(profileId)) {
            ed.putBoolean(TinderPatchFeature.REMOVE_SWIPE_ADS.prefKey, true);
            ed.putBoolean(TinderPatchFeature.REMOVE_SPONSORED_MESSAGES.prefKey, true);
            ed.putBoolean(TinderPatchFeature.REMOVE_OFFER_PILL.prefKey, true);
            ed.putBoolean(TinderPatchFeature.REMOVE_PLAN_BANNERS.prefKey, true);
            ed.putBoolean(TinderPatchFeature.REMOVE_UPSELL_DIALOGS.prefKey, true);
            ed.putBoolean(TinderPatchFeature.DISABLE_LIKES_YOU_UPSELL.prefKey, true);
            ed.putBoolean(TinderPatchFeature.DISABLE_REWARDED_VIDEO_SHEETS.prefKey, true);
            ed.putBoolean(TinderPatchFeature.UNLIMITED_REWIND.prefKey, true);
            ed.putBoolean(TinderPatchFeature.DISTANCE_FIRST.prefKey, true);
            ed.putBoolean(TinderPatchFeature.BLOCK_USER_BUTTON.prefKey, true);
        } else if ("night_oled".equals(profileId)) {
            ed.putBoolean(TinderPatchFeature.AMOLED_THEME.prefKey, true);
            ed.putBoolean(TinderPatchFeature.SCREEN_COMFORT_DIMMER.prefKey, true);
            ed.putInt(KEY_DIMMER_LEVEL, 28);
            ed.putBoolean(KEY_DIMMER_WARM, true);
            ed.putBoolean(TinderPatchFeature.HIGH_REFRESH_RATE.prefKey, true);
        } else {
            return false;
        }
        return ed.commit();
    }

    public static boolean undoLastQuickProfile() {
        SharedPreferences p = prefs;
        if (p == null) return false;
        String snapshot = p.getString(KEY_UNDO_SNAPSHOT, "");
        if (snapshot == null || snapshot.isEmpty()) return false;
        boolean ok = importJson(snapshot);
        if (ok) {
            p.edit().remove(KEY_UNDO_SNAPSHOT).commit();
        }
        return ok;
    }

    // ---- Strict Positive Allowlist JSON Export / Import (Security keys excluded!) ----

    public static String exportJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-tinder-settings-v1");
            root.put("version", BuildConfig.BUNDLE_VERSION);
            root.put(KEY_LANGUAGE, getLanguage());
            root.put(KEY_DIMMER_LEVEL, getDimmerLevel());
            root.put(KEY_DIMMER_WARM, isDimmerWarm());
            root.put(KEY_ORIENTATION_MODE, getOrientationMode());
            root.put(KEY_SESSION_TIMER_MIN, getSessionTimerMinutes());

            JSONObject features = new JSONObject();
            for (TinderPatchFeature f : TinderPatchFeature.values()) {
                if (f.isSecurityCritical() || f.isBuildTimeOnly()) continue;
                features.put(f.prefKey, isFeatureToggledOn(f));
            }
            root.put("features", features);
            return root.toString(2);
        } catch (Throwable e) {
            TinderLogger.warn("exportJson failed", e);
            return "{}";
        }
    }

    public static boolean importJson(String jsonText) {
        if (jsonText == null || jsonText.length() > MAX_JSON_CHARS || jsonText.trim().isEmpty()) return false;
        SharedPreferences p = prefs;
        try {
            JSONObject root = new JSONObject(jsonText);
            if (!"zaxor-tinder-settings-v1".equals(root.optString("schema"))) {
                return false;
            }
            if (root.has("features") && !(root.opt("features") instanceof JSONObject)) {
                return false;
            }
            Map<String, Boolean> validatedBools = new HashMap<>();
            Set<String> allowedKeys = new HashSet<>();
            for (TinderPatchFeature f : TinderPatchFeature.values()) {
                if (!f.isSecurityCritical() && !f.isBuildTimeOnly()) {
                    allowedKeys.add(f.prefKey);
                }
            }
            JSONObject features = root.optJSONObject("features");
            if (features != null) {
                if (features.length() > MAX_JSON_FEATURES) {
                    return false;
                }
                Iterator<String> keys = features.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    if (!allowedKeys.contains(k)) continue;
                    Object raw = features.opt(k);
                    if (raw instanceof Boolean) {
                        validatedBools.put(k, (Boolean) raw);
                    }
                }
            }

            Object langObj = root.opt(KEY_LANGUAGE);
            String rawLang = (langObj instanceof String) ? ((String) langObj).trim() : "";
            boolean validLang = !rawLang.isEmpty() && app.zaxor.aurora.AuroraI18n.isSupportedMode(rawLang);
            String lang = validLang ? app.zaxor.aurora.AuroraI18n.normalizeMode(rawLang) : "";
            Object dimObj = root.opt(KEY_DIMMER_LEVEL);
            Integer dimmer = (dimObj instanceof Integer)
                    ? Math.max(0, Math.min(65, (Integer) dimObj))
                    : null;
            Object warmObj = root.opt(KEY_DIMMER_WARM);
            Boolean warm = (warmObj instanceof Boolean) ? (Boolean) warmObj : null;
            Object orientObj = root.opt(KEY_ORIENTATION_MODE);
            Integer orient = (orientObj instanceof Integer)
                    ? Math.max(ORIENT_PORTRAIT, Math.min(ORIENT_FULL_SENSOR, (Integer) orientObj))
                    : null;
            Object timerObj = root.opt(KEY_SESSION_TIMER_MIN);
            Integer timerMin = (timerObj instanceof Integer)
                    ? Math.max(10, Math.min(120, (Integer) timerObj))
                    : null;

            if (p != null) {
                SharedPreferences.Editor ed = p.edit();
                if (validLang) {
                    ed.putString(KEY_LANGUAGE, lang);
                    app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(lang);
                    if (appContext != null) {
                        app.zaxor.aurora.AuroraConfig.setLanguageMode(appContext, lang);
                    }
                }
                if (dimmer != null) ed.putInt(KEY_DIMMER_LEVEL, dimmer);
                if (warm != null) ed.putBoolean(KEY_DIMMER_WARM, warm);
                if (orient != null) ed.putInt(KEY_ORIENTATION_MODE, orient);
                if (timerMin != null) ed.putInt(KEY_SESSION_TIMER_MIN, timerMin);
                for (Map.Entry<String, Boolean> entry : validatedBools.entrySet()) {
                    ed.putBoolean(entry.getKey(), entry.getValue());
                }
                ed.commit();
            }
            return true;
        } catch (Throwable e) {
            TinderLogger.warn("importJson rejected invalid payload", e);
            return false;
        }
    }

    /**
     * Resets non-security feature toggles & visual preferences to defaults. Preserves AppLock PIN/lockout state.
     */
    public static void resetDefaultsPreserveSecurity() {
        SharedPreferences p = prefs;
        if (p == null) return;
        SharedPreferences.Editor ed = p.edit();
        ed.putBoolean(KEY_MASTER_PAUSE, false);
        ed.putInt(KEY_DIMMER_LEVEL, 0);
        ed.putBoolean(KEY_DIMMER_WARM, true);
        ed.putInt(KEY_ORIENTATION_MODE, ORIENT_PORTRAIT);
        ed.remove(KEY_UNDO_SNAPSHOT);
        for (TinderPatchFeature f : TinderPatchFeature.values()) {
            if (f.isSecurityCritical() || f.isBuildTimeOnly()) continue;
            ed.putBoolean(f.prefKey, f.defaultEnabled);
        }
        ed.commit();
    }

    /** Package-private hook for unit tests without Android Context. */
    static void clearForTests() {
        APPLIED_FEATURES.clear();
        PATCH_DEFAULTS.clear();
        prefs = null;
    }
}
