package app.southstar21.extension.instagram.liquidglass;

import app.southstar21.extension.shared.liquidglass.JellyFeel;
import app.southstar21.extension.shared.liquidglass.Spring;

/**
 * The seek bar's lens in Jelly mode: longer and flatter the faster it's dragged, and joined to
 * the line it came out of while it grows or moves. Held still, it's the plain lens.
 */
final class SeekStretch {
    private final float dp;
    private final Spring stretch = new Spring(380f, JellyFeel.DAMPING, 0.001f);
    private float joined;
    private float lastX = Float.NaN;

    SeekStretch(float dp) {
        this.dp = dp;
    }

    /**
     * @param x       where the lens is, px
     * @param growing how fast it grows or shrinks, over its size in a second
     */
    void step(float dt, float x, float growing, boolean dragged) {
        float speed = Float.isNaN(lastX) || dt <= 0f || !dragged ? 0f : Math.abs(x - lastX) / dt;
        lastX = x;
        // The seek bar goes to a tap in one step: that's no drag.
        if (speed > 9000f * dp) speed = 0f;
        stretch.target = Math.min(JellyFeel.Seek.STRETCH, speed / (2600f * dp) * 0.55f);
        stretch.step(dt);
        float target = Math.max(0f, Math.min(1f, Math.abs(growing) * 0.12f + Math.abs(stretch.value) * 2.4f));
        joined += (target - joined) * (1f - (float) Math.pow(0.94, dt * 240f));
        if (target == 0f && joined < 0.02f) joined = 0f;
    }

    void stop() {
        stretch.snap(0f);
        joined = 0f;
        lastX = Float.NaN;
    }

    boolean atRest() {
        return stretch.isAtRest() && stretch.target == 0f && joined == 0f;
    }

    float stretchX() {
        return 1f + stretch.value;
    }

    float stretchY() {
        return (float) Math.pow(Math.max(0.2f, 1f + stretch.value), -0.8);
    }

    /** How much of the line is part of the lens, 0..1. */
    float joined() {
        return joined;
    }
}
