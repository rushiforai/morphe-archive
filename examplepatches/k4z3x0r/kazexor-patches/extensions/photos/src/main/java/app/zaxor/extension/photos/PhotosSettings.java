/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosSettings.java
// Java / Android API 26+ / Thread-safe preferences, strict typed JSON backup allowlist, Quick Profiles & Undo

package app.zaxor.extension.photos;

import app.zaxor.aurora.AuroraFlagLabStore;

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
import java.util.concurrent.atomic.AtomicBoolean;

@SuppressWarnings("unused")
public final class PhotosSettings {

    public static final String PREFS_NAME = "zaxor_photos_x0r_prefs";
    public static final String KEY_LANGUAGE = "photos_language";
    public static final String KEY_MASTER_PAUSE = "photos_master_pause";
    public static final String KEY_HIDE_INAPP_SETTINGS_ENTRY = "photos_hide_inapp_settings_entry";
    public static final String KEY_HOME_CLOUD_COUNTER = "photos_home_cloud_counter";
    public static final String KEY_VIEWER_BRIGHTNESS_PCT = "photos_viewer_brightness_pct";
    public static final String KEY_DIMMER_INTENSITY_PCT = "photos_dimmer_intensity_pct";
    public static final String KEY_DIMMER_WARM = "photos_dimmer_warm";
    public static final String KEY_DIMMER_AUTO_NIGHT = "photos_dimmer_auto_night";
    public static final String KEY_DIMMER_VIEWER_ONLY = "photos_dimmer_viewer_only";
    public static final String KEY_DOUBLE_BACK_VIEWER = "photos_double_back_viewer";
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
    public static final String KEY_ICON_PRESET = "photos_icon_preset";
    public static final String KEY_DEVICE_PROFILE = "photos_device_profile";
    public static final String KEY_VIDEO_BACKUP_CAP_MB = "photos_video_backup_cap_mb";
    public static final String KEY_VIDEO_SPEED_X100 = "photos_video_speed_x100";
    public static final String KEY_VIDEO_LOOP = "photos_video_loop";
    public static final String KEY_VIDEO_START_MUTED = "photos_video_start_muted";
    public static final String KEY_VIDEO_HOLD_2X = "photos_video_hold_2x";
    public static final String KEY_VIDEO_AUTO_LANDSCAPE = "photos_video_auto_landscape";
    public static final String KEY_HEADPHONE_AUTO_PAUSE = "photos_headphone_auto_pause";
    public static final String KEY_VIDEO_LOUDNESS_MB = "photos_video_loudness_mb";
    public static final String KEY_VIEWER_ORIENTATION_LOCK = "photos_viewer_orientation_lock";
    public static final String KEY_GRAYSCALE_VIEWING = "photos_grayscale_viewing";
    public static final String KEY_DECOY_PIN_HASH = "photos_decoy_pin_hash";
    public static final String KEY_PIN_AUDIT_LOG = "photos_pin_audit_log";
    public static final String KEY_HIDDEN_NAV_TABS = "photos_hidden_nav_tabs";
    public static final String KEY_BACKUP_CHARGING_ONLY = "photos_backup_charging_only";
    public static final String KEY_BACKUP_MIN_BATTERY_PCT = "photos_backup_min_battery_pct";
    public static final String KEY_BACKUP_BLOCK_METERED_ROAMING = "photos_backup_block_metered_roaming";
    public static final String KEY_CAST_GUARD_MODE = "photos_cast_guard_mode";
    public static final String KEY_SCREENSHOT_EXPIRE_DAYS = "photos_screenshot_expire_days";
    public static final String KEY_PHOTO_TAGS_JSON = "photos_offline_tags_json";
    public static final String KEY_GEO_AUTO_STAMP = "photos_geo_auto_stamp";
    public static final String KEY_LAB_UDON_MAGIC = "photos_lab_udon_magic";
    public static final String KEY_LAB_FONDUE_KEPLER = "photos_lab_fondue_kepler";
    public static final String KEY_LAB_VIDEO_AUDIO_AI = "photos_lab_video_audio_ai";
    public static final String KEY_LAB_HDR_PRO_TONE = "photos_lab_hdr_pro_tone";
    public static final String KEY_LAB_ASK_PHOTOS_EXT = "photos_lab_ask_photos_ext";
    public static final String KEY_LAB_FACE_RETOUCH_CROP = "photos_lab_face_retouch_crop";
    public static final String KEY_LAB_VIDEO_PRO_BOOST = "photos_lab_video_pro_boost";
    public static final String KEY_LAB_TIMELINE_FACE_UI = "photos_lab_timeline_face_ui";
    public static final String KEY_DOCK_STYLE = "photos_dock_style";
    public static final String KEY_STORY_TYPOGRAPHY = "photos_story_typography";
    public static final String KEY_GEO_PRESERVE_ON_EXPORT = "photos_geo_preserve_on_export";
    public static final String KEY_GEO_PIN_LAT = "photos_geo_pin_lat";
    public static final String KEY_GEO_PIN_LON = "photos_geo_pin_lon";
    public static final String KEY_GEO_PIN_PLACE = "photos_geo_pin_place";
    public static final String KEY_GEO_LAST_LIVE_JSON = "photos_geo_last_live_json";
    public static final String KEY_RECEIPT_LEDGER_JSON = "photos_receipt_ledger_json";

