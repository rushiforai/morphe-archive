/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.media.AudioAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;

/**
 * Runtime ON/OFF controller for suppressing UI haptic feedback vibrations in Maps.
 */
public final class MapsHapticsControl {
    private MapsHapticsControl() {}

    private static boolean suppressed() {
        return !ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.DISABLE_HAPTICS;
    }

    public static boolean performHapticFeedback(View view, int feedbackConstant) {
        if (suppressed()) {
            ZaxorMapsPrefs.recordHit("haptics.blocked");
            return false;
        }
        return view.performHapticFeedback(feedbackConstant);
    }

    public static boolean performHapticFeedback(View view, int feedbackConstant, int flags) {
        if (suppressed()) {
            ZaxorMapsPrefs.recordHit("haptics.blocked");
            return false;
        }
        return view.performHapticFeedback(feedbackConstant, flags);
    }

    public static void vibrate(Vibrator vibrator, VibrationEffect effect) {
        if (suppressed()) {
            ZaxorMapsPrefs.recordHit("haptics.blocked");
            return;
        }
        vibrator.vibrate(effect);
    }

    @SuppressWarnings("deprecation")
    public static void vibrate(Vibrator vibrator, VibrationEffect effect, AudioAttributes attrs) {
        if (suppressed()) {
            ZaxorMapsPrefs.recordHit("haptics.blocked");
            return;
        }
        vibrator.vibrate(effect, attrs);
    }

    @SuppressWarnings("deprecation")
    public static void vibrate(Vibrator vibrator, long millis) {
        if (suppressed()) {
            ZaxorMapsPrefs.recordHit("haptics.blocked");
            return;
        }
        vibrator.vibrate(millis);
    }

    @SuppressWarnings("deprecation")
    public static void vibrate(Vibrator vibrator, long[] pattern, int repeat) {
        if (suppressed()) {
            ZaxorMapsPrefs.recordHit("haptics.blocked");
            return;
        }
        vibrator.vibrate(pattern, repeat);
    }
}
