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
// Handles runtime for Locket.

package me.toidicakhia.extension.locket;

import java.util.Map;
import me.toidicakhia.extension.locket.captions.LocketCaptionPresets;
import me.toidicakhia.extension.locket.captions.LocketCaptionSheetBridge;
import me.toidicakhia.extension.locket.history.LocketMonthlyRewind;
import me.toidicakhia.extension.locket.settings.FeatureBoolSetting;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

@SuppressWarnings("unused")
public final class LocketRuntime {

    private static final String GOLD_KEY = "android_gold_subscription_override";
    private static final String FEATURE_GATES_KEY = "android_feature_gates_override";
    private static final String INDEPENDENT_GATES_CONFIG_KEY = "feature_gates";
    private static final String ROLLCALL_ENABLED_KEY = "android_rollcall_enabled";
    private static final String RESTORE_PURCHASES_KEY = "android_restore_purchases_enabled";
    private static final String HOME_TRIP_TOP_REFRESH_KEY = "android_home_trip_top_refresh";
    private static final Object[][] INDEPENDENT_FEATURE_GATES = {
        {"app_icon_picker", LocketSettings.APP_ICON_PICKER},
        {"camera_roll", LocketSettings.CAMERA_ROLL_GATE},
        {"camera_theme", LocketSettings.CAMERA_THEME},
        {"custom_widget_frames", LocketSettings.CUSTOM_WIDGET_FRAMES},
        {"locket_views", LocketSettings.LOCKET_VIEWS},
        {"long_captions", LocketSettings.LONG_CAPTIONS_ENTITLEMENT},
        {"longer_video", LocketSettings.LONGER_VIDEO_ENTITLEMENT},
        {"video", LocketSettings.VIDEO_ENTITLEMENT},
        {"profile_badge", LocketSettings.PROFILE_BADGE_ENTITLEMENT},
        {"unlimited_friends", LocketSettings.UNLIMITED_FRIENDS_ENTITLEMENT},
    };

    /** The exact 2.6.2 registry; other/future members must survive unchanged. */
    private static final String[] NATIVE_FEATURE_GATE_NAMES = {
        "app_icon_picker", "camera_roll", "camera_theme", "custom_widget_frames",
        "locket_views", "long_captions", "longer_video", "video", "profile_badge",
        "unlimited_friends", "remove_ads",
    };

    private static final String GROUPS_MODE_KEY = "groups_feature_mode";
    private static final String GROUPS_LIMIT_KEY = "groups_user_limit";
    private static final String BIRTHDAY_CONFIG_KEY = "birthday_feature_config";
    private static final String HISTORY_FRIEND_CARD_KEY = "android_history_friend_card_enabled";
    private static final String UPSELL_FEATURES_KEY = "android_upsell_features";
    private static final String STREAK_CONFIG_KEY = "streak_config";
    private static final String ACCOUNT_DATA_EXPORT_KEY = "android_user_data_export_enabled";
    private static final String MONTHLY_REWIND_SCHEDULE_KEY = "widget_rewind_monthly_schedule";
    private static final String REWIND_EVENT_KEY = "widget_rewind_event";
    private static final String RECAPTCHA_DISABLED_ACTIONS_KEY = "android_recaptcha_disabled_actions";

    /** Native 2.2.3 action names corresponding to Akira's five Hermes gates. */
    private static final String RECAPTCHA_DISABLED_ACTIONS_JSON =
            "[\"signup\",\"send_friend_request\",\"group_membership\","
                    + "\"validate_username\",\"claim_username\",\"suggest_usernames\","
                    + "\"request_user_data_export\"]";
    private static final String CATCH_UP_ENABLED_KEY = "android_catch_up_enabled";
    private static final String PRIVACY_CHOICES_ENABLED_KEY = "android_privacy_choices_setting_enabled";
    private static final String MAX_FRIENDS_COUNT_KEY = "max_friends_count";
    private static final String USERNAME_SUGGESTIONS_ENABLED_KEY = "android_username_suggestions_enabled";
    private static final String USERNAME_TIP_ENABLED_KEY = "android_username_tip_enabled";
    private static final String ULTRAWIDE_ENABLED_KEY = "android_standalone_ultrawide_enabled";
    private static final String YEAR_OF_HORSE_ICON_KEY = "android_year_of_the_horse_icon_enabled";
    private static final String UPLOAD_FAILURE_NOTIFICATION_KEY = "android_upload_failure_notification_enabled";
    private static final String UPLOAD_WEBP_THUMBNAIL_KEY = "android_upload_use_webp_thumbnail";
    private static final String UPLOAD_THUMBNAIL_SIZE_KEY = "android_upload_thumbnail_image_size";
    private static final String UPLOAD_THUMBNAIL_QUALITY_KEY = "android_upload_thumbnail_image_quality";
    private static final String HISTORY_MANAGER_PAGE_SIZE_KEY = "android_history_manager_v4_page_size";
    private static final String HISTORY_MANAGER_MIN_RESULTS_KEY = "android_history_manager_v4_min_results";
    private static final String JOURNALING_CACHED_MONTHS_KEY = "android_journaling_cached_months";
    private static final String FETCH_USERS_BATCH_SIZE_KEY = "android_fetch_users_batch_size";
    private static final String CAPTION_TIPS_ENABLED_KEY = "caption_interaction_tips_enabled";
    private static final String QR_TOOLTIPS_ENABLED_KEY = "android_qr_code_discovery_tooltips_enabled";
    private static final String FEATURE_DISCOVERY_POPUP_KEY = "feature_discovery_popup_config";
    private static final String DAILY_REMINDER_CONFIG_KEY = "daily_reminder_config";
    private static final String STORE_REVIEW_SEND_KEY = "android_store_review_send";
    private static final String OVERLAY_ITEMS_ENABLED_KEY = "android_overlay_items_enabled";

