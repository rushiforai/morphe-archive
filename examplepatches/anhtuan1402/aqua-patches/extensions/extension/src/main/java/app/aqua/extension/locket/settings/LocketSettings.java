package app.aqua.extension.locket.settings;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Iterator;
import java.util.Map;

@SuppressWarnings("unused")
public final class LocketSettings {

    private static final String PREFS_NAME = "aqua_locket_prefs";

    // Preference keys
    public static final String KEY_GOLD_UNLOCK = "gold_unlock";
    public static final String KEY_GOLD_BADGE = "gold_badge";
    public static final String KEY_HIDE_GOLD_BUTTON = "hide_gold_button";
    public static final String KEY_UNLOCK_ALL_OVERLAYS = "unlock_all_overlays";
    public static final String KEY_UNLOCK_CATCH_UP = "unlock_catch_up";
    public static final String KEY_ALL_SHARE_DESTINATIONS = "all_share_destinations";
    public static final String KEY_YEAR_OF_HORSE_ICON = "year_of_horse_icon";

    public static final String KEY_DISABLE_HISTORY_ADS = "disable_history_ads";
    public static final String KEY_HIDE_UPSELL_CLUTTER = "hide_upsell_clutter";
    public static final String KEY_DISABLE_TELEMETRY = "disable_telemetry";
    public static final String KEY_DISABLE_REMINDERS = "disable_reminders";

    public static final String KEY_LONGER_VIDEO_SEC = "longer_video_sec"; // 15, 30, 60
    public static final String KEY_HIGH_QUALITY_MEDIA = "high_quality_media";
    public static final String KEY_SILENT_SHUTTER = "silent_shutter";
    public static final String KEY_DISABLE_HAPTICS = "disable_haptics";
    public static final String KEY_DEFAULT_BACK_CAMERA = "default_back_camera";
    public static final String KEY_UNMIRROR_SELFIE = "unmirror_selfie";
    public static final String KEY_NO_CROP_PHOTO = "no_crop_photo";
    public static final String KEY_ULTRAWIDE_CAMERA = "ultrawide_camera";
    public static final String KEY_BRIGHTNESS_BOOST = "brightness_boost";
    public static final String KEY_GRID_OVERLAY = "grid_overlay";
    public static final String KEY_CAMERA_TIMER = "camera_timer";
    public static final String KEY_CAMERA_TIMER_SEC = "camera_timer_sec"; // 3, 5, 10
    public static final String KEY_FILM_STYLE_ID = "film_style_id";
    public static final String KEY_CAMERA_FRAME_ID = "camera_frame_id";
    public static final String KEY_ANIMATED_FRAME_ID = "animated_frame_id";
    public static final String KEY_FRAME_SIGNATURE = "frame_signature";
    public static final String KEY_BEAUTY_PRESET = "beauty_preset";
    public static final String KEY_RECORD_MIC_AUDIO = "record_mic_audio";
    public static final String KEY_PHOTOBOOTH_COUNT = "photobooth_count"; // 0=off, 2, 3, 4, 6
    public static final String KEY_PHOTOBOOTH_LAYOUT = "photobooth_layout"; // 0=auto, 1=strip, 2=grid
    public static final String KEY_PHOTOBOOTH_FRAME_COLOR = "photobooth_frame_color"; // dark, white, gold, pastel

    public static final String KEY_SCREENSHOT_PRIVACY = "screenshot_privacy"; // FLAG_SECURE
    public static final String KEY_KEEP_DELETED_LOCKETS = "keep_deleted_lockets";
    public static final String KEY_GHOST_VIEW = "ghost_view";
    public static final String KEY_SCRUB_EXIF = "scrub_exif";
    public static final String KEY_REMOVE_SHARE_WATERMARK = "remove_share_watermark";
    public static final String KEY_BIOMETRIC_LOCK = "biometric_lock";
    public static final String KEY_CUSTOM_REACTIONS = "custom_reactions";
    public static final String KEY_CUSTOM_REACTIONS_LIST = "custom_reactions_list";

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;

