package app.southstar21.extension.youtubemusic.liquidglass;

import static app.southstar21.extension.shared.liquidglass.Melt.LET;
import static app.southstar21.extension.shared.liquidglass.Melt.clamp;
import static app.southstar21.extension.shared.liquidglass.Melt.lerp;
import static app.southstar21.extension.shared.liquidglass.Melt.ramp;
import static app.southstar21.extension.shared.liquidglass.Melt.thin;

import app.southstar21.extension.shared.liquidglass.Goo;
import app.southstar21.extension.shared.liquidglass.JellyFeel;
import app.southstar21.extension.shared.liquidglass.Melt;
import app.southstar21.extension.shared.liquidglass.Spring;

/**
 * How the player's three buttons melt together in Jelly mode. As the player opens, previous and
 * next come out of play, and go back into it as it closes. Pressed, play has both lean in a little,
 * and one of them leans in itself: they never join. Numbers only: {@link ButtonJelly} draws the
 * result.
 */
final class ButtonMelt {
    static final int PREVIOUS = 0, PLAY = 1, NEXT = 2;
    /** How far from play's middle the others set off, dp. */
    private static final float SETS_OFF = 20f;
    /** How much of the way they've made when they let go. */
    private static final float GONE = 0.86f;

    // Given: each button's place and size at rest, px.
    final float[] restX = new float[3], restY = new float[3], size = new float[3];
    // Worked out: how far each button is from its place, px, its scale, and its icon's alpha.
    final float[] x = new float[3], y = new float[3], sx = {1f, 1f, 1f}, sy = {1f, 1f, 1f}, alpha = {1f, 1f, 1f};

    private final float dp;
    private final Melt open = new Melt(JellyFeel.Opening.JOINED);
    private float page = 1f;
    /** How much of the page's way they take to join. */
    private float over = JellyFeel.Opening.CLOSING_OVER;
    private boolean closing, waiting;

    // Pressed: how large each button is, how far a finger pulls it, px.
    private final Spring[] swell = new Spring[3], pullX = new Spring[3], pullY = new Spring[3];
    /** Per side, how far it leans in to play, dp, and how much wider it is for it, over its size. */
    private final Spring[] lean = new Spring[2], reach = new Spring[2];
    private int pressed = -1;
    /** Seconds since the last press, and how long that one holds at least. */
    private float since = 10f, holds;
    private boolean touched;

    ButtonMelt(float dp) {
        this.dp = dp;
        open.spring.snap(1f);
        for (int i = 0; i < 3; i++) {
            swell[i] = press(0.0005f);
            swell[i].snap(1f);
            pullX[i] = press(0.05f);
            pullY[i] = press(0.05f);
        }
        for (int i = 0; i < 2; i++) {
            lean[i] = press(0.02f);
            reach[i] = press(0.0005f);
        }
    }

    private static Spring press(float epsilon) {
        return new Spring(JellyFeel.Hold.STIFFNESS, JellyFeel.Hold.DAMPING, epsilon);
    }

    // region Presses

    void press(int button) {
        if (pressed >= 0) pull(0f, 0f);
        // Tap after tap it stays leaning, rather than nodding along with each.
        holds = since < JellyFeel.Hold.AGAIN ? JellyFeel.Hold.STILL : JellyFeel.Hold.LEAST;
        pressed = button;
        since = 0f;
        touched = true;
        for (int i = 0; i < 3; i++) {
            swell[i].target = i != button ? 1f : i == PLAY ? JellyFeel.Play.SWELL : JellyFeel.Skip.SWELL;
        }
        for (int i = 0; i < 2; i++) {
            boolean leans = button == PLAY || button == 2 * i;
            lean[i].target = !leans ? 0f : button == PLAY ? JellyFeel.Play.IN : JellyFeel.Skip.IN;
            reach[i].target = leans ? JellyFeel.Play.REACH : 0f;
        }
    }

