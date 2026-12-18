/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketNative223ConfigBridge.java
// Java / Android API 26+ / O(1) Native 2.2.3+ Remote Config & Feature Flag Bridge

package app.zaxor.extension.locket;

import android.animation.ValueAnimator;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * Intercepts Locket 2.2.3+ Native Kotlin Remote Config string lookups, records live values
 * for {@code LocketRemoteConfigStore}, and applies active Aurora X0R Settings Hub overrides
 * via an O(1) static dispatch table with zero per-call allocations.
 */
@SuppressWarnings("unused")
public final class LocketNative223ConfigBridge {

    private static final class StaticRule {
        final LocketPatchFeature primary;
        final LocketPatchFeature secondary;
        final String overrideValue;

        StaticRule(LocketPatchFeature primary, String overrideValue) {
            this(primary, null, overrideValue);
        }

        StaticRule(LocketPatchFeature primary, LocketPatchFeature secondary, String overrideValue) {
            this.primary = primary;
            this.secondary = secondary;
            this.overrideValue = overrideValue;
        }

        boolean isEnabled(FeatureGate gate) {
            return gate.isActive(primary) || (secondary != null && gate.isActive(secondary));
        }
    }

    interface FeatureGate {
        boolean isActive(LocketPatchFeature feature);
    }

    private static final FeatureGate LIVE_GATE = LocketNative223ConfigBridge::isActive;

    private static final Map<String, String> OBSERVED_VALUES = new ConcurrentHashMap<>();
    private static volatile boolean observedLiveLookup;
    private static final String KEY_LOCAL_GOLD_BADGE = "lp_local_gold_badge_state";
    private static volatile Boolean cachedLocalGoldBadge;
    private static final Map<String, StaticRule> STATIC_RULES = buildStaticRules();
    private static final Pattern MAX_DURATION_PATTERN = Pattern.compile("(\"maximum_duration\"\\s*:\\s*)\\d+");
    private static final Pattern MAX_FRIENDS_PATTERN = Pattern.compile("(\"max_friends_count\"\\s*:\\s*)\\d+");
    // Locket Native 2.4.1+ video-config parser cap lifted by UnlockLocketGoldPatch (10001ms -> 60001ms for 60s recording).
    static final long MAX_NATIVE_223_VIDEO_DURATION_MS = 60_000L;
    private static final String ALL_ENABLED_OVERLAY_ITEMS_JSON =
            "[\"standard\",\"time\",\"static_content\",\"location\",\"weather\",\"review\","
                    + "\"music\",\"streak\",\"link\",\"star_sign\",\"color_palette\",\"poll\"]";
    private static final String ALL_ENABLED_FEATURE_GATES_JSON =
            "{\"app_icon_picker\":\"enabled\",\"camera_roll\":\"enabled\",\"camera_theme\":\"enabled\","
                    + "\"custom_widget_frames\":\"enabled\",\"locket_views\":\"enabled\",\"long_captions\":\"enabled\","
                    + "\"longer_video\":\"enabled\",\"profile_badge\":\"enabled\",\"remove_ads\":\"enabled\","
                    + "\"unlimited_friends\":\"enabled\",\"video\":\"enabled\"}";

    private LocketNative223ConfigBridge() {
    }

