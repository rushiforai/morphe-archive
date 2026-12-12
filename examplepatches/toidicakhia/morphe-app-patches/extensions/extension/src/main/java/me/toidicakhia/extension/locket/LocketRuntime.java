package me.toidicakhia.extension.locket;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Iterator;
import java.util.Map;

/**
 * Publishes Locket Extra switch values into Locket's native feature
 * configuration snapshot.
 *
 * <p>Locket 2.2.0 reads every feature flag from a native snapshot map built
 * from FirebaseRemoteConfig (`mq4.a(key)` / `mq4.b(key)`). The config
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
    /** True lets the Moment caption input use the raised limits. */
    private static final String UNLIMITED_CAPTIONS_KEY = "android_unlimited_captions";
    /** True adds the friend's @username under their display name. */
    private static final String USERNAME_UNDER_NAME_KEY = "android_username_under_name";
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
        addHideClutterConfigConstants(values);
        addStreakConfigConstant(values);
        addCameraConfigConstant(values);
        addBackCameraConfigConstant(values);
        addHistoryAdsConfigConstant(values);
        addRecordVideoConfigConstant(values);
        addUnsendMessageConfigConstant(values);
        addGhostChatConfigConstant(values);
        addGhostLocketsConfigConstant(values);
        addUnlimitedCaptionsConfigConstant(values);
        addUsernameUnderNameConfigConstant(values);
        addQrScannerConfigConstant(values);
        addMusicCaptionConfigConstant(values);
        addEmailLoginConfigConstant(values);
        addOverlayItemsConfigConstant(values);
        addUploadDebugConfigConstant(values);
        addQuickReactionConfigConstant(values);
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
        // Empty object parses to an empty feature set in the native reader,
        // which keeps upsell surfaces off while this patch is applied.
        values.put(UPSELL_FEATURES_KEY, "{}");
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

    /** Publishes whether the caption input should use the raised limits. */
    public static void addUnlimitedCaptionsConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isUnlimitedCaptionsPatchApplied()) {
            return;
        }

        values.put(UNLIMITED_CAPTIONS_KEY, bool(LocketSettings.isUnlimitedCaptionsActive()));
    }

    /** Publishes whether friend rows should show the @username. */
    public static void addUsernameUnderNameConfigConstant(Map<String, String> values) {
        if (values == null || !LocketSettings.isUsernameUnderNamePatchApplied()) {
            return;
        }

        values.put(USERNAME_UNDER_NAME_KEY, bool(LocketSettings.isUsernameUnderNameActive()));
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
        if (values == null || !LocketSettings.isMusicCaptionPatchApplied()) {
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
            reactions.append('"').append(emoji).append('"');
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
