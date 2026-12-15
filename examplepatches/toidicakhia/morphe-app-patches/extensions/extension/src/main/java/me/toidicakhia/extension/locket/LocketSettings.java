/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Handles settings for Locket.

package me.toidicakhia.extension.locket;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

import me.toidicakhia.extension.locket.debug.LocketLogger;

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
    public static final String KEY_MIC_PERMISSION_REQUESTED = "locket_extra_mic_permission_requested";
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
    public static final String KEY_VIDEO_NO_CROP = "locket_extra_video_no_crop";
    public static final String KEY_PHOTO_NO_CROP = "locket_extra_photo_no_crop";
    public static final String KEY_MOTION_PHOTO_VIDEO = "locket_extra_motion_photo_video";
    public static final String KEY_UNLOCK_ALL_GATED = "locket_extra_unlock_all_gated";
    public static final String KEY_CAMERA_FILM_STYLE = "locket_extra_camera_film_style";
    public static final String KEY_FILM_TOOLTIP_SHOWN = "locket_extra_film_tooltip_shown";
    public static final String KEY_FILM_BUTTON_ENABLED = "locket_extra_film_button_enabled";
    public static final String KEY_STREAK_SPOOF_ENABLED = "locket_extra_streak_spoof_enabled";
    public static final String KEY_STREAK_SPOOF_DAYS = "locket_extra_streak_spoof_days";
    public static final String KEY_LOCATION_SPOOF_ENABLED = "locket_extra_location_spoof_enabled";
    public static final String KEY_SPOOF_LATITUDE = "locket_extra_spoof_latitude";
    public static final String KEY_SPOOF_LONGITUDE = "locket_extra_spoof_longitude";
    public static final String KEY_TIME_SPOOF_ENABLED = "locket_extra_time_spoof_enabled";
    public static final String KEY_TIME_SPOOF_MILLIS = "locket_extra_time_spoof_millis";
    public static final String KEY_CAMERA_TIMER_ENABLED = "locket_extra_camera_timer_enabled";
    public static final String KEY_TIMER_SECONDS = "locket_extra_timer_seconds";
    public static final String KEY_HIDE_ACCOUNT_DETAILS = "locket_extra_hide_account_details";
    public static final String KEY_CONFIG_OVERRIDES = "locket_extra_config_overrides";
    public static final String KEY_CONFIG_OVERRIDES_ENABLED = "locket_extra_config_overrides_enabled";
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

    public static final long STOCK_GOLD_ARGB = 0xFFFFB703L;
    public static final String STOCK_GOLD_COLOR = "#FFB703";

    public static final int MIN_WIDGET_REFRESH_MINUTES = 1;
    public static final int MAX_WIDGET_REFRESH_MINUTES = 60;
    public static final int DEFAULT_WIDGET_REFRESH_MINUTES = 8;

    public static final int VIDEO_SIZE_AUTO = 0;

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
    private static volatile boolean compactPreviewPatchApplied;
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

    public static Context getAppContext() {
        return appContext;
    }

    public static void markGoldPatchApplied() {
        goldPatchApplied = true;
    }

    public static boolean isGoldPatchApplied() {
        return goldPatchApplied;
    }

    public static void markUnlockSocialPatchApplied() {
        unlockSocialPatchApplied = true;
    }

    public static boolean isUnlockSocialPatchApplied() {
        return unlockSocialPatchApplied;
    }

    public static void markHideFromRecentsPatchApplied() {
        hideFromRecentsPatchApplied = true;
    }

    public static boolean isHideFromRecentsPatchApplied() {
        return hideFromRecentsPatchApplied;
    }

    public static void markHideClutterPatchApplied() {
        hideClutterPatchApplied = true;
    }

    public static boolean isHideClutterPatchApplied() {
        return hideClutterPatchApplied;
    }

    public static void markStreakSilencerPatchApplied() {
        streakSilencerPatchApplied = true;
    }

    public static boolean isStreakSilencerPatchApplied() {
        return streakSilencerPatchApplied;
    }

    public static void markAccountDataExportPatchApplied() {
        accountDataExportPatchApplied = true;
    }

    public static boolean isAccountDataExportPatchApplied() {
        return accountDataExportPatchApplied;
    }

    public static void markMonthlyRewindPatchApplied() {
        monthlyRewindPatchApplied = true;
    }

    public static boolean isMonthlyRewindPatchApplied() {
        return monthlyRewindPatchApplied;
    }

    public static void markBypassRecaptchaPatchApplied() {
        bypassRecaptchaPatchApplied = true;
    }

    public static boolean isBypassRecaptchaPatchApplied() {
        return bypassRecaptchaPatchApplied;
    }

    public static void markCatchUpDeckPatchApplied() {
        catchUpDeckPatchApplied = true;
    }

    public static boolean isCatchUpDeckPatchApplied() {
        return catchUpDeckPatchApplied;
    }

    public static void markPrivacyChoicesPatchApplied() {
        privacyChoicesPatchApplied = true;
    }

    public static boolean isPrivacyChoicesPatchApplied() {
        return privacyChoicesPatchApplied;
    }

    public static void markRaiseFriendLimitPatchApplied() {
        raiseFriendLimitPatchApplied = true;
    }

    public static boolean isRaiseFriendLimitPatchApplied() {
        return raiseFriendLimitPatchApplied;
    }

    public static void markUsernameSuggestionsPatchApplied() {
        usernameSuggestionsPatchApplied = true;
    }

    public static boolean isUsernameSuggestionsPatchApplied() {
        return usernameSuggestionsPatchApplied;
    }

    public static void markUltrawideCameraPatchApplied() {
        ultrawideCameraPatchApplied = true;
    }

    public static boolean isUltrawideCameraPatchApplied() {
        return ultrawideCameraPatchApplied;
    }

    public static void markYearOfHorseIconPatchApplied() {
        yearOfHorseIconPatchApplied = true;
    }

    public static boolean isYearOfHorseIconPatchApplied() {
        return yearOfHorseIconPatchApplied;
    }

    public static void markUploadFailureNotificationsPatchApplied() {
        uploadFailureNotificationsPatchApplied = true;
    }

    public static boolean isUploadFailureNotificationsPatchApplied() {
        return uploadFailureNotificationsPatchApplied;
    }

    public static void markHqThumbnailsPatchApplied() {
        hqThumbnailsPatchApplied = true;
    }

    public static boolean isHqThumbnailsPatchApplied() {
        return hqThumbnailsPatchApplied;
    }

    public static void markHistoryCacheBoostPatchApplied() {
        historyCacheBoostPatchApplied = true;
    }

    public static boolean isHistoryCacheBoostPatchApplied() {
        return historyCacheBoostPatchApplied;
    }

    public static void markHideTipsPatchApplied() {
        hideTipsPatchApplied = true;
    }

    public static boolean isHideTipsPatchApplied() {
        return hideTipsPatchApplied;
    }

    public static void markDailyReminderSilencerPatchApplied() {
        dailyReminderSilencerPatchApplied = true;
    }

    public static boolean isDailyReminderSilencerPatchApplied() {
        return dailyReminderSilencerPatchApplied;
    }

    public static void markStoreReviewSilencerPatchApplied() {
        storeReviewSilencerPatchApplied = true;
    }

    public static boolean isStoreReviewSilencerPatchApplied() {
        return storeReviewSilencerPatchApplied;
    }

    public static void markFofSuggestionsPatchApplied() {
        fofSuggestionsPatchApplied = true;
    }

    public static boolean isFofSuggestionsPatchApplied() {
        return fofSuggestionsPatchApplied;
    }

    public static void markCustomQuickReactionsPatchApplied() {
        customQuickReactionsPatchApplied = true;
    }

    public static boolean isCustomQuickReactionsPatchApplied() {
        return customQuickReactionsPatchApplied;
    }

    public static void markUnlockAllOverlaysPatchApplied() {
        unlockAllOverlaysPatchApplied = true;
    }

    public static boolean isUnlockAllOverlaysPatchApplied() {
        return unlockAllOverlaysPatchApplied;
    }

    public static void markHideReferralPopupsPatchApplied() {
        hideReferralPopupsPatchApplied = true;
    }

    public static boolean isHideReferralPopupsPatchApplied() {
        return hideReferralPopupsPatchApplied;
    }

    public static void markHideGoldButtonPatchApplied() {
        hideGoldButtonPatchApplied = true;
    }

    public static boolean isHideGoldButtonPatchApplied() {
        return hideGoldButtonPatchApplied;
    }

    public static void markAllShareDestinationsPatchApplied() {
        allShareDestinationsPatchApplied = true;
    }

    public static boolean isAllShareDestinationsPatchApplied() {
        return allShareDestinationsPatchApplied;
    }

    public static void markFresherCachePatchApplied() {
        fresherCachePatchApplied = true;
    }

    public static boolean isFresherCachePatchApplied() {
        return fresherCachePatchApplied;
    }

    public static void markCameraRotationPatchApplied() {
        cameraRotationPatchApplied = true;
    }

    public static boolean isCameraRotationPatchApplied() {
        return cameraRotationPatchApplied;
    }

    public static void markGroupsHeartbeatPatchApplied() {
        groupsHeartbeatPatchApplied = true;
    }

    public static boolean isGroupsHeartbeatPatchApplied() {
        return groupsHeartbeatPatchApplied;
    }

    public static void markRemoteConfigExplorerPatchApplied() {
        remoteConfigExplorerPatchApplied = true;
    }

    public static boolean isRemoteConfigExplorerPatchApplied() {
        return remoteConfigExplorerPatchApplied;
    }

    public static void markAutoSaveSentPatchApplied() {
        autoSaveSentPatchApplied = true;
    }

    public static boolean isAutoSaveSentPatchApplied() {
        return autoSaveSentPatchApplied;
    }

    public static void markBiometricLockPatchApplied() {
        biometricLockPatchApplied = true;
    }

    public static boolean isBiometricLockPatchApplied() {
        return biometricLockPatchApplied;
    }

    public static void markZoomTapStopsPatchApplied() {
        zoomTapStopsPatchApplied = true;
    }

    public static boolean isZoomTapStopsPatchApplied() {
        return zoomTapStopsPatchApplied;
    }

    public static void markVolumeZoomPatchApplied() {
        volumeZoomPatchApplied = true;
    }

    public static boolean isVolumeZoomPatchApplied() {
        return volumeZoomPatchApplied;
    }

    public static void markFlashlightPatchApplied() {
        flashlightPatchApplied = true;
    }

    public static boolean isFlashlightPatchApplied() {
        return flashlightPatchApplied;
    }

    public static void markNotificationShieldPatchApplied() {
        notificationShieldPatchApplied = true;
    }

    public static boolean isNotificationShieldPatchApplied() {
        return notificationShieldPatchApplied;
    }

    public static void captureSnapshot(java.util.Map<String, String> values) {
        if (values != null) {
            lastSnapshot = java.util.Collections.unmodifiableMap(new java.util.HashMap<>(values));
        }
    }

    public static java.util.Map<String, String> getLastSnapshot() {
        return lastSnapshot;
    }

    public static void markFastCameraPatchApplied() {
        fastCameraPatchApplied = true;
    }

    public static boolean isFastCameraPatchApplied() {
        return fastCameraPatchApplied;
    }

    public static void markKeepScreenAwakePatchApplied() {
        keepScreenAwakePatchApplied = true;
    }

    public static boolean isKeepScreenAwakePatchApplied() {
        return keepScreenAwakePatchApplied;
    }

    public static void markDisableHapticsPatchApplied() {
        disableHapticsPatchApplied = true;
    }

    public static boolean isDisableHapticsPatchApplied() {
        return disableHapticsPatchApplied;
    }

    public static void markHighRefreshRatePatchApplied() {
        highRefreshRatePatchApplied = true;
    }

    public static boolean isHighRefreshRatePatchApplied() {
        return highRefreshRatePatchApplied;
    }

    public static void markCameraBrightnessBoostPatchApplied() {
        cameraBrightnessBoostPatchApplied = true;
    }

    public static boolean isCameraBrightnessBoostPatchApplied() {
        return cameraBrightnessBoostPatchApplied;
    }

    public static void markCameraGridOverlayPatchApplied() {
        cameraGridOverlayPatchApplied = true;
    }

    public static boolean isCameraGridOverlayPatchApplied() {
        return cameraGridOverlayPatchApplied;
    }

    public static void markCompactPreviewPatchApplied() {
        compactPreviewPatchApplied = true;
    }

    public static boolean isCompactPreviewPatchApplied() {
        return compactPreviewPatchApplied;
    }


    public static void markRemoveShareWatermarksPatchApplied() {
        removeShareWatermarksPatchApplied = true;
    }

    public static boolean isRemoveShareWatermarksPatchApplied() {
        return removeShareWatermarksPatchApplied;
    }

    public static void markBackCameraPatchApplied() {
        backCameraPatchApplied = true;
    }

    public static boolean isBackCameraPatchApplied() {
        return backCameraPatchApplied;
    }

    public static void markRecordVideoPatchApplied() {
        recordVideoPatchApplied = true;
    }

    public static boolean isRecordVideoPatchApplied() {
        return recordVideoPatchApplied;
    }

    public static void markPhotoQualityPatchApplied() {
        photoQualityPatchApplied = true;
    }

    public static boolean isPhotoQualityPatchApplied() {
        return photoQualityPatchApplied;
    }

    public static void markSilentShutterPatchApplied() {
        silentShutterPatchApplied = true;
    }

    public static boolean isSilentShutterPatchApplied() {
        return silentShutterPatchApplied;
    }

    public static void markPhotoResolutionPatchApplied() {
        photoResolutionPatchApplied = true;
    }

    public static boolean isPhotoResolutionPatchApplied() {
        return photoResolutionPatchApplied;
    }

    public static void markMusicCaptionPatchApplied() {
        musicCaptionPatchApplied = true;
    }

    public static boolean isMusicCaptionPatchApplied() {
        return musicCaptionPatchApplied;
    }

    public static void markUnsendAnyMessagePatchApplied() {
        unsendAnyMessagePatchApplied = true;
    }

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

    public static void markEmailLoginPatchApplied() {
        emailLoginPatchApplied = true;
    }

    public static boolean isEmailLoginPatchApplied() {
        return emailLoginPatchApplied;
    }

    public static void markPresetCaptionsPatchApplied() {
        presetCaptionsPatchApplied = true;
    }

    public static boolean isPresetCaptionsPatchApplied() {
        return presetCaptionsPatchApplied;
    }

    public static void markKeepHolidayCaptionsPatchApplied() {
        keepHolidayCaptionsPatchApplied = true;
    }

    public static boolean isKeepHolidayCaptionsPatchApplied() {
        return keepHolidayCaptionsPatchApplied;
    }

    public static void markHistoryReactionPatchApplied() {
        historyReactionPatchApplied = true;
    }

    public static void markHistoryReactionContext() {
        if (historyReactionPatchApplied) {
            historyReactionPending = true;
        }
    }

    public static boolean consumeHistoryReaction() {
        boolean pending = historyReactionPending;
        historyReactionPending = false;
        return pending;
    }

    public static void markGoldBadgePatchApplied() {
        goldBadgePatchApplied = true;
    }

    public static Boolean goldBadgeServerValue(Boolean server, Boolean pending) {
        if (goldBadgePatchApplied && pending != null) {
            return pending;
        }
        return server;
    }

    public static void markGoldColorPatchApplied() {
        goldColorPatchApplied = true;
    }

    public static boolean isGoldColorPatchApplied() {
        return goldColorPatchApplied;
    }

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

    public static void markWidgetRefreshPatchApplied() {
        widgetRefreshPatchApplied = true;
    }

    public static boolean isWidgetRefreshPatchApplied() {
        return widgetRefreshPatchApplied;
    }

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

    public static long getWidgetRefreshIntervalMs() {
        if (isPaused()) {
            return DEFAULT_WIDGET_REFRESH_MINUTES * 60_000L;
        }
        return getWidgetRefreshMinutes() * 60_000L;
    }

    public static void markVideoCropPatchApplied() {
        videoCropPatchApplied = true;
    }

    public static boolean isVideoCropPatchApplied() {
        return videoCropPatchApplied;
    }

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

    public static boolean isVideoNoCropEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_VIDEO_NO_CROP, false);
    }

    public static void setVideoNoCropEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_VIDEO_NO_CROP, enabled);
    }

    public static boolean isVideoNoCropActive() {
        return !isPaused() && isVideoNoCropEnabled();
    }

    private static volatile boolean photoNoCropPatchApplied;

    public static void markPhotoNoCropPatchApplied() {
        photoNoCropPatchApplied = true;
    }

    public static boolean isPhotoNoCropPatchApplied() {
        return photoNoCropPatchApplied;
    }

    public static boolean isPhotoNoCropEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_PHOTO_NO_CROP, false);
    }

    public static void setPhotoNoCropEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_PHOTO_NO_CROP, enabled);
    }

    public static boolean isPhotoNoCropActive() {
        return photoNoCropPatchApplied && !isPaused() && isPhotoNoCropEnabled();
    }

    private static volatile boolean motionPhotoVideoPatchApplied;

    public static void markMotionPhotoVideoPatchApplied() {
        motionPhotoVideoPatchApplied = true;
    }

    public static boolean isMotionPhotoVideoPatchApplied() {
        return motionPhotoVideoPatchApplied;
    }

    public static boolean isMotionPhotoVideoEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_MOTION_PHOTO_VIDEO, false);
    }

    public static void setMotionPhotoVideoEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_MOTION_PHOTO_VIDEO, enabled);
    }

    public static boolean isMotionPhotoVideoActive() {
        return motionPhotoVideoPatchApplied && !isPaused() && isMotionPhotoVideoEnabled();
    }

    private static volatile boolean cameraFilmStylePatchApplied;

    public static void markCameraFilmStylePatchApplied() {
        cameraFilmStylePatchApplied = true;
    }

    public static boolean isCameraFilmStylePatchApplied() {
        return cameraFilmStylePatchApplied;
    }

    public static String getCameraFilmStyle() {
        SharedPreferences preferences = preferences();
        if (preferences == null) {
            return me.toidicakhia.extension.locket.camera.LocketFilmStyle.ORIGINAL_ID;
        }
        String style = preferences.getString(KEY_CAMERA_FILM_STYLE,
                me.toidicakhia.extension.locket.camera.LocketFilmStyle.ORIGINAL_ID);
        return me.toidicakhia.extension.locket.camera.LocketFilmStyle.isValidId(style)
                ? style
                : me.toidicakhia.extension.locket.camera.LocketFilmStyle.ORIGINAL_ID;
    }

    public static void setCameraFilmStyle(Context context, String styleId) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            String valid = me.toidicakhia.extension.locket.camera.LocketFilmStyle
                    .isValidId(styleId)
                    ? styleId
                    : me.toidicakhia.extension.locket.camera.LocketFilmStyle.ORIGINAL_ID;
            preferences.edit().putString(KEY_CAMERA_FILM_STYLE, valid).apply();
        }
    }

    public static boolean isFilmTooltipShown() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_FILM_TOOLTIP_SHOWN, false);
    }

    public static void setFilmTooltipShown(Context context) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit().putBoolean(KEY_FILM_TOOLTIP_SHOWN, true).apply();
        }
    }

    public static boolean isFilmButtonEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_FILM_BUTTON_ENABLED, false);
    }

    public static void setFilmButtonEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_FILM_BUTTON_ENABLED, enabled);
    }

    public static boolean isCameraFilmStyleActive() {
        return cameraFilmStylePatchApplied && !isPaused()
                && !me.toidicakhia.extension.locket.camera.LocketFilmStyle.ORIGINAL_ID
                        .equals(getCameraFilmStyle());
    }

    private static volatile boolean streakSpoofPatchApplied;
    private static volatile boolean locationSpoofPatchApplied;
    private static volatile boolean timeSpoofPatchApplied;
    private static volatile boolean cameraTimerPatchApplied;
    private static volatile boolean hideAccountDetailsPatchApplied;

    public static void markStreakSpoofPatchApplied() {
        streakSpoofPatchApplied = true;
    }

    public static boolean isStreakSpoofPatchApplied() {
        return streakSpoofPatchApplied;
    }

    public static void markLocationSpoofPatchApplied() {
        locationSpoofPatchApplied = true;
    }

    public static boolean isLocationSpoofPatchApplied() {
        return locationSpoofPatchApplied;
    }

    public static void markTimeSpoofPatchApplied() {
        timeSpoofPatchApplied = true;
    }

    public static boolean isTimeSpoofPatchApplied() {
        return timeSpoofPatchApplied;
    }

    public static void markCameraTimerPatchApplied() {
        cameraTimerPatchApplied = true;
    }

    public static boolean isCameraTimerPatchApplied() {
        return cameraTimerPatchApplied;
    }

    public static void markHideAccountDetailsPatchApplied() {
        hideAccountDetailsPatchApplied = true;
    }

    public static boolean isHideAccountDetailsPatchApplied() {
        return hideAccountDetailsPatchApplied;
    }

    public static boolean isStreakSpoofEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_STREAK_SPOOF_ENABLED, false);
    }

    public static void setStreakSpoofEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_STREAK_SPOOF_ENABLED, enabled);
    }

    public static boolean isStreakSpoofActive() {
        return streakSpoofPatchApplied && !isPaused() && isStreakSpoofEnabled();
    }

    /** 0 = unset: show the user's real streak count. */
    public static int getStreakSpoofDays() {
        SharedPreferences preferences = preferences();
        int days = preferences == null ? 0 : preferences.getInt(KEY_STREAK_SPOOF_DAYS, 0);
        return Math.max(0, Math.min(days, 36500));
    }

    public static void setStreakSpoofDays(Context context, int days) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit()
                    .putInt(KEY_STREAK_SPOOF_DAYS, Math.max(0, Math.min(days, 36500)))
                    .apply();
        }
    }

    public static boolean isLocationSpoofEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_LOCATION_SPOOF_ENABLED, false);
    }

    public static void setLocationSpoofEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_LOCATION_SPOOF_ENABLED, enabled);
    }

    public static boolean isLocationSpoofActive() {
        return locationSpoofPatchApplied && !isPaused() && isLocationSpoofEnabled();
    }

    /** NaN = unset: use the user's real location. */
    public static double getSpoofLatitude() {
        SharedPreferences preferences = preferences();
        String value = preferences == null ? null : preferences.getString(KEY_SPOOF_LATITUDE, null);
        try {
            if (value == null || value.isEmpty()) {
                return Double.NaN;
            }
            double parsed = Double.parseDouble(value);
            return Math.max(-90.0, Math.min(90.0, parsed));
        } catch (NumberFormatException ignored) {
            return Double.NaN;
        }
    }

    /** NaN = unset: use the user's real location. */
    public static double getSpoofLongitude() {
        SharedPreferences preferences = preferences();
        String value = preferences == null ? null : preferences.getString(KEY_SPOOF_LONGITUDE, null);
        try {
            if (value == null || value.isEmpty()) {
                return Double.NaN;
            }
            double parsed = Double.parseDouble(value);
            return Math.max(-180.0, Math.min(180.0, parsed));
        } catch (NumberFormatException ignored) {
            return Double.NaN;
        }
    }

    public static boolean hasSpoofCoordinates() {
        return !Double.isNaN(getSpoofLatitude()) && !Double.isNaN(getSpoofLongitude());
    }

    public static void setSpoofCoordinates(Context context, double latitude, double longitude) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit()
                    .putString(KEY_SPOOF_LATITUDE, String.valueOf(latitude))
                    .putString(KEY_SPOOF_LONGITUDE, String.valueOf(longitude))
                    .apply();
        }
    }

    public static boolean isTimeSpoofEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_TIME_SPOOF_ENABLED, false);
    }

    public static void setTimeSpoofEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_TIME_SPOOF_ENABLED, enabled);
    }

    public static boolean isTimeSpoofActive() {
        return timeSpoofPatchApplied && !isPaused() && isTimeSpoofEnabled()
                && getTimeSpoofMillis() > 0;
    }

    public static long getTimeSpoofMillis() {
        SharedPreferences preferences = preferences();
        return preferences == null ? 0L : preferences.getLong(KEY_TIME_SPOOF_MILLIS, 0L);
    }

    public static void setTimeSpoofMillis(Context context, long millis) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit().putLong(KEY_TIME_SPOOF_MILLIS, millis).apply();
        }
    }

    public static boolean isCameraTimerEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_CAMERA_TIMER_ENABLED, false);
    }

    public static void setCameraTimerEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_CAMERA_TIMER_ENABLED, enabled);
    }

    public static boolean isCameraTimerActive() {
        return cameraTimerPatchApplied && !isPaused() && isCameraTimerEnabled();
    }

    public static int getTimerSeconds() {
        SharedPreferences preferences = preferences();
        int seconds = preferences == null ? 3 : preferences.getInt(KEY_TIMER_SECONDS, 3);
        return seconds == 5 || seconds == 10 || seconds == 3 ? seconds : 3;
    }

    public static void setTimerSeconds(Context context, int seconds) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit()
                    .putInt(KEY_TIMER_SECONDS, seconds == 5 || seconds == 10 ? seconds : 3)
                    .apply();
        }
    }

    public static boolean isHideAccountDetailsEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_HIDE_ACCOUNT_DETAILS, false);
    }

    public static void setHideAccountDetailsEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_HIDE_ACCOUNT_DETAILS, enabled);
    }

    public static boolean isHideAccountDetailsActive() {
        return hideAccountDetailsPatchApplied && !isPaused() && isHideAccountDetailsEnabled();
    }

    private static volatile boolean configEditorPatchApplied;

    public static void markConfigEditorPatchApplied() {
        configEditorPatchApplied = true;
    }

    public static boolean isConfigEditorPatchApplied() {
        return configEditorPatchApplied;
    }

    public static boolean isConfigOverridesEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_CONFIG_OVERRIDES_ENABLED, true);
    }

    public static void setConfigOverridesEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_CONFIG_OVERRIDES_ENABLED, enabled);
    }

    public static boolean isConfigOverridesActive() {
        return configEditorPatchApplied && !isPaused() && isConfigOverridesEnabled();
    }

    static java.util.Map<String, String> parseConfigOverrides(String stored) {
        java.util.LinkedHashMap<String, String> overrides = new java.util.LinkedHashMap<>();
        if (stored == null || stored.isEmpty()) {
            return overrides;
        }
        for (String line : stored.split("\n")) {
            int separator = line.indexOf('=');
            if (separator <= 0) {
                continue;
            }
            String key = line.substring(0, separator).trim();
            String value = line.substring(separator + 1);
            if (key.matches("[A-Za-z0-9_.\\-]{1,128}")) {
                overrides.put(key, value);
            }
        }
        return overrides;
    }

    static String serializeConfigOverrides(java.util.Map<String, String> overrides) {
        StringBuilder out = new StringBuilder();
        for (java.util.Map.Entry<String, String> entry : overrides.entrySet()) {
            if (out.length() > 0) {
                out.append('\n');
            }
            out.append(entry.getKey()).append('=').append(entry.getValue());
        }
        return out.toString();
    }

    public static java.util.Map<String, String> getConfigOverrides() {
        SharedPreferences preferences = preferences();
        return parseConfigOverrides(
                preferences == null ? null : preferences.getString(KEY_CONFIG_OVERRIDES, null));
    }

    public static void setConfigOverride(Context context, String key, String value) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences == null || key == null) {
            return;
        }
        java.util.Map<String, String> overrides = getConfigOverrides();
        if (value == null) {
            overrides.remove(key);
        } else {
            String trimmed = value.length() > 8192 ? value.substring(0, 8192) : value;
            overrides.put(key, trimmed.replace("\n", " "));
        }
        preferences.edit().putString(KEY_CONFIG_OVERRIDES,
                serializeConfigOverrides(overrides)).apply();
    }

    public static void clearConfigOverrides(Context context) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit().remove(KEY_CONFIG_OVERRIDES).apply();
        }
    }

    public static android.graphics.Bitmap applyCameraFilmStyle(android.graphics.Bitmap bitmap) {
        if (bitmap == null || !isCameraFilmStyleActive()) {
            return bitmap;
        }
        return me.toidicakhia.extension.locket.camera.LocketFilmStyle.apply(
                bitmap, getCameraFilmStyle());
    }

    private static volatile boolean unlockAllGatedPatchApplied;

    public static void markUnlockAllGatedPatchApplied() {
        unlockAllGatedPatchApplied = true;
    }

    public static boolean isUnlockAllGatedPatchApplied() {
        return unlockAllGatedPatchApplied;
    }

    public static boolean isUnlockAllGatedEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_UNLOCK_ALL_GATED, false);
    }

    public static void setUnlockAllGatedEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_UNLOCK_ALL_GATED, enabled);
    }

    public static boolean isUnlockAllGatedActive() {
        return unlockAllGatedPatchApplied && !isPaused() && isUnlockAllGatedEnabled();
    }

    public static int effectiveVideoSize(int stock) {
        if (isPaused()) {
            return stock;
        }
        int size = getVideoSizePx();
        return size > 0 ? size : stock;
    }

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

    public static long effectiveRecordingDurationMs(long stockMs) {
        if (isPaused()) {
            return stockMs;
        }
        return getMaxVideoLengthSeconds() * 1000L;
    }

    public static void markTelemetryPatchApplied() {
        telemetryPatchApplied = true;
    }

    public static boolean isTelemetryPatchApplied() {
        return telemetryPatchApplied;
    }

    public static void markHistoryAdsPatchApplied() {
        historyAdsPatchApplied = true;
    }

    public static boolean isHistoryAdsPatchApplied() {
        return historyAdsPatchApplied;
    }

    public static void markUnsendMessagePatchApplied() {
        unsendMessagePatchApplied = true;
    }

    public static boolean isUnsendMessagePatchApplied() {
        return unsendMessagePatchApplied;
    }

    public static void markGhostChatPatchApplied() {
        ghostChatPatchApplied = true;
    }

    public static boolean isGhostChatPatchApplied() {
        return ghostChatPatchApplied;
    }

    public static void markGhostLocketsPatchApplied() {
        ghostLocketsPatchApplied = true;
    }

    public static boolean isGhostLocketsPatchApplied() {
        return ghostLocketsPatchApplied;
    }

    public static void markScreenshotPrivacyPatchApplied() {
        screenshotPrivacyPatchApplied = true;
    }

    public static boolean isScreenshotPrivacyPatchApplied() {
        return screenshotPrivacyPatchApplied;
    }

    public static void markQrScannerPatchApplied() {
        qrScannerPatchApplied = true;
    }

    public static boolean isQrScannerPatchApplied() {
        return qrScannerPatchApplied;
    }

    public static void markUploadDebugPatchApplied() {
        uploadDebugPatchApplied = true;
    }

    public static boolean isUploadDebugPatchApplied() {
        return uploadDebugPatchApplied;
    }

    public static void markMirrorFrontPatchApplied() {
        mirrorFrontPatchApplied = true;
    }

    public static boolean isMirrorFrontPatchApplied() {
        return mirrorFrontPatchApplied;
    }

    public static boolean isMirrorFrontEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_MIRROR_FRONT, true);
    }

    public static void setMirrorFrontEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_MIRROR_FRONT, enabled);
    }

    public static boolean isMirrorFrontActive() {
        return mirrorFrontPatchApplied && !isPaused() && isMirrorFrontEnabled();
    }

    public static void markDefaultReactionPatchApplied() {
        defaultReactionPatchApplied = true;
    }

    public static boolean isDefaultReactionPatchApplied() {
        return defaultReactionPatchApplied;
    }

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

    public static void markCustomFontPatchApplied() {
    // 🐉 settings-6e6933
        customFontPatchApplied = true;
    }

    public static boolean isCustomFontPatchApplied() {
        return customFontPatchApplied;
    }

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

    public static boolean isBackCameraDefault() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_BACK_CAMERA, true);
    }

    public static void setBackCameraDefault(Context context, boolean enabled) {
        setBoolean(context, KEY_BACK_CAMERA, enabled);
    }

    public static boolean isBackCameraActive() {
        return backCameraPatchApplied && !isPaused() && isBackCameraDefault();
    }

    private static volatile boolean latestFrontFacing;
    private static volatile boolean latestFrontFacingKnown;

    public static void noteCameraState(boolean frontFacing) {
        latestFrontFacing = frontFacing;
        latestFrontFacingKnown = true;
    }

    public static boolean applyInitialFacing(boolean frontFacing) {
        if (!isBackCameraActive()) {
            return frontFacing;
        }
        if (latestFrontFacingKnown) {
            return latestFrontFacing;
        }
        return false;
    }

    public static boolean isRecordVideoEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_RECORD_VIDEO, true);
    }

    public static void setRecordVideo(Context context, boolean enabled) {
        setBoolean(context, KEY_RECORD_VIDEO, enabled);
    }

    public static boolean isRecordVideoActive() {
        return !isPaused() && isRecordVideoEnabled();
    }

    public static boolean hasRequestedMicPermission() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_MIC_PERMISSION_REQUESTED, false);
    }

    public static void markMicPermissionRequested(Context context) {
        setBoolean(context, KEY_MIC_PERMISSION_REQUESTED, true);
    }

    public static boolean isMicrophoneEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_MICROPHONE, true);
    }

    public static void setMicrophoneEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_MICROPHONE, enabled);
    }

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

    public static boolean isPhotoQualityOverridden() {
        if (isPaused()) {
            return false;
        }
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.contains(KEY_PHOTO_QUALITY);
    }

    public static double getPhotoQuality() {
        return getPhotoQualityPercent() / 100.0d;
    }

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

    public static boolean isHistoryAdsBlocked() {
        return !isPaused() && isHistoryAdsDisabled();
    }

    public static void setHistoryAdsDisabled(Context context, boolean disabled) {
        setBoolean(context, KEY_DISABLE_HISTORY_ADS, disabled);
    }

    public static boolean isUnsendMessageEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_UNSEND_MESSAGE, true);
    }

    public static void setUnsendMessageEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_UNSEND_MESSAGE, enabled);
    }

    public static boolean isUnsendMessageActive() {
        return isPaused() || isUnsendMessageEnabled();
    }

    public static boolean applyUnsendGate(String actionId, boolean enabled) {
        if (!unsendMessagePatchApplied || !"unsend".equals(actionId)) {
            return enabled;
        }
        return isUnsendMessageActive();
    }

    public static boolean isGhostChatEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_GHOST_CHAT, false);
    }

    public static void setGhostChatEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_GHOST_CHAT, enabled);
    }

    public static boolean isGhostChatActive() {
        return ghostChatPatchApplied && !isPaused() && isGhostChatEnabled();
    }

    public static boolean isGhostLocketsEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_GHOST_LOCKETS, false);
    }

    public static void setGhostLocketsEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_GHOST_LOCKETS, enabled);
    }

    public static boolean isGhostLocketsActive() {
        return ghostLocketsPatchApplied && !isPaused() && isGhostLocketsEnabled();
    }

    private static volatile boolean exifScrubberPatchApplied;

    public static void markExifScrubberPatchApplied() {
        exifScrubberPatchApplied = true;
    }

    public static boolean isExifScrubberPatchApplied() {
        return exifScrubberPatchApplied;
    }

    public static boolean isExifScrubberEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean("exif_scrubber", false);
    }

    public static void setExifScrubberEnabled(Context context, boolean enabled) {
        setBoolean(context, "exif_scrubber", enabled);
    }

    public static boolean isExifScrubberActive() {
        return exifScrubberPatchApplied && !isPaused() && isExifScrubberEnabled();
    }

    public static boolean isScreenshotPrivacyEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_SCREENSHOT_PRIVACY, true);
    }

    public static void setScreenshotPrivacyEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_SCREENSHOT_PRIVACY, enabled);
    }

    public static boolean isScreenshotPrivacyActive() {
        return screenshotPrivacyPatchApplied && !isPaused() && isScreenshotPrivacyEnabled();
    }

    public static boolean isUploadDebugEnabled() {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_UPLOAD_DEBUG, false);
    }

    public static void setUploadDebugEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_UPLOAD_DEBUG, enabled);
    }

    public static boolean isUploadDebugActive() {
        return uploadDebugPatchApplied && !isPaused() && isUploadDebugEnabled();
    }

    public static boolean isQrScannerEnabled() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(KEY_QR_SCANNER, true);
    }

    public static void setQrScannerEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_QR_SCANNER, enabled);
    }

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

        preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
        cachedPreferences = preferences;
        return preferences;
    }
}
