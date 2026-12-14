package me.toidicakhia.extension.locket;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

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
    public static final String KEY_QR_SCANNER = "locket_extra_qr_scanner";
    public static final String KEY_UPLOAD_DEBUG = "locket_extra_upload_debug";
    public static final String KEY_CUSTOM_FONT = "locket_extra_custom_font";
    public static final String KEY_DEFAULT_REACTION = "locket_extra_default_reaction";
    public static final String KEY_MIRROR_FRONT = "locket_extra_mirror_front";
    public static final String KEY_PAUSED = "locket_extra_paused";
    public static final String KEY_HIDE_FROM_RECENTS = "locket_extra_hide_from_recents";
    public static final String KEY_HIDE_UI_CLUTTER = "locket_extra_hide_ui_clutter";
    public static final String KEY_STREAK_SILENCER = "locket_extra_streak_silencer";
    public static final String KEY_GOLD_COLOR = "locket_extra_gold_color";
    public static final String KEY_WIDGET_REFRESH_MINUTES = "locket_extra_widget_refresh_minutes";
    public static final String KEY_VIDEO_SIZE = "locket_extra_video_size";
    public static final String KEY_MAX_VIDEO_LENGTH_SECONDS = "locket_extra_max_video_length_seconds";
    public static final String KEY_ACCOUNT_DATA_EXPORT = "locket_extra_account_data_export";
    public static final String KEY_MONTHLY_REWIND = "locket_extra_monthly_rewind";
    public static final String KEY_BYPASS_RECAPTCHA = "locket_extra_bypass_recaptcha";
    public static final String KEY_CATCH_UP_DECK = "locket_extra_catch_up_deck";
    public static final String KEY_PRIVACY_CHOICES = "locket_extra_privacy_choices";
    public static final String KEY_RAISE_FRIEND_LIMIT = "locket_extra_raise_friend_limit";
    public static final String KEY_USERNAME_SUGGESTIONS = "locket_extra_username_suggestions";
    public static final String KEY_ULTRAWIDE_CAMERA = "locket_extra_ultrawide_camera";
    public static final String KEY_YEAR_OF_HORSE_ICON = "locket_extra_year_of_horse_icon";
    public static final String KEY_UPLOAD_FAILURE_NOTIFICATIONS =
            "locket_extra_upload_failure_notifications";
    public static final String KEY_HQ_THUMBNAILS = "locket_extra_hq_thumbnails";
    public static final String KEY_HISTORY_CACHE_BOOST = "locket_extra_history_cache_boost";
    public static final String KEY_HIDE_TIPS = "locket_extra_hide_tips";
    public static final String KEY_DAILY_REMINDER_SILENCER = "locket_extra_daily_reminder_silencer";
    public static final String KEY_STORE_REVIEW_SILENCER = "locket_extra_store_review_silencer";
    public static final String KEY_FOF_SUGGESTIONS = "locket_extra_fof_suggestions";
    public static final String KEY_CUSTOM_QUICK_REACTIONS = "locket_extra_custom_quick_reactions";
    public static final String KEY_CUSTOM_QUICK_REACTIONS_ENABLED =
            "locket_extra_custom_quick_reactions_enabled";
    public static final String KEY_UNLOCK_ALL_OVERLAYS = "locket_extra_unlock_all_overlays";
    public static final String KEY_HIDE_REFERRAL_POPUPS = "locket_extra_hide_referral_popups";
    public static final String KEY_HIDE_GOLD_BUTTON = "locket_extra_hide_gold_button";
    public static final String KEY_ALL_SHARE_DESTINATIONS =
            "locket_extra_all_share_destinations";
    public static final String KEY_FRESHER_CACHE = "locket_extra_fresher_cache";
    public static final String KEY_CAMERA_ROTATION = "locket_extra_camera_rotation";
    public static final String KEY_GROUPS_HEARTBEAT = "locket_extra_groups_heartbeat";
    public static final String KEY_AUTO_SAVE_SENT = "locket_extra_auto_save_sent";
    public static final String KEY_BIOMETRIC_LOCK = "locket_extra_biometric_lock";
    public static final String KEY_BIOMETRIC_TIMEOUT = "locket_extra_biometric_timeout_sec";
    public static final String KEY_ZOOM_TAP_STOPS = "locket_extra_zoom_tap_stops";
    public static final String KEY_VOLUME_ZOOM = "locket_extra_volume_zoom";
    public static final String KEY_FLASHLIGHT = "locket_extra_flashlight";
    public static final String KEY_NOTIFICATION_SHIELD = "locket_extra_notification_shield";

    public static final int MIN_PHOTO_QUALITY = 50;
    public static final int MAX_PHOTO_QUALITY = 100;
    public static final int DEFAULT_PHOTO_QUALITY = 80;

    public static final int MIN_VIDEO_BITRATE_KBPS = 600;
    public static final int MAX_VIDEO_BITRATE_KBPS = 1200;
    public static final int VIDEO_BITRATE_STEP_KBPS = 50;
    public static final int DEFAULT_VIDEO_BITRATE_KBPS = 1000;

    /**
     * Stock Gold accent as raw ARGB. The theme initializer packs the stock
     * colour (`#FFB703`) through Compose's colour conversion before storing
     * it, and the Gold colour patch packs this value the same way.
     */
    public static final long STOCK_GOLD_ARGB = 0xFFFFB703L;
    public static final String STOCK_GOLD_COLOR = "#FFB703";

    public static final int MIN_WIDGET_REFRESH_MINUTES = 1;
    public static final int MAX_WIDGET_REFRESH_MINUTES = 60;
    public static final int DEFAULT_WIDGET_REFRESH_MINUTES = 8;

    /** Square video side 0 keeps the adaptive (Auto) sizing. */
    public static final int VIDEO_SIZE_AUTO = 0;

    /**
     * Maximum camera recording time chosen in Locket Extra, in seconds. The
     * preference key keeps its original name so existing choices survive
     * updates.
     */
    public static final int MIN_MAX_VIDEO_LENGTH_SECONDS = 1;
    public static final int MAX_MAX_VIDEO_LENGTH_SECONDS = 60;
    public static final int DEFAULT_MAX_VIDEO_LENGTH_SECONDS = 60;


    private static volatile Context appContext;
    private static volatile SharedPreferences cachedPreferences;
    private static volatile boolean goldPatchApplied;
    private static volatile boolean unlockSocialPatchApplied;
    private static volatile boolean hideFromRecentsPatchApplied;
    private static volatile boolean hideClutterPatchApplied;
    private static volatile boolean streakSilencerPatchApplied;
    private static volatile boolean accountDataExportPatchApplied;
    private static volatile boolean monthlyRewindPatchApplied;
    private static volatile boolean bypassRecaptchaPatchApplied;
    private static volatile boolean catchUpDeckPatchApplied;
    private static volatile boolean privacyChoicesPatchApplied;
    private static volatile boolean raiseFriendLimitPatchApplied;
    private static volatile boolean usernameSuggestionsPatchApplied;
    private static volatile boolean ultrawideCameraPatchApplied;
    private static volatile boolean yearOfHorseIconPatchApplied;
    private static volatile boolean uploadFailureNotificationsPatchApplied;
    private static volatile boolean hqThumbnailsPatchApplied;
    private static volatile boolean historyCacheBoostPatchApplied;
    private static volatile boolean hideTipsPatchApplied;
    private static volatile boolean dailyReminderSilencerPatchApplied;
    private static volatile boolean storeReviewSilencerPatchApplied;
    private static volatile boolean fofSuggestionsPatchApplied;
    private static volatile boolean customQuickReactionsPatchApplied;
    private static volatile boolean unlockAllOverlaysPatchApplied;
    private static volatile boolean hideReferralPopupsPatchApplied;
    private static volatile boolean hideGoldButtonPatchApplied;
    private static volatile boolean allShareDestinationsPatchApplied;
    private static volatile boolean fresherCachePatchApplied;
    private static volatile boolean cameraRotationPatchApplied;
    private static volatile boolean groupsHeartbeatPatchApplied;
    private static volatile boolean remoteConfigExplorerPatchApplied;
    private static volatile boolean autoSaveSentPatchApplied;
    private static volatile boolean biometricLockPatchApplied;
    private static volatile boolean zoomTapStopsPatchApplied;
    private static volatile boolean volumeZoomPatchApplied;
    private static volatile boolean flashlightPatchApplied;
    private static volatile boolean notificationShieldPatchApplied;
    private static volatile java.util.Map<String, String> lastSnapshot;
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
    private static volatile boolean goldColorPatchApplied;
    private static volatile boolean widgetRefreshPatchApplied;
    private static volatile boolean videoCropPatchApplied;

    private LocketSettings() {
    }

    public static void init(Context context) {
        Context application = context.getApplicationContext();
        Context resolved = application != null ? application : context;
        if (appContext != resolved) {
            appContext = resolved;
            cachedPreferences = null;
        }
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

    /** Called only by the Account data export patch. */
    public static void markAccountDataExportPatchApplied() {
        accountDataExportPatchApplied = true;
    }

    /** Whether the account-export config hook exists in this APK. */
    public static boolean isAccountDataExportPatchApplied() {
        return accountDataExportPatchApplied;
    }

    /** Called only by the Monthly Rewind 24/7 patch. */
    public static void markMonthlyRewindPatchApplied() {
        monthlyRewindPatchApplied = true;
    }

    /** Whether the monthly-rewind config hook exists in this APK. */
    public static boolean isMonthlyRewindPatchApplied() {
        return monthlyRewindPatchApplied;
    }

    /** Called only by the Bypass reCAPTCHA gates patch. */
    public static void markBypassRecaptchaPatchApplied() {
        bypassRecaptchaPatchApplied = true;
    }

    /** Whether the native reCAPTCHA config hook exists in this APK. */
    public static boolean isBypassRecaptchaPatchApplied() {
        return bypassRecaptchaPatchApplied;
    }

    /** Called only by the Unlock Catch Up deck patch. */
    public static void markCatchUpDeckPatchApplied() {
        catchUpDeckPatchApplied = true;
    }

    public static boolean isCatchUpDeckPatchApplied() {
        return catchUpDeckPatchApplied;
    }

    /** Called only by the Privacy Choices setting patch. */
    public static void markPrivacyChoicesPatchApplied() {
        privacyChoicesPatchApplied = true;
    }

    public static boolean isPrivacyChoicesPatchApplied() {
        return privacyChoicesPatchApplied;
    }

    /** Called only by the Raise friend limit patch. */
    public static void markRaiseFriendLimitPatchApplied() {
        raiseFriendLimitPatchApplied = true;
    }

    public static boolean isRaiseFriendLimitPatchApplied() {
        return raiseFriendLimitPatchApplied;
    }

    /** Called only by the Username suggestions patch. */
    public static void markUsernameSuggestionsPatchApplied() {
        usernameSuggestionsPatchApplied = true;
    }

    public static boolean isUsernameSuggestionsPatchApplied() {
        return usernameSuggestionsPatchApplied;
    }

    /** Called only by the Ultrawide camera patch. */
    public static void markUltrawideCameraPatchApplied() {
        ultrawideCameraPatchApplied = true;
    }

    public static boolean isUltrawideCameraPatchApplied() {
        return ultrawideCameraPatchApplied;
    }

    /** Called only by the Year of the Horse icon patch. */
    public static void markYearOfHorseIconPatchApplied() {
        yearOfHorseIconPatchApplied = true;
    }

    public static boolean isYearOfHorseIconPatchApplied() {
        return yearOfHorseIconPatchApplied;
    }

    /** Called only by the Upload failure notifications patch. */
    public static void markUploadFailureNotificationsPatchApplied() {
        uploadFailureNotificationsPatchApplied = true;
    }

    public static boolean isUploadFailureNotificationsPatchApplied() {
        return uploadFailureNotificationsPatchApplied;
    }

    /** Called only by the High-quality JPEG thumbnails patch. */
    public static void markHqThumbnailsPatchApplied() {
        hqThumbnailsPatchApplied = true;
    }

    public static boolean isHqThumbnailsPatchApplied() {
        return hqThumbnailsPatchApplied;
    }

    /** Called only by the Larger History cache & pages patch. */
    public static void markHistoryCacheBoostPatchApplied() {
        historyCacheBoostPatchApplied = true;
    }

    public static boolean isHistoryCacheBoostPatchApplied() {
        return historyCacheBoostPatchApplied;
    }

    /** Called only by the Hide tips & discovery popups patch. */
    public static void markHideTipsPatchApplied() {
        hideTipsPatchApplied = true;
    }

    public static boolean isHideTipsPatchApplied() {
        return hideTipsPatchApplied;
    }

    /** Called only by the Disable daily reminders patch. */
    public static void markDailyReminderSilencerPatchApplied() {
        dailyReminderSilencerPatchApplied = true;
    }

    public static boolean isDailyReminderSilencerPatchApplied() {
        return dailyReminderSilencerPatchApplied;
    }

    /** Called only by the Disable store review prompts patch. */
    public static void markStoreReviewSilencerPatchApplied() {
        storeReviewSilencerPatchApplied = true;
    }

    public static boolean isStoreReviewSilencerPatchApplied() {
        return storeReviewSilencerPatchApplied;
    }

    /** Called only by the Friends-of-friends suggestions patch. */
    public static void markFofSuggestionsPatchApplied() {
        fofSuggestionsPatchApplied = true;
    }

    public static boolean isFofSuggestionsPatchApplied() {
        return fofSuggestionsPatchApplied;
    }

    /** Called only by the Custom quick reactions patch. */
    public static void markCustomQuickReactionsPatchApplied() {
        customQuickReactionsPatchApplied = true;
    }

    public static boolean isCustomQuickReactionsPatchApplied() {
        return customQuickReactionsPatchApplied;
    }

    /** Called only by the Unlock all caption overlays patch. */
    public static void markUnlockAllOverlaysPatchApplied() {
        unlockAllOverlaysPatchApplied = true;
    }

    public static boolean isUnlockAllOverlaysPatchApplied() {
        return unlockAllOverlaysPatchApplied;
    }

    /** Called only by the Hide rewarded referral popups patch. */
    public static void markHideReferralPopupsPatchApplied() {
        hideReferralPopupsPatchApplied = true;
    }

    public static boolean isHideReferralPopupsPatchApplied() {
        return hideReferralPopupsPatchApplied;
    }

    /** Called only by the Hide Gold subscribe button patch. */
    public static void markHideGoldButtonPatchApplied() {
        hideGoldButtonPatchApplied = true;
    }

    public static boolean isHideGoldButtonPatchApplied() {
        return hideGoldButtonPatchApplied;
    }

    /** Called only by the All History share destinations patch. */
    public static void markAllShareDestinationsPatchApplied() {
        allShareDestinationsPatchApplied = true;
    }

    public static boolean isAllShareDestinationsPatchApplied() {
        return allShareDestinationsPatchApplied;
    }

    /** Called only by the Fresher friend & profile cache patch. */
    public static void markFresherCachePatchApplied() {
        fresherCachePatchApplied = true;
    }

    public static boolean isFresherCachePatchApplied() {
        return fresherCachePatchApplied;
    }

    /** Called only by the Camera orientation rotation patch. */
    public static void markCameraRotationPatchApplied() {
        cameraRotationPatchApplied = true;
    }

    public static boolean isCameraRotationPatchApplied() {
        return cameraRotationPatchApplied;
    }

    /** Called only by the Groups heartbeat (data saver) patch. */
    public static void markGroupsHeartbeatPatchApplied() {
        groupsHeartbeatPatchApplied = true;
    }

    public static boolean isGroupsHeartbeatPatchApplied() {
        return groupsHeartbeatPatchApplied;
    }

    /** Called only by the Remote Config explorer patch. */
    public static void markRemoteConfigExplorerPatchApplied() {
        remoteConfigExplorerPatchApplied = true;
    }

    public static boolean isRemoteConfigExplorerPatchApplied() {
        return remoteConfigExplorerPatchApplied;
    }

    /** Called only by the Auto-save sent moments patch. */
    public static void markAutoSaveSentPatchApplied() {
        autoSaveSentPatchApplied = true;
    }

    public static boolean isAutoSaveSentPatchApplied() {
        return autoSaveSentPatchApplied;
    }

    /** Called only by the App biometric lock patch. */
    public static void markBiometricLockPatchApplied() {
        biometricLockPatchApplied = true;
    }

    public static boolean isBiometricLockPatchApplied() {
        return biometricLockPatchApplied;
    }

    /** Called only by the Custom zoom tap stops patch. */
    public static void markZoomTapStopsPatchApplied() {
        zoomTapStopsPatchApplied = true;
    }

    public static boolean isZoomTapStopsPatchApplied() {
        return zoomTapStopsPatchApplied;
    }

    /** Called only by the Volume key zoom patch. */
    public static void markVolumeZoomPatchApplied() {
        volumeZoomPatchApplied = true;
    }

    public static boolean isVolumeZoomPatchApplied() {
        return volumeZoomPatchApplied;
    }

    /** Called only by the Flashlight toggle patch. */
    public static void markFlashlightPatchApplied() {
        flashlightPatchApplied = true;
    }

    public static boolean isFlashlightPatchApplied() {
        return flashlightPatchApplied;
    }

    /** Called only by the Notification privacy shield patch. */
    public static void markNotificationShieldPatchApplied() {
        notificationShieldPatchApplied = true;
    }

    public static boolean isNotificationShieldPatchApplied() {
        return notificationShieldPatchApplied;
    }

    /** Retains a copy of the latest feature-config snapshot for the explorer. */
    public static void captureSnapshot(java.util.Map<String, String> values) {
        if (values != null) {
            lastSnapshot = java.util.Collections.unmodifiableMap(new java.util.HashMap<>(values));
        }
    }

    public static java.util.Map<String, String> getLastSnapshot() {
        return lastSnapshot;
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
     * Native (2.2.3) 24-hour-window override: while the Unsend any message
     * patch is applied, eligibility is just message ownership (sender field
     * `b` equals the current uid), ignoring the timestamp window. Returns
     * null when the stock window check should run.
     */
    public static Boolean unsendAnyOwnOnly(Object message, String uid) {
        if (!unsendAnyMessagePatchApplied || message == null || uid == null) {
            return null;
        }
        try {
            java.lang.reflect.Field senderField = message.getClass().getDeclaredField("b");
            senderField.setAccessible(true);
            Object sender = senderField.get(message);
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
     * Native (2.2.3) Gold badge state: while the local toggle is pending,
     * the server value must not overwrite it, so the badge keeps showing
     * the locally chosen state (which also works without a subscription).
     */
    public static Boolean goldBadgeServerValue(Boolean server, Boolean pending) {
        if (goldBadgePatchApplied && pending != null) {
            return pending;
        }
        return server;
    }

    /** Called only by the Gold colour patch. */
    public static void markGoldColorPatchApplied() {
        goldColorPatchApplied = true;
    }

    /** Whether the Gold colour hook exists in this APK. */
    public static boolean isGoldColorPatchApplied() {
        return goldColorPatchApplied;
    }

    /** Gold accent colour chosen in Locket Extra; stock yellow by default. */
    public static String getGoldColor() {
        SharedPreferences preferences = preferences();
        String color = preferences == null
                ? null
                : preferences.getString(KEY_GOLD_COLOR, STOCK_GOLD_COLOR);
        return isAllowedGoldColor(color) ? color : STOCK_GOLD_COLOR;
    }

    public static void setGoldColor(Context context, String color) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit()
                    .putString(KEY_GOLD_COLOR, isAllowedGoldColor(color) ? color : STOCK_GOLD_COLOR)
                    .apply();
        }
    }

    private static boolean isAllowedGoldColor(String color) {
        if (color == null) {
            return false;
        }
        switch (color.toUpperCase(java.util.Locale.US)) {
            case "#FFB703":
            case "#FFD871":
            case "#FF2D65":
            case "#19F1FF":
            case "#88FF6A":
            case "#EAAAFF":
            case "#FFB800":
            case "#FFFFFF":
            case "#000000":
                return true;
            default:
                return false;
        }
    }

    /**
     * Raw ARGB Gold accent chosen in Locket Extra, packed into Compose's
     * colour format by the patch during theme class initialization.
     * Pausing Extra (or a missing preference store before {@link #init} has
     * run) keeps the stock colour.
     */
    public static long goldAccentArgb() {
        if (isPaused()) {
            return STOCK_GOLD_ARGB;
        }
        String color = getGoldColor();
        try {
            long rgb = Long.parseLong(color.substring(1), 16);
            return 0xFF000000L | rgb;
        } catch (RuntimeException ignored) {
            return STOCK_GOLD_ARGB;
        }
    }

    /** Called only by the Widget refresh interval patch. */
    public static void markWidgetRefreshPatchApplied() {
        widgetRefreshPatchApplied = true;
    }

    /** Whether the widget-refresh hooks exist in this APK. */
    public static boolean isWidgetRefreshPatchApplied() {
        return widgetRefreshPatchApplied;
    }

    /** Widget polling interval chosen in Locket Extra, in minutes. */
    public static int getWidgetRefreshMinutes() {
        SharedPreferences preferences = preferences();
        int minutes = preferences == null
                ? DEFAULT_WIDGET_REFRESH_MINUTES
                : preferences.getInt(KEY_WIDGET_REFRESH_MINUTES, DEFAULT_WIDGET_REFRESH_MINUTES);
        return Math.max(MIN_WIDGET_REFRESH_MINUTES,
                Math.min(MAX_WIDGET_REFRESH_MINUTES, minutes));
    }

    public static void setWidgetRefreshMinutes(Context context, int minutes) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit().putInt(
                    KEY_WIDGET_REFRESH_MINUTES,
                    Math.max(MIN_WIDGET_REFRESH_MINUTES,
                            Math.min(MAX_WIDGET_REFRESH_MINUTES, minutes))
            ).apply();
        }
    }

    /** Widget polling interval in milliseconds; stock eight minutes while paused. */
    public static long getWidgetRefreshIntervalMs() {
        if (isPaused()) {
            return DEFAULT_WIDGET_REFRESH_MINUTES * 60_000L;
        }
        return getWidgetRefreshMinutes() * 60_000L;
    }

    /** Called only by the Skip redundant video crop patch. */
    public static void markVideoCropPatchApplied() {
        videoCropPatchApplied = true;
    }

    /** Whether the video-crop hooks exist in this APK. */
    public static boolean isVideoCropPatchApplied() {
        return videoCropPatchApplied;
    }

    /** Square video side chosen in Locket Extra, or 0 for Auto. */
    public static int getVideoSizePx() {
        SharedPreferences preferences = preferences();
        int size = preferences == null
                ? VIDEO_SIZE_AUTO
                : preferences.getInt(KEY_VIDEO_SIZE, VIDEO_SIZE_AUTO);
        return isAllowedVideoSize(size) ? size : VIDEO_SIZE_AUTO;
    }

    public static void setVideoSizePx(Context context, int size) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit()
                    .putInt(KEY_VIDEO_SIZE, isAllowedVideoSize(size) ? size : VIDEO_SIZE_AUTO)
                    .apply();
        }
    }

    private static boolean isAllowedVideoSize(int size) {
        switch (size) {
            case VIDEO_SIZE_AUTO:
            case 720:
            case 576:
            case 480:
            case 368:
            case 256:
            case 176:
                return true;
            default:
                return false;
        }
    }

    /**
     * Video size for the transformer entry: the Extra choice when set,
     * otherwise the stock parameter (the caller's size on first entry, 0 on
     * coroutine resumes). Pausing Extra keeps the stock parameter.
     */
    public static int effectiveVideoSize(int stock) {
        if (isPaused()) {
            return stock;
        }
        int size = getVideoSizePx();
        return size > 0 ? size : stock;
    }

    /** Maximum recording time chosen in Locket Extra, in seconds. */
    public static int getMaxVideoLengthSeconds() {
        SharedPreferences preferences = preferences();
        int seconds = preferences == null
                ? DEFAULT_MAX_VIDEO_LENGTH_SECONDS
                : preferences.getInt(KEY_MAX_VIDEO_LENGTH_SECONDS,
                        DEFAULT_MAX_VIDEO_LENGTH_SECONDS);
        return Math.max(MIN_MAX_VIDEO_LENGTH_SECONDS,
                Math.min(MAX_MAX_VIDEO_LENGTH_SECONDS, seconds));
    }

    public static void setMaxVideoLengthSeconds(Context context, int seconds) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit().putInt(
                    KEY_MAX_VIDEO_LENGTH_SECONDS,
                    Math.max(MIN_MAX_VIDEO_LENGTH_SECONDS,
                            Math.min(MAX_MAX_VIDEO_LENGTH_SECONDS, seconds))
            ).apply();
        }
    }

    /**
     * Camera recording duration for the Record video patch: the Extra
     * maximum recording time while Extra is active, otherwise the stock
     * duration already in the register. Gallery imports are not capped by
     * this value (the Skip redundant video crop patch removes the send-time
     * length limit). Before LocketSettings is initialized the preference read
     * falls back to the 60-second default, matching the previous hardcoded
     * recording limit.
     */
    public static long effectiveRecordingDurationMs(long stockMs) {
        if (isPaused()) {
            return stockMs;
        }
        return getMaxVideoLengthSeconds() * 1000L;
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

    public static boolean isAccountDataExportEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_ACCOUNT_DATA_EXPORT, true);
    }

    public static void setAccountDataExportEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_ACCOUNT_DATA_EXPORT, enabled);
    }

    /** True when the native account-export gate should be unlocked. */
    public static boolean isAccountDataExportActive() {
        return accountDataExportPatchApplied && !isPaused() && isAccountDataExportEnabled();
    }

    public static boolean isMonthlyRewindEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_MONTHLY_REWIND, true);
    }

    public static void setMonthlyRewindEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_MONTHLY_REWIND, enabled);
    }

    /** True when the native monthly schedule should use the 24/7 window. */
    public static boolean isMonthlyRewindActive() {
        return monthlyRewindPatchApplied && !isPaused() && isMonthlyRewindEnabled();
    }

    public static boolean isBypassRecaptchaEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_BYPASS_RECAPTCHA, true);
    }

    public static void setBypassRecaptchaEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_BYPASS_RECAPTCHA, enabled);
    }

    /** True when supported native reCAPTCHA actions should be skipped. */
    public static boolean isBypassRecaptchaActive() {
        return bypassRecaptchaPatchApplied && !isPaused() && isBypassRecaptchaEnabled();
    }

    public static boolean isCatchUpDeckEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_CATCH_UP_DECK, true);
    }

    public static void setCatchUpDeckEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_CATCH_UP_DECK, enabled);
    }

    public static boolean isCatchUpDeckActive() {
        return catchUpDeckPatchApplied && !isPaused() && isCatchUpDeckEnabled();
    }

    public static boolean isPrivacyChoicesEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_PRIVACY_CHOICES, true);
    }

    public static void setPrivacyChoicesEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_PRIVACY_CHOICES, enabled);
    }

    public static boolean isPrivacyChoicesActive() {
        return privacyChoicesPatchApplied && !isPaused() && isPrivacyChoicesEnabled();
    }

    public static boolean isRaiseFriendLimitEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_RAISE_FRIEND_LIMIT, true);
    }

    public static void setRaiseFriendLimitEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_RAISE_FRIEND_LIMIT, enabled);
    }

    public static boolean isRaiseFriendLimitActive() {
        return raiseFriendLimitPatchApplied && !isPaused() && isRaiseFriendLimitEnabled();
    }

    public static boolean isUsernameSuggestionsEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_USERNAME_SUGGESTIONS, true);
    }

    public static void setUsernameSuggestionsEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_USERNAME_SUGGESTIONS, enabled);
    }

    public static boolean isUsernameSuggestionsActive() {
        return usernameSuggestionsPatchApplied && !isPaused() && isUsernameSuggestionsEnabled();
    }

    public static boolean isUltrawideCameraEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_ULTRAWIDE_CAMERA, true);
    }

    public static void setUltrawideCameraEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_ULTRAWIDE_CAMERA, enabled);
    }

    public static boolean isUltrawideCameraActive() {
        return ultrawideCameraPatchApplied && !isPaused() && isUltrawideCameraEnabled();
    }

    public static boolean isYearOfHorseIconEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_YEAR_OF_HORSE_ICON, true);
    }

    public static void setYearOfHorseIconEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_YEAR_OF_HORSE_ICON, enabled);
    }

    public static boolean isYearOfHorseIconActive() {
        return yearOfHorseIconPatchApplied && !isPaused() && isYearOfHorseIconEnabled();
    }

    public static boolean isUploadFailureNotificationsEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null
                || preferences.getBoolean(KEY_UPLOAD_FAILURE_NOTIFICATIONS, true);
    }

    public static void setUploadFailureNotificationsEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_UPLOAD_FAILURE_NOTIFICATIONS, enabled);
    }

    public static boolean isUploadFailureNotificationsActive() {
        return uploadFailureNotificationsPatchApplied
                && !isPaused() && isUploadFailureNotificationsEnabled();
    }

    public static boolean isHqThumbnailsEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_HQ_THUMBNAILS, true);
    }

    public static void setHqThumbnailsEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_HQ_THUMBNAILS, enabled);
    }

    public static boolean isHqThumbnailsActive() {
        return hqThumbnailsPatchApplied && !isPaused() && isHqThumbnailsEnabled();
    }

    public static boolean isHistoryCacheBoostEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_HISTORY_CACHE_BOOST, true);
    }

    public static void setHistoryCacheBoostEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_HISTORY_CACHE_BOOST, enabled);
    }

    public static boolean isHistoryCacheBoostActive() {
        return historyCacheBoostPatchApplied && !isPaused() && isHistoryCacheBoostEnabled();
    }

    public static boolean isHideTipsEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_HIDE_TIPS, true);
    }

    public static void setHideTipsEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_HIDE_TIPS, enabled);
    }

    public static boolean isHideTipsActive() {
        return hideTipsPatchApplied && !isPaused() && isHideTipsEnabled();
    }

    public static boolean isDailyReminderSilencerEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_DAILY_REMINDER_SILENCER, true);
    }

    public static void setDailyReminderSilencerEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_DAILY_REMINDER_SILENCER, enabled);
    }

    public static boolean isDailyReminderSilencerActive() {
        return dailyReminderSilencerPatchApplied
                && !isPaused() && isDailyReminderSilencerEnabled();
    }

    public static boolean isStoreReviewSilencerEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_STORE_REVIEW_SILENCER, true);
    }

    public static void setStoreReviewSilencerEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_STORE_REVIEW_SILENCER, enabled);
    }

    public static boolean isStoreReviewSilencerActive() {
        return storeReviewSilencerPatchApplied
                && !isPaused() && isStoreReviewSilencerEnabled();
    }

    public static boolean isFofSuggestionsEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_FOF_SUGGESTIONS, true);
    }

    public static void setFofSuggestionsEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_FOF_SUGGESTIONS, enabled);
    }

    public static boolean isFofSuggestionsActive() {
        return fofSuggestionsPatchApplied && !isPaused() && isFofSuggestionsEnabled();
    }

    public static boolean isCustomQuickReactionsEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null
                && preferences.getBoolean(KEY_CUSTOM_QUICK_REACTIONS_ENABLED, false);
    }

    public static void setCustomQuickReactionsEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_CUSTOM_QUICK_REACTIONS_ENABLED, enabled);
    }

    /** Splits the stored custom-reaction text into a deduped emoji list (max 20). */
    public static List<String> getCustomQuickReactionsList() {
        List<String> reactions = new ArrayList<>();
        SharedPreferences preferences = preferences();
        if (preferences == null) {
            return reactions;
        }
        String stored = preferences.getString(KEY_CUSTOM_QUICK_REACTIONS, "");
        if (stored == null) {
            return reactions;
        }
        for (String token : stored.split("[\\s,]+")) {
            if (token.isEmpty() || token.length() > 64 || reactions.contains(token)) {
                continue;
            }
            reactions.add(token);
            if (reactions.size() >= 20) {
                break;
            }
        }
        return reactions;
    }

    public static void setCustomQuickReactions(Context context, String text) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            List<String> reactions = new ArrayList<>();
            if (text != null) {
                for (String token : text.split("[\\s,]+")) {
                    if (!token.isEmpty() && token.length() <= 64
                            && !reactions.contains(token) && reactions.size() < 20) {
                        reactions.add(token);
                    }
                }
            }
            preferences.edit()
                    .putString(KEY_CUSTOM_QUICK_REACTIONS, String.join(" ", reactions))
                    .apply();
        }
    }

    public static boolean isCustomQuickReactionsActive() {
        return customQuickReactionsPatchApplied && !isPaused()
                && isCustomQuickReactionsEnabled() && !getCustomQuickReactionsList().isEmpty();
    }

    public static boolean isUnlockAllOverlaysEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_UNLOCK_ALL_OVERLAYS, true);
    }

    public static void setUnlockAllOverlaysEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_UNLOCK_ALL_OVERLAYS, enabled);
    }

    public static boolean isUnlockAllOverlaysActive() {
        return unlockAllOverlaysPatchApplied && !isPaused() && isUnlockAllOverlaysEnabled();
    }

    public static boolean isHideReferralPopupsEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_HIDE_REFERRAL_POPUPS, true);
    }

    public static void setHideReferralPopupsEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_HIDE_REFERRAL_POPUPS, enabled);
    }

    public static boolean isHideReferralPopupsActive() {
        return hideReferralPopupsPatchApplied && !isPaused() && isHideReferralPopupsEnabled();
    }

    public static boolean isHideGoldButtonEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_HIDE_GOLD_BUTTON, true);
    }

    public static void setHideGoldButtonEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_HIDE_GOLD_BUTTON, enabled);
    }

    public static boolean isHideGoldButtonActive() {
        return hideGoldButtonPatchApplied && !isPaused() && isHideGoldButtonEnabled();
    }

    public static boolean isAllShareDestinationsEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_ALL_SHARE_DESTINATIONS, true);
    }

    public static void setAllShareDestinationsEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_ALL_SHARE_DESTINATIONS, enabled);
    }

    public static boolean isAllShareDestinationsActive() {
        return allShareDestinationsPatchApplied && !isPaused()
                && isAllShareDestinationsEnabled();
    }

    public static boolean isFresherCacheEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_FRESHER_CACHE, true);
    }

    public static void setFresherCacheEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_FRESHER_CACHE, enabled);
    }

    public static boolean isFresherCacheActive() {
        return fresherCachePatchApplied && !isPaused() && isFresherCacheEnabled();
    }

    public static boolean isCameraRotationEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_CAMERA_ROTATION, true);
    }

    public static void setCameraRotationEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_CAMERA_ROTATION, enabled);
    }

    public static boolean isCameraRotationActive() {
        return cameraRotationPatchApplied && !isPaused() && isCameraRotationEnabled();
    }

    public static boolean isGroupsHeartbeatEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_GROUPS_HEARTBEAT, true);
    }

    public static void setGroupsHeartbeatEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_GROUPS_HEARTBEAT, enabled);
    }

    public static boolean isGroupsHeartbeatActive() {
        return groupsHeartbeatPatchApplied && !isPaused() && isGroupsHeartbeatEnabled();
    }

    public static boolean isAutoSaveSentEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_AUTO_SAVE_SENT, false);
    }

    public static void setAutoSaveSentEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_AUTO_SAVE_SENT, enabled);
    }

    public static boolean isAutoSaveSentActive() {
        return autoSaveSentPatchApplied && !isPaused() && isAutoSaveSentEnabled();
    }

    /**
     * Hook used by the Auto-save sent moments patch after a moment file
     * is written: copies main uploads into DCIM/Locket.
     */
    public static void saveSentMomentPath(java.nio.file.Path path) {
        if (path != null && isAutoSaveSentActive()) {
            me.toidicakhia.extension.locket.camera.LocketAutoSave.save(path);
        }
    }

    public static boolean isBiometricLockEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_BIOMETRIC_LOCK, false);
    }

    public static void setBiometricLockEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_BIOMETRIC_LOCK, enabled);
    }

    public static boolean isBiometricLockActive() {
        return biometricLockPatchApplied && !isPaused() && isBiometricLockEnabled();
    }

    public static int getBiometricTimeoutSec() {
        SharedPreferences preferences = preferences();
        return preferences == null ? 60 : preferences.getInt(KEY_BIOMETRIC_TIMEOUT, 60);
    }

    public static void setBiometricTimeoutSec(Context context, int seconds) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit().putInt(KEY_BIOMETRIC_TIMEOUT, seconds).apply();
        }
    }

    /** Parses a zoom-stop list: floats in [0.1, 20], deduped in order, max 8. */
    public static List<Float> parseZoomTapStops(String text) {
        List<Float> stops = new ArrayList<>();
        if (text == null) {
            return stops;
        }
        for (String token : text.split("[\\s,]+")) {
            if (token.isEmpty()) {
                continue;
            }
            try {
                float value = Float.parseFloat(token.replace("x", ""));
                if (value >= 0.1f && value <= 20f && !stops.contains(value)
                        && stops.size() < 8) {
                    stops.add(value);
                }
            } catch (NumberFormatException ignored) {
                // Skip unparsable tokens.
            }
        }
        return stops;
    }

    public static List<Float> getZoomTapStopsList() {
        SharedPreferences preferences = preferences();
        if (preferences == null) {
            return new ArrayList<>();
        }
        return parseZoomTapStops(preferences.getString(KEY_ZOOM_TAP_STOPS, ""));
    }

    public static String getZoomTapStopsText() {
        List<Float> stops = getZoomTapStopsList();
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < stops.size(); i++) {
            if (i > 0) {
                text.append(' ');
            }
            text.append(formatZoomStop(stops.get(i)));
        }
        return text.toString();
    }

    public static String formatZoomStop(float value) {
        String formatted = String.format(java.util.Locale.US, "%.1f", value);
        if (formatted.endsWith(".0")) {
            formatted = formatted.substring(0, formatted.length() - 2);
        }
        return formatted;
    }

    public static void setZoomTapStops(Context context, String text) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            List<Float> stops = parseZoomTapStops(text);
            StringBuilder stored = new StringBuilder();
            for (int i = 0; i < stops.size(); i++) {
                if (i > 0) {
                    stored.append(' ');
                }
                stored.append(formatZoomStop(stops.get(i)));
            }
            preferences.edit().putString(KEY_ZOOM_TAP_STOPS, stored.toString()).apply();
        }
    }

    public static boolean isZoomTapStopsActive() {
        return zoomTapStopsPatchApplied && !isPaused() && !getZoomTapStopsList().isEmpty();
    }

    public static boolean isVolumeZoomEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_VOLUME_ZOOM, false);
    }

    public static void setVolumeZoomEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_VOLUME_ZOOM, enabled);
    }

    public static boolean isVolumeZoomActive() {
        return volumeZoomPatchApplied && !isPaused() && isVolumeZoomEnabled();
    }

    public static boolean isFlashlightEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_FLASHLIGHT, false);
    }

    public static void setFlashlightEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_FLASHLIGHT, enabled);
    }

    public static boolean isFlashlightActive() {
        return flashlightPatchApplied && !isPaused() && isFlashlightEnabled();
    }

    public static boolean isNotificationShieldEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_NOTIFICATION_SHIELD, false);
    }

    public static void setNotificationShieldEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_NOTIFICATION_SHIELD, enabled);
    }

    public static boolean isNotificationShieldActive() {
        return notificationShieldPatchApplied && !isPaused()
                && isNotificationShieldEnabled();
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
     * Native (2.2.3) share-watermark gate: swaps the watermark bitmap for a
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
     * Native (2.2.3) gate for chat message actions: the Undo Send action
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
        return preferences != null && preferences.getBoolean(KEY_GHOST_CHAT, false);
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
        return preferences != null && preferences.getBoolean(KEY_GHOST_LOCKETS, false);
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
        return preferences == null || preferences.getBoolean(KEY_SCREENSHOT_PRIVACY, true);
    }

    public static void setScreenshotPrivacyEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_SCREENSHOT_PRIVACY, enabled);
    }

    /** True when the live screenshot-privacy hooks are active. */
    public static boolean isScreenshotPrivacyActive() {
        return screenshotPrivacyPatchApplied && !isPaused() && isScreenshotPrivacyEnabled();
    }

    /** Whether uploads show their file size while sending. */
    public static boolean isUploadDebugEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_UPLOAD_DEBUG, false);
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
        return preferences == null || preferences.getBoolean(KEY_QR_SCANNER, true);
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
        SharedPreferences preferences = cachedPreferences;
        if (preferences != null) {
            return preferences;
        }
        Context context = appContext;
        if (context == null) {
            return null;
        }
        // Cache the store: the menu reads ~150 keys per open and several
        // hooks read on camera compositions, so avoid the per-call
        // getSharedPreferences lookup on those paths.
        preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
        cachedPreferences = preferences;
        return preferences;
    }
}