    /** The finger pulls the pressed button this far, px; play takes its neighbours along a little. */
    void pull(float dx, float dy) {
        if (pressed < 0) return;
        pullX[pressed].target = dx;
        pullY[pressed].target = dy;
    }

    void release() {
        if (pressed < 0) return;
        pull(0f, 0f);
        pressed = -1;
    }

    private boolean stepPresses(float dt) {
        if (!touched) return false;
        since = Math.min(10f, since + dt);
        boolean moving = pressed < 0 && since < holds;
        if (pressed < 0 && !moving) {
            for (Spring w : swell) w.target = 1f;
            for (int i = 0; i < 2; i++) lean[i].target = reach[i].target = 0f;
        }
        for (int i = 0; i < 2; i++) {
            lean[i].step(dt);
            reach[i].step(dt);
            moving |= !lean[i].isAtRest() || !reach[i].isAtRest();
        }
        for (int i = 0; i < 3; i++) {
            swell[i].step(dt);
            pullX[i].step(dt);
            pullY[i].step(dt);
            moving |= !swell[i].isAtRest() || !pullX[i].isAtRest() || !pullY[i].isAtRest();
        }
        // Kept going a moment longer, to know a quick tap from the next one.
        moving |= pressed < 0 && since < JellyFeel.Hold.AGAIN;
        touched = moving || pressed >= 0;
        return moving;
    }

    private void endPresses() {
        pressed = -1;
        since = 10f;
        touched = false;
        for (int i = 0; i < 3; i++) {
            swell[i].snap(1f);
            pullX[i].snap(0f);
            pullY[i].snap(0f);
        }
        for (int i = 0; i < 2; i++) {
            lean[i].snap(0f);
            reach[i].snap(0f);
        }
    }

    // endregion

    /**
     * The player page is {@code progress} of the way up. Rising, the buttons part once they're in
     * view; coming down, they join as far as it has come.
     *
     * @param inView the row is on screen, all of it
     * @param finger a finger moves the page
     * @param melts  false to have them apart whatever the page does
     */
    void page(float progress, boolean inView, boolean melts, boolean finger) {
        if (!melts) {
            page = progress;
            closing = waiting = false;
            if (!resting()) open.spring.snap(1f);
            return;
        }
        if (progress < page - 0.0005f) {
            if (!closing) over = finger ? JellyFeel.Opening.CLOSING_OVER : JellyFeel.Opening.CLOSING_FAST_OVER;
            closing = true;
        }
        if (progress > page + 0.0005f) closing = false;
        page = progress;
        if (progress <= 0.02f) {
            // Out of sight: ready to open as one drop.
            closing = false;
            waiting = true;
            open.spring.snap(0f);
        } else if (progress >= 0.999f || !closing && inView) {
            closing = waiting = false;
            open.spring.target = 1f;
        }
        if (closing) open.spring.target = limit();
    }

    /** How far apart they still are for where the closing page is. */
    private float limit() {
        return clamp(1f - (1f - page) / over, 0f, 1f);
    }

    void reset() {
        endPresses();
        open.spring.snap(1f);
        page = 1f;
        closing = waiting = false;
        place();
    }

    /** Moves on. True while there's more to come. */
    boolean step(float dt) {
        if (closing) open.drag(limit(), dt, over < JellyFeel.Opening.CLOSING_OVER);
        else if (!waiting) open.step(dt);
        boolean presses = stepPresses(dt);
        place();
        return presses || moving();
    }

    private boolean moving() {
        return closing ? open.value() != open.spring.target : !open.spring.isAtRest();
    }

    /** Still one drop, waiting for the page to open far enough. */
    boolean waiting() {
        return waiting;
    }

    /** Everything is where it always is: nothing of this to draw. */
    boolean resting() {
        return !touched && !waiting && open.value() == 1f && open.spring.isAtRest();
    }

