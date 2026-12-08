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
    private static final Object CACHE_LOCK = new Object();
    private static volatile VibratorCache cachedVibrator;

    private static final class VibratorCache {
        final Context contextKey;
        final Vibrator vibrator;
        final VibrationEffect startEffect;
        final VibrationEffect stopEffect;
        final VibrationEffect cancelEffect;
        final VibrationEffect errorEffect;

        VibratorCache(
                Context contextKey,
                Vibrator vibrator,
                VibrationEffect startEffect,
                VibrationEffect stopEffect,
                VibrationEffect cancelEffect,
                VibrationEffect errorEffect) {
            this.contextKey = contextKey;
            this.vibrator = vibrator;
            this.startEffect = startEffect;
            this.stopEffect = stopEffect;
            this.cancelEffect = cancelEffect;
            this.errorEffect = errorEffect;
        }
    }

    enum Cue {
        START,
        STOP,
        CANCEL,
        ERROR
    }

    private RamblerDictationHaptics() {
    }

    static void clearForTesting() {
        cachedVibrator = null;
    }

    static void playListeningCue(boolean started) {
        playCue(RamblerFlagRuntime.resolveContext(), started ? Cue.START : Cue.STOP);
    }

    static void playListeningCue(Context context, boolean started) {
        playCue(context, started ? Cue.START : Cue.STOP);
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
                    || !RamblerEnhancementsSettings.readDictationHapticsEnabled(context)
                    || context.checkSelfPermission(Manifest.permission.VIBRATE)
                            != PackageManager.PERMISSION_GRANTED) {
                return;
            }

            VibratorCache cache = resolveVibratorCache(context);
            if (cache == null) {
                return;
            }

            VibrationEffect effect;
            switch (cue) {
                case START:
                    effect = cache.startEffect;
                    break;
                case STOP:
                    effect = cache.stopEffect;
                    break;
                case CANCEL:
                    effect = cache.cancelEffect;
                    break;
                case ERROR:
                    effect = cache.errorEffect;
                    break;
                default:
                    return;
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // Respect system Touch feedback when enabled; otherwise use
                // USAGE_ACCESSIBILITY so opt-in dictation cues still work while
                // honoring Silent / Do Not Disturb policies (never bypassing via USAGE_ALARM).
                int usage = isSystemTouchFeedbackEnabled(context)
                        ? VibrationAttributes.USAGE_TOUCH
                        : VibrationAttributes.USAGE_ACCESSIBILITY;
                cache.vibrator.vibrate(effect, VibrationAttributes.createForUsage(usage));
            } else {
                cache.vibrator.vibrate(effect);
            }
        } catch (Throwable ignored) {
            // Haptic feedback is optional and must never interrupt dictation.
        }
    }

    private static VibratorCache resolveVibratorCache(Context context) {
        Context app = context.getApplicationContext();
        Context key = app != null ? app : context;
        VibratorCache current = cachedVibrator;
        if (current != null && current.contextKey == key) {
            return current;
        }
        synchronized (CACHE_LOCK) {
            current = cachedVibrator;
            if (current != null && current.contextKey == key) {
                return current;
            }
            Vibrator vibrator = resolveVibrator(key);
            if (vibrator == null || !vibrator.hasVibrator()) {
                return null;
            }
            boolean supportsClick = false;
            boolean supportsTick = false;
            boolean supportsLowTick = false;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                supportsClick = vibrator.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_CLICK);
                supportsTick = vibrator.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_TICK);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                supportsLowTick = vibrator.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_LOW_TICK);
            }
            VibrationEffect startEffect = buildEffect(Cue.START, supportsClick, supportsTick, supportsLowTick);
            VibrationEffect stopEffect = buildEffect(Cue.STOP, supportsClick, supportsTick, supportsLowTick);
            VibrationEffect cancelEffect = buildEffect(Cue.CANCEL, supportsClick, supportsTick, supportsLowTick);
            VibrationEffect errorEffect = buildEffect(Cue.ERROR, supportsClick, supportsTick, supportsLowTick);
            VibratorCache built = new VibratorCache(
                    key, vibrator, startEffect, stopEffect, cancelEffect, errorEffect);
            cachedVibrator = built;
            return built;
        }
    }

    private static VibrationEffect buildEffect(
            Cue cue, boolean supportsClick, boolean supportsTick, boolean supportsLowTick) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (cue == Cue.START && supportsClick) {
                return VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.9f)
                        .compose();
            }
            if (cue == Cue.STOP) {
                if (supportsTick) {
                    return VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.7f)
                            .compose();
                }
                if (supportsClick) {
                    return VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.45f)
                            .compose();
                }
            }
            if (cue == Cue.CANCEL) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && supportsLowTick) {
                    return VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.65f)
                            .compose();
                }
                if (supportsTick) {
                    return VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.5f)
                            .compose();
                }
            }
            if (cue == Cue.ERROR) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && supportsLowTick) {
                    return VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.6f)
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.75f, 65)
                            .compose();
                }
                if (supportsTick) {
                    return VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.55f)
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.65f, 65)
                            .compose();
                }
            }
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
