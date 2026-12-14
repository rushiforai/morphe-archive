package me.toidicakhia.extension.locket;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Iterator;
import java.util.Map;

import me.toidicakhia.extension.locket.history.LocketMonthlyRewind;

/**
 * Publishes Locket Extra switch values into Locket's native feature
 * configuration snapshot.
 *
 * <p>Locket 2.2.3 reads every feature flag from a native snapshot map built
 * from FirebaseRemoteConfig (`pq4.a(key)` / `pq4.b(key)`). The config
 * constants patch calls {@link #addConfigConstants(Map)} while that map is
 * being built, before the snapshot object is constructed. Map values are
 * strings in the native snapshot, so booleans are published as
 * "true"/"false".
 *
 * <p>A key is only written when the patch that owns it was applied to this
 * APK (its `mark*PatchApplied` hook ran). When Extra is paused, the published
 * value falls back to the stock behaviour for that gate. Changes apply after
 * an app restart, matching the snapshot lifecycle.
 */
@SuppressWarnings("unused")
public final class LocketRuntime {

    private static final String GOLD_KEY = "android_gold_subscription_override";
    private static final String FEATURE_GATES_KEY = "android_feature_gates_override";
    private static final String ROLLCALL_ENABLED_KEY = "android_rollcall_enabled";
    private static final String GROUPS_MODE_KEY = "groups_feature_mode";
    private static final String GROUPS_LIMIT_KEY = "groups_user_limit";
    private static final String BIRTHDAY_CONFIG_KEY = "birthday_feature_config";
    private static final String HISTORY_FRIEND_CARD_KEY = "android_history_friend_card_enabled";
    private static final String UPSELL_FEATURES_KEY = "android_upsell_features";
    private static final String STREAK_CONFIG_KEY = "streak_config";
    private static final String ACCOUNT_DATA_EXPORT_KEY = "android_user_data_export_enabled";
    private static final String MONTHLY_REWIND_SCHEDULE_KEY = "widget_rewind_monthly_schedule";
    private static final String RECAPTCHA_DISABLED_ACTIONS_KEY = "android_recaptcha_disabled_actions";
    /** Native 2.2.3 action names corresponding to Akira's five Hermes gates. */
    private static final String RECAPTCHA_DISABLED_ACTIONS_JSON =
            "[\"signup\",\"send_friend_request\",\"group_membership\","
                    + "\"validate_username\",\"claim_username\",\"suggest_usernames\","
                    + "\"request_user_data_export\"]";
    private static final String CATCH_UP_ENABLED_KEY = "android_catch_up_enabled";
    private static final String PRIVACY_CHOICES_ENABLED_KEY =
            "android_privacy_choices_setting_enabled";
    private static final String MAX_FRIENDS_COUNT_KEY = "max_friends_count";
    private static final String USERNAME_SUGGESTIONS_ENABLED_KEY =
            "android_username_suggestions_enabled";
    private static final String USERNAME_TIP_ENABLED_KEY = "android_username_tip_enabled";
    private static final String ULTRAWIDE_ENABLED_KEY = "android_standalone_ultrawide_enabled";
    private static final String YEAR_OF_HORSE_ICON_KEY =
            "android_year_of_the_horse_icon_enabled";
    private static final String UPLOAD_FAILURE_NOTIFICATION_KEY =
            "android_upload_failure_notification_enabled";
    private static final String UPLOAD_WEBP_THUMBNAIL_KEY = "android_upload_use_webp_thumbnail";
    private static final String UPLOAD_THUMBNAIL_SIZE_KEY = "android_upload_thumbnail_image_size";
    private static final String UPLOAD_THUMBNAIL_QUALITY_KEY =
            "android_upload_thumbnail_image_quality";
    private static final String HISTORY_MANAGER_PAGE_SIZE_KEY =
            "android_history_manager_v4_page_size";
    private static final String HISTORY_MANAGER_MIN_RESULTS_KEY =
            "android_history_manager_v4_min_results";
    private static final String JOURNALING_CACHED_MONTHS_KEY = "android_journaling_cached_months";
    private static final String FETCH_USERS_BATCH_SIZE_KEY = "android_fetch_users_batch_size";
    private static final String CAPTION_TIPS_ENABLED_KEY = "caption_interaction_tips_enabled";
    private static final String QR_TOOLTIPS_ENABLED_KEY =
            "android_qr_code_discovery_tooltips_enabled";
    private static final String FEATURE_DISCOVERY_POPUP_KEY = "feature_discovery_popup_config";
    private static final String DAILY_REMINDER_CONFIG_KEY = "daily_reminder_config";
    private static final String STORE_REVIEW_SEND_KEY = "android_store_review_send";
    private static final String OVERLAY_ITEMS_ENABLED_KEY = "android_overlay_items_enabled";
    /** Every caption kind except the camera-filter kind. */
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
    private static final String PROMINENT_FIND_FRIENDS_KEY =
            "prominent_find_friends_link_types";
    private static final String PROMINENT_FIND_FRIENDS_JSON =
            "[\"InstagramDirectMessages\",\"SnapchatMessages\",\"Messages\",\"WhatsApp\","
                    + "\"Telegram\",\"Messenger\",\"Line\",\"KakaoTalk\"]";
    private static final String FRIENDS_CACHE_THRESHOLD_KEY = "android_friends_cache_threshold_ms";
    private static final String PROFILE_CACHE_STALE_KEY = "android_profile_cache_max_stale_ms";
    private static final String ORIENTATION_ROTATION_KEY = "android_orientation_rotation_enabled";
    private static final String GROUPS_HEARTBEAT_KEY = "websocket_groups_heartbeat_interval";
    private static final String FOF_CONFIG_KEY = "android_fof_config";
    /**
     * Valid `android_fof_config` JSON for the native FOF reader: all five
     * `sort_weights` fields are required by its serializer, with the
     * dismissed/collapsed caps clamped by the reader itself.
     */
    private static final String FOF_CONFIG_JSON =
            "{\"sort_weights\":{\"contact_with_emoji\":1.0,\"fof_per_mutual\":1.0,"
                    + "\"contact_per_mutual\":1.0,\"with_photo\":1.0,\"random\":0.1},"
                    + "\"dismissed_list_cap\":100,\"collapsed_count\":5,"
                    + "\"hide_mutual_count\":false}";
    /** True selects Locket's stock full-photo path instead of the fast snapshot. */
    private static final String FULL_CAMERA_KEY = "android_full_capture";
    /** Stock gate for the in-feed History ads (see the History ads patch). */
    private static final String HISTORY_ADS_KEY = "android_history_ads_enabled";
    /** True selects the rear camera when Locket's camera screen initializes. */
    private static final String BACK_CAMERA_KEY = "android_back_camera";
    /** Stock gate that reports the camera video mode as enabled. */
    private static final String RECORD_VIDEO_KEY = "android_camera_video_recording";
    /** True lets Locket show Undo Send in a chat message's long-press menu. */
    private static final String UNSEND_MESSAGE_KEY = "android_unsend_message_enabled";
    /** True stops the client from sending chat read receipts. */
    private static final String GHOST_CHAT_KEY = "android_ghost_chat";
    /** False stops the client from marking Lockets as viewed. */
    private static final String GHOST_LOCKETS_KEY = "android_mark_moment_as_viewed";
    /** Stock JSON config for the QR scanner and the profile QR sheet. */
    private static final String QR_SCANNER_KEY = "android_qr_code_config";
    /** True shows the uploaded file size while sending. */
    private static final String UPLOAD_DEBUG_KEY = "android_upload_debug";
    /** The RC JSON consumed by the quick-reaction row. */
    private static final String QUICK_REACTION_KEY = "quick_reaction_params";
    /** Stock gate for the Now Playing music caption card. */
    private static final String MUSIC_CAPTION_KEY = "android_music_caption_send_enabled";
    private static final String AUTH_CONFIG_KEY = "android_auth_config";
    private static final String OVERLAY_ITEMS_KEY = "overlay_items";
    private static final String[] CAPTION_DATE_KEYS = {
            "startDate", "endDate", "startAt", "endAt", "dailyStartHour", "dailyEndHour"
    };
    /** Extra decorative caption cards appended to the overlay catalog. */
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

