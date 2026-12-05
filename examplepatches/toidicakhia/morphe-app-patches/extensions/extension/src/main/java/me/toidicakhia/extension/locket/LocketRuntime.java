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
}
