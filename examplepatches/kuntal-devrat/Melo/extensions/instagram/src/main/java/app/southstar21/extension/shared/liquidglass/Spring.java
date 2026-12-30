package app.southstar21.extension.shared.liquidglass;

/** Damped spring, integrated with small fixed sub-steps for stability. */
public final class Spring {
    public float stiffness;
    public float damping;
    public final float epsilon;
    public float value, velocity, target;

    /** Switches to another stiffness and damping ratio, keeping the current motion. */
    public void tune(float stiffness, float dampingRatio) {
        this.stiffness = stiffness;
        this.damping = 2f * dampingRatio * (float) Math.sqrt(stiffness);
    }

    public Spring(float stiffness, float dampingRatio, float epsilon) {
        this.stiffness = stiffness;
        this.epsilon = epsilon;
        this.damping = 2f * dampingRatio * (float) Math.sqrt(stiffness);
    }

    public void step(float dt) {
        float remaining = dt;
        while (remaining > 0f) {
            float h = Math.min(remaining, 1f / 240f);
            float force = -stiffness * (value - target) - damping * velocity;
            velocity += force * h;
            value += velocity * h;
            remaining -= h;
        }
        if (isAtRest()) {
            value = target;
            velocity = 0f;
        }
    }

    public void snap(float v) {
        value = target = v;
        velocity = 0f;
    }

    public void kick(float v) {
        velocity += v;
    }

    public boolean isAtRest() {
        return Math.abs(velocity) < epsilon * 10f && Math.abs(value - target) < epsilon;
    }
}
