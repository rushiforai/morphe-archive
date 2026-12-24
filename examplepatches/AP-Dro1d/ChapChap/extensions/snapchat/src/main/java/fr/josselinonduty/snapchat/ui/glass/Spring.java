package fr.josselinonduty.snapchat.ui.glass;

/** Simple spring integrator ported from hxreborn/morphe-patches (GPL-3.0). */
public final class Spring {
    private static final float STEP_S = 0.004f;
    private static final float LONGEST_FRAME_S = 0.064f;

    private final float dampingRatio;
    private final float naturalFrequency;
    private final float restDistance;
    private float value;
    private float velocity;
    private float target;

    public Spring(float dampingRatio, float stiffness, float restDistance) {
        this.dampingRatio = dampingRatio;
        this.naturalFrequency = (float) Math.sqrt(stiffness);
        this.restDistance = restDistance;
    }

    public float value() {
        return value;
    }

    public float velocity() {
        return velocity;
    }

    public boolean isAtRest() {
        return value == target && velocity == 0f;
    }

    public void setTarget(float target) {
        this.target = target;
    }

    public void jumpTo(float value) {
        this.value = value;
        this.target = value;
        this.velocity = 0f;
    }

    public void advance(float seconds) {
        float remaining = Math.min(seconds, LONGEST_FRAME_S);
        while (remaining > 0f) {
            float step = Math.min(remaining, STEP_S);
            float acceleration = naturalFrequency * naturalFrequency * (target - value)
                    - 2f * dampingRatio * naturalFrequency * velocity;
            velocity += acceleration * step;
            value += velocity * step;
            remaining -= step;
        }
        if (Math.abs(target - value) + Math.abs(velocity) / naturalFrequency < restDistance) {
            jumpTo(target);
        }
    }
}
