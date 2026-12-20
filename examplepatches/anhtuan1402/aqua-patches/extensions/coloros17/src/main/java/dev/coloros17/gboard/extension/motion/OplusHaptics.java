package dev.coloros17.gboard.extension.motion;

import android.content.Context;

import java.lang.reflect.Method;

/**
 * Reflection bridge to OPPO/OnePlus O-Haptics linear motor keyboard tap waveform (EffectType 490).
 * Fails cleanly and caches unavailability on devices without OPlus linear motor support.
 */
public final class OplusHaptics {
    private static final int COLOROS17_KEYBOARD_TAP_EFFECT = 490;

    private static volatile boolean initialized;
    private static volatile boolean available;
    private static volatile Method vibrateMethod;
    private static volatile Object cachedEffect;

    private OplusHaptics() {
    }

    public static void triggerKeyTap(Context context) {
        if (context == null) return;
        ensureInitialized();
        if (!available) return;
        try {
            @SuppressWarnings("WrongConstant")
            Object vibrator = context.getSystemService("linearmotor");
            if (vibrator != null && vibrateMethod != null && cachedEffect != null) {
                vibrateMethod.invoke(vibrator, cachedEffect);
            }
        } catch (Throwable ignored) {
            // Never crash IME on OEM haptic mismatch.
        }
    }

    @SuppressWarnings("WrongConstant")
    public static boolean isSupported(Context context) {
        if (context == null) return false;
        ensureInitialized();
        if (!available) return false;
        try {
            return context.getSystemService("linearmotor") != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void ensureInitialized() {
        if (initialized) return;
        synchronized (OplusHaptics.class) {
            if (initialized) return;
            try {
                Class<?> vibratorClass = Class.forName("com.oplus.os.LinearmotorVibrator");
                Class<?> effectClass = Class.forName("com.oplus.os.WaveformEffect");
                Class<?> builderClass = Class.forName("com.oplus.os.WaveformEffect$Builder");
                Object builder = builderClass.getDeclaredConstructor().newInstance();
                Method setType = builderClass.getMethod("setEffectType", int.class);
                Method build = builderClass.getMethod("build");
                Object effect = build.invoke(setType.invoke(builder, COLOROS17_KEYBOARD_TAP_EFFECT));
                Method vibrate = vibratorClass.getMethod("vibrate", effectClass);
                cachedEffect = effect;
                vibrateMethod = vibrate;
                available = effect != null;
            } catch (Throwable ignored) {
                available = false;
            } finally {
                initialized = true;
            }
        }
    }
}
