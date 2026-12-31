package dev.materialtidal.extension.tidal.player;

import android.animation.ValueAnimator;
import android.view.animation.LinearInterpolator;

/**
 * Analytic damped-spring animator that preserves the user's release velocity for smooth sheet and
 * gesture settling. Ported from memehammad/CiderTidal (GPL-3.0).
 */
public final class MotionSpring {

    public interface Step {
        void set(float value);
    }

    private static final float RATE = 20f;

    private MotionSpring() {
    }

    /**
     * Creates a spring animator from {@code from} to {@code to} carrying {@code speed} (units/sec).
     * Damping typically ranges from {@code 0.7f} (slight overshoot) to {@code 1.0f} (critical).
     * Returned animator is not started yet.
     */
    public static ValueAnimator create(float from, float to, float speed, float damping, Step step) {
        final float x0 = from - to;
        final float decay = damping * RATE;
        final float swing = RATE * (float) Math.sqrt(Math.max(0f, 1f - damping * damping));
        final float reach = Math.abs(x0) + Math.abs(speed) / RATE;
        final float seconds = Math.max(0.12f, Math.min(0.65f,
                (float) Math.log(Math.max(2f, reach / 0.5f)) / decay));

        ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(Math.round(seconds * 1000f));
        anim.setInterpolator(new LinearInterpolator());
        anim.addUpdateListener(v -> {
            float f = v.getAnimatedFraction();
            if (f >= 1f) {
                step.set(to);
                return;
            }
            float t = f * seconds;
            float fall = (float) Math.exp(-decay * t);
            float b = speed + decay * x0;
            float x = swing < 0.5f
                    ? (x0 + b * t) * fall
                    : (x0 * (float) Math.cos(swing * t) + b / swing * (float) Math.sin(swing * t)) * fall;
            step.set(to + x);
        });
        return anim;
    }
}
