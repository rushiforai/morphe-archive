package me.toidicakhia.extension.locket;

import android.content.Context;
import android.content.SharedPreferences;

import me.toidicakhia.extension.locket.debug.LocketLogger;

/** Persistent switches for the Locket Extra menu. */
public final class LocketSettings {

    private static final String PREFERENCES_NAME = "morphe_extra";

    public static final String KEY_UNLOCK_GOLD = "locket_extra_unlock_gold";
    public static final String KEY_UNLOCK_SOCIAL = "locket_extra_unlock_social";
    public static final String KEY_KEEP_SCREEN_AWAKE = "locket_extra_keep_screen_awake";
    public static final String KEY_DISABLE_HAPTICS = "locket_extra_disable_haptics";
    public static final String KEY_HIGH_REFRESH_RATE = "locket_extra_high_refresh_rate";
    public static final String KEY_CAMERA_BRIGHTNESS_BOOST = "locket_extra_camera_brightness_boost";
    public static final String KEY_CAMERA_GRID_OVERLAY = "locket_extra_camera_grid_overlay";
    public static final String KEY_REMOVE_SHARE_WATERMARKS = "locket_extra_remove_share_watermarks";
    public static final String KEY_FEATURE_GATES = "locket_extra_feature_gates";
    public static final String KEY_FAST_CAMERA = "locket_extra_fast_camera";
    public static final String KEY_BACK_CAMERA = "locket_extra_back_camera";
    public static final String KEY_RECORD_VIDEO = "locket_extra_record_video";
    public static final String KEY_MICROPHONE = "locket_extra_microphone";
    public static final String KEY_PHOTO_QUALITY = "locket_extra_photo_quality";
    public static final String KEY_VIDEO_BITRATE = "locket_extra_video_bitrate";
    public static final String KEY_DISABLE_TELEMETRY = "locket_extra_disable_telemetry";
    public static final String KEY_DISABLE_HISTORY_ADS = "locket_extra_disable_history_ads";
    public static final String KEY_UNSEND_MESSAGE = "locket_extra_unsend_message";
    public static final String KEY_GHOST_CHAT = "locket_extra_ghost_chat";
    public static final String KEY_GHOST_LOCKETS = "locket_extra_ghost_lockets";
    public static final String KEY_SCREENSHOT_PRIVACY = "locket_extra_screenshot_privacy";
    public static final String KEY_UNLIMITED_CAPTIONS = "locket_extra_unlimited_captions";
    public static final String KEY_USERNAME_UNDER_NAME = "locket_extra_username_under_name";
    public static final String KEY_QR_SCANNER = "locket_extra_qr_scanner";
    public static final String KEY_UPLOAD_DEBUG = "locket_extra_upload_debug";
    public static final String KEY_CUSTOM_FONT = "locket_extra_custom_font";
    public static final String KEY_DEFAULT_REACTION = "locket_extra_default_reaction";
    public static final String KEY_MIRROR_FRONT = "locket_extra_mirror_front";
    public static final String KEY_PAUSED = "locket_extra_paused";
    public static final String KEY_HIDE_FROM_RECENTS = "locket_extra_hide_from_recents";
    public static final String KEY_HIDE_UI_CLUTTER = "locket_extra_hide_ui_clutter";
    public static final String KEY_STREAK_SILENCER = "locket_extra_streak_silencer";

    public static final int MIN_PHOTO_QUALITY = 50;
    public static final int MAX_PHOTO_QUALITY = 100;
    public static final int DEFAULT_PHOTO_QUALITY = 80;

    public static final int MIN_VIDEO_BITRATE_KBPS = 600;
    public static final int MAX_VIDEO_BITRATE_KBPS = 1200;
    public static final int VIDEO_BITRATE_STEP_KBPS = 50;
    public static final int DEFAULT_VIDEO_BITRATE_KBPS = 1000;


