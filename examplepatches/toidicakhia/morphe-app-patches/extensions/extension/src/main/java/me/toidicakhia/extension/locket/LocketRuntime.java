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
     * or turning the switch off restores Locket's stock full-photo path.
     */
    public static void addCameraConfigConstant(Map values) {
        if (values == null) {
            return;
        }

        boolean paused = LocketSettings.isPaused();
        values.put(FULL_CAMERA_KEY, paused || !LocketSettings.isFastCamera());
    }
}
