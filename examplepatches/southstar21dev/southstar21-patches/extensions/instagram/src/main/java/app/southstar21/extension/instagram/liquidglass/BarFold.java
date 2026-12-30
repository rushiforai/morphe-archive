package app.southstar21.extension.instagram.liquidglass;

import app.southstar21.extension.shared.liquidglass.JellyFeel;
import app.southstar21.extension.shared.liquidglass.Spring;

/**
 * Jelly mode's way of making the bar smaller while a page scrolls, and full size again: the width
 * goes first (on the bar's own spring), the height a moment later on a softer one. Both end where
 * the plain motion does, 0 for full size and 1 for small.
 */
final class BarFold {
    final Spring height = new Spring(JellyFeel.Fold.HEIGHT_STIFFNESS, JellyFeel.DAMPING, 0.002f);
    private float target, wait, pace = 1f;
    private boolean on;

    /**
     * @param width the bar's own spring, whose target the caller sets
     * @param pace  how much stiffer than usual the bar's springs are
     */
    void start(Spring width, float target, float pace) {
        if (!on) {
            height.snap(width.value);
            height.velocity = width.velocity;
        }
        on = true;
        this.pace = pace;
        this.target = target;
        wait = JellyFeel.Fold.LATER;
        width.tune(JellyFeel.Fold.WIDTH_STIFFNESS * pace, JellyFeel.LETTING_GO);
        height.tune(JellyFeel.Fold.HEIGHT_STIFFNESS * pace, JellyFeel.DAMPING);
        // Set, not added: turning back and forth builds nothing up.
        height.velocity = target > 0.5f ? -JellyFeel.Fold.SHRINK_KICK : JellyFeel.Fold.GROW_KICK;
    }

    /** Mid-way, it goes to {@code target} instead; at rest nothing starts. */
    void turn(Spring width, float target) {
        if (on) start(width, target, pace);
    }

    /** After the width's own step. */
    void step(float dt, Spring width) {
        if (!on) return;
        wait -= dt;
        if (wait <= 0f) height.target = target;
        height.step(dt);
        if (wait <= 0f && height.isAtRest() && width.isAtRest()) stop(width);
    }

    /** Height and width as one again, on the plain spring. */
    void stop(Spring width) {
        if (!on) return;
        on = false;
        width.tune(260f * pace, 0.86f);
    }

    boolean moving() {
        return on;
    }
}