    private static final String ALL_OVERLAYS_ENABLED_JSON =
            "[\"color_palette\",\"poll\",\"weather\",\"location\",\"music\","
                    + "\"music_recognition\",\"time\",\"link\",\"product\",\"review\","
                    + "\"breaking_news\",\"locket_count\",\"quote\",\"standard\","
                    + "\"static_content\",\"status\",\"streak\",\"star_sign\"]";
    private static final String REFERRAL_POPUP_CONFIG_KEY = "rewarded_referrals_popup_config";
    private static final String GOLD_BUTTON_ENABLED_KEY = "android_subscribe_gold_button_enabled";
    private static final String HISTORY_SHARE_CONFIG_KEY = "android_history_share_config";
    private static final String ALL_SHARE_DESTINATIONS_JSON =
            "{\"destinations\":[\"InstagramDirectMessages\",\"SnapchatMessages\",\"Messages\","
                    + "\"WhatsApp\",\"Telegram\",\"Messenger\",\"Line\",\"KakaoTalk\",\"Zalo\","
                    + "\"InstagramStories\"],\"link\":\"invite\"}";
    private static final String PROMINENT_FIND_FRIENDS_KEY = "prominent_find_friends_link_types";
    private static final String PROMINENT_FIND_FRIENDS_JSON =
            "[\"InstagramDirectMessages\",\"SnapchatMessages\",\"Messages\",\"WhatsApp\","
                    + "\"Telegram\",\"Messenger\",\"Line\",\"KakaoTalk\"]";
    private static final String FRIENDS_CACHE_THRESHOLD_KEY = "android_friends_cache_threshold_ms";
    private static final String PROFILE_CACHE_STALE_KEY = "android_profile_cache_max_stale_ms";
    private static final String ORIENTATION_ROTATION_KEY = "android_orientation_rotation_enabled";
    private static final String GROUPS_HEARTBEAT_KEY = "websocket_groups_heartbeat_interval";
    private static final String FOF_CONFIG_KEY = "android_fof_config";

    private static final String FOF_CONFIG_JSON =
            "{\"sort_weights\":{\"contact_with_emoji\":1.0,\"fof_per_mutual\":1.0,"
                    + "\"contact_per_mutual\":1.0,\"with_photo\":1.0,\"random\":0.1},"
                    + "\"dismissed_list_cap\":100,\"collapsed_count\":5,"
                    + "\"hide_mutual_count\":false}";

    private static final String FULL_CAMERA_KEY = "android_full_capture";

    private static final String HISTORY_ADS_KEY = "android_history_ads_enabled";

    private static final String BACK_CAMERA_KEY = "android_back_camera";

    private static final String RECORD_VIDEO_KEY = "android_camera_video_recording";

    private static final String UNSEND_MESSAGE_KEY = "android_unsend_message_enabled";

    private static final String QR_SCANNER_KEY = "android_qr_code_config";

    private static final String UPLOAD_DEBUG_KEY = "android_upload_debug";

    private static final String QUICK_REACTION_KEY = "quick_reaction_params";

    private static final String MUSIC_CAPTION_KEY = "android_music_caption_send_enabled";
    private static final String AUTH_CONFIG_KEY = "android_auth_config";
    private static final String OVERLAY_ITEMS_KEY = "overlay_items";
    private static final String[] CAPTION_DATE_KEYS = {
        "startDate", "endDate", "startAt", "endAt", "dailyStartHour", "dailyEndHour"
    };

    private static final String[][] EXTRA_PRESETS = {
        {"fit_check", "👕", "Fit check", "#0F2027", "#2C5364", "#FFFFFFE6"},
        {"coffee_run", "☕", "Coffee run", "#3E2723", "#6D4C41", "#FFF8E1E6"},
        {"on_my_way", "🏃", "On my way", "#16222A", "#3A6073", "#E3F2FDE6"},
        {"weekend", "🌴", "Weekend", "#134E5E", "#71B280", "#FFFFFFE6"},
        {"good_vibes", "✨", "Good vibes", "#42275A", "#734B6D", "#FCE4ECE6"},
        {"photo_dump", "📸", "Photo dump", "#232526", "#414345", "#F5F5F5E6"},
        {"sunset", "🌅", "Sunset", "#FF512F", "#F09819", "#FFFFFFE6"},
        {"late_night", "🌙", "Late night", "#0B0F1A", "#243B55", "#DDE6F0E6"}
    };
    private static final String[] STOCK_REACTIONS = {"💛", "🔥", "😂", "👍", "💀"};

