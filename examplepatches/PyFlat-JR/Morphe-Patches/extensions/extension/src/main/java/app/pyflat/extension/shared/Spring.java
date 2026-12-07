// Ported from Morphe's YouTube hold gesture (github.com/MorpheApp/morphe-patches), Copyright 2026 Morphe, GPLv3.
package app.pyflat.extension.shared;

final class Spring {
    private static final float MAX_STEP_SECONDS = 0.004f;
    private static final float REST_DISTANCE = 0.001f;
    private static final float REST_VELOCITY = 0.01f;

    private final float stiffness;
    private final float damping;

    private float value;
    private float velocity;
    private float target;

    Spring(float stiffness, float dampingRatio) {
        this.stiffness = stiffness;
        this.damping = 2 * dampingRatio * (float) Math.sqrt(stiffness);
    }

    float value() {
        return value;
    }

    float target() {
        return target;
    }

    void setTarget(float target) {
        this.target = target;
    }

    void snapTo(float value) {
        this.value = value;
        target = value;
        velocity = 0;
    }

    boolean advance(float seconds) {
        if (value == target && velocity == 0) return false;

        float left = Math.min(seconds, 0.1f);
        while (left > 0) {
            final float step = Math.min(left, MAX_STEP_SECONDS);
            velocity += (stiffness * (target - value) - damping * velocity) * step;
            value += velocity * step;
            left -= step;
        }
        if (Math.abs(target - value) < REST_DISTANCE && Math.abs(velocity) < REST_VELOCITY) {
            value = target;
            velocity = 0;
            return false;
        }
        return true;
    }
}
