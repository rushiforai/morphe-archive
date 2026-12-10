package com.smartworldarafath.gboardpro.extension.settings;

import android.content.Context;
import android.media.AudioAttributes;
import android.os.Build;
import android.os.SystemClock;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.util.Log;
import android.view.HapticFeedbackConstants;
import android.view.View;

import java.lang.reflect.Method;

public final class GboardHapticHelper {
    private static final String TAG = "GboardHaptics";
    // Android Framework VibrationAttributes.USAGE_IME_FEEDBACK = 82 (0x52)
    private static final int USAGE_IME_FEEDBACK_FALLBACK = 82;
    // Vivo SystemVibratorExtension IME LRA preset range: 141..150 (10ms buckets 1..100ms), fixed strength 2
    private static final int VIVO_IME_EFFECT_ID_START = 141;
    private static final int VIVO_IME_EFFECT_ID_END = 150;
    private static final int VIVO_IME_EFFECT_STRENGTH = 2;

    private static volatile int sCachedImeUsage = -1;
    private static volatile boolean sVivoMethodsResolved = false;
    private static volatile Method sVivoVibratorProMethod = null;
    private static volatile Method sVivoVibratorProWithAttrMethod = null;
    private static long sLastPreviewTimeMs = 0L;
    private static int sLastPreviewValue = -1;

    private GboardHapticHelper() {}

    private static int resolveImeFeedbackUsage() {
        int cached = sCachedImeUsage;
        if (cached >= 0) {
            return cached;
        }
        int resolved = USAGE_IME_FEEDBACK_FALLBACK;
        try {
            java.lang.reflect.Field f = VibrationAttributes.class.getField("USAGE_IME_FEEDBACK");
            resolved = f.getInt(null);
        } catch (Throwable ignored) {
            resolved = USAGE_IME_FEEDBACK_FALLBACK;
        }
        sCachedImeUsage = resolved;
        return resolved;
    }

    private static void resolveVivoMethods(Vibrator vibrator) {
        if (sVivoMethodsResolved || vibrator == null) {
            return;
        }
        synchronized (GboardHapticHelper.class) {
            if (sVivoMethodsResolved) {
                return;
            }
            try {
                Method m = vibrator.getClass().getMethod("vibratorPro", int.class, long.class, int.class);
                m.setAccessible(true);
                sVivoVibratorProMethod = m;
            } catch (Throwable ignored) {
                sVivoVibratorProMethod = null;
            }
            try {
                Method mAttr = vibrator.getClass().getMethod(
                        "vibratorProWithAttr", int.class, int.class, int.class, int.class, int.class);
                mAttr.setAccessible(true);
                sVivoVibratorProWithAttrMethod = mAttr;
            } catch (Throwable ignored) {
                sVivoVibratorProWithAttrMethod = null;
            }
            sVivoMethodsResolved = true;
        }
    }

    /**
     * On Vivo devices, official Gboard's createOneShot(ms, -1) is intercepted in
     * SystemVibratorExtension.inputMethodCastToEffectID() (with base=1, factor=10)
     * and dispatched via vibratorPro(effectId, -1L, 2) using LRA preset IDs 141..150.
     * Matching that exact call yields identical 0-100ms intensity curves and tactile feel.
     */
    private static boolean tryVivoImeLraVibrate(Vibrator vibrator, int value) {
        if (vibrator == null) {
            return false;
        }
        resolveVivoMethods(vibrator);
        Method proMethod = sVivoVibratorProMethod;
        Method proAttrMethod = sVivoVibratorProWithAttrMethod;
        if (proMethod == null && proAttrMethod == null) {
            return false;
        }

        int clamped = Math.min(100, Math.max(1, value));
        int effectId = Math.min(VIVO_IME_EFFECT_ID_END,
                VIVO_IME_EFFECT_ID_START + ((clamped - 1) / 10));

        if (proMethod != null) {
            try {
                Object res = proMethod.invoke(vibrator, effectId, -1L, VIVO_IME_EFFECT_STRENGTH);
                if (!(res instanceof Long) || ((Long) res).longValue() >= 0L) {
                    return true;
                }
            } catch (Throwable t) {
                Log.d(TAG, "vibratorPro failed, falling back", t);
                sVivoVibratorProMethod = null;
            }
        }

        if (proAttrMethod != null) {
            try {
                int usage = resolveImeFeedbackUsage();
                Object res = proAttrMethod.invoke(
                        vibrator, effectId, VIVO_IME_EFFECT_STRENGTH, usage, 0, -1);
                if (!(res instanceof Long) || ((Long) res).longValue() >= 0L) {
                    return true;
                }
            } catch (Throwable t) {
                Log.d(TAG, "vibratorProWithAttr failed, falling back", t);
                sVivoVibratorProWithAttrMethod = null;
            }
        }

        return false;
    }

