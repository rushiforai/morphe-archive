package me.toidicakhia.extension.locket;

import java.util.Map;

/**
 * Native config values exposed through React Native Firebase.
 *
 * <p>Locket 1.247.3 keeps its JavaScript Remote Config cache on bundled
 * defaults, so rewriting the native config cache is not visible to its Hermes
 * getters. The two switch values are therefore published as RNFB config module
 * constants; the Hermes getter patch points the getters at these constants.
 */
@SuppressWarnings("unused")
public final class LocketRuntime {

    private static final String GOLD_KEY = "android_gold_subscription_override";
    private static final String FEATURE_GATES_KEY = "android_feature_gates_override";
    /** True selects Locket's stock full-photo path instead of the fast snapshot. */
    private static final String FULL_CAMERA_KEY = "android_full_capture";
    /** True lets Locket render in-feed History ads again. */
    private static final String HISTORY_ADS_KEY = "android_history_ads_enabled";
    /** True selects the rear camera when Locket's camera screen initializes. */
    private static final String BACK_CAMERA_KEY = "android_back_camera";
    /** True lets the patched feature-gate getter report video modes as enabled. */
    private static final String RECORD_VIDEO_KEY = "android_video_recording";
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
    /** True enables the in-camera QR scanner and the profile QR sheet. */
    private static final String QR_SCANNER_KEY = "android_qr_code_config";
    /** True shows the uploaded file size while sending. */
    private static final String UPLOAD_DEBUG_KEY = "android_upload_debug";
    /** The RC JSON consumed by the quick-reaction row. */
    private static final String QUICK_REACTION_KEY = "quick_reaction_params";
    private static final String[] STOCK_REACTIONS = {"💛", "🔥", "😂", "👍", "💀"};

    private LocketRuntime() {
    }

    /** Adds the Extra switch values to the RNFB config module constants. */
    public static void addConfigConstants(Map values) {
        if (values == null) {
            return;
        }

        boolean paused = LocketSettings.isPaused();
        values.put(GOLD_KEY, !paused && LocketSettings.isUnlockGold());
        values.put(FEATURE_GATES_KEY, !paused && LocketSettings.isForceFeatureGates());
    }

    /**
     * Adds the camera-capture switch to the same constants map. Stopping Extra
     * or turning the switch off selects the full-photo path; the patched
     * capture handler ignores Locket's fetched camera flags and uses this value.
     */
    public static void addCameraConfigConstant(Map values) {
        if (values == null) {
            return;
        }

        boolean paused = LocketSettings.isPaused();
        values.put(FULL_CAMERA_KEY, paused || !LocketSettings.isFastCamera());
    }

    /**
     * Publishes the camera selected when Locket's camera screen initializes.
     * The patched camera-config getter reads this constant, so a change applies
     * after the next app restart. Pausing Extra restores the stock front camera.
     */
    public static void addBackCameraConfigConstant(Map values) {
        if (values == null) {
            return;
        }

        boolean paused = LocketSettings.isPaused();
        values.put(BACK_CAMERA_KEY, !paused && LocketSettings.isBackCameraDefault());
    }

    /**
     * Publishes whether Locket may render History ads. The patched getter
     * reads this constant, so turning the Extra switch off allows ads again
     * after the next app restart.
     */
    public static void addHistoryAdsConfigConstant(Map values) {
        if (values == null) {
            return;
        }

        values.put(HISTORY_ADS_KEY, !LocketSettings.isHistoryAdsBlocked());
    }

    /**
     * Publishes whether the video gates should be forced on. The patched
     * feature-status getter reads this constant, so the switch applies after
     * the next app restart.
     */
    public static void addRecordVideoConfigConstant(Map values) {
        if (values == null) {
            return;
        }

        values.put(RECORD_VIDEO_KEY, LocketSettings.isRecordVideoActive());
    }

    /**
     * Publishes whether Locket may show Undo Send. The patched getter reads
     * this constant, so a change applies after the next app restart.
     */
    public static void addUnsendMessageConfigConstant(Map values) {
        if (values == null) {
            return;
        }

        values.put(UNSEND_MESSAGE_KEY, LocketSettings.isUnsendMessageActive());
    }

    /** Publishes whether chat read receipts should be suppressed. */
    public static void addGhostChatConfigConstant(Map values) {
        if (values == null) {
            return;
        }

        values.put(GHOST_CHAT_KEY, LocketSettings.isGhostChatActive());
    }

    /** Publishes whether Locket may mark moments as viewed. */
    public static void addGhostLocketsConfigConstant(Map values) {
        if (values == null) {
            return;
        }

        values.put(GHOST_LOCKETS_KEY, !LocketSettings.isGhostLocketsActive());
    }

    /** Publishes whether the caption input should use the raised limits. */
    public static void addUnlimitedCaptionsConfigConstant(Map values) {
        if (values == null) {
            return;
        }

        values.put(UNLIMITED_CAPTIONS_KEY, LocketSettings.isUnlimitedCaptionsActive());
    }

    /** Publishes whether friend rows should show the @username. */
    public static void addUsernameUnderNameConfigConstant(Map values) {
        if (values == null) {
            return;
        }

        values.put(USERNAME_UNDER_NAME_KEY, LocketSettings.isUsernameUnderNameActive());
    }

    /** Publishes whether the QR scanner and profile QR sheet are enabled. */
    public static void addQrScannerConfigConstant(Map values) {
        if (values == null) {
            return;
        }

        values.put(QR_SCANNER_KEY, LocketSettings.isQrScannerActive());
    }

    /** Publishes whether the upload-size debug row is enabled. */
    public static void addUploadDebugConfigConstant(Map values) {
        if (values == null) {
            return;
        }

        values.put(UPLOAD_DEBUG_KEY, LocketSettings.isUploadDebugActive());
    }

    /**
     * Replaces the Remote Config quick-reaction JSON with the chosen emoji
     * first. The row asks for five defaults, so a short list would fall back
     * to Locket's hardcoded emojis.
     */
    public static void addQuickReactionConfigConstant(Map values) {
        if (values == null) {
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