    private static Map<String, StaticRule> buildStaticRules() {
        Map<String, StaticRule> rules = new HashMap<>(48);

        // Gold, Feature Gates & Celebrity
        rules.put("android_gold_subscription_override", new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, "true"));
        rules.put("gold_badge_enabled", new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, "true"));
        rules.put("max_friends_count", new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, "999"));
        rules.put("max_friends", new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, "999"));
        rules.put("celebrity_max_friends", new StaticRule(LocketPatchFeature.CELEBRITY_STAR_BADGE, LocketPatchFeature.UNLOCK_LOCKET_GOLD, "9999"));
        rules.put("hit_friend_limit", new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, "false"));
        rules.put("camera_theme", new StaticRule(LocketPatchFeature.CAMERA_FILM_STYLES, LocketPatchFeature.UNLOCK_LOCKET_GOLD, "enabled"));
        rules.put("android_widget_refresh", new StaticRule(LocketPatchFeature.WIDGET_CONTROL, "true"));
        // Boolean flag: when true, Native 2.2.3 ignores feature_gates and marks longer_video DISABLED; keep false so feature_gates takes effect.
        rules.put("android_feature_gates_override", new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, "false"));
        rules.put("feature_gates", new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, ALL_ENABLED_FEATURE_GATES_JSON));
        rules.put("celebrity_waitlist_bypass", new StaticRule(LocketPatchFeature.CELEBRITY_STAR_BADGE, "true"));
        rules.put("android_unsend_message_enabled",
                new StaticRule(LocketPatchFeature.UNSEND_DELETE, LocketPatchFeature.UNSEND_ANY_MESSAGE, "true"));

        // Upsells, Paywall v2, Tooltips & Share Watermark
        rules.put("android_subscribe_gold_button_enabled", new StaticRule(LocketPatchFeature.HIDE_UPSELLS, "false"));
        rules.put("android_paywall_subscription_option_v2_enabled", new StaticRule(LocketPatchFeature.HIDE_UPSELLS, "false"));
        rules.put("android_upsell_features", new StaticRule(LocketPatchFeature.HIDE_UPSELLS, "{}"));
        rules.put("android_hide_settings_regular_invite_banner", new StaticRule(LocketPatchFeature.HIDE_UPSELLS, "true"));
        rules.put("android_qr_code_discovery_tooltips_enabled", new StaticRule(LocketPatchFeature.HIDE_UPSELLS, "false"));
        rules.put("caption_interaction_tips_enabled", new StaticRule(LocketPatchFeature.HIDE_UPSELLS, "false"));
        rules.put("rewarded_referrals_popup_config", new StaticRule(LocketPatchFeature.HIDE_UPSELLS, "{}"));
        rules.put("feature_discovery_popup_config", new StaticRule(LocketPatchFeature.HIDE_UPSELLS, "{}"));
        rules.put("android_rollcall_banner_config", new StaticRule(LocketPatchFeature.HIDE_ROLLCALL_BANNERS, "{}"));
        rules.put("android_history_share_config", new StaticRule(LocketPatchFeature.REMOVE_WATERMARKS, "{}"));

        // Ad-Free History & Friend Card
        rules.put("android_history_ads_enabled", new StaticRule(LocketPatchFeature.REMOVE_ADS, "false"));
        rules.put("android_history_ads_test_ad", new StaticRule(LocketPatchFeature.REMOVE_ADS, "false"));
        rules.put("android_history_ads_first_slot", new StaticRule(LocketPatchFeature.REMOVE_ADS, "999999"));
        rules.put("android_history_ads_interval", new StaticRule(LocketPatchFeature.REMOVE_ADS, "999999"));
        rules.put("android_history_ads_fetch_distance", new StaticRule(LocketPatchFeature.REMOVE_ADS, "0"));
        rules.put("android_history_friend_card_enabled", new StaticRule(LocketPatchFeature.HIDE_HISTORY_FRIEND_CARD, "false"));
        rules.put("daily_reminder_config",
                new StaticRule(LocketPatchFeature.STREAK_NUDGE_SILENCER, LocketPatchFeature.HIDE_UPSELLS, "null"));
        rules.put("signup_survey", new StaticRule(LocketPatchFeature.HIDE_UPSELLS, ""));

        // Feature Unlocks & Camera/UI Tweaks
        rules.put("android_catch_up_enabled", new StaticRule(LocketPatchFeature.UNLOCK_CATCH_UP, "true"));
        rules.put("android_widget_frame_event_enabled", new StaticRule(LocketPatchFeature.MONTHLY_REWIND_247, "true"));
        rules.put("android_overlay_items_enabled",
                new StaticRule(LocketPatchFeature.UNLOCK_OVERLAYS, LocketPatchFeature.FIX_WEATHER_LOCATION_OVERLAYS, ALL_ENABLED_OVERLAY_ITEMS_JSON));
        rules.put("android_overlay_sending_enabled", new StaticRule(LocketPatchFeature.UNLOCK_OVERLAYS, "true"));
        rules.put("android_overlay_receiving_enabled", new StaticRule(LocketPatchFeature.UNLOCK_OVERLAYS, "true"));
        rules.put("overlay_dynamic_captions",
                new StaticRule(LocketPatchFeature.UNLOCK_OVERLAYS, LocketPatchFeature.POLL_STREAK_ZODIAC_CAPTIONS, ALL_ENABLED_OVERLAY_ITEMS_JSON));
        rules.put("music_caption_enabled",
                new StaticRule(LocketPatchFeature.UNLOCK_OVERLAYS, LocketPatchFeature.MUSIC_CAPTION_SPOOFER, "true"));
        rules.put("android_music_caption_send_enabled",
                new StaticRule(LocketPatchFeature.UNLOCK_OVERLAYS, LocketPatchFeature.MUSIC_CAPTION_SPOOFER, "true"));
        rules.put("android_music_caption_enabled",
                new StaticRule(LocketPatchFeature.UNLOCK_OVERLAYS, LocketPatchFeature.MUSIC_CAPTION_SPOOFER, "true"));
        rules.put("android_now_playing_enabled",
                new StaticRule(LocketPatchFeature.UNLOCK_OVERLAYS, LocketPatchFeature.MUSIC_CAPTION_SPOOFER, "true"));
        rules.put("android_weather_caption_enabled",
                new StaticRule(LocketPatchFeature.UNLOCK_OVERLAYS, LocketPatchFeature.FIX_WEATHER_LOCATION_OVERLAYS, "true"));
        rules.put("android_location_caption_enabled",
                new StaticRule(LocketPatchFeature.UNLOCK_OVERLAYS, LocketPatchFeature.FIX_WEATHER_LOCATION_OVERLAYS, "true"));
        rules.put("android_location_caption_recaptcha_enabled",
                new StaticRule(LocketPatchFeature.FIX_WEATHER_LOCATION_OVERLAYS, "false"));
        rules.put("android_orientation_rotation_enabled", new StaticRule(LocketPatchFeature.CAMERA_ORIENTATION_ROTATION, "true"));
        rules.put("android_standalone_ultrawide_enabled",
                new StaticRule(LocketPatchFeature.ALWAYS_SHOW_ZOOM_BUTTON, LocketPatchFeature.INTERACTIVE_ZOOM_PICKER, "true"));
        rules.put("android_standalone_ultrawide",
                new StaticRule(LocketPatchFeature.ALWAYS_SHOW_ZOOM_BUTTON, LocketPatchFeature.INTERACTIVE_ZOOM_PICKER, "true"));
        rules.put("android_user_data_export_enabled", new StaticRule(LocketPatchFeature.ACCOUNT_EXPORT_LINK, "true"));
        rules.put("android_username_suggestions_enabled", new StaticRule(LocketPatchFeature.SHOW_USERNAMES, "true"));
        rules.put("android_username_tip_enabled", new StaticRule(LocketPatchFeature.SHOW_USERNAMES, "true"));
        rules.put("android_year_of_the_horse_icon_enabled", new StaticRule(LocketPatchFeature.APP_ICON_STUDIO, "true"));
        // Native 2.2.3 Rescues: QR Code Profile+Scanner, Email-First Auth & Store Review Bypass
        rules.put("android_qr_code_config",
                new StaticRule(LocketPatchFeature.UNLOCK_QR_CODE, "{\"profile_enabled\":true,\"scanning_enabled\":true}"));
        rules.put("groups_feature_mode", new StaticRule(LocketPatchFeature.UNLOCK_GROUPS_ROLLCALL, "enabled"));
        rules.put("android_auth_config",
                new StaticRule(
                        LocketPatchFeature.SHOW_EMAIL_LOGIN,
                        "{\"sign_in_auth_type_config\":\"email_primary_phone_secondary\",\"create_account_auth_type_config\":\"email_primary_phone_secondary\"}"
                ));
        rules.put("android_store_review_send", new StaticRule(LocketPatchFeature.BYPASS_UPDATES, "false"));
        rules.put("force_upgrade_version_pattern_android", new StaticRule(LocketPatchFeature.BYPASS_UPDATES, "^$"));
        rules.put("recommend_upgrade_version_pattern_android", new StaticRule(LocketPatchFeature.BYPASS_UPDATES, "^$"));

        // Haptics, Privacy Choices & Zero-Telemetry
        rules.put("android_haptics_enabled", new StaticRule(LocketPatchFeature.DISABLE_HAPTICS, "false"));
        rules.put("android_privacy_choices_setting_enabled", new StaticRule(LocketPatchFeature.DISABLE_TRACKING, "true"));
        rules.put("android_v2_sentry_sample_rate", new StaticRule(LocketPatchFeature.DISABLE_TRACKING, "0.0"));
        rules.put("android_v2_readops_logging_sample_rate", new StaticRule(LocketPatchFeature.DISABLE_TRACKING, "0.0"));
        rules.put("android_network_failures_reporting", new StaticRule(LocketPatchFeature.DISABLE_TRACKING, "false"));
        rules.put("android_history_ads_reporting_enabled", new StaticRule(LocketPatchFeature.DISABLE_TRACKING, "false"));
        rules.put("sentry_session_tracking", new StaticRule(LocketPatchFeature.DISABLE_TRACKING, "false"));
        rules.put("remotely_enabled_amplitude_events", new StaticRule(LocketPatchFeature.DISABLE_TRACKING, "[]"));

        // Native 2.4.1 Feature Flags: reCAPTCHA bypass, Upload failure alerts, Groups heartbeat data saver,
        // Birthday unlock, Friends-of-Friends suggestions, Native HQ Camera & Rear Camera settings
        rules.put("android_recaptcha_disabled_actions",
                new StaticRule(LocketPatchFeature.BYPASS_PLAY_INTEGRITY, LocketPatchFeature.FIX_WEATHER_LOCATION_OVERLAYS, "[\"*\"]"));
        rules.put("android_upload_failure_notification_enabled",
                new StaticRule(LocketPatchFeature.UPLOAD_SIZE_DEBUG, LocketPatchFeature.SCHEDULED_LOCKET_QUEUE, "true"));
        rules.put("websocket_groups_heartbeat_interval",
                new StaticRule(LocketPatchFeature.DISABLE_TRACKING, LocketPatchFeature.IOS_SMOOTH_HISTORY_BOOST, "120000"));
        rules.put("birthday_feature_config",
                new StaticRule(LocketPatchFeature.UNLOCK_GROUPS_ROLLCALL, "{\"enabled\":true}"));
        rules.put("fof_suggestions_enabled",
                new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, LocketPatchFeature.SHOW_USERNAMES, "true"));
        rules.put("android_camera_quality_setting_enabled",
                new StaticRule(LocketPatchFeature.HIGH_QUALITY_MEDIA, "true"));
        rules.put("android_high_quality_captures",
                new StaticRule(LocketPatchFeature.HIGH_QUALITY_MEDIA, "true"));
        rules.put("android_camera_selfie_setting_enabled",
                new StaticRule(LocketPatchFeature.DEFAULT_BACK_CAMERA, "true"));
        rules.put("android_open_to_selfie_camera",
                new StaticRule(LocketPatchFeature.DEFAULT_BACK_CAMERA, "false"));
        rules.put("android_send_debug_info",
                new StaticRule(LocketPatchFeature.DISABLE_TRACKING, "false"));
        rules.put("android_history_ads_debug_mode",
                new StaticRule(LocketPatchFeature.DISABLE_TRACKING, "false"));
        rules.put("sentry_sample_rate",
                new StaticRule(LocketPatchFeature.DISABLE_TRACKING, "0.0"));
        rules.put("streak_visualization",
                new StaticRule(LocketPatchFeature.UNLOCK_OVERLAYS, LocketPatchFeature.IOS_SMOOTH_HISTORY_BOOST, "true"));
        rules.put("streak_config",
                new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, LocketPatchFeature.UNLOCK_OVERLAYS,
                        "{\"enabled\":true,\"enable_streak_record\":true,\"minimum_display_count\":0,\"widget_streak_visibility_setting_enabled\":true}"));
        rules.put("rewind_2026_predictions",
                new StaticRule(LocketPatchFeature.MONTHLY_REWIND_247, LocketPatchFeature.UNLOCK_LOCKET_GOLD, "true"));
        rules.put("groups_user_limit",
                new StaticRule(LocketPatchFeature.UNLOCK_GROUPS_ROLLCALL, LocketPatchFeature.UNLOCK_LOCKET_GOLD, "99"));
        rules.put("android_notification_preferences",
                new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, "true"));
        rules.put("color_palette",
                new StaticRule(LocketPatchFeature.UNLOCK_OVERLAYS, LocketPatchFeature.UNLOCK_LOCKET_GOLD, "true"));
        rules.put("android_locket_views_enabled",
                new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, "true"));
        rules.put("android_view_count_enabled",
                new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, "true"));
        rules.put("android_video_gallery_upload_enabled",
                new StaticRule(LocketPatchFeature.CAMERA_ROLL_VIDEO_UPLOAD, LocketPatchFeature.UNLOCK_LOCKET_GOLD, "true"));
        rules.put("android_private_posting_enabled",
                new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, "true"));
        rules.put("custom_widget_frame_upload_enabled",
                new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, "true"));

        // Live 2.5.1 Gold/Premium, Camera Styles, Rewind v2 & Overlays Remote Config flags
        rules.put("camera_styles_premium",
                new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, LocketPatchFeature.CAMERA_FILM_STYLES, "[]"));
        rules.put("calendar_rewind_enabled",
                new StaticRule(LocketPatchFeature.MONTHLY_REWIND_247, "true"));
        rules.put("time_travel_rewind_v2_enabled",
                new StaticRule(LocketPatchFeature.MONTHLY_REWIND_247, "true"));
        rules.put("catch_up_show_nav_bar",
                new StaticRule(LocketPatchFeature.UNLOCK_CATCH_UP, "true"));
        rules.put("moment_views_enabled",
                new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, "true"));
        rules.put("moment_views_v2",
                new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, "true"));
        rules.put("record_moment_views",
                new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, "true"));
        rules.put("notify_moment_views",
                new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, "true"));
        rules.put("reply_moment_photo_enabled",
                new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, "true"));
        rules.put("reply_prototype_enabled",
                new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, "true"));
        rules.put("soft_friend_limit_threshold_count",
                new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, "999"));
        rules.put("user_data_export_enabled",
                new StaticRule(LocketPatchFeature.ACCOUNT_EXPORT_LINK, "true"));
        rules.put("overlays_config",
                new StaticRule(LocketPatchFeature.UNLOCK_OVERLAYS,
                        "{\"legacy_captions_enabled\":true,\"send_enabled\":true,\"view_enabled\":true}"));
        rules.put("overlays_v2_config",
                new StaticRule(LocketPatchFeature.UNLOCK_OVERLAYS,
                        "{\"suggestions_enabled\":true,\"logging_enabled\":false}"));
        rules.put("overlay_navigator_enabled",
                new StaticRule(LocketPatchFeature.UNLOCK_OVERLAYS, "true"));
        rules.put("rollcall_memories_streaks_enabled",
                new StaticRule(LocketPatchFeature.UNLOCK_GROUPS_ROLLCALL, LocketPatchFeature.UNLOCK_LOCKET_GOLD, "true"));
        rules.put("rollcall_tap_to_tag_enabled",
                new StaticRule(LocketPatchFeature.UNLOCK_GROUPS_ROLLCALL, "true"));
        rules.put("celebrity_inbox_limit",
                new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, "50"));
        rules.put("signup_custom_profile_picture",
                new StaticRule(LocketPatchFeature.UNLOCK_LOCKET_GOLD, "true"));
        rules.put("history_gold_upsell_slot_config",
                new StaticRule(LocketPatchFeature.HIDE_UPSELLS,
                        "{\"appearance_probability\":0,\"uid\":\"exp_1\",\"show_first_probability\":0,\"first_slot_position\":999999,\"interval\":999999}"));
        rules.put("amplitude_session_tracking", new StaticRule(LocketPatchFeature.DISABLE_TRACKING, "false"));
        rules.put("android_readops_amplitude_logging", new StaticRule(LocketPatchFeature.DISABLE_TRACKING, "false"));
        rules.put("log_opened_history_to_amplitude", new StaticRule(LocketPatchFeature.DISABLE_TRACKING, "false"));
        rules.put("firestore_amplitude_logging", new StaticRule(LocketPatchFeature.DISABLE_TRACKING, "0"));
        rules.put("firestore_google_analytics_logging", new StaticRule(LocketPatchFeature.DISABLE_TRACKING, "false"));
        rules.put("sentry_error_filter", new StaticRule(LocketPatchFeature.DISABLE_TRACKING, "{}"));

        // High-Clarity Media & Video CDN (preserve Native 2.5.1 .webp thumbnail rule on gs://locket-img)
        rules.put("android_upload_main_image_quality",
                new StaticRule(LocketPatchFeature.HIGH_QUALITY_MEDIA, "0.86"));
        rules.put("upload_main_image_quality",
                new StaticRule(LocketPatchFeature.HIGH_QUALITY_MEDIA, "0.86"));
        rules.put("android_video_player_enabled", new StaticRule(LocketPatchFeature.HIGH_QUALITY_MEDIA, "true"));
        rules.put("android_video_cdn_enabled", new StaticRule(LocketPatchFeature.HIGH_QUALITY_MEDIA, "true"));
        rules.put("android_cdn_in_app_enabled", new StaticRule(LocketPatchFeature.HIGH_QUALITY_MEDIA, "true"));

        // Fast-Load History v4, Friends/Profile Cache & Instant Camera
        rules.put("android_journaling_cached_months",
                new StaticRule(LocketPatchFeature.IOS_SMOOTH_HISTORY_BOOST, LocketPatchFeature.HISTORY_CACHE_AND_EVENTS, "60"));
        rules.put("android_history_v4_paginated",
                new StaticRule(LocketPatchFeature.IOS_SMOOTH_HISTORY_BOOST, LocketPatchFeature.HISTORY_CACHE_AND_EVENTS, "true"));
        rules.put("android_history_manager_v4_page_size", new StaticRule(LocketPatchFeature.IOS_SMOOTH_HISTORY_BOOST, "60"));
        rules.put("android_history_manager_v4_min_results", new StaticRule(LocketPatchFeature.IOS_SMOOTH_HISTORY_BOOST, "30"));
        rules.put("android_friends_cache_threshold_ms", new StaticRule(LocketPatchFeature.IOS_SMOOTH_HISTORY_BOOST, "604800000"));
        rules.put("android_profile_cache_max_stale_ms", new StaticRule(LocketPatchFeature.IOS_SMOOTH_HISTORY_BOOST, "604800000"));
        rules.put("android_fetch_users_batch_size", new StaticRule(LocketPatchFeature.IOS_SMOOTH_HISTORY_BOOST, "100"));
        rules.put("android_camera_settle_wait", new StaticRule(LocketPatchFeature.IOS_SMOOTH_HISTORY_BOOST, "0"));
        rules.put("android_home_trip_top_refresh", new StaticRule(LocketPatchFeature.IOS_SMOOTH_HISTORY_BOOST, "true"));
        rules.put("android_foreground_service_enabled", new StaticRule(LocketPatchFeature.IOS_SMOOTH_HISTORY_BOOST, "true"));

        return Collections.unmodifiableMap(rules);
    }

    public static String resolveOverride(String key, String stockValue) {
        observedLiveLookup = true;
        return resolveOverrideWithGate(key, stockValue, LIVE_GATE);
    }

    static boolean hasObservedCalls() {
        return observedLiveLookup;
    }

    static void resetObservedCallsForTest() {
        observedLiveLookup = false;
    }

    static String resolveOverrideWithGate(String key, String stockValue, FeatureGate gate) {
        if (key == null) {
            return stockValue;
        }
        if (stockValue != null) {
            OBSERVED_VALUES.put(key, stockValue);
        }

        StaticRule rule = STATIC_RULES.get(key);
        if (rule != null && rule.isEnabled(gate)) {
            return rule.overrideValue;
        }

        if (("android_upload_thumbnail_image_size".equals(key)
                || "upload_thumbnail_image_size".equals(key))
                && gate.isActive(LocketPatchFeature.HIGH_QUALITY_MEDIA)) {
            int px = LocketPatchesSettings.getOptionInt(LocketPatchOption.HQ_IMAGE_SIZE_PX);
            if (px < 1020 || px > 1440) {
                px = 1440;
            }
            return Integer.toString(px);
        }
        if (("android_upload_thumbnail_image_quality".equals(key)
                || "upload_thumbnail_image_quality".equals(key))
                && gate.isActive(LocketPatchFeature.HIGH_QUALITY_MEDIA)) {
            int pct = LocketPatchesSettings.getOptionInt(LocketPatchOption.HQ_IMAGE_QUALITY_PCT);
            if (pct < 75 || pct > 100) {
                pct = 88;
            }
            if (gate.isActive(LocketPatchFeature.FORCE_JPEG_UPLOADS) && pct > 85) {
                pct = 85;
            } else if (pct > 88) {
                pct = 88;
            }
            return String.format(java.util.Locale.US, "%.2f", pct / 100.0);
        }
        if ("android_rollcall_enabled".equals(key)) {
            if (gate.isActive(LocketPatchFeature.UNLOCK_GROUPS_ROLLCALL)) {
                return "true";
            }
            if (gate.isActive(LocketPatchFeature.HIDE_ROLLCALL_BANNERS)) {
                return "false";
            }
            return stockValue;
        }
        if ("android_camera_video_recording".equals(key)
                && (gate.isActive(LocketPatchFeature.UNLOCK_LOCKET_GOLD)
                        || gate.isActive(LocketPatchFeature.VIDEO_PASSTHROUGH)
                        || gate.isActive(LocketPatchFeature.HIGH_QUALITY_MEDIA))) {
            int maxSec = LocketPatchesSettings.getOptionInt(LocketPatchOption.HQ_MAX_RECORDING_SEC);
            if (maxSec < 3 || maxSec > 60) {
                maxSec = 60;
            }
            long maxMs = Math.min(maxSec * 1000L, MAX_NATIVE_223_VIDEO_DURATION_MS);
            if (stockValue != null && stockValue.contains("\"maximum_duration\"")) {
                return MAX_DURATION_PATTERN.matcher(stockValue).replaceAll("$1" + maxMs);
            }
            return "{\"default\":{\"maximum_duration\":" + maxMs + "},\"gold\":{\"maximum_duration\":" + maxMs + "}}";
        }
        if ("android_fof_config".equals(key)
                && (gate.isActive(LocketPatchFeature.UNLOCK_LOCKET_GOLD) || gate.isActive(LocketPatchFeature.SHOW_USERNAMES))) {
            if (stockValue != null && !stockValue.trim().isEmpty()) {
                String out = stockValue;
                if (out.contains("\"max_friends_count\"")) {
                    out = MAX_FRIENDS_PATTERN.matcher(out).replaceAll("$1999");
                }
                if (out.contains("\"enabled\":false")) {
                    out = out.replace("\"enabled\":false", "\"enabled\":true");
                }
                return out;
            }
            return "{\"enabled\":true,\"max_friends_count\":999}";
        }
        if ("streak_config".equals(key) && gate.isActive(LocketPatchFeature.STREAK_COUNTER_SPOOFER)) {
            return LocketWave15NativeEngine.buildSpoofedStreakConfigJson();
        }
        if ("overlay_items".equals(key) || "android_overlay_items".equals(key)) {
            boolean unlockAll = gate.isActive(LocketPatchFeature.UNLOCK_OVERLAYS);
            boolean vnActive = gate.isActive(LocketPatchFeature.VIETNAMESE_CAPTION_PRESETS);
            boolean extraActive = gate.isActive(LocketPatchFeature.EXTRA_CAPTION_PRESETS);
            boolean pollActive = gate.isActive(LocketPatchFeature.POLL_STREAK_ZODIAC_CAPTIONS);
            boolean filterActive = gate.isActive(LocketPatchFeature.GRANULAR_CAPTION_FILTERS);
            boolean holidayActive = gate.isActive(LocketPatchFeature.KEEP_HOLIDAY_CAPTIONS);
            if (unlockAll || vnActive || extraActive || pollActive || filterActive || holidayActive) {
                String mergedCustom = vnActive
                        ? LocketCaptionPresets.resolveEffectiveCustomPresets(
                                LocketPatchesSettings.getCustomCaptionsSpec())
                        : "";
                boolean incPoll = (pollActive && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CAPTION_INCLUDE_POLL))
                        || (unlockAll && !pollActive);
                boolean incStreak = (pollActive && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CAPTION_INCLUDE_STREAK))
                        || (unlockAll && !pollActive);
                boolean incStar = (pollActive && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CAPTION_INCLUDE_STAR_SIGN))
                        || (unlockAll && !pollActive);
                boolean showMusic = !filterActive || LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CAPTION_SHOW_MUSIC);
                boolean showWeather = !filterActive || LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CAPTION_SHOW_WEATHER);
                boolean showLocation = !filterActive || LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CAPTION_SHOW_LOCATION);
                boolean showReview = !filterActive || LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CAPTION_SHOW_REVIEW);
                boolean showTime = !filterActive || LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CAPTION_SHOW_TIME);
                boolean showDeco = !filterActive || LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CAPTION_SHOW_DECORATIVE);
                return LocketCaptionPresets.buildOverlayItemsJson(
                        extraActive || unlockAll,
                        vnActive,
                        mergedCustom,
                        LocketI18n.isVietnamese(),
                        incPoll,
                        incStreak,
                        incStar,
                        showMusic,
                        showWeather,
                        showLocation,
                        showReview,
                        showTime,
                        showDeco,
                        holidayActive || unlockAll
                );
            }
        }
        if ("android_v2_camera_config".equals(key)) {
            boolean hq = gate.isActive(LocketPatchFeature.HIGH_QUALITY_MEDIA);
            boolean silent = gate.isActive(LocketPatchFeature.FORCE_SILENT_SHUTTER);
            if (hq || silent) {
                return patchCameraV2Config(stockValue, hq, silent);
            }
        }
        if ("android_rollcall_rendition_config".equals(key) && gate.isActive(LocketPatchFeature.HIGH_QUALITY_MEDIA)) {
            return patchRollcallRenditionConfig(stockValue);
        }
        if ("widget_rewind_monthly_schedule".equals(key) && gate.isActive(LocketPatchFeature.MONTHLY_REWIND_247)) {
            return LocketCaptionPresets.buildMonthlyRewindScheduleJsonNow();
        }
        if ("widget_rewind_event".equals(key) && gate.isActive(LocketPatchFeature.MONTHLY_REWIND_247)) {
            return patchWidgetRewindEvent(stockValue);
        }
        if ("journal_holidays".equals(key) && gate.isActive(LocketPatchFeature.KEEP_HOLIDAY_CAPTIONS)) {
            return patchJournalHolidays(stockValue);
        }
        return stockValue;
    }

    static String patchRollcallRenditionConfig(String stockValue) {
        if (stockValue == null || stockValue.trim().isEmpty()) {
            return stockValue;
        }
        try {
            JSONObject root = new JSONObject(stockValue);
            JSONObject main = root.optJSONObject("main");
            if (main != null) {
                if (main.has("quality") && main.optDouble("quality", 0.0) < 0.86) {
                    main.put("quality", 0.86);
                }
                if (main.has("max_size") && main.optInt("max_size", 0) < 1440) {
                    main.put("max_size", 1440);
                }
                if (main.has("size") && main.optInt("size", 0) < 1440) {
                    main.put("size", 1440);
                }
            }
            JSONObject thumb = root.optJSONObject("thumbnail");
            if (thumb != null) {
                if (thumb.has("quality") && thumb.optDouble("quality", 0.0) < 0.85) {
                    thumb.put("quality", 0.85);
                }
            }
            return root.toString();
        } catch (Throwable ignored) {
            return stockValue;
        }
    }

    static String patchWidgetRewindEvent(String stockValue) {
        if (stockValue == null || stockValue.trim().isEmpty()) {
            return stockValue;
        }
        try {
            JSONObject root = new JSONObject(stockValue);
            boolean modified = false;
            if (root.has("enabled") && !root.optBoolean("enabled", true)) {
                root.put("enabled", true);
                modified = true;
            }
            long nowSec = System.currentTimeMillis() / 1000L;
            long futureSec = nowSec + 7L * 24L * 3600L;
            if (root.has("end") && root.optLong("end", 0L) > 0L && root.optLong("end", 0L) < nowSec) {
                root.put("end", futureSec);
                modified = true;
            }
            if (root.has("banner_end") && root.optLong("banner_end", 0L) > 0L && root.optLong("banner_end", 0L) < nowSec) {
                root.put("banner_end", futureSec);
                modified = true;
            }
            return modified ? root.toString() : stockValue;
        } catch (Throwable ignored) {
            return stockValue;
        }
    }

    static String patchJournalHolidays(String stockValue) {
        if (stockValue == null || stockValue.trim().isEmpty() || "[]".equals(stockValue.trim())) {
            return stockValue;
        }
        try {
            JSONArray arr = new JSONArray(stockValue);
            boolean modified = false;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject item = arr.optJSONObject(i);
                if (item != null && item.has("enabled") && !item.optBoolean("enabled", true)) {
                    item.put("enabled", true);
                    modified = true;
                }
            }
            return modified ? arr.toString() : stockValue;
        } catch (Throwable ignored) {
            return stockValue;
        }
    }

    private static String patchCameraV2Config(String stockValue, boolean hq, boolean silent) {
        try {
            JSONObject root = (stockValue != null && !stockValue.trim().isEmpty())
                    ? new JSONObject(stockValue)
                    : new JSONObject();
            JSONObject defaultCfg = root.optJSONObject("default");
            if (defaultCfg != null) {
                applyCameraV2NodeUpgrade(defaultCfg, hq, silent);
            } else {
                applyCameraV2NodeUpgrade(root, hq, silent);
            }
            JSONArray overrides = root.optJSONArray("overrides");
            if (overrides != null) {
                for (int i = 0; i < overrides.length(); i++) {
                    JSONObject entry = overrides.optJSONObject(i);
                    if (entry != null) {
                        JSONObject cfg = entry.optJSONObject("config");
                        if (cfg != null) {
                            applyCameraV2NodeUpgrade(cfg, hq, silent);
                        }
                    }
                }
            }
            return root.toString();
        } catch (Throwable ignored) {
            return stockValue;
        }
    }

    private static void applyCameraV2NodeUpgrade(JSONObject node, boolean hq, boolean silent) {
        if (node == null) {
            return;
        }
        if (hq) {
            JSONObject photo = node.optJSONObject("photo");
            if (photo == null) {
                photo = new JSONObject();
                try {
                    node.put("photo", photo);
                } catch (Throwable ignored) {
                }
            }
            try {
                photo.put("resolution", "FHD_16_9");
                photo.put("quality_prioritization", "QUALITY");
            } catch (Throwable ignored) {
            }

            JSONObject video = node.optJSONObject("video");
            if (video == null) {
                video = new JSONObject();
                try {
                    node.put("video", video);
                } catch (Throwable ignored) {
                }
            }
            try {
                video.put("resolution", "HD_16_9");
                if (video.optInt("bitrate_kbps", 0) < 6000) {
                    video.put("bitrate_kbps", 6000);
                }
                if (video.optInt("output_size", 0) < 1080) {
                    video.put("output_size", 1080);
                }
            } catch (Throwable ignored) {
            }
        }
        if (silent) {
            try {
                node.put("shutter_sound", "OFF");
            } catch (Throwable ignored) {
            }
        }
    }

    public static Map<String, String> getObservedValues() {
        return Collections.unmodifiableMap(OBSERVED_VALUES);
    }

    /**
     * Returns the 4 Gold Remote Config feature-gate overrides shared across Locket 1.247.3 (RNFB)
     * and Native 2.2.3+ whenever {@link LocketPatchFeature#UNLOCK_LOCKET_GOLD} is enabled (#83).
     */
    static Map<String, String> buildGoldFeatureGateOverrides() {
        Map<String, String> gold = new HashMap<>(4);
        gold.put("android_gold_subscription_override", "true");
        gold.put("gold_badge_enabled", "true");
        gold.put("android_feature_gates_override", "false");
        gold.put("feature_gates", ALL_ENABLED_FEATURE_GATES_JSON);
        return gold;
    }

    /**
     * Intercepts Locket 2.2.3+ Native Gold Badge switch toggle requests ({@code GoldBadgeRequest})
     * when {@link LocketPatchFeature#UNLOCK_LOCKET_GOLD} is active so non-subscribed accounts persist
     * the chosen badge state locally instead of snapping back OFF after the 3s server rejection (#116).
     *
     * @return {@link Boolean#TRUE} when handled locally, or {@code null} to let stock Locket run.
     */
    public static Boolean interceptGoldBadgeToggle(boolean enabled) {
        return interceptGoldBadgeToggleWithGate(enabled, LIVE_GATE);
    }

    static Boolean interceptGoldBadgeToggleWithGate(boolean enabled, FeatureGate gate) {
        if (!gate.isActive(LocketPatchFeature.UNLOCK_LOCKET_GOLD)) {
            return null;
        }
        cachedLocalGoldBadge = enabled;
        LocketPatchesSettings.setExtraString(
                LocketPatchesSettings.getAppContext(),
                KEY_LOCAL_GOLD_BADGE,
                enabled ? "1" : "0"
        );
        LocketPatchesLogger.info("Gold", "Persisted local Gold Badge toggle = " + enabled);
        return Boolean.TRUE;
    }

    /**
     * Resolves {@code GoldAccess.entitled} and {@code GoldAccess.confirmed} on Native 2.2.3+
     * so callers reading those fields directly (such as Camera Roll / gallery upload after
     * server subscription sync) honor {@link LocketPatchFeature#UNLOCK_LOCKET_GOLD} live.
     */
    public static boolean resolveGoldEntitled(boolean stockValue) {
        return resolveGoldEntitledWithGate(stockValue, LIVE_GATE);
    }

    static boolean resolveGoldEntitledWithGate(boolean stockValue, FeatureGate gate) {
        if (gate.isActive(LocketPatchFeature.UNLOCK_LOCKET_GOLD)) {
            return true;
        }
        return stockValue;
    }

    /**
     * Resolves {@code AccountMenuProfile.goldBadgeEnabled} on Native 2.2.3+ from the persisted local
     * Gold Badge toggle when {@link LocketPatchFeature#UNLOCK_LOCKET_GOLD} is active (#116).
     */
    public static boolean resolveLocalGoldBadgeEnabled(boolean stockValue) {
        return resolveLocalGoldBadgeEnabledWithGate(stockValue, LIVE_GATE);
    }

    static boolean resolveLocalGoldBadgeEnabledWithGate(boolean stockValue, FeatureGate gate) {
        if (!gate.isActive(LocketPatchFeature.UNLOCK_LOCKET_GOLD)) {
            return stockValue;
        }
        Boolean local = readLocalGoldBadgeState();
        return local != null ? local : stockValue;
    }

    private static Boolean readLocalGoldBadgeState() {
        Boolean cached = cachedLocalGoldBadge;
        if (cached != null) {
            return cached;
        }
        String stored = LocketPatchesSettings.getExtraString(KEY_LOCAL_GOLD_BADGE, "");
        if ("1".equals(stored)) {
            cachedLocalGoldBadge = Boolean.TRUE;
            return Boolean.TRUE;
        }
        if ("0".equals(stored)) {
            cachedLocalGoldBadge = Boolean.FALSE;
            return Boolean.FALSE;
        }
        return null;
    }

    static void resetLocalGoldBadgeForTest() {
        cachedLocalGoldBadge = null;
        LocketPatchesSettings.setExtraString(LocketPatchesSettings.getAppContext(), KEY_LOCAL_GOLD_BADGE, "");
    }

    /**
     * Hooked in place of {@link ValueAnimator#areAnimatorsEnabled()} on Native 2.2.3+ so
     * emoji reaction &amp; tilt animations remain active even when Android Reduced Motion is enabled.
     */
    public static boolean resolveAnimatorsEnabled() {
        if (isActive(LocketPatchFeature.KEEP_REACTION_ANIMATIONS)) {
            return true;
        }
        return ValueAnimator.areAnimatorsEnabled();
    }

    private static boolean isActive(LocketPatchFeature feature) {
        return LocketPatchesSettings.isApplied(feature) && LocketPatchesSettings.isActive(feature);
    }

    /** Structural hook for Locket 2.5.1 CaptureState recordingDurationMs parameter (default 60s). */
    public static long resolveEffectiveRecordingDurationMs(long stockDurationMs) {
        if (!isActive(LocketPatchFeature.UNLOCK_LOCKET_GOLD)
                && !isActive(LocketPatchFeature.HIGH_QUALITY_MEDIA)
                && !isActive(LocketPatchFeature.VIDEO_PASSTHROUGH)) {
            return stockDurationMs;
        }
        int maxSec = LocketPatchesSettings.getOptionInt(LocketPatchOption.HQ_MAX_RECORDING_SEC);
        if (maxSec < 3 || maxSec > 60) {
            maxSec = 60;
        }
        long targetMs = Math.min(maxSec * 1000L, MAX_NATIVE_223_VIDEO_DURATION_MS);
        return Math.max(stockDurationMs, targetMs);
    }
}