    private LocketRuntime() {}

    private static String bool(boolean value) {
        return value ? "true" : "false";
    }

    private static final String[] UNLOCK_ALL_SKIP_SUBSTRINGS = {
        "ads", "telemetry", "analytics", "tracking", "reporting",
        "debug", "kill_switch", "emergency", "disabled", "opt_out",
        "subscribe_gold_button"
    };

    static boolean shouldUnlock(String rawKey, String value) {
        if (rawKey == null || (!"false".equals(value) && !"0".equals(value))) {
            return false;
        }
        String key = rawKey.toLowerCase(java.util.Locale.ROOT);
        for (FeatureBoolSetting setting : LocketSettings.NATIVE_ENTITLEMENT_SETTINGS) {
            if (setting.isApplied() && setting.key().equals(rawKey)) {
                return false;
            }
        }
        for (String bad : UNLOCK_ALL_SKIP_SUBSTRINGS) {
            if (key.contains(bad)) {
                return false;
            }
        }
        return key.contains("enabled") || key.contains("unlock") || key.endsWith("_override");
    }

    // Catch-all for gated features added by future app updates: flip every
    // remaining boolean feature switch that is off. Runs before the
    // specific overrides above so deliberate settings still win.
    public static void unlockAllGated(Map<String, String> values) {
        if (values == null || !LocketSettings.UNLOCK_ALL_GATED.isActive()) {
            return;
        }
        int flipped = 0;
        for (Map.Entry<String, String> entry : new java.util.ArrayList<>(values.entrySet())) {
            if (shouldUnlock(entry.getKey(), entry.getValue())) {
                values.put(entry.getKey(), "true");
                flipped++;
            }
        }
        me.toidicakhia.extension.locket.debug.LocketLogger.d("LocketRuntime",
                "Unlock-all-gated flipped " + flipped + " feature switches");
    }

    public static void addConfigConstants(Map<String, String> values) {
        if (values == null) {
            return;
        }
        if (LocketSettings.isPaused()) {
            LocketSettings.captureSnapshot(values);
            return;
        }

        unlockAllGated(values);
        addGoldConfigConstants(values);
        addUnlockSocialConfigConstants(values);
        addUnlockRollcallConfigConstant(values);
        addAccountDataExportConfigConstant(values);
        addMonthlyRewindConfigConstant(values);
        addBypassRecaptchaConfigConstant(values);
        addCatchUpDeckConfigConstant(values);
        addPrivacyChoicesConfigConstant(values);
        addRestorePurchasesConfigConstant(values);
        addHomeTripTopRefreshConfigConstant(values);
        addRaiseFriendLimitConfigConstant(values);
        addUsernameSuggestionsConfigConstant(values);
        addUltrawideCameraConfigConstant(values);
        addYearOfHorseIconConfigConstant(values);
        addUploadFailureNotificationsConfigConstant(values);
        addHqThumbnailsConfigConstants(values);
        me.toidicakhia.extension.locket.network.LocketDataSaver.applyConfigConstants(values);
        addHistoryCacheBoostConfigConstants(values);
        addHideTipsConfigConstants(values);
        addDailyReminderSilencerConfigConstant(values);
        addStoreReviewSilencerConfigConstant(values);
        addHideClutterConfigConstants(values);
        addStreakConfigConstant(values);
        addCameraConfigConstant(values);
        addBackCameraConfigConstant(values);
        addHistoryAdsConfigConstant(values);
        addRecordVideoConfigConstant(values);
        addUnsendMessageConfigConstant(values);
        addQrScannerConfigConstant(values);
        addMusicCaptionConfigConstant(values);
        addEmailLoginConfigConstant(values);
        addOverlayItemsConfigConstant(values);
        addUploadDebugConfigConstant(values);
        addQuickReactionConfigConstant(values);
        addFofSuggestionsConfigConstant(values);
        addCustomQuickReactionsConfigConstant(values);
        addUnlockAllOverlaysConfigConstant(values);
        addHideReferralPopupsConfigConstant(values);
        addHideBirthdayPromptConfigConstant(values);
        addShowGoldSubscribeButtonConfigConstant(values);
        addHideGoldButtonConfigConstant(values);
        addAllShareDestinationsConfigConstants(values);
        addFresherCacheConfigConstants(values);
        addCameraRotationConfigConstant(values);
        addGroupsHeartbeatConfigConstant(values);
        applyUserConfigOverrides(values);

        LocketSettings.captureSnapshot(values);
    }

