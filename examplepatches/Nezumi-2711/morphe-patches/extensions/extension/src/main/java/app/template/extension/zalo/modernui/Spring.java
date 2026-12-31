package app.template.extension.zalo.modernui;

/** A damped spring of mass 1: {@code stiffness} and {@code ratio} mean what they mean in Android's SpringForce. */
final class Spring {
    private static final float STEP_S = 0.004f;

    float value;
    float velocity;
    float target;

    void step(float seconds, float stiffness, float ratio) {
        float damping = 2f * ratio * (float) Math.sqrt(stiffness);
        for (float left = seconds; left > 0f; left -= STEP_S) {
            float dt = Math.min(left, STEP_S);
            velocity += (-stiffness * (value - target) - damping * velocity) * dt;
            value += velocity * dt;
        }
    }

    boolean atRest() {
        return Math.abs(value - target) < 0.001f && Math.abs(velocity) < 0.01f;
    }

    void settle() {
        value = target;
        velocity = 0f;
    }
}
