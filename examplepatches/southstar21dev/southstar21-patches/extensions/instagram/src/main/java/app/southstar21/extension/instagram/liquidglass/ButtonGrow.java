package app.southstar21.extension.instagram.liquidglass;

import app.southstar21.extension.shared.liquidglass.JellyFeel;
import app.southstar21.extension.shared.liquidglass.Spring;

/**
 * A header button's circle in Jelly mode: it grows out from behind its icon with the scroll,
 * swells while held, leans a little after the finger and widens for a moment when let go.
 */
final class ButtonGrow {
    private final float dp;
    /** How far it has grown in, 0..1. */
    private final Spring grown = new Spring(400f, JellyFeel.LETTING_GO, 0.004f);
    final Spring swell = new Spring(460f, JellyFeel.DAMPING, 0.0005f);
    private final Spring pull;
    private final Spring wide = new Spring(420f, JellyFeel.DAMPING, 0.001f);
    private boolean held;

    ButtonGrow(float dp) {
        this.dp = dp;
        pull = new Spring(380f, JellyFeel.DAMPING, 0.02f * dp);
        swell.snap(1f);
    }

    /** As grown as {@code reveal}, at once, with nothing moving. */
    void snap(float reveal) {
        grown.snap(reveal);
        swell.snap(1f);
        pull.snap(0f);
        wide.snap(0f);
        held = false;
    }

    /**
     * @param reveal how far the page has scrolled the circle in, 0..1
     * @param finger how far the finger went sideways since it came down, px
     */
    void step(float dt, float reveal, boolean down, float finger) {
        grown.target = reveal;
        swell.target = down ? JellyFeel.Header.SWELL : 1f;
        float most = JellyFeel.Header.PULL * dp;
        pull.target = down ? most * (float) Math.tanh(finger * 0.5f / most) : 0f;
        // Set, not added: quick taps don't widen it further.
        if (held && !down) wide.velocity = JellyFeel.Header.KICK;
        held = down;
        grown.step(dt);
        swell.step(dt);
        pull.step(dt);
        wide.step(dt);
    }

    boolean atRest() {
        return grown.isAtRest() && swell.isAtRest() && pull.isAtRest() && wide.isAtRest();
    }

    /** The circle's size, over its own. */
    float size() {
        float s = JellyFeel.Header.STARTS_AT;
        return s + (1f - s) * Math.max(0f, grown.value);
    }

    /** How much of it shows, 0..1: all of it well before it's full size. */
    float shown() {
        return Math.max(0f, Math.min(1f, grown.value * 2.2f));
    }

    /** How far it leans, px. */
    float pull() {
        return pull.value;
    }

    /** What the circle is stretched by along the header. */
    float stretchX() {
        return (1f + wide.value) * (1f + along());
    }

    float stretchY() {
        return (float) Math.pow(Math.max(0.2f, 1f + wide.value), -0.8) * (1f - 0.5f * along());
    }

    private float along() {
        return Math.min(JellyFeel.Header.STRETCH, Math.abs(pull.value) / (22f * dp) * 0.4f);
    }
}