    private LocketRuntime() {
    }

    private static String bool(boolean value) {
        return value ? "true" : "false";
    }

    /**
     * Publishes every Extra override whose owning patch is present in this
     * APK. Called from the snapshot builder with the mutable map that becomes
     * the feature-configuration snapshot.
     */
    public static void addConfigConstants(Map<String, String> values) {
        if (values == null) {
            return;
        }

        addGoldConfigConstants(values);
        addUnlockSocialConfigConstants(values);
        addAccountDataExportConfigConstant(values);
        addMonthlyRewindConfigConstant(values);
        addBypassRecaptchaConfigConstant(values);
        addCatchUpDeckConfigConstant(values);
        addPrivacyChoicesConfigConstant(values);
        addRaiseFriendLimitConfigConstant(values);
        addUsernameSuggestionsConfigConstant(values);
        addUltrawideCameraConfigConstant(values);
        addYearOfHorseIconConfigConstant(values);
        addUploadFailureNotificationsConfigConstant(values);
        addHqThumbnailsConfigConstants(values);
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
        addGhostChatConfigConstant(values);
        addGhostLocketsConfigConstant(values);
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
        addHideGoldButtonConfigConstant(values);
        addAllShareDestinationsConfigConstants(values);
        addFresherCacheConfigConstants(values);
        addCameraRotationConfigConstant(values);
        addGroupsHeartbeatConfigConstant(values);
        // Retain the finished snapshot for the Remote Config explorer.
        LocketSettings.captureSnapshot(values);
    }

