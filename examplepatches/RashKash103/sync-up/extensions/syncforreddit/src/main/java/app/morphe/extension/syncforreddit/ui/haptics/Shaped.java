package app.morphe.extension.syncforreddit.ui.haptics;

import android.annotation.SuppressLint;
import android.content.Context;
import android.media.AudioAttributes;
import android.os.Build;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;

/**
 * The shaped taps, composed out of Android's haptic primitives (Android 11 and later).
 *
 * <p>A primitive is a short effect the phone's maker has tuned for its own motor: a click, a
 * tick, a rise in strength, a fall. Put together they can follow a motion, which a single tap
 * cannot: a fold falls and lands, an unfold rises and catches. Google's guidance is to use them
 * only where the phone says it can play every one of them, since a composition with one missing
 * plays nothing at all, and otherwise to fall back to the plain tap, which is what happens here.
 *
 * <p>A composition is played on the vibrator rather than through a view, so the reader's Touch
 * feedback setting is asked here, as Google says such code must; from Android 13 it is also
 * played as touch feedback, so it follows the touch strength the reader chose.
 */
final class Shaped {
    private Shaped() {}

    @Nullable
    private static Vibrator vibrator;

    /**
     * **Nothing here asks the vibrator anything on the drawing thread.** Each call to it is a
     * round trip to another process, and the tick past each post is asked for from inside a
     * frame: on a phone that held the frame up, and a slow drag across a row's edge, asking again
     * and again, left a thread stalling and repainting in pieces (issue #87). What Android says
     * is kept — whether Touch feedback is on, re-read twice a second; whether the phone has a
     * motor and each primitive, once — and every effect is played from a thread of its own.
     */
    @Nullable
    private static android.os.Handler motorThread;
    private static boolean touchOn = true;
    private static long touchReadAt = Long.MIN_VALUE;
    @Nullable
    private static Boolean hasMotor;
    private static final java.util.Map<String, Boolean> PLAYABLE = new java.util.HashMap<>();

    /** Whether Android's Touch feedback is on, read again at most twice a second. */
    static boolean touchFeedbackOn(Context context) {
        long now = android.os.SystemClock.uptimeMillis();
        if (now - touchReadAt > 500) {
            touchReadAt = now;
            touchOn = Settings.System.getInt(context.getContentResolver(),
                    Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) != 0;
        }
        return touchOn;
    }

    @Nullable
    private static Vibrator motor(Context context) {
        if (vibrator == null) {
            vibrator = context.getApplicationContext().getSystemService(Vibrator.class);
        }
        if (vibrator == null) return null;
        if (hasMotor == null) hasMotor = vibrator.hasVibrator();
        return hasMotor ? vibrator : null;
    }

    /** Whether the phone can play every one of these, asked of Android once per set. */
    @SuppressLint({"NewApi", "WrongConstant"})
    static boolean playable(Vibrator motor, int... primitives) {
        String key = java.util.Arrays.toString(primitives);
        Boolean known = PLAYABLE.get(key);
        if (known == null) {
            known = motor.areAllPrimitivesSupported(primitives);
            PLAYABLE.put(key, known);
        }
        return known;
    }

