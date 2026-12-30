package app.southstar21.extension.youtubemusic.liquidglass;

import static app.southstar21.extension.shared.liquidglass.Melt.clamp;

import app.southstar21.extension.shared.liquidglass.Goo;
import app.southstar21.extension.shared.liquidglass.JellyFeel;
import app.southstar21.extension.shared.liquidglass.Spring;

/**
 * How the song bar's glass gives under a finger, in Jelly mode: swiped, the end ahead of the
 * finger reaches out a little and the other is pulled in; around a pressed button it swells.
 * Numbers only: {@link SongJelly} draws the result.
 */
final class SongMelt {
    /** The swipe that pulls all the way, dp. */
    private static final float WHOLE = 60f;

    private final float dp;
    /** How far the ends are from their places, px. */
    private final Spring left, right;
    /** What the bar loses in height, over its height. */
    private final Spring squash = new Spring(440f, JellyFeel.DAMPING, 0.0008f);
    /** How much the glass swells around the button pressed last, 0..1. */
    private final Spring bulge = new Spring(520f, JellyFeel.DAMPING, 0.004f);
    /** The pressed button's middle, px from the bar's middle. */
    private float at;
    /** How far the swipe pulls, 0..1. */
    private float pulls;

    SongMelt(float dp) {
        this.dp = dp;
        left = new Spring(460f, JellyFeel.DAMPING, 0.05f * dp);
        right = new Spring(460f, JellyFeel.DAMPING, 0.05f * dp);
    }

    /** The finger has gone {@code dx} px sideways. */
    void swipe(float dx) {
        pulls = Math.min(1f, Math.abs(dx) / (WHOLE * dp));
        float out = JellyFeel.Song.OUT * dp * pulls, in = JellyFeel.Song.IN * dp * pulls;
        left.target = dx < 0f ? -out : in;
        right.target = dx < 0f ? -in : out;
    }

    /** The swipe is over: the ends go back, the bar a little thinner for a moment. */
    void letGo() {
        left.target = right.target = 0f;
        squash.velocity = JellyFeel.Song.KICK * pulls;
        pulls = 0f;
    }

    /** A button {@code x} px from the bar's middle is pressed. */
    void press(float x) {
        // Not across from one button to another: the glass swells where it's pressed.
        if (x != at) bulge.snap(0f);
        at = x;
        bulge.target = 1f;
    }

    void release() {
        bulge.target = 0f;
    }

    void reset() {
        left.snap(0f);
        right.snap(0f);
        squash.snap(0f);
        bulge.snap(0f);
        pulls = 0f;
    }

    /** Moves on. True while there's more to come. */
    boolean step(float dt) {
        left.step(dt);
        right.step(dt);
        squash.step(dt);
        bulge.step(dt);
        return !left.isAtRest() || !right.isAtRest() || !squash.isAtRest() || !bulge.isAtRest();
    }

    /** Nothing pulled, nothing pressed, nothing moving: the bar as it always is. */
    boolean resting() {
        return left.isAtRest() && right.isAtRest() && squash.isAtRest() && bulge.isAtRest()
                && left.target == 0f && right.target == 0f && bulge.target == 0f;
    }

    float height(float usual) {
        return usual * (1f - clamp(squash.value, -0.06f, 0.06f))
                - Math.min(JellyFeel.Song.FLATTER * dp, Math.abs(right.value - left.value) * 0.25f);
    }

    /** Fills {@code goo} with the bar, {@code l} to {@code r} and {@code h} high around {@code cy} at rest, its ends squared off by {@code flat}. */
    void shapes(Goo goo, float l, float r, float cy, float h, float flat) {
        goo.clear();
        float most = JellyFeel.Song.OUT * dp;
        float a = l + Math.max(-most, left.value), b = r + Math.min(most, right.value), high = height(h);
        goo.add((a + b) / 2f, cy, (b - a) / 2f, high / 2f, 0f, 0f);
        goo.squared(flat);
        float g = bulge.value;
        if (g < 0.02f) return;
        // From the bar's own height, so it grows out of the glass rather than pops up on it.
        float size = high + (JellyFeel.Song.BULGE * dp - 2f * dp) * g;
        goo.add((l + r) / 2f + at, cy, size / 2f, size / 2f, JellyFeel.Song.FLOW * dp * clamp(g, 0f, 1f), 0f);
    }
}
