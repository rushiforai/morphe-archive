package app.morphe.extension.syncforreddit.ui.haptics;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Build;
import android.os.SystemClock;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.vibrator.VibratorEnvelopeEffectInfo;
import android.provider.Settings;

import androidx.annotation.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * A drag felt as one smooth movement rather than as detents, from Android 16, where the phone's
 * motor can play an envelope: a vibration whose strength and sharpness glide between points.
 *
 * <p>An envelope is played whole and cannot be steered once started, so a drag is felt as a run
 * of short ones laid end to end. Each rises from where the last one was heading, holds a moment,
 * and fades out by itself, and the next frame of the drag replaces it before the fade: while the
 * finger moves the run is continuous, and when it stops the last one dies away on its own. A
 * motor takes some tens of milliseconds to change what it is doing at all, which smooths the
 * joins.
 *
 * <p>How strong it is follows how fast and how far the drag has gone. How sharp it is falls as
 * a falling Shepard tone does: three sweeps from crisp to soft across a whole drag, each fading
 * in as the one before fades out, so it reads as always falling away rather than as stopping at
 * the bottom. A motor's frequency range is narrow, so the illusion is a hint rather than a
 * tone.
 */
final class Glide {
    /** Steps closer together than this are folded into the next. */
    private static final long EVERY_MS = 30;

    /** How long each piece holds and fades, so that one frame's piece outlasts the gap to the next. */
    private static final long HOLD_MS = 50;
    private static final long FADE_MS = 90;

    /** How many falling sweeps a whole drag runs through. */
    private static final float SWEEPS = 3f;

    private static Boolean supported;
    @Nullable
    private static Vibrator motor;
    @Nullable
    private static VibratorEnvelopeEffectInfo limits;

    private static final class State {
        float fraction;
        long at;
        float sharpness = -1f;
        long playedAt;
    }

    private static final Map<Object, State> DRAGS = new WeakHashMap<>();

    private Glide() {}

    /** @return Whether this phone can play an envelope, asked once. */
    @SuppressLint("NewApi")
    static boolean can(@Nullable Context context) {
        if (supported != null) return supported;
        supported = false;
        if (Build.VERSION.SDK_INT < 36 || context == null) return false;
        try {
            Vibrator vibrator = context.getApplicationContext().getSystemService(Vibrator.class);
            if (vibrator != null && vibrator.hasVibrator()
                    && vibrator.areEnvelopeEffectsSupported()) {
                motor = vibrator;
                limits = vibrator.getEnvelopeEffectInfo();
                supported = true;
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "haptics: could not ask about envelopes: " + ex);
        }
        return supported;
    }

    /** For the log: whether envelopes are there, and their limits. */
    static String describe(Context context) {
        if (!can(context)) return "no envelopes";
        return "envelopes " + limits;
    }

    /** A drag gone this far, from 0 to 1, felt as it goes. */
    @SuppressLint({"NewApi", "MissingPermission"})
    static void drag(Context context, Object key, float fraction) {
        if (!can(context) || motor == null) return;
        long now = SystemClock.uptimeMillis();
        State state = DRAGS.get(key);
        if (fraction < 0.01f) {
            DRAGS.remove(key);
            return;
        }
        if (state == null) {
            state = new State();
            state.fraction = fraction;
            state.at = now;
            DRAGS.put(key, state);
        }
        if (now - state.playedAt < EVERY_MS) return;
        try {
            if (Settings.System.getInt(context.getContentResolver(),
                    Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) == 0) {
                return;
            }
            float took = Math.max(1, now - state.at) / 1000f;
            float speed = Math.abs(fraction - state.fraction) / took;
            state.fraction = fraction;
            state.at = now;

            // Firmer the further and the faster. An envelope's intensity is perceptual rather
            // than the motor's own strength, and on the emulator 0.2 came out as an amplitude of
            // 0.03, so this starts well above the detents it stands in for.
            float strength = Math.min(0.9f,
                    0.3f + 0.3f * fraction + Math.min(0.3f, 0.15f * speed));

            // The falling sweep: where in the current sweep the drag is, from crisp to soft,
            // with the strength dipping at each restart so the jump back up is not felt.
            float phase = (fraction * SWEEPS) % 1f;
            float sharpness = 0.85f - 0.6f * phase;
            float ahead = 0.85f - 0.6f * Math.min(1f, phase + 0.08f);
            strength *= 0.55f + 0.45f * (float) Math.sin(Math.PI * phase);

            float from = state.sharpness < 0 ? sharpness : state.sharpness;
            state.sharpness = sharpness;
            state.playedAt = now;

            long shortest = limits == null ? 1 : Math.max(1, limits.getMinControlPointDurationMillis());
            long longest = limits == null ? 1000 : limits.getMaxControlPointDurationMillis();
            VibrationEffect effect = new VibrationEffect.BasicEnvelopeBuilder()
                    .setInitialSharpness(clamp(from))
                    .addControlPoint(clamp(strength), clamp(sharpness),
                            within(EVERY_MS / 3, shortest, longest))
                    .addControlPoint(clamp(strength * 0.9f), clamp(ahead),
                            within(HOLD_MS, shortest, longest))
                    .addControlPoint(0f, clamp(ahead), within(FADE_MS, shortest, longest))
                    .build();
            motor.vibrate(effect,
                    VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH));
        } catch (Throwable ex) {
            Logger.printInfo(() -> "haptics: could not glide: " + ex);
            supported = false;
        }
    }

    /** The drag over, closed or put back: the last piece is left to fade on its own. */
    static void ended(Object key) {
        DRAGS.remove(key);
    }

    private static float clamp(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    private static long within(long wanted, long shortest, long longest) {
        return Math.max(shortest, Math.min(longest, wanted));
    }
}
