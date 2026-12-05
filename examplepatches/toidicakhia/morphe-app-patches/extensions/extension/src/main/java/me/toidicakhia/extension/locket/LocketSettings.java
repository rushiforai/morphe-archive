package me.toidicakhia.extension.locket;

import android.content.Context;
import android.content.SharedPreferences;

/** Persistent switches for the Locket Extra menu. */
public final class LocketSettings {

    private static final String PREFERENCES_NAME = "morphe_extra";

    public static final String KEY_UNLOCK_GOLD = "locket_extra_unlock_gold";
    public static final String KEY_FEATURE_GATES = "locket_extra_feature_gates";
    public static final String KEY_FAST_CAMERA = "locket_extra_fast_camera";
    public static final String KEY_BACK_CAMERA = "locket_extra_back_camera";
    public static final String KEY_RECORD_VIDEO = "locket_extra_record_video";
    public static final String KEY_MICROPHONE = "locket_extra_microphone";
    public static final String KEY_PHOTO_QUALITY = "locket_extra_photo_quality";
    public static final String KEY_DISABLE_TELEMETRY = "locket_extra_disable_telemetry";
    public static final String KEY_DISABLE_HISTORY_ADS = "locket_extra_disable_history_ads";
    public static final String KEY_UNSEND_MESSAGE = "locket_extra_unsend_message";
    public static final String KEY_PAUSED = "locket_extra_paused";

    public static final int MIN_PHOTO_QUALITY = 50;
    public static final int MAX_PHOTO_QUALITY = 100;
    public static final int DEFAULT_PHOTO_QUALITY = 80;

    private static volatile Context appContext;
    private static volatile boolean goldPatchApplied;
    private static volatile boolean fastCameraPatchApplied;
    private static volatile boolean backCameraPatchApplied;
    private static volatile boolean recordVideoPatchApplied;
    private static volatile boolean photoQualityPatchApplied;
    private static volatile boolean telemetryPatchApplied;
    private static volatile boolean historyAdsPatchApplied;
    private static volatile boolean unsendMessagePatchApplied;

    private LocketSettings() {
    }

    public static void init(Context context) {
        Context application = context.getApplicationContext();
        appContext = application != null ? application : context;
    }

    /** Application context used by extension hooks that have no activity. */
    public static Context getAppContext() {
        return appContext;
    }

    /** Called only by the Unlock Locket Gold patch. */
    public static void markGoldPatchApplied() {
        goldPatchApplied = true;
    }

    /** Whether the Gold hooks exist in this APK. */
    public static boolean isGoldPatchApplied() {
        return goldPatchApplied;
    }

    /** Called only by the Faster camera shutter patch. */
    public static void markFastCameraPatchApplied() {
        fastCameraPatchApplied = true;
    }

    /** Whether the camera-capture hooks exist in this APK. */
    public static boolean isFastCameraPatchApplied() {
        return fastCameraPatchApplied;
    }

    /** Called only by the Default to back camera patch. */
    public static void markBackCameraPatchApplied() {
        backCameraPatchApplied = true;
    }

    /** Whether the initial-camera-facing hooks exist in this APK. */
    public static boolean isBackCameraPatchApplied() {
        return backCameraPatchApplied;
    }

    /** Called only by the Record video patch. */
    public static void markRecordVideoPatchApplied() {
        recordVideoPatchApplied = true;
    }

    /** Whether the video-recording hooks exist in this APK. */
    public static boolean isRecordVideoPatchApplied() {
        return recordVideoPatchApplied;
    }

    /** Called only by the Faster photo fallback patch. */
    public static void markPhotoQualityPatchApplied() {
        photoQualityPatchApplied = true;
    }

    /** Whether the photo-quality hook exists in this APK. */
    public static boolean isPhotoQualityPatchApplied() {
        return photoQualityPatchApplied;
    }

    /** Called only by the Disable all telemetry patch. */
    public static void markTelemetryPatchApplied() {
        telemetryPatchApplied = true;
    }

    /** Whether the telemetry hooks exist in this APK. */
    public static boolean isTelemetryPatchApplied() {
        return telemetryPatchApplied;
    }

    /** Called only by the Disable History ads patch. */
    public static void markHistoryAdsPatchApplied() {
        historyAdsPatchApplied = true;
    }

    /** Whether the History-ad hooks exist in this APK. */
    public static boolean isHistoryAdsPatchApplied() {
        return historyAdsPatchApplied;
    }

    /** Called only by the Enable unsend message patch. */
    public static void markUnsendMessagePatchApplied() {
        unsendMessagePatchApplied = true;
    }

    /** Whether the unsend-message hook exists in this APK. */
    public static boolean isUnsendMessagePatchApplied() {
        return unsendMessagePatchApplied;
    }

    public static boolean isPaused(Context context) {
        init(context);
        return isPaused();
    }

