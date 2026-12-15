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
        final VibrationEffect[] effects;

        VibratorCache(Context contextKey, Vibrator vibrator, VibrationEffect[] effects) {
            this.contextKey = contextKey;
            this.vibrator = vibrator;
            this.effects = effects;
        }
    }

    enum Cue {
        START,
        STOP,
        CANCEL,
        ERROR
    }

    private RamblerDictationHaptics() {}

    static void clearForTesting() { cachedVibrator = null; }
    static void playListeningCue(boolean started) { playCue(RamblerFlagRuntime.resolveContext(), started ? Cue.START : Cue.STOP); }
    static void playListeningCue(Context context, boolean started) { playCue(context, started ? Cue.START : Cue.STOP); }
    static void playCancelCue() { playCue(RamblerFlagRuntime.resolveContext(), Cue.CANCEL); }
    static void playErrorCue() { playCue(RamblerFlagRuntime.resolveContext(), Cue.ERROR); }

    static void playCue(Context context, Cue cue) {
        try {
            if (context == null || cue == null
                    || !RamblerEnhancementsSettings.readDictationHapticsEnabled(context)
                    || context.checkSelfPermission(Manifest.permission.VIBRATE)
                            != PackageManager.PERMISSION_GRANTED) {
                return;
            }
            VibratorCache cache = resolveVibratorCache(context);
            if (cache == null) return;
            VibrationEffect effect = cache.effects[cue.ordinal()];
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // Honor Silent/DND via USAGE_TOUCH or USAGE_ACCESSIBILITY (never USAGE_ALARM).
                int usage = isSystemTouchFeedbackEnabled(context)
                        ? VibrationAttributes.USAGE_TOUCH
                        : VibrationAttributes.USAGE_ACCESSIBILITY;
                cache.vibrator.vibrate(effect, VibrationAttributes.createForUsage(usage));
            } else {
                cache.vibrator.vibrate(effect);
            }
        } catch (Throwable ignored) {
            // Optional haptic cues must never interrupt dictation.
        }
    }

    private static VibratorCache resolveVibratorCache(Context context) {
        Context app = context.getApplicationContext();
        Context key = app != null ? app : context;
        VibratorCache current = cachedVibrator;
        if (current != null && current.contextKey == key) return current;
        synchronized (CACHE_LOCK) {
            current = cachedVibrator;
            if (current != null && current.contextKey == key) return current;
            Vibrator vibrator = resolveVibrator(key);
            if (vibrator == null || !vibrator.hasVibrator()) return null;
            boolean click = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                    && vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_CLICK);
            boolean tick = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                    && vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_TICK);
            boolean lowTick = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                    && vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_LOW_TICK);
            Cue[] cues = Cue.values();
            VibrationEffect[] effects = new VibrationEffect[cues.length];
            for (Cue cue : cues) {
                effects[cue.ordinal()] = buildEffect(cue, click, tick, lowTick);
            }
            return cachedVibrator = new VibratorCache(key, vibrator, effects);
        }
    }

    private static VibrationEffect buildEffect(
            Cue cue, boolean supportsClick, boolean supportsTick, boolean supportsLowTick) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            switch (cue) {
                case START:
                    if (supportsClick) return composeSingle(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.9f);
                    break;
                case STOP:
                    if (supportsTick) return composeSingle(VibrationEffect.Composition.PRIMITIVE_TICK, 0.7f);
                    if (supportsClick) return composeSingle(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.45f);
                    break;
                case CANCEL:
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && supportsLowTick) {
                        return composeSingle(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.65f);
                    }
                    if (supportsTick) return composeSingle(VibrationEffect.Composition.PRIMITIVE_TICK, 0.5f);
                    break;
                case ERROR:
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && supportsLowTick) {
                        return composeDouble(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.6f, 0.75f, 65);
                    }
                    if (supportsTick) {
                        return composeDouble(VibrationEffect.Composition.PRIMITIVE_TICK, 0.55f, 0.65f, 65);
                    }
                    break;
            }
        }
        if (cue == Cue.ERROR) {
            return VibrationEffect.createWaveform(
                    new long[]{0L, 14L, 55L, 18L}, new int[]{0, 120, 0, 150}, -1);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return VibrationEffect.createPredefined(
                    cue == Cue.START ? VibrationEffect.EFFECT_CLICK : VibrationEffect.EFFECT_TICK);
        }
        return VibrationEffect.createOneShot(cue == Cue.START ? 22 : 12, VibrationEffect.DEFAULT_AMPLITUDE);
    }

    private static VibrationEffect composeSingle(int primitive, float scale) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null;
        return VibrationEffect.startComposition().addPrimitive(primitive, scale).compose();
    }

    private static VibrationEffect composeDouble(int primitive, float s1, float s2, int delayMs) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null;
        return VibrationEffect.startComposition()
                .addPrimitive(primitive, s1)
                .addPrimitive(primitive, s2, delayMs)
                .compose();
    }

    @SuppressWarnings("deprecation")
    private static boolean isSystemTouchFeedbackEnabled(Context context) {
        try {
            var resolver = context.getContentResolver();
            if (Settings.System.getInt(resolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) == 0) {
                return false;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    && Settings.System.getInt(resolver, SETTING_HAPTIC_FEEDBACK_INTENSITY, 1) == 0) {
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
            if (manager != null && manager.getDefaultVibrator() != null) {
                return manager.getDefaultVibrator();
            }
        }
        return context.getSystemService(Vibrator.class);
    }
}
