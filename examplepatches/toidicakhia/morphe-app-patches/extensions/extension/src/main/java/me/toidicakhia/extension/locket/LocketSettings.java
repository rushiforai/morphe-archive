/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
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
package me.toidicakhia.extension.locket;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import me.toidicakhia.extension.locket.camera.LocketAutoSave;
import me.toidicakhia.extension.locket.camera.LocketFilmStyle;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.FeatureBoolSetting;
import me.toidicakhia.extension.locket.settings.FeatureChoiceSetting;
import me.toidicakhia.extension.locket.settings.FeatureHandle;
import me.toidicakhia.extension.locket.settings.FeatureIntSetting;
import me.toidicakhia.extension.locket.settings.FeatureLongSetting;
import me.toidicakhia.extension.locket.settings.FeatureStringSetting;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.settings.BoolSetting;
import me.toidicakhia.extension.shared.settings.IntSetting;
import me.toidicakhia.extension.shared.settings.LongSetting;
import me.toidicakhia.extension.shared.settings.StringSetting;

/**
 * Handles settings for Locket.
 */
public final class LocketSettings {

    public static final String KEY_EXIF_SCRUBBER = "locket_extra_exif_scrubber";
    private static final String LEGACY_KEY_EXIF_SCRUBBER = "exif_scrubber";

    public static final String KEY_LOG_LEVEL = "locket_extra_log_level";
    public static final String KEY_LOG_AUTO_DELETE_HOURS = "locket_extra_log_auto_delete_hours";
    public static final String KEY_CACHE_AUTO_DELETE_HOURS = "locket_extra_cache_auto_delete_hours";
    public static final String KEY_DRAFT_AUTO_DELETE_HOURS = "locket_extra_draft_auto_delete_hours";
    public static final String KEY_AUTO_CLEAN_APP_CACHE = "locket_extra_auto_clean_app_cache";
    public static final String KEY_LAST_AUTO_CLEANUP_MS = "locket_extra_last_auto_cleanup_ms";

    public static final int DEFAULT_LOG_AUTO_DELETE_HOURS = 168;
    public static final int DEFAULT_CACHE_AUTO_DELETE_HOURS = 168;
    public static final int DEFAULT_DRAFT_AUTO_DELETE_HOURS = 0;

    public static final int VIDEO_BITRATE_STEP_KBPS = 50;

    public static final long STOCK_GOLD_ARGB = 0xFFFFB703L;
    public static final String STOCK_GOLD_COLOR = "#FFB703";

    public static final String[][] GOLD_COLOR_OPTIONS = {
        {"#FFB703", "Locket yellow"},
        {"#FFD871", "Light yellow"},
        {"#FF2D65", "Hot pink"},
        {"#19F1FF", "Cyan"},
        {"#88FF6A", "Lime"},
        {"#EAAAFF", "Lavender"},
        {"#FFB800", "Amber"},
        {"#FFFFFF", "White"},
        {"#000000", "Black"},
    };

    // ------------------------------------------------------------------
    // Settings registry: key + default (+ range/choices) defined once per value.
    // ------------------------------------------------------------------

