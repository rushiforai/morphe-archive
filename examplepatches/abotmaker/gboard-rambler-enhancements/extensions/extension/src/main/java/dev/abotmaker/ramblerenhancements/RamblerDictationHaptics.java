package dev.abotmaker.ramblerenhancements;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.provider.Settings;

final class RamblerDictationHaptics {
    private static final String SETTING_HAPTIC_FEEDBACK_INTENSITY = "haptic_feedback_intensity";

    interface CueObserver {
        void onCue(Cue cue);
    }

    private static volatile CueObserver observerForTesting;

    private RamblerDictationHaptics() {
    }

    enum Cue {
        START,
        STOP,
        PAUSE,
        CANCEL,
        ERROR,
        DETENT
    }

    static void setObserverForTesting(CueObserver observer) {
        observerForTesting = observer;
    }

    static void playListeningCue(boolean started) {
        playCue(RamblerFlagRuntime.resolveContext(), started ? Cue.START : Cue.STOP);
    }

    static void playListeningCue(Context context, boolean started) {
        playCue(context, started ? Cue.START : Cue.STOP);
    }

    static void playPauseCue(Context context) {
        playCue(context, Cue.PAUSE);
    }

    static void playDetentCue(Context context) {
        playCue(context, Cue.DETENT);
    }

    static void playCancelCue() {
        playCue(RamblerFlagRuntime.resolveContext(), Cue.CANCEL);
    }

    static void playErrorCue() {
        playCue(RamblerFlagRuntime.resolveContext(), Cue.ERROR);
    }

    static void playCue(Context context, Cue cue) {
        try {
            if (context == null
                    || cue == null
                    || !RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                    || !RamblerEnhancementsSettings.readDictationHapticsEnabled(context)) {
                return;
            }
            CueObserver observer = observerForTesting;
            if (observer != null) {
                observer.onCue(cue);
            }
            if (context.checkSelfPermission(Manifest.permission.VIBRATE)
                    != PackageManager.PERMISSION_GRANTED) {
                return;
            }

            Vibrator vibrator = resolveVibrator(context);
            if (vibrator == null || !vibrator.hasVibrator()) {
                return;
            }

            VibrationEffect effect = buildEffect(vibrator, cue);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // Respect the user's touch feedback intensity when system Touch feedback is on;
                // when Touch feedback is off, fall back to USAGE_ALARM so this explicit opt-in
                // dictation cue is not silently dropped by VibratorManagerService.
                int usage = isSystemTouchFeedbackEnabled(context)
                        ? VibrationAttributes.USAGE_TOUCH
                        : VibrationAttributes.USAGE_ALARM;
                vibrator.vibrate(effect, VibrationAttributes.createForUsage(usage));
            } else {
                vibrator.vibrate(effect);
            }
        } catch (Throwable ignored) {
            // Haptic feedback is optional and must never interrupt dictation.
        }
    }

    private static VibrationEffect buildEffect(Vibrator vibrator, Cue cue) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (cue == Cue.START
                    && vibrator.areAllPrimitivesSupported(
                            VibrationEffect.Composition.PRIMITIVE_CLICK)) {
                return VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.9f)
                        .compose();
            }
            if (cue == Cue.STOP) {
                if (vibrator.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_TICK)) {
                    return VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.7f)
                            .compose();
                }
                if (vibrator.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_CLICK)) {
                    return VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.45f)
                            .compose();
                }
            }
            if (cue == Cue.CANCEL) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                        && vibrator.areAllPrimitivesSupported(
                                VibrationEffect.Composition.PRIMITIVE_LOW_TICK)) {
                    return VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.65f)
                            .compose();
                }
                if (vibrator.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_TICK)) {
                    return VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.5f)
                            .compose();
                }
            }
            if (cue == Cue.PAUSE) {
                if (vibrator.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_TICK)) {
                    return VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.45f)
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.35f, 40)
                            .compose();
                }
                if (vibrator.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_CLICK)) {
                    return VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.35f)
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.28f, 40)
                            .compose();
                }
            }
            if (cue == Cue.DETENT) {
                if (vibrator.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_TICK)) {
                    return VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.35f)
                            .compose();
                }
                if (vibrator.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_CLICK)) {
                    return VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.25f)
                            .compose();
                }
            }
            if (cue == Cue.ERROR) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                        && vibrator.areAllPrimitivesSupported(
                                VibrationEffect.Composition.PRIMITIVE_LOW_TICK)) {
                    return VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.6f)
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.75f, 65)
                            .compose();
                }
                if (vibrator.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_TICK)) {
                    return VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.55f)
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.65f, 65)
                            .compose();
                }
            }
        }
        if (cue == Cue.PAUSE) {
            return VibrationEffect.createWaveform(
                    new long[]{0L, 10L, 40L, 10L},
                    new int[]{0, 95, 0, 75},
                    -1);
        }
        if (cue == Cue.DETENT) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                return VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK);
            }
            return VibrationEffect.createOneShot(8, 80);
        }
        if (cue == Cue.ERROR) {
            return VibrationEffect.createWaveform(
                    new long[]{0L, 14L, 55L, 18L},
                    new int[]{0, 120, 0, 150},
                    -1);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return VibrationEffect.createPredefined(
                    cue == Cue.START ? VibrationEffect.EFFECT_CLICK : VibrationEffect.EFFECT_TICK);
        }
        return VibrationEffect.createOneShot(
                cue == Cue.START ? 22 : 12, VibrationEffect.DEFAULT_AMPLITUDE);
    }

    @SuppressWarnings("deprecation")
    private static boolean isSystemTouchFeedbackEnabled(Context context) {
        try {
            if (Settings.System.getInt(context.getContentResolver(),
                    Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) == 0) {
                return false;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    && Settings.System.getInt(context.getContentResolver(),
                            SETTING_HAPTIC_FEEDBACK_INTENSITY, 1) == 0) {
                return false;
            }
        } catch (Throwable ignored) {
            // Treat unreadable settings as enabled.
        }
        return true;
    }

    @SuppressWarnings("deprecation")
    private static Vibrator resolveVibrator(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager manager = context.getSystemService(VibratorManager.class);
            if (manager != null) {
                Vibrator defaultVibrator = manager.getDefaultVibrator();
                if (defaultVibrator != null) {
                    return defaultVibrator;
                }
            }
        }
        return context.getSystemService(Vibrator.class);
    }
}