    // Security keys strictly excluded from JSON export/import & preserved across reset/profiles.
    private static final Set<String> NON_EXPORTABLE_KEYS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            KEY_MASTER_PAUSE,
            KEY_LOCK_TIMEOUT_SEC,
            KEY_RECENTS_WITH_LOCK,
            KEY_PIN_HASH,
            KEY_DECOY_PIN_HASH,
            KEY_PIN_AUDIT_LOG,
            KEY_PIN_FAIL_COUNT,
            KEY_PIN_LOCKOUT_UNTIL,
            KEY_PIN_LOCKOUT_BOOT,
            KEY_PIN_LOCKOUT_WALL_MS,
            KEY_PIN_LOCKOUT_DUR_MS,
            KEY_GEO_LAST_LIVE_JSON,
            "feat_" + PhotosPatchFeature.BIOMETRIC_APP_LOCK.id,
            "feat_" + PhotosPatchFeature.PRIVACY_RECENTS_SHIELD.id
    )));

    private static final Set<String> EXPORTABLE_BOOL_KEYS;
    private static final Set<String> EXPORTABLE_INT_KEYS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            KEY_VIEWER_BRIGHTNESS_PCT,
            KEY_DIMMER_INTENSITY_PCT,
            KEY_PILL_X,
            KEY_PILL_Y,
            KEY_VIDEO_BACKUP_CAP_MB,
            KEY_VIDEO_SPEED_X100,
            KEY_VIDEO_LOUDNESS_MB,
            KEY_VIEWER_ORIENTATION_LOCK,
            KEY_BACKUP_MIN_BATTERY_PCT,
            KEY_CAST_GUARD_MODE,
            KEY_SCREENSHOT_EXPIRE_DAYS
    )));
    private static final Set<String> EXPORTABLE_STRING_KEYS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            KEY_LANGUAGE,
            KEY_ICON_PRESET,
            KEY_DEVICE_PROFILE,
            KEY_HIDDEN_NAV_TABS,
            KEY_PHOTO_TAGS_JSON,
            KEY_GEO_PIN_LAT,
            KEY_GEO_PIN_LON,
            KEY_GEO_PIN_PLACE,
            KEY_RECEIPT_LEDGER_JSON,
            PhotosTimelineFilter.KEY_MODE,
            PhotosTimelineFilter.KEY_FOLDERS
    )));

    static {
        Set<String> bools = new HashSet<>();
        bools.add(KEY_DIMMER_WARM);
        bools.add(KEY_DIMMER_AUTO_NIGHT);
        bools.add(KEY_DIMMER_VIEWER_ONLY);
        bools.add(KEY_DOUBLE_BACK_VIEWER);
        bools.add(KEY_VIDEO_LOOP);
        bools.add(KEY_VIDEO_START_MUTED);
        bools.add(KEY_VIDEO_HOLD_2X);
        bools.add(KEY_VIDEO_AUTO_LANDSCAPE);
        bools.add(KEY_HEADPHONE_AUTO_PAUSE);
        bools.add(KEY_GRAYSCALE_VIEWING);
        bools.add(KEY_BACKUP_CHARGING_ONLY);
        bools.add(KEY_BACKUP_BLOCK_METERED_ROAMING);
        bools.add(KEY_GEO_AUTO_STAMP);
        bools.add(KEY_LAB_UDON_MAGIC);
        bools.add(KEY_LAB_FONDUE_KEPLER);
        bools.add(KEY_LAB_VIDEO_AUDIO_AI);
        bools.add(KEY_LAB_HDR_PRO_TONE);
        bools.add(KEY_LAB_ASK_PHOTOS_EXT);
        bools.add(KEY_LAB_FACE_RETOUCH_CROP);
        bools.add(KEY_LAB_VIDEO_PRO_BOOST);
        bools.add(KEY_LAB_TIMELINE_FACE_UI);
        bools.add(KEY_GEO_PRESERVE_ON_EXPORT);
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
    private static final AtomicBoolean BUILD_METADATA_REGISTERED = new AtomicBoolean(false);
    private static volatile String buildMetadataAnchorKey;
    private static volatile String buildMetadataAnchorValue;
    private static volatile SharedPreferences prefs;
    private static volatile Map<String, Object> lastProfileUndoSnapshot;

    private PhotosSettings() {
    }

    /**
     * Idempotent bootstrap so early cold-start hooks (such as static {@code <clinit>} reads of
     * {@code android.os.Build} before {@code Application.onCreate()}) immediately observe patch defaults.
     */
    public static void ensureBuildMetadataRegistered() {
        if (BUILD_METADATA_REGISTERED.compareAndSet(false, true)) {
            registerBuildMetadata();
        }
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
        AuroraFlagLabStore.registerContext(appContext);
        if (prefs != null) return;
        try {
            prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            PhotosDeviceProfileEngine.invalidateCache();
        } catch (Throwable ignored) {
        }
    }

    public static void markApplied(String featureId) {
        if (featureId != null && !featureId.isEmpty()) {
            APPLIED_FEATURES.add(featureId);
            if (PhotosPatchFeature.DEVICE_PROFILE_SPOOF.id.equals(featureId)) {
                PhotosDeviceProfileEngine.invalidateCache();
            }
        }
    }

    public static String getBuildDefault(String key) {
        return key != null ? BUILD_DEFAULTS.get(key) : null;
    }

    public static void setBuildDefault(String key, String value) {
        if (key != null && value != null) {
            BUILD_DEFAULTS.put(key, value);
            if (KEY_DEVICE_PROFILE.equals(key)) {
                PhotosDeviceProfileEngine.invalidateCache();
            }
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
        PhotosDeviceProfileEngine.invalidateCache();
    }

    public static boolean isHideInAppSettingsEntry() {
        SharedPreferences sp = prefs;
        return sp != null && sp.getBoolean(KEY_HIDE_INAPP_SETTINGS_ENTRY, false);
    }

    public static void setHideInAppSettingsEntry(boolean hide) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_HIDE_INAPP_SETTINGS_ENTRY, hide).apply();
        }
    }

    public static boolean isHomeCloudCounterEnabled() {
        SharedPreferences sp = prefs;
        return sp == null || sp.getBoolean(KEY_HOME_CLOUD_COUNTER, true);
    }

    public static void setHomeCloudCounterEnabled(boolean enabled) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_HOME_CLOUD_COUNTER, enabled).apply();
        }
    }

    public static boolean isFeatureToggledOn(PhotosPatchFeature feature) {
        if (feature == null) return false;
        SharedPreferences sp = prefs;
        boolean def = feature.defaultEnabled;
        if (feature == PhotosPatchFeature.SMART_VIDEO_BACKUP_CAP && BUILD_DEFAULTS.containsKey(KEY_VIDEO_BACKUP_CAP_MB)) {
            int buildCap = parseIntOrDefault(BUILD_DEFAULTS.get(KEY_VIDEO_BACKUP_CAP_MB), -1);
            if (buildCap >= 0) {
                def = true;
            }
        }
        if (feature == PhotosPatchFeature.HIDE_AI_TOOLS && BUILD_DEFAULTS.containsKey(KEY_DEVICE_PROFILE)) {
            String buildProfile = PhotosDeviceProfileEngine.normalizeProfileId(BUILD_DEFAULTS.get(KEY_DEVICE_PROFILE));
            if (PhotosDeviceProfileEngine.PROFILE_HYBRID_4K_AI.equals(buildProfile)
                    || PhotosDeviceProfileEngine.PROFILE_PIXEL_10_PRO_XL.equals(buildProfile)
                    || PhotosDeviceProfileEngine.PROFILE_PIXEL_9_PRO_XL.equals(buildProfile)) {
                def = false;
            }
        }
        if (sp == null) return def;
        return sp.getBoolean("feat_" + feature.id, def);
    }

    public static void setFeatureToggledOn(PhotosPatchFeature feature, boolean enabled) {
        if (feature == null) return;
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean("feat_" + feature.id, enabled).apply();
        }
        if (feature == PhotosPatchFeature.DEVICE_PROFILE_SPOOF) {
            PhotosDeviceProfileEngine.invalidateCache();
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

    public static boolean isDimmerViewerOnly() {
        SharedPreferences sp = prefs;
        return sp != null && sp.getBoolean(KEY_DIMMER_VIEWER_ONLY, false);
    }

    public static void setDimmerViewerOnly(boolean viewerOnly) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_DIMMER_VIEWER_ONLY, viewerOnly).apply();
        }
    }

    public static boolean isDoubleBackViewerEnabled() {
        SharedPreferences sp = prefs;
        return sp == null || sp.getBoolean(KEY_DOUBLE_BACK_VIEWER, true);
    }

    public static void setDoubleBackViewerEnabled(boolean enabled) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_DOUBLE_BACK_VIEWER, enabled).apply();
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

    public static Context getAppContext() {
        return appContext;
    }

    public static String getIconPreset() {
        SharedPreferences sp = prefs;
        String def = BUILD_DEFAULTS.getOrDefault(KEY_ICON_PRESET, "stock");
        String val = sp != null ? sp.getString(KEY_ICON_PRESET, def) : def;
        return PhotosIconManager.normalizePresetKey(val);
    }

    public static void setIconPreset(String preset) {
        String clean = PhotosIconManager.normalizePresetKey(preset);
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putString(KEY_ICON_PRESET, clean).apply();
        }
    }

    /**
     * Video backup cap in MiB: {@code -1} = unlimited (up to 10 GiB), {@code 0} = photos only (skip all videos),
     * positive value (e.g. 50, 200, 500) = skip videos larger than N MiB.
     */
    public static int getVideoBackupCapMb() {
        SharedPreferences sp = prefs;
        int def = parseIntOrDefault(BUILD_DEFAULTS.get(KEY_VIDEO_BACKUP_CAP_MB), 0);
        int raw = sp != null ? sp.getInt(KEY_VIDEO_BACKUP_CAP_MB, def) : def;
        if (raw < 0) return -1;
        return Math.min(raw, 10_240);
    }

    public static void setVideoBackupCapMb(int capMb) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            int clean = capMb < 0 ? -1 : Math.min(capMb, 10_240);
            sp.edit().putInt(KEY_VIDEO_BACKUP_CAP_MB, clean).apply();
        }
    }

    public static int getVideoSpeedX100() {
        SharedPreferences sp = prefs;
        int def = parseIntOrDefault(BUILD_DEFAULTS.get(KEY_VIDEO_SPEED_X100), 100);
        int raw = sp != null ? sp.getInt(KEY_VIDEO_SPEED_X100, def) : def;
        return clamp(raw, 50, 200);
    }

    public static void setVideoSpeedX100(int speedX100) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putInt(KEY_VIDEO_SPEED_X100, clamp(speedX100, 50, 200)).apply();
        }
    }

    public static boolean isVideoLoopEnabled() {
        SharedPreferences sp = prefs;
        boolean def = "true".equalsIgnoreCase(BUILD_DEFAULTS.get(KEY_VIDEO_LOOP));
        return sp != null ? sp.getBoolean(KEY_VIDEO_LOOP, def) : def;
    }

    public static void setVideoLoopEnabled(boolean loop) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_VIDEO_LOOP, loop).apply();
        }
    }

    public static boolean isVideoStartMuted() {
        SharedPreferences sp = prefs;
        boolean def = "true".equalsIgnoreCase(BUILD_DEFAULTS.get(KEY_VIDEO_START_MUTED));
        return sp != null ? sp.getBoolean(KEY_VIDEO_START_MUTED, def) : def;
    }

    public static void setVideoStartMuted(boolean muted) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_VIDEO_START_MUTED, muted).apply();
        }
    }

    public static boolean isVideoHold2xEnabled() {
        SharedPreferences sp = prefs;
        return sp == null || sp.getBoolean(KEY_VIDEO_HOLD_2X, true);
    }

    public static void setVideoHold2xEnabled(boolean enabled) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_VIDEO_HOLD_2X, enabled).apply();
        }
    }

    public static boolean isVideoAutoLandscapeEnabled() {
        SharedPreferences sp = prefs;
        return sp != null && sp.getBoolean(KEY_VIDEO_AUTO_LANDSCAPE, false);
    }

    public static void setVideoAutoLandscapeEnabled(boolean enabled) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_VIDEO_AUTO_LANDSCAPE, enabled).apply();
        }
    }

    public static boolean isHeadphoneAutoPauseEnabled() {
        SharedPreferences sp = prefs;
        return sp != null && sp.getBoolean(KEY_HEADPHONE_AUTO_PAUSE, false);
    }

    public static void setHeadphoneAutoPauseEnabled(boolean enabled) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_HEADPHONE_AUTO_PAUSE, enabled).apply();
        }
    }

    /** Session-local video loudness boost in millibels (0 = OFF, up to +800 mB). */
    public static int getVideoLoudnessBoostMb() {
        SharedPreferences sp = prefs;
        int raw = sp != null ? sp.getInt(KEY_VIDEO_LOUDNESS_MB, 0) : 0;
        return clamp(raw, 0, 800);
    }

    public static void setVideoLoudnessBoostMb(int mb) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putInt(KEY_VIDEO_LOUDNESS_MB, clamp(mb, 0, 800)).apply();
        }
    }

    /** Viewer orientation lock: 0 = Auto, 1 = Portrait, 2 = Landscape, 3 = Sensor Landscape. */
    public static int getViewerOrientationLockMode() {
        SharedPreferences sp = prefs;
        int raw = sp != null ? sp.getInt(KEY_VIEWER_ORIENTATION_LOCK, 0) : 0;
        return clamp(raw, 0, 3);
    }

    public static void setViewerOrientationLockMode(int mode) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putInt(KEY_VIEWER_ORIENTATION_LOCK, clamp(mode, 0, 3)).apply();
        }
    }

    public static boolean isGrayscaleViewingEnabled() {
        SharedPreferences sp = prefs;
        return sp != null && sp.getBoolean(KEY_GRAYSCALE_VIEWING, false);
    }

    public static void setGrayscaleViewingEnabled(boolean enabled) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_GRAYSCALE_VIEWING, enabled).apply();
        }
    }

    public static boolean isBackupChargingOnly() {
        SharedPreferences sp = prefs;
        return sp != null && sp.getBoolean(KEY_BACKUP_CHARGING_ONLY, false);
    }

    public static void setBackupChargingOnly(boolean chargingOnly) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_BACKUP_CHARGING_ONLY, chargingOnly).apply();
        }
    }

    public static int getBackupMinBatteryPct() {
        SharedPreferences sp = prefs;
        int raw = sp != null ? sp.getInt(KEY_BACKUP_MIN_BATTERY_PCT, 0) : 0;
        return clamp(raw, 0, 90);
    }

    public static void setBackupMinBatteryPct(int pct) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putInt(KEY_BACKUP_MIN_BATTERY_PCT, clamp(pct, 0, 90)).apply();
        }
    }

    public static boolean isBackupBlockMeteredOrRoaming() {
        SharedPreferences sp = prefs;
        return sp == null || sp.getBoolean(KEY_BACKUP_BLOCK_METERED_ROAMING, true);
    }

    public static void setBackupBlockMeteredOrRoaming(boolean block) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_BACKUP_BLOCK_METERED_ROAMING, block).apply();
        }
    }

    /** Cast button guard mode: 1 = Hide Cast button completely (default), 0 = 2-tap confirmation guard. */
    public static int getCastGuardMode() {
        SharedPreferences sp = prefs;
        int raw = sp != null ? sp.getInt(KEY_CAST_GUARD_MODE, 1) : 1;
        return raw == 0 ? 0 : 1;
    }

    public static void setCastGuardMode(int mode) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putInt(KEY_CAST_GUARD_MODE, mode == 0 ? 0 : 1).apply();
        }
    }

    private static final String KEY_HYGIENE_VISUAL_PREVIEW = "ph_hygiene_visual_preview";

    /** Whether Storage Hygiene review dialogs display image thumbnails + Select All controls (#195). */
    public static boolean isHygieneVisualPreviewEnabled() {
        SharedPreferences sp = prefs;
        return sp == null || sp.getBoolean(KEY_HYGIENE_VISUAL_PREVIEW, true);
    }

    public static void setHygieneVisualPreviewEnabled(boolean enabled) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_HYGIENE_VISUAL_PREVIEW, enabled).apply();
        }
    }

    /** Screenshot auto-expire reminder threshold in days (0 = disabled, otherwise 7/14/30/60..365). */
    public static int getScreenshotExpireDays() {
        SharedPreferences sp = prefs;
        int raw = sp != null ? sp.getInt(KEY_SCREENSHOT_EXPIRE_DAYS, 0) : 0;
        return clamp(raw, 0, 365);
    }

    public static void setScreenshotExpireDays(int days) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putInt(KEY_SCREENSHOT_EXPIRE_DAYS, clamp(days, 0, 365)).apply();
        }
    }

    public static String getPhotoTagsJson() {
        SharedPreferences sp = prefs;
        String raw = sp != null ? sp.getString(KEY_PHOTO_TAGS_JSON, "{}") : "{}";
        return raw != null && !raw.isEmpty() ? raw : "{}";
    }

    public static void setPhotoTagsJson(String json) {
        SharedPreferences sp = prefs;
        if (sp != null && json != null && json.length() <= 32 * 1024) {
            sp.edit().putString(KEY_PHOTO_TAGS_JSON, json).apply();
        }
    }

    public static boolean isGeoAutoStampEnabled() {
        SharedPreferences sp = prefs;
        return sp == null || sp.getBoolean(KEY_GEO_AUTO_STAMP, true);
    }

    public static void setGeoAutoStampEnabled(boolean enabled) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_GEO_AUTO_STAMP, enabled).apply();
        }
    }

    public static boolean isLabEnabled(String key) {
        if (key == null) return false;
        SharedPreferences sp = prefs;
        return sp == null || sp.getBoolean(key, true);
    }

    public static void setLabEnabled(String key, boolean enabled) {
        if (key == null) return;
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(key, enabled).apply();
        }
    }

    public static String getDockStyle() {
        SharedPreferences sp = prefs;
        String v = sp != null ? sp.getString(KEY_DOCK_STYLE, "stock") : "stock";
        return v != null ? v : "stock";
    }

    public static void setDockStyle(String style) {
        SharedPreferences sp = prefs;
        if (sp != null && style != null) {
            sp.edit().putString(KEY_DOCK_STYLE, style).apply();
        }
    }

    public static String getStoryTypography() {
        SharedPreferences sp = prefs;
        String v = sp != null ? sp.getString(KEY_STORY_TYPOGRAPHY, "system") : "system";
        return v != null ? v : "system";
    }

    public static void setStoryTypography(String mode) {
        SharedPreferences sp = prefs;
        if (sp != null && mode != null) {
            sp.edit().putString(KEY_STORY_TYPOGRAPHY, mode).apply();
        }
    }

    public static boolean isGeoPreserveOnExportEnabled() {
        SharedPreferences sp = prefs;
        return sp == null || sp.getBoolean(KEY_GEO_PRESERVE_ON_EXPORT, true);
    }

    public static void setGeoPreserveOnExportEnabled(boolean enabled) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_GEO_PRESERVE_ON_EXPORT, enabled).apply();
        }
    }

    public static String getGeoPinLat() {
        SharedPreferences sp = prefs;
        return sp != null ? sp.getString(KEY_GEO_PIN_LAT, "") : "";
    }

    public static String getGeoPinLon() {
        SharedPreferences sp = prefs;
        return sp != null ? sp.getString(KEY_GEO_PIN_LON, "") : "";
    }

    public static String getGeoPinPlace() {
        SharedPreferences sp = prefs;
        return sp != null ? sp.getString(KEY_GEO_PIN_PLACE, "") : "";
    }

    public static void setGeoPin(double lat, double lon, String placeLabel) {
        SharedPreferences sp = prefs;
        if (sp == null) return;
        if (Double.isNaN(lat) || Double.isNaN(lon)
                || Math.abs(lat) > 90.0 || Math.abs(lon) > 180.0
                || (Math.abs(lat) < 1e-6 && Math.abs(lon) < 1e-6)) {
            sp.edit()
                    .remove(KEY_GEO_PIN_LAT)
                    .remove(KEY_GEO_PIN_LON)
                    .remove(KEY_GEO_PIN_PLACE)
                    .apply();
            return;
        }
        String safePlace = placeLabel != null ? placeLabel.trim() : "";
        if (safePlace.length() > 160) safePlace = safePlace.substring(0, 160);
        sp.edit()
                .putString(KEY_GEO_PIN_LAT, String.format(java.util.Locale.US, "%.6f", lat))
                .putString(KEY_GEO_PIN_LON, String.format(java.util.Locale.US, "%.6f", lon))
                .putString(KEY_GEO_PIN_PLACE, safePlace)
                .apply();
    }

    public static void clearGeoPin() {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit()
                    .remove(KEY_GEO_PIN_LAT)
                    .remove(KEY_GEO_PIN_LON)
                    .remove(KEY_GEO_PIN_PLACE)
                    .apply();
        }
    }

    public static String getGeoLastLiveJson() {
        SharedPreferences sp = prefs;
        return sp != null ? sp.getString(KEY_GEO_LAST_LIVE_JSON, "") : "";
    }

    public static void setGeoLastLiveJson(String json) {
        SharedPreferences sp = prefs;
        if (sp != null && json != null && json.length() <= 4096) {
            sp.edit().putString(KEY_GEO_LAST_LIVE_JSON, json).apply();
        }
    }

    public static String getReceiptLedgerJson() {
        SharedPreferences sp = prefs;
        String raw = sp != null ? sp.getString(KEY_RECEIPT_LEDGER_JSON, "[]") : "[]";
        return raw != null && !raw.isEmpty() ? raw : "[]";
    }

    public static void setReceiptLedgerJson(String json) {
        SharedPreferences sp = prefs;
        if (sp != null && json != null && json.length() <= 48 * 1024) {
            sp.edit().putString(KEY_RECEIPT_LEDGER_JSON, json).apply();
        }
    }

    public static Set<String> getHiddenNavTabs() {
        SharedPreferences sp = prefs;
        String def = BUILD_DEFAULTS.getOrDefault(KEY_HIDDEN_NAV_TABS, PhotosBottomNavController.TAB_ASK);
        String raw = sp != null ? sp.getString(KEY_HIDDEN_NAV_TABS, def) : def;
        Set<String> out = new HashSet<>();
        if (raw != null && !raw.trim().isEmpty()) {
            for (String p : raw.split(",")) {
                String k = p.trim().toLowerCase(java.util.Locale.ROOT);
                if (!k.isEmpty()) out.add(k);
            }
        }
        return out;
    }

    public static void setHiddenNavTabs(Set<String> tabs) {
        SharedPreferences sp = prefs;
        if (sp == null) return;
        if (tabs == null || tabs.isEmpty()) {
            sp.edit().putString(KEY_HIDDEN_NAV_TABS, "").apply();
            return;
        }
        java.util.List<String> list = new java.util.ArrayList<>();
        for (String t : tabs) {
            if (t == null) continue;
            String k = t.trim().toLowerCase(java.util.Locale.ROOT);
            if (!k.isEmpty() && !list.contains(k)) list.add(k);
        }
        sp.edit().putString(KEY_HIDDEN_NAV_TABS, String.join(",", list)).apply();
    }

    public static boolean toggleHiddenNavTab(String tabKey) {
        if (tabKey == null || tabKey.trim().isEmpty()) return false;
        String k = tabKey.trim().toLowerCase(java.util.Locale.ROOT);
        Set<String> cur = new HashSet<>(getHiddenNavTabs());
        boolean hidden;
        if (cur.contains(k)) {
            cur.remove(k);
            hidden = false;
        } else {
            cur.add(k);
            hidden = true;
        }
        setHiddenNavTabs(cur);
        return hidden;
    }

    private static int parseIntOrDefault(String raw, int fallback) {
        if (raw == null || raw.trim().isEmpty()) return fallback;
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    public static String getDeviceProfile() {
        SharedPreferences sp = prefs;
        String def = BUILD_DEFAULTS.getOrDefault(KEY_DEVICE_PROFILE, PhotosDeviceProfileEngine.PROFILE_AUTO);
        String val = sp != null ? sp.getString(KEY_DEVICE_PROFILE, def) : def;
        return PhotosDeviceProfileEngine.normalizeProfileId(val);
    }

    public static void setDeviceProfile(String profile) {
        String norm = PhotosDeviceProfileEngine.normalizeProfileId(profile);
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putString(KEY_DEVICE_PROFILE, norm).apply();
        }
        PhotosDeviceProfileEngine.invalidateCache();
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
            ed.putBoolean("feat_" + PhotosPatchFeature.AUTO_SCRUB_EXIF_ON_SHARE.id, true);
            ed.putBoolean("feat_" + PhotosPatchFeature.SANITIZE_SHARED_LINKS.id, true);
            ed.putBoolean("feat_" + PhotosPatchFeature.EXIF_PRIVACY_SCRUBBER.id, true);
            ed.putBoolean("feat_" + PhotosPatchFeature.DISABLE_GRID_VIDEO_AUTOPLAY.id, true);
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
        PhotosDeviceProfileEngine.invalidateCache();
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
        PhotosDeviceProfileEngine.invalidateCache();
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
                            else if (KEY_VIDEO_SPEED_X100.equals(k)) n = clamp(n, 50, 200);
                            else if (KEY_VIDEO_LOUDNESS_MB.equals(k)) n = clamp(n, 0, 800);
                            else if (KEY_VIEWER_ORIENTATION_LOCK.equals(k)) n = clamp(n, 0, 3);
                            else if (KEY_VIDEO_BACKUP_CAP_MB.equals(k)) n = n < 0 ? -1 : Math.min(n, 10_240);
                            else if (KEY_BACKUP_MIN_BATTERY_PCT.equals(k)) n = clamp(n, 0, 90);
                            else if (KEY_CAST_GUARD_MODE.equals(k)) n = n == 0 ? 0 : 1;
                            else if (KEY_SCREENSHOT_EXPIRE_DAYS.equals(k)) n = clamp(n, 0, 365);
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
                            } else if (KEY_ICON_PRESET.equals(k)) {
                                ed.putString(k, PhotosIconManager.normalizePresetKey(sv));
                            } else if (KEY_HIDDEN_NAV_TABS.equals(k)) {
                                ed.putString(k, sv.trim().toLowerCase(java.util.Locale.ROOT));
                            } else if (KEY_PHOTO_TAGS_JSON.equals(k)) {
                                if (sv.length() <= 32 * 1024 && sv.trim().startsWith("{")) {
                                    ed.putString(k, sv.trim());
                                }
                            } else if (KEY_GEO_PIN_LAT.equals(k) || KEY_GEO_PIN_LON.equals(k)) {
                                String trimmed = sv.trim();
                                if (trimmed.isEmpty() || trimmed.matches("[+-]?\\d{1,3}(?:\\.\\d{1,8})?")) {
                                    ed.putString(k, trimmed);
                                }
                            } else if (KEY_GEO_PIN_PLACE.equals(k)) {
                                String trimmed = sv.trim();
                                ed.putString(k, trimmed.length() > 160 ? trimmed.substring(0, 160) : trimmed);
                            } else if (KEY_RECEIPT_LEDGER_JSON.equals(k)) {
                                String trimmed = sv.trim();
                                if (trimmed.length() <= 48 * 1024 && trimmed.startsWith("[")) {
                                    ed.putString(k, trimmed);
                                }
                            } else if (KEY_DEVICE_PROFILE.equals(k)) {
                                ed.putString(k, PhotosDeviceProfileEngine.normalizeProfileId(sv));
                            } else if (PhotosTimelineFilter.KEY_MODE.equals(k)) {
                                String fm = sv.trim().toLowerCase(java.util.Locale.ROOT);
                                ed.putString(k, PhotosTimelineFilter.MODE_ALLOWLIST.equals(fm)
                                        ? PhotosTimelineFilter.MODE_ALLOWLIST
                                        : PhotosTimelineFilter.MODE_BLOCKLIST);
                            } else if (PhotosTimelineFilter.KEY_FOLDERS.equals(k)) {
                                ed.putString(k, sv.trim());
                            }
                        }
                    }
                }
            }
            ed.apply();
            PhotosDeviceProfileEngine.invalidateCache();
            return true;
        } catch (Throwable e) {
            PhotosLogger.warn("JSON import failed", e);
            return false;
        }
    }

    public static int getBackupGraceMinutes() {
        SharedPreferences sp = prefs;
        int raw = sp != null ? sp.getInt("backup_grace_minutes", 60) : 60;
        return clamp(raw, 5, 1440);
    }

    public static void setBackupGraceMinutes(int mins) {
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putInt("backup_grace_minutes", clamp(mins, 5, 1440)).apply();
    }

    public static String getQuickShareProfile() {
        SharedPreferences sp = prefs;
        String raw = sp != null ? sp.getString("quick_share_profile", "original") : "original";
        return PhotosWave26SignatureEngine.normalizeShareProfile(raw);
    }

    public static void setQuickShareProfile(String profile) {
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putString("quick_share_profile", PhotosWave26SignatureEngine.normalizeShareProfile(profile)).apply();
    }

    public static String getNasEndpointUrl() {
        SharedPreferences sp = prefs;
        return sp != null ? sp.getString("nas_endpoint_url", "") : "";
    }

    public static void setNasEndpointUrl(String url) {
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putString("nas_endpoint_url", url != null ? url.trim() : "").apply();
    }

    public static String getNasMode() {
        SharedPreferences sp = prefs;
        String m = sp != null ? sp.getString("nas_mode", "immich") : "immich";
        return "webdav".equals(m) ? "webdav" : "immich";
    }

    public static void setNasMode(String mode) {
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putString("nas_mode", "webdav".equals(mode) ? "webdav" : "immich").apply();
    }

    public static int getScreenshotExpiryDays() {
        SharedPreferences sp = prefs;
        int raw = sp != null ? sp.getInt("screenshot_expiry_days", 30) : 30;
        return clamp(raw, 1, 365);
    }

    public static void setScreenshotExpiryDays(int days) {
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putInt("screenshot_expiry_days", clamp(days, 1, 365)).apply();
    }

    public static void resetForTesting(SharedPreferences mockPrefs) {
        prefs = mockPrefs;
        APPLIED_FEATURES.clear();
        BUILD_DEFAULTS.clear();
        BUILD_METADATA_REGISTERED.set(false);
        lastProfileUndoSnapshot = null;
        PhotosDeviceProfileEngine.resetForTesting();
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