    public static final FeatureBoolSetting EXIF_SCRUBBER =
            new FeatureBoolSetting(KEY_EXIF_SCRUBBER, false, LocketPreferences.PROVIDER, "exifScrubber") {
                @Override
                protected Boolean read(SharedPreferences preferences) {
                    if (!preferences.contains(key()) && preferences.contains(LEGACY_KEY_EXIF_SCRUBBER)) {
                        return preferences.getBoolean(LEGACY_KEY_EXIF_SCRUBBER, defaultValue());
                    }
                    return super.read(preferences);
                }

                @Override
                protected void write(SharedPreferences preferences, Boolean value) {
                    SharedPreferences.Editor editor = preferences.edit();
                    if (value == null) {
                        editor.remove(key());
                    } else {
                        editor.putBoolean(key(), value);
                    }
                    editor.remove(LEGACY_KEY_EXIF_SCRUBBER).apply();
                }
            }.desc(
                    "Removes JPEG metadata and MP4/MOV GPS tags from local upload files. Preserves photo orientation. Applies to subsequent uploads.");
    public static final FeatureBoolSetting ACCOUNT_DATA_EXPORT = new FeatureBoolSetting(
                    "locket_extra_account_data_export", true, LocketPreferences.PROVIDER, "accountDataExport")
            .desc(
                    "Shows Account Data Export in Privacy & Data. Applies after restart; server approval may still be required.");
    public static final FeatureBoolSetting ALL_SHARE_DESTINATIONS = new FeatureBoolSetting(
                    "locket_extra_all_share_destinations", true, LocketPreferences.PROVIDER, "allShareDestinations")
            .desc(
                    "Offers every share destination (WhatsApp, Telegram, Messenger, Line, KakaoTalk, Zalo, Instagram and more) when sharing from History. Applies after restart.");
    public static final FeatureBoolSetting AUTO_SAVE_SENT = new FeatureBoolSetting("locket_extra_auto_save_sent", false,
                    LocketPreferences.PROVIDER, "autoSaveSent")
            .desc("Copies every photo moment you send into DCIM/Locket. Takes effect immediately.");
    public static final FeatureBoolSetting BACK_CAMERA = new FeatureBoolSetting("locket_extra_back_camera", true,
                    LocketPreferences.PROVIDER, "backCamera")
            .desc(
                    "Starts the camera with the rear lens. Turn off to start with the front camera. Applies after restart.");
    public static final FeatureBoolSetting BIOMETRIC_LOCK = new FeatureBoolSetting("locket_extra_biometric_lock", false,
                    LocketPreferences.PROVIDER, "biometricLock")
            .desc(
                    "Asks for fingerprint, face, or device PIN (Android 11+) after the timeout in the background. Requires Android 9+. Takes effect immediately.");
    public static final FeatureBoolSetting BYPASS_RECAPTCHA = new FeatureBoolSetting("locket_extra_bypass_recaptcha",
                    true, LocketPreferences.PROVIDER, "bypassRecaptcha")
            .desc(
                    "Skips client-side reCAPTCHA on supported account and social actions. Applies after restart; server checks may still apply.");
    public static final FeatureBoolSetting CAMERA_BRIGHTNESS_BOOST = new FeatureBoolSetting(
                    "locket_extra_camera_brightness_boost", false, LocketPreferences.PROVIDER, "cameraBrightnessBoost")
            .desc("Raises screen brightness to full while Locket is open. Takes effect immediately.");
    public static final FeatureBoolSetting CAMERA_GRID_OVERLAY = new FeatureBoolSetting(
                    "locket_extra_camera_grid_overlay", false, LocketPreferences.PROVIDER, "cameraGridOverlay")
            .desc("Draws a rule-of-thirds grid over the viewfinder. Takes effect immediately.");
    public static final FeatureBoolSetting CAMERA_ROTATION = new FeatureBoolSetting("locket_extra_camera_rotation",
                    true, LocketPreferences.PROVIDER, "cameraRotation")
            .desc(
                    "Rotates camera controls and captured photo orientation when holding the phone sideways while keeping the screen in portrait. Applies after restart.");
    public static final FeatureBoolSetting CAMERA_TIMER_ENABLED = new FeatureBoolSetting(
                    "locket_extra_camera_timer_enabled", false, LocketPreferences.PROVIDER, "cameraTimer")
            .desc(
                    "Arms the camera self-timer (3s, 5s, or 10s). Tap the shutter to start a cancellable countdown; tap the bottom-left badge to cycle duration or long-press to turn off. Takes effect immediately.");
    public static final FeatureBoolSetting CATCH_UP_DECK = new FeatureBoolSetting("locket_extra_catch_up_deck", true,
                    LocketPreferences.PROVIDER, "catchUpDeck")
            .desc("Shows the Catch Up swipe deck for moments you missed. Applies after restart.");
    public static final FeatureBoolSetting CONFIG_OVERRIDES_ENABLED = new FeatureBoolSetting(
                    "locket_extra_config_overrides_enabled", true, LocketPreferences.PROVIDER, "configEditor")
            .desc(
                    "Applies your edited feature-config values on top of everything else. With none set, stock values are used. Applies after restart.");
    public static final FeatureBoolSetting CUSTOM_CAPTIONS_STUDIO = new FeatureBoolSetting(
                    "locket_extra_custom_captions_studio", true, LocketPreferences.PROVIDER, "customCaptionsStudio")
            .desc("Adds your custom styled captions to the caption picker. Applies after refresh/restart.");
    public static final FeatureBoolSetting CUSTOM_QUICK_REACTIONS_ENABLED = new FeatureBoolSetting(
                    "locket_extra_custom_quick_reactions_enabled", false,
                    LocketPreferences.PROVIDER, "customQuickReactions")
            .desc("Replaces the quick-reaction row with your own emojis. Applies after restart.");
    public static final FeatureBoolSetting DAILY_REMINDER_SILENCER = new FeatureBoolSetting(
                    "locket_extra_daily_reminder_silencer", true, LocketPreferences.PROVIDER, "dailyReminderSilencer")
            .desc("Stops Locket's scheduled daily reminder notifications. Applies after restart.");
    public static final FeatureBoolSetting DISABLE_HAPTICS = new FeatureBoolSetting("locket_extra_disable_haptics",
                    false, LocketPreferences.PROVIDER, "disableHaptics")
            .desc("Turns off vibration feedback on taps and gestures. Takes effect immediately.");
    public static final FeatureBoolSetting DISABLE_HISTORY_ADS = new FeatureBoolSetting(
                    "locket_extra_disable_history_ads", true, LocketPreferences.PROVIDER, "historyAds")
            .desc("Hides sponsored cards in History. Turn off to allow ads. Applies after restart.");
    public static final FeatureBoolSetting DISABLE_TELEMETRY = new FeatureBoolSetting("locket_extra_disable_telemetry",
                    true, LocketPreferences.PROVIDER, "telemetry")
            .desc(
                    "Stops Firebase, Sentry, AppsFlyer and Amplitude analytics. Firebase follows this switch immediately; the other SDKs stay off while the patch is applied.");
    public static final FeatureBoolSetting FAST_CAMERA = new FeatureBoolSetting("locket_extra_fast_camera", true,
                    LocketPreferences.PROVIDER, "fastCamera")
            .desc(
                    "Uses the current preview frame. Turn off for a full photo with focus, exposure and HDR. Applies after restart.");
    public static final FeatureBoolSetting FEATURE_GATES = new FeatureBoolSetting("locket_extra_feature_gates", true,
                    LocketPreferences.PROVIDER, "gold")
            .desc("Forces feature gates on. Applies after refresh/restart.");
    public static final FeatureBoolSetting FILM_BUTTON_ENABLED = new FeatureBoolSetting(
                    "locket_extra_film_button_enabled", false, LocketPreferences.PROVIDER, "cameraFilmStyle")
            .desc(
                    "Shows the small film button in the preview's bottom-left corner. Turning this off hides the button; styles can still be picked here or in Locket Extra. Takes effect immediately.");
    public static final FeatureBoolSetting FILM_TOOLTIP_SHOWN = new FeatureBoolSetting("locket_extra_film_tooltip_shown", false, LocketPreferences.PROVIDER, "cameraFilmStyle");
    public static final FeatureBoolSetting FLASHLIGHT = new FeatureBoolSetting("locket_extra_flashlight", false,
                    LocketPreferences.PROVIDER, "flashlight")
            .desc("Keeps the LED torch on while the camera is open. Takes effect immediately.");
    public static final FeatureBoolSetting FOF_SUGGESTIONS = new FeatureBoolSetting("locket_extra_fof_suggestions",
                    true, LocketPreferences.PROVIDER, "fofSuggestions")
            .desc(
                    "Shows people your friends know in the friends list so you can add new friends. Applies after restart.");
    public static final FeatureBoolSetting FRESHER_CACHE = new FeatureBoolSetting("locket_extra_fresher_cache", true,
                    LocketPreferences.PROVIDER, "fresherCache")
            .desc("Refreshes friends and profiles in 1 hour instead of 1-7 days. Applies after restart.");
    public static final FeatureBoolSetting FULL_RES_AVATAR = new FeatureBoolSetting("locket_extra_full_res_avatar",
                    true, LocketPreferences.PROVIDER, "fullResAvatar")
            .desc("Long-press profile avatars to preview full resolution and save");
    public static final FeatureBoolSetting GHOST_CHAT = new FeatureBoolSetting("locket_extra_ghost_chat", false,
                    LocketPreferences.PROVIDER, "ghostChat")
            .desc("Stops the other person from seeing when you read their messages. Takes effect immediately.");
    public static final FeatureBoolSetting GHOST_LOCKETS = new FeatureBoolSetting("locket_extra_ghost_lockets", false,
                    LocketPreferences.PROVIDER, "ghostLockets")
            .desc("Stops the sender from seeing that you viewed their Locket. Takes effect immediately.");
    public static final BoolSetting GHOST_SHOW_MARK_ICON = new BoolSetting("locket_extra_ghost_show_mark_icon",
                    true, LocketPreferences.PROVIDER)
            .desc(
                    "Shows manual Mark-as-Viewed and Mark-as-Read eye icons while Ghost Mode is active. Takes effect immediately.");
    public static final FeatureBoolSetting GROUPS_HEARTBEAT = new FeatureBoolSetting("locket_extra_groups_heartbeat",
                    true, LocketPreferences.PROVIDER, "groupsHeartbeat")
            .desc("Sets the Groups websocket heartbeat to 5 minutes instead of 30 seconds. Applies after restart.");
    public static final FeatureBoolSetting HIDE_ACCOUNT_DETAILS = new FeatureBoolSetting(
                    "locket_extra_hide_account_details", false, LocketPreferences.PROVIDER, "hideAccountDetails")
            .desc(
                    "Covers your display name, email address, and phone number on the settings screen. Applies immediately.");
    public static final FeatureBoolSetting HIDE_BIRTHDAY_PROMPT = new FeatureBoolSetting(
                    "locket_extra_hide_birthday_prompt", true, LocketPreferences.PROVIDER, "hideBirthdayPrompt")
            .desc(
                    "Stops the automatic \"When is your birthday?\" bottom sheet on app launch while keeping Profile birthday editing. Takes effect immediately.");
    public static final FeatureBoolSetting HIDE_FROM_RECENTS = new FeatureBoolSetting("locket_extra_hide_from_recents",
                    false, LocketPreferences.PROVIDER, "hideFromRecents")
            .desc("Blanks Locket's card in the recents/overview screen. Applies immediately on Android 14+.");
    public static final FeatureBoolSetting HIDE_GOLD_BUTTON = new FeatureBoolSetting("locket_extra_hide_gold_button",
                    true, LocketPreferences.PROVIDER, "hideGoldButton")
            .desc("Hides the Subscribe-to-Gold button in menus. Applies after restart.");
    public static final FeatureBoolSetting HIDE_REFERRAL_POPUPS = new FeatureBoolSetting(
                    "locket_extra_hide_referral_popups", true, LocketPreferences.PROVIDER, "hideReferralPopups")
            .desc("Stops rewarded-referral popups from appearing. Applies after restart.");
    public static final FeatureBoolSetting HIDE_TIPS = new FeatureBoolSetting("locket_extra_hide_tips", true,
                    LocketPreferences.PROVIDER, "hideTips")
            .desc(
                    "Hides caption tips, the username tip, QR discovery tooltips and feature-discovery popups. Applies after restart.");
    public static final FeatureBoolSetting HIDE_UI_CLUTTER = new FeatureBoolSetting("locket_extra_hide_ui_clutter",
                    true, LocketPreferences.PROVIDER, "hideClutter")
            .desc("Hides Gold upsell prompts and History friend-suggestion cards. Applies after restart.");
    public static final FeatureBoolSetting HIGH_REFRESH_RATE = new FeatureBoolSetting("locket_extra_high_refresh_rate",
                    false, LocketPreferences.PROVIDER, "highRefreshRate")
            .desc("Uses the highest display refresh rate while Locket is open. Takes effect immediately.");
    public static final FeatureBoolSetting HISTORY_CACHE_BOOST = new FeatureBoolSetting(
                    "locket_extra_history_cache_boost", true, LocketPreferences.PROVIDER, "historyCacheBoost")
            .desc(
                    "Fetches 48 moments per History page, caches 12 months of journal and batches friend lookups. Applies after restart.");
    public static final FeatureBoolSetting HQ_THUMBNAILS = new FeatureBoolSetting("locket_extra_hq_thumbnails", true,
                    LocketPreferences.PROVIDER, "hqThumbnails")
            .desc("Uploads 1440px JPEG thumbnails at 92% quality instead of WebP. Applies after restart.");
    public static final FeatureBoolSetting KEEP_SCREEN_AWAKE = new FeatureBoolSetting("locket_extra_keep_screen_awake",
                    true, LocketPreferences.PROVIDER, "keepScreenAwake")
            .desc("Keeps the screen on while Locket is open. Takes effect immediately.");
    public static final FeatureBoolSetting LOCATION_SPOOF_ENABLED = new FeatureBoolSetting(
                    "locket_extra_location_spoof_enabled", false, LocketPreferences.PROVIDER, "locationSpoof")
            .desc(
                    "Reports custom coordinates to the weather/location overlays, so weather shows for the spoofed place. Applies after restart.");
    public static final FeatureBoolSetting MIRROR_FRONT = new FeatureBoolSetting("locket_extra_mirror_front", true,
                    LocketPreferences.PROVIDER, "mirrorFront")
            .desc(
                    "Mirrors the front preview and photo. Turn off to keep the camera unmirrored. Applies after restart.");
    public static final FeatureBoolSetting MOMENT_DRAFTS = new FeatureBoolSetting("locket_extra_moment_drafts", true,
                    LocketPreferences.PROVIDER, "momentDrafts")
            .desc("Saves captured moments as drafts so you can edit or send them later. Takes effect immediately.");
    public static final FeatureBoolSetting MOMENT_DRAFTS_SHOW_PILL = new FeatureBoolSetting(
                    "locket_extra_moment_drafts_show_pill", true, LocketPreferences.PROVIDER, "momentDrafts")
            .desc(
                    "Shows a quick-access drafts button on the camera screen when drafts are saved. Takes effect immediately.");
    public static final FeatureBoolSetting MONTHLY_REWIND = new FeatureBoolSetting("locket_extra_monthly_rewind", true,
                    LocketPreferences.PROVIDER, "monthlyRewind")
            .desc(
                    "Keeps the monthly recap window open throughout the month. Applies after restart; recap availability still depends on Locket.");
    public static final FeatureBoolSetting MOTION_PHOTO_VIDEO = new FeatureBoolSetting(
                    "locket_extra_motion_photo_video", false, LocketPreferences.PROVIDER, "motionPhotoVideo")
            .desc(
                    "Extracts the embedded video from a gallery motion (live) photo and sends it through the video pipeline instead of a still photo. Requires the gallery videos patch. Applies to subsequent picks.");
    public static final FeatureBoolSetting NOTIFICATION_SHIELD = new FeatureBoolSetting(
                    "locket_extra_notification_shield", false, LocketPreferences.PROVIDER, "notificationShield")
            .desc(
                    "Silences push notifications (no sender or message previews) while on; widget updates pause too. Takes effect immediately.");
    public static final BoolSetting PAUSED = new BoolSetting("locket_extra_paused", false, LocketPreferences.PROVIDER)
            .desc("Skips runtime hooks. Applies after refresh/restart.");
    public static final FeatureBoolSetting PHOTO_NO_CROP = new FeatureBoolSetting("locket_extra_photo_no_crop", false,
                    LocketPreferences.PROVIDER, "photoNoCrop")
            .desc(
                    "Keeps the full portrait/landscape gallery photo inside a 1:1 blurred backdrop instead of the square centre-crop. Applies after confirming the crop screen.");
    public static final FeatureBoolSetting PRIVACY_CHOICES = new FeatureBoolSetting("locket_extra_privacy_choices",
                    true, LocketPreferences.PROVIDER, "privacyChoices")
            .desc("Shows the Privacy Choices row in Locket settings. Applies after restart.");
    public static final FeatureBoolSetting QR_SCANNER = new FeatureBoolSetting("locket_extra_qr_scanner", true,
                    LocketPreferences.PROVIDER, "qrScanner")
            .desc("Enables the camera QR scanner and your profile QR sheet. Applies after restart.");
    public static final FeatureBoolSetting RAISE_FRIEND_LIMIT = new FeatureBoolSetting(
                    "locket_extra_raise_friend_limit", true, LocketPreferences.PROVIDER, "raiseFriendLimit")
            .desc(
                    "Raises the client-side friend cap from 20 to 1000. The server limit may still apply. Applies after restart.");
    public static final FeatureBoolSetting RECORD_VIDEO = new FeatureBoolSetting("locket_extra_record_video", true,
                    LocketPreferences.PROVIDER, "recordVideo")
            .desc("Shows the video camera mode and records videos, up to the max recording time below. Applies after restart.");
    public static final FeatureBoolSetting REMOVE_SHARE_WATERMARKS = new FeatureBoolSetting(
                    "locket_extra_remove_share_watermarks", true, LocketPreferences.PROVIDER, "removeShareWatermarks")
            .desc("Strips Locket overlays when sharing images. Takes effect immediately.");
    public static final FeatureBoolSetting SCREENSHOT_PRIVACY = new FeatureBoolSetting(
                    "locket_extra_screenshot_privacy", true, LocketPreferences.PROVIDER, "screenshotPrivacy")
            .desc("Allows screenshots and screen recording. Applies immediately.");
    public static final FeatureBoolSetting STORE_REVIEW_SILENCER = new FeatureBoolSetting(
                    "locket_extra_store_review_silencer", true, LocketPreferences.PROVIDER, "storeReviewSilencer")
            .desc("Stops Locket asking you to review it on the Play Store. Applies after restart.");
    public static final FeatureBoolSetting STREAK_SILENCER = new FeatureBoolSetting("locket_extra_streak_silencer",
                    false, LocketPreferences.PROVIDER, "streakSilencer")
            .desc("Silences daily streak reminder nudges. Applies after restart.");
    public static final FeatureBoolSetting STREAK_SPOOF_ENABLED = new FeatureBoolSetting(
                    "locket_extra_streak_spoof_enabled", false, LocketPreferences.PROVIDER, "streakSpoof")
            .desc("Shows a custom streak count instead of the real one. Applies to streaks fetched after the change.");
    public static final FeatureBoolSetting TIME_SPOOF_ENABLED = new FeatureBoolSetting(
                    "locket_extra_time_spoof_enabled", false, LocketPreferences.PROVIDER, "timeSpoof")
            .desc(
                    "Freezes the app clock at a custom date/time for time-based overlays. Applies after restart; may affect cache timing.");
    public static final FeatureBoolSetting ULTRAWIDE_CAMERA = new FeatureBoolSetting("locket_extra_ultrawide_camera",
                    true, LocketPreferences.PROVIDER, "ultrawideCamera")
            .desc("Enables the standalone ultrawide lens mode where the device offers one. Applies after restart.");
    public static final FeatureBoolSetting UNLOCK_ALL_GATED = new FeatureBoolSetting("locket_extra_unlock_all_gated",
                    false, LocketPreferences.PROVIDER, "unlockAllGated")
            .desc(
                    "Turns on every switched-off feature gate in the app config, including gates added by future updates. Ads/telemetry keys are skipped and specific toggles below still win. Applies after refresh/restart.");
    public static final FeatureBoolSetting UNLOCK_ALL_OVERLAYS = new FeatureBoolSetting(
                    "locket_extra_unlock_all_overlays", true, LocketPreferences.PROVIDER, "unlockAllOverlays")
            .desc(
                    "Enables every caption overlay kind (polls, weather, location, review, streak, star sign and more). Applies after restart.");
    public static final FeatureBoolSetting UNLOCK_GOLD = new FeatureBoolSetting("locket_extra_unlock_gold", true,
                    LocketPreferences.PROVIDER, "gold")
            .desc("Treats this account as Gold. Applies after refresh/restart.");
    public static final FeatureBoolSetting UNLOCK_SOCIAL = new FeatureBoolSetting("locket_extra_unlock_social", true,
                    LocketPreferences.PROVIDER, "unlockSocial")
            .desc("Enables Groups chat and creation, Rollcall and Birthday frames. Applies after restart.");
    public static final FeatureBoolSetting UNSEND_MESSAGE = new FeatureBoolSetting("locket_extra_unsend_message", true,
                    LocketPreferences.PROVIDER, "unsendMessage")
            .desc(
                    "Shows Undo Send for your own chat messages within 24 hours. Turn off to hide it. Applies after restart.");
    public static final FeatureBoolSetting UPLOAD_DEBUG = new FeatureBoolSetting("locket_extra_upload_debug", false,
                    LocketPreferences.PROVIDER, "uploadDebug")
            .desc("Shows the size of the file being uploaded as a toast and in logcat. Applies immediately.");
    public static final FeatureBoolSetting UPLOAD_FAILURE_NOTIFICATIONS = new FeatureBoolSetting(
                    "locket_extra_upload_failure_notifications", true,
                    LocketPreferences.PROVIDER, "uploadFailureNotifications")
            .desc("Notifies you when a moment upload fails. Applies after restart.");
    public static final FeatureBoolSetting USERNAME_SUGGESTIONS = new FeatureBoolSetting(
                    "locket_extra_username_suggestions", true, LocketPreferences.PROVIDER, "usernameSuggestions")
            .desc("Shows username suggestions while claiming a username. Applies after restart.");
    public static final FeatureBoolSetting VIDEO_NO_CROP = new FeatureBoolSetting("locket_extra_video_no_crop", false,
                    LocketPreferences.PROVIDER, "videoCrop")
            .desc(
                    "Fits portrait/landscape videos inside the square upload instead of centre-cropping them. Applies to subsequent uploads.");
    public static final FeatureBoolSetting VOLUME_ZOOM = new FeatureBoolSetting("locket_extra_volume_zoom", false,
                    LocketPreferences.PROVIDER, "volumeZoom")
            .desc("Volume up/down step zoom stops while the camera is open. Takes effect immediately.");
    public static final FeatureBoolSetting WIDGET_HIDE_BADGES = new FeatureBoolSetting(
                    "locket_extra_widget_hide_badges", true, LocketPreferences.PROVIDER, "customWidget")
            .desc("Hides badge and streak overlays on the home screen widget.");
    public static final FeatureBoolSetting WIDGET_HIDE_CAPTIONS = new FeatureBoolSetting(
                    "locket_extra_widget_hide_captions", true, LocketPreferences.PROVIDER, "customWidget")
            .desc("Hides caption text overlays on the home screen widget.");
    public static final FeatureBoolSetting WIDGET_HIDE_FRAME = new FeatureBoolSetting("locket_extra_widget_hide_frame",
                    false, LocketPreferences.PROVIDER, "customWidget")
            .desc("Hides decorative frames on the home screen widget.");
    public static final FeatureBoolSetting WIDGET_HIDE_SENDER_AVATAR = new FeatureBoolSetting(
                    "locket_extra_widget_hide_sender_avatar", false, LocketPreferences.PROVIDER, "customWidget")
            .desc("Hides the sender profile avatar on the home screen widget.");
    public static final FeatureBoolSetting WIDGET_PRIVACY_BLUR = new FeatureBoolSetting(
                    "locket_extra_widget_privacy_blur", false, LocketPreferences.PROVIDER, "customWidget")
            .desc("Blurs widget photos on the home screen until opened.");
    public static final FeatureBoolSetting YEAR_OF_HORSE_ICON = new FeatureBoolSetting(
                    "locket_extra_year_of_horse_icon", true, LocketPreferences.PROVIDER, "yearOfHorseIcon")
            .desc("Enables the seasonal Year of the Horse app icon. Applies after restart.");

