package com.akshaykadam.pixelboard.extension.settings;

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

public final class GboardHapticHelper {
    private static final String TAG = "GboardHaptics";
    // Android Framework VibrationAttributes.USAGE_IME_FEEDBACK = 82 (0x52), NOT 18 (which is USAGE_TOUCH)
    private static final int USAGE_IME_FEEDBACK_FALLBACK = 82;
    private static volatile int sCachedImeUsage = -1;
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
            // Prior to Android 14/15 hidden field lookup, 82 (0x52) maps directly to USAGE_IME_FEEDBACK
            resolved = USAGE_IME_FEEDBACK_FALLBACK;
        }
        sCachedImeUsage = resolved;
        return resolved;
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
                VibrationEffect effect = null;
                boolean supportsPrimitiveClick = false;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    try {
                        supportsPrimitiveClick = vibrator.areAllPrimitivesSupported(
                                VibrationEffect.Composition.PRIMITIVE_CLICK);
                    } catch (Throwable ignored) {}
                }

                if (supportsPrimitiveClick && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    // Matches official Gboard (PressEffectPlayerImpl.f) PRIMITIVE_CLICK composition:
                    // keeps every keypress a crisp uniform click whose intensity scales monotonically (0.05..1.00)
                    // without triggering OEM HAL Prebaked<->RawStep mode jumps.
                    float norm = Math.min(1.0f, Math.max(0.01f, value / 100.0f));
                    float scale = 0.05f + 0.95f * norm;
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
        if (context == null || value <= 0) {
            return true;
        }
        long now = SystemClock.uptimeMillis();
        if ((now - sLastPreviewTimeMs) >= 65L && (sLastPreviewValue <= 0 || Math.abs(value - sLastPreviewValue) >= 4)) {
            vibratePreview(context, value);
        }
        return true;
    }
}