    public static boolean isPaused() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_PAUSED, false);
    }

    public static boolean isUnlockGold() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_UNLOCK_GOLD, true);
    }

    public static void setUnlockGold(Context context, boolean enabled) {
        setBoolean(context, KEY_UNLOCK_GOLD, enabled);
    }

    public static boolean isForceFeatureGates() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_FEATURE_GATES, true);
    }

    public static void setForceFeatureGates(Context context, boolean enabled) {
        setBoolean(context, KEY_FEATURE_GATES, enabled);
    }

    public static boolean isFastCamera() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_FAST_CAMERA, true);
    }

    public static void setFastCamera(Context context, boolean enabled) {
        setBoolean(context, KEY_FAST_CAMERA, enabled);
    }

    /** Whether the camera screen should start with the rear lens. */
    public static boolean isBackCameraDefault() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_BACK_CAMERA, true);
    }

    public static void setBackCameraDefault(Context context, boolean enabled) {
        setBoolean(context, KEY_BACK_CAMERA, enabled);
    }

    /** True when the back-camera default should be applied at launch. */
    public static boolean isBackCameraActive() {
        return backCameraPatchApplied && !isPaused() && isBackCameraDefault();
    }

    private static volatile boolean defaultCameraHandled;
    private static volatile boolean defaultCameraMatched;

    /**
     * Applies the lens selected by the Extra switch to the first camera request
     * after launch. Home normally reads the same value from the config
     * constant; this is the fallback when that lookup was unavailable. While
     * the request does not match the switch, keep returning the configured
     * lens so re-renders cannot flip the camera back. Once Locket asks for the
     * configured lens, later flips are left untouched.
     */
    public static Object applyDefaultCameraPosition(Object position) {
        if (position == null || defaultCameraHandled || !backCameraPatchApplied) {
            return position;
        }
        String desired = isBackCameraActive() ? "BACK" : "FRONT";
        if (desired.equals(String.valueOf(position))) {
            defaultCameraMatched = true;
            return position;
        }
        defaultCameraMatched = false;
        try {
            Class<?> type = position.getClass();
            @SuppressWarnings({"rawtypes", "unchecked"})
            Object configured = Enum.valueOf((Class) type, desired);
            return configured;
        } catch (RuntimeException ignored) {
            return position;
        }
    }

    /** Marks the default camera as applied after the configured lens was selected. */
    public static void noteCameraSelected(Object device) {
        if (device != null && backCameraPatchApplied && defaultCameraMatched) {
            defaultCameraHandled = true;
        }
    }

    /** Whether Locket may show and record videos. Enabled by default. */
    public static boolean isRecordVideoEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_RECORD_VIDEO, true);
    }

    public static void setRecordVideo(Context context, boolean enabled) {
        setBoolean(context, KEY_RECORD_VIDEO, enabled);
    }

    /** True when the video hooks should force the video modes on. */
    public static boolean isRecordVideoActive() {
        return !isPaused() && isRecordVideoEnabled();
    }

    /** Whether the next video recording should include audio. */
    public static boolean isMicrophoneEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_MICROPHONE, true);
    }

    public static void setMicrophoneEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_MICROPHONE, enabled);
    }

    /** JPEG quality percentage chosen in Locket Extra. */
    public static int getPhotoQualityPercent() {
        SharedPreferences preferences = preferences();
        int quality = preferences == null
                ? DEFAULT_PHOTO_QUALITY
                : preferences.getInt(KEY_PHOTO_QUALITY, DEFAULT_PHOTO_QUALITY);
        return Math.max(MIN_PHOTO_QUALITY, Math.min(MAX_PHOTO_QUALITY, quality));
    }

    public static void setPhotoQualityPercent(Context context, int percent) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit().putInt(
                    KEY_PHOTO_QUALITY,
                    Math.max(MIN_PHOTO_QUALITY, Math.min(MAX_PHOTO_QUALITY, percent))
            ).apply();
        }
    }

    /** Whether the user has set a quality and Extra is not paused. */
    public static boolean isPhotoQualityOverridden() {
        if (isPaused()) {
            return false;
        }
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.contains(KEY_PHOTO_QUALITY);
    }

    /** Quality passed to CameraX when the user override is active. */
    public static double getPhotoQuality() {
        return getPhotoQualityPercent() / 100.0d;
    }

    public static boolean isTelemetryDisabled(Context context) {
        init(context);
        return isTelemetryDisabled();
    }

    public static boolean isTelemetryDisabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_DISABLE_TELEMETRY, true);
    }

    /** True when the telemetry hooks should block their SDK. Pausing Extra restores stock behaviour. */
    public static boolean isTelemetryBlocked() {
        return !isPaused() && isTelemetryDisabled();
    }

    public static void setTelemetryDisabled(Context context, boolean disabled) {
        setBoolean(context, KEY_DISABLE_TELEMETRY, disabled);
    }

    public static boolean isHistoryAdsDisabled(Context context) {
        init(context);
        return isHistoryAdsDisabled();
    }

    public static boolean isHistoryAdsDisabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_DISABLE_HISTORY_ADS, true);
    }

    /** True when the History-ad hook should block in-feed ads. Pausing Extra restores stock. */
    public static boolean isHistoryAdsBlocked() {
        return !isPaused() && isHistoryAdsDisabled();
    }

    public static void setHistoryAdsDisabled(Context context, boolean disabled) {
        setBoolean(context, KEY_DISABLE_HISTORY_ADS, disabled);
    }

    /** Whether Locket may show Undo Send for chat messages. Enabled by default. */
    public static boolean isUnsendMessageEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_UNSEND_MESSAGE, true);
    }

    public static void setUnsendMessageEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_UNSEND_MESSAGE, enabled);
    }

    /**
     * True when the unsend hook should keep Undo Send visible. Unsending is a
     * stock feature that defaults to on, so pausing Extra must not hide it.
     */
    public static boolean isUnsendMessageActive() {
        return isPaused() || isUnsendMessageEnabled();
    }

    public static void setPaused(Context context, boolean paused) {
        setBoolean(context, KEY_PAUSED, paused);
    }

    private static void setBoolean(Context context, String key, boolean value) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit().putBoolean(key, value).apply();
        }
    }

    /**
     * Blocks until pending switch writes reach disk. The setters use apply(),
     * and the process exits right after a restart, so the writes must be
     * committed first.
     */
    public static boolean flush(Context context) {
        init(context);
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.edit().commit();
    }

    public static void resetToDefaults(Context context) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit().clear().apply();
        }
    }

    private static SharedPreferences preferences() {
        Context context = appContext;
        return context == null
                ? null
                : context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }
}
