package dev.filmcraft.extension.neofilm;

import android.os.Build;
import android.view.HapticFeedbackConstants;
import android.view.View;

/**
 * Runtime helper for customizing NeoFilm's shutter audio volume/pitch,
 * film-roll reload sound, and mechanical shutter haptic feedback live from
 * {@link NeoFilmPrefs}.
 */
@SuppressWarnings("unused")
public final class CameraFeedbackHook {
    public static final int HAPTIC_DEFAULT = 0;
    public static final int HAPTIC_LIGHT = 1;
    public static final int HAPTIC_HEAVY = 2;
    public static final int HAPTIC_OFF = 3;

    private CameraFeedbackHook() {
    }

    public static float getShutterVolume() {
        return NeoFilmPrefs.getShutterVolumePercent() / 100.0f;
    }

    public static float getShutterPitch() {
        return NeoFilmPrefs.getShutterPitchPercent() / 100.0f;
    }

    public static boolean isReloadSoundMuted() {
        return NeoFilmPrefs.isDisableReloadSound();
    }

    public static void performLiveHaptic(View view) {
        performCustomHaptic(view, NeoFilmPrefs.getHapticStyle());
    }

    public static void performCustomHaptic(View view, int style) {
        if (view == null || style == HAPTIC_OFF) {
            return;
        }
        try {
            int feedbackConstant;
            if (style == HAPTIC_LIGHT) {
                feedbackConstant = HapticFeedbackConstants.CLOCK_TICK;
            } else if (style == HAPTIC_HEAVY) {
                if (Build.VERSION.SDK_INT >= 30) {
                    feedbackConstant = HapticFeedbackConstants.CONFIRM;
                } else {
                    feedbackConstant = HapticFeedbackConstants.LONG_PRESS;
                }
            } else {
                // Default NeoFilm mechanical feedback
                feedbackConstant = Build.VERSION.SDK_INT >= 30
                    ? HapticFeedbackConstants.GESTURE_START
                    : HapticFeedbackConstants.KEYBOARD_TAP;
            }
            view.performHapticFeedback(
                feedbackConstant,
                HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
            );
        } catch (Exception ignored) {
            // Preserve camera stability if device OEM rejects a haptic constant.
        }
    }
}