    private static volatile Context appContext;
    private static volatile boolean goldPatchApplied;
    private static volatile boolean unlockSocialPatchApplied;
    private static volatile boolean hideFromRecentsPatchApplied;
    private static volatile boolean hideClutterPatchApplied;
    private static volatile boolean streakSilencerPatchApplied;
    private static volatile boolean fastCameraPatchApplied;
    private static volatile boolean keepScreenAwakePatchApplied;
    private static volatile boolean disableHapticsPatchApplied;
    private static volatile boolean highRefreshRatePatchApplied;
    private static volatile boolean cameraBrightnessBoostPatchApplied;
    private static volatile boolean cameraGridOverlayPatchApplied;
    private static volatile boolean removeShareWatermarksPatchApplied;
    private static volatile boolean backCameraPatchApplied;
    private static volatile boolean recordVideoPatchApplied;
    private static volatile boolean photoQualityPatchApplied;
    private static volatile boolean telemetryPatchApplied;
    private static volatile boolean historyAdsPatchApplied;
    private static volatile boolean unsendMessagePatchApplied;
    private static volatile boolean ghostChatPatchApplied;
    private static volatile boolean ghostLocketsPatchApplied;
    private static volatile boolean screenshotPrivacyPatchApplied;
    private static volatile boolean unlimitedCaptionsPatchApplied;
    private static volatile boolean usernameUnderNamePatchApplied;
    private static volatile boolean qrScannerPatchApplied;
    private static volatile boolean uploadDebugPatchApplied;
    private static volatile boolean customFontPatchApplied;
    private static volatile boolean defaultReactionPatchApplied;
    private static volatile boolean mirrorFrontPatchApplied;
    private static volatile boolean silentShutterPatchApplied;
    private static volatile boolean photoResolutionPatchApplied;
    private static volatile boolean musicCaptionPatchApplied;
    private static volatile boolean unsendAnyMessagePatchApplied;
    private static volatile boolean emailLoginPatchApplied;
    private static volatile boolean presetCaptionsPatchApplied;
    private static volatile boolean keepHolidayCaptionsPatchApplied;
    private static volatile boolean historyReactionPatchApplied;
    private static volatile boolean historyReactionPending;
    private static volatile boolean goldBadgePatchApplied;

    private LocketSettings() {
    }