    public static final FeatureIntSetting PHOTO_QUALITY = new FeatureIntSetting("locket_extra_photo_quality", 80, 50,
                    100, LocketPreferences.PROVIDER, "photoQuality")
            .describe(percent ->
                    percent + "%. Full-photo quality; lower is smaller and faster. Applies to the next photo.");
    public static final FeatureIntSetting VIDEO_BITRATE = new FeatureIntSetting("locket_extra_video_bitrate", 1000, 600,
                    1200, LocketPreferences.PROVIDER, "recordVideo")
            .describe(kbps ->
                    kbps + " kbps. Higher keeps more detail but uploads a larger file. Applies to the next video.");
    public static final FeatureIntSetting WIDGET_REFRESH_MINUTES = new FeatureIntSetting(
                    "locket_extra_widget_refresh_minutes", 8, 1, 60, LocketPreferences.PROVIDER, "widgetRefresh")
            .describe(minutes -> minutes + (minutes == 1 ? " minute" : " minutes") + ". Applies after restart.");
    public static final FeatureIntSetting WIDGET_BLUR_STRENGTH = new FeatureIntSetting(
                    "locket_extra_widget_blur_strength", 70, 20, 100, LocketPreferences.PROVIDER, "customWidget")
            .describe(strength -> strength <= 55
                    ? "Light (" + strength + "%)"
                    : strength <= 82 ? "Medium (" + strength + "%)" : "Heavy (" + strength + "%)");
    public static final FeatureIntSetting MAX_VIDEO_LENGTH_SECONDS = new FeatureIntSetting(
                    "locket_extra_max_video_length_seconds", 60, 1, 60, LocketPreferences.PROVIDER, "recordVideo")
            .describe(seconds ->
                    seconds + " seconds. Recordings stop at this length. Applies to the next video you record.");
    public static final FeatureIntSetting STREAK_SPOOF_DAYS = new FeatureIntSetting("locket_extra_streak_spoof_days", 0,
                    0, 36500, LocketPreferences.PROVIDER, "streakSpoof")
            .describe(days -> days > 0 ? days + " days" : "Real streak");
    public static final FeatureIntSetting BIOMETRIC_TIMEOUT = new FeatureIntSetting(
                    "locket_extra_biometric_timeout_sec", 60, LocketPreferences.PROVIDER, "biometricLock")
            .describe(seconds -> seconds <= 0
                    ? "Immediately"
                    : seconds < 60 ? seconds + " seconds" : seconds == 60 ? "1 minute" : (seconds / 60) + " minutes");
    public static final FeatureChoiceSetting<Integer> VIDEO_SIZE = new FeatureChoiceSetting<>("locket_extra_video_size",
                    0, LocketPreferences.PROVIDER, "videoCrop", 0, 720, 576, 480, 368, 256, 176)
            .describe(size -> size <= 0
                    ? "Auto (fit 6 MiB). Applies to the next video."
                    : size + "x" + size + ". Applies to the next video.");
    public static final FeatureChoiceSetting<Integer> TIMER_SECONDS = new FeatureChoiceSetting<>("locket_extra_timer_seconds", 3, LocketPreferences.PROVIDER, "cameraTimer", 3, 5, 10);
    public static final FeatureLongSetting TIME_SPOOF_MILLIS = new FeatureLongSetting("locket_extra_time_spoof_millis",
                    0L, LocketPreferences.PROVIDER, "timeSpoof")
            .describe(millis -> millis <= 0
                    ? "Not set"
                    : new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US)
                            .format(new java.util.Date(millis)));
    public static final FeatureStringSetting GOLD_COLOR = new FeatureStringSetting("locket_extra_gold_color",
                    STOCK_GOLD_COLOR, LocketPreferences.PROVIDER, "goldColor")
            .describe(color -> {
                String upper = color == null ? "" : color.toUpperCase(java.util.Locale.US);
                for (String[] option : GOLD_COLOR_OPTIONS) {
                    if (option[0].equals(upper)) {
                        return option[1] + ". Applies after restart.";
                    }
                }
                return "Locket yellow. Applies after restart.";
            });
    public static final FeatureStringSetting CAMERA_FILM_STYLE = new FeatureStringSetting(
                    "locket_extra_camera_film_style", LocketFilmStyle.ORIGINAL_ID,
                    LocketPreferences.PROVIDER, "cameraFilmStyle")
            .describe(id -> LocketFilmStyle.labelFor(id));
    public static final FeatureStringSetting CUSTOM_CAPTIONS_SPEC = new FeatureStringSetting("locket_extra_custom_captions_spec", "", LocketPreferences.PROVIDER, "customCaptionsStudio");
    public static final FeatureStringSetting DEFAULT_REACTION = new FeatureStringSetting(
                    "locket_extra_default_reaction", "", LocketPreferences.PROVIDER, "defaultReaction")
            .describe(emoji -> emoji == null || emoji.isEmpty() ? "Locket's order" : emoji);
    public static final FeatureStringSetting CUSTOM_FONT = new FeatureStringSetting("locket_extra_custom_font", "",
                    LocketPreferences.PROVIDER, "customFont")
            .describe(family -> family == null || family.isEmpty() ? "System" : family);
    public static final FeatureStringSetting CUSTOM_QUICK_REACTIONS = new FeatureStringSetting("locket_extra_custom_quick_reactions", "", LocketPreferences.PROVIDER, "customQuickReactions");
    public static final FeatureStringSetting ZOOM_TAP_STOPS = new FeatureStringSetting("locket_extra_zoom_tap_stops", "0.5,1,2,3", LocketPreferences.PROVIDER, "zoomTapStops");
    public static final FeatureStringSetting CONFIG_OVERRIDES = new FeatureStringSetting("locket_extra_config_overrides", null, LocketPreferences.PROVIDER, "configEditor");
    public static final FeatureStringSetting SPOOF_LATITUDE = new FeatureStringSetting("locket_extra_spoof_latitude", "", LocketPreferences.PROVIDER, "locationSpoof");
    public static final FeatureStringSetting SPOOF_LONGITUDE = new FeatureStringSetting("locket_extra_spoof_longitude", "", LocketPreferences.PROVIDER, "locationSpoof");

    public static final FeatureBoolSetting OLED_BLACK = new FeatureBoolSetting("locket_extra_oled_black", false,
                    LocketPreferences.PROVIDER, "oledBlack")
            .desc(
                    "Uses pure #000000 black backgrounds on dark surfaces and system bars for OLED displays. Applies after restart.");
    public static final FeatureBoolSetting QUICK_SNAP = new FeatureBoolSetting("locket_extra_quick_snap", false,
                    LocketPreferences.PROVIDER, "quickSnap")
            .desc(
                    "Pressing the shutter button immediately sends the Locket without stopping on the review screen. Takes effect immediately.");
    public static final FeatureBoolSetting FRIEND_NICKNAMES_ENABLED = new FeatureBoolSetting(
                    "locket_extra_friend_nicknames_enabled", true, LocketPreferences.PROVIDER, "friendNickname")
            .desc("Replaces friend display names with custom nicknames you set. Takes effect immediately.");
    public static final FeatureBoolSetting FRIEND_LAST_SEND_ENABLED = new FeatureBoolSetting(
                    "locket_extra_friend_last_send_enabled", true, LocketPreferences.PROVIDER, "friendLastSend")
            .desc(
                    "Tracks and displays the date and relative time ago of each friend's latest Locket. Takes effect immediately.");
    public static final FeatureBoolSetting DATA_SAVER = new FeatureBoolSetting("locket_extra_data_saver", false,
                    LocketPreferences.PROVIDER, "dataSaver")
            .desc(
                    "Lowers outgoing upload thumbnail size and quality to save mobile data. Overrides HQ Thumbnails while on. Applies after restart.");
    public static final FeatureBoolSetting WIDGET_PAUSE_NIGHT = new FeatureBoolSetting(
                    "locket_extra_widget_pause_night", false, LocketPreferences.PROVIDER, "widgetRefresh")
            .desc("Pauses widget refreshes during your sleep hours window. Takes effect immediately.");
    public static final FeatureBoolSetting WIDGET_PAUSE_LOW_BATTERY = new FeatureBoolSetting(
                    "locket_extra_widget_pause_low_battery", false, LocketPreferences.PROVIDER, "widgetRefresh")
            .desc(
                    "Pauses widget refreshes at or below the chosen battery percentage or while Power Saver is on. Takes effect immediately.");
    public static final FeatureIntSetting WIDGET_NIGHT_START_HOUR = new FeatureIntSetting(
                    "locket_extra_widget_night_start_hour", 23, 0, 23, LocketPreferences.PROVIDER, "widgetRefresh")
            .describe(hour -> hour + ":00. Start of the nightly pause window.");
    public static final FeatureIntSetting WIDGET_NIGHT_END_HOUR = new FeatureIntSetting(
                    "locket_extra_widget_night_end_hour", 6, 0, 23, LocketPreferences.PROVIDER, "widgetRefresh")
            .describe(hour -> hour + ":00. End of the nightly pause window.");
    public static final FeatureIntSetting WIDGET_LOW_BATTERY_PCT = new FeatureIntSetting(
                    "locket_extra_widget_low_battery_pct", 15, 5, 50, LocketPreferences.PROVIDER, "widgetRefresh")
            .describe(percent -> percent + "%. Pause widget refreshes at or below this battery level.");
    public static final FeatureStringSetting FRIEND_NICKNAMES = new FeatureStringSetting("locket_extra_friend_nicknames", "{}", LocketPreferences.PROVIDER, "friendNickname");
    public static final FeatureStringSetting FRIEND_LAST_SEND = new FeatureStringSetting("locket_extra_friend_last_send", "{}", LocketPreferences.PROVIDER, "friendLastSend");
    public static final FeatureBoolSetting VIP_AUTO_SAVE = new FeatureBoolSetting("locket_extra_vip_auto_save", false,
                    LocketPreferences.PROVIDER, "vipAutoSave")
            .desc(
                    "Automatically saves incoming photos and videos from starred VIP friends to your chosen folder. Takes effect immediately.");
    public static final FeatureStringSetting VIP_SAVE_BASE_DIR = new FeatureStringSetting(
                    "locket_extra_vip_save_base_dir", "Pictures/Locket", LocketPreferences.PROVIDER, "vipAutoSave")
            .describe(dir -> dir == null || dir.trim().isEmpty() ? "Pictures/Locket" : dir.trim());
    public static final FeatureBoolSetting VIP_PER_PERSON_SUBFOLDER = new FeatureBoolSetting(
                    "locket_extra_vip_per_person_subfolder", true, LocketPreferences.PROVIDER, "vipAutoSave")
            .desc(
                    "Saves each VIP friend's moments into their own subfolder (e.g., Pictures/image/Lmao). Takes effect immediately.");
    public static final FeatureBoolSetting HISTORY_SEARCH_BOOKMARKS = new FeatureBoolSetting(
                    "locket_extra_history_search_bookmarks", true, LocketPreferences.PROVIDER, "historySearchBookmarks")
            .desc("Enables live History Search & Filters and the offline Bookmarks Vault. Takes effect immediately.");
    public static final FeatureBoolSetting QUICK_ACTION_PILL = new FeatureBoolSetting("locket_extra_quick_action_pill",
                    true, LocketPreferences.PROVIDER, "historyBridge")
            .desc(
                    "Shows the floating quick-action pill on Viewfinder (Bookmark, Search) and History (Bookmark, Search, Add to VIP). Takes effect immediately.");
    public static final FeatureBoolSetting PILL_SHOW_BOOKMARK = new FeatureBoolSetting(
                    "locket_extra_pill_show_bookmark", true, LocketPreferences.PROVIDER, "historySearchBookmarks")
            .desc("Shows the Bookmark icon in the floating quick-action pill. Takes effect immediately.");
    public static final FeatureBoolSetting PILL_SHOW_SEARCH = new FeatureBoolSetting("locket_extra_pill_show_search",
                    true, LocketPreferences.PROVIDER, "historySearchBookmarks")
            .desc("Shows the Search icon in the floating quick-action pill. Takes effect immediately.");
    public static final FeatureBoolSetting PILL_SHOW_VIP = new FeatureBoolSetting("locket_extra_pill_show_vip", true,
                    LocketPreferences.PROVIDER, "vipAutoSave")
            .desc("Shows the Add to VIP icon in the History floating quick-action pill. Takes effect immediately.");
    public static final FeatureBoolSetting VIEWFINDER_ICONS_VISIBLE = new FeatureBoolSetting(
                    "locket_extra_viewfinder_icons_visible", true, LocketPreferences.PROVIDER, "viewfinderDrawer")
            .desc("Shows the collapsible viewfinder tools drawer on the camera screen. Takes effect immediately.");
    public static final FeatureBoolSetting DRAWER_SHOW_GRID = new FeatureBoolSetting("locket_extra_drawer_show_grid",
                    true, LocketPreferences.PROVIDER, "viewfinderDrawer")
            .desc("Shows the composition grid toggle inside the viewfinder drawer. Takes effect immediately.");
    public static final FeatureBoolSetting DRAWER_SHOW_TIMER = new FeatureBoolSetting("locket_extra_drawer_show_timer",
                    true, LocketPreferences.PROVIDER, "viewfinderDrawer")
            .desc("Shows the countdown timer tool inside the viewfinder drawer. Takes effect immediately.");
    public static final FeatureBoolSetting DRAWER_SHOW_DRAFTS = new FeatureBoolSetting(
                    "locket_extra_drawer_show_drafts", true, LocketPreferences.PROVIDER, "viewfinderDrawer")
            .desc("Shows the drafts shortcut inside the viewfinder drawer. Takes effect immediately.");
    public static final FeatureBoolSetting ALWAYS_ON_FLASH = new FeatureBoolSetting("locket_extra_always_on_flash",
                    true, LocketPreferences.PROVIDER, "alwaysOnFlash")
            .desc(
                    "Hold the viewfinder flash icon to latch continuous LED torch (rear) or screen brightness boost (front). Takes effect immediately.");
    public static final FeatureIntSetting TORCH_HOLD_DELAY_MS = new FeatureIntSetting(
                    "locket_extra_torch_hold_delay_ms", 350, 200, 1000, LocketPreferences.PROVIDER, "alwaysOnFlash")
            .describe(ms -> ms + " ms. Hold duration on the flash icon to toggle always-on torch.");
    public static final FeatureBoolSetting TORCH_AUTO_OFF_AFTER_CAPTURE = new FeatureBoolSetting(
                    "locket_extra_torch_auto_off_after_capture", false, LocketPreferences.PROVIDER, "alwaysOnFlash")
            .desc("Turns off always-on torch automatically after taking a photo. Takes effect immediately.");
    public static final FeatureBoolSetting TORCH_FRONT_BRIGHTNESS_BOOST = new FeatureBoolSetting(
                    "locket_extra_torch_front_brightness_boost", true, LocketPreferences.PROVIDER, "alwaysOnFlash")
            .desc("Raises screen brightness to 100% when holding flash on the front camera. Takes effect immediately.");

    public static final StringSetting LOG_LEVEL =
            new StringSetting(KEY_LOG_LEVEL, LocketLogger.LEVEL_NORMAL, LocketPreferences.PROVIDER);
    public static final IntSetting LOG_AUTO_DELETE_HOURS =
            new IntSetting(KEY_LOG_AUTO_DELETE_HOURS, DEFAULT_LOG_AUTO_DELETE_HOURS, LocketPreferences.PROVIDER);
    public static final IntSetting CACHE_AUTO_DELETE_HOURS =
            new IntSetting(KEY_CACHE_AUTO_DELETE_HOURS, DEFAULT_CACHE_AUTO_DELETE_HOURS, LocketPreferences.PROVIDER);
    public static final IntSetting DRAFT_AUTO_DELETE_HOURS =
            new IntSetting(KEY_DRAFT_AUTO_DELETE_HOURS, DEFAULT_DRAFT_AUTO_DELETE_HOURS, LocketPreferences.PROVIDER);
    public static final BoolSetting AUTO_CLEAN_APP_CACHE =
            new BoolSetting(KEY_AUTO_CLEAN_APP_CACHE, false, LocketPreferences.PROVIDER);
    public static final LongSetting LAST_AUTO_CLEANUP_MS =
            new LongSetting(KEY_LAST_AUTO_CLEANUP_MS, 0L, LocketPreferences.PROVIDER);

    private static volatile Map<String, String> lastSnapshot;
    static volatile Boolean pausedOverrideForTest;

    // ------------------------------------------------------------------
    // Applied-feature registry: feature id -> patch-applied flag.
    // The named mark*/is*PatchApplied methods below are compatibility
    // shims over this set (patched bytecode calls them by name).
    // ------------------------------------------------------------------

    // Features asked about at feature level: pure behaviour patches with no
    // setting of their own, plus CUSTOM_WIDGET whose settings (the hide-*
    // toggles, blur strength) have no master toggle. The id string lives
    // only in these declarations.
    public static final FeatureHandle COMPACT_PREVIEW = new FeatureHandle("compactPreview");
    public static final FeatureHandle CUSTOM_WIDGET = new FeatureHandle("customWidget");
    public static final FeatureHandle EMAIL_LOGIN = new FeatureHandle("emailLogin");
    public static final FeatureHandle GOLD_BADGE = new FeatureHandle("goldBadge");
    public static final FeatureHandle HISTORY_REACTION = new FeatureHandle("historyReaction");
    public static final FeatureHandle KEEP_HOLIDAY_CAPTIONS = new FeatureHandle("keepHolidayCaptions");
    public static final FeatureHandle MUSIC_CAPTION = new FeatureHandle("musicCaption");
    public static final FeatureHandle PHOTO_RESOLUTION = new FeatureHandle("photoResolution");
    public static final FeatureHandle PRESET_CAPTIONS = new FeatureHandle("presetCaptions");
    public static final FeatureHandle REMOTE_CONFIG_EXPLORER = new FeatureHandle("remoteConfigExplorer");
    public static final FeatureHandle SILENT_SHUTTER = new FeatureHandle("silentShutter");
    public static final FeatureHandle UNSEND_ANY_MESSAGE = new FeatureHandle("unsendAnyMessage");
    public static final FeatureHandle CACHE_CLEANER = new FeatureHandle("cacheCleaner");

    private static final Set<String> APPLIED_FEATURES = Collections.synchronizedSet(new HashSet<String>());

    public static void markApplied(String featureId) {
        if (featureId != null) {
            APPLIED_FEATURES.add(featureId);
        }
    }

    public static boolean isApplied(String featureId) {
        return featureId != null && APPLIED_FEATURES.contains(featureId);
    }

    public static void unmarkApplied(String featureId) {
        if (featureId != null) {
            APPLIED_FEATURES.remove(featureId);
        }
    }

    private static final AtomicBoolean historyReactionPending = new AtomicBoolean(false);

    private static volatile boolean latestFrontFacing;
    private static volatile boolean latestFrontFacingKnown;

    private LocketSettings() {}

    /**
     * Kept for patched bytecode, which calls this by name; delegates to {@link LocketPreferences}.
     */
    public static void init(Context context) {
        LocketPreferences.init(context);
        LocketLogger.setLevel(getLogLevel());
    }

    // ------------------------------------------------------------------
    // Patch-applied flags
    // ------------------------------------------------------------------

    public static void markGoldPatchApplied() {
        markApplied("gold");
    }

    public static void markUnlockSocialPatchApplied() {
        markApplied("unlockSocial");
    }

    public static void markHideFromRecentsPatchApplied() {
        markApplied("hideFromRecents");
    }

    public static void markHideClutterPatchApplied() {
        markApplied("hideClutter");
    }

    public static void markStreakSilencerPatchApplied() {
        markApplied("streakSilencer");
    }

    public static void markAccountDataExportPatchApplied() {
        markApplied("accountDataExport");
    }

    public static void markMonthlyRewindPatchApplied() {
        markApplied("monthlyRewind");
    }

    public static void markBypassRecaptchaPatchApplied() {
        markApplied("bypassRecaptcha");
    }

    public static void markCatchUpDeckPatchApplied() {
        markApplied("catchUpDeck");
    }

    public static void markPrivacyChoicesPatchApplied() {
        markApplied("privacyChoices");
    }

    public static void markRaiseFriendLimitPatchApplied() {
        markApplied("raiseFriendLimit");
    }

    public static void markUsernameSuggestionsPatchApplied() {
        markApplied("usernameSuggestions");
    }

    public static void markUltrawideCameraPatchApplied() {
        markApplied("ultrawideCamera");
    }

    public static void markYearOfHorseIconPatchApplied() {
        markApplied("yearOfHorseIcon");
    }

    public static void markUploadFailureNotificationsPatchApplied() {
        markApplied("uploadFailureNotifications");
    }

    public static void markHqThumbnailsPatchApplied() {
        markApplied("hqThumbnails");
    }

    public static void markHistoryCacheBoostPatchApplied() {
        markApplied("historyCacheBoost");
    }

    public static void markHideTipsPatchApplied() {
        markApplied("hideTips");
    }

    public static void markDailyReminderSilencerPatchApplied() {
        markApplied("dailyReminderSilencer");
    }

    public static void markStoreReviewSilencerPatchApplied() {
        markApplied("storeReviewSilencer");
    }

    public static void markFofSuggestionsPatchApplied() {
        markApplied("fofSuggestions");
    }

    public static void markCustomQuickReactionsPatchApplied() {
        markApplied("customQuickReactions");
    }

    public static void markUnlockAllOverlaysPatchApplied() {
        markApplied("unlockAllOverlays");
    }

    public static void markHideReferralPopupsPatchApplied() {
        markApplied("hideReferralPopups");
    }

    public static void markHideBirthdayPromptPatchApplied() {
        markApplied("hideBirthdayPrompt");
    }

    public static void markHideGoldButtonPatchApplied() {
        markApplied("hideGoldButton");
    }

    public static void markAllShareDestinationsPatchApplied() {
        markApplied("allShareDestinations");
    }

    public static void markFresherCachePatchApplied() {
        markApplied("fresherCache");
    }

    public static void markCameraRotationPatchApplied() {
        markApplied("cameraRotation");
    }

    public static void markGroupsHeartbeatPatchApplied() {
        markApplied("groupsHeartbeat");
    }

    public static void markRemoteConfigExplorerPatchApplied() {
        REMOTE_CONFIG_EXPLORER.markApplied();
    }

    public static void markAutoSaveSentPatchApplied() {
        markApplied("autoSaveSent");
    }

    public static void markBiometricLockPatchApplied() {
        markApplied("biometricLock");
    }

    public static void markZoomTapStopsPatchApplied() {
        markApplied("zoomTapStops");
    }

    public static void markVolumeZoomPatchApplied() {
        markApplied("volumeZoom");
    }

    public static void markFlashlightPatchApplied() {
        markApplied("flashlight");
    }

    public static void markNotificationShieldPatchApplied() {
        markApplied("notificationShield");
    }

    public static void markFastCameraPatchApplied() {
        markApplied("fastCamera");
    }

    public static void markKeepScreenAwakePatchApplied() {
        markApplied("keepScreenAwake");
    }

    public static void markDisableHapticsPatchApplied() {
        markApplied("disableHaptics");
    }

    public static void markHighRefreshRatePatchApplied() {
        markApplied("highRefreshRate");
    }

    public static void markCameraBrightnessBoostPatchApplied() {
        markApplied("cameraBrightnessBoost");
    }

    public static void markCameraGridOverlayPatchApplied() {
        markApplied("cameraGridOverlay");
    }

    public static void markCompactPreviewPatchApplied() {
        COMPACT_PREVIEW.markApplied();
    }

    public static void markRemoveShareWatermarksPatchApplied() {
        markApplied("removeShareWatermarks");
    }

    public static void markBackCameraPatchApplied() {
        markApplied("backCamera");
    }

    public static void markRecordVideoPatchApplied() {
        markApplied("recordVideo");
    }

    public static void markPhotoQualityPatchApplied() {
        markApplied("photoQuality");
    }

    public static void markSilentShutterPatchApplied() {
        SILENT_SHUTTER.markApplied();
    }

    public static void markPhotoResolutionPatchApplied() {
        PHOTO_RESOLUTION.markApplied();
    }

    public static void markMusicCaptionPatchApplied() {
        MUSIC_CAPTION.markApplied();
    }

    public static void markUnsendAnyMessagePatchApplied() {
        UNSEND_ANY_MESSAGE.markApplied();
    }

    public static void markEmailLoginPatchApplied() {
        EMAIL_LOGIN.markApplied();
    }

    public static void markPresetCaptionsPatchApplied() {
        PRESET_CAPTIONS.markApplied();
    }

    public static void markKeepHolidayCaptionsPatchApplied() {
        KEEP_HOLIDAY_CAPTIONS.markApplied();
    }

    public static void markHistoryReactionPatchApplied() {
        HISTORY_REACTION.markApplied();
    }

    public static void markGoldBadgePatchApplied() {
        GOLD_BADGE.markApplied();
    }

    public static void markGoldColorPatchApplied() {
        markApplied("goldColor");
    }

    public static void markWidgetRefreshPatchApplied() {
        markApplied("widgetRefresh");
    }

    public static void markVideoCropPatchApplied() {
        markApplied("videoCrop");
    }

    public static void markPhotoNoCropPatchApplied() {
        markApplied("photoNoCrop");
    }

    public static void markMotionPhotoVideoPatchApplied() {
        markApplied("motionPhotoVideo");
    }

    public static void markCameraFilmStylePatchApplied() {
        markApplied("cameraFilmStyle");
    }

    public static void markStreakSpoofPatchApplied() {
        markApplied("streakSpoof");
    }

    public static void markLocationSpoofPatchApplied() {
        markApplied("locationSpoof");
    }

    public static void markTimeSpoofPatchApplied() {
        markApplied("timeSpoof");
    }

    public static void markCameraTimerPatchApplied() {
        markApplied("cameraTimer");
    }

    public static void markHideAccountDetailsPatchApplied() {
        markApplied("hideAccountDetails");
    }

    public static void markConfigEditorPatchApplied() {
        markApplied("configEditor");
    }

    public static void markUnlockAllGatedPatchApplied() {
        markApplied("unlockAllGated");
    }

    public static void markTelemetryPatchApplied() {
        markApplied("telemetry");
    }

    public static void markHistoryAdsPatchApplied() {
        markApplied("historyAds");
    }

    public static void markUnsendMessagePatchApplied() {
        markApplied("unsendMessage");
    }

    public static void markGhostChatPatchApplied() {
        markApplied("ghostChat");
    }

    public static void markGhostLocketsPatchApplied() {
        markApplied("ghostLockets");
    }

    public static void markScreenshotPrivacyPatchApplied() {
        markApplied("screenshotPrivacy");
    }

    public static void markQrScannerPatchApplied() {
        markApplied("qrScanner");
    }

    public static void markUploadDebugPatchApplied() {
        markApplied("uploadDebug");
    }

    public static void markMirrorFrontPatchApplied() {
        markApplied("mirrorFront");
    }

    public static void markDefaultReactionPatchApplied() {
        markApplied("defaultReaction");
    }

    public static void markCustomFontPatchApplied() {
        markApplied("customFont");
    }

    public static void markExifScrubberPatchApplied() {
        markApplied("exifScrubber");
    }

    public static void markOledBlackPatchApplied() {
        markApplied("oledBlack");
    }

    public static void markQuickSnapPatchApplied() {
        markApplied("quickSnap");
    }

    public static void markFriendNicknamePatchApplied() {
        markApplied("friendNickname");
    }

    public static void markFriendLastSendPatchApplied() {
        markApplied("friendLastSend");
    }

    public static void markDataSaverPatchApplied() {
        markApplied("dataSaver");
    }

    public static void markCacheCleanerPatchApplied() {
        CACHE_CLEANER.markApplied();
    }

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
        return override != null ? override : PAUSED.get();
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

    public static void saveSentMomentPath(Path path) {
        if (path != null && LocketSettings.AUTO_SAVE_SENT.isActive()) {
            LocketAutoSave.save(path);
        }
    }

    public static boolean isNotificationShieldActive() {
        return NOTIFICATION_SHIELD.isActive();
    }

    public static Bitmap applyShareWatermarkSetting(Bitmap bitmap) {
        if (bitmap == null || !REMOVE_SHARE_WATERMARKS.isActive()) {
            return bitmap;
        }
        return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
    }

    public static void noteCameraState(boolean frontFacing) {
        latestFrontFacing = frontFacing;
        latestFrontFacingKnown = true;
    }

    public static boolean applyInitialFacing(boolean frontFacing) {
        if (!LocketSettings.BACK_CAMERA.isActive()) {
            return frontFacing;
        }
        return latestFrontFacingKnown ? latestFrontFacing : false;
    }

    public static boolean isTelemetryBlocked() {
        return DISABLE_TELEMETRY.isActive();
    }

    public static boolean applyUnsendGate(String actionId, boolean enabled) {
        if (isPaused() || !UNSEND_MESSAGE.isApplied() || !"unsend".equals(actionId)) {
            return enabled;
        }
        return UNSEND_MESSAGE.get();
    }

    public static boolean isGhostChatActive() {
        return GHOST_CHAT.isActive();
    }

    public static boolean isGhostLocketsActive() {
        return GHOST_LOCKETS.isActive();
    }

    public static void markCustomWidgetPatchApplied() {
        CUSTOM_WIDGET.markApplied();
    }

    static int clampWidgetBlurStrength(int value) {
        return WIDGET_BLUR_STRENGTH.clamp(value);
    }

    public static void markFullResAvatarPatchApplied() {
        markApplied("fullResAvatar");
    }

    public static void markMomentDraftsPatchApplied() {
        markApplied("momentDrafts");
    }

    public static void markCustomCaptionsStudioPatchApplied() {
        markApplied("customCaptionsStudio");
    }

    public static void markHistoryBridgePatchApplied() {
        markApplied("historyBridge");
    }

    public static void markVipAutoSavePatchApplied() {
        markApplied("vipAutoSave");
    }

    public static void markHistorySearchBookmarksPatchApplied() {
        markApplied("historySearchBookmarks");
    }

    public static void markViewfinderDrawerPatchApplied() {
        markApplied("viewfinderDrawer");
    }

    public static boolean isViewfinderDrawerPatchApplied() {
        return VIEWFINDER_ICONS_VISIBLE.isApplied();
    }

    public static void markAlwaysOnFlashPatchApplied() {
        markApplied("alwaysOnFlash");
    }

    public static boolean isAlwaysOnFlashPatchApplied() {
        return ALWAYS_ON_FLASH.isApplied();
    }

    // ------------------------------------------------------------------
    // Non-boolean & custom settings
    // ------------------------------------------------------------------

    public static Boolean unsendAnyOwnOnly(Object message, String uid) {
        if (!UNSEND_ANY_MESSAGE.isApplied() || message == null || uid == null) {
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
        if (HISTORY_REACTION.isApplied()) {
            historyReactionPending.set(true);
        }
    }

    public static boolean consumeHistoryReaction() {
        return historyReactionPending.getAndSet(false);
    }

    public static Boolean goldBadgeServerValue(Boolean server, Boolean pending) {
        return GOLD_BADGE.isApplied() && pending != null ? pending : server;
    }

    public static String getGoldColor() {
        String color = GOLD_COLOR.get();
        return isAllowedGoldColor(color) ? color : STOCK_GOLD_COLOR;
    }

    public static void setGoldColor(Context context, String color) {
        GOLD_COLOR.set(context, isAllowedGoldColor(color) ? color : STOCK_GOLD_COLOR);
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

    public static long getWidgetRefreshIntervalMs() {
        if (isPaused()) {
            return WIDGET_REFRESH_MINUTES.defaultValue() * 60_000L;
        }
        long configured = LocketSettings.WIDGET_REFRESH_MINUTES.get() * 60_000L;
        return me.toidicakhia.extension.locket.widget.LocketWidgetPause.effectiveRefreshIntervalMs(
                LocketPreferences.getAppContext(), configured);
    }

    public static int effectiveVideoSize(int stock) {
        if (isPaused()) {
            return stock;
        }
        int size = LocketSettings.VIDEO_SIZE.get();
        return size > 0 ? size : stock;
    }

    public static long effectiveRecordingDurationMs(long stockMs) {
        return isPaused() ? stockMs : LocketSettings.MAX_VIDEO_LENGTH_SECONDS.get() * 1000L;
    }

    public static String getCameraFilmStyle() {
        String style = CAMERA_FILM_STYLE.get();
        return LocketFilmStyle.isValidId(style) ? style : LocketFilmStyle.ORIGINAL_ID;
    }

    public static void setCameraFilmStyle(Context context, String styleId) {
        String valid = LocketFilmStyle.isValidId(styleId) ? styleId : LocketFilmStyle.ORIGINAL_ID;
        CAMERA_FILM_STYLE.set(context, valid);
    }

    public static boolean isCameraFilmStyleActive() {
        return CAMERA_FILM_STYLE.isApplied()
                && !isPaused()
                && !LocketFilmStyle.ORIGINAL_ID.equals(getCameraFilmStyle());
    }

    public static Bitmap applyCameraFilmStyle(Bitmap bitmap) {
        if (bitmap == null || !isCameraFilmStyleActive()) {
            return bitmap;
        }
        return LocketFilmStyle.apply(bitmap, getCameraFilmStyle());
    }

    /** 0 = unset: show the user's real streak count. */

    /**
     * NaN = unset: use the user's real location.
     */
    public static double getSpoofLatitude() {
        return parseClampedDouble(SPOOF_LATITUDE, -90.0, 90.0);
    }

    /**
     * NaN = unset: use the user's real location.
     */
    public static double getSpoofLongitude() {
        return parseClampedDouble(SPOOF_LONGITUDE, -180.0, 180.0);
    }

    private static double parseClampedDouble(StringSetting setting, double min, double max) {
        String value = setting.get();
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

    private static final Object CONFIG_OVERRIDES_LOCK = new Object();

    public static void setSpoofCoordinates(Context context, double latitude, double longitude) {
        init(context);
        SharedPreferences preferences = LocketPreferences.get();
        if (preferences != null) {
            SharedPreferences.Editor editor = preferences.edit();
            if (Double.isNaN(latitude)) {
                editor.remove(SPOOF_LATITUDE.key());
            } else {
                editor.putString(SPOOF_LATITUDE.key(), String.valueOf(latitude));
            }
            if (Double.isNaN(longitude)) {
                editor.remove(SPOOF_LONGITUDE.key());
            } else {
                editor.putString(SPOOF_LONGITUDE.key(), String.valueOf(longitude));
            }
            editor.apply();
        }
    }

    static Map<String, String> parseConfigOverrides(String stored) {
        LinkedHashMap<String, String> overrides = new LinkedHashMap<>();
        if (stored == null || stored.isEmpty()) {
            return overrides;
        }
        for (String rawLine : stored.split("\n")) {
            String line = rawLine.endsWith("\r") ? rawLine.substring(0, rawLine.length() - 1) : rawLine;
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
        return parseConfigOverrides(CONFIG_OVERRIDES.get());
    }

    public static void setConfigOverride(Context context, String key, String value) {
        init(context);
        SharedPreferences preferences = LocketPreferences.get();
        if (preferences == null || key == null) {
            return;
        }
        String trimmedKey = key.trim();
        if (!trimmedKey.matches("[A-Za-z0-9_.\\-]{1,128}")) {
            return;
        }
        synchronized (CONFIG_OVERRIDES_LOCK) {
            Map<String, String> overrides = getConfigOverrides();
            if (value == null) {
                overrides.remove(trimmedKey);
            } else {
                String trimmed = value.length() > 8192 ? value.substring(0, 8192) : value;
                overrides.put(trimmedKey, trimmed.replace("\r", " ").replace("\n", " "));
            }
            preferences
                    .edit()
                    .putString(CONFIG_OVERRIDES.key(), serializeConfigOverrides(overrides))
                    .apply();
        }
    }

    public static void clearConfigOverrides(Context context) {
        init(context);
        SharedPreferences preferences = LocketPreferences.get();
        if (preferences != null) {
            synchronized (CONFIG_OVERRIDES_LOCK) {
                preferences.edit().remove(CONFIG_OVERRIDES.key()).apply();
            }
        }
    }

    public static List<String> getCustomQuickReactionsList() {
        List<String> reactions = new ArrayList<>();
        String stored = CUSTOM_QUICK_REACTIONS.get();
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
        SharedPreferences preferences = LocketPreferences.get();
        if (preferences != null) {
            List<String> reactions = new ArrayList<>();
            if (text != null) {
                for (String token : text.split("[\\s,]+")) {
                    if (!token.isEmpty()
                            && token.length() <= 64
                            && !reactions.contains(token)
                            && reactions.size() < 20) {
                        reactions.add(token);
                    }
                }
            }
            preferences
                    .edit()
                    .putString(CUSTOM_QUICK_REACTIONS.key(), String.join(" ", reactions))
                    .apply();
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
                float value = Float.parseFloat(token.replace("x", "").replace("X", ""));
                if (value >= 0.1f && value <= 20f && !stops.contains(value) && stops.size() < 8) {
                    stops.add(value);
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return stops;
    }

    public static List<Float> getZoomTapStopsList() {
        return parseZoomTapStops(ZOOM_TAP_STOPS.get());
    }

    public static String getZoomTapStopsText() {
        return formatZoomStops(getZoomTapStopsList());
    }

    private static String formatZoomStop(float value) {
        String formatted = String.format(Locale.US, "%.1f", value);
        return formatted.endsWith(".0") ? formatted.substring(0, formatted.length() - 2) : formatted;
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
        ZOOM_TAP_STOPS.set(context, formatZoomStops(parseZoomTapStops(text)));
    }

    public static int effectiveJpegQuality(int stock) {
        if (!PHOTO_QUALITY.isApplied() || isPaused()) {
            return stock;
        }
        SharedPreferences preferences = LocketPreferences.get();
        return preferences != null && preferences.contains(PHOTO_QUALITY.key()) ? PHOTO_QUALITY.get() : stock;
    }

    public static android.content.Context getAppContext() {
        return LocketPreferences.getAppContext();
    }

    // ------------------------------------------------------------------
    // Added-patch compatibility accessors
    // ------------------------------------------------------------------

    public static boolean isOledBlackActive() {
        return OLED_BLACK.isActive();
    }

    public static boolean isQuickSnapActive() {
        return QUICK_SNAP.isActive();
    }

    public static boolean isFriendNicknameActive() {
        return FRIEND_NICKNAMES_ENABLED.isActive();
    }

    public static String getFriendNicknamesJson() {
        return FRIEND_NICKNAMES.get();
    }

    public static void setFriendNicknamesJson(Context context, String json) {
        FRIEND_NICKNAMES.set(context, json == null ? "{}" : json);
    }

    public static boolean isFriendLastSendActive() {
        return FRIEND_LAST_SEND_ENABLED.isActive();
    }

    public static String getFriendLastSendJson() {
        return FRIEND_LAST_SEND.get();
    }

    public static void setFriendLastSendJson(Context context, String json) {
        FRIEND_LAST_SEND.set(context, json == null ? "{}" : json);
    }

    public static boolean isDataSaverActive() {
        return DATA_SAVER.isActive();
    }

    public static boolean isCacheCleanerPatchApplied() {
        return CACHE_CLEANER.isApplied();
    }

    public static boolean isWidgetPauseNightEnabled() {
        return WIDGET_PAUSE_NIGHT.isActive();
    }

    public static int getWidgetNightStartHour() {
        return WIDGET_NIGHT_START_HOUR.get();
    }

    public static int getWidgetNightEndHour() {
        return WIDGET_NIGHT_END_HOUR.get();
    }

    public static void setWidgetNightHours(Context context, int startHour, int endHour) {
        WIDGET_NIGHT_START_HOUR.set(context, startHour);
        WIDGET_NIGHT_END_HOUR.set(context, endHour);
    }

    public static boolean isWidgetPauseLowBatteryEnabled() {
        return WIDGET_PAUSE_LOW_BATTERY.isActive();
    }

    public static void setWidgetPauseLowBatteryEnabled(Context context, boolean enabled) {
        WIDGET_PAUSE_LOW_BATTERY.set(context, enabled);
    }

    public static int getWidgetLowBatteryPct() {
        return WIDGET_LOW_BATTERY_PCT.get();
    }

    public static void setWidgetLowBatteryPct(Context context, int pct) {
        WIDGET_LOW_BATTERY_PCT.set(context, pct);
    }

    // ------------------------------------------------------------------
    // Logging & auto-delete storage settings
    // ------------------------------------------------------------------

    public static String getLogLevel() {
        return LocketLogger.normalizeLevel(LOG_LEVEL.get());
    }

    public static void setLogLevel(Context context, String level) {
        String normalized = LocketLogger.normalizeLevel(level);
        LOG_LEVEL.set(context, normalized);
        LocketLogger.setLevel(normalized);
    }

    public static int getLogAutoDeleteHours() {
        int value = LOG_AUTO_DELETE_HOURS.get();
        return isAllowedLogOrCacheAutoDeleteHours(value) ? value : DEFAULT_LOG_AUTO_DELETE_HOURS;
    }

    public static void setLogAutoDeleteHours(Context context, int hours) {
        int valid = isAllowedLogOrCacheAutoDeleteHours(hours) ? hours : DEFAULT_LOG_AUTO_DELETE_HOURS;
        LOG_AUTO_DELETE_HOURS.set(context, valid);
    }

    public static int getCacheAutoDeleteHours() {
        int value = CACHE_AUTO_DELETE_HOURS.get();
        return isAllowedLogOrCacheAutoDeleteHours(value) ? value : DEFAULT_CACHE_AUTO_DELETE_HOURS;
    }

    public static void setCacheAutoDeleteHours(Context context, int hours) {
        int valid = isAllowedLogOrCacheAutoDeleteHours(hours) ? hours : DEFAULT_CACHE_AUTO_DELETE_HOURS;
        CACHE_AUTO_DELETE_HOURS.set(context, valid);
    }

    public static int getDraftAutoDeleteHours() {
        int value = DRAFT_AUTO_DELETE_HOURS.get();
        return isAllowedDraftAutoDeleteHours(value) ? value : DEFAULT_DRAFT_AUTO_DELETE_HOURS;
    }

    public static void setDraftAutoDeleteHours(Context context, int hours) {
        int valid = isAllowedDraftAutoDeleteHours(hours) ? hours : DEFAULT_DRAFT_AUTO_DELETE_HOURS;
        DRAFT_AUTO_DELETE_HOURS.set(context, valid);
    }

    public static boolean isAutoCleanAppCacheEnabled() {
        return AUTO_CLEAN_APP_CACHE.get();
    }

    public static void setAutoCleanAppCacheEnabled(Context context, boolean enabled) {
        AUTO_CLEAN_APP_CACHE.set(context, enabled);
    }

    public static long getLastAutoCleanupMs() {
        long value = LAST_AUTO_CLEANUP_MS.get();
        return Math.max(0L, value);
    }

    public static void setLastAutoCleanupMs(Context context, long timestampMs) {
        LAST_AUTO_CLEANUP_MS.set(context, Math.max(0L, timestampMs));
    }

    public static void resetToDefaults(Context context) {
        LocketPreferences.resetToDefaults(context);
        LocketLogger.setLevel(LocketLogger.LEVEL_NORMAL);
    }

    private static boolean isAllowedLogOrCacheAutoDeleteHours(int hours) {
        switch (hours) {
            case 0:
            case 24:
            case 72:
            case 168:
            case 720:
                return true;
            default:
                return false;
        }
    }

    private static boolean isAllowedDraftAutoDeleteHours(int hours) {
        switch (hours) {
            case 0:
            case 168:
            case 336:
            case 720:
                return true;
            default:
                return false;
        }
    }
}
