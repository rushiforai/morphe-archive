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
import me.toidicakhia.extension.locket.ui.LocketUiDensity;
import me.toidicakhia.extension.shared.settings.BoolSetting;
import me.toidicakhia.extension.shared.settings.ChoiceSetting;
import me.toidicakhia.extension.shared.settings.IntSetting;
import me.toidicakhia.extension.shared.settings.LongSetting;
import me.toidicakhia.extension.shared.settings.StringSetting;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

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

    public static final String[] GOLD_COLOR_NAME_IDS = {
        "locket.locket_yellow",
        "locket.light_yellow",
        "locket.hot_pink",
        "locket.cyan",
        "locket.lime",
        "locket.lavender",
        "locket.amber",
        "locket.white",
        "locket.black",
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
                    "Removes JPEG metadata and MP4/MOV GPS tags from local upload files. Preserves photo orientation. Applies to subsequent uploads.", "locket.removes_jpeg_metadata_and_mp4_mov_gps_tags_from_local_upload");
    public static final FeatureBoolSetting ACCOUNT_DATA_EXPORT = new FeatureBoolSetting(
                    "locket_extra_account_data_export", true, LocketPreferences.PROVIDER, "accountDataExport")
            .desc(
                    "Shows Account Data Export in Privacy & Data. Applies after restart; server approval may still be required.", "locket.shows_account_data_export_in_privacy_data_applies_after_rest");
    public static final FeatureBoolSetting LOCAL_ACCOUNT_ARCHIVE = new FeatureBoolSetting(
                    "locket_extra_local_account_archive_enabled", false, LocketPreferences.PROVIDER, "localAccountArchive")
            .desc("Copies your completed captures to the private archive. Exporting a ZIP is a separate action.",
                    "locket.local_archive_retain_photos_description");
    public static final FeatureBoolSetting ACCOUNT_MENU_ROW = new FeatureBoolSetting(
                    "locket_extra_account_menu_row", true, LocketPreferences.PROVIDER, "accountSwitcher")
            .desc(
                    "Adds a Switch account row to Locket's own menu, under Danger Zone. You can switch, log in to another account or create one there.", "locket.account_menu_row_note");
    public static final FeatureBoolSetting ALL_SHARE_DESTINATIONS = new FeatureBoolSetting(
                    "locket_extra_all_share_destinations", true, LocketPreferences.PROVIDER, "allShareDestinations")
            .desc(
                    "Offers every share destination (WhatsApp, Telegram, Messenger, Line, KakaoTalk, Zalo, Instagram and more) when sharing from History. Applies after restart.", "locket.offers_every_share_destination_whatsapp_telegram_messenger_l");
    public static final FeatureBoolSetting AUTO_SAVE_SENT = new FeatureBoolSetting("locket_extra_auto_save_sent", false,
                    LocketPreferences.PROVIDER, "autoSaveSent")
            .desc("Copies every photo moment you send into DCIM/Locket. Takes effect immediately.", "locket.copies_every_photo_moment_you_send_into_dcim_locket_takes_ef");
    public static final FeatureBoolSetting BACK_CAMERA = new FeatureBoolSetting("locket_extra_back_camera", true,
                    LocketPreferences.PROVIDER, "backCamera")
            .desc(
                    "Starts the camera with the rear lens. Turn off to start with the front camera. Applies after restart.", "locket.starts_the_camera_with_the_rear_lens_turn_off_to_start_with");
    public static final FeatureBoolSetting BIOMETRIC_LOCK = new FeatureBoolSetting("locket_extra_biometric_lock", false,
                    LocketPreferences.PROVIDER, "biometricLock")
            .desc(
                    "Asks for fingerprint, face, or device PIN (Android 11+) after the timeout in the background. Requires Android 9+. Takes effect immediately.", "locket.asks_for_fingerprint_face_or_device_pin_android_11_after_the");
    public static final FeatureBoolSetting BYPASS_RECAPTCHA = new FeatureBoolSetting("locket_extra_bypass_recaptcha",
                    true, LocketPreferences.PROVIDER, "bypassRecaptcha")
            .desc(
                    "Skips client-side reCAPTCHA on supported account and social actions (friend requests keep reCAPTCHA). Applies after restart; server checks may still apply.", "locket.skips_client_side_recaptcha_on_supported_account_and_social");
    public static final FeatureBoolSetting CAMERA_BRIGHTNESS_BOOST = new FeatureBoolSetting(
                    "locket_extra_camera_brightness_boost", false, LocketPreferences.PROVIDER, "cameraBrightnessBoost")
            .desc("Sets screen brightness while composing in the camera, then restores it on exit. Takes effect immediately.", "locket.camera_brightness_boost_description");
    public static final FeatureIntSetting CAMERA_BRIGHTNESS_PERCENT = new FeatureIntSetting(
            "locket_extra_camera_brightness_percent", 100, 1, 100, LocketPreferences.PROVIDER, "cameraBrightnessBoost");
    public static final FeatureBoolSetting CAMERA_GRID_OVERLAY = new FeatureBoolSetting(
                    "locket_extra_camera_grid_overlay", false, LocketPreferences.PROVIDER, "cameraGridOverlay")
            .desc("Draws a rule-of-thirds grid over the viewfinder. Takes effect immediately.", "locket.draws_a_rule_of_thirds_grid_over_the_viewfinder_takes_effect");
    public static final FeatureBoolSetting CAMERA_EXIF_WATERMARK = new FeatureBoolSetting(
                    "locket_extra_camera_exif_watermark", false, LocketPreferences.PROVIDER, "cameraExifWatermark")
            .desc("Adds a camera EXIF badge to new photo drafts when the source has model, exposure or date metadata. Takes effect immediately.",
                    "locket.camera_exif_watermark_description");
    public static final FeatureBoolSetting SPEED_ALTITUDE_OVERLAY = new FeatureBoolSetting(
                    "locket_extra_speed_altitude_overlay", false, LocketPreferences.PROVIDER, "speedAltitudeOverlay")
            .desc("Shows GPS speed and altitude on the camera viewfinder. Requires location permission.",
                    "locket.speed_altitude_overlay_description");
    public static final FeatureBoolSetting CAMERA_ROTATION = new FeatureBoolSetting("locket_extra_camera_rotation",
                    true, LocketPreferences.PROVIDER, "cameraRotation")
            .desc(
                    "Rotates camera controls and captured photo orientation when holding the phone sideways while keeping the screen in portrait. Applies after restart.", "locket.rotates_camera_controls_and_captured_photo_orientation_when");
    public static final FeatureBoolSetting HOLD_SHUTTER_VIDEO = new FeatureBoolSetting(
                    "locket_extra_hold_shutter_video", true, LocketPreferences.PROVIDER, "holdShutterVideo")
            .desc("Hold the Photo shutter to record video and lift your finger to stop.",
                    "locket.hold_shutter_video_description");
    public static final FeatureBoolSetting HIDE_CAMERA_MODE_PILL = new FeatureBoolSetting(
                    "locket_extra_hide_camera_mode_pill", false, LocketPreferences.PROVIDER, "recordVideo")
            .desc("Hides the Photo/Video switcher pill on the camera screen. Hold shutter for video still works.",
                    "locket.hide_camera_mode_pill_description");
    public static final FeatureBoolSetting MUSIC_CAPTION = new FeatureBoolSetting(
                    "locket_extra_music_caption", true, LocketPreferences.PROVIDER, "musicCaption")
            .desc("Restores the stock Now Playing music-caption card. Availability of music recognition and content is unchanged. Applies after restart.", "locket.music_caption_description");
    public static final FeatureBoolSetting CAMERA_TIMER_ENABLED = new FeatureBoolSetting(
                    "locket_extra_camera_timer_enabled", false, LocketPreferences.PROVIDER, "cameraTimer")
            .desc(
                    "Arms the camera self-timer (3s, 5s, or 10s). Tap the shutter to start a cancellable countdown; tap the bottom-left badge to cycle duration or long-press to turn off. Takes effect immediately.", "locket.arms_the_camera_self_timer_3s_5s_or_10s_tap_the_shutter_to_s");
    public static final FeatureBoolSetting CATCH_UP_DECK = new FeatureBoolSetting("locket_extra_catch_up_deck", true,
                    LocketPreferences.PROVIDER, "catchUpDeck")
            .desc("Shows the Catch Up swipe deck for moments you missed. Applies after restart.", "locket.shows_the_catch_up_swipe_deck_for_moments_you_missed_applies");
    public static final FeatureBoolSetting CONFIG_OVERRIDES_ENABLED = new FeatureBoolSetting(
                    "locket_extra_config_overrides_enabled", true, LocketPreferences.PROVIDER, "configEditor")
            .desc(
                    "Applies your edited feature-config values on top of everything else. With none set, stock values are used. Applies after restart.", "locket.applies_your_edited_feature_config_values_on_top_of_everythi");
    public static final FeatureBoolSetting CUSTOM_CAPTIONS_STUDIO = new FeatureBoolSetting(
                    "locket_extra_custom_captions_studio", true, LocketPreferences.PROVIDER, "customCaptionsStudio")
            .desc("Adds your custom styled captions to the caption picker. Applies after refresh/restart.", "locket.adds_your_custom_styled_captions_to_the_caption_picker_appli");
    public static final FeatureBoolSetting CUSTOM_QUICK_REACTIONS_ENABLED = new FeatureBoolSetting(
                    "locket_extra_custom_quick_reactions_enabled", false,
                    LocketPreferences.PROVIDER, "customQuickReactions")
            .desc("Replaces the quick-reaction row with your own emojis. Applies after restart.", "locket.replaces_the_quick_reaction_row_with_your_own_emojis_applies");
    public static final FeatureBoolSetting DAILY_REMINDER_SILENCER = new FeatureBoolSetting(
                    "locket_extra_daily_reminder_silencer", true, LocketPreferences.PROVIDER, "dailyReminderSilencer")
            .desc("Stops Locket's scheduled daily reminder notifications. Applies after restart.", "locket.stops_locket_s_scheduled_daily_reminder_notifications_applie");
    public static final FeatureBoolSetting DISABLE_HAPTICS = new FeatureBoolSetting("locket_extra_disable_haptics",
                    false, LocketPreferences.PROVIDER, "disableHaptics")
            .desc("Turns off vibration feedback on taps and gestures. Takes effect immediately.", "locket.turns_off_vibration_feedback_on_taps_and_gestures_takes_effe");
    public static final FeatureBoolSetting DISABLE_HISTORY_ADS = new FeatureBoolSetting(
                    "locket_extra_disable_history_ads", true, LocketPreferences.PROVIDER, "historyAds")
            .desc("Hides sponsored cards in History. Turn off to allow ads. Applies after restart.", "locket.hides_sponsored_cards_in_history_turn_off_to_allow_ads_appli");
    public static final FeatureBoolSetting DISABLE_TELEMETRY = new FeatureBoolSetting("locket_extra_disable_telemetry",
                    true, LocketPreferences.PROVIDER, "telemetry")
            .desc(
                    "Stops Firebase, Sentry, AppsFlyer and Amplitude analytics. Firebase follows this switch immediately; the other SDKs stay off while the patch is applied.", "locket.stops_firebase_sentry_appsflyer_and_amplitude_analytics_fire");
    public static final FeatureBoolSetting FAST_CAMERA = new FeatureBoolSetting("locket_extra_fast_camera", true,
                    LocketPreferences.PROVIDER, "fastCamera")
            .desc(
                    "Uses the current preview frame. Turn off for a full photo with focus, exposure and HDR. Applies after restart.", "locket.uses_the_current_preview_frame_turn_off_for_a_full_photo_wit");
    public static final FeatureBoolSetting FEATURE_GATES = new FeatureBoolSetting("locket_extra_feature_gates", true,
                    LocketPreferences.PROVIDER, "gold")
            .desc("Forces feature gates on. Applies after refresh/restart.", "locket.forces_feature_gates_on_applies_after_refresh_restart");
    public static final FeatureBoolSetting FILM_BUTTON_ENABLED = new FeatureBoolSetting(
                    "locket_extra_film_button_enabled", false, LocketPreferences.PROVIDER, "cameraFilmStyle")
            .desc(
                    "Shows the small film button in the preview's bottom-left corner. Turning this off hides the button; styles can still be picked here or in Locket Extra. Takes effect immediately.", "locket.shows_the_small_film_button_in_the_preview_s_bottom_left_cor");
    public static final FeatureBoolSetting FILM_TOOLTIP_SHOWN = new FeatureBoolSetting("locket_extra_film_tooltip_shown", false, LocketPreferences.PROVIDER, "cameraFilmStyle");
    public static final FeatureBoolSetting FLASHLIGHT = new FeatureBoolSetting("locket_extra_flashlight", false,
                    LocketPreferences.PROVIDER, "flashlight")
            .desc("Keeps the LED torch on while the camera is open. Takes effect immediately.", "locket.keeps_the_led_torch_on_while_the_camera_is_open_takes_effect");
    public static final FeatureBoolSetting FOF_SUGGESTIONS = new FeatureBoolSetting("locket_extra_fof_suggestions",
                    true, LocketPreferences.PROVIDER, "fofSuggestions")
            .desc(
                    "Shows people your friends know in the friends list so you can add new friends. Applies after restart.", "locket.shows_people_your_friends_know_in_the_friends_list_so_you_ca");
    public static final FeatureBoolSetting FRESHER_CACHE = new FeatureBoolSetting("locket_extra_fresher_cache", true,
                    LocketPreferences.PROVIDER, "fresherCache")
            .desc("Refreshes friends and profiles in 1 hour instead of 1-7 days. Applies after restart.", "locket.refreshes_friends_and_profiles_in_1_hour_instead_of_1_7_days");
    public static final FeatureBoolSetting FULL_RES_AVATAR = new FeatureBoolSetting("locket_extra_full_res_avatar",
                    true, LocketPreferences.PROVIDER, "fullResAvatar")
            .desc("Long-press profile avatars to preview full resolution and save", "locket.long_press_profile_avatars_to_preview_full_resolution_and_sa");
    public static final FeatureBoolSetting GHOST_CHAT = new FeatureBoolSetting("locket_extra_ghost_chat", false,
                    LocketPreferences.PROVIDER, "ghostChat")
            .desc("Stops the other person from seeing when you read their messages. Takes effect immediately.", "locket.stops_the_other_person_from_seeing_when_you_read_their_messa");
    public static final FeatureBoolSetting GHOST_LOCKETS = new FeatureBoolSetting("locket_extra_ghost_lockets", false,
                    LocketPreferences.PROVIDER, "ghostLockets")
            .desc("Stops the sender from seeing that you viewed their Locket. Takes effect immediately.", "locket.stops_the_sender_from_seeing_that_you_viewed_their_locket_ta");
    public static final BoolSetting GHOST_SHOW_MARK_ICON = new BoolSetting("locket_extra_ghost_show_mark_icon",
                    true, LocketPreferences.PROVIDER)
            .desc(
                    "Shows manual Mark-as-Viewed and Mark-as-Read eye icons while Ghost Mode is active. Takes effect immediately.", "locket.shows_manual_mark_as_viewed_and_mark_as_read_eye_icons_while");
    public static final FeatureBoolSetting GROUPS_HEARTBEAT = new FeatureBoolSetting("locket_extra_groups_heartbeat",
                    true, LocketPreferences.PROVIDER, "groupsHeartbeat")
            .desc("Sets the Groups websocket heartbeat to 5 minutes instead of 30 seconds. Applies after restart.", "locket.sets_the_groups_websocket_heartbeat_to_5_minutes_instead_of");
    public static final FeatureBoolSetting HIDE_ACCOUNT_DETAILS = new FeatureBoolSetting(
                    "locket_extra_hide_account_details", false, LocketPreferences.PROVIDER, "hideAccountDetails")
            .desc(
                    "Covers your display name, email address, and phone number on the settings screen. Applies immediately.", "locket.covers_your_display_name_email_address_and_phone_number_on_t");
    public static final FeatureBoolSetting HIDE_BIRTHDAY_PROMPT = new FeatureBoolSetting(
                    "locket_extra_hide_birthday_prompt", true, LocketPreferences.PROVIDER, "hideBirthdayPrompt")
            .desc(
                    "Stops the automatic \"When is your birthday?\" bottom sheet on app launch while keeping Profile birthday editing. Takes effect immediately.", "locket.stops_the_automatic_when_is_your_birthday_bottom_sheet_on_ap");
    public static final FeatureBoolSetting HIDE_FROM_RECENTS = new FeatureBoolSetting("locket_extra_hide_from_recents",
                    false, LocketPreferences.PROVIDER, "hideFromRecents")
            .desc("Blanks Locket's card in the recents/overview screen. Applies immediately on Android 14+.", "locket.blanks_locket_s_card_in_the_recents_overview_screen_applies");
    public static final FeatureBoolSetting HIDE_GOLD_BUTTON = new FeatureBoolSetting("locket_extra_hide_gold_button",
                    true, LocketPreferences.PROVIDER, "hideGoldButton")
            .desc("Hides the Subscribe-to-Gold button in menus. Applies after restart.", "locket.hides_the_subscribe_to_gold_button_in_menus_applies_after_re");
    public static final FeatureBoolSetting HIDE_REFERRAL_POPUPS = new FeatureBoolSetting(
                    "locket_extra_hide_referral_popups", true, LocketPreferences.PROVIDER, "hideReferralPopups")
            .desc("Stops rewarded-referral popups from appearing. Applies after restart.", "locket.stops_rewarded_referral_popups_from_appearing_applies_after");
    public static final FeatureBoolSetting HIDE_TIPS = new FeatureBoolSetting("locket_extra_hide_tips", true,
                    LocketPreferences.PROVIDER, "hideTips")
            .desc(
                    "Hides caption tips, the username tip, QR discovery tooltips and feature-discovery popups. Applies after restart.", "locket.hides_caption_tips_the_username_tip_qr_discovery_tooltips_an");
    public static final FeatureBoolSetting HIDE_UI_CLUTTER = new FeatureBoolSetting("locket_extra_hide_ui_clutter",
                    true, LocketPreferences.PROVIDER, "hideClutter")
            .desc("Hides Gold upsell prompts and History friend-suggestion cards. Applies after restart.", "locket.hides_gold_upsell_prompts_and_history_friend_suggestion_card");
    public static final FeatureBoolSetting HIGH_REFRESH_RATE = new FeatureBoolSetting("locket_extra_high_refresh_rate",
                    false, LocketPreferences.PROVIDER, "highRefreshRate")
            .desc("Uses the highest display refresh rate while Locket is open. Takes effect immediately.", "locket.uses_the_highest_display_refresh_rate_while_locket_is_open_t");
    public static final FeatureBoolSetting HISTORY_CACHE_BOOST = new FeatureBoolSetting(
                    "locket_extra_history_cache_boost", true, LocketPreferences.PROVIDER, "historyCacheBoost")
            .desc(
                    "Fetches 48 moments per History page, caches 12 months of journal and batches friend lookups. Applies after restart.", "locket.fetches_48_moments_per_history_page_caches_12_months_of_jour");
    public static final FeatureBoolSetting HQ_THUMBNAILS = new FeatureBoolSetting("locket_extra_hq_thumbnails", true,
                    LocketPreferences.PROVIDER, "hqThumbnails")
            .desc("Uploads 1440px JPEG thumbnails at 92% quality instead of WebP. Applies after restart.", "locket.uploads_1440px_jpeg_thumbnails_at_92_quality_instead_of_webp");
    public static final FeatureBoolSetting KEEP_SCREEN_AWAKE = new FeatureBoolSetting("locket_extra_keep_screen_awake",
                    true, LocketPreferences.PROVIDER, "keepScreenAwake")
            .desc("Keeps the screen on while Locket is open. Takes effect immediately.", "locket.keeps_the_screen_on_while_locket_is_open_takes_effect_immedi");
    public static final FeatureBoolSetting LOCATION_SPOOF_ENABLED = new FeatureBoolSetting(
                    "locket_extra_location_spoof_enabled", false, LocketPreferences.PROVIDER, "locationSpoof")
            .desc(
                    "Reports custom coordinates to the weather/location overlays, so weather shows for the spoofed place. Applies after restart.", "locket.reports_custom_coordinates_to_the_weather_location_overlays");
    public static final BoolSetting MICROPHONE = new BoolSetting("locket_extra_microphone", true, LocketPreferences.PROVIDER);
    public static final BoolSetting MIC_PERMISSION_REQUESTED = new BoolSetting("locket_extra_mic_permission_requested", false, LocketPreferences.PROVIDER);
    public static final FeatureBoolSetting MIRROR_FRONT = new FeatureBoolSetting("locket_extra_mirror_front", true,
                    LocketPreferences.PROVIDER, "mirrorFront")
            .desc(
                    "Mirrors the front preview and photo. Turn off to keep the camera unmirrored. Applies after restart.", "locket.mirrors_the_front_preview_and_photo_turn_off_to_keep_the_cam");
    public static final FeatureBoolSetting MOMENT_DRAFTS = new FeatureBoolSetting("locket_extra_moment_drafts", true,
                    LocketPreferences.PROVIDER, "momentDrafts")
            .desc("Saves captured moments as drafts so you can edit or send them later. Takes effect immediately.", "locket.saves_captured_moments_as_drafts_so_you_can_edit_or_send_the");
    public static final FeatureBoolSetting MOMENT_DRAFTS_SHOW_PILL = new FeatureBoolSetting(
                    "locket_extra_moment_drafts_show_pill", true, LocketPreferences.PROVIDER, "momentDrafts")
            .desc(
                    "Shows the Draft button on the Send screen, and the Drafts button on the camera screen when drafts are saved. Takes effect immediately.", "locket.shows_a_quick_access_drafts_button_on_the_camera_screen_when");
    public static final FeatureBoolSetting MONTHLY_REWIND = new FeatureBoolSetting("locket_extra_monthly_rewind", true,
                    LocketPreferences.PROVIDER, "monthlyRewind")
            .desc(
                    "Shows the yearly Rewind in December and keeps the monthly recap open in every other month. Applies after restart; recap availability still depends on Locket.", "locket.keeps_the_monthly_recap_window_open_throughout_the_month_app");
    public static final FeatureBoolSetting MOTION_PHOTO_STILL = new FeatureBoolSetting(
                    "locket_extra_motion_photo_still", false, LocketPreferences.PROVIDER, "motionPhotoStill")
            .desc(
                    "Always sends the still picture of a motion (live) photo, never its video. Turns off uploading them as videos.", "locket.motion_photo_still_note");
    public static final FeatureBoolSetting MOTION_PHOTO_VIDEO = new FeatureBoolSetting(
                    "locket_extra_motion_photo_video", false, LocketPreferences.PROVIDER, "motionPhotoVideo")
            .desc(
                    "Extracts the embedded video from a gallery motion (live) photo and sends it through the video pipeline instead of a still photo. Requires the gallery videos patch. Applies to subsequent picks.", "locket.extracts_the_embedded_video_from_a_gallery_motion_live_photo");
    public static final FeatureBoolSetting NOTIFICATION_SHIELD = new FeatureBoolSetting(
                    "locket_extra_notification_shield", false, LocketPreferences.PROVIDER, "notificationShield")
            .desc(
                    "Silences push notifications (no sender or message previews) while on; widget updates pause too. Takes effect immediately.", "locket.silences_push_notifications_no_sender_or_message_previews_wh");
    public static final BoolSetting PAUSED = new BoolSetting("locket_extra_paused", false, LocketPreferences.PROVIDER)
            .desc("Skips runtime hooks. Applies after refresh/restart.", "locket.skips_runtime_hooks_applies_after_refresh_restart");
    public static final FeatureBoolSetting PHOTO_NO_CROP = new FeatureBoolSetting("locket_extra_photo_no_crop", false,
                    LocketPreferences.PROVIDER, "photoNoCrop")
            .desc(
                    "Keeps the full portrait/landscape gallery photo inside a 1:1 blurred backdrop instead of the square centre-crop. Applies after confirming the crop screen.", "locket.keeps_the_full_portrait_landscape_gallery_photo_inside_a_1_1");
    public static final FeatureBoolSetting PRIVACY_CHOICES = new FeatureBoolSetting("locket_extra_privacy_choices",
                    true, LocketPreferences.PROVIDER, "privacyChoices")
            .desc("Shows the Privacy Choices row in Locket settings. Applies after restart.", "locket.shows_the_privacy_choices_row_in_locket_settings_applies_aft");
    public static final FeatureBoolSetting QR_SCANNER = new FeatureBoolSetting("locket_extra_qr_scanner", true,
                    LocketPreferences.PROVIDER, "qrScanner")
            .desc("Enables the camera QR scanner and your profile QR sheet. Applies after restart.", "locket.enables_the_camera_qr_scanner_and_your_profile_qr_sheet_appl");
    public static final FeatureBoolSetting RAISE_FRIEND_LIMIT = new FeatureBoolSetting(
                    "locket_extra_raise_friend_limit", true, LocketPreferences.PROVIDER, "raiseFriendLimit")
            .desc(
                    "Raises the client-side friend cap from 20 to 1000. The server limit may still apply. Applies after restart.", "locket.raises_the_client_side_friend_cap_from_20_to_1000_the_server");
    public static final FeatureBoolSetting RECORD_VIDEO = new FeatureBoolSetting("locket_extra_record_video", true,
                    LocketPreferences.PROVIDER, "recordVideo")
            .desc(
                    "Shows the video camera mode and records videos with audio, up to the max recording time below. Applies after restart.", "locket.shows_the_video_camera_mode_and_records_videos_with_audio_up");
    public static final FeatureBoolSetting REMOVE_SHARE_WATERMARKS = new FeatureBoolSetting(
                    "locket_extra_remove_share_watermarks", true, LocketPreferences.PROVIDER, "removeShareWatermarks")
            .desc("Strips Locket overlays when sharing images. Takes effect immediately.", "locket.strips_locket_overlays_when_sharing_images_takes_effect_imme");
    public static final FeatureBoolSetting SCREENSHOT_PRIVACY = new FeatureBoolSetting(
                    "locket_extra_screenshot_privacy", true, LocketPreferences.PROVIDER, "screenshotPrivacy")
            .desc("Allows screenshots and screen recording. Applies immediately.", "locket.allows_screenshots_and_screen_recording_applies_immediately");
    public static final FeatureBoolSetting STORE_REVIEW_SILENCER = new FeatureBoolSetting(
                    "locket_extra_store_review_silencer", true, LocketPreferences.PROVIDER, "storeReviewSilencer")
            .desc("Stops Locket asking you to review it on the Play Store. Applies after restart.", "locket.stops_locket_asking_you_to_review_it_on_the_play_store_appli");
    public static final FeatureBoolSetting STREAK_SILENCER = new FeatureBoolSetting("locket_extra_streak_silencer",
                    false, LocketPreferences.PROVIDER, "streakSilencer")
            .desc("Silences daily streak reminder nudges. Applies after restart.", "locket.silences_daily_streak_reminder_nudges_applies_after_restart");
    public static final FeatureBoolSetting STREAK_SPOOF_ENABLED = new FeatureBoolSetting(
                    "locket_extra_streak_spoof_enabled", false, LocketPreferences.PROVIDER, "streakSpoof")
            .desc("Shows a custom streak count instead of the real one on the widget, profile/journal and streak ring, including offline. Display only; the server streak is unchanged.", "locket.shows_a_custom_streak_count_instead_of_the_real_one_on_the_w");
    public static final FeatureBoolSetting TIME_SPOOF_ENABLED = new FeatureBoolSetting(
                    "locket_extra_time_spoof_enabled", false, LocketPreferences.PROVIDER, "timeSpoof")
            .desc(
                    "Freezes the app clock at a custom date/time for time-based overlays. Applies after restart; may affect cache timing.", "locket.freezes_the_app_clock_at_a_custom_date_time_for_time_based_o");
    public static final FeatureBoolSetting ULTRAWIDE_CAMERA = new FeatureBoolSetting("locket_extra_ultrawide_camera",
                    true, LocketPreferences.PROVIDER, "ultrawideCamera")
            .desc("Enables the standalone ultrawide lens mode where the device offers one. Applies after restart.", "locket.enables_the_standalone_ultrawide_lens_mode_where_the_device");
    public static final FeatureBoolSetting UNLOCK_ALL_GATED = new FeatureBoolSetting("locket_extra_unlock_all_gated",
                    false, LocketPreferences.PROVIDER, "unlockAllGated")
            .desc(
                    "Turns on every switched-off feature gate in the app config, including gates added by future updates. Ads/telemetry keys are skipped and specific toggles below still win. Applies after refresh/restart.", "locket.turns_on_every_switched_off_feature_gate_in_the_app_config_i");
    public static final FeatureBoolSetting UNLOCK_ALL_OVERLAYS = new FeatureBoolSetting(
                    "locket_extra_unlock_all_overlays", true, LocketPreferences.PROVIDER, "unlockAllOverlays")
            .desc(
                    "Enables every caption overlay kind (polls, weather, location, review, streak, star sign and more). Applies after restart.", "locket.enables_every_caption_overlay_kind_polls_weather_location_re");
    public static final FeatureBoolSetting UNLOCK_GOLD = new FeatureBoolSetting("locket_extra_unlock_gold", true,
                    LocketPreferences.PROVIDER, "gold")
            .desc("Treats this account as Gold. Applies after refresh/restart.", "locket.treats_this_account_as_gold_applies_after_refresh_restart");
    public static final FeatureBoolSetting UNLOCK_SOCIAL = new FeatureBoolSetting("locket_extra_unlock_social", true,
                    LocketPreferences.PROVIDER, "unlockSocial")
            .desc("Enables Groups chat and creation, Rollcall and Birthday frames. Applies after restart.", "locket.enables_groups_chat_and_creation_rollcall_and_birthday_frame");
    public static final FeatureBoolSetting UNSEND_MESSAGE = new FeatureBoolSetting("locket_extra_unsend_message", true,
                    LocketPreferences.PROVIDER, "unsendMessage")
            .desc(
                    "Shows Undo Send for your own chat messages within 24 hours. Turn off to hide it. Applies after restart.", "locket.shows_undo_send_for_your_own_chat_messages_within_24_hours_t");
    public static final FeatureBoolSetting PHOTO_UPLOAD_SIZE_VIEWER = new FeatureBoolSetting(
                    "locket_extra_photo_upload_size_viewer", true, LocketPreferences.PROVIDER, "photoUploadSizeViewer")
            .desc("Records the file size and dimensions of photo moment uploads for this session.",
                    "locket.photo_upload_size_viewer_description");
    public static final FeatureBoolSetting UPLOAD_DEBUG = new FeatureBoolSetting("locket_extra_upload_debug", false,
                    LocketPreferences.PROVIDER, "uploadDebug")
            .desc("Shows the size of the file being uploaded as a toast and in logcat. Applies immediately.", "locket.shows_the_size_of_the_file_being_uploaded_as_a_toast_and_in");
    public static final FeatureBoolSetting UPLOAD_FAILURE_NOTIFICATIONS = new FeatureBoolSetting(
                    "locket_extra_upload_failure_notifications", true,
                    LocketPreferences.PROVIDER, "uploadFailureNotifications")
            .desc("Notifies you when a moment upload fails. Applies after restart.", "locket.notifies_you_when_a_moment_upload_fails_applies_after_restar");
    public static final FeatureBoolSetting USERNAME_SUGGESTIONS = new FeatureBoolSetting(
                    "locket_extra_username_suggestions", true, LocketPreferences.PROVIDER, "usernameSuggestions")
            .desc("Shows username suggestions while claiming a username. Applies after restart.", "locket.shows_username_suggestions_while_claiming_a_username_applies");
    public static final FeatureBoolSetting VIDEO_NO_CROP = new FeatureBoolSetting("locket_extra_video_no_crop", false,
                    LocketPreferences.PROVIDER, "videoCrop")
            .desc(
                    "Fits portrait/landscape videos inside the square upload instead of centre-cropping them. Applies to subsequent uploads.", "locket.fits_portrait_landscape_videos_inside_the_square_upload_inst");
    public static final FeatureBoolSetting VOLUME_ZOOM = new FeatureBoolSetting("locket_extra_volume_zoom", false,
                    LocketPreferences.PROVIDER, "volumeZoom")
            .desc("Volume up/down step zoom stops while the camera is open. Takes effect immediately.", "locket.volume_up_down_step_zoom_stops_while_the_camera_is_open_take");
    public static final FeatureBoolSetting WIDGET_HIDE_BADGES = new FeatureBoolSetting(
                    "locket_extra_widget_hide_badges", true, LocketPreferences.PROVIDER, "customWidget")
            .desc("Hides badge and streak overlays on the home screen widget.", "locket.hides_badge_and_streak_overlays_on_the_home_screen_widget");
    public static final FeatureBoolSetting WIDGET_HIDE_TIMESTAMP = new FeatureBoolSetting(
                    "locket_extra_widget_hide_timestamp", false, LocketPreferences.PROVIDER, "customWidget")
            .desc("Hide the post’s age or exact posting time on the widget.", "locket.desc_widget_hide_timestamp");
    public static final FeatureBoolSetting WIDGET_EXACT_TIMESTAMP = new FeatureBoolSetting(
                    "locket_extra_widget_exact_timestamp", false, LocketPreferences.PROVIDER, "customWidget")
            .desc("Show the post’s local date and time. Turn off to show how long ago it was posted.",
                    "locket.desc_widget_exact_timestamp");
    public static final FeatureBoolSetting WIDGET_HIDE_CAPTIONS = new FeatureBoolSetting(
                    "locket_extra_widget_hide_captions", false, LocketPreferences.PROVIDER, "customWidget")
            .desc("Hides caption text overlays on the home screen widget.", "locket.hides_caption_text_overlays_on_the_home_screen_widget");
    public static final FeatureBoolSetting WIDGET_HIDE_FRAME = new FeatureBoolSetting("locket_extra_widget_hide_frame",
                    false, LocketPreferences.PROVIDER, "customWidget")
            .desc("Hides decorative frames on the home screen widget.", "locket.hides_decorative_frames_on_the_home_screen_widget");
    public static final FeatureBoolSetting WIDGET_HIDE_SENDER_AVATAR = new FeatureBoolSetting(
                    "locket_extra_widget_hide_sender_avatar", false, LocketPreferences.PROVIDER, "customWidget")
            .desc("Hides the sender profile avatar on the home screen widget.", "locket.hides_the_sender_profile_avatar_on_the_home_screen_widget");
    public static final FeatureBoolSetting WIDGET_PRIVACY_BLUR = new FeatureBoolSetting(
                    "locket_extra_widget_privacy_blur", false, LocketPreferences.PROVIDER, "customWidget")
            .desc("Blurs widget photos on the home screen until opened.", "locket.blurs_widget_photos_on_the_home_screen_until_opened");
    public static final FeatureBoolSetting WIDGET_NIGHT_DIMMING = new FeatureBoolSetting(
                    "locket_extra_widget_night_dimming", false, LocketPreferences.PROVIDER, "customWidget")
            .desc("Adjusts the widget photo during your sleep window. The photo changes when the widget refreshes.",
                    "locket.desc_widget_night_dimming");
    public static final FeatureBoolSetting YEAR_OF_HORSE_ICON = new FeatureBoolSetting(
                    "locket_extra_year_of_horse_icon", true, LocketPreferences.PROVIDER, "yearOfHorseIcon")
            .desc("Enables the seasonal Year of the Horse app icon. Applies after restart.", "locket.enables_the_seasonal_year_of_the_horse_app_icon_applies_afte");

    public static final FeatureIntSetting PHOTO_QUALITY = new FeatureIntSetting("locket_extra_photo_quality", 80, 50,
                    100, LocketPreferences.PROVIDER, "photoQuality")
            .describe(percent ->
                    percent + "%. Full-photo quality; lower is smaller and faster. Applies to the next photo.")
            .describeLocalized(percent -> LocketStrings.t("locket.desc_photo_quality", percent));
    public static final FeatureIntSetting VIDEO_BITRATE = new FeatureIntSetting("locket_extra_video_bitrate", 1000, 600,
                    1200, LocketPreferences.PROVIDER, "recordVideo")
            .describe(kbps ->
                    kbps + " kbps. Higher keeps more detail but uploads a larger file. Applies to the next video.")
            .describeLocalized(kbps -> LocketStrings.t("locket.desc_video_bitrate", kbps));
    public static final FeatureIntSetting WIDGET_REFRESH_MINUTES = new FeatureIntSetting(
                    "locket_extra_widget_refresh_minutes", 8, 1, 60, LocketPreferences.PROVIDER, "widgetRefresh")
            .describe(minutes -> minutes + (minutes == 1 ? " minute" : " minutes") + ". Applies after restart.")
            .describeLocalized(minutes -> minutes == 1
                    ? LocketStrings.t("locket.desc_refresh_one_minute", minutes)
                    : LocketStrings.t("locket.desc_refresh_minutes", minutes));
    public static final FeatureIntSetting WIDGET_BLUR_STRENGTH = new FeatureIntSetting(
                    "locket_extra_widget_blur_strength", 70, 20, 100, LocketPreferences.PROVIDER, "customWidget")
            .describe(strength -> strength <= 55
                    ? "Light (" + strength + "%)"
                    : strength <= 82 ? "Medium (" + strength + "%)" : "Heavy (" + strength + "%)")
            .describeLocalized(strength -> strength <= 55
                    ? LocketStrings.t("locket.desc_blur_light", strength)
                    : strength <= 82
                            ? LocketStrings.t("locket.desc_blur_medium", strength)
                            : LocketStrings.t("locket.desc_blur_heavy", strength));
    public static final FeatureIntSetting WIDGET_NIGHT_BRIGHTNESS = new FeatureIntSetting(
            "locket_extra_widget_night_brightness", 40, 0, 100, LocketPreferences.PROVIDER, "customWidget");
    public static final FeatureIntSetting WIDGET_NIGHT_OPACITY = new FeatureIntSetting(
            "locket_extra_widget_night_opacity", 100, 0, 100, LocketPreferences.PROVIDER, "customWidget");
    public static final FeatureIntSetting MAX_VIDEO_LENGTH_SECONDS = new FeatureIntSetting(
                    "locket_extra_max_video_length_seconds", 60, 1, 60, LocketPreferences.PROVIDER, "recordVideo")
            .describe(seconds ->
                    seconds + " seconds. Recordings stop at this length. Applies to the next video you record.")
            .describeLocalized(seconds -> LocketStrings.t("locket.desc_max_video_seconds", seconds));
    public static final FeatureIntSetting STREAK_SPOOF_DAYS = new FeatureIntSetting("locket_extra_streak_spoof_days", 0,
                    0, 36500, LocketPreferences.PROVIDER, "streakSpoof")
            .describe(days -> days > 0 ? days + " days" : "Real streak")
            .describeLocalized(days -> days > 0
                    ? LocketStrings.t("locket.d_days", days)
                    : LocketStrings.t("locket.real_streak"));
    public static final FeatureIntSetting BIOMETRIC_TIMEOUT = new FeatureIntSetting(
                    "locket_extra_biometric_timeout_sec", 60, LocketPreferences.PROVIDER, "biometricLock")
            .describe(seconds -> seconds <= 0
                    ? "Immediately"
                    : seconds < 60 ? seconds + " seconds" : seconds == 60 ? "1 minute" : (seconds / 60) + " minutes")
            .describeLocalized(seconds -> seconds <= 0
                    ? LocketStrings.t("locket.immediately")
                    : seconds < 60
                            ? LocketStrings.t("locket.d_seconds", seconds)
                            : seconds == 60
                                    ? LocketStrings.t("locket.one_minute")
                                    : LocketStrings.t("locket.d_minutes", seconds / 60));
    public static final int MIN_CUSTOM_VIDEO_SIZE = 64;
    public static final int MAX_CUSTOM_VIDEO_SIZE = 2160;
    public static final FeatureIntSetting VIDEO_SIZE = new FeatureIntSetting(
                    "locket_extra_video_size", 0, LocketPreferences.PROVIDER, "videoCrop") {
                @Override
                protected Integer validate(Integer value) {
                    if (value == null) return defaultValue();
                    if (value == 0) return 0;
                    if (value < MIN_CUSTOM_VIDEO_SIZE || value > MAX_CUSTOM_VIDEO_SIZE) return defaultValue();
                    return value & ~1;
                }
            }
            .describe(size -> size <= 0
                    ? "Auto (fit 6 MiB). Applies to the next video."
                    : size + "x" + size + ". Applies to the next video.")
            .describeLocalized(size -> size <= 0
                    ? LocketStrings.t("locket.auto_fit_6_mib_applies_to_the_next_video")
                    : LocketStrings.t("locket.desc_video_size", size, size));
    public static final FeatureChoiceSetting<Integer> PHOTO_UPLOAD_SIZE = new FeatureChoiceSetting<>(
                    "locket_extra_photo_upload_size", 1440, LocketPreferences.PROVIDER, "photoUploadSize",
                    1440, 2160, 3840, 7680)
            .describe(size -> size + " px. Gallery photos are kept up to this size. Applies after restart.")
            .describeLocalized(size -> LocketStrings.t("locket.desc_photo_upload_size", size));
    public static final FeatureIntSetting PHOTO_UPLOAD_QUALITY = new FeatureIntSetting(
                    "locket_extra_photo_upload_quality", 92, 50, 100, LocketPreferences.PROVIDER, "photoUploadSize")
            .describe(percent -> percent + "%. Gallery JPEG quality. 100 keeps original detail. Applies after restart.")
            .describeLocalized(percent -> LocketStrings.t("locket.desc_photo_upload_quality", percent));
    public static final FeatureChoiceSetting<Integer> TIMER_SECONDS = new FeatureChoiceSetting<>("locket_extra_timer_seconds", 3, LocketPreferences.PROVIDER, "cameraTimer", 3, 5, 10);
    public static final FeatureLongSetting TIME_SPOOF_MILLIS = new FeatureLongSetting("locket_extra_time_spoof_millis",
                    0L, LocketPreferences.PROVIDER, "timeSpoof")
            .describe(millis -> millis <= 0
                    ? "Not set"
                    : new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US)
                            .format(new java.util.Date(millis)))
            .describeLocalized(millis -> millis <= 0
                    ? LocketStrings.t("locket.not_set")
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
            })
            .describeLocalized(color -> {
                String upper = color == null ? "" : color.toUpperCase(java.util.Locale.US);
                for (int i = 0; i < GOLD_COLOR_OPTIONS.length; i++) {
                    if (GOLD_COLOR_OPTIONS[i][0].equals(upper)) {
                        return LocketStrings.t(GOLD_COLOR_NAME_IDS[i]) + LocketStrings.t("locket.desc_gold_suffix");
                    }
                }
                return LocketStrings.t("locket.locket_yellow_applies_after_restart");
            });
    public static final FeatureBoolSetting GOLD_BADGE = new FeatureBoolSetting("locket_extra_gold_badge",
                    true, LocketPreferences.PROVIDER, "goldBadge")
            .desc("Shows the Gold badge on your own profile and account menu. Applies after restart.", "locket.shows_the_gold_badge_on_your_own_profile_and_account_menu_ap");
    public static final FeatureStringSetting CAMERA_FILM_STYLE = new FeatureStringSetting(
                    "locket_extra_camera_film_style", LocketFilmStyle.ORIGINAL_ID,
                    LocketPreferences.PROVIDER, "cameraFilmStyle")
            .describe(id -> LocketFilmStyle.labelFor(id))
            .describeLocalized(LocketSettings::filmStyleLabel);
    public static final FeatureStringSetting CUSTOM_CAPTIONS_SPEC = new FeatureStringSetting("locket_extra_custom_captions_spec", "", LocketPreferences.PROVIDER, "customCaptionsStudio");
    public static final FeatureStringSetting DEFAULT_REACTION = new FeatureStringSetting(
                    "locket_extra_default_reaction", "", LocketPreferences.PROVIDER, "defaultReaction")
            .describe(emoji -> emoji == null || emoji.isEmpty() ? "Locket's order" : emoji)
            .describeLocalized(emoji -> emoji == null || emoji.isEmpty()
                    ? LocketStrings.t("locket.locket_s_order")
                    : emoji);
    public static final FeatureIntSetting UI_DENSITY = new FeatureIntSetting("locket_extra_ui_density",
            LocketUiDensity.SYSTEM,
            LocketPreferences.PROVIDER, "uiDensity") {
        @Override
        protected Integer validate(Integer value) {
            return LocketUiDensity.normalizeChoice(value == null ? defaultValue() : value);
        }
    };
    public static final FeatureStringSetting CUSTOM_FONT = new FeatureStringSetting("locket_extra_custom_font", "",
                    LocketPreferences.PROVIDER, "customFont")
            .describe(family -> family == null || family.isEmpty() ? "System" : family)
            .describeLocalized(family -> family == null || family.isEmpty()
                    ? LocketStrings.t("locket.system")
                    : family);
    public static final FeatureStringSetting CUSTOM_QUICK_REACTIONS = new FeatureStringSetting("locket_extra_custom_quick_reactions", "", LocketPreferences.PROVIDER, "customQuickReactions");
    public static final FeatureStringSetting ZOOM_PILL_STOPS = new FeatureStringSetting(
            "locket_extra_zoom_pill_stops", "0.5,1,2", LocketPreferences.PROVIDER, "zoomPill");
    public static final FeatureBoolSetting HIDE_CORNER_ZOOM = new FeatureBoolSetting(
            "locket_extra_hide_corner_zoom", true, LocketPreferences.PROVIDER, "hideCornerZoom");

    public static void markZoomPillPatchApplied() { markApplied("zoomPill"); }
    public static void markHideCornerZoomPatchApplied() { markApplied("hideCornerZoom"); }

    public static final FeatureStringSetting ZOOM_TAP_STOPS = new FeatureStringSetting("locket_extra_zoom_tap_stops", "0.5,1,2,3", LocketPreferences.PROVIDER, "zoomTapStops");
    public static final FeatureStringSetting CONFIG_OVERRIDES = new FeatureStringSetting("locket_extra_config_overrides", null, LocketPreferences.PROVIDER, "configEditor");
    public static final FeatureStringSetting SPOOF_LATITUDE = new FeatureStringSetting("locket_extra_spoof_latitude", "", LocketPreferences.PROVIDER, "locationSpoof");
    public static final FeatureStringSetting SPOOF_LONGITUDE = new FeatureStringSetting("locket_extra_spoof_longitude", "", LocketPreferences.PROVIDER, "locationSpoof");

    public static final FeatureBoolSetting OLED_BLACK = new FeatureBoolSetting("locket_extra_oled_black", false,
                    LocketPreferences.PROVIDER, "oledBlack")
            .desc(
                    "Uses pure #000000 black backgrounds on dark surfaces and system bars for OLED displays. Applies after restart.", "locket.uses_pure_000000_black_backgrounds_on_dark_surfaces_and_syst");
    public static final FeatureBoolSetting QUICK_SNAP = new FeatureBoolSetting("locket_extra_quick_snap", false,
                    LocketPreferences.PROVIDER, "quickSnap")
            .desc(
                    "The shutter sends the photo at once to all your friends. No review screen or animation, only a short message. Takes effect immediately.", "locket.pressing_the_shutter_button_immediately_sends_the_locket_wit");
    public static final FeatureBoolSetting SEND_WHOOSH = new FeatureBoolSetting("locket_extra_send_whoosh", true,
                    LocketPreferences.PROVIDER, "sendWhoosh")
            .desc("Plays a short custom whoosh after a Locket is sent successfully. Takes effect immediately.",
                    "locket.send_whoosh_description");
    public static final FeatureBoolSetting FRIEND_NICKNAMES_ENABLED = new FeatureBoolSetting(
                    "locket_extra_friend_nicknames_enabled", true, LocketPreferences.PROVIDER, "friendNickname")
            .desc("Replaces friend display names with custom nicknames you set. Takes effect immediately.", "locket.replaces_friend_display_names_with_custom_nicknames_you_set");
    public static final FeatureBoolSetting FRIEND_LAST_SEND_ENABLED = new FeatureBoolSetting(
                    "locket_extra_friend_last_send_enabled", true, LocketPreferences.PROVIDER, "friendLastSend")
            .desc(
                    "Tracks and displays the date and relative time ago of each friend's latest Locket. Takes effect immediately.", "locket.tracks_and_displays_the_date_and_relative_time_ago_of_each_f");
    public static final FeatureBoolSetting PIN_FRIENDS = new FeatureBoolSetting("locket_extra_pin_friends", true,
                    LocketPreferences.PROVIDER, "pinFriends")
            .desc(
                    "Keeps pinned friends and groups first in the friend list, send row, History picker and chats. Long-press a friend, or hold a chat, to pin.", "locket.desc_pin_friends");
    public static final FeatureStringSetting PINNED_IDS = new FeatureStringSetting("locket_extra_pinned_ids", "", LocketPreferences.PROVIDER, "pinFriends");
    public static final FeatureBoolSetting PRIVATE_UPLOAD = new FeatureBoolSetting("locket_extra_private_upload", true,
                    LocketPreferences.PROVIDER, "privateUpload")
            .desc(
                    "Adds an Only me choice to the send row. The Locket goes to your own History and nobody else. It is still stored on Locket's servers.", "locket.desc_private_upload");
    public static final FeatureBoolSetting DUAL_CAMERA = new FeatureBoolSetting("locket_extra_dual_camera", true,
                    LocketPreferences.PROVIDER, "dualCamera")
            .desc(
                    "Adds a dual camera tool to the viewfinder drawer. One photo from the back and front cameras, with a small picture you can move or tap to swap.", "locket.desc_dual_camera");
    public static final FeatureBoolSetting CROP_ROTATE = new FeatureBoolSetting("locket_extra_crop_rotate", true,
                    LocketPreferences.PROVIDER, "cropRotate")
            .desc(
                    "Adds a Crop button to the photo review screen, with rotate and straighten.", "locket.desc_crop_rotate");
    public static final FeatureBoolSetting COUNTDOWN_STICKER = new FeatureBoolSetting(
                    "locket_extra_countdown_sticker", true, LocketPreferences.PROVIDER, "countdownSticker")
            .desc("Adds a countdown or milestone date sticker to photos on the review screen.",
                    "locket.desc_countdown_sticker");
    public static final FeatureBoolSetting FRONT_FLASH_COLOR_ENABLED = new FeatureBoolSetting(
                    "locket_extra_front_flash_color_enabled", false, LocketPreferences.PROVIDER, "frontFlashColor")
            .desc(
                    "Uses your colour for the screen light when you shoot with the front camera and flash. Off keeps Locket's white.", "locket.front_flash_color_note");
    public static final FeatureIntSetting FRONT_FLASH_COLOR = new FeatureIntSetting(
                    "locket_extra_front_flash_color", 0xFFFFFFFF, LocketPreferences.PROVIDER, "frontFlashColor");
    public static final FeatureBoolSetting CHAT_PREVIEW = new FeatureBoolSetting("locket_extra_chat_preview", true,
                    LocketPreferences.PROVIDER, "chatPreview")
            .desc(
                    "Hold a conversation in the Chat list to read its latest message without opening it or marking it as seen.", "locket.chat_preview_note");
    public static final FeatureBoolSetting HISTORY_DOUBLE_TAP = new FeatureBoolSetting(
                    "locket_extra_history_double_tap", true, LocketPreferences.PROVIDER, "historyDoubleTap")
            .desc(
                    "Double-tap a friend's Locket in History to send a yellow heart.", "locket.history_double_tap_note");
    public static final FeatureStringSetting CUSTOM_APP_ICON = new FeatureStringSetting(
            "locket_extra_custom_app_icon", "", LocketPreferences.PROVIDER, "customAppIcon");
    public static void markCustomAppIconPatchApplied() { markApplied("customAppIcon"); }
    public static final FeatureStringSetting STREAK_REMINDER_TIME = new FeatureStringSetting(
            "locket_extra_streak_reminder_time", "20:00", LocketPreferences.PROVIDER, "streakKeeper");

    public static final FeatureBoolSetting STREAK_REMINDER = new FeatureBoolSetting(
            "locket_extra_streak_reminder", false, LocketPreferences.PROVIDER, "streakKeeper");
    public static final FeatureStringSetting STREAK_LIT_DAY = new FeatureStringSetting(
            "locket_extra_streak_lit_day", "", LocketPreferences.PROVIDER, "streakKeeper");

    public static final FeatureBoolSetting STREAK_KEEPER = new FeatureBoolSetting("locket_extra_streak_keeper", false,
                    LocketPreferences.PROVIDER, "streakKeeper")
            .desc(
                    "On a day without a Locket, sends one blank photo that only you can see when you open the app. It appears in your own History.", "locket.streak_keeper_note");
    public static final FeatureStringSetting STREAK_KEEPER_STATE = new FeatureStringSetting(
                    "locket_extra_streak_keeper_state", "", LocketPreferences.PROVIDER, "streakKeeper");
    public static final FeatureBoolSetting LEVEL_LINE = new FeatureBoolSetting("locket_extra_level_line", true,
                    LocketPreferences.PROVIDER, "levelLine")
            .desc(
                    "Shows a thin horizon line over the camera. It turns yellow when the phone is level and is never in the photo.", "locket.desc_level_line");
    public static final FeatureBoolSetting SHAKE_TO_FLIP = new FeatureBoolSetting("locket_extra_shake_to_flip", false,
                    LocketPreferences.PROVIDER, "shakeToFlip")
            .desc("Flick your wrist while the camera preview is open to switch lenses.", "locket.desc_shake_to_flip");
    public static final FeatureBoolSetting POCKET_SHUTTER = new FeatureBoolSetting("locket_extra_pocket_shutter", false,
                    LocketPreferences.PROVIDER, "pocketShutter")
            .desc("Blocks new captures when the proximity sensor is covered over the live viewfinder. Recording stops still work.", "locket.desc_pocket_shutter");
    public static final FeatureBoolSetting BATTERY_TAG = new FeatureBoolSetting("locket_extra_battery_tag", true,
                    LocketPreferences.PROVIDER, "batteryTag")
            .desc(
                    "Adds a caption card with your battery level at the moment of capture. Write {battery} in a custom caption to use it there too.", "locket.desc_battery_tag");
    public static final FeatureBoolSetting NOW_PLAYING = new FeatureBoolSetting(
                    "locket_extra_now_playing_any_app", false, LocketPreferences.PROVIDER, "nowPlaying")
            .desc(
                    "Uses the media session of another music app (YouTube Music, NCT, Zing MP3, Spotify…) for the Now Playing music caption. Requires notification access.", "locket.desc_now_playing_any_app");
    public static final FeatureBoolSetting CAPTION_TAGS = new FeatureBoolSetting("locket_extra_caption_tags", true,
                    LocketPreferences.PROVIDER, "captionTags")
            .desc(
                    "Adds {time}, {date} and {streak} placeholders for custom caption cards. Values are fixed at capture time.", "locket.desc_caption_tags");
    public static final FeatureBoolSetting GIF_TO_VIDEO = new FeatureBoolSetting("locket_extra_gif_to_video", true,
                    LocketPreferences.PROVIDER, "gifToVideo")
            .desc(
                    "Converts an animated GIF picked from the gallery into a video Moment. Applies to subsequent picks.", "locket.desc_gif_to_video");
    public static final FeatureBoolSetting ZOOM_WHILE_RECORDING = new FeatureBoolSetting(
                    "locket_extra_zoom_while_recording", true, LocketPreferences.PROVIDER, "zoomWhileRecording")
            .desc(
                    "Keeps the zoom button and tap-to-zoom active while recording video.", "locket.desc_zoom_while_recording");
    public static final FeatureBoolSetting WIDGET_FRIENDS = new FeatureBoolSetting("locket_extra_widget_friends", true,
                    LocketPreferences.PROVIDER, "widgetFriends")
            .desc(
                    "Shows only the friends you choose on the widget. A Locket from anyone else leaves the current photo in place.", "locket.desc_widget_friends");
    public static final FeatureStringSetting WIDGET_FRIEND_IDS = new FeatureStringSetting("locket_extra_widget_friend_ids", "", LocketPreferences.PROVIDER, "widgetFriends");
    public static final FeatureBoolSetting WIDGET_FRIENDS_CHANGED = new FeatureBoolSetting("locket_extra_widget_friends_changed", false, LocketPreferences.PROVIDER, "widgetFriends");
    public static final FeatureBoolSetting WIDGET_DOUBLE_TAP = new FeatureBoolSetting("locket_extra_widget_double_tap", true,
                    LocketPreferences.PROVIDER, "widgetDoubleTap")
            .desc(
                    "Double-tap the widget photo to send a yellow heart without opening Locket. A single tap opens Locket after a short moment.", "locket.desc_widget_double_tap");
    public static final FeatureBoolSetting LOW_DATA = new FeatureBoolSetting("locket_extra_low_data", false,
                    LocketPreferences.PROVIDER, "lowData")
            .desc(
                    "On mobile data and hotspots, videos show a still picture and load only when you tap Play. Wi-Fi is not affected.", "locket.desc_low_data");
    public static final FeatureBoolSetting DATA_SAVER = new FeatureBoolSetting("locket_extra_data_saver", false,
                    LocketPreferences.PROVIDER, "dataSaver")
            .desc(
                    "Lowers outgoing upload thumbnail size and quality to save mobile data. Overrides HQ Thumbnails while on. Applies after restart.", "locket.lowers_outgoing_upload_thumbnail_size_and_quality_to_save_mo");
    public static final FeatureBoolSetting WIDGET_PAUSE_NIGHT = new FeatureBoolSetting(
                    "locket_extra_widget_pause_night", false, LocketPreferences.PROVIDER, "widgetRefresh")
            .desc("Pauses widget refreshes during your sleep hours window. Takes effect immediately.", "locket.pauses_widget_refreshes_during_your_sleep_hours_window_takes");
    public static final FeatureBoolSetting WIDGET_PAUSE_LOW_BATTERY = new FeatureBoolSetting(
                    "locket_extra_widget_pause_low_battery", false, LocketPreferences.PROVIDER, "widgetRefresh")
            .desc(
                    "Pauses widget refreshes at or below the chosen battery percentage or while Power Saver is on. Takes effect immediately.", "locket.pauses_widget_refreshes_at_or_below_the_chosen_battery_perce");
    public static final FeatureIntSetting WIDGET_NIGHT_START_HOUR = new FeatureIntSetting(
                    "locket_extra_widget_night_start_hour", 23, 0, 23, LocketPreferences.PROVIDER, "widgetRefresh")
            .describe(hour -> hour + ":00. Start of the sleep window.")
            .describeLocalized(hour -> LocketStrings.t("locket.desc_night_start", hour));
    public static final FeatureIntSetting WIDGET_NIGHT_END_HOUR = new FeatureIntSetting(
                    "locket_extra_widget_night_end_hour", 6, 0, 23, LocketPreferences.PROVIDER, "widgetRefresh")
            .describe(hour -> hour + ":00. End of the sleep window.")
            .describeLocalized(hour -> LocketStrings.t("locket.desc_night_end", hour));
    public static final FeatureIntSetting WIDGET_LOW_BATTERY_PCT = new FeatureIntSetting(
                    "locket_extra_widget_low_battery_pct", 15, 5, 50, LocketPreferences.PROVIDER, "widgetRefresh")
            .describe(percent -> percent + "%. Pause widget refreshes at or below this battery level.")
            .describeLocalized(percent -> LocketStrings.t("locket.desc_low_battery", percent));
    public static final FeatureStringSetting FRIEND_NICKNAMES = new FeatureStringSetting("locket_extra_friend_nicknames", "{}", LocketPreferences.PROVIDER, "friendNickname");
    public static final FeatureStringSetting FRIEND_LAST_SEND = new FeatureStringSetting("locket_extra_friend_last_send", "{}", LocketPreferences.PROVIDER, "friendLastSend");
    public static final FeatureBoolSetting VIP_AUTO_SAVE = new FeatureBoolSetting("locket_extra_vip_auto_save", false,
                    LocketPreferences.PROVIDER, "vipAutoSave")
            .desc(
                    "Automatically saves incoming photos and videos from starred VIP friends to your chosen folder. Takes effect immediately.", "locket.automatically_saves_incoming_photos_and_videos_from_starred");
    public static final FeatureStringSetting VIP_SAVE_BASE_DIR = new FeatureStringSetting(
                    "locket_extra_vip_save_base_dir", "Pictures/Locket", LocketPreferences.PROVIDER, "vipAutoSave")
            .describe(dir -> dir == null || dir.trim().isEmpty() ? "Pictures/Locket" : dir.trim())
            .describeLocalized(dir -> dir == null || dir.trim().isEmpty()
                    ? LocketStrings.t("locket.pictures_locket")
                    : dir.trim());
    public static final FeatureBoolSetting VIP_PER_PERSON_SUBFOLDER = new FeatureBoolSetting(
                    "locket_extra_vip_per_person_subfolder", true, LocketPreferences.PROVIDER, "vipAutoSave")
            .desc(
                    "Saves each VIP friend's moments into their own subfolder (e.g., Pictures/image/Lmao). Takes effect immediately.", "locket.saves_each_vip_friend_s_moments_into_their_own_subfolder_e_g");
    public static final FeatureBoolSetting HISTORY_SEARCH_BOOKMARKS = new FeatureBoolSetting(
                    "locket_extra_history_search_bookmarks", true, LocketPreferences.PROVIDER, "historySearchBookmarks")
            .desc("Enables live History Search & Filters and the offline Bookmarks Vault. Takes effect immediately.", "locket.enables_live_history_search_filters_and_the_offline_bookmark");
    public static final FeatureBoolSetting QUICK_ACTION_PILL = new FeatureBoolSetting("locket_extra_quick_action_pill",
                    true, LocketPreferences.PROVIDER, "historyBridge")
            .desc(
                    "Shows the floating quick-action pill on Viewfinder and History. Choose its buttons below. Takes effect immediately.", "locket.shows_the_floating_quick_action_pill_on_viewfinder_bookmark");
    public static final FeatureBoolSetting PILL_SHOW_BOOKMARK = new FeatureBoolSetting(
                    "locket_extra_pill_show_bookmark", true, LocketPreferences.PROVIDER, "historySearchBookmarks")
            .desc("Shows the Bookmark icon in the floating quick-action pill. Takes effect immediately.", "locket.shows_the_bookmark_icon_in_the_floating_quick_action_pill_ta");
    public static final FeatureBoolSetting PILL_SHOW_SEARCH = new FeatureBoolSetting("locket_extra_pill_show_search",
                    true, LocketPreferences.PROVIDER, "historySearchBookmarks")
            .desc("Shows the Search icon in the floating quick-action pill. Takes effect immediately.", "locket.shows_the_search_icon_in_the_floating_quick_action_pill_take");
    public static final FeatureBoolSetting PILL_SHOW_VIP = new FeatureBoolSetting("locket_extra_pill_show_vip", true,
                    LocketPreferences.PROVIDER, "vipAutoSave")
            .desc("Shows the Add to VIP icon in the History floating quick-action pill. Takes effect immediately.", "locket.shows_the_add_to_vip_icon_in_the_history_floating_quick_acti");
    public static final FeatureBoolSetting PILL_SHOW_GHOST_VIEW = new FeatureBoolSetting(
                    "locket_extra_pill_show_ghost_view", true, LocketPreferences.PROVIDER, "ghostLockets")
            .desc("Shows the Mark as viewed icon in the History pill while Ghost mode for Lockets is on. Takes effect immediately.", "locket.desc_pill_show_ghost_view");
    public static final FeatureBoolSetting PILL_SHOW_EXPORT = new FeatureBoolSetting("locket_extra_pill_show_export",
                    true, LocketPreferences.PROVIDER, "historyBridge")
            .desc("Shows the Export animation icon in the History pill on friends' videos. Takes effect immediately.", "locket.desc_pill_show_export");
    public static final FeatureBoolSetting PILL_SHOW_METADATA = new FeatureBoolSetting(
                    "locket_extra_pill_show_metadata", true, LocketPreferences.PROVIDER, "historyBridge")
            .desc("Shows the EXIF & Metadata icon in the History pill. Takes effect immediately.", "locket.desc_pill_show_metadata");
    public static final FeatureBoolSetting PILL_SHOW_SHUFFLE = new FeatureBoolSetting("locket_extra_pill_show_shuffle",
                    true, LocketPreferences.PROVIDER, "historySearchBookmarks")
            .desc("Shows the Shuffle icon in the History pill. Takes effect immediately.", "locket.desc_pill_show_shuffle");
    public static final FeatureBoolSetting VIEWFINDER_ICONS_VISIBLE = new FeatureBoolSetting(
                    "locket_extra_viewfinder_icons_visible", true, LocketPreferences.PROVIDER, "viewfinderDrawer")
            .desc("Shows the collapsible viewfinder tools drawer on the camera screen. Takes effect immediately.", "locket.shows_the_collapsible_viewfinder_tools_drawer_on_the_camera");
    public static final FeatureBoolSetting DRAWER_SHOW_GRID = new FeatureBoolSetting("locket_extra_drawer_show_grid",
                    true, LocketPreferences.PROVIDER, "viewfinderDrawer")
            .desc("Shows the composition grid toggle inside the viewfinder drawer. Takes effect immediately.", "locket.shows_the_composition_grid_toggle_inside_the_viewfinder_draw");
    public static final FeatureBoolSetting DRAWER_SHOW_TIMER = new FeatureBoolSetting("locket_extra_drawer_show_timer",
                    true, LocketPreferences.PROVIDER, "viewfinderDrawer")
            .desc("Shows the countdown timer tool inside the viewfinder drawer. Takes effect immediately.", "locket.shows_the_countdown_timer_tool_inside_the_viewfinder_drawer");
    public static final FeatureBoolSetting DRAWER_SHOW_MIC = new FeatureBoolSetting("locket_extra_drawer_show_mic",
                    true, LocketPreferences.PROVIDER, "viewfinderDrawer")
            .desc("Shows the microphone mute toggle inside the viewfinder drawer. Takes effect immediately.", "locket.shows_the_microphone_mute_toggle_inside_the_viewfinder_drawe");
    public static final FeatureBoolSetting DRAWER_SHOW_DRAFTS = new FeatureBoolSetting(
                    "locket_extra_drawer_show_drafts", true, LocketPreferences.PROVIDER, "viewfinderDrawer")
            .desc("Shows the drafts shortcut inside the viewfinder drawer. Takes effect immediately.", "locket.shows_the_drafts_shortcut_inside_the_viewfinder_drawer_takes");
    public static final FeatureBoolSetting DRAWER_SHOW_DUAL = new FeatureBoolSetting("locket_extra_drawer_show_dual",
                    true, LocketPreferences.PROVIDER, "dualCamera")
            .desc("Shows the dual camera tool inside the viewfinder drawer. Takes effect immediately.", "locket.desc_drawer_show_dual");
    public static final FeatureBoolSetting ALWAYS_ON_FLASH = new FeatureBoolSetting("locket_extra_always_on_flash",
                    true, LocketPreferences.PROVIDER, "alwaysOnFlash")
            .desc(
                    "Hold the viewfinder flash icon to latch continuous LED torch (rear) or screen brightness boost (front). Takes effect immediately.", "locket.hold_the_viewfinder_flash_icon_to_latch_continuous_led_torch");
    public static final FeatureIntSetting TORCH_HOLD_DELAY_MS = new FeatureIntSetting(
                    "locket_extra_torch_hold_delay_ms", 350, 200, 1000, LocketPreferences.PROVIDER, "alwaysOnFlash")
            .describe(ms -> ms + " ms. Hold duration on the flash icon to toggle always-on torch.")
            .describeLocalized(ms -> LocketStrings.t("locket.desc_torch_hold", ms));
    public static final FeatureBoolSetting TORCH_AUTO_OFF_AFTER_CAPTURE = new FeatureBoolSetting(
                    "locket_extra_torch_auto_off_after_capture", false, LocketPreferences.PROVIDER, "alwaysOnFlash")
            .desc("Turns off always-on torch automatically after taking a photo. Takes effect immediately.", "locket.turns_off_always_on_torch_automatically_after_taking_a_photo");
    public static final FeatureBoolSetting TORCH_FRONT_BRIGHTNESS_BOOST = new FeatureBoolSetting(
                    "locket_extra_torch_front_brightness_boost", true, LocketPreferences.PROVIDER, "alwaysOnFlash")
            .desc("Raises screen brightness to 100% when holding flash on the front camera. Takes effect immediately.", "locket.raises_screen_brightness_to_100_when_holding_flash_on_the_fr");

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
    public static final FeatureHandle HISTORY_REACTION = new FeatureHandle("historyReaction");
    public static final FeatureHandle KEEP_HOLIDAY_CAPTIONS = new FeatureHandle("keepHolidayCaptions");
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

    /** Localized label for a film-style preset. */
    private static String filmStyleLabel(String id) {
        return LocketFilmStyle.localizedLabelFor(id);
    }

    /**
     * Kept for patched bytecode, which calls this by name; delegates to {@link LocketPreferences}.
     */
    public static void init(Context context) {
        LocketPreferences.init(context);
        LocketLogger.setLevel(getLogLevel());
        LocketLocale.applyToApplication(context);
    }

    // ------------------------------------------------------------------
    // Display language
    // ------------------------------------------------------------------

    private static final String FLUTTER_PREFS_NAME = "FlutterSharedPreferences";
    private static volatile SharedPreferences testFlutterPrefs;

    public static final ChoiceSetting<String> DISPLAY_LANGUAGE =
            new ChoiceSetting<>("locket_extra_display_language", "auto", LocketPreferences.PROVIDER,
                    "auto", "vi", "en");

    /**
     * Resolves the display language: an explicit "vi" or "en" choice wins; "auto" follows the
     * host app's Flutter locale, falling back to English when nothing is available.
     */
    public static String resolveEffectiveLanguage() {
        String configured = DISPLAY_LANGUAGE.get();
        if (LocketStrings.LANG_VI.equals(configured) || LocketStrings.LANG_EN.equals(configured)) {
            return configured;
        }
        SharedPreferences flutter = getFlutterPrefs();
        if (flutter != null) {
            String appLang = flutter.getString("flutter.APP_LANGUAGE_CODE", null);
            if (appLang != null && !appLang.trim().isEmpty()) {
                return normalizeLanguage(appLang);
            }
        }
        return LocketStrings.LANG_EN;
    }

    private static SharedPreferences getFlutterPrefs() {
        SharedPreferences override = testFlutterPrefs;
        if (override != null) {
            return override;
        }
        Context ctx = LocketPreferences.getAppContext();
        return ctx == null ? null : ctx.getSharedPreferences(FLUTTER_PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static String normalizeLanguage(String raw) {
        return raw != null && raw.trim().toLowerCase(Locale.ROOT).startsWith("vi")
                ? LocketStrings.LANG_VI
                : LocketStrings.LANG_EN;
    }

    /** Test hook: binds host-app Flutter preferences for language auto-detection. */
    static void setFlutterPrefsForTest(SharedPreferences flutterPrefs) {
        testFlutterPrefs = flutterPrefs;
    }

    /** Test hook: clears the bound Flutter preferences. */
    static void resetFlutterPrefsForTest() {
        testFlutterPrefs = null;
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

    public static void markSpeedAltitudeOverlayPatchApplied() {
        markApplied("speedAltitudeOverlay");
    }

    public static void markPinFriendsPatchApplied() {
        markApplied("pinFriends");
    }

    public static void markFriendRowInfoPatchApplied() {
        markApplied("friendRowInfo");
    }

    public static void markFriendBirthdayTrackerPatchApplied() {
        markApplied("friendBirthdayTracker");
    }

    public static void markPrivateUploadPatchApplied() {
        markApplied("privateUpload");
    }

    public static void markDualCameraPatchApplied() {
        markApplied("dualCamera");
    }

    public static void markCropRotatePatchApplied() {
        markApplied("cropRotate");
    }

    public static void markCountdownStickerPatchApplied() {
        markApplied("countdownSticker");
    }

    public static void markFrontFlashColorPatchApplied() {
        markApplied("frontFlashColor");
    }

    public static void markChatPreviewPatchApplied() {
        markApplied("chatPreview");
    }

    public static void markHistoryDoubleTapPatchApplied() {
        markApplied("historyDoubleTap");
    }

    public static void markStreakKeeperPatchApplied() {
        markApplied("streakKeeper");
    }

    public static void markLevelLinePatchApplied() {
        markApplied("levelLine");
    }

    public static void markShakeToFlipPatchApplied() {
        markApplied("shakeToFlip");
    }

    public static void markPocketShutterPatchApplied() {
        markApplied("pocketShutter");
    }

    public static void markWidgetFriendsPatchApplied() {
        markApplied("widgetFriends");
    }

    public static void markWidgetDoubleTapPatchApplied() {
        markApplied("widgetDoubleTap");
    }

    public static void markLowDataPatchApplied() {
        markApplied("lowData");
    }

    public static void markAccountSwitcherPatchApplied() {
        markApplied("accountSwitcher");
    }

    public static void markBatteryTagPatchApplied() {
        markApplied("batteryTag");
    }

    public static void markNowPlayingPatchApplied() {
        markApplied("nowPlaying");
    }

    public static void markCaptionTagsPatchApplied() {
        markApplied("captionTags");
    }

    public static void markGifToVideoPatchApplied() {
        markApplied("gifToVideo");
    }

    public static void markZoomWhileRecordingPatchApplied() {
        markApplied("zoomWhileRecording");
    }

    public static void markPhotoUploadSizePatchApplied() {
        markApplied("photoUploadSize");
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
        markApplied("musicCaption");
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
        markApplied("goldBadge");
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

    /** The still option wins if both are ever on, for example after importing settings. */
    public static boolean sendsMotionPhotosAsVideo() {
        return MOTION_PHOTO_VIDEO.isActive() && !MOTION_PHOTO_STILL.isActive();
    }

    public static void markMotionPhotoStillPatchApplied() {
        markApplied("motionPhotoStill");
    }

    public static void markMotionPhotoVideoPatchApplied() {
        markApplied("motionPhotoVideo");
    }

    public static void markCameraFilmStylePatchApplied() {
        markApplied("cameraFilmStyle");
    }

    public static void markCameraExifWatermarkPatchApplied() {
        markApplied("cameraExifWatermark");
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

    public static void markHoldShutterVideoPatchApplied() {
        markApplied("holdShutterVideo");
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

    public static void markPhotoUploadSizeViewerPatchApplied() {
        markApplied("photoUploadSizeViewer");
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

    public static void markUiDensityPatchApplied() {
        markApplied("uiDensity");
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

    public static void markSendWhooshPatchApplied() {
        markApplied("sendWhoosh");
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
            ReflectField senderField = Reflect.declaredField(message.getClass(), "b");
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
        if (!GOLD_BADGE.isApplied() || isPaused()) {
            return server;
        }
        if (pending != null) {
            GOLD_BADGE.set((Context) null, pending);
            return pending;
        }
        return GOLD_BADGE.get();
    }

    public static boolean goldBadgeVisible(boolean serverBadge) {
        if (!GOLD_BADGE.isApplied() || isPaused()) {
            return serverBadge;
        }
        return GOLD_BADGE.get();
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
        return LocketSettings.WIDGET_REFRESH_MINUTES.get() * 60_000L;
    }

    public static int effectiveVideoSize(int stock) {
        if (isPaused()) {
            return stock;
        }
        int size = LocketSettings.VIDEO_SIZE.get();
        return size > 0 ? size : stock;
    }

    /** Max edge Locket uploads gallery photos at, after the photo-size patch. */
    public static int effectivePhotoUploadSize(int stock) {
        if (isPaused() || !PHOTO_UPLOAD_SIZE.isApplied()) {
            return stock;
        }
        int size = PHOTO_UPLOAD_SIZE.get();
        return size > 0 ? size : stock;
    }

    /** JPEG quality in 0..1 for gallery uploads, after the photo-size patch. */
    public static double effectivePhotoUploadQuality(double stock) {
        if (isPaused() || !PHOTO_UPLOAD_QUALITY.isApplied()) {
            return stock;
        }
        return PHOTO_UPLOAD_QUALITY.get() / 100.0;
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

    public static boolean isAccountSwitcherPatchApplied() {
        return isApplied("accountSwitcher");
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

    public static int getWidgetLowBatteryPct() {
        return WIDGET_LOW_BATTERY_PCT.get();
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
