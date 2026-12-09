// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosSettings.java
// Java / Android API 26+ / Thread-safe preferences, strict typed JSON backup allowlist, Quick Profiles & Undo

package app.zaxor.extension.photos;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@SuppressWarnings("unused")
public final class PhotosSettings {

    public static final String PREFS_NAME = "zaxor_photos_x0r_prefs";
    public static final String KEY_LANGUAGE = "photos_language";
    public static final String KEY_MASTER_PAUSE = "photos_master_pause";
    public static final String KEY_VIEWER_BRIGHTNESS_PCT = "photos_viewer_brightness_pct";
    public static final String KEY_DIMMER_INTENSITY_PCT = "photos_dimmer_intensity_pct";
    public static final String KEY_DIMMER_WARM = "photos_dimmer_warm";
    public static final String KEY_DIMMER_AUTO_NIGHT = "photos_dimmer_auto_night";
    public static final String KEY_PILL_X = "photos_pill_x";
    public static final String KEY_PILL_Y = "photos_pill_y";
    public static final String KEY_LOCK_TIMEOUT_SEC = "photos_lock_timeout_sec";
    public static final String KEY_RECENTS_WITH_LOCK = "photos_recents_with_lock";
    public static final String KEY_PIN_HASH = "photos_pin_hash";
    public static final String KEY_PIN_FAIL_COUNT = "photos_pin_fail_count";
    public static final String KEY_PIN_LOCKOUT_UNTIL = "photos_pin_lockout_until";
    public static final String KEY_PIN_LOCKOUT_BOOT = "photos_pin_lockout_boot";
    public static final String KEY_PIN_LOCKOUT_WALL_MS = "photos_pin_lockout_wall_ms";
    public static final String KEY_PIN_LOCKOUT_DUR_MS = "photos_pin_lockout_dur_ms";
    public static final String KEY_FLOATING_TAB_BAR_STYLE = "photos_floating_tab_bar_style";
    public static final String KEY_AI_MODELS_BYPASS_MODE = "photos_ai_models_bypass_mode";
    public static final String KEY_BRANDING_STYLE = "photos_branding_style";
    public static final String KEY_SPOOF_PROFILE = "photos_spoof_profile";
    public static final String KEY_VIEWER_ORIENTATION = "photos_viewer_orientation"; // 0=Auto, 1=Portrait, 2=Landscape, 3=SensorLandscape
    public static final String KEY_VIDEO_LOUDNESS_MB = "photos_video_loudness_mb"; // 0..800 mB
    public static final String KEY_SESSION_REMINDER_MIN = "photos_session_reminder_min"; // 15..180 min
    public static final String KEY_ORIENTATION_MODE = "photos_orientation_mode";
    public static final String KEY_FONT_SCALE_PCT = "photos_font_scale_pct";

