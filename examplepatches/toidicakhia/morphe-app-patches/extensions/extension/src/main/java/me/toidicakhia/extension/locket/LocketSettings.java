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
import android.graphics.Bitmap;

import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import me.toidicakhia.extension.locket.camera.LocketAutoSave;
import me.toidicakhia.extension.locket.camera.LocketFilmStyle;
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
    public static final String KEY_WIDGET_HIDE_CAPTIONS = "locket_extra_widget_hide_captions";
    public static final String KEY_WIDGET_HIDE_SENDER_AVATAR =
            "locket_extra_widget_hide_sender_avatar";
    public static final String KEY_WIDGET_HIDE_BADGES = "locket_extra_widget_hide_badges";
    public static final String KEY_WIDGET_HIDE_FRAME = "locket_extra_widget_hide_frame";
    public static final String KEY_WIDGET_PRIVACY_BLUR = "locket_extra_widget_privacy_blur";
    public static final String KEY_WIDGET_BLUR_STRENGTH = "locket_extra_widget_blur_strength";
    public static final String KEY_FULL_RES_AVATAR = "locket_extra_full_res_avatar";
    public static final String KEY_MOMENT_DRAFTS = "locket_extra_moment_drafts";
    public static final String KEY_MOMENT_DRAFTS_SHOW_PILL =
            "locket_extra_moment_drafts_show_pill";
    public static final String KEY_CUSTOM_CAPTIONS_STUDIO =
            "locket_extra_custom_captions_studio";
    public static final String KEY_CUSTOM_CAPTIONS_SPEC = "locket_extra_custom_captions_spec";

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

    public static final int MIN_WIDGET_BLUR_STRENGTH = 20;
    public static final int MAX_WIDGET_BLUR_STRENGTH = 100;
    public static final int DEFAULT_WIDGET_BLUR_STRENGTH = 70;

    public static final int VIDEO_SIZE_AUTO = 0;

    public static final int MIN_MAX_VIDEO_LENGTH_SECONDS = 1;
    public static final int MAX_MAX_VIDEO_LENGTH_SECONDS = 60;
    public static final int DEFAULT_MAX_VIDEO_LENGTH_SECONDS = 60;

    private static volatile Context appContext;
    private static volatile SharedPreferences cachedPreferences;
    private static volatile Map<String, String> lastSnapshot;
    static volatile Boolean pausedOverrideForTest;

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
    private static final AtomicBoolean historyReactionPending = new AtomicBoolean(false);
    private static volatile boolean goldBadgePatchApplied;
    private static volatile boolean goldColorPatchApplied;
    private static volatile boolean widgetRefreshPatchApplied;
    private static volatile boolean customWidgetPatchApplied;
    private static volatile boolean fullResAvatarPatchApplied;
    private static volatile boolean momentDraftsPatchApplied;
    private static volatile boolean customCaptionsStudioPatchApplied;
    private static volatile boolean videoCropPatchApplied;
    private static volatile boolean photoNoCropPatchApplied;
    private static volatile boolean motionPhotoVideoPatchApplied;
    private static volatile boolean cameraFilmStylePatchApplied;
    private static volatile boolean streakSpoofPatchApplied;
    private static volatile boolean locationSpoofPatchApplied;
    private static volatile boolean timeSpoofPatchApplied;
    private static volatile boolean cameraTimerPatchApplied;
    private static volatile boolean hideAccountDetailsPatchApplied;
    private static volatile boolean configEditorPatchApplied;
    private static volatile boolean unlockAllGatedPatchApplied;
    private static volatile boolean exifScrubberPatchApplied;

    private static volatile boolean latestFrontFacing;
    private static volatile boolean latestFrontFacingKnown;

    private LocketSettings() {
    }

    public static void init(Context context) {
        if (context == null) {
            return;
        }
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

    // ------------------------------------------------------------------
    // Patch-applied flags
    // ------------------------------------------------------------------

    public static void markGoldPatchApplied() { goldPatchApplied = true; }
    public static boolean isGoldPatchApplied() { return goldPatchApplied; }

    public static void markUnlockSocialPatchApplied() { unlockSocialPatchApplied = true; }
    public static boolean isUnlockSocialPatchApplied() { return unlockSocialPatchApplied; }

    public static void markHideFromRecentsPatchApplied() { hideFromRecentsPatchApplied = true; }
    public static boolean isHideFromRecentsPatchApplied() { return hideFromRecentsPatchApplied; }

    public static void markHideClutterPatchApplied() { hideClutterPatchApplied = true; }
    public static boolean isHideClutterPatchApplied() { return hideClutterPatchApplied; }

    public static void markStreakSilencerPatchApplied() { streakSilencerPatchApplied = true; }
    public static boolean isStreakSilencerPatchApplied() { return streakSilencerPatchApplied; }

    public static void markAccountDataExportPatchApplied() { accountDataExportPatchApplied = true; }
    public static boolean isAccountDataExportPatchApplied() { return accountDataExportPatchApplied; }

    public static void markMonthlyRewindPatchApplied() { monthlyRewindPatchApplied = true; }
    public static boolean isMonthlyRewindPatchApplied() { return monthlyRewindPatchApplied; }

    public static void markBypassRecaptchaPatchApplied() { bypassRecaptchaPatchApplied = true; }
    public static boolean isBypassRecaptchaPatchApplied() { return bypassRecaptchaPatchApplied; }

    public static void markCatchUpDeckPatchApplied() { catchUpDeckPatchApplied = true; }
    public static boolean isCatchUpDeckPatchApplied() { return catchUpDeckPatchApplied; }

    public static void markPrivacyChoicesPatchApplied() { privacyChoicesPatchApplied = true; }
    public static boolean isPrivacyChoicesPatchApplied() { return privacyChoicesPatchApplied; }

    public static void markRaiseFriendLimitPatchApplied() { raiseFriendLimitPatchApplied = true; }
    public static boolean isRaiseFriendLimitPatchApplied() { return raiseFriendLimitPatchApplied; }

    public static void markUsernameSuggestionsPatchApplied() { usernameSuggestionsPatchApplied = true; }
    public static boolean isUsernameSuggestionsPatchApplied() { return usernameSuggestionsPatchApplied; }

    public static void markUltrawideCameraPatchApplied() { ultrawideCameraPatchApplied = true; }
    public static boolean isUltrawideCameraPatchApplied() { return ultrawideCameraPatchApplied; }

    public static void markYearOfHorseIconPatchApplied() { yearOfHorseIconPatchApplied = true; }
    public static boolean isYearOfHorseIconPatchApplied() { return yearOfHorseIconPatchApplied; }

    public static void markUploadFailureNotificationsPatchApplied() { uploadFailureNotificationsPatchApplied = true; }
    public static boolean isUploadFailureNotificationsPatchApplied() { return uploadFailureNotificationsPatchApplied; }

    public static void markHqThumbnailsPatchApplied() { hqThumbnailsPatchApplied = true; }
    public static boolean isHqThumbnailsPatchApplied() { return hqThumbnailsPatchApplied; }

    public static void markHistoryCacheBoostPatchApplied() { historyCacheBoostPatchApplied = true; }
    public static boolean isHistoryCacheBoostPatchApplied() { return historyCacheBoostPatchApplied; }

    public static void markHideTipsPatchApplied() { hideTipsPatchApplied = true; }
    public static boolean isHideTipsPatchApplied() { return hideTipsPatchApplied; }

    public static void markDailyReminderSilencerPatchApplied() { dailyReminderSilencerPatchApplied = true; }
    public static boolean isDailyReminderSilencerPatchApplied() { return dailyReminderSilencerPatchApplied; }

    public static void markStoreReviewSilencerPatchApplied() { storeReviewSilencerPatchApplied = true; }
    public static boolean isStoreReviewSilencerPatchApplied() { return storeReviewSilencerPatchApplied; }

    public static void markFofSuggestionsPatchApplied() { fofSuggestionsPatchApplied = true; }
    public static boolean isFofSuggestionsPatchApplied() { return fofSuggestionsPatchApplied; }

    public static void markCustomQuickReactionsPatchApplied() { customQuickReactionsPatchApplied = true; }
    public static boolean isCustomQuickReactionsPatchApplied() { return customQuickReactionsPatchApplied; }

    public static void markUnlockAllOverlaysPatchApplied() { unlockAllOverlaysPatchApplied = true; }
    public static boolean isUnlockAllOverlaysPatchApplied() { return unlockAllOverlaysPatchApplied; }

    public static void markHideReferralPopupsPatchApplied() { hideReferralPopupsPatchApplied = true; }
    public static boolean isHideReferralPopupsPatchApplied() { return hideReferralPopupsPatchApplied; }

    public static void markHideGoldButtonPatchApplied() { hideGoldButtonPatchApplied = true; }
    public static boolean isHideGoldButtonPatchApplied() { return hideGoldButtonPatchApplied; }

    public static void markAllShareDestinationsPatchApplied() { allShareDestinationsPatchApplied = true; }
    public static boolean isAllShareDestinationsPatchApplied() { return allShareDestinationsPatchApplied; }

    public static void markFresherCachePatchApplied() { fresherCachePatchApplied = true; }
    public static boolean isFresherCachePatchApplied() { return fresherCachePatchApplied; }

    public static void markCameraRotationPatchApplied() { cameraRotationPatchApplied = true; }
    public static boolean isCameraRotationPatchApplied() { return cameraRotationPatchApplied; }

    public static void markGroupsHeartbeatPatchApplied() { groupsHeartbeatPatchApplied = true; }
    public static boolean isGroupsHeartbeatPatchApplied() { return groupsHeartbeatPatchApplied; }

    public static void markRemoteConfigExplorerPatchApplied() { remoteConfigExplorerPatchApplied = true; }
    public static boolean isRemoteConfigExplorerPatchApplied() { return remoteConfigExplorerPatchApplied; }

    public static void markAutoSaveSentPatchApplied() { autoSaveSentPatchApplied = true; }
    public static boolean isAutoSaveSentPatchApplied() { return autoSaveSentPatchApplied; }

    public static void markBiometricLockPatchApplied() { biometricLockPatchApplied = true; }
    public static boolean isBiometricLockPatchApplied() { return biometricLockPatchApplied; }

    public static void markZoomTapStopsPatchApplied() { zoomTapStopsPatchApplied = true; }
    public static boolean isZoomTapStopsPatchApplied() { return zoomTapStopsPatchApplied; }

    public static void markVolumeZoomPatchApplied() { volumeZoomPatchApplied = true; }
    public static boolean isVolumeZoomPatchApplied() { return volumeZoomPatchApplied; }

    public static void markFlashlightPatchApplied() { flashlightPatchApplied = true; }
    public static boolean isFlashlightPatchApplied() { return flashlightPatchApplied; }

    public static void markNotificationShieldPatchApplied() { notificationShieldPatchApplied = true; }
    public static boolean isNotificationShieldPatchApplied() { return notificationShieldPatchApplied; }

    public static void markFastCameraPatchApplied() { fastCameraPatchApplied = true; }
    public static boolean isFastCameraPatchApplied() { return fastCameraPatchApplied; }

    public static void markKeepScreenAwakePatchApplied() { keepScreenAwakePatchApplied = true; }
    public static boolean isKeepScreenAwakePatchApplied() { return keepScreenAwakePatchApplied; }

    public static void markDisableHapticsPatchApplied() { disableHapticsPatchApplied = true; }
    public static boolean isDisableHapticsPatchApplied() { return disableHapticsPatchApplied; }

    public static void markHighRefreshRatePatchApplied() { highRefreshRatePatchApplied = true; }
    public static boolean isHighRefreshRatePatchApplied() { return highRefreshRatePatchApplied; }

    public static void markCameraBrightnessBoostPatchApplied() { cameraBrightnessBoostPatchApplied = true; }
    public static boolean isCameraBrightnessBoostPatchApplied() { return cameraBrightnessBoostPatchApplied; }

    public static void markCameraGridOverlayPatchApplied() { cameraGridOverlayPatchApplied = true; }
    public static boolean isCameraGridOverlayPatchApplied() { return cameraGridOverlayPatchApplied; }

    public static void markCompactPreviewPatchApplied() { compactPreviewPatchApplied = true; }
    public static boolean isCompactPreviewPatchApplied() { return compactPreviewPatchApplied; }

    public static void markRemoveShareWatermarksPatchApplied() { removeShareWatermarksPatchApplied = true; }
    public static boolean isRemoveShareWatermarksPatchApplied() { return removeShareWatermarksPatchApplied; }

    public static void markBackCameraPatchApplied() { backCameraPatchApplied = true; }
    public static boolean isBackCameraPatchApplied() { return backCameraPatchApplied; }

    public static void markRecordVideoPatchApplied() { recordVideoPatchApplied = true; }
    public static boolean isRecordVideoPatchApplied() { return recordVideoPatchApplied; }

    public static void markPhotoQualityPatchApplied() { photoQualityPatchApplied = true; }
    public static boolean isPhotoQualityPatchApplied() { return photoQualityPatchApplied; }

    public static void markSilentShutterPatchApplied() { silentShutterPatchApplied = true; }
    public static boolean isSilentShutterPatchApplied() { return silentShutterPatchApplied; }

    public static void markPhotoResolutionPatchApplied() { photoResolutionPatchApplied = true; }
    public static boolean isPhotoResolutionPatchApplied() { return photoResolutionPatchApplied; }

    public static void markMusicCaptionPatchApplied() { musicCaptionPatchApplied = true; }
    public static boolean isMusicCaptionPatchApplied() { return musicCaptionPatchApplied; }

    public static void markUnsendAnyMessagePatchApplied() { unsendAnyMessagePatchApplied = true; }

    public static void markEmailLoginPatchApplied() { emailLoginPatchApplied = true; }
    public static boolean isEmailLoginPatchApplied() { return emailLoginPatchApplied; }

    public static void markPresetCaptionsPatchApplied() { presetCaptionsPatchApplied = true; }
    public static boolean isPresetCaptionsPatchApplied() { return presetCaptionsPatchApplied; }

    public static void markKeepHolidayCaptionsPatchApplied() { keepHolidayCaptionsPatchApplied = true; }
    public static boolean isKeepHolidayCaptionsPatchApplied() { return keepHolidayCaptionsPatchApplied; }

    public static void markHistoryReactionPatchApplied() { historyReactionPatchApplied = true; }

    public static void markGoldBadgePatchApplied() { goldBadgePatchApplied = true; }

    public static void markGoldColorPatchApplied() { goldColorPatchApplied = true; }
    public static boolean isGoldColorPatchApplied() { return goldColorPatchApplied; }

    public static void markWidgetRefreshPatchApplied() { widgetRefreshPatchApplied = true; }
    public static boolean isWidgetRefreshPatchApplied() { return widgetRefreshPatchApplied; }

    public static void markVideoCropPatchApplied() { videoCropPatchApplied = true; }
    public static boolean isVideoCropPatchApplied() { return videoCropPatchApplied; }

    public static void markPhotoNoCropPatchApplied() { photoNoCropPatchApplied = true; }
    public static boolean isPhotoNoCropPatchApplied() { return photoNoCropPatchApplied; }

    public static void markMotionPhotoVideoPatchApplied() { motionPhotoVideoPatchApplied = true; }
    public static boolean isMotionPhotoVideoPatchApplied() { return motionPhotoVideoPatchApplied; }

    public static void markCameraFilmStylePatchApplied() { cameraFilmStylePatchApplied = true; }
    public static boolean isCameraFilmStylePatchApplied() { return cameraFilmStylePatchApplied; }

    public static void markStreakSpoofPatchApplied() { streakSpoofPatchApplied = true; }
    public static boolean isStreakSpoofPatchApplied() { return streakSpoofPatchApplied; }

    public static void markLocationSpoofPatchApplied() { locationSpoofPatchApplied = true; }
    public static boolean isLocationSpoofPatchApplied() { return locationSpoofPatchApplied; }

    public static void markTimeSpoofPatchApplied() { timeSpoofPatchApplied = true; }
    public static boolean isTimeSpoofPatchApplied() { return timeSpoofPatchApplied; }

    public static void markCameraTimerPatchApplied() { cameraTimerPatchApplied = true; }
    public static boolean isCameraTimerPatchApplied() { return cameraTimerPatchApplied; }

    public static void markHideAccountDetailsPatchApplied() { hideAccountDetailsPatchApplied = true; }
    public static boolean isHideAccountDetailsPatchApplied() { return hideAccountDetailsPatchApplied; }

    public static void markConfigEditorPatchApplied() { configEditorPatchApplied = true; }
    public static boolean isConfigEditorPatchApplied() { return configEditorPatchApplied; }

    public static void markUnlockAllGatedPatchApplied() { unlockAllGatedPatchApplied = true; }
    public static boolean isUnlockAllGatedPatchApplied() { return unlockAllGatedPatchApplied; }

    public static void markTelemetryPatchApplied() { telemetryPatchApplied = true; }
    public static boolean isTelemetryPatchApplied() { return telemetryPatchApplied; }

    public static void markHistoryAdsPatchApplied() { historyAdsPatchApplied = true; }
    public static boolean isHistoryAdsPatchApplied() { return historyAdsPatchApplied; }

    public static void markUnsendMessagePatchApplied() { unsendMessagePatchApplied = true; }
    public static boolean isUnsendMessagePatchApplied() { return unsendMessagePatchApplied; }

    public static void markGhostChatPatchApplied() { ghostChatPatchApplied = true; }
    public static boolean isGhostChatPatchApplied() { return ghostChatPatchApplied; }

    public static void markGhostLocketsPatchApplied() { ghostLocketsPatchApplied = true; }
    public static boolean isGhostLocketsPatchApplied() { return ghostLocketsPatchApplied; }

    public static void markScreenshotPrivacyPatchApplied() { screenshotPrivacyPatchApplied = true; }
    public static boolean isScreenshotPrivacyPatchApplied() { return screenshotPrivacyPatchApplied; }

    public static void markQrScannerPatchApplied() { qrScannerPatchApplied = true; }
    public static boolean isQrScannerPatchApplied() { return qrScannerPatchApplied; }

    public static void markUploadDebugPatchApplied() { uploadDebugPatchApplied = true; }
    public static boolean isUploadDebugPatchApplied() { return uploadDebugPatchApplied; }

    public static void markMirrorFrontPatchApplied() { mirrorFrontPatchApplied = true; }
    public static boolean isMirrorFrontPatchApplied() { return mirrorFrontPatchApplied; }

    public static void markDefaultReactionPatchApplied() { defaultReactionPatchApplied = true; }
    public static boolean isDefaultReactionPatchApplied() { return defaultReactionPatchApplied; }

    public static void markCustomFontPatchApplied() { customFontPatchApplied = true; }
    public static boolean isCustomFontPatchApplied() { return customFontPatchApplied; }

    public static void markExifScrubberPatchApplied() { exifScrubberPatchApplied = true; }
    public static boolean isExifScrubberPatchApplied() { return exifScrubberPatchApplied; }

    // ------------------------------------------------------------------
    // Pause & snapshot
    // ------------------------------------------------------------------

    static void setPausedForTest(Boolean paused) {
        pausedOverrideForTest = paused;
    }

    public static boolean isPaused(Context context) {
        init(context);
        return isPaused();
    }

    public static boolean isPaused() {
        Boolean override = pausedOverrideForTest;
        return override != null ? override : getBool(KEY_PAUSED, false);
    }

    public static void setPaused(Context context, boolean paused) {
        setBool(context, KEY_PAUSED, paused);
    }

    public static void captureSnapshot(Map<String, String> values) {
        if (values != null) {
            lastSnapshot = Collections.unmodifiableMap(new HashMap<>(values));
        }
    }

    public static Map<String, String> getLastSnapshot() {
        return lastSnapshot;
    }

    // ------------------------------------------------------------------
    // Boolean settings (default true / default false)
    // ------------------------------------------------------------------

    public static boolean isUnlockGold() { return getBool(KEY_UNLOCK_GOLD, true); }
    public static void setUnlockGold(Context context, boolean enabled) { setBool(context, KEY_UNLOCK_GOLD, enabled); }

    public static boolean isUnlockSocial() { return getBool(KEY_UNLOCK_SOCIAL, true); }
    public static void setUnlockSocial(Context context, boolean enabled) { setBool(context, KEY_UNLOCK_SOCIAL, enabled); }

    public static boolean isHideFromRecentsEnabled() { return getBool(KEY_HIDE_FROM_RECENTS, false); }
    public static void setHideFromRecentsEnabled(Context context, boolean enabled) { setBool(context, KEY_HIDE_FROM_RECENTS, enabled); }
    public static boolean isHideFromRecentsActive() { return isActive(hideFromRecentsPatchApplied, KEY_HIDE_FROM_RECENTS, false); }

    public static boolean isHideUiClutterEnabled() { return getBool(KEY_HIDE_UI_CLUTTER, true); }
    public static void setHideUiClutterEnabled(Context context, boolean enabled) { setBool(context, KEY_HIDE_UI_CLUTTER, enabled); }

    public static boolean isStreakSilencerEnabled() { return getBool(KEY_STREAK_SILENCER, false); }
    public static void setStreakSilencerEnabled(Context context, boolean enabled) { setBool(context, KEY_STREAK_SILENCER, enabled); }

    public static boolean isAccountDataExportEnabled() { return getBool(KEY_ACCOUNT_DATA_EXPORT, true); }
    public static void setAccountDataExportEnabled(Context context, boolean enabled) { setBool(context, KEY_ACCOUNT_DATA_EXPORT, enabled); }
    public static boolean isAccountDataExportActive() { return isActive(accountDataExportPatchApplied, KEY_ACCOUNT_DATA_EXPORT, true); }

    public static boolean isMonthlyRewindEnabled() { return getBool(KEY_MONTHLY_REWIND, true); }
    public static void setMonthlyRewindEnabled(Context context, boolean enabled) { setBool(context, KEY_MONTHLY_REWIND, enabled); }
    public static boolean isMonthlyRewindActive() { return isActive(monthlyRewindPatchApplied, KEY_MONTHLY_REWIND, true); }

    public static boolean isBypassRecaptchaEnabled() { return getBool(KEY_BYPASS_RECAPTCHA, true); }
    public static void setBypassRecaptchaEnabled(Context context, boolean enabled) { setBool(context, KEY_BYPASS_RECAPTCHA, enabled); }
    public static boolean isBypassRecaptchaActive() { return isActive(bypassRecaptchaPatchApplied, KEY_BYPASS_RECAPTCHA, true); }

    public static boolean isCatchUpDeckEnabled() { return getBool(KEY_CATCH_UP_DECK, true); }
    public static void setCatchUpDeckEnabled(Context context, boolean enabled) { setBool(context, KEY_CATCH_UP_DECK, enabled); }
    public static boolean isCatchUpDeckActive() { return isActive(catchUpDeckPatchApplied, KEY_CATCH_UP_DECK, true); }

    public static boolean isPrivacyChoicesEnabled() { return getBool(KEY_PRIVACY_CHOICES, true); }
    public static void setPrivacyChoicesEnabled(Context context, boolean enabled) { setBool(context, KEY_PRIVACY_CHOICES, enabled); }
    public static boolean isPrivacyChoicesActive() { return isActive(privacyChoicesPatchApplied, KEY_PRIVACY_CHOICES, true); }

    public static boolean isRaiseFriendLimitEnabled() { return getBool(KEY_RAISE_FRIEND_LIMIT, true); }
    public static void setRaiseFriendLimitEnabled(Context context, boolean enabled) { setBool(context, KEY_RAISE_FRIEND_LIMIT, enabled); }
    public static boolean isRaiseFriendLimitActive() { return isActive(raiseFriendLimitPatchApplied, KEY_RAISE_FRIEND_LIMIT, true); }

    public static boolean isUsernameSuggestionsEnabled() { return getBool(KEY_USERNAME_SUGGESTIONS, true); }
    public static void setUsernameSuggestionsEnabled(Context context, boolean enabled) { setBool(context, KEY_USERNAME_SUGGESTIONS, enabled); }
    public static boolean isUsernameSuggestionsActive() { return isActive(usernameSuggestionsPatchApplied, KEY_USERNAME_SUGGESTIONS, true); }

    public static boolean isUltrawideCameraEnabled() { return getBool(KEY_ULTRAWIDE_CAMERA, true); }
    public static void setUltrawideCameraEnabled(Context context, boolean enabled) { setBool(context, KEY_ULTRAWIDE_CAMERA, enabled); }
    public static boolean isUltrawideCameraActive() { return isActive(ultrawideCameraPatchApplied, KEY_ULTRAWIDE_CAMERA, true); }

    public static boolean isYearOfHorseIconEnabled() { return getBool(KEY_YEAR_OF_HORSE_ICON, true); }
    public static void setYearOfHorseIconEnabled(Context context, boolean enabled) { setBool(context, KEY_YEAR_OF_HORSE_ICON, enabled); }
    public static boolean isYearOfHorseIconActive() { return isActive(yearOfHorseIconPatchApplied, KEY_YEAR_OF_HORSE_ICON, true); }

    public static boolean isUploadFailureNotificationsEnabled() { return getBool(KEY_UPLOAD_FAILURE_NOTIFICATIONS, true); }
    public static void setUploadFailureNotificationsEnabled(Context context, boolean enabled) { setBool(context, KEY_UPLOAD_FAILURE_NOTIFICATIONS, enabled); }
    public static boolean isUploadFailureNotificationsActive() { return isActive(uploadFailureNotificationsPatchApplied, KEY_UPLOAD_FAILURE_NOTIFICATIONS, true); }

    public static boolean isHqThumbnailsEnabled() { return getBool(KEY_HQ_THUMBNAILS, true); }
    public static void setHqThumbnailsEnabled(Context context, boolean enabled) { setBool(context, KEY_HQ_THUMBNAILS, enabled); }
    public static boolean isHqThumbnailsActive() { return isActive(hqThumbnailsPatchApplied, KEY_HQ_THUMBNAILS, true); }

    public static boolean isHistoryCacheBoostEnabled() { return getBool(KEY_HISTORY_CACHE_BOOST, true); }
    public static void setHistoryCacheBoostEnabled(Context context, boolean enabled) { setBool(context, KEY_HISTORY_CACHE_BOOST, enabled); }
    public static boolean isHistoryCacheBoostActive() { return isActive(historyCacheBoostPatchApplied, KEY_HISTORY_CACHE_BOOST, true); }

    public static boolean isHideTipsEnabled() { return getBool(KEY_HIDE_TIPS, true); }
    public static void setHideTipsEnabled(Context context, boolean enabled) { setBool(context, KEY_HIDE_TIPS, enabled); }
    public static boolean isHideTipsActive() { return isActive(hideTipsPatchApplied, KEY_HIDE_TIPS, true); }

    public static boolean isDailyReminderSilencerEnabled() { return getBool(KEY_DAILY_REMINDER_SILENCER, true); }
    public static void setDailyReminderSilencerEnabled(Context context, boolean enabled) { setBool(context, KEY_DAILY_REMINDER_SILENCER, enabled); }
    public static boolean isDailyReminderSilencerActive() { return isActive(dailyReminderSilencerPatchApplied, KEY_DAILY_REMINDER_SILENCER, true); }

    public static boolean isStoreReviewSilencerEnabled() { return getBool(KEY_STORE_REVIEW_SILENCER, true); }
    public static void setStoreReviewSilencerEnabled(Context context, boolean enabled) { setBool(context, KEY_STORE_REVIEW_SILENCER, enabled); }
    public static boolean isStoreReviewSilencerActive() { return isActive(storeReviewSilencerPatchApplied, KEY_STORE_REVIEW_SILENCER, true); }

    public static boolean isFofSuggestionsEnabled() { return getBool(KEY_FOF_SUGGESTIONS, true); }
    public static void setFofSuggestionsEnabled(Context context, boolean enabled) { setBool(context, KEY_FOF_SUGGESTIONS, enabled); }
    public static boolean isFofSuggestionsActive() { return isActive(fofSuggestionsPatchApplied, KEY_FOF_SUGGESTIONS, true); }

    public static boolean isUnlockAllOverlaysEnabled() { return getBool(KEY_UNLOCK_ALL_OVERLAYS, true); }
    public static void setUnlockAllOverlaysEnabled(Context context, boolean enabled) { setBool(context, KEY_UNLOCK_ALL_OVERLAYS, enabled); }
    public static boolean isUnlockAllOverlaysActive() { return isActive(unlockAllOverlaysPatchApplied, KEY_UNLOCK_ALL_OVERLAYS, true); }

    public static boolean isHideReferralPopupsEnabled() { return getBool(KEY_HIDE_REFERRAL_POPUPS, true); }
    public static void setHideReferralPopupsEnabled(Context context, boolean enabled) { setBool(context, KEY_HIDE_REFERRAL_POPUPS, enabled); }
    public static boolean isHideReferralPopupsActive() { return isActive(hideReferralPopupsPatchApplied, KEY_HIDE_REFERRAL_POPUPS, true); }

    public static boolean isHideGoldButtonEnabled() { return getBool(KEY_HIDE_GOLD_BUTTON, true); }
    public static void setHideGoldButtonEnabled(Context context, boolean enabled) { setBool(context, KEY_HIDE_GOLD_BUTTON, enabled); }
    public static boolean isHideGoldButtonActive() { return isActive(hideGoldButtonPatchApplied, KEY_HIDE_GOLD_BUTTON, true); }

    public static boolean isAllShareDestinationsEnabled() { return getBool(KEY_ALL_SHARE_DESTINATIONS, true); }
    public static void setAllShareDestinationsEnabled(Context context, boolean enabled) { setBool(context, KEY_ALL_SHARE_DESTINATIONS, enabled); }
    public static boolean isAllShareDestinationsActive() { return isActive(allShareDestinationsPatchApplied, KEY_ALL_SHARE_DESTINATIONS, true); }

    public static boolean isFresherCacheEnabled() { return getBool(KEY_FRESHER_CACHE, true); }
    public static void setFresherCacheEnabled(Context context, boolean enabled) { setBool(context, KEY_FRESHER_CACHE, enabled); }
    public static boolean isFresherCacheActive() { return isActive(fresherCachePatchApplied, KEY_FRESHER_CACHE, true); }

    public static boolean isCameraRotationEnabled() { return getBool(KEY_CAMERA_ROTATION, true); }
    public static void setCameraRotationEnabled(Context context, boolean enabled) { setBool(context, KEY_CAMERA_ROTATION, enabled); }
    public static boolean isCameraRotationActive() { return isActive(cameraRotationPatchApplied, KEY_CAMERA_ROTATION, true); }

    public static boolean isGroupsHeartbeatEnabled() { return getBool(KEY_GROUPS_HEARTBEAT, true); }
    public static void setGroupsHeartbeatEnabled(Context context, boolean enabled) { setBool(context, KEY_GROUPS_HEARTBEAT, enabled); }
    public static boolean isGroupsHeartbeatActive() { return isActive(groupsHeartbeatPatchApplied, KEY_GROUPS_HEARTBEAT, true); }

    public static boolean isAutoSaveSentEnabled() { return getBool(KEY_AUTO_SAVE_SENT, false); }
    public static void setAutoSaveSentEnabled(Context context, boolean enabled) { setBool(context, KEY_AUTO_SAVE_SENT, enabled); }
    public static boolean isAutoSaveSentActive() { return isActive(autoSaveSentPatchApplied, KEY_AUTO_SAVE_SENT, false); }

    public static void saveSentMomentPath(Path path) {
        if (path != null && isAutoSaveSentActive()) {
            LocketAutoSave.save(path);
        }
    }

    public static boolean isBiometricLockEnabled() { return getBool(KEY_BIOMETRIC_LOCK, false); }
    public static void setBiometricLockEnabled(Context context, boolean enabled) { setBool(context, KEY_BIOMETRIC_LOCK, enabled); }
    public static boolean isBiometricLockActive() { return isActive(biometricLockPatchApplied, KEY_BIOMETRIC_LOCK, false); }

    public static boolean isVolumeZoomEnabled() { return getBool(KEY_VOLUME_ZOOM, false); }
    public static void setVolumeZoomEnabled(Context context, boolean enabled) { setBool(context, KEY_VOLUME_ZOOM, enabled); }
    public static boolean isVolumeZoomActive() { return isActive(volumeZoomPatchApplied, KEY_VOLUME_ZOOM, false); }

    public static boolean isFlashlightEnabled() { return getBool(KEY_FLASHLIGHT, false); }
    public static void setFlashlightEnabled(Context context, boolean enabled) { setBool(context, KEY_FLASHLIGHT, enabled); }
    public static boolean isFlashlightActive() { return isActive(flashlightPatchApplied, KEY_FLASHLIGHT, false); }

    public static boolean isNotificationShieldEnabled() { return getBool(KEY_NOTIFICATION_SHIELD, false); }
    public static void setNotificationShieldEnabled(Context context, boolean enabled) { setBool(context, KEY_NOTIFICATION_SHIELD, enabled); }
    public static boolean isNotificationShieldActive() { return isActive(notificationShieldPatchApplied, KEY_NOTIFICATION_SHIELD, false); }

    public static boolean isKeepScreenAwakeEnabled() { return getBool(KEY_KEEP_SCREEN_AWAKE, true); }
    public static void setKeepScreenAwakeEnabled(Context context, boolean enabled) { setBool(context, KEY_KEEP_SCREEN_AWAKE, enabled); }

    public static boolean isDisableHapticsEnabled() { return getBool(KEY_DISABLE_HAPTICS, false); }
    public static void setDisableHapticsEnabled(Context context, boolean enabled) { setBool(context, KEY_DISABLE_HAPTICS, enabled); }

    public static boolean isHighRefreshRateEnabled() { return getBool(KEY_HIGH_REFRESH_RATE, false); }
    public static void setHighRefreshRateEnabled(Context context, boolean enabled) { setBool(context, KEY_HIGH_REFRESH_RATE, enabled); }

    public static boolean isCameraBrightnessBoostEnabled() { return getBool(KEY_CAMERA_BRIGHTNESS_BOOST, false); }
    public static void setCameraBrightnessBoostEnabled(Context context, boolean enabled) { setBool(context, KEY_CAMERA_BRIGHTNESS_BOOST, enabled); }

    public static boolean isCameraGridOverlayEnabled() { return getBool(KEY_CAMERA_GRID_OVERLAY, false); }
    public static void setCameraGridOverlayEnabled(Context context, boolean enabled) { setBool(context, KEY_CAMERA_GRID_OVERLAY, enabled); }

    public static boolean isRemoveShareWatermarksEnabled() { return getBool(KEY_REMOVE_SHARE_WATERMARKS, true); }
    public static void setRemoveShareWatermarksEnabled(Context context, boolean enabled) { setBool(context, KEY_REMOVE_SHARE_WATERMARKS, enabled); }

    public static Bitmap applyShareWatermarkSetting(Bitmap bitmap) {
        if (bitmap == null || !isActive(removeShareWatermarksPatchApplied, KEY_REMOVE_SHARE_WATERMARKS, true)) {
            return bitmap;
        }
        return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
    }

    public static boolean isForceFeatureGates() { return getBool(KEY_FEATURE_GATES, true); }
    public static void setForceFeatureGates(Context context, boolean enabled) { setBool(context, KEY_FEATURE_GATES, enabled); }

    public static boolean isFastCamera() { return getBool(KEY_FAST_CAMERA, true); }
    public static void setFastCamera(Context context, boolean enabled) { setBool(context, KEY_FAST_CAMERA, enabled); }

    public static boolean isBackCameraDefault() { return getBool(KEY_BACK_CAMERA, true); }
    public static void setBackCameraDefault(Context context, boolean enabled) { setBool(context, KEY_BACK_CAMERA, enabled); }
    public static boolean isBackCameraActive() { return isActive(backCameraPatchApplied, KEY_BACK_CAMERA, true); }

    public static void noteCameraState(boolean frontFacing) {
        latestFrontFacing = frontFacing;
        latestFrontFacingKnown = true;
    }

    public static boolean applyInitialFacing(boolean frontFacing) {
        if (!isBackCameraActive()) {
            return frontFacing;
        }
        return latestFrontFacingKnown ? latestFrontFacing : false;
    }

    public static boolean isRecordVideoEnabled() { return getBool(KEY_RECORD_VIDEO, true); }
    public static void setRecordVideo(Context context, boolean enabled) { setBool(context, KEY_RECORD_VIDEO, enabled); }
    public static boolean isRecordVideoActive() { return !isPaused() && isRecordVideoEnabled(); }

    public static boolean hasRequestedMicPermission() { return getBool(KEY_MIC_PERMISSION_REQUESTED, false); }
    public static void markMicPermissionRequested(Context context) { setBool(context, KEY_MIC_PERMISSION_REQUESTED, true); }

    public static boolean isMicrophoneEnabled() { return getBool(KEY_MICROPHONE, true); }
    public static void setMicrophoneEnabled(Context context, boolean enabled) { setBool(context, KEY_MICROPHONE, enabled); }

    public static boolean isVideoNoCropEnabled() { return getBool(KEY_VIDEO_NO_CROP, false); }
    public static void setVideoNoCropEnabled(Context context, boolean enabled) { setBool(context, KEY_VIDEO_NO_CROP, enabled); }
    public static boolean isVideoNoCropActive() { return !isPaused() && isVideoNoCropEnabled(); }

    public static boolean isPhotoNoCropEnabled() { return getBool(KEY_PHOTO_NO_CROP, false); }
    public static void setPhotoNoCropEnabled(Context context, boolean enabled) { setBool(context, KEY_PHOTO_NO_CROP, enabled); }
    public static boolean isPhotoNoCropActive() { return isActive(photoNoCropPatchApplied, KEY_PHOTO_NO_CROP, false); }

    public static boolean isMotionPhotoVideoEnabled() { return getBool(KEY_MOTION_PHOTO_VIDEO, false); }
    public static void setMotionPhotoVideoEnabled(Context context, boolean enabled) { setBool(context, KEY_MOTION_PHOTO_VIDEO, enabled); }
    public static boolean isMotionPhotoVideoActive() { return isActive(motionPhotoVideoPatchApplied, KEY_MOTION_PHOTO_VIDEO, false); }

    public static boolean isUnlockAllGatedEnabled() { return getBool(KEY_UNLOCK_ALL_GATED, false); }
    public static void setUnlockAllGatedEnabled(Context context, boolean enabled) { setBool(context, KEY_UNLOCK_ALL_GATED, enabled); }
    public static boolean isUnlockAllGatedActive() { return isActive(unlockAllGatedPatchApplied, KEY_UNLOCK_ALL_GATED, false); }

    public static boolean isMirrorFrontEnabled() { return getBool(KEY_MIRROR_FRONT, true); }
    public static void setMirrorFrontEnabled(Context context, boolean enabled) { setBool(context, KEY_MIRROR_FRONT, enabled); }
    public static boolean isMirrorFrontActive() { return isActive(mirrorFrontPatchApplied, KEY_MIRROR_FRONT, true); }

    public static boolean isStreakSpoofEnabled() { return getBool(KEY_STREAK_SPOOF_ENABLED, false); }
    public static void setStreakSpoofEnabled(Context context, boolean enabled) { setBool(context, KEY_STREAK_SPOOF_ENABLED, enabled); }
    public static boolean isStreakSpoofActive() { return isActive(streakSpoofPatchApplied, KEY_STREAK_SPOOF_ENABLED, false); }

    public static boolean isLocationSpoofEnabled() { return getBool(KEY_LOCATION_SPOOF_ENABLED, false); }
    public static void setLocationSpoofEnabled(Context context, boolean enabled) { setBool(context, KEY_LOCATION_SPOOF_ENABLED, enabled); }
    public static boolean isLocationSpoofActive() { return isActive(locationSpoofPatchApplied, KEY_LOCATION_SPOOF_ENABLED, false); }

    public static boolean isTimeSpoofEnabled() { return getBool(KEY_TIME_SPOOF_ENABLED, false); }
    public static void setTimeSpoofEnabled(Context context, boolean enabled) { setBool(context, KEY_TIME_SPOOF_ENABLED, enabled); }
    public static boolean isTimeSpoofActive() { return isActive(timeSpoofPatchApplied, KEY_TIME_SPOOF_ENABLED, false) && getTimeSpoofMillis() > 0; }

    public static boolean isCameraTimerEnabled() { return getBool(KEY_CAMERA_TIMER_ENABLED, false); }
    public static void setCameraTimerEnabled(Context context, boolean enabled) { setBool(context, KEY_CAMERA_TIMER_ENABLED, enabled); }
    public static boolean isCameraTimerActive() { return isActive(cameraTimerPatchApplied, KEY_CAMERA_TIMER_ENABLED, false); }

    public static boolean isHideAccountDetailsEnabled() { return getBool(KEY_HIDE_ACCOUNT_DETAILS, false); }
    public static void setHideAccountDetailsEnabled(Context context, boolean enabled) { setBool(context, KEY_HIDE_ACCOUNT_DETAILS, enabled); }
    public static boolean isHideAccountDetailsActive() { return isActive(hideAccountDetailsPatchApplied, KEY_HIDE_ACCOUNT_DETAILS, false); }

    public static boolean isConfigOverridesEnabled() { return getBool(KEY_CONFIG_OVERRIDES_ENABLED, true); }
    public static void setConfigOverridesEnabled(Context context, boolean enabled) { setBool(context, KEY_CONFIG_OVERRIDES_ENABLED, enabled); }
    public static boolean isConfigOverridesActive() { return isActive(configEditorPatchApplied, KEY_CONFIG_OVERRIDES_ENABLED, true); }

    public static boolean isTelemetryDisabled(Context context) { init(context); return isTelemetryDisabled(); }
    public static boolean isTelemetryDisabled() { return getBool(KEY_DISABLE_TELEMETRY, true); }
    public static boolean isTelemetryBlocked() { return !isPaused() && isTelemetryDisabled(); }
    public static void setTelemetryDisabled(Context context, boolean disabled) { setBool(context, KEY_DISABLE_TELEMETRY, disabled); }

    public static boolean isHistoryAdsDisabled(Context context) { init(context); return isHistoryAdsDisabled(); }
    public static boolean isHistoryAdsDisabled() { return getBool(KEY_DISABLE_HISTORY_ADS, true); }
    public static boolean isHistoryAdsBlocked() { return !isPaused() && isHistoryAdsDisabled(); }
    public static void setHistoryAdsDisabled(Context context, boolean disabled) { setBool(context, KEY_DISABLE_HISTORY_ADS, disabled); }

    public static boolean isUnsendMessageEnabled() { return getBool(KEY_UNSEND_MESSAGE, true); }
    public static void setUnsendMessageEnabled(Context context, boolean enabled) { setBool(context, KEY_UNSEND_MESSAGE, enabled); }
    public static boolean isUnsendMessageActive() { return !isPaused() && isUnsendMessageEnabled(); }

    public static boolean applyUnsendGate(String actionId, boolean enabled) {
        if (isPaused() || !unsendMessagePatchApplied || !"unsend".equals(actionId)) {
            return enabled;
        }
        return isUnsendMessageActive();
    }

    public static boolean isGhostChatEnabled() { return getBool(KEY_GHOST_CHAT, false); }
    public static void setGhostChatEnabled(Context context, boolean enabled) { setBool(context, KEY_GHOST_CHAT, enabled); }
    public static boolean isGhostChatActive() { return isActive(ghostChatPatchApplied, KEY_GHOST_CHAT, false); }

    public static boolean isGhostLocketsEnabled() { return getBool(KEY_GHOST_LOCKETS, false); }
    public static void setGhostLocketsEnabled(Context context, boolean enabled) { setBool(context, KEY_GHOST_LOCKETS, enabled); }
    public static boolean isGhostLocketsActive() { return isActive(ghostLocketsPatchApplied, KEY_GHOST_LOCKETS, false); }

    public static boolean isExifScrubberEnabled() { return getBool("exif_scrubber", false); }
    public static void setExifScrubberEnabled(Context context, boolean enabled) { setBool(context, "exif_scrubber", enabled); }
    public static boolean isExifScrubberActive() { return isActive(exifScrubberPatchApplied, "exif_scrubber", false); }

    public static boolean isScreenshotPrivacyEnabled() { return getBool(KEY_SCREENSHOT_PRIVACY, true); }
    public static void setScreenshotPrivacyEnabled(Context context, boolean enabled) { setBool(context, KEY_SCREENSHOT_PRIVACY, enabled); }
    public static boolean isScreenshotPrivacyActive() { return isActive(screenshotPrivacyPatchApplied, KEY_SCREENSHOT_PRIVACY, true); }

    public static boolean isUploadDebugEnabled() { return getBool(KEY_UPLOAD_DEBUG, false); }
    public static void setUploadDebugEnabled(Context context, boolean enabled) { setBool(context, KEY_UPLOAD_DEBUG, enabled); }
    public static boolean isUploadDebugActive() { return isActive(uploadDebugPatchApplied, KEY_UPLOAD_DEBUG, false); }

    public static boolean isQrScannerEnabled() { return getBool(KEY_QR_SCANNER, true); }
    public static void setQrScannerEnabled(Context context, boolean enabled) { setBool(context, KEY_QR_SCANNER, enabled); }
    public static boolean isQrScannerActive() { return isActive(qrScannerPatchApplied, KEY_QR_SCANNER, true); }

    public static boolean isCustomQuickReactionsEnabled() { return getBool(KEY_CUSTOM_QUICK_REACTIONS_ENABLED, false); }
    public static void setCustomQuickReactionsEnabled(Context context, boolean enabled) { setBool(context, KEY_CUSTOM_QUICK_REACTIONS_ENABLED, enabled); }
    public static boolean isCustomQuickReactionsActive() {
        return isActive(customQuickReactionsPatchApplied, KEY_CUSTOM_QUICK_REACTIONS_ENABLED, false)
                && !getCustomQuickReactionsList().isEmpty();
    }

    public static void markCustomWidgetPatchApplied() { customWidgetPatchApplied = true; }
    public static boolean isCustomWidgetPatchApplied() { return customWidgetPatchApplied; }
    public static boolean isCustomWidgetActive() { return customWidgetPatchApplied && !isPaused(); }

    public static boolean isWidgetHideCaptions() { return getBool(KEY_WIDGET_HIDE_CAPTIONS, true); }
    public static void setWidgetHideCaptions(Context context, boolean enabled) { setBool(context, KEY_WIDGET_HIDE_CAPTIONS, enabled); }

    public static boolean isWidgetHideSenderAvatar() { return getBool(KEY_WIDGET_HIDE_SENDER_AVATAR, false); }
    public static void setWidgetHideSenderAvatar(Context context, boolean enabled) { setBool(context, KEY_WIDGET_HIDE_SENDER_AVATAR, enabled); }

    public static boolean isWidgetHideBadges() { return getBool(KEY_WIDGET_HIDE_BADGES, true); }
    public static void setWidgetHideBadges(Context context, boolean enabled) { setBool(context, KEY_WIDGET_HIDE_BADGES, enabled); }

    public static boolean isWidgetHideFrame() { return getBool(KEY_WIDGET_HIDE_FRAME, false); }
    public static void setWidgetHideFrame(Context context, boolean enabled) { setBool(context, KEY_WIDGET_HIDE_FRAME, enabled); }

    public static boolean isWidgetPrivacyBlur() { return getBool(KEY_WIDGET_PRIVACY_BLUR, false); }
    public static void setWidgetPrivacyBlur(Context context, boolean enabled) { setBool(context, KEY_WIDGET_PRIVACY_BLUR, enabled); }

    static int clampWidgetBlurStrength(int value) {
        return Math.max(MIN_WIDGET_BLUR_STRENGTH, Math.min(MAX_WIDGET_BLUR_STRENGTH, value));
    }

    public static int getWidgetBlurStrength() {
        return getIntClamped(KEY_WIDGET_BLUR_STRENGTH, DEFAULT_WIDGET_BLUR_STRENGTH,
                MIN_WIDGET_BLUR_STRENGTH, MAX_WIDGET_BLUR_STRENGTH);
    }

    public static void setWidgetBlurStrength(Context context, int strength) {
        setIntClamped(context, KEY_WIDGET_BLUR_STRENGTH, strength,
                MIN_WIDGET_BLUR_STRENGTH, MAX_WIDGET_BLUR_STRENGTH);
    }

    public static void markFullResAvatarPatchApplied() { fullResAvatarPatchApplied = true; }
    public static boolean isFullResAvatarPatchApplied() { return fullResAvatarPatchApplied; }
    public static boolean isFullResAvatarEnabled() { return getBool(KEY_FULL_RES_AVATAR, true); }
    public static void setFullResAvatarEnabled(Context context, boolean enabled) { setBool(context, KEY_FULL_RES_AVATAR, enabled); }
    public static boolean isFullResAvatarActive() { return isActive(fullResAvatarPatchApplied, KEY_FULL_RES_AVATAR, true); }

    public static void markMomentDraftsPatchApplied() { momentDraftsPatchApplied = true; }
    public static boolean isMomentDraftsPatchApplied() { return momentDraftsPatchApplied; }
    public static boolean isMomentDraftsEnabled() { return getBool(KEY_MOMENT_DRAFTS, true); }
    public static void setMomentDraftsEnabled(Context context, boolean enabled) { setBool(context, KEY_MOMENT_DRAFTS, enabled); }
    public static boolean isMomentDraftsActive() { return isActive(momentDraftsPatchApplied, KEY_MOMENT_DRAFTS, true); }
    public static boolean isMomentDraftsShowPill() { return getBool(KEY_MOMENT_DRAFTS_SHOW_PILL, true); }
    public static void setMomentDraftsShowPill(Context context, boolean enabled) { setBool(context, KEY_MOMENT_DRAFTS_SHOW_PILL, enabled); }

    public static void markCustomCaptionsStudioPatchApplied() { customCaptionsStudioPatchApplied = true; }
    public static boolean isCustomCaptionsStudioPatchApplied() { return customCaptionsStudioPatchApplied; }
    public static boolean isCustomCaptionsStudioEnabled() { return getBool(KEY_CUSTOM_CAPTIONS_STUDIO, true); }
    public static void setCustomCaptionsStudioEnabled(Context context, boolean enabled) { setBool(context, KEY_CUSTOM_CAPTIONS_STUDIO, enabled); }
    public static boolean isCustomCaptionsStudioActive() { return isActive(customCaptionsStudioPatchApplied, KEY_CUSTOM_CAPTIONS_STUDIO, true); }

    public static String getCustomCaptionsSpec() {
        String spec = getString(KEY_CUSTOM_CAPTIONS_SPEC, "");
        return spec == null ? "" : spec;
    }

    public static void setCustomCaptionsSpec(Context context, String spec) {
        setString(context, KEY_CUSTOM_CAPTIONS_SPEC, spec == null ? "" : spec);
    }

    // ------------------------------------------------------------------
    // Non-boolean & custom settings
    // ------------------------------------------------------------------

    public static Boolean unsendAnyOwnOnly(Object message, String uid) {
        if (!unsendAnyMessagePatchApplied || message == null || uid == null) {
            return null;
        }
        try {
            Field senderField = message.getClass().getDeclaredField("b");
            senderField.setAccessible(true);
            Object sender = senderField.get(message);
            return Boolean.valueOf(uid.equals(sender));
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void markHistoryReactionContext() {
        if (historyReactionPatchApplied) {
            historyReactionPending.set(true);
        }
    }

    public static boolean consumeHistoryReaction() {
        return historyReactionPending.getAndSet(false);
    }

    public static Boolean goldBadgeServerValue(Boolean server, Boolean pending) {
        return goldBadgePatchApplied && pending != null ? pending : server;
    }

    public static String getGoldColor() {
        String color = getString(KEY_GOLD_COLOR, STOCK_GOLD_COLOR);
        return isAllowedGoldColor(color) ? color : STOCK_GOLD_COLOR;
    }

    public static void setGoldColor(Context context, String color) {
        setString(context, KEY_GOLD_COLOR, isAllowedGoldColor(color) ? color : STOCK_GOLD_COLOR);
    }

    private static boolean isAllowedGoldColor(String color) {
        if (color == null) {
            return false;
        }
        switch (color.toUpperCase(Locale.US)) {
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

    public static int getWidgetRefreshMinutes() {
        return getIntClamped(KEY_WIDGET_REFRESH_MINUTES, DEFAULT_WIDGET_REFRESH_MINUTES,
                MIN_WIDGET_REFRESH_MINUTES, MAX_WIDGET_REFRESH_MINUTES);
    }

    public static void setWidgetRefreshMinutes(Context context, int minutes) {
        setIntClamped(context, KEY_WIDGET_REFRESH_MINUTES, minutes,
                MIN_WIDGET_REFRESH_MINUTES, MAX_WIDGET_REFRESH_MINUTES);
    }

    public static long getWidgetRefreshIntervalMs() {
        return (isPaused() ? DEFAULT_WIDGET_REFRESH_MINUTES : getWidgetRefreshMinutes()) * 60_000L;
    }

    public static int getVideoSizePx() {
        SharedPreferences preferences = preferences();
        int size = preferences == null
                ? VIDEO_SIZE_AUTO
                : preferences.getInt(KEY_VIDEO_SIZE, VIDEO_SIZE_AUTO);
        return isAllowedVideoSize(size) ? size : VIDEO_SIZE_AUTO;
    }

    public static void setVideoSizePx(Context context, int size) {
        setInt(context, KEY_VIDEO_SIZE, isAllowedVideoSize(size) ? size : VIDEO_SIZE_AUTO);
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

    public static int effectiveVideoSize(int stock) {
        if (isPaused()) {
            return stock;
        }
        int size = getVideoSizePx();
        return size > 0 ? size : stock;
    }

    public static int getMaxVideoLengthSeconds() {
        return getIntClamped(KEY_MAX_VIDEO_LENGTH_SECONDS, DEFAULT_MAX_VIDEO_LENGTH_SECONDS,
                MIN_MAX_VIDEO_LENGTH_SECONDS, MAX_MAX_VIDEO_LENGTH_SECONDS);
    }

    public static void setMaxVideoLengthSeconds(Context context, int seconds) {
        setIntClamped(context, KEY_MAX_VIDEO_LENGTH_SECONDS, seconds,
                MIN_MAX_VIDEO_LENGTH_SECONDS, MAX_MAX_VIDEO_LENGTH_SECONDS);
    }

    public static long effectiveRecordingDurationMs(long stockMs) {
        return isPaused() ? stockMs : getMaxVideoLengthSeconds() * 1000L;
    }

    public static String getCameraFilmStyle() {
        String style = getString(KEY_CAMERA_FILM_STYLE, LocketFilmStyle.ORIGINAL_ID);
        return LocketFilmStyle.isValidId(style) ? style : LocketFilmStyle.ORIGINAL_ID;
    }

    public static void setCameraFilmStyle(Context context, String styleId) {
        String valid = LocketFilmStyle.isValidId(styleId) ? styleId : LocketFilmStyle.ORIGINAL_ID;
        setString(context, KEY_CAMERA_FILM_STYLE, valid);
    }

    public static boolean isFilmTooltipShown() { return getBool(KEY_FILM_TOOLTIP_SHOWN, false); }
    public static void setFilmTooltipShown(Context context) { setBool(context, KEY_FILM_TOOLTIP_SHOWN, true); }

    public static boolean isFilmButtonEnabled() { return getBool(KEY_FILM_BUTTON_ENABLED, false); }
    public static void setFilmButtonEnabled(Context context, boolean enabled) { setBool(context, KEY_FILM_BUTTON_ENABLED, enabled); }

    public static boolean isCameraFilmStyleActive() {
        return cameraFilmStylePatchApplied && !isPaused()
                && !LocketFilmStyle.ORIGINAL_ID.equals(getCameraFilmStyle());
    }

    public static Bitmap applyCameraFilmStyle(Bitmap bitmap) {
        if (bitmap == null || !isCameraFilmStyleActive()) {
            return bitmap;
        }
        return LocketFilmStyle.apply(bitmap, getCameraFilmStyle());
    }

    /** 0 = unset: show the user's real streak count. */
    public static int getStreakSpoofDays() {
        return getIntClamped(KEY_STREAK_SPOOF_DAYS, 0, 0, 36500);
    }

    public static void setStreakSpoofDays(Context context, int days) {
        setIntClamped(context, KEY_STREAK_SPOOF_DAYS, days, 0, 36500);
    }

    /** NaN = unset: use the user's real location. */
    public static double getSpoofLatitude() {
        return parseClampedDouble(KEY_SPOOF_LATITUDE, -90.0, 90.0);
    }

    /** NaN = unset: use the user's real location. */
    public static double getSpoofLongitude() {
        return parseClampedDouble(KEY_SPOOF_LONGITUDE, -180.0, 180.0);
    }

    private static double parseClampedDouble(String key, double min, double max) {
        String value = getString(key, null);
        if (value == null || value.isEmpty()) {
            return Double.NaN;
        }
        try {
            return Math.max(min, Math.min(max, Double.parseDouble(value)));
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

    public static int getTimerSeconds() {
        SharedPreferences preferences = preferences();
        int seconds = preferences == null ? 3 : preferences.getInt(KEY_TIMER_SECONDS, 3);
        return seconds == 5 || seconds == 10 || seconds == 3 ? seconds : 3;
    }

    public static void setTimerSeconds(Context context, int seconds) {
        setInt(context, KEY_TIMER_SECONDS, seconds == 5 || seconds == 10 ? seconds : 3);
    }

    static Map<String, String> parseConfigOverrides(String stored) {
        LinkedHashMap<String, String> overrides = new LinkedHashMap<>();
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

    static String serializeConfigOverrides(Map<String, String> overrides) {
        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, String> entry : overrides.entrySet()) {
            if (out.length() > 0) {
                out.append('\n');
            }
            out.append(entry.getKey()).append('=').append(entry.getValue());
        }
        return out.toString();
    }

    public static Map<String, String> getConfigOverrides() {
        return parseConfigOverrides(getString(KEY_CONFIG_OVERRIDES, null));
    }

    public static void setConfigOverride(Context context, String key, String value) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences == null || key == null) {
            return;
        }
        Map<String, String> overrides = getConfigOverrides();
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

    public static String getDefaultReaction() { return getString(KEY_DEFAULT_REACTION, ""); }
    public static void setDefaultReaction(Context context, String emoji) { setString(context, KEY_DEFAULT_REACTION, emoji); }

    public static String getCustomFont() { return getString(KEY_CUSTOM_FONT, ""); }
    public static void setCustomFont(Context context, String family) { setString(context, KEY_CUSTOM_FONT, family); }
    public static boolean isCustomFontActive() { return customFontPatchApplied && !isPaused() && !getCustomFont().isEmpty(); }

    public static List<String> getCustomQuickReactionsList() {
        List<String> reactions = new ArrayList<>();
        String stored = getString(KEY_CUSTOM_QUICK_REACTIONS, "");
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

    public static int getBiometricTimeoutSec() {
        SharedPreferences preferences = preferences();
        return preferences == null ? 60 : preferences.getInt(KEY_BIOMETRIC_TIMEOUT, 60);
    }

    public static void setBiometricTimeoutSec(Context context, int seconds) {
        setInt(context, KEY_BIOMETRIC_TIMEOUT, seconds);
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
                if (value >= 0.1f && value <= 20f && !stops.contains(value) && stops.size() < 8) {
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
        return formatZoomStops(getZoomTapStopsList());
    }

    public static String formatZoomStop(float value) {
        String formatted = String.format(Locale.US, "%.1f", value);
        return formatted.endsWith(".0")
                ? formatted.substring(0, formatted.length() - 2)
                : formatted;
    }

    private static String formatZoomStops(List<Float> stops) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < stops.size(); i++) {
            if (i > 0) {
                text.append(' ');
            }
            text.append(formatZoomStop(stops.get(i)));
        }
        return text.toString();
    }

    public static void setZoomTapStops(Context context, String text) {
        setString(context, KEY_ZOOM_TAP_STOPS, formatZoomStops(parseZoomTapStops(text)));
    }

    public static boolean isZoomTapStopsActive() {
        return zoomTapStopsPatchApplied && !isPaused() && !getZoomTapStopsList().isEmpty();
    }

    public static int getPhotoQualityPercent() {
        return getIntClamped(KEY_PHOTO_QUALITY, DEFAULT_PHOTO_QUALITY,
                MIN_PHOTO_QUALITY, MAX_PHOTO_QUALITY);
    }

    public static void setPhotoQualityPercent(Context context, int percent) {
        setIntClamped(context, KEY_PHOTO_QUALITY, percent,
                MIN_PHOTO_QUALITY, MAX_PHOTO_QUALITY);
    }

    public static int getVideoBitrateKbps() {
        return getIntClamped(KEY_VIDEO_BITRATE, DEFAULT_VIDEO_BITRATE_KBPS,
                MIN_VIDEO_BITRATE_KBPS, MAX_VIDEO_BITRATE_KBPS);
    }

    public static void setVideoBitrateKbps(Context context, int kbps) {
        setIntClamped(context, KEY_VIDEO_BITRATE, kbps,
                MIN_VIDEO_BITRATE_KBPS, MAX_VIDEO_BITRATE_KBPS);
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
        return isPhotoQualityPatchApplied() && isPhotoQualityOverridden()
                ? getPhotoQualityPercent()
                : stock;
    }

    // ------------------------------------------------------------------
    // Preference helpers
    // ------------------------------------------------------------------

    private static boolean getBool(String key, boolean defaultValue) {
        SharedPreferences preferences = preferences();
        return preferences == null ? defaultValue : preferences.getBoolean(key, defaultValue);
    }

    private static void setBool(Context context, String key, boolean value) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit().putBoolean(key, value).apply();
        }
    }

    private static boolean isActive(boolean applied, String key, boolean defaultValue) {
        return applied && !isPaused() && getBool(key, defaultValue);
    }

    private static int getIntClamped(String key, int defaultValue, int min, int max) {
        SharedPreferences preferences = preferences();
        int value = preferences == null ? defaultValue : preferences.getInt(key, defaultValue);
        return Math.max(min, Math.min(max, value));
    }

    private static void setInt(Context context, String key, int value) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit().putInt(key, value).apply();
        }
    }

    private static void setIntClamped(Context context, String key, int value, int min, int max) {
        setInt(context, key, Math.max(min, Math.min(max, value)));
    }

    private static String getString(String key, String defaultValue) {
        SharedPreferences preferences = preferences();
        return preferences == null ? defaultValue : preferences.getString(key, defaultValue);
    }

    private static void setString(Context context, String key, String value) {
        init(context);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit().putString(key, value).apply();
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