    private LocketSettings() { }

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        if (app == null) app = context;
        appContext = app;
        if (prefs == null) {
            synchronized (LocketSettings.class) {
                if (prefs == null) {
                    prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                }
            }
        }
    }

    public static Context getAppContext() {
        return appContext;
    }

    private static SharedPreferences prefs() {
        return prefs;
    }

    // Patch registration flags (overwritten to return true by registerLocketSetting)
    public static boolean goldPatchRegistered() { return false; }
    public static boolean adsPatchRegistered() { return false; }
    public static boolean captionPatchRegistered() { return false; }
    public static boolean cameraPatchRegistered() { return false; }
    public static boolean privacyPatchRegistered() { return false; }
    public static boolean photoboothPatchRegistered() { return false; }

    public static boolean getBool(String key, boolean def) {
        SharedPreferences p = prefs();
        return p != null ? p.getBoolean(key, def) : def;
    }

    public static void setBool(String key, boolean val) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putBoolean(key, val).apply();
        }
    }

    public static int getInt(String key, int def) {
        SharedPreferences p = prefs();
        return p != null ? p.getInt(key, def) : def;
    }

    public static void setInt(String key, int val) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putInt(key, val).apply();
        }
    }

    public static String getString(String key, String def) {
        SharedPreferences p = prefs();
        return p != null ? p.getString(key, def) : def;
    }

    public static void setString(String key, String val) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putString(key, val).apply();
        }
    }

    // Convenience typed accessors
    public static boolean isGoldUnlocked() {
        return goldPatchRegistered() && getBool(KEY_GOLD_UNLOCK, true);
    }

    public static boolean isGoldBadgeEnabled() {
        return goldPatchRegistered() && getBool(KEY_GOLD_BADGE, true);
    }

    public static boolean isHideGoldButtonEnabled() {
        return goldPatchRegistered() && getBool(KEY_HIDE_GOLD_BUTTON, true);
    }

    public static boolean isAllOverlaysUnlocked() {
        return goldPatchRegistered() && getBool(KEY_UNLOCK_ALL_OVERLAYS, true);
    }

    public static boolean isCatchUpUnlocked() {
        return goldPatchRegistered() && getBool(KEY_UNLOCK_CATCH_UP, true);
    }

    public static boolean isAllShareDestinationsUnlocked() {
        return goldPatchRegistered() && getBool(KEY_ALL_SHARE_DESTINATIONS, true);
    }

    public static boolean isYearOfHorseIconEnabled() {
        return goldPatchRegistered() && getBool(KEY_YEAR_OF_HORSE_ICON, true);
    }

    public static boolean isHistoryAdsDisabled() {
        return adsPatchRegistered() && getBool(KEY_DISABLE_HISTORY_ADS, true);
    }

    public static boolean isHideUpsellClutterEnabled() {
        return adsPatchRegistered() && getBool(KEY_HIDE_UPSELL_CLUTTER, true);
    }

    public static boolean isTelemetryDisabled() {
        return adsPatchRegistered() && getBool(KEY_DISABLE_TELEMETRY, true);
    }

    public static boolean isRemindersDisabled() {
        return adsPatchRegistered() && getBool(KEY_DISABLE_REMINDERS, false);
    }

    public static int getLongerVideoSec() {
        if (!cameraPatchRegistered()) return 5;
        return getInt(KEY_LONGER_VIDEO_SEC, 60);
    }

    public static boolean isHighQualityMediaEnabled() {
        return cameraPatchRegistered() && getBool(KEY_HIGH_QUALITY_MEDIA, true);
    }

    public static boolean isSilentShutterEnabled() {
        return cameraPatchRegistered() && getBool(KEY_SILENT_SHUTTER, false);
    }

    public static boolean isHapticsDisabled() {
        return cameraPatchRegistered() && getBool(KEY_DISABLE_HAPTICS, false);
    }

    public static boolean isDefaultBackCameraEnabled() {
        return cameraPatchRegistered() && getBool(KEY_DEFAULT_BACK_CAMERA, false);
    }

    public static boolean isUnmirrorSelfieEnabled() {
        return cameraPatchRegistered() && getBool(KEY_UNMIRROR_SELFIE, false);
    }

    public static boolean isNoCropPhotoEnabled() {
        return cameraPatchRegistered() && getBool(KEY_NO_CROP_PHOTO, false);
    }

    public static boolean isUltrawideEnabled() {
        return cameraPatchRegistered();
    }

    public static boolean isBrightnessBoostEnabled() {
        return cameraPatchRegistered() && getBool(KEY_BRIGHTNESS_BOOST, false);
    }

    public static boolean isGridOverlayEnabled() {
        return cameraPatchRegistered() && getBool(KEY_GRID_OVERLAY, false);
    }

    public static boolean isCameraTimerEnabled() {
        return cameraPatchRegistered() && getBool(KEY_CAMERA_TIMER, true);
    }

    public static int getCameraTimerSec() {
        return getInt(KEY_CAMERA_TIMER_SEC, 0);
    }

    public static String getFilmStyleId() {
        if (!cameraPatchRegistered()) return "none";
        return getString(KEY_FILM_STYLE_ID, "none");
    }

    public static void setFilmStyleId(String id) {
        setString(KEY_FILM_STYLE_ID, id == null ? "none" : id);
    }

    public static String getCameraFrameId() {
        if (!cameraPatchRegistered()) return "none";
        return getString(KEY_CAMERA_FRAME_ID, "none");
    }

    public static void setCameraFrameId(String id) {
        setString(KEY_CAMERA_FRAME_ID, id == null ? "none" : id);
    }

    public static String getAnimatedFrameId() {
        if (!cameraPatchRegistered()) return "none";
        return getString(KEY_ANIMATED_FRAME_ID, "none");
    }

    public static void setAnimatedFrameId(String id) {
        setString(KEY_ANIMATED_FRAME_ID, id == null ? "none" : id);
    }

    public static String getFrameSignature() {
        return getString(KEY_FRAME_SIGNATURE, "");
    }

    public static void setFrameSignature(String signature) {
        setString(KEY_FRAME_SIGNATURE, signature == null ? "" : signature.trim());
    }

    public static String getBeautyPresetId() {
        if (!cameraPatchRegistered()) return "none";
        return getString(KEY_BEAUTY_PRESET, "none");
    }

    public static void setBeautyPresetId(String id) {
        setString(KEY_BEAUTY_PRESET, id == null ? "none" : id);
    }

    public static boolean isRecordMicAudioEnabled() {
        return getBool(KEY_RECORD_MIC_AUDIO, true);
    }

    public static int getPhotoboothCount() {
        if (!photoboothPatchRegistered()) return 0;
        return getInt(KEY_PHOTOBOOTH_COUNT, 0);
    }

    public static void setPhotoboothCount(int count) {
        setInt(KEY_PHOTOBOOTH_COUNT, count);
    }

    public static int getPhotoboothLayout() {
        return getInt(KEY_PHOTOBOOTH_LAYOUT, 0);
    }

    public static String getPhotoboothFrameColor() {
        return getString(KEY_PHOTOBOOTH_FRAME_COLOR, "dark");
    }

    public static boolean isScreenshotPrivacyEnabled() {
        return privacyPatchRegistered() && getBool(KEY_SCREENSHOT_PRIVACY, false);
    }

    public static boolean isKeepDeletedLocketsEnabled() {
        return privacyPatchRegistered() && getBool(KEY_KEEP_DELETED_LOCKETS, false);
    }

    public static boolean isGhostViewEnabled() {
        return privacyPatchRegistered() && getBool(KEY_GHOST_VIEW, false);
    }

    public static boolean isExifScrubEnabled() {
        return privacyPatchRegistered() && getBool(KEY_SCRUB_EXIF, false);
    }

    public static boolean isRemoveShareWatermarkEnabled() {
        return privacyPatchRegistered() && getBool(KEY_REMOVE_SHARE_WATERMARK, true);
    }

    public static boolean isBiometricLockEnabled() {
        return privacyPatchRegistered() && getBool(KEY_BIOMETRIC_LOCK, false);
    }

    public static boolean isCustomReactionsEnabled() {
        return privacyPatchRegistered() && getBool(KEY_CUSTOM_REACTIONS, false);
    }

    public static String getCustomReactionsList() {
        return getString(KEY_CUSTOM_REACTIONS_LIST, "\u2764\ufe0f,\ud83d\udd25,\ud83d\ude02,\ud83d\ude2e,\ud83e\udd7a");
    }

    public static String exportJson() {
        SharedPreferences p = prefs();
        if (p == null) return "{}";
        try {
            JSONObject obj = new JSONObject();
            for (Map.Entry<String, ?> entry : p.getAll().entrySet()) {
                obj.put(entry.getKey(), entry.getValue());
            }
            return obj.toString(2);
        } catch (Throwable t) {
            return "{}";
        }
    }

    public static boolean importJson(String raw) {
        SharedPreferences p = prefs();
        if (p == null || raw == null || raw.trim().isEmpty()) return false;
        try {
            JSONObject obj = new JSONObject(raw);
            SharedPreferences.Editor ed = p.edit().clear();
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                Object v = obj.get(k);
                if (v instanceof Boolean) {
                    ed.putBoolean(k, (Boolean) v);
                } else if (v instanceof Number) {
                    ed.putInt(k, ((Number) v).intValue());
                } else if (v instanceof String) {
                    ed.putString(k, (String) v);
                }
            }
            ed.apply();
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public static void resetAll() {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().clear().apply();
        }
    }
}
