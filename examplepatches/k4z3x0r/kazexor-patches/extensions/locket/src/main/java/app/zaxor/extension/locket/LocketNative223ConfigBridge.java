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
    private static final Map<String, StaticRule> STATIC_RULES = buildStaticRules();
    private static final Pattern MAX_DURATION_PATTERN = Pattern.compile("(\"maximum_duration\"\\s*:\\s*)\\d+");
    private static final Pattern MAX_FRIENDS_PATTERN = Pattern.compile("(\"max_friends_count\"\\s*:\\s*)\\d+");
    // Locket Native 2.2.3 video-config parser enforces 500 <= maximum_duration < 10001 ms (values > 10000 are rejected back to 2500ms).
    static final long MAX_NATIVE_223_VIDEO_DURATION_MS = 10_000L;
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
        rules.put("android_rollcall_banner_config", new StaticRule(LocketPatchFeature.HIDE_ROLLCALL_BANNERS, "{}"));
        rules.put("android_history_share_config", new StaticRule(LocketPatchFeature.REMOVE_WATERMARKS, "{}"));

        // Ad-Free History & Friend Card
        rules.put("android_history_ads_enabled", new StaticRule(LocketPatchFeature.REMOVE_ADS, "false"));
        rules.put("android_history_ads_test_ad", new StaticRule(LocketPatchFeature.REMOVE_ADS, "false"));
        rules.put("android_history_friend_card_enabled", new StaticRule(LocketPatchFeature.HIDE_HISTORY_FRIEND_CARD, "false"));

        // Feature Unlocks & Camera/UI Tweaks
        rules.put("android_catch_up_enabled", new StaticRule(LocketPatchFeature.UNLOCK_CATCH_UP, "true"));
        rules.put("android_widget_frame_event_enabled", new StaticRule(LocketPatchFeature.MONTHLY_REWIND_247, "true"));
        rules.put("android_overlay_items_enabled", new StaticRule(LocketPatchFeature.UNLOCK_OVERLAYS, "true"));
        rules.put("android_music_caption_send_enabled", new StaticRule(LocketPatchFeature.MUSIC_CAPTION_SPOOFER, "true"));
        rules.put("android_orientation_rotation_enabled", new StaticRule(LocketPatchFeature.CAMERA_ORIENTATION_ROTATION, "true"));
        rules.put("android_standalone_ultrawide_enabled",
                new StaticRule(LocketPatchFeature.ALWAYS_SHOW_ZOOM_BUTTON, LocketPatchFeature.INTERACTIVE_ZOOM_PICKER, "true"));
        rules.put("android_user_data_export_enabled", new StaticRule(LocketPatchFeature.ACCOUNT_EXPORT_LINK, "true"));
        rules.put("android_username_suggestions_enabled", new StaticRule(LocketPatchFeature.SHOW_USERNAMES, "true"));
        rules.put("android_username_tip_enabled", new StaticRule(LocketPatchFeature.SHOW_USERNAMES, "true"));
        rules.put("android_year_of_the_horse_icon_enabled", new StaticRule(LocketPatchFeature.APP_ICON_STUDIO, "true"));
        // Native 2.2.3 Rescues: QR Code Profile+Scanner, Email-First Auth & Store Review Bypass
        rules.put("android_qr_code_config",
                new StaticRule(LocketPatchFeature.UNLOCK_QR_CODE, "{\"profile_enabled\":true,\"scanning_enabled\":true}"));
        rules.put("android_auth_config",
                new StaticRule(
                        LocketPatchFeature.SHOW_EMAIL_LOGIN,
                        "{\"sign_in_auth_type_config\":\"email_primary_phone_secondary\",\"create_account_auth_type_config\":\"email_primary_phone_secondary\"}"
                ));
        rules.put("android_store_review_send", new StaticRule(LocketPatchFeature.BYPASS_UPDATES, "false"));

        // Haptics, Privacy Choices & Zero-Telemetry
        rules.put("android_haptics_enabled", new StaticRule(LocketPatchFeature.DISABLE_HAPTICS, "false"));
        rules.put("android_privacy_choices_setting_enabled", new StaticRule(LocketPatchFeature.DISABLE_TRACKING, "true"));
        rules.put("android_v2_sentry_sample_rate", new StaticRule(LocketPatchFeature.DISABLE_TRACKING, "0.0"));
        rules.put("android_v2_readops_logging_sample_rate", new StaticRule(LocketPatchFeature.DISABLE_TRACKING, "0.0"));
        rules.put("android_network_failures_reporting", new StaticRule(LocketPatchFeature.DISABLE_TRACKING, "false"));
        rules.put("android_history_ads_reporting_enabled", new StaticRule(LocketPatchFeature.DISABLE_TRACKING, "false"));
        rules.put("remotely_enabled_amplitude_events", new StaticRule(LocketPatchFeature.DISABLE_TRACKING, "[]"));

        // High-Clarity Media & Video CDN
        rules.put("android_upload_thumbnail_image_quality", new StaticRule(LocketPatchFeature.HIGH_QUALITY_MEDIA, "0.92"));
        rules.put("android_upload_thumbnail_image_size", new StaticRule(LocketPatchFeature.HIGH_QUALITY_MEDIA, "2160"));
        rules.put("android_upload_use_webp_thumbnail",
                new StaticRule(LocketPatchFeature.HIGH_QUALITY_MEDIA, LocketPatchFeature.FORCE_JPEG_UPLOADS, "false"));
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
        rules.put("android_friends_cache_threshold_ms", new StaticRule(LocketPatchFeature.IOS_SMOOTH_HISTORY_BOOST, "300000"));
        rules.put("android_profile_cache_max_stale_ms", new StaticRule(LocketPatchFeature.IOS_SMOOTH_HISTORY_BOOST, "3600000"));
        rules.put("android_fetch_users_batch_size", new StaticRule(LocketPatchFeature.IOS_SMOOTH_HISTORY_BOOST, "100"));
        rules.put("android_camera_settle_wait", new StaticRule(LocketPatchFeature.IOS_SMOOTH_HISTORY_BOOST, "0"));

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
                && (gate.isActive(LocketPatchFeature.VIDEO_PASSTHROUGH) || gate.isActive(LocketPatchFeature.HIGH_QUALITY_MEDIA))) {
            int maxSec = LocketPatchesSettings.getOptionInt(LocketPatchOption.HQ_MAX_RECORDING_SEC);
            if (maxSec < 3 || maxSec > 60) {
                maxSec = 10;
            }
            long maxMs = Math.min(maxSec * 1000L, MAX_NATIVE_223_VIDEO_DURATION_MS);
            if (stockValue != null && stockValue.contains("\"maximum_duration\"")) {
                return MAX_DURATION_PATTERN.matcher(stockValue).replaceAll("$1" + maxMs);
            }
            return "{\"default\":{\"maximum_duration\":" + maxMs + "},\"gold\":{\"maximum_duration\":" + maxMs + "}}";
        }
        if ("android_fof_config".equals(key) && gate.isActive(LocketPatchFeature.UNLOCK_LOCKET_GOLD)) {
            if (stockValue != null && stockValue.contains("\"max_friends_count\"")) {
                return MAX_FRIENDS_PATTERN.matcher(stockValue).replaceAll("$1999");
            }
        }
        return stockValue;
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
}