    public static void vibrateKeypress(Object vibratorObj, int value, View view) {
        if (value <= 0) {
            return;
        }

        Vibrator vibrator = null;
        if (vibratorObj instanceof Vibrator) {
            vibrator = (Vibrator) vibratorObj;
        }

        boolean vibrated = false;
        if (vibrator != null && vibrator.hasVibrator()) {
            try {
                if (tryVivoImeLraVibrate(vibrator, value)) {
                    vibrated = true;
                } else {
                    VibrationEffect effect = null;
                    boolean supportsPrimitiveClick = false;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        try {
                            supportsPrimitiveClick = vibrator.areAllPrimitivesSupported(
                                    VibrationEffect.Composition.PRIMITIVE_CLICK);
                        } catch (Throwable ignored) {}
                    }

                    if (supportsPrimitiveClick && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        float scale = Math.min(1.0f, Math.max(0.01f, value / 100.0f));
                        effect = VibrationEffect.startComposition()
                                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, scale)
                                .compose();
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        long duration = Math.min(100L, Math.max(1L, (long) value));
                        effect = VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE);
                    }

                    if (effect != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            int imeUsage = resolveImeFeedbackUsage();
                            try {
                                VibrationAttributes attrs = new VibrationAttributes.Builder()
                                        .setUsage(imeUsage)
                                        .build();
                                vibrator.vibrate(effect, attrs);
                                vibrated = true;
                            } catch (Throwable t1) {
                                try {
                                    VibrationAttributes mediaAttrs = new VibrationAttributes.Builder()
                                            .setUsage(VibrationAttributes.USAGE_MEDIA)
                                            .build();
                                    vibrator.vibrate(effect, mediaAttrs);
                                    vibrated = true;
                                } catch (Throwable t2) {
                                    vibrator.vibrate(effect);
                                    vibrated = true;
                                }
                            }
                        } else {
                            try {
                                AudioAttributes audioAttrs = new AudioAttributes.Builder()
                                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                                        .build();
                                vibrator.vibrate(effect, audioAttrs);
                                vibrated = true;
                            } catch (Throwable t) {
                                vibrator.vibrate(effect);
                                vibrated = true;
                            }
                        }
                    } else {
                        vibrator.vibrate(Math.min(100L, Math.max(1L, (long) value)));
                        vibrated = true;
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "Direct vibration failed, falling back to HapticFeedback", t);
            }
        }

        if (!vibrated && view != null) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    view.performHapticFeedback(
                            HapticFeedbackConstants.KEYBOARD_TAP,
                            HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
                                    | HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
                } else {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                }
            } catch (Throwable ignored) {}
        }
    }

    public static void vibratePreview(Context context, int value) {
        if (value <= 0 || context == null) return;
        long now = SystemClock.uptimeMillis();
        if (value == sLastPreviewValue && (now - sLastPreviewTimeMs) < 40L) {
            return;
        }
        sLastPreviewTimeMs = now;
        sLastPreviewValue = value;
        try {
            Vibrator vibrator = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                VibratorManager vm = (VibratorManager) context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
                if (vm != null) {
                    vibrator = vm.getDefaultVibrator();
                }
            }
            if (vibrator == null) {
                vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
            }
            vibrateKeypress(vibrator, value, null);
        } catch (Throwable ignored) {}
    }

    public static boolean onSliderChanged(Object preference, Context context, int value) {
        if (preference == null || !preference.getClass().getName().endsWith("VibrationDurationPreference")) {
            return false;
        }
        if (context == null) {
            return true;
        }
        if (value <= 0) {
            sLastPreviewValue = 0;
            return true;
        }
        long now = SystemClock.uptimeMillis();
        boolean crossedBucket = sLastPreviewValue <= 0 || ((value - 1) / 10) != ((sLastPreviewValue - 1) / 10);
        if ((now - sLastPreviewTimeMs) >= 65L && (crossedBucket || Math.abs(value - sLastPreviewValue) >= 4)) {
            vibratePreview(context, value);
        }
        return true;
    }
}
