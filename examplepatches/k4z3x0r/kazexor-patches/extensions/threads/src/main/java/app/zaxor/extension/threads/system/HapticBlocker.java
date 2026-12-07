/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.system;

import android.media.AudioAttributes;
import android.os.Build;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;

import androidx.annotation.RequiresApi;

import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;

/**
 * Intercepts both {@link View#performHapticFeedback} and all {@link Vibrator#vibrate} call sites
 * across Threads (Compose, Views, IgHapticFeedback, GizmoPlayer, and CameraCore haptics).
 */
public final class HapticBlocker {
    private HapticBlocker() {
    }

    public static boolean perform(View view, int feedbackConstant) {
        if (shouldBlock("haptic events blocked")) return false;
        return view != null && view.performHapticFeedback(feedbackConstant);
    }

    public static boolean perform(View view, int feedbackConstant, int flags) {
        if (shouldBlock("haptic events blocked")) return false;
        return view != null && view.performHapticFeedback(feedbackConstant, flags);
    }

    @SuppressWarnings("deprecation")
    public static void vibrate(Vibrator vibrator, long milliseconds) {
        if (vibrator == null || shouldBlock("vibrator pulses blocked")) return;
        vibrator.vibrate(milliseconds);
    }

    @SuppressWarnings("deprecation")
    public static void vibrate(Vibrator vibrator, long milliseconds, AudioAttributes attributes) {
        if (vibrator == null || shouldBlock("vibrator pulses blocked")) return;
        vibrator.vibrate(milliseconds, attributes);
    }

    @SuppressWarnings("deprecation")
    public static void vibrate(Vibrator vibrator, long[] pattern, int repeat) {
        if (vibrator == null || shouldBlock("vibrator pulses blocked")) return;
        vibrator.vibrate(pattern, repeat);
    }

    @SuppressWarnings("deprecation")
    public static void vibrate(Vibrator vibrator, long[] pattern, int repeat, AudioAttributes attributes) {
        if (vibrator == null || shouldBlock("vibrator pulses blocked")) return;
        vibrator.vibrate(pattern, repeat, attributes);
    }

    public static void vibrate(Vibrator vibrator, VibrationEffect effect) {
        if (vibrator == null || shouldBlock("vibrator pulses blocked")) return;
        vibrator.vibrate(effect);
    }

    @SuppressWarnings("deprecation")
    public static void vibrate(Vibrator vibrator, VibrationEffect effect, AudioAttributes attributes) {
        if (vibrator == null || shouldBlock("vibrator pulses blocked")) return;
        vibrator.vibrate(effect, attributes);
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    public static void vibrate(Vibrator vibrator, VibrationEffect effect, VibrationAttributes attributes) {
        if (vibrator == null || shouldBlock("vibrator pulses blocked")) return;
        Api33Vibrator.vibrate(vibrator, effect, attributes);
    }

    private static boolean shouldBlock(String metric) {
        try {
            HookStatus.invoked(FamilyNames.DISABLE_HAPTIC_FEEDBACK);
            if (!Utils.settingsReady() || !Settings.DISABLE_HAPTIC_FEEDBACK.get()) return false;
            HookStatus.counted(FamilyNames.DISABLE_HAPTIC_FEEDBACK, metric);
            return true;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.DISABLE_HAPTIC_FEEDBACK, "haptic blocker", t);
            return false;
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private static final class Api33Vibrator {
        static void vibrate(Vibrator vibrator, VibrationEffect effect, VibrationAttributes attributes) {
            vibrator.vibrate(effect, attributes);
        }
    }
}
