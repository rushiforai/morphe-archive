package app.mapsvoice.extension.livecard;

import android.view.Choreographer;

/**
 * Physics-based spring motion, as Material 3 Expressive's motion system uses (instead of fixed-length curves): a
 * value moves toward its target like a mass on a damped spring, one step per screen frame. A new target mid-way keeps
 * the current speed, so motion never jumps.
 * <p>
 * Written here rather than using androidx.dynamicanimation, which brings androidx.core along: Maps has its own copy
 * of that, and a second one inside Maps could clash. Main thread only.
 */
public final class Spring implements Choreographer.FrameCallback {
    public interface Update {
        void onUpdate(float value);
    }

    // Material 3 Expressive motion tokens: damping ratio, stiffness.
    /** Spatial (position, size, shape), expressive: fast / default / slow. Bouncy. */
    public static final float[] SPATIAL_FAST = {0.6f, 800f}, SPATIAL_DEFAULT = {0.8f, 380f}, SPATIAL_SLOW = {0.8f, 200f};
    /** Effects (colour, opacity): fast / default / slow. No bounce. */
    public static final float[] EFFECTS_FAST = {1f, 3800f}, EFFECTS_DEFAULT = {1f, 1600f}, EFFECTS_SLOW = {1f, 800f};

    private final Update update;
    /** Stops when this close to the target and this slow (per second), in the value's own units. */
    private final float threshold;
    private float damping, stiffness;
    private float value, velocity, target;
    /** The motion being run: displacement and speed at its start, and when it started. */
    private float startOffset, startVelocity;
    private long startNanos = -1;
    private boolean running;

    public Spring(float[] token, float threshold, Update update) {
        this.damping = token[0];
        this.stiffness = token[1];
        this.threshold = threshold;
        this.update = update;
    }

    public float value() {
        return value;
    }

    public float target() {
        return target;
    }

    /** Jumps to [v] at rest. */
    public void snapTo(float v) {
        stop();
        value = target = v;
        velocity = 0;
        update.onUpdate(v);
    }

    /** Springs from where it is now (keeping its speed) to [to]. */
    public void animateTo(float to) {
        animateTo(to, null);
    }

    /** Same, with another spring token (such as a faster one for a press). */
    public void animateTo(float to, float[] token) {
        if (token != null) {
            damping = token[0];
            stiffness = token[1];
        }
        if (!running && to == target && Math.abs(value - to) < threshold) return;
        target = to;
        startOffset = value - to;
        startVelocity = velocity;
        startNanos = -1;   // starts on the next frame
        if (!running) {
            running = true;
            Choreographer.getInstance().postFrameCallback(this);
        }
    }

    public boolean running() {
        return running;
    }

    public void stop() {
        if (running) Choreographer.getInstance().removeFrameCallback(this);
        running = false;
    }

    @Override
    public void doFrame(long frameNanos) {
        if (!running) return;
        if (startNanos < 0) startNanos = frameNanos;
        float t = (frameNanos - startNanos) / 1e9f;
        float[] xv = solve(startOffset, startVelocity, t);
        value = target + xv[0];
        velocity = xv[1];
        if (Math.abs(xv[0]) < threshold && Math.abs(xv[1]) < threshold * 10) {
            value = target;
            velocity = 0;
            running = false;
            update.onUpdate(value);
            return;
        }
        update.onUpdate(value);
        Choreographer.getInstance().postFrameCallback(this);
    }

    /** Displacement and speed [t] seconds after starting at [x0] with speed [v0] (unit mass). */
    private float[] solve(float x0, float v0, float t) {
        double w0 = Math.sqrt(stiffness);
        double z = damping;
        double x, v;
        if (z < 1) {   // underdamped: overshoots, then settles
            double wd = w0 * Math.sqrt(1 - z * z);
            double a = x0, b = (v0 + z * w0 * x0) / wd;
            double e = Math.exp(-z * w0 * t), c = Math.cos(wd * t), s = Math.sin(wd * t);
            x = e * (a * c + b * s);
            v = e * (-z * w0 * (a * c + b * s) + (-a * wd * s + b * wd * c));
        } else if (z == 1) {   // critically damped: fastest without overshoot
            double b = v0 + w0 * x0;
            double e = Math.exp(-w0 * t);
            x = (x0 + b * t) * e;
            v = e * (b - w0 * (x0 + b * t));
        } else {   // overdamped
            double r = Math.sqrt(z * z - 1);
            double r1 = -w0 * (z - r), r2 = -w0 * (z + r);
            double c1 = (v0 - r2 * x0) / (r1 - r2), c2 = x0 - c1;
            double e1 = Math.exp(r1 * t), e2 = Math.exp(r2 * t);
            x = c1 * e1 + c2 * e2;
            v = c1 * r1 * e1 + c2 * r2 * e2;
        }
        return new float[]{(float) x, (float) v};
    }
}