    public static void init(Context context) {
        Context application = context.getApplicationContext();
        appContext = application != null ? application : context;
        LocketLogger.init(appContext);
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

    /** Called only by the Unlock Groups, Rollcall & Birthday patch. */
    public static void markUnlockSocialPatchApplied() {
        unlockSocialPatchApplied = true;
    }

    /** Whether the social-unlock hook exists in this APK. */
    public static boolean isUnlockSocialPatchApplied() {
        return unlockSocialPatchApplied;
    }

    /** Called only by the Hide Locket in recents patch. */
    public static void markHideFromRecentsPatchApplied() {
        hideFromRecentsPatchApplied = true;
    }

    /** Whether the hide-from-recents hook exists in this APK. */
    public static boolean isHideFromRecentsPatchApplied() {
        return hideFromRecentsPatchApplied;
    }

    /** Called only by the Hide UI clutter patch. */
    public static void markHideClutterPatchApplied() {
        hideClutterPatchApplied = true;
    }

    /** Whether the hide-clutter hook exists in this APK. */
    public static boolean isHideClutterPatchApplied() {
        return hideClutterPatchApplied;
    }

    /** Called only by the Streak silencer patch. */
    public static void markStreakSilencerPatchApplied() {
        streakSilencerPatchApplied = true;
    }

    /** Whether the streak-silencer hook exists in this APK. */
    public static boolean isStreakSilencerPatchApplied() {
        return streakSilencerPatchApplied;
    }

    /** Called only by the Faster camera shutter patch. */
    public static void markFastCameraPatchApplied() {
        fastCameraPatchApplied = true;
    }

    /** Whether the camera-capture hooks exist in this APK. */
    public static boolean isFastCameraPatchApplied() {
        return fastCameraPatchApplied;
    }

    /** Called only by the Keep screen awake patch. */
    public static void markKeepScreenAwakePatchApplied() {
        keepScreenAwakePatchApplied = true;
    }

    /** Whether the keep-screen-awake hook exists in this APK. */
    public static boolean isKeepScreenAwakePatchApplied() {
        return keepScreenAwakePatchApplied;
    }

    /** Called only by the Disable haptic feedback patch. */
    public static void markDisableHapticsPatchApplied() {
        disableHapticsPatchApplied = true;
    }

    /** Whether the disable-haptics hook exists in this APK. */
    public static boolean isDisableHapticsPatchApplied() {
        return disableHapticsPatchApplied;
    }

    /** Called only by the High refresh rate patch. */
    public static void markHighRefreshRatePatchApplied() {
        highRefreshRatePatchApplied = true;
    }

    /** Whether the high-refresh-rate hook exists in this APK. */
    public static boolean isHighRefreshRatePatchApplied() {
        return highRefreshRatePatchApplied;
    }

    /** Called only by the Camera brightness boost patch. */
    public static void markCameraBrightnessBoostPatchApplied() {
        cameraBrightnessBoostPatchApplied = true;
    }

    /** Whether the brightness-boost hook exists in this APK. */
    public static boolean isCameraBrightnessBoostPatchApplied() {
        return cameraBrightnessBoostPatchApplied;
    }

    /** Called only by the Camera grid overlay patch. */
    public static void markCameraGridOverlayPatchApplied() {
        cameraGridOverlayPatchApplied = true;
    }

    /** Whether the grid-overlay hook exists in this APK. */
    public static boolean isCameraGridOverlayPatchApplied() {
        return cameraGridOverlayPatchApplied;
    }

    /** Called only by the Remove share watermarks patch. */
    public static void markRemoveShareWatermarksPatchApplied() {
        removeShareWatermarksPatchApplied = true;
    }

    /** Whether the watermark getter hook exists in this APK. */
    public static boolean isRemoveShareWatermarksPatchApplied() {
        return removeShareWatermarksPatchApplied;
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

    /** Called only by the Force-silent shutter patch. */
    public static void markSilentShutterPatchApplied() {
        silentShutterPatchApplied = true;
    }

    /** Whether the silent-shutter hook exists in this APK. */
    public static boolean isSilentShutterPatchApplied() {
        return silentShutterPatchApplied;
    }

    /** Called only by the Cap camera photo resolution patch. */
    public static void markPhotoResolutionPatchApplied() {
        photoResolutionPatchApplied = true;
    }

    /** Whether the photo-resolution cap hook exists in this APK. */
    public static boolean isPhotoResolutionPatchApplied() {
        return photoResolutionPatchApplied;
    }

    /** Called only by the Music caption patch. */
    public static void markMusicCaptionPatchApplied() {
        musicCaptionPatchApplied = true;
    }

    /** Whether the Music caption patch exists in this APK. */
    public static boolean isMusicCaptionPatchApplied() {
        return musicCaptionPatchApplied;
    }

    /** Called only by the Unsend any message patch. */
    public static void markUnsendAnyMessagePatchApplied() {
        unsendAnyMessagePatchApplied = true;
    }

    /** Whether the Unsend any message patch exists in this APK. */
    public static boolean isUnsendAnyMessagePatchApplied() {
        return unsendAnyMessagePatchApplied;
    }

    /**
     * Native (2.2.0) 24-hour-window override: while the Unsend any message
     * patch is applied, eligibility is just message ownership (sender field
     * `b` equals the current uid), ignoring the timestamp window. Returns
     * null when the stock window check should run.
     */
    public static Boolean unsendAnyOwnOnly(Object message, String uid) {
        if (!unsendAnyMessagePatchApplied || message == null || uid == null) {
            return null;
        }
        try {
            Object sender = message.getClass().getDeclaredField("b").get(message);
            return Boolean.valueOf(uid.equals(sender));
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Called only by the Show email login patch. */
    public static void markEmailLoginPatchApplied() {
        emailLoginPatchApplied = true;
    }

    /** Whether the Show email login patch exists in this APK. */
    public static boolean isEmailLoginPatchApplied() {
        return emailLoginPatchApplied;
    }

    /** Called only by the Extra caption presets patch. */
    public static void markPresetCaptionsPatchApplied() {
        presetCaptionsPatchApplied = true;
    }

    /** Whether the Extra caption presets patch exists in this APK. */
    public static boolean isPresetCaptionsPatchApplied() {
        return presetCaptionsPatchApplied;
    }

    /** Called only by the Keep holiday captions patch. */
    public static void markKeepHolidayCaptionsPatchApplied() {
        keepHolidayCaptionsPatchApplied = true;
    }

    /** Whether the Keep holiday captions patch exists in this APK. */
    public static boolean isKeepHolidayCaptionsPatchApplied() {
        return keepHolidayCaptionsPatchApplied;
    }

    /** Called only by the Fix reactions in History patch. */
    public static void markHistoryReactionPatchApplied() {
        historyReactionPatchApplied = true;
    }

    /** Whether the History-reaction hook exists in this APK. */
    public static boolean isHistoryReactionPatchApplied() {
        return historyReactionPatchApplied;
    }

    /** Marks the next reactToMoment request as originating from History. */
    public static void markHistoryReactionContext() {
        if (historyReactionPatchApplied) {
            historyReactionPending = true;
        }
    }

    /** Consumes the History-origin mark for the next reactToMoment request. */
    public static boolean consumeHistoryReaction() {
        boolean pending = historyReactionPending;
        historyReactionPending = false;
        return pending;
    }

    /** Called only by the Keep Gold badge toggle state local patch. */
    public static void markGoldBadgePatchApplied() {
        goldBadgePatchApplied = true;
    }

    /** Whether the Gold badge local-state hook exists in this APK. */
    public static boolean isGoldBadgePatchApplied() {
        return goldBadgePatchApplied;
    }

    /**
     * Native (2.2.0) Gold badge state: while the local toggle is pending,
     * the server value must not overwrite it, so the badge keeps showing
     * the locally chosen state (which also works without a subscription).
     */
    public static Boolean goldBadgeServerValue(Boolean server, Boolean pending) {
        if (goldBadgePatchApplied && pending != null) {
            return pending;
        }
        return server;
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

    /** Called only by the Ghost chat patch. */
    public static void markGhostChatPatchApplied() {
        ghostChatPatchApplied = true;
    }

    /** Whether the chat ghost-mode hook exists in this APK. */
    public static boolean isGhostChatPatchApplied() {
        return ghostChatPatchApplied;
    }

    /** Called only by the Ghost Lockets patch. */
    public static void markGhostLocketsPatchApplied() {
        ghostLocketsPatchApplied = true;
    }

    /** Whether the Locket ghost-mode hook exists in this APK. */
    public static boolean isGhostLocketsPatchApplied() {
        return ghostLocketsPatchApplied;
    }

    /** Called only by the Screenshot privacy patch. */
    public static void markScreenshotPrivacyPatchApplied() {
        screenshotPrivacyPatchApplied = true;
    }

    /** Whether the screenshot-privacy hooks exist in this APK. */
    public static boolean isScreenshotPrivacyPatchApplied() {
        return screenshotPrivacyPatchApplied;
    }

    /** Called only by the Unlimited captions patch. */
    public static void markUnlimitedCaptionsPatchApplied() {
        unlimitedCaptionsPatchApplied = true;
    }

    /** Whether the unlimited-caption hook exists in this APK. */
    public static boolean isUnlimitedCaptionsPatchApplied() {
        return unlimitedCaptionsPatchApplied;
    }

    /** Called only by the Username under name patch. */
    public static void markUsernameUnderNamePatchApplied() {
        usernameUnderNamePatchApplied = true;
    }

    /** Whether the username-under-name hook exists in this APK. */
    public static boolean isUsernameUnderNamePatchApplied() {
        return usernameUnderNamePatchApplied;
    }

    /** Called only by the QR scanner patch. */
    public static void markQrScannerPatchApplied() {
        qrScannerPatchApplied = true;
    }

    /** Whether the QR scanner hook exists in this APK. */
    public static boolean isQrScannerPatchApplied() {
        return qrScannerPatchApplied;
    }

    /** Called only by the Upload debug patch. */
    public static void markUploadDebugPatchApplied() {
        uploadDebugPatchApplied = true;
    }

    /** Whether the upload-size debug hook exists in this APK. */
    public static boolean isUploadDebugPatchApplied() {
        return uploadDebugPatchApplied;
    }

    /** Called only by the Mirror front camera patch. */
    public static void markMirrorFrontPatchApplied() {
        mirrorFrontPatchApplied = true;
    }

    /** Whether the mirror hook exists in this APK. */
    public static boolean isMirrorFrontPatchApplied() {
        return mirrorFrontPatchApplied;
    }

    /** Whether the front camera preview and photo should be mirrored. */
    public static boolean isMirrorFrontEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_MIRROR_FRONT, true);
    }

    public static void setMirrorFrontEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_MIRROR_FRONT, enabled);
    }

    /** True when the front lens should be mirrored. */
    public static boolean isMirrorFrontActive() {
        return mirrorFrontPatchApplied && !isPaused() && isMirrorFrontEnabled();
    }

    /** Called only by the Default quick reaction patch. */
    public static void markDefaultReactionPatchApplied() {
        defaultReactionPatchApplied = true;
    }

    /** Whether the quick-reaction hook exists in this APK. */
    public static boolean isDefaultReactionPatchApplied() {
        return defaultReactionPatchApplied;
    }

    /** Emoji placed first in the quick-reaction row; empty keeps Locket's order. */
    public static String getDefaultReaction() {
        SharedPreferences preferences = preferences();
        return preferences == null ? "" : preferences.getString(KEY_DEFAULT_REACTION, "");
    }

    public static void setDefaultReaction(Context context, String emoji) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit().putString(KEY_DEFAULT_REACTION, emoji).apply();
        }
    }

    /** True when the quick-reaction config should use the chosen emoji. */
    public static boolean isDefaultReactionActive() {
        return defaultReactionPatchApplied && !isPaused() && !getDefaultReaction().isEmpty();
    }

    /** Called only by the Custom font patch. */
    public static void markCustomFontPatchApplied() {
        customFontPatchApplied = true;
    }

    /** Whether the font hooks exist in this APK. */
    public static boolean isCustomFontPatchApplied() {
        return customFontPatchApplied;
    }

    /** Font family chosen in Locket Extra; empty keeps Locket's own fonts. */
    public static String getCustomFont() {
        SharedPreferences preferences = preferences();
        return preferences == null ? "" : preferences.getString(KEY_CUSTOM_FONT, "");
    }

    public static void setCustomFont(Context context, String family) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit().putString(KEY_CUSTOM_FONT, family).apply();
        }
    }

    /** True when Locket's text should use the chosen system font. */
    public static boolean isCustomFontActive() {
        return customFontPatchApplied && !isPaused() && !getCustomFont().isEmpty();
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

    public static boolean isUnlockSocial() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_UNLOCK_SOCIAL, true);
    }

    public static void setUnlockSocial(Context context, boolean enabled) {
        setBoolean(context, KEY_UNLOCK_SOCIAL, enabled);
    }

    public static boolean isHideFromRecentsEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_HIDE_FROM_RECENTS, false);
    }

    public static void setHideFromRecentsEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_HIDE_FROM_RECENTS, enabled);
    }

    public static boolean isHideUiClutterEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_HIDE_UI_CLUTTER, true);
    }

    public static void setHideUiClutterEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_HIDE_UI_CLUTTER, enabled);
    }

    public static boolean isStreakSilencerEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_STREAK_SILENCER, false);
    }

    public static void setStreakSilencerEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_STREAK_SILENCER, enabled);
    }

    public static boolean isKeepScreenAwakeEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_KEEP_SCREEN_AWAKE, true);
    }

    public static void setKeepScreenAwakeEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_KEEP_SCREEN_AWAKE, enabled);
    }

    public static boolean isDisableHapticsEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_DISABLE_HAPTICS, false);
    }

    public static void setDisableHapticsEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_DISABLE_HAPTICS, enabled);
    }

    public static boolean isHighRefreshRateEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_HIGH_REFRESH_RATE, false);
    }

    public static void setHighRefreshRateEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_HIGH_REFRESH_RATE, enabled);
    }

    public static boolean isCameraBrightnessBoostEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_CAMERA_BRIGHTNESS_BOOST, false);
    }

    public static void setCameraBrightnessBoostEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_CAMERA_BRIGHTNESS_BOOST, enabled);
    }

    public static boolean isCameraGridOverlayEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_CAMERA_GRID_OVERLAY, false);
    }

    public static void setCameraGridOverlayEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_CAMERA_GRID_OVERLAY, enabled);
    }

    /**
     * Native (2.2.0) share-watermark gate: swaps the watermark bitmap for a
     * 1x1 transparent bitmap while the switch is on, so the stock
     * drawBitmap call draws nothing. Pausing Extra restores the watermark.
     */
    public static android.graphics.Bitmap applyShareWatermarkSetting(android.graphics.Bitmap bitmap) {
        if (bitmap == null
                || !removeShareWatermarksPatchApplied
                || isPaused()
                || !isRemoveShareWatermarksEnabled()) {
            return bitmap;
        }
        return android.graphics.Bitmap.createBitmap(1, 1, android.graphics.Bitmap.Config.ARGB_8888);
    }

    public static boolean isRemoveShareWatermarksEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_REMOVE_SHARE_WATERMARKS, true);
    }

    public static void setRemoveShareWatermarksEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_REMOVE_SHARE_WATERMARKS, enabled);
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

    /**
     * Front-facing flag carried by the most recent native camera state.
     * Updated on every construction, including the copies Locket makes for
     * manual flips and recovery, so the last user-selected lens is known.
     */
    private static volatile boolean latestFrontFacing;
    private static volatile boolean latestFrontFacingKnown;

    /** Records the facing carried by a native camera state construction. */
    public static void noteCameraState(boolean frontFacing) {
        latestFrontFacing = frontFacing;
        latestFrontFacingKnown = true;
    }

    /**
     * Chooses the lens a newly created camera controller starts with. The
     * first controller after launch uses the rear lens while the switch is
     * active; controllers re-created later, such as after visiting the
     * History or Chat tab, keep the facing the user last selected instead of
     * Locket's stock front camera.
     */
    public static boolean applyInitialFacing(boolean frontFacing) {
        if (!isBackCameraActive()) {
            return frontFacing;
        }
        if (latestFrontFacingKnown) {
            return latestFrontFacing;
        }
        return false;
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

    /** Video bitrate chosen in Locket Extra, in kbps. */
    public static int getVideoBitrateKbps() {
        SharedPreferences preferences = preferences();
        int bitrate = preferences == null
                ? DEFAULT_VIDEO_BITRATE_KBPS
                : preferences.getInt(KEY_VIDEO_BITRATE, DEFAULT_VIDEO_BITRATE_KBPS);
        return Math.max(MIN_VIDEO_BITRATE_KBPS, Math.min(MAX_VIDEO_BITRATE_KBPS, bitrate));
    }

    public static void setVideoBitrateKbps(Context context, int kbps) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit().putInt(
                    KEY_VIDEO_BITRATE,
                    Math.max(MIN_VIDEO_BITRATE_KBPS, Math.min(MAX_VIDEO_BITRATE_KBPS, kbps))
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

    /**
     * JPEG quality to write into the capture config: the Extra percentage when
     * the user override is active, otherwise Locket's stock value.
     */
    public static int effectiveJpegQuality(int stock) {
        if (isPhotoQualityPatchApplied() && isPhotoQualityOverridden()) {
            return getPhotoQualityPercent();
        }
        return stock;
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

    /**
     * Native (2.2.0) gate for chat message actions: the Undo Send action
     * ("unsend" id) follows the Extra switch while every other action keeps
     * its stock enabled state.
     */
    public static boolean applyUnsendGate(String actionId, boolean enabled) {
        if (!unsendMessagePatchApplied || !"unsend".equals(actionId)) {
            return enabled;
        }
        return isUnsendMessageActive();
    }

    /** Whether chat read receipts should be suppressed. */
    public static boolean isGhostChatEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_GHOST_CHAT, false);
    }

    public static void setGhostChatEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_GHOST_CHAT, enabled);
    }

    /** True when the chat-receipt hooks should stay silent. */
    public static boolean isGhostChatActive() {
        return ghostChatPatchApplied && !isPaused() && isGhostChatEnabled();
    }

    /** Whether Locket view receipts should be suppressed. */
    public static boolean isGhostLocketsEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_GHOST_LOCKETS, false);
    }

    public static void setGhostLocketsEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_GHOST_LOCKETS, enabled);
    }

    /** True when the view-receipt hook should stay silent. */
    public static boolean isGhostLocketsActive() {
        return ghostLocketsPatchApplied && !isPaused() && isGhostLocketsEnabled();
    }

    /** Whether screenshots and screen recording should be allowed everywhere. */
    public static boolean isScreenshotPrivacyEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_SCREENSHOT_PRIVACY, false);
    }

    public static void setScreenshotPrivacyEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_SCREENSHOT_PRIVACY, enabled);
    }

    /** True when the live screenshot-privacy hooks are active. */
    public static boolean isScreenshotPrivacyActive() {
        return screenshotPrivacyPatchApplied && !isPaused() && isScreenshotPrivacyEnabled();
    }

    /** Whether Moment captions use the raised length limits. */
    public static boolean isUnlimitedCaptionsEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_UNLIMITED_CAPTIONS, false);
    }

    public static void setUnlimitedCaptionsEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_UNLIMITED_CAPTIONS, enabled);
    }

    /** True when the caption limit hook should use the raised values. */
    public static boolean isUnlimitedCaptionsActive() {
        return unlimitedCaptionsPatchApplied && !isPaused() && isUnlimitedCaptionsEnabled();
    }

    /** Whether friend rows show the friend's @username under their name. */
    public static boolean isUsernameUnderNameEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_USERNAME_UNDER_NAME, false);
    }

    public static void setUsernameUnderNameEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_USERNAME_UNDER_NAME, enabled);
    }

    /** True when the username row should be added to friend lists. */
    public static boolean isUsernameUnderNameActive() {
        return usernameUnderNamePatchApplied && !isPaused() && isUsernameUnderNameEnabled();
    }

    /** Whether uploads show their file size while sending. */
    public static boolean isUploadDebugEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_UPLOAD_DEBUG, false);
    }

    public static void setUploadDebugEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_UPLOAD_DEBUG, enabled);
    }

    /** True when the upload-size debug hook is active. */
    public static boolean isUploadDebugActive() {
        return uploadDebugPatchApplied && !isPaused() && isUploadDebugEnabled();
    }

    /** Whether the in-camera QR scanner and profile QR sheet are enabled. */
    public static boolean isQrScannerEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_QR_SCANNER, false);
    }

    public static void setQrScannerEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_QR_SCANNER, enabled);
    }

    /** True when the QR scanner config should be enabled. */
    public static boolean isQrScannerActive() {
        return qrScannerPatchApplied && !isPaused() && isQrScannerEnabled();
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