    private void place() {
        float p = Math.max(0f, open.value()), px = pullX[PLAY].value;
        for (int i = 0; i < 2; i++) {
            int b = 2 * i;
            float d = i == 0 ? -1f : 1f;
            float rest = restX[b] - restX[PLAY], from = d * Math.min(Math.abs(rest), SETS_OFF * dp);
            float out = p == 1f ? 0f : lerp(from, rest, Melt.way(p, GONE)) - rest;
            x[b] = out - d * dp * lean[i].value + px * JellyFeel.Play.ALONG + pullX[b].value;
            y[b] = pullY[b].value;
            float grown = p == 1f ? 1f : lerp(JellyFeel.Melting.STARTS_AT, 1f, clamp(p / LET, 0f, 1f));
            sx[b] = grown * (swell[b].value + reach[i].value);
            sy[b] = grown * (swell[b].value - reach[i].value * JellyFeel.Play.FLATTER / JellyFeel.Play.REACH);
            // An icon shows once its drop is clear of play's.
            alpha[b] = ramp(p, 0.5f, 0.78f);
        }
        x[PLAY] = px;
        y[PLAY] = pullY[PLAY].value;
        sx[PLAY] = sy[PLAY] = swell[PLAY].value;
    }

    /** How thick the necks are as the player opens or closes: 0 none, 1 as thick as they get. */
    float neck() {
        float p = open.value();
        return p >= 0.985f ? 0f : thin(p, 0.22f);
    }

    /** One shape while the necks hold. */
    boolean joined() {
        return neck() >= Melt.PARTED;
    }

    /** Each button's fill as drawn: coming out of play, a button starts in play's. */
    final float[] fill = new float[3];
    /**
     * Where the glass turns from one button's to the next one's, for each neck: from and to, px
     * along the row; NaN when that side has no drop of its own.
     */
    final float[] seam = new float[4];

    /**
     * Fills {@code goo} with the buttons and their necks.
     *
     * @param present which buttons are there
     * @param fills   each button's fill
     */
    void shapes(Goo goo, boolean[] present, float[] fills) {
        goo.clear();
        float p = open.value(), opened = neck();
        for (int i = 0; i < 3; i++) {
            fill[i] = i == PLAY ? fills[i] : lerp(fills[PLAY], fills[i], clamp(p / 0.5f, 0f, 1f));
        }
        for (int i = 0; i < 4; i++) seam[i] = Float.NaN;
        if (present[PLAY]) drop(goo, PLAY, 0f);
        for (int b = 0; b < 3; b += 2) {
            // Still inside play: nothing of its own to see yet.
            if (!present[b] || present[PLAY] && p <= 0.015f) continue;
            // They flow into play too, or the line halfway between them would show in the neck.
            drop(goo, b, present[PLAY] ? JellyFeel.Opening.FLOW * dp * clamp(opened / 0.25f, 0f, 1f) : 0f);
        }
        if (!present[PLAY]) return;
        for (int b = 0; b < 3; b += 2) {
            if (!present[b] || p <= 0.015f) continue;
            float middleOfPlay = restX[PLAY] + x[PLAY], half = size[PLAY] / 2f * sx[PLAY], own = size[b] / 2f * sx[b];
            float a = b == 0 ? restX[b] + x[b] + own : middleOfPlay + half;
            float c = b == 0 ? middleOfPlay - half : restX[b] + x[b] - own;
            // At least 16 dp wide, also where the drops still overlap.
            float middle = (a + c) / 2f, wide = Math.max(c - a, 16f * dp) / 2f;
            seam[b] = middle - wide;
            seam[b + 1] = middle + wide;
            Melt.neck(goo, a, c, restY[PLAY] + y[PLAY], opened, JellyFeel.Opening.NECK * dp, JellyFeel.Opening.WAIST * dp,
                    14f * dp, JellyFeel.Opening.FLOW * dp, 0.5f, false, (fill[b] + fill[PLAY]) / 2f);
        }
    }

    private void drop(Goo goo, int b, float reach) {
        goo.add(restX[b] + x[b], restY[b] + y[b], size[b] / 2f, size[b] / 2f, sx[b], sy[b], reach, fill[b]);
    }
}
