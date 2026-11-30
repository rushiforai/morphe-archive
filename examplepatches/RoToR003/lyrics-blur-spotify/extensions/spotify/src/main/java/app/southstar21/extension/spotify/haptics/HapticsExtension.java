package app.southstar21.extension.spotify.haptics;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.provider.Settings;
import android.view.HapticFeedbackConstants;
import android.view.View;

/**
 * Tactile feedback for Spotify: every button press plays a short, rich, amplitude-shaped
 * vibration instead of the stock faint tick.
 *
 * <p>Spotify's Compose UI routes all of its haptics through two internal LocalHapticFeedback
 * implementations (Lp/d2z;->a(I)V and Lp/zdq1;->a(I)V in 9.2.4.2644). The patch replaces what
 * runs on every call with {@link #play(View, int)} here; the semantic bucket (the int argument,
 * as mapped from the semantic gesture type) is intentionally ignored so that feedback is uniform
 * everywhere.
 *
 * <p>Patterns are designed for the AAC ESA1016 (X-axis LRA, ~150-230 Hz resonant frequency,
 * amplitude-controlled) and similar linear motors: a firm attack at high amplitude, a short body
 * and a quick decay. Two "shape" options ({@link #style()}) and three strength options
 * ({@link #intensity()}) are baked in at patch time by the Morphe patch (see HapticsPatch.kt);
 * the values below are only the fallbacks used when the patch does not rewrite them.
 *
 * <p>The system-wide "Touch feedback" setting (Settings.System haptic_feedback_enabled) is
 * respected, exactly like Spotify's own Vibrator path: when that setting is off, playback of
 * effects is silently skipped.
 */
@SuppressLint("NewApi")
@SuppressWarnings("unused")
public final class HapticsExtension {
    private static final String HAPTIC_SETTING = "haptic_feedback_enabled";

    // Pattern shapes. timings alternates [delay, on, off, on, off, on]; amplitudes align with
    // it (0 for "off" segments). All shapes fit under ~90 ms — no mushy long buzzes on an LRA.
    private static final long[][] SHAPES = {
        // 0 = Bloom: a rising swell into a firm thump, plus a soft decay tail.
        {0, 18, 10, 30, 10, 16},
        // 1 = Tactile (default): crisp attack, firm body, short tail.
        {0, 12, 8, 24, 8, 12},
        // 2 = Double tap: two distinct pulses (~74 ms apart).
        {0, 20, 34, 20},
    };
    private static final int[][] SHAPE_AMPLITUDES = {
        {0, 150, 0, 255, 0, 90},
        {0, 140, 0, 235, 0, 60},
        {0, 200, 0, 235},
    };

    // 0 = Soft, 1 = Standard, 2 = Strong. Amplitude multiplier for non-zero segments.
    private static final float[] STRENGTH = {0.72f, 0.88f, 1.0f};

    private HapticsExtension() {
    }

    // The methods below are overwritten by the patch with the values chosen in Morphe.

    /** Pattern shape: 0 = Bloom, 1 = Tactile, 2 = Double tap. */
    public static int style() {
        return 1;
    }

    /** Strength: 0 = Soft, 1 = Standard, 2 = Strong. */
    public static int intensity() {
        return 1;
    }

    /**
     * Plays the configured pattern for one user interaction. Called from both LocalHapticFeedback
     * implementations after the patch replaces their bodies.
     *
     * @param view the view the gesture happened on (may be null; then nothing happens)
     * @param code Spotify's internal semantic bucket (ignored — feedback is uniform)
     */
    public static void play(View view, int code) {
        try {
            Context context = view != null ? view.getContext() : null;
            if (context == null) return;
            if (!systemHapticsEnabled(context)) return;

            Vibrator vibrator = getVibrator(context);
            if (vibrator == null || !vibrator.hasVibrator()) {
                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                return;
            }

            int style = clamp(style(), 0, SHAPES.length - 1);
            int strength = clamp(intensity(), 0, STRENGTH.length - 1);
            float scale = STRENGTH[strength];

            long[] timings = SHAPES[style];
            int[] amplitudes = SHAPE_AMPLITUDES[style].clone();
            boolean amplitudeControl = Build.VERSION.SDK_INT >= 26 && vibrator.hasAmplitudeControl();
            for (int i = 0; i < amplitudes.length; i++) {
                int amplitude = amplitudes[i];
                if (amplitude == 0) continue;
                amplitudes[i] = amplitudeControl
                    ? clamp(Math.round(amplitude * scale), 48, 255)
                    : 255;
            }

            if (Build.VERSION.SDK_INT >= 26) {
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1));
            } else {
                // Legacy path: collapse the "on" phases into one pulse of the same total length.
                long onTotal = 0;
                for (int i = 1; i < timings.length; i += 2) onTotal += timings[i];
                //noinspection deprecation
                vibrator.vibrate(new long[] {0, Math.max(30, onTotal)}, -1);
            }
        } catch (Throwable t) {
            // Never crash the host app over haptics; fall back to the platform call.
            try {
                if (view != null) {
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                }
            } catch (Throwable ignored) {
                // no haptics, no crash
            }
        }
    }

    private static Vibrator getVibrator(Context context) {
        try {
            if (Build.VERSION.SDK_INT >= 31) {
                VibratorManager manager = context.getSystemService(VibratorManager.class);
                return manager != null ? manager.getDefaultVibrator() : null;
            }
            //noinspection deprecation
            return (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean systemHapticsEnabled(Context context) {
        try {
            return Settings.System.getInt(context.getContentResolver(), HAPTIC_SETTING, 1) == 1;
        } catch (Throwable t) {
            // Some builds/permissions deny the read; default to enabled.
            return true;
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