    // Security keys strictly excluded from JSON export/import & preserved across reset/profiles.
    private static final Set<String> NON_EXPORTABLE_KEYS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            KEY_MASTER_PAUSE,
            KEY_LOCK_TIMEOUT_SEC,
            KEY_RECENTS_WITH_LOCK,
            KEY_PIN_HASH,
            KEY_PIN_FAIL_COUNT,
            KEY_PIN_LOCKOUT_UNTIL,
            KEY_PIN_LOCKOUT_BOOT,
            KEY_PIN_LOCKOUT_WALL_MS,
            KEY_PIN_LOCKOUT_DUR_MS,
            "feat_" + PhotosPatchFeature.BIOMETRIC_APP_LOCK.id,
            "feat_" + PhotosPatchFeature.PRIVACY_RECENTS_SHIELD.id,
            PhotosNotesVault.KEY_NOTES_JSON
    )));

    private static final Set<String> EXPORTABLE_BOOL_KEYS;
    private static final Set<String> EXPORTABLE_INT_KEYS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            KEY_VIEWER_BRIGHTNESS_PCT,
            KEY_DIMMER_INTENSITY_PCT,
            KEY_PILL_X,
            KEY_PILL_Y,
            KEY_VIEWER_ORIENTATION,
            KEY_VIDEO_LOUDNESS_MB,
            KEY_SESSION_REMINDER_MIN,
            KEY_FONT_SCALE_PCT,
            PhotosSessionGuard.KEY_REMINDER_MIN
    )));
    private static final Set<String> EXPORTABLE_STRING_KEYS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            KEY_LANGUAGE,
            KEY_FLOATING_TAB_BAR_STYLE,
            KEY_AI_MODELS_BYPASS_MODE,
            KEY_BRANDING_STYLE,
            KEY_SPOOF_PROFILE,
            KEY_ORIENTATION_MODE,
            PhotosTimelineFilter.KEY_MODE,
            PhotosTimelineFilter.KEY_FOLDERS,
            PhotosPhenotypeManager.KEY_PRESET
    )));

    static {
        Set<String> bools = new HashSet<>();
        bools.add(KEY_DIMMER_WARM);
        bools.add(KEY_DIMMER_AUTO_NIGHT);
        for (PhotosPatchFeature f : PhotosPatchFeature.values()) {
            String key = "feat_" + f.id;
            if (!NON_EXPORTABLE_KEYS.contains(key)) {
                bools.add(key);
            }
        }
        EXPORTABLE_BOOL_KEYS = Collections.unmodifiableSet(bools);
    }

    private static final Set<String> APPLIED_FEATURES = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Map<String, String> BUILD_DEFAULTS = new ConcurrentHashMap<>();
    private static volatile String buildMetadataAnchorKey;
    private static volatile String buildMetadataAnchorValue;
    private static volatile SharedPreferences prefs;
    private static volatile Map<String, Object> lastProfileUndoSnapshot;

    private PhotosSettings() {
    }

    /**
     * Patch-time anchor populated by PhotosHookEngine so target Application.onCreate()
     * requires zero local registers even on minimal Hilt/Dagger generated subclasses.
     */
    public static void registerBuildMetadata() {
        String k = buildMetadataAnchorKey;
        String v = buildMetadataAnchorValue;
        if (k != null && v != null) {
            setBuildDefault(k, v);
        }
    }

    private static volatile Context appContext;

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
        if (prefs != null) return;
        try {
            prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
        }
    }

    public static String getOrientationMode() {
        SharedPreferences sp = prefs;
        String val = sp != null ? sp.getString(KEY_ORIENTATION_MODE, "auto") : "auto";
        if (val == null) return "auto";
        String n = val.trim().toLowerCase(java.util.Locale.ROOT);
        if ("portrait".equals(n) || "landscape".equals(n) || "sensor_landscape".equals(n)) return n;
        return "auto";
    }

    public static void setOrientationMode(String mode) {
        String n = "auto";
        if (mode != null) {
            String s = mode.trim().toLowerCase(java.util.Locale.ROOT);
            if ("portrait".equals(s) || "landscape".equals(s) || "sensor_landscape".equals(s)) n = s;
        }
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putString(KEY_ORIENTATION_MODE, n).apply();
        }
    }

    public static int getFontScalePct() {
        SharedPreferences sp = prefs;
        int raw = sp != null ? sp.getInt(KEY_FONT_SCALE_PCT, 100) : 100;
        return clamp(raw, 85, 130);
    }

    public static void setFontScalePct(int pct) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putInt(KEY_FONT_SCALE_PCT, clamp(pct, 85, 130)).apply();
        }
    }

    public static void markApplied(String featureId) {
        if (featureId != null && !featureId.isEmpty()) {
            APPLIED_FEATURES.add(featureId);
        }
    }

    public static String getBuildDefault(String key) {
        return key != null ? BUILD_DEFAULTS.get(key) : null;
    }

    public static void setBuildDefault(String key, String value) {
        if (key != null && value != null) {
            BUILD_DEFAULTS.put(key, value);
        }
    }

    public static boolean isApplied(PhotosPatchFeature feature) {
        return feature != null && APPLIED_FEATURES.contains(feature.id);
    }

    public static int getAppliedCount() {
        return APPLIED_FEATURES.size();
    }

    public static int getActiveFeatureCount() {
        int count = 0;
        for (PhotosPatchFeature f : PhotosPatchFeature.values()) {
            if (isFeatureActive(f)) count++;
        }
        return count;
    }

    public static boolean isMasterPaused() {
        SharedPreferences sp = prefs;
        return sp != null && sp.getBoolean(KEY_MASTER_PAUSE, false);
    }

    public static void setMasterPaused(boolean paused) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_MASTER_PAUSE, paused).apply();
        }
    }

    public static boolean isFeatureToggledOn(PhotosPatchFeature feature) {
        if (feature == null) return false;
        SharedPreferences sp = prefs;
        if (sp == null) return feature.defaultEnabled;
        return sp.getBoolean("feat_" + feature.id, feature.defaultEnabled);
    }

    public static void setFeatureToggledOn(PhotosPatchFeature feature, boolean enabled) {
        if (feature == null) return;
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean("feat_" + feature.id, enabled).apply();
        }
    }

    public static boolean isFeatureActive(PhotosPatchFeature feature) {
        if (feature == null || !isApplied(feature)) return false;
        // Security features are strictly immune to Master Pause & CrashGuard Safe Mode.
        if (feature == PhotosPatchFeature.BIOMETRIC_APP_LOCK
                || feature == PhotosPatchFeature.PRIVACY_RECENTS_SHIELD) {
            return isFeatureToggledOn(feature);
        }
        if (isMasterPaused() || PhotosLogger.isSafeModeActive()) {
            return false;
        }
        return isFeatureToggledOn(feature);
    }

    public static String getLanguage() {
        SharedPreferences sp = prefs;
        String def = BUILD_DEFAULTS.getOrDefault(KEY_LANGUAGE, "auto");
        String val = sp != null ? sp.getString(KEY_LANGUAGE, def) : def;
        return app.zaxor.aurora.AuroraI18n.normalizeMode(val);
    }

    public static void setLanguage(String lang) {
        String clean = app.zaxor.aurora.AuroraI18n.normalizeMode(lang);
        app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(clean);
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putString(KEY_LANGUAGE, clean).apply();
        }
    }

    public static int getViewerBrightnessPct() {
        SharedPreferences sp = prefs;
        int raw = sp != null ? sp.getInt(KEY_VIEWER_BRIGHTNESS_PCT, 88) : 88;
        return clamp(raw, 40, 100);
    }

    public static void setViewerBrightnessPct(int pct) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putInt(KEY_VIEWER_BRIGHTNESS_PCT, clamp(pct, 40, 100)).apply();
        }
    }

    public static int getDimmerIntensityPct() {
        SharedPreferences sp = prefs;
        int raw = sp != null ? sp.getInt(KEY_DIMMER_INTENSITY_PCT, 28) : 28;
        return clamp(raw, 0, 65);
    }

    public static void setDimmerIntensityPct(int pct) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putInt(KEY_DIMMER_INTENSITY_PCT, clamp(pct, 0, 65)).apply();
        }
    }

    public static boolean isDimmerWarm() {
        SharedPreferences sp = prefs;
        return sp == null || sp.getBoolean(KEY_DIMMER_WARM, true);
    }

    public static void setDimmerWarm(boolean warm) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_DIMMER_WARM, warm).apply();
        }
    }

    public static boolean isDimmerAutoNight() {
        SharedPreferences sp = prefs;
        return sp != null && sp.getBoolean(KEY_DIMMER_AUTO_NIGHT, false);
    }

    public static void setDimmerAutoNight(boolean autoNight) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_DIMMER_AUTO_NIGHT, autoNight).apply();
        }
    }

    public static int getPillX(int def) {
        SharedPreferences sp = prefs;
        return sp != null ? sp.getInt(KEY_PILL_X, def) : def;
    }

    public static int getPillY(int def) {
        SharedPreferences sp = prefs;
        return sp != null ? sp.getInt(KEY_PILL_Y, def) : def;
    }

    public static void setPillPosition(int x, int y) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putInt(KEY_PILL_X, x).putInt(KEY_PILL_Y, y).apply();
        }
    }

    public static int getLockTimeoutSeconds() {
        SharedPreferences sp = prefs;
        int v = sp != null ? sp.getInt(KEY_LOCK_TIMEOUT_SEC, 0) : 0;
        return clamp(v, 0, 300);
    }

    public static void setLockTimeoutSeconds(int sec) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putInt(KEY_LOCK_TIMEOUT_SEC, clamp(sec, 0, 300)).apply();
        }
    }

    public static boolean isRecentsShieldWithLockEnabled() {
        SharedPreferences sp = prefs;
        return sp == null || sp.getBoolean(KEY_RECENTS_WITH_LOCK, true);
    }

    public static void setRecentsShieldWithLockEnabled(boolean enabled) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_RECENTS_WITH_LOCK, enabled).apply();
        }
    }

    public static String getFloatingTabBarStyle() {
        SharedPreferences sp = prefs;
        String def = BUILD_DEFAULTS.getOrDefault(KEY_FLOATING_TAB_BAR_STYLE, "stock");
        String val = sp != null ? sp.getString(KEY_FLOATING_TAB_BAR_STYLE, def) : def;
        if (val == null) return "stock";
        String norm = val.trim().toLowerCase(java.util.Locale.ROOT);
        if ("compact".equals(norm) || "minimal".equals(norm)) return norm;
        return "stock";
    }

    public static void setFloatingTabBarStyle(String style) {
        String norm = "stock";
        if (style != null) {
            String s = style.trim().toLowerCase(java.util.Locale.ROOT);
            if ("compact".equals(s) || "minimal".equals(s)) norm = s;
        }
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putString(KEY_FLOATING_TAB_BAR_STYLE, norm).apply();
        }
    }

    public static String getAiModelsBypassMode() {
        SharedPreferences sp = prefs;
        String def = BUILD_DEFAULTS.getOrDefault(KEY_AI_MODELS_BYPASS_MODE, "auto_seed");
        String val = sp != null ? sp.getString(KEY_AI_MODELS_BYPASS_MODE, def) : def;
        if (val == null) return "auto_seed";
        String norm = val.trim().toLowerCase(java.util.Locale.ROOT);
        if ("bypass_mdd_wait".equals(norm) || "stock".equals(norm)) return norm;
        return "auto_seed";
    }

    public static void setAiModelsBypassMode(String mode) {
        String norm = "auto_seed";
        if (mode != null) {
            String s = mode.trim().toLowerCase(java.util.Locale.ROOT);
            if ("bypass_mdd_wait".equals(s) || "stock".equals(s)) norm = s;
        }
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putString(KEY_AI_MODELS_BYPASS_MODE, norm).apply();
        }
    }

    public static String getBrandingStyle() {
        SharedPreferences sp = prefs;
        String def = BUILD_DEFAULTS.getOrDefault(KEY_BRANDING_STYLE, "stock");
        String val = sp != null ? sp.getString(KEY_BRANDING_STYLE, def) : def;
        return val != null ? val.trim().toLowerCase(java.util.Locale.ROOT) : "stock";
    }

    public static String getSpoofProfile() {
        SharedPreferences sp = prefs;
        String def = BUILD_DEFAULTS.getOrDefault(KEY_SPOOF_PROFILE, "auto");
        String val = sp != null ? sp.getString(KEY_SPOOF_PROFILE, def) : def;
        if (val == null) return "auto";
        String norm = val.trim().toLowerCase(java.util.Locale.ROOT);
        if ("pixel_xl".equals(norm) || "pixel_5".equals(norm) || "pixel_9_pro_xl".equals(norm)) {
            return norm;
        }
        return "auto";
    }

    public static void setSpoofProfile(String profile) {
        String norm = "auto";
        if (profile != null) {
            String s = profile.trim().toLowerCase(java.util.Locale.ROOT);
            if ("pixel_xl".equals(s) || "pixel_5".equals(s) || "pixel_9_pro_xl".equals(s)) {
                norm = s;
            }
        }
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putString(KEY_SPOOF_PROFILE, norm).apply();
        }
    }

    public static int getViewerOrientationMode() {
        SharedPreferences sp = prefs;
        return clamp(sp != null ? sp.getInt(KEY_VIEWER_ORIENTATION, 0) : 0, 0, 3);
    }

    public static void setViewerOrientationMode(int mode) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putInt(KEY_VIEWER_ORIENTATION, clamp(mode, 0, 3)).apply();
        }
    }

    public static int getVideoLoudnessMb() {
        SharedPreferences sp = prefs;
        return clamp(sp != null ? sp.getInt(KEY_VIDEO_LOUDNESS_MB, 300) : 300, 0, 800);
    }

    public static void setVideoLoudnessMb(int mb) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putInt(KEY_VIDEO_LOUDNESS_MB, clamp(mb, 0, 800)).apply();
        }
    }

    public static int getSessionReminderMinutes() {
        SharedPreferences sp = prefs;
        return clamp(sp != null ? sp.getInt(KEY_SESSION_REMINDER_MIN, 45) : 45, 15, 180);
    }

    public static void setSessionReminderMinutes(int mins) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putInt(KEY_SESSION_REMINDER_MIN, clamp(mins, 15, 180)).apply();
        }
    }

    public static SharedPreferences rawPrefs() {
        return prefs;
    }

    // ---- Quick Profiles + Atomic Undo (excludes security keys) ----

    public static boolean hasProfileUndo() {
        return lastProfileUndoSnapshot != null;
    }

    private static void saveUndoSnapshot() {
        SharedPreferences sp = prefs;
        if (sp == null) return;
        Map<String, Object> snap = new HashMap<>();
        for (String key : EXPORTABLE_BOOL_KEYS) {
            if (sp.contains(key)) snap.put(key, sp.getBoolean(key, false));
        }
        for (String key : EXPORTABLE_INT_KEYS) {
            if (sp.contains(key)) snap.put(key, sp.getInt(key, 0));
        }
        lastProfileUndoSnapshot = snap;
    }

    public static void applyQuickProfile(String profileId) {
        SharedPreferences sp = prefs;
        if (sp == null || profileId == null) return;
        saveUndoSnapshot();
        SharedPreferences.Editor ed = sp.edit();
        if ("zen_clean".equals(profileId)) {
            ed.putBoolean("feat_" + PhotosPatchFeature.HIDE_AI_TOOLS.id, true);
            ed.putBoolean("feat_" + PhotosPatchFeature.HIDE_STORAGE_PROMOS.id, true);
            ed.putBoolean("feat_" + PhotosPatchFeature.HIDE_MEMORIES_NAGS.id, true);
            ed.putBoolean("feat_" + PhotosPatchFeature.HIDE_PRINT_SHOP_OFFERS.id, true);
            ed.putBoolean("feat_" + PhotosPatchFeature.REMOVE_TELEMETRY.id, true);
            ed.putBoolean("feat_" + PhotosPatchFeature.ONLY_REAL_CAMERA_DCIM.id, true);
            ed.putBoolean("feat_" + PhotosPatchFeature.DOUBLE_BACK_EXIT.id, true);
        } else if ("oled_cinema".equals(profileId)) {
            ed.putBoolean("feat_" + PhotosPatchFeature.AMOLED_DARK_THEME.id, true);
            ed.putBoolean("feat_" + PhotosPatchFeature.HIGH_REFRESH_RATE.id, true);
            ed.putBoolean("feat_" + PhotosPatchFeature.KEEP_SCREEN_ON_VIEWER.id, true);
            ed.putBoolean("feat_" + PhotosPatchFeature.VIEWER_MAX_BRIGHTNESS.id, true);
            ed.putInt(KEY_VIEWER_BRIGHTNESS_PCT, 92);
            ed.putBoolean("feat_" + PhotosPatchFeature.OLED_NIGHT_DIMMER.id, false);
        } else if ("night_privacy".equals(profileId)) {
            ed.putBoolean("feat_" + PhotosPatchFeature.AMOLED_DARK_THEME.id, true);
            ed.putBoolean("feat_" + PhotosPatchFeature.OLED_NIGHT_DIMMER.id, true);
            ed.putInt(KEY_DIMMER_INTENSITY_PCT, 32);
            ed.putBoolean(KEY_DIMMER_WARM, true);
            ed.putBoolean("feat_" + PhotosPatchFeature.SANITIZE_SHARED_LINKS.id, true);
            ed.putBoolean("feat_" + PhotosPatchFeature.EXIF_PRIVACY_SCRUBBER.id, true);
            ed.putBoolean("feat_" + PhotosPatchFeature.DISABLE_HAPTICS.id, true);
        }
        ed.apply();
    }

    public static boolean undoLastProfile() {
        SharedPreferences sp = prefs;
        Map<String, Object> snap = lastProfileUndoSnapshot;
        if (sp == null || snap == null) return false;
        SharedPreferences.Editor ed = sp.edit();
        for (String key : EXPORTABLE_BOOL_KEYS) {
            Object v = snap.get(key);
            if (v instanceof Boolean) {
                ed.putBoolean(key, (Boolean) v);
            } else {
                ed.remove(key);
            }
        }
        for (String key : EXPORTABLE_INT_KEYS) {
            Object v = snap.get(key);
            if (v instanceof Integer) {
                ed.putInt(key, (Integer) v);
            } else {
                ed.remove(key);
            }
        }
        ed.apply();
        lastProfileUndoSnapshot = null;
        return true;
    }

    /** Resets non-security settings to defaults while strictly preserving AppLock/PIN/Recents keys. */
    public static void resetNonSecurityDefaults() {
        SharedPreferences sp = prefs;
        if (sp == null) return;
        SharedPreferences.Editor ed = sp.edit();
        for (String key : sp.getAll().keySet()) {
            if (!NON_EXPORTABLE_KEYS.contains(key)) {
                ed.remove(key);
            }
        }
        ed.apply();
        lastProfileUndoSnapshot = null;
    }

    // ---- Strict Positive Typed JSON Backup & Restore ----

    public static String exportJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "kazexor-photos-x0r-v1");
            root.put("bundle", BuildConfig.BUNDLE_VERSION);
            JSONObject bools = new JSONObject();
            JSONObject ints = new JSONObject();
            JSONObject strings = new JSONObject();

            SharedPreferences sp = prefs;
            for (String key : EXPORTABLE_BOOL_KEYS) {
                if (sp != null && sp.contains(key)) {
                    bools.put(key, sp.getBoolean(key, false));
                }
            }
            for (String key : EXPORTABLE_INT_KEYS) {
                if (sp != null && sp.contains(key)) {
                    ints.put(key, sp.getInt(key, 0));
                }
            }
            for (String key : EXPORTABLE_STRING_KEYS) {
                if (sp != null && sp.contains(key)) {
                    strings.put(key, sp.getString(key, "auto"));
                }
            }
            root.put("booleans", bools);
            root.put("integers", ints);
            root.put("strings", strings);
            return root.toString(2);
        } catch (Throwable e) {
            PhotosLogger.warn("JSON export failed", e);
            return "{}";
        }
    }

    public static boolean importJson(String raw) {
        if (raw == null || raw.length() > 64 * 1024) return false;
        SharedPreferences sp = prefs;
        if (sp == null) return false;
        try {
            JSONObject root = new JSONObject(raw.trim());
            if (!"kazexor-photos-x0r-v1".equals(root.optString("schema", ""))) {
                return false;
            }
            SharedPreferences.Editor ed = sp.edit();
            JSONObject bools = root.optJSONObject("booleans");
            if (bools != null) {
                Iterator<String> it = bools.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    if (EXPORTABLE_BOOL_KEYS.contains(k) && !NON_EXPORTABLE_KEYS.contains(k)) {
                        Object val = bools.opt(k);
                        if (val instanceof Boolean) {
                            ed.putBoolean(k, (Boolean) val);
                        }
                    }
                }
            }
            JSONObject ints = root.optJSONObject("integers");
            if (ints != null) {
                Iterator<String> it = ints.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    if (EXPORTABLE_INT_KEYS.contains(k) && !NON_EXPORTABLE_KEYS.contains(k)) {
                        Object val = ints.opt(k);
                        if (val instanceof Integer || val instanceof Long) {
                            long lv = ((Number) val).longValue();
                            int n = (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, lv));
                            if (KEY_VIEWER_BRIGHTNESS_PCT.equals(k)) n = clamp(n, 40, 100);
                            else if (KEY_DIMMER_INTENSITY_PCT.equals(k)) n = clamp(n, 0, 65);
                            else if (KEY_PILL_X.equals(k) || KEY_PILL_Y.equals(k)) n = clamp(n, 0, 10000);
                            else if (KEY_VIEWER_ORIENTATION.equals(k)) n = clamp(n, 0, 3);
                            else if (KEY_VIDEO_LOUDNESS_MB.equals(k)) n = clamp(n, 0, 800);
                            else if (KEY_SESSION_REMINDER_MIN.equals(k)) n = clamp(n, 15, 180);
                            else if (KEY_FONT_SCALE_PCT.equals(k)) n = clamp(n, 85, 130);
                            else if (PhotosSessionGuard.KEY_REMINDER_MIN.equals(k)) n = clamp(n, 5, 180);
                            ed.putInt(k, n);
                        }
                    }
                }
            }
            JSONObject strings = root.optJSONObject("strings");
            if (strings != null) {
                Iterator<String> it = strings.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    if (EXPORTABLE_STRING_KEYS.contains(k) && !NON_EXPORTABLE_KEYS.contains(k)) {
                        Object val = strings.opt(k);
                        if (val instanceof String) {
                            String sv = (String) val;
                            if (KEY_LANGUAGE.equals(k)) {
                                if (app.zaxor.aurora.AuroraI18n.isSupportedMode(sv)) {
                                    String nl = app.zaxor.aurora.AuroraI18n.normalizeMode(sv);
                                    ed.putString(k, nl);
                                    app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(nl);
                                    if (appContext != null) {
                                        app.zaxor.aurora.AuroraConfig.setLanguageMode(appContext, nl);
                                    }
                                }
                            } else if (KEY_FLOATING_TAB_BAR_STYLE.equals(k)) {
                                String ns = sv.trim().toLowerCase(java.util.Locale.ROOT);
                                if ("stock".equals(ns) || "compact".equals(ns) || "minimal".equals(ns)) {
                                    ed.putString(k, ns);
                                }
                            } else if (KEY_AI_MODELS_BYPASS_MODE.equals(k)) {
                                String nm = sv.trim().toLowerCase(java.util.Locale.ROOT);
                                if ("auto_seed".equals(nm) || "bypass_mdd_wait".equals(nm) || "stock".equals(nm)) {
                                    ed.putString(k, nm);
                                }
                            } else if (KEY_BRANDING_STYLE.equals(k)) {
                                ed.putString(k, sv.trim().toLowerCase(java.util.Locale.ROOT));
                            } else if (KEY_SPOOF_PROFILE.equals(k)) {
                                String np = sv.trim().toLowerCase(java.util.Locale.ROOT);
                                if ("auto".equals(np) || "pixel_xl".equals(np)
                                        || "pixel_5".equals(np) || "pixel_9_pro_xl".equals(np)) {
                                    ed.putString(k, np);
                                }
                            } else if (PhotosTimelineFilter.KEY_MODE.equals(k)) {
                                String fm = sv.trim().toLowerCase(java.util.Locale.ROOT);
                                ed.putString(k, PhotosTimelineFilter.MODE_ALLOWLIST.equals(fm)
                                        ? PhotosTimelineFilter.MODE_ALLOWLIST
                                        : PhotosTimelineFilter.MODE_BLOCKLIST);
                            } else if (PhotosTimelineFilter.KEY_FOLDERS.equals(k)) {
                                ed.putString(k, sv.trim());
                            } else if (PhotosPhenotypeManager.KEY_PRESET.equals(k)) {
                                ed.putString(k, PhotosPhenotypeManager.normalizePreset(sv));
                            } else if (KEY_ORIENTATION_MODE.equals(k)) {
                                String om = sv.trim().toLowerCase(java.util.Locale.ROOT);
                                if ("auto".equals(om) || "portrait".equals(om) || "landscape".equals(om) || "sensor_landscape".equals(om)) {
                                    ed.putString(k, om);
                                }
                            }
                        }
                    }
                }
            }
            ed.apply();
            return true;
        } catch (Throwable e) {
            PhotosLogger.warn("JSON import failed", e);
            return false;
        }
    }

    public static void resetForTesting(SharedPreferences mockPrefs) {
        prefs = mockPrefs;
        APPLIED_FEATURES.clear();
        BUILD_DEFAULTS.clear();
        lastProfileUndoSnapshot = null;
        PhotosPhenotypeManager.resetForTesting();
        PhotosToolkit.resetForTesting();
        PhotosSessionGuard.resetForTesting();
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