    /**
     * User config-editor overrides: applied last so they win over every
     * built-in toggle. Empty (the default) leaves stock values untouched.
     */
    public static void applyUserConfigOverrides(Map<String, String> values) {
        if (values == null || !LocketSettings.CONFIG_OVERRIDES_ENABLED.isActive()) {
            return;
        }
        Map<String, String> overrides = LocketSettings.getConfigOverrides();
        if (overrides.isEmpty()) {
            return;
        }
        values.putAll(overrides);
        me.toidicakhia.extension.locket.debug.LocketLogger.d("LocketRuntime",
                "Applied " + overrides.size() + " user config overrides");
    }

    public static void addAccountDataExportConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.ACCOUNT_DATA_EXPORT.isActive()) {
            return;
        }
        values.put(ACCOUNT_DATA_EXPORT_KEY, "true");
    }

    public static void addMonthlyRewindConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.MONTHLY_REWIND.isActive()) {
            return;
        }
        java.util.Calendar now = java.util.Calendar.getInstance();
        if (LocketMonthlyRewind.isLastYearsEvent(values.get(REWIND_EVENT_KEY), now)) {
            values.remove(REWIND_EVENT_KEY);
        }
        String schedule = LocketMonthlyRewind.scheduleFor(values.get(MONTHLY_REWIND_SCHEDULE_KEY), now);
        if (schedule != null) {
            values.put(MONTHLY_REWIND_SCHEDULE_KEY, schedule);
        }
    }

    public static void addBypassRecaptchaConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.BYPASS_RECAPTCHA.isActive()) {
            return;
        }
        values.put(RECAPTCHA_DISABLED_ACTIONS_KEY, RECAPTCHA_DISABLED_ACTIONS_JSON);
    }

    public static void addCatchUpDeckConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.CATCH_UP_DECK.isActive()) {
            return;
        }
        values.put(CATCH_UP_ENABLED_KEY, "true");
    }

    public static void addPrivacyChoicesConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.PRIVACY_CHOICES.isActive()) {
            return;
        }
        values.put(PRIVACY_CHOICES_ENABLED_KEY, "true");
    }

    public static void addRaiseFriendLimitConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.RAISE_FRIEND_LIMIT.isActive()) {
            return;
        }
        values.put(MAX_FRIENDS_COUNT_KEY, "1000");
    }

    public static void addUsernameSuggestionsConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.USERNAME_SUGGESTIONS.isActive()) {
            return;
        }
        values.put(USERNAME_SUGGESTIONS_ENABLED_KEY, "true");
    }

    public static void addUltrawideCameraConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.ULTRAWIDE_CAMERA.isActive()) {
            return;
        }
        values.put(ULTRAWIDE_ENABLED_KEY, "true");
    }

    public static void addYearOfHorseIconConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.YEAR_OF_HORSE_ICON.isActive()) {
            return;
        }
        values.put(YEAR_OF_HORSE_ICON_KEY, "true");
    }

    public static void addUploadFailureNotificationsConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.UPLOAD_FAILURE_NOTIFICATIONS.isActive()) {
            return;
        }
        values.put(UPLOAD_FAILURE_NOTIFICATION_KEY, "true");
    }

    public static void addHqThumbnailsConfigConstants(Map<String, String> values) {
        if (values == null || !LocketSettings.HQ_THUMBNAILS.isActive()) {
            return;
        }
        values.put(UPLOAD_WEBP_THUMBNAIL_KEY, "false");
        values.put(UPLOAD_THUMBNAIL_SIZE_KEY, "1440");
        values.put(UPLOAD_THUMBNAIL_QUALITY_KEY, "0.92");
    }

    public static void addHistoryCacheBoostConfigConstants(Map<String, String> values) {
        if (values == null || !LocketSettings.HISTORY_CACHE_BOOST.isActive()) {
            return;
        }
        values.put(HISTORY_MANAGER_PAGE_SIZE_KEY, "48");
        values.put(HISTORY_MANAGER_MIN_RESULTS_KEY, "96");
        values.put(JOURNALING_CACHED_MONTHS_KEY, "12");
        values.put(FETCH_USERS_BATCH_SIZE_KEY, "20");
    }

    public static void addHideTipsConfigConstants(Map<String, String> values) {
        if (values == null || !LocketSettings.HIDE_TIPS.isActive()) {
            return;
        }
        values.put(CAPTION_TIPS_ENABLED_KEY, "false");
        values.put(USERNAME_TIP_ENABLED_KEY, "false");
        values.put(QR_TOOLTIPS_ENABLED_KEY, "false");
        values.put(FEATURE_DISCOVERY_POPUP_KEY, "");
    }

    public static void addDailyReminderSilencerConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.DAILY_REMINDER_SILENCER.isActive()) {
            return;
        }
        values.put(DAILY_REMINDER_CONFIG_KEY, "");
    }

    public static void addStoreReviewSilencerConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.STORE_REVIEW_SILENCER.isActive()) {
            return;
        }
        values.put(STORE_REVIEW_SEND_KEY, "0");
    }

    public static void addFofSuggestionsConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.FOF_SUGGESTIONS.isActive()) {
            return;
        }
        values.put(FOF_CONFIG_KEY, FOF_CONFIG_JSON);
    }

    public static void addCustomQuickReactionsConfigConstant(Map<String, String> values) {
        if (values == null
                || !LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED.isActive()
                || LocketSettings.getCustomQuickReactionsList().isEmpty()) {
            return;
        }
        java.util.List<String> reactions = LocketSettings.getCustomQuickReactionsList();
        if (reactions.isEmpty()) {
            return;
        }
        StringBuilder list = new StringBuilder("[");
        for (int i = 0; i < reactions.size(); i++) {
            if (i > 0) {
                list.append(',');
            }
            list.append('"').append(escapeJson(reactions.get(i))).append('"');
        }
        list.append(']');
        values.put(
                QUICK_REACTION_KEY,
                "{\"default_reactions\":" + list + ",\"suggestions_enabled\":true,\"time_weight\":0.4,"
                        + "\"frequency_weight\":0.6,\"default_bonus_count\":6}");
    }

    public static void addUnlockAllOverlaysConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.UNLOCK_ALL_OVERLAYS.isActive()) {
            return;
        }
        values.put(OVERLAY_ITEMS_ENABLED_KEY, ALL_OVERLAYS_ENABLED_JSON);
    }

    public static void addHideReferralPopupsConfigConstant(Map<String, String> values) {
        // 🐉 runtime-7fca5d
        if (values == null || !LocketSettings.HIDE_REFERRAL_POPUPS.isActive()) {
            return;
        }
        values.put(REFERRAL_POPUP_CONFIG_KEY, "");
    }

    public static void addHideBirthdayPromptConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.HIDE_BIRTHDAY_PROMPT.isActive()) {
            return;
        }
        String raw = values.get(BIRTHDAY_CONFIG_KEY);
        if (raw == null || raw.trim().isEmpty()) {
            return;
        }
        try {
            JSONObject obj = new JSONObject(raw.trim());
            obj.put("prompt_interval", JSONObject.NULL);
            values.put(BIRTHDAY_CONFIG_KEY, obj.toString());
        } catch (Throwable ignored) {
            // Preserve malformed or non-object values untouched.
        }
    }

    public static boolean shouldBlockBirthdayPrompt(Object source) {
        return LocketSettings.HIDE_BIRTHDAY_PROMPT.isActive()
                && source instanceof Enum<?>
                && "FOREGROUND".equals(((Enum<?>) source).name());
    }

    public static void addRestorePurchasesConfigConstant(Map<String, String> values) {
        if (values == null || LocketSettings.isPaused() || !LocketSettings.RESTORE_PURCHASES.isApplied()) {
            return;
        }
        values.put(RESTORE_PURCHASES_KEY, bool(LocketSettings.RESTORE_PURCHASES.get()));
    }

    public static void addHomeTripTopRefreshConfigConstant(Map<String, String> values) {
        if (values == null || LocketSettings.isPaused() || !LocketSettings.HOME_TRIP_TOP_REFRESH.isApplied()) {
            return;
        }
        values.put(HOME_TRIP_TOP_REFRESH_KEY, bool(LocketSettings.HOME_TRIP_TOP_REFRESH.get()));
    }

    public static void addShowGoldSubscribeButtonConfigConstant(Map<String, String> values) {
        if (values == null) {
            return;
        }
        // The existing hide patch is older and intentionally wins both here
        // and in the shared startup ordering below.
        if (LocketSettings.HIDE_GOLD_BUTTON.isActive()) {
            values.remove(GOLD_BUTTON_ENABLED_KEY);
            return;
        }
        if (LocketSettings.SHOW_GOLD_SUBSCRIBE_BUTTON.isActive()) {
            values.put(GOLD_BUTTON_ENABLED_KEY, "true");
        }
    }

    public static void addHideGoldButtonConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.HIDE_GOLD_BUTTON.isActive()) {
            return;
        }
        values.put(GOLD_BUTTON_ENABLED_KEY, "false");
    }

    public static void addAllShareDestinationsConfigConstants(Map<String, String> values) {
        if (values == null || !LocketSettings.ALL_SHARE_DESTINATIONS.isActive()) {
            return;
        }
        values.put(HISTORY_SHARE_CONFIG_KEY, ALL_SHARE_DESTINATIONS_JSON);
        values.put(PROMINENT_FIND_FRIENDS_KEY, PROMINENT_FIND_FRIENDS_JSON);
    }

    public static void addFresherCacheConfigConstants(Map<String, String> values) {
        if (values == null || !LocketSettings.FRESHER_CACHE.isActive()) {
            return;
        }
        values.put(FRIENDS_CACHE_THRESHOLD_KEY, "3600000");
        values.put(PROFILE_CACHE_STALE_KEY, "86400000");
    }

    public static void addCameraRotationConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.CAMERA_ROTATION.isApplied() || LocketSettings.isPaused()) {
            return;
        }
        values.put(ORIENTATION_ROTATION_KEY, bool(LocketSettings.CAMERA_ROTATION.get()));
    }

    public static void addGroupsHeartbeatConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.GROUPS_HEARTBEAT.isActive()) {
            return;
        }
        values.put(GROUPS_HEARTBEAT_KEY, "300");
    }

    private static String escapeJson(String value) {
        StringBuilder escaped = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"':
                    escaped.append("\\\"");
                    break;
                case '\\':
                    escaped.append("\\\\");
                    break;
                case '\b':
                    escaped.append("\\b");
                    break;
                case '\f':
                    escaped.append("\\f");
                    break;
                case '\n':
                    escaped.append("\\n");
                    break;
                case '\r':
                    escaped.append("\\r");
                    break;
                case '\t':
                    escaped.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        escaped.append(String.format("\\u%04x", (int) c));
                    } else {
                        escaped.append(c);
                    }
                    break;
            }
        }
        return escaped.toString();
    }

    /**
     * Applies explicit native gates after the broad overrides. The whole-registry
     * bypass must be lowered for the per-key map to be read, so preserve its effect
     * for every unselected gate instead of accidentally locking unrelated features.
     */
    public static void addIndependentFeatureGateConstants(Map<String, String> values) {
        if (values == null || LocketSettings.isPaused()) {
            return;
        }
        boolean hasIndependentGate = false;
        for (Object[] gate : INDEPENDENT_FEATURE_GATES) {
            if (((FeatureBoolSetting) gate[1]).isApplied()) {
                hasIndependentGate = true;
                break;
            }
        }
        if (!hasIndependentGate) {
            return;
        }

        String raw = values.get(INDEPENDENT_GATES_CONFIG_KEY);
        final JSONObject gates;
        try {
            // Preserve malformed stock/server JSON: do not silently discard it
            // or manufacture entitlements when its existing meaning is unknown.
            gates = new JSONObject(raw == null || raw.trim().isEmpty() ? "{}" : raw);
        } catch (JSONException ignored) {
            return;
        }

        boolean wholeRegistryOverride = "true".equals(values.get(FEATURE_GATES_KEY));
        try {
            for (Object[] gate : INDEPENDENT_FEATURE_GATES) {
                FeatureBoolSetting setting = (FeatureBoolSetting) gate[1];
                if (setting.isApplied()) {
                    gates.put((String) gate[0], setting.get());
                }
            }
            if (wholeRegistryOverride) {
                for (String gate : NATIVE_FEATURE_GATE_NAMES) {
                    if (!gates.has(gate)) {
                        gates.put(gate, true);
                    }
                }
            }
        } catch (JSONException ignored) {
            return;
        }
        values.put(FEATURE_GATES_KEY, "false");
        values.put(INDEPENDENT_GATES_CONFIG_KEY, gates.toString());
    }

    public static void addUnlockSocialConfigConstants(Map<String, String> values) {
        if (values == null || LocketSettings.isPaused() || !LocketSettings.UNLOCK_SOCIAL.isApplied()) {
            return;
        }

        boolean enabled = LocketSettings.UNLOCK_SOCIAL.get();
        values.put(GROUPS_MODE_KEY, enabled ? "enabled" : "disabled");
        values.put(GROUPS_LIMIT_KEY, enabled ? "50" : "0");
        values.put(
                BIRTHDAY_CONFIG_KEY,
                enabled ? "{\"profile_menu\":true,\"show_frame\":true,\"prompt_interval\":null}" : "");
    }

    public static void addUnlockRollcallConfigConstant(Map<String, String> values) {
        if (values == null || LocketSettings.isPaused() || !LocketSettings.UNLOCK_ROLLCALL.isApplied()) {
            return;
        }
        values.put(ROLLCALL_ENABLED_KEY, bool(LocketSettings.UNLOCK_ROLLCALL.get()));
    }

    public static void addHideClutterConfigConstants(Map<String, String> values) {
        if (values == null || LocketSettings.isPaused() || !LocketSettings.HIDE_UI_CLUTTER.isApplied()) {
            return;
        }

        boolean enabled = LocketSettings.HIDE_UI_CLUTTER.get();
        values.put(HISTORY_FRIEND_CARD_KEY, bool(!enabled));
        if (enabled) {

            values.put(UPSELL_FEATURES_KEY, "{}");
        }
    }

    public static void addStreakConfigConstant(Map<String, String> values) {
        if (values == null || LocketSettings.isPaused() || !LocketSettings.STREAK_SILENCER.isApplied()) {
            return;
        }

        boolean silenced = LocketSettings.STREAK_SILENCER.get();
        if (silenced) {
            values.put(STREAK_CONFIG_KEY, "{\"a\":false,\"b\":1}");
        } else {
            // Leave the stock/server streak config untouched. Writing
            // "{}" here parsed to streak-disabled defaults and hid the
            // streak on the widget (issue #126).
            values.remove(STREAK_CONFIG_KEY);
        }
    }

    public static void addGoldConfigConstants(Map<String, String> values) {
        if (values == null || LocketSettings.isPaused() || !LocketSettings.UNLOCK_GOLD.isApplied()) {
            return;
        }

        values.put(GOLD_KEY, bool(LocketSettings.UNLOCK_GOLD.get()));
        values.put(FEATURE_GATES_KEY, bool(LocketSettings.FEATURE_GATES.get()));
    }

    public static void addCameraConfigConstant(Map<String, String> values) {
        if (values == null || LocketSettings.isPaused() || !LocketSettings.FAST_CAMERA.isApplied()) {
            return;
        }

        values.put(FULL_CAMERA_KEY, bool(!LocketSettings.FAST_CAMERA.get()));
    }

    public static void addBackCameraConfigConstant(Map<String, String> values) {
        if (values == null || LocketSettings.isPaused() || !LocketSettings.BACK_CAMERA.isApplied()) {
            return;
        }

        values.put(BACK_CAMERA_KEY, bool(LocketSettings.BACK_CAMERA.get()));
    }

    public static void addHistoryAdsConfigConstant(Map<String, String> values) {
        if (values == null || LocketSettings.isPaused() || !LocketSettings.DISABLE_HISTORY_ADS.isApplied()) {
            return;
        }

        values.put(HISTORY_ADS_KEY, bool(LocketSettings.isPaused() || !LocketSettings.DISABLE_HISTORY_ADS.get()));

        values.put("android_history_ads_reporting_enabled",
                bool(LocketSettings.isPaused() || !LocketSettings.DISABLE_HISTORY_ADS.get()));
    }

    public static void addRecordVideoConfigConstant(Map<String, String> values) {
        if (values == null || LocketSettings.isPaused() || !LocketSettings.RECORD_VIDEO.isApplied()) {
            return;
        }

        values.put(RECORD_VIDEO_KEY, bool(!LocketSettings.isPaused() && LocketSettings.RECORD_VIDEO.get()));
    }

    public static void addUnsendMessageConfigConstant(Map<String, String> values) {
        if (values == null || LocketSettings.isPaused() || !LocketSettings.UNSEND_MESSAGE.isApplied()) {
            return;
        }

        values.put(UNSEND_MESSAGE_KEY, bool(!LocketSettings.isPaused() && LocketSettings.UNSEND_MESSAGE.get()));
    }

    /**
     * Retained as a no-op for compatibility: Ghost Chat operates live via bytecode hooks in
     * Locket 2.5.2 (no Remote Config flag exists in 2.5.2 DEX).
     */
    public static void addGhostChatConfigConstant(Map<String, String> values) {
        // No-op: Ghost Chat is fully live via LocketGhostMode.
    }

    /**
     * Retained as a no-op for compatibility: Ghost Lockets operates live via bytecode hooks in
     * Locket 2.5.2 (no Remote Config flag exists in 2.5.2 DEX).
     */
    public static void addGhostLocketsConfigConstant(Map<String, String> values) {
        // No-op: Ghost Lockets is fully live via LocketGhostMode.
    }

    public static void addQrScannerConfigConstant(Map<String, String> values) {
        if (values == null || LocketSettings.isPaused() || !LocketSettings.QR_SCANNER.isApplied()) {
            return;
        }

        String enabled = bool(LocketSettings.QR_SCANNER.isActive());
        values.put(QR_SCANNER_KEY, "{\"profile_enabled\":" + enabled + ",\"scanning_enabled\":" + enabled + "}");
    }

    public static void addMusicCaptionConfigConstant(Map<String, String> values) {
        if (values == null || LocketSettings.isPaused() || !LocketSettings.MUSIC_CAPTION.isApplied()) {
            return;
        }
        values.put(MUSIC_CAPTION_KEY, bool(LocketSettings.MUSIC_CAPTION.get()));
    }

    public static void addEmailLoginConfigConstant(Map<String, String> values) {
        if (values == null || LocketSettings.isPaused() || !LocketSettings.EMAIL_LOGIN.isApplied()) {
            return;
        }

        values.remove(AUTH_CONFIG_KEY);
    }

    public static void addOverlayItemsConfigConstant(Map<String, String> values) {
        if (values == null) {
            return;
        }
        if (LocketSettings.isPaused()) {
            return;
        }
        boolean presets = LocketSettings.PRESET_CAPTIONS.isApplied();
        boolean keepHoliday = LocketSettings.KEEP_HOLIDAY_CAPTIONS.isApplied();
        boolean customActive = LocketSettings.CUSTOM_CAPTIONS_STUDIO.isActive()
                || LocketSettings.BATTERY_TAG.isActive();
        if (!presets && !keepHoliday && !customActive) {
            return;
        }
        try {
            String existing = values.get(OVERLAY_ITEMS_KEY);
            boolean hadExisting = existing != null && !existing.trim().isEmpty();
            JSONArray catalog = hadExisting ? new JSONArray(existing) : new JSONArray();
            if (keepHoliday) {
                stripCaptionDateFields(catalog);
            }
            // Never allow "Locket Extra" shortcuts into overlay_items so index 0 always stays
            // stock "General" -> caption:standard ("Add a message") on Capture Review.
            // Shortcuts are injected solely into the Captions picker bottom sheet via Lst2.h.
            catalog =
                    LocketCaptionPresets.removeSectionByTitle(catalog, LocketCaptionSheetBridge.SHORTCUT_SECTION_TITLE);
            if (presets) {
                catalog = LocketCaptionPresets.removeSectionByTitle(catalog, "\u2728 Ideas");
            }
            catalog = LocketCaptionPresets.removeSectionByTitle(catalog, LocketCaptionPresets.CUSTOM_SECTION_TITLE);
            JSONObject customSection = customActive ? LocketCaptionPresets.buildShownSection() : null;
            if (catalog.length() == 0 && (presets || customSection != null)) {
                // ponytail: Locket 2.6.2's built-in fallback; recheck against the host when porting.
                // Supplying patch-only JSON would keep Locket from using this fallback itself.
                catalog = stockGeneralCatalog();
            }
            if (presets) {
                catalog.put(presetSection());
            }
            if (customSection != null) {
                catalog.put(customSection);
            }
            if (hadExisting || catalog.length() > 0) {
                values.put(OVERLAY_ITEMS_KEY, catalog.toString());
            }
        } catch (Throwable ignored) {

        }
    }

    private static JSONArray stockGeneralCatalog() throws JSONException {
        return new JSONArray("[{\"section\":\"General\",\"items\":["
                + "{\"overlay_id\":\"caption:standard\",\"source\":\"local\",\"caption\":{\"type\":\"standard\"}},"
                + "{\"overlay_id\":\"caption:time\",\"source\":\"local\",\"caption\":{\"type\":\"time\"}}]}]");
    }

    private static void stripCaptionDateFields(JSONArray catalog) {
        for (int sectionIndex = 0; sectionIndex < catalog.length(); sectionIndex++) {
            JSONObject section = catalog.optJSONObject(sectionIndex);
            if (section == null) {
                continue;
            }
            JSONArray items = section.optJSONArray("items");
            if (items == null) {
                continue;
            }
            for (int itemIndex = 0; itemIndex < items.length(); itemIndex++) {
                JSONObject item = items.optJSONObject(itemIndex);
                if (item == null) {
                    continue;
                }
                for (String key : CAPTION_DATE_KEYS) {
                    item.remove(key);
                }
            }
        }
    }

    private static JSONObject presetSection() throws Exception {
        JSONArray items = new JSONArray();
        for (String[] preset : EXTRA_PRESETS) {
            JSONObject background = new JSONObject()
                    .put("colors", new JSONArray().put(preset[3]).put(preset[4]));
            JSONObject icon = new JSONObject().put("data", preset[1]).put("type", "emoji");
            JSONObject caption = new JSONObject()
                    .put("background", background)
                    .put("icon", icon)
                    .put("max_lines", 1)
                    .put("text", preset[2])
                    .put("text_color", preset[5])
                    .put("type", "static_content");
            items.put(new JSONObject()
                    .put("overlay_id", "caption:" + preset[0])
                    .put("source", "remote")
                    .put("caption", caption));
        }
        return new JSONObject().put("section", "✨ Ideas").put("items", items);
    }

    public static void addUploadDebugConfigConstant(Map<String, String> values) {
        if (values == null || LocketSettings.isPaused() || !LocketSettings.UPLOAD_DEBUG.isApplied()) {
            return;
        }

        values.put(UPLOAD_DEBUG_KEY, bool(LocketSettings.UPLOAD_DEBUG.isActive()));
    }

    public static void addQuickReactionConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.DEFAULT_REACTION.isApplied()) {
            return;
        }
        String selected = LocketSettings.DEFAULT_REACTION.get();
        if (LocketSettings.isPaused() || selected == null || selected.isEmpty()) {
            return;
        }

        StringBuilder reactions = new StringBuilder("[");
        int added = 0;
        for (int i = -1; i < STOCK_REACTIONS.length && added < 5; i++) {
            String emoji = i < 0 ? selected : STOCK_REACTIONS[i];
            if (i >= 0 && emoji.equals(selected)) {
                continue;
            }
            if (added > 0) {
                reactions.append(',');
            }
            reactions.append('"').append(escapeJson(emoji)).append('"');
            added++;
        }
        reactions.append(']');

        values.put(
                QUICK_REACTION_KEY,
                "{\"default_reactions\":" + reactions + ",\"suggestions_enabled\":true,\"time_weight\":0.4,"
                        + "\"frequency_weight\":0.6,\"default_bonus_count\":6}");
    }
}