    /** Enables the native Account Data Export row without altering Copy Link, which is stock in 2.4.1. */
    public static void addAccountDataExportConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isAccountDataExportActive()) {
            return;
        }
        values.put(ACCOUNT_DATA_EXPORT_KEY, "true");
    }

    /** Publishes a fresh native RewindSchedule JSON whenever the config snapshot is rebuilt. */
    public static void addMonthlyRewindConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isMonthlyRewindActive()) {
            return;
        }
        values.put(MONTHLY_REWIND_SCHEDULE_KEY, LocketMonthlyRewind.buildScheduleJsonNow());
    }

    /**
     * Uses Locket 2.2.3's native disabled-actions JSON list. The old Hermes
     * per-flow Remote Config flags do not exist in the native rewrite.
     * Disabled or paused settings deliberately leave the stock value intact.
     */
    public static void addBypassRecaptchaConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isBypassRecaptchaActive()) {
            return;
        }
        values.put(RECAPTCHA_DISABLED_ACTIONS_KEY, RECAPTCHA_DISABLED_ACTIONS_JSON);
    }

    /** Shows the hidden Catch Up swipe deck (`android_catch_up_enabled`). */
    public static void addCatchUpDeckConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isCatchUpDeckActive()) {
            return;
        }
        values.put(CATCH_UP_ENABLED_KEY, "true");
    }

    /** Shows the Privacy Choices row in settings. */
    public static void addPrivacyChoicesConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isPrivacyChoicesActive()) {
            return;
        }
        values.put(PRIVACY_CHOICES_ENABLED_KEY, "true");
    }

    /** Raises the client-side friend cap (native parser accepts 1..10000). */
    public static void addRaiseFriendLimitConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isRaiseFriendLimitActive()) {
            return;
        }
        values.put(MAX_FRIENDS_COUNT_KEY, "1000");
    }

    /** Enables username suggestions while claiming a username. */
    public static void addUsernameSuggestionsConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isUsernameSuggestionsActive()) {
            return;
        }
        values.put(USERNAME_SUGGESTIONS_ENABLED_KEY, "true");
    }

    /** Enables the standalone ultrawide camera mode in the camera config. */
    public static void addUltrawideCameraConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isUltrawideCameraActive()) {
            return;
        }
        values.put(ULTRAWIDE_ENABLED_KEY, "true");
    }

    /** Enables the seasonal Year of the Horse app icon. */
    public static void addYearOfHorseIconConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isYearOfHorseIconActive()) {
            return;
        }
        values.put(YEAR_OF_HORSE_ICON_KEY, "true");
    }

    /** Lets Locket post a notification when a moment upload fails. */
    public static void addUploadFailureNotificationsConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isUploadFailureNotificationsActive()) {
            return;
        }
        values.put(UPLOAD_FAILURE_NOTIFICATION_KEY, "true");
    }

    /**
     * Forces JPEG upload thumbnails at 1440px / 92% quality. The native
     * reader maps any non-false value (or an absent key) to WebP, and
     * clamps size to 0..4096 and quality to 0..1.
     */
    public static void addHqThumbnailsConfigConstants(Map<String, String> values) {
        if (values == null || !LocketSettings.isHqThumbnailsActive()) {
            return;
        }
        values.put(UPLOAD_WEBP_THUMBNAIL_KEY, "false");
        values.put(UPLOAD_THUMBNAIL_SIZE_KEY, "1440");
        values.put(UPLOAD_THUMBNAIL_QUALITY_KEY, "0.92");
    }

    /**
     * Larger History page fetches (native parser accepts 1..500), a deeper
     * journal cache, and the maximum friend-fetch batch (native clamp 20).
     */
    public static void addHistoryCacheBoostConfigConstants(Map<String, String> values) {
        if (values == null || !LocketSettings.isHistoryCacheBoostActive()) {
            return;
        }
        values.put(HISTORY_MANAGER_PAGE_SIZE_KEY, "48");
        values.put(HISTORY_MANAGER_MIN_RESULTS_KEY, "96");
        values.put(JOURNALING_CACHED_MONTHS_KEY, "12");
        values.put(FETCH_USERS_BATCH_SIZE_KEY, "20");
    }

    /**
     * Hides caption interaction tips, the username tip, QR discovery
     * tooltips and feature-discovery popups. An empty popup config parses
     * to "no popup" in the native reader.
     */
    public static void addHideTipsConfigConstants(Map<String, String> values) {
        if (values == null || !LocketSettings.isHideTipsActive()) {
            return;
        }
        values.put(CAPTION_TIPS_ENABLED_KEY, "false");
        values.put(USERNAME_TIP_ENABLED_KEY, "false");
        values.put(QR_TOOLTIPS_ENABLED_KEY, "false");
        values.put(FEATURE_DISCOVERY_POPUP_KEY, "");
    }

    /** An empty daily-reminder config disables scheduled daily reminders. */
    public static void addDailyReminderSilencerConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isDailyReminderSilencerActive()) {
            return;
        }
        values.put(DAILY_REMINDER_CONFIG_KEY, "");
    }

    /** A zero store-review threshold never triggers the review prompt. */
    public static void addStoreReviewSilencerConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isStoreReviewSilencerActive()) {
            return;
        }
        values.put(STORE_REVIEW_SEND_KEY, "0");
    }

    /**
     * Enables friends-of-friends suggestions in the friends list by
     * publishing a valid native FOF configuration. The native reader
     * treats an absent/invalid config as "FOF suggestions off".
     */
    public static void addFofSuggestionsConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isFofSuggestionsActive()) {
            return;
        }
        values.put(FOF_CONFIG_KEY, FOF_CONFIG_JSON);
    }

    /**
     * Replaces the quick-reaction row with the custom emoji list from
     * Locket Extra. Runs after the default-reaction publisher so the
     * custom list wins when both patches are present. The native reader
     * accepts at most 100 unique entries of at most 64 chars; the stored
     * list is already deduped and capped at 20.
     */
    public static void addCustomQuickReactionsConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isCustomQuickReactionsActive()) {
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
                "{\"default_reactions\":" + list +
                        ",\"suggestions_enabled\":true,\"time_weight\":0.4," +
                        "\"frequency_weight\":0.6,\"default_bonus_count\":6}"
        );
    }

    /** Enables every caption overlay kind (except the camera-filter kind). */
    public static void addUnlockAllOverlaysConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isUnlockAllOverlaysActive()) {
            return;
        }
        values.put(OVERLAY_ITEMS_ENABLED_KEY, ALL_OVERLAYS_ENABLED_JSON);
    }

    /** An empty referral-popup config parses to "no popup". */
    public static void addHideReferralPopupsConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isHideReferralPopupsActive()) {
            return;
        }
        values.put(REFERRAL_POPUP_CONFIG_KEY, "");
    }

    /** Hides the Subscribe-to-Gold button flow in menus. */
    public static void addHideGoldButtonConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isHideGoldButtonActive()) {
            return;
        }
        values.put(GOLD_BUTTON_ENABLED_KEY, "false");
    }

    /** Offers every external share destination in History share sheets. */
    public static void addAllShareDestinationsConfigConstants(Map<String, String> values) {
        if (values == null || !LocketSettings.isAllShareDestinationsActive()) {
            return;
        }
        values.put(HISTORY_SHARE_CONFIG_KEY, ALL_SHARE_DESTINATIONS_JSON);
        values.put(PROMINENT_FIND_FRIENDS_KEY, PROMINENT_FIND_FRIENDS_JSON);
    }

    /** Shortens friends/profile cache staleness (native clamp is 30 days). */
    public static void addFresherCacheConfigConstants(Map<String, String> values) {
        if (values == null || !LocketSettings.isFresherCacheActive()) {
            return;
        }
        values.put(FRIENDS_CACHE_THRESHOLD_KEY, "3600000");
        values.put(PROFILE_CACHE_STALE_KEY, "86400000");
    }

    /** Forces the camera orientation-rotation gate on. */
    public static void addCameraRotationConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isCameraRotationActive()) {
            return;
        }
        values.put(ORIENTATION_ROTATION_KEY, "true");
    }

    /** Raises the Groups websocket heartbeat to the native 300s maximum. */
    public static void addGroupsHeartbeatConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isGroupsHeartbeatActive()) {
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

    /** Groups, Rollcall and Birthday unlocks (Unlock Groups/Rollcall/Birthday patch). */
    public static void addUnlockSocialConfigConstants(Map<String, String> values) {
        if (values == null || !LocketSettings.isUnlockSocialPatchApplied()) {
            return;
        }

        boolean paused = LocketSettings.isPaused();
        boolean enabled = !paused && LocketSettings.isUnlockSocial();
        values.put(ROLLCALL_ENABLED_KEY, bool(enabled));
        values.put(GROUPS_MODE_KEY, enabled ? "enabled" : "disabled");
        values.put(GROUPS_LIMIT_KEY, enabled ? "50" : "0");
        values.put(BIRTHDAY_CONFIG_KEY, enabled
                ? "{\"profile_menu\":true,\"show_frame\":true,\"prompt_interval\":365}" : "");
    }

    /** Gold upsells and History friend-suggestion cards (Hide UI clutter patch). */
    public static void addHideClutterConfigConstants(Map<String, String> values) {
        if (values == null || !LocketSettings.isHideClutterPatchApplied()) {
            return;
        }

        boolean enabled = !LocketSettings.isPaused() && LocketSettings.isHideUiClutterEnabled();
        values.put(HISTORY_FRIEND_CARD_KEY, bool(!enabled));
        if (enabled) {
            // Empty object parses to an empty feature set in the native reader,
            // which keeps upsell surfaces off while this patch is applied.
            // When the switch is off, leave the stock value untouched so the
            // upsell surfaces come back.
            values.put(UPSELL_FEATURES_KEY, "{}");
        }
    }

    /** Streak reminder/noise config (Streak silencer patch). Field a=false disables reminders. */
    public static void addStreakConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isStreakSilencerPatchApplied()) {
            return;
        }

        boolean silenced = !LocketSettings.isPaused() && LocketSettings.isStreakSilencerEnabled();
        values.put(STREAK_CONFIG_KEY, silenced ? "{\"a\":false,\"b\":1}" : "{}");
    }

    /** Gold subscription override and feature-gates override (Unlock Locket Gold patch). */
    public static void addGoldConfigConstants(Map<String, String> values) {
        if (values == null || !LocketSettings.isGoldPatchApplied()) {
            return;
        }

        boolean paused = LocketSettings.isPaused();
        values.put(GOLD_KEY, bool(!paused && LocketSettings.isUnlockGold()));
        values.put(FEATURE_GATES_KEY, bool(!paused && LocketSettings.isForceFeatureGates()));
    }

    /**
     * Publishes the camera-capture switch. Stopping Extra or turning the
     * switch off selects the full-photo path.
     */
    public static void addCameraConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isFastCameraPatchApplied()) {
            return;
        }

        boolean paused = LocketSettings.isPaused();
        values.put(FULL_CAMERA_KEY, bool(paused || !LocketSettings.isFastCamera()));
    }

    /** Publishes the camera selected when Locket's camera screen initializes. */
    public static void addBackCameraConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isBackCameraPatchApplied()) {
            return;
        }

        boolean paused = LocketSettings.isPaused();
        values.put(BACK_CAMERA_KEY, bool(!paused && LocketSettings.isBackCameraDefault()));
    }

    /** Publishes whether Locket may render History ads. */
    public static void addHistoryAdsConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isHistoryAdsPatchApplied()) {
            return;
        }

        values.put(HISTORY_ADS_KEY, bool(!LocketSettings.isHistoryAdsBlocked()));
        // No ad reporting either while History ads are blocked.
        values.put("android_history_ads_reporting_enabled",
                bool(!LocketSettings.isHistoryAdsBlocked()));
    }

    /** Publishes whether the video gates should be forced on. */
    public static void addRecordVideoConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isRecordVideoPatchApplied()) {
            return;
        }

        values.put(RECORD_VIDEO_KEY, bool(LocketSettings.isRecordVideoActive()));
    }

    /** Publishes whether Locket may show Undo Send. */
    public static void addUnsendMessageConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isUnsendMessagePatchApplied()) {
            return;
        }

        values.put(UNSEND_MESSAGE_KEY, bool(LocketSettings.isUnsendMessageActive()));
    }

    /** Publishes whether chat read receipts should be suppressed. */
    public static void addGhostChatConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isGhostChatPatchApplied()) {
            return;
        }

        values.put(GHOST_CHAT_KEY, bool(LocketSettings.isGhostChatActive()));
    }

    /** Publishes whether Locket may mark moments as viewed. */
    public static void addGhostLocketsConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isGhostLocketsPatchApplied()) {
            return;
        }

        values.put(GHOST_LOCKETS_KEY, bool(!LocketSettings.isGhostLocketsActive()));
    }

    /**
     * Publishes the QR scanner config when the QR patch is present. The
     * native snapshot carries the stock JSON shape
     * (`profile_enabled` / `scanning_enabled`), both following the switch.
     */
    public static void addQrScannerConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isQrScannerPatchApplied()) {
            return;
        }

        String enabled = bool(LocketSettings.isQrScannerActive());
        values.put(
                QR_SCANNER_KEY,
                "{\"profile_enabled\":" + enabled + ",\"scanning_enabled\":" + enabled + "}");
    }

    /** Publishes the Music caption gate when the Music caption patch is present. */
    public static void addMusicCaptionConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isMusicCaptionPatchApplied()
                || LocketSettings.isPaused()) {
            return;
        }

        values.put(MUSIC_CAPTION_KEY, "true");
    }

    /**
     * Pins the auth layout to Locket's bundled email-first default by
     * dropping the Remote Config override from the snapshot. The native
     * parser falls back to its built-in config when the key is absent.
     */
    public static void addEmailLoginConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isEmailLoginPatchApplied()) {
            return;
        }

        values.remove(AUTH_CONFIG_KEY);
    }

    /**
     * Rewrites the caption overlay catalog: strips date-window fields from
     * every item while Keep holiday captions is applied, and appends the
     * Extra preset section while Extra caption presets is applied. Leaves
     * the stock JSON untouched on any parse failure.
     */
    public static void addOverlayItemsConfigConstant(Map<String, String> values) {
        if (values == null) {
            return;
        }
        if (LocketSettings.isPaused()) {
            return;
        }
        boolean presets = LocketSettings.isPresetCaptionsPatchApplied();
        boolean keepHoliday = LocketSettings.isKeepHolidayCaptionsPatchApplied();
        if (!presets && !keepHoliday) {
            return;
        }
        try {
            String existing = values.get(OVERLAY_ITEMS_KEY);
            JSONArray catalog = existing == null || existing.isEmpty()
                    ? new JSONArray()
                    : new JSONArray(existing);
            if (keepHoliday) {
                stripCaptionDateFields(catalog);
            }
            if (presets) {
                catalog.put(presetSection());
            }
            values.put(OVERLAY_ITEMS_KEY, catalog.toString());
        } catch (Throwable ignored) {
            // Keep the stock catalog.
        }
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
            JSONObject icon = new JSONObject()
                    .put("data", preset[1])
                    .put("type", "emoji");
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
        return new JSONObject()
                .put("section", "✨ Ideas")
                .put("items", items);
    }

    /** Publishes whether the upload-size debug row is enabled. */
    public static void addUploadDebugConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isUploadDebugPatchApplied()) {
            return;
        }

        values.put(UPLOAD_DEBUG_KEY, bool(LocketSettings.isUploadDebugActive()));
    }

    /**
     * Replaces the Remote Config quick-reaction JSON with the chosen emoji
     * first. The row asks for five defaults, so a short list would fall back
     * to Locket's hardcoded emojis.
     */
    public static void addQuickReactionConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isDefaultReactionPatchApplied()) {
            return;
        }
        String selected = LocketSettings.getDefaultReaction();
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
                "{\"default_reactions\":" + reactions +
                        ",\"suggestions_enabled\":true,\"time_weight\":0.4," +
                        "\"frequency_weight\":0.6,\"default_bonus_count\":6}"
        );
    }
}