    /** Plays an effect from the haptics thread, as touch feedback. */
    @SuppressLint({"NewApi", "MissingPermission"})
    static void send(Vibrator motor, VibrationEffect effect) {
        if (motorThread == null) {
            android.os.HandlerThread thread = new android.os.HandlerThread("sync-up-haptics");
            thread.start();
            motorThread = new android.os.Handler(thread.getLooper());
        }
        motorThread.post(() -> {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    motor.vibrate(effect,
                            VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH));
                } else {
                    motor.vibrate(effect, new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build());
                }
            } catch (Throwable ex) {
                Logger.printInfo(() -> "haptics: could not play: " + ex);
            }
        });
    }

    /**
     * @return Whether it was played; where not, the caller taps instead.
     *
     * <p>Sync's manifest asks for {@code VIBRATE} itself, for its own buzz, which lint cannot see
     * from here; and the primitives are only ever the constants in {@link #stepsFor}, carried in
     * an array, which lint cannot follow.
     */
    @SuppressLint({"NewApi", "MissingPermission", "WrongConstant"})
    static boolean play(Context context, int kind) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R || context == null) return false;
        try {
            if (!touchFeedbackOn(context)) {
                // Off is off: nothing, rather than the plain tap, which would also be nothing.
                return true;
            }
            Vibrator motor = motor(context);
            if (motor == null) return false;

            int[][] steps = firstPlayable(motor, kind);
            if (steps == null) return false;

            VibrationEffect.Composition composition = VibrationEffect.startComposition();
            for (int[] step : steps) {
                composition.addPrimitive(step[0], step[1] / 100f, step[2]);
            }
            send(motor, composition.compose());
            return true;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "haptics: could not play a shaped tap: " + ex);
            return false;
        }
    }


    /**
     * The first of a kind's recipes the phone can play whole. A composition with one primitive
     * the phone lacks plays nothing, so each recipe is asked about as a whole.
     */
    @Nullable
    @SuppressLint({"NewApi", "WrongConstant"})
    private static int[][] firstPlayable(Vibrator motor, int kind) {
        int[][][] recipes = recipesFor(kind);
        if (recipes == null) return null;
        for (int[][] steps : recipes) {
            int[] primitives = new int[steps.length];
            for (int i = 0; i < steps.length; i++) primitives[i] = steps[i][0];
            if (playable(motor, primitives)) return steps;
        }
        return null;
    }

    /** For the log: which primitives this phone can play, by name. */
    @SuppressLint({"NewApi", "WrongConstant"})
    static String supported(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return "none (before Android 11)";
        Vibrator motor = context.getSystemService(Vibrator.class);
        if (motor == null || !motor.hasVibrator()) return "no vibrator";
        String[] names = {"CLICK", "TICK", "LOW_TICK", "THUD", "SPIN", "QUICK_RISE", "SLOW_RISE",
                "QUICK_FALL"};
        int[] ids = {CLICK, TICK, LOW_TICK, THUD, SPIN, QUICK_RISE, SLOW_RISE, QUICK_FALL};
        StringBuilder said = new StringBuilder();
        for (int i = 0; i < ids.length; i++) {
            if (motor.areAllPrimitivesSupported(ids[i])) {
                if (said.length() > 0) said.append(", ");
                said.append(names[i]);
            }
        }
        return said.length() == 0 ? "none" : said.toString();
    }

    private static final int CLICK = VibrationEffect.Composition.PRIMITIVE_CLICK;
    private static final int TICK = VibrationEffect.Composition.PRIMITIVE_TICK;
    private static final int LOW_TICK = VibrationEffect.Composition.PRIMITIVE_LOW_TICK;
    private static final int THUD = VibrationEffect.Composition.PRIMITIVE_THUD;
    private static final int SPIN = VibrationEffect.Composition.PRIMITIVE_SPIN;
    private static final int QUICK_RISE = VibrationEffect.Composition.PRIMITIVE_QUICK_RISE;
    private static final int SLOW_RISE = VibrationEffect.Composition.PRIMITIVE_SLOW_RISE;
    private static final int QUICK_FALL = VibrationEffect.Composition.PRIMITIVE_QUICK_FALL;

    /** What {@link Motion} plays its detents with. */
    static final int TICK_ID = TICK;
    static final int LOW_TICK_ID = LOW_TICK;
    static final int CLICK_ID = CLICK;
    static final int THUD_ID = THUD;

    /**
     * One primitive on its own, for a detent along a movement. Not filtered for repeats the way
     * the taps are, since a run of them is the point.
     *
     * @return Whether it was played; where not, the caller ticks the plain way.
     */
    @SuppressLint({"NewApi", "MissingPermission", "WrongConstant"})
    static boolean single(Context context, int primitive, float scale) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R || context == null) return false;
        try {
            if (!touchFeedbackOn(context)) {
                return true;
            }
            Vibrator motor = motor(context);
            if (motor == null || !playable(motor, primitive)) {
                return false;
            }
            send(motor, VibrationEffect.startComposition()
                    .addPrimitive(primitive, Math.max(0f, Math.min(1f, scale)))
                    .compose());
            return true;
        } catch (Throwable ex) {
            return false;
        }
    }

    private static int[][][] either(int[][]... recipes) {
        return recipes;
    }

    /**
     * Each kind as primitives: which one, how strong in hundredths, and the pause before it in
     * milliseconds, as one or more recipes in order of preference.
     *
     * <p>One language runs through all of them: up is a rise and down is a fall, so turning
     * something on, voting it up, and opening it all lift, while their opposites drop and land.
     * Where a phone has the rising and falling primitives the shape is drawn with them; where it
     * has only clicks and ticks, which nearly every phone does, the same shape is drawn as a run
     * of taps growing or fading in strength, so it still reads as a motion rather than a tap.
     */
    @Nullable
    static int[][][] recipesFor(int kind) {
        switch (kind) {
            case Haptics.TICK:
                return either(new int[][]{{TICK, 55, 0}}, new int[][]{{CLICK, 30, 0}});
            case Haptics.TICK_UP:
                // A step back or up: a light tap then a firmer one, as if lifted.
                return either(new int[][]{{TICK, 45, 0}, {CLICK, 60, 45}});
            case Haptics.TICK_DOWN:
                // A step on or down: the same two, firmer first, as if set down.
                return either(new int[][]{{CLICK, 60, 0}, {TICK, 45, 45}});
            case Haptics.TOGGLE_ON:
                return either(
                        new int[][]{{QUICK_RISE, 35, 0}, {CLICK, 75, 0}},
                        new int[][]{{TICK, 40, 0}, {CLICK, 80, 30}});
            case Haptics.TOGGLE_OFF:
                return either(
                        new int[][]{{QUICK_FALL, 35, 0}, {LOW_TICK, 70, 0}},
                        new int[][]{{CLICK, 70, 0}, {TICK, 35, 30}});
            case Haptics.CONFIRM:
                // A light double tap, the second firmer: done.
                return either(new int[][]{{TICK, 55, 0}, {CLICK, 80, 60}});
            case Haptics.REJECT:
                // Two knocks, the only heavy one there is.
                return either(
                        new int[][]{{THUD, 80, 0}, {THUD, 60, 80}},
                        new int[][]{{CLICK, 100, 0}, {CLICK, 80, 90}});
            case Haptics.THRESHOLD_ON:
                // Tension, then the snap of something ready to go.
                return either(
                        new int[][]{{QUICK_RISE, 40, 0}, {CLICK, 85, 0}},
                        new int[][]{{TICK, 30, 0}, {TICK, 50, 25}, {CLICK, 90, 25}});
            case Haptics.THRESHOLD_OFF:
                return either(
                        new int[][]{{QUICK_FALL, 35, 0}},
                        new int[][]{{TICK, 45, 0}, {TICK, 25, 30}});
            case Haptics.LONG_PRESS:
                return either(new int[][]{{THUD, 60, 0}}, new int[][]{{CLICK, 90, 0}});
            case Haptics.DRAG_START:
                // Lifted off the page.
                return either(
                        new int[][]{{QUICK_RISE, 50, 0}, {TICK, 60, 0}},
                        new int[][]{{TICK, 35, 0}, {CLICK, 70, 35}});
            case Haptics.SETTLED:
                // Set down.
                return either(
                        new int[][]{{LOW_TICK, 80, 0}},
                        new int[][]{{CLICK, 50, 0}});
            case Haptics.OPENING:
                // A zip drawn open: a run of taps that grows, then catches.
                return either(
                        new int[][]{{LOW_TICK, 40, 0}, {QUICK_RISE, 60, 20}, {CLICK, 85, 0},
                                {TICK, 35, 70}},
                        new int[][]{{TICK, 30, 0}, {TICK, 45, 35}, {TICK, 65, 35},
                                {CLICK, 90, 35}});
            case Haptics.CLOSING:
                // The zip drawn shut: a firm start that runs down and lands.
                return either(
                        new int[][]{{CLICK, 85, 0}, {QUICK_FALL, 70, 20}, {LOW_TICK, 90, 0},
                                {TICK, 30, 70}},
                        new int[][]{{CLICK, 90, 0}, {TICK, 65, 35}, {TICK, 45, 35},
                                {TICK, 30, 35}});
            case Haptics.RISE:
                return either(
                        new int[][]{{QUICK_RISE, 40, 0}, {CLICK, 65, 0}},
                        new int[][]{{TICK, 40, 0}, {CLICK, 75, 35}});
            case Haptics.FALL:
                return either(
                        new int[][]{{QUICK_FALL, 45, 0}, {LOW_TICK, 75, 0}},
                        new int[][]{{CLICK, 75, 0}, {TICK, 40, 35}});
            case Haptics.SENT:
                // Lifted away, then landed.
                return either(
                        new int[][]{{QUICK_RISE, 40, 0}, {CLICK, 95, 30}},
                        new int[][]{{TICK, 35, 0}, {TICK, 55, 30}, {CLICK, 100, 60}});
            case Haptics.SPIN:
                return either(
                        new int[][]{{SPIN, 45, 0}},
                        new int[][]{{TICK, 50, 0}, {TICK, 50, 50}, {TICK, 50, 50}});
            case Haptics.POST_OPENED:
                // A page lifted into view.
                return either(
                        new int[][]{{QUICK_RISE, 35, 0}, {TICK, 65, 10}},
                        new int[][]{{TICK, 35, 0}, {CLICK, 60, 35}});
            case Haptics.MEDIA_OPENED:
                // A single pop, kept short so the viewer is never waited on.
                return either(new int[][]{{CLICK, 65, 0}});
            case Haptics.PAUSED:
                // Stopped: one soft, low thud.
                return either(new int[][]{{THUD, 50, 0}}, new int[][]{{CLICK, 60, 0}});
            case Haptics.RESUMED:
                // Set going again.
                return either(
                        new int[][]{{QUICK_RISE, 40, 0}, {TICK, 60, 0}},
                        new int[][]{{TICK, 40, 0}, {CLICK, 65, 30}});
            case Haptics.SNAPPED:
                // A stretched band let go: a sharp snap.
                return either(
                        new int[][]{{CLICK, 90, 0}, {LOW_TICK, 40, 30}},
                        new int[][]{{CLICK, 90, 0}});
            case Haptics.SLACK:
                // The same band let back: the tension going out of it.
                return either(
                        new int[][]{{QUICK_FALL, 30, 0}},
                        new int[][]{{TICK, 25, 0}});
            case Haptics.SHEET_UP:
                // A sheet sliding up: a low start, a rise, and a catch as it comes to rest. The
                // low tick and the click are what a Fold makes felt; a tick alone was not.
                return either(
                        new int[][]{{LOW_TICK, 55, 0}, {QUICK_RISE, 50, 15}, {CLICK, 70, 0}},
                        new int[][]{{LOW_TICK, 55, 0}, {CLICK, 70, 45}},
                        new int[][]{{TICK, 45, 0}, {CLICK, 70, 40}});
            default:
                return null;
        }
    }
}
