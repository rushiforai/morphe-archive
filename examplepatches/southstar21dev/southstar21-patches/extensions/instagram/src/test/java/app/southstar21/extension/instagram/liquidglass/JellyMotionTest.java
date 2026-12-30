package app.southstar21.extension.instagram.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import app.southstar21.extension.shared.liquidglass.JellyFeel;
import app.southstar21.extension.shared.liquidglass.Spring;
import org.junit.Test;

/** Jelly mode's motions of Instagram's glass: they stay calm, never pile up and come to rest. */
public class JellyMotionTest {
    private static final float DT = 1f / 120f, DP = 3f;

    // region The bar getting smaller

    @Test
    public void theBarsHeightFollowsItsWidth() {
        BarFold fold = new BarFold();
        Spring width = new Spring(260f, 0.86f, 0.002f);
        fold.start(width, 1f, 1f);
        width.target = 1f;
        float most = 0f, least = 0f;
        for (int i = 0; i < 120; i++) {
            width.step(DT);
            fold.step(DT, width);
            if (i == 6) assertTrue(fold.height.value < width.value);
            most = Math.max(most, fold.height.value);
            least = Math.min(least, fold.height.value);
        }
        assertFalse(fold.moving());
        assertEquals(1f, fold.height.value, 0.01f);
        assertEquals(1f, width.value, 0.01f);
        // A tenth past its size at most, and a moment taller first.
        assertTrue(most < 1.12f);
        assertTrue(least < 0f && least > -0.15f);
    }

    @Test
    public void turningBackAndForthBuildsNothingUp() {
        BarFold fold = new BarFold();
        Spring width = new Spring(260f, 0.86f, 0.002f);
        float most = 0f, least = 1f;
        for (int i = 0; i < 600; i++) {
            if (i % 12 == 0) {
                float target = i / 12 % 2 == 0 ? 1f : 0f;
                fold.start(width, target, 1f);
                width.target = target;
            }
            width.step(DT);
            fold.step(DT, width);
            most = Math.max(most, fold.height.value);
            least = Math.min(least, fold.height.value);
        }
        assertTrue("" + most, most < 1.25f);
        assertTrue("" + least, least > -0.25f);
    }

    // endregion

    @Test
    public void slowFramesLeaveTheBarWhereItBelongs() {
        for (float dt : new float[]{1f / 30f, 1f / 60f, 1f / 120f}) {
            BarFold fold = new BarFold();
            Spring width = new Spring(260f, 0.86f, 0.002f);
            fold.start(width, 1f, 1f);
            width.target = 1f;
            for (float t = 0f; t < 1f; t += dt) {
                width.step(dt);
                fold.step(dt, width);
                assertTrue("" + fold.height.value, fold.height.value > -0.15f && fold.height.value < 1.12f);
            }
            assertFalse(fold.moving());
        }
    }

    // region Header buttons

    @Test
    public void aCircleGrowsInWithTheScroll() {
        ButtonGrow grow = new ButtonGrow(DP);
        grow.snap(0f);
        assertEquals(JellyFeel.Header.STARTS_AT, grow.size(), 0.001f);
        assertEquals(0f, grow.shown(), 0.001f);
        float most = 0f;
        for (int i = 0; i < 120; i++) {
            grow.step(DT, 1f, false, 0f);
            most = Math.max(most, grow.size());
        }
        assertTrue(grow.atRest());
        assertEquals(1f, grow.size(), 0.001f);
        assertTrue(most < 1.06f);
    }

    @Test
    public void aHeldCircleStaysCloseAndQuickTapsStayCalm() {
        ButtonGrow grow = new ButtonGrow(DP);
        grow.snap(1f);
        for (int i = 0; i < 120; i++) grow.step(DT, 1f, true, 4000f);
        assertTrue(grow.pull() <= JellyFeel.Header.PULL * DP + 0.1f);
        assertEquals(JellyFeel.Header.SWELL, grow.swell.value, 0.002f);
        float wide = 0f;
        for (int i = 0; i < 600; i++) {
            grow.step(DT, 1f, i % 8 < 4, 0f);
            wide = Math.max(wide, grow.stretchX());
        }
        assertTrue("" + wide, wide < 1.08f);
        for (int i = 0; i < 120; i++) grow.step(DT, 1f, false, 0f);
        assertTrue(grow.atRest());
        assertEquals(1f, grow.stretchX(), 0f);
        assertEquals(1f, grow.stretchY(), 0f);
        assertEquals(0f, grow.pull(), 0f);
    }

    @Test
    public void slowFramesLeaveTheCircleWhereItBelongs() {
        for (float dt : new float[]{1f / 30f, 1f / 60f, 1f / 120f}) {
            ButtonGrow grow = new ButtonGrow(DP);
            grow.snap(0f);
            float most = 0f, wide = 0f;
            // It turns around half-way in, grows in after all, and is tapped on the way.
            for (float t = 0f; t < 2f; t += dt) {
                grow.step(dt, t > 0.05f && t < 0.12f ? 0f : 1f, t > 0.2f && t < 0.3f, 0f);
                most = Math.max(most, grow.size());
                wide = Math.max(wide, grow.stretchX());
            }
            assertTrue("" + most, most < 1.08f);
            assertTrue("" + wide, wide < 1.08f);
            assertTrue(grow.atRest());
            assertEquals(1f, grow.size(), 0.001f);
        }
    }

    // endregion

    // region Share menu and comments

    private static final float WINDOW = 2400f, PLACE = 900f;

    /**
     * Where Instagram has the sheet {@code t} seconds after it sets off: its spring (tension 230,
     * friction 22), which it stops where it first gets to its place, still at speed.
     */
    private static float instagram(float t) {
        if (t <= 0f) return 4700f;
        double wave = 10.45 * t;
        double left = t >= 0.228 ? 0 : Math.exp(-11 * t) * (Math.cos(wave) + 11 / 10.45 * Math.sin(wave));
        return PLACE + (4700f - PLACE) * (float) Math.max(0, left);
    }

    /** Opens it at {@code hz}, a gap of {@code gap} seconds in the main thread as it first shows. */
    private static float[] open(float hz, float gap) {
        SheetRise rise = new SheetRise(DP, false);
        float dt = 1f / hz, shown = -1f, flat = 0f, most = 0f, lastSides = 0f, lastBehind = 0f;
        for (float t = 0f; t < 1.2f; ) {
            float top = instagram(t);
            rise.step(Math.min(dt, 1f / 30f), top, WINDOW);
            if (top < WINDOW && shown < 0f) {
                shown = t;
                t += gap;
            }
            if (top == PLACE) most = Math.max(most, rise.sides());
            if (rise.sides() > 0.3f || rise.behind() > 0f) flat = t;
            assertTrue(rise.behind() <= JellyFeel.Sheet.BEHIND * DP);
            assertTrue(rise.sides() <= JellyFeel.Sheet.DOME * DP);
            if (top == PLACE && rise.sides() < lastSides) {
                assertTrue("flattens in a jump", Math.abs(rise.sides() - lastSides) < 11f * dt * JellyFeel.Sheet.DOME * DP);
                assertTrue("never lands twice", rise.behind() <= lastBehind);
            }
            lastSides = rise.sides();
            lastBehind = rise.behind();
            t += dt;
        }
        assertTrue(rise.atRest());
        assertEquals(0f, rise.contentBehind(), 0f);
        return new float[]{most / DP, flat - shown - gap};
    }

    @Test
    public void theSheetIsDomedAndLandsSoftlyWhateverTheFramesDo() {
        for (float hz : new float[]{60f, 120f}) {
            for (float gap : new float[]{0f, 0.05f, 0.12f, 0.3f}) {
                float[] r = open(hz, gap);
                assertTrue(hz + " " + gap + " dome " + r[0], r[0] > JellyFeel.Sheet.DOME * 0.9f);
                assertTrue(hz + " " + gap + " for " + r[1], r[1] > 0.2f && r[1] < 0.6f);
            }
        }
    }

    @Test
    public void aSheetThatIsThereAtOnceStillLands() {
        SheetRise rise = new SheetRise(DP, false);
        rise.step(1f / 120f, 4700f, WINDOW);
        float most = 0f;
        for (int i = 0; i < 90; i++) {
            rise.step(1f / 120f, PLACE, WINDOW);
            if (i == 0) assertTrue(rise.behind() > 40f * DP);
            most = Math.max(most, rise.sides());
        }
        assertTrue(most > JellyFeel.Sheet.DOME * DP * 0.9f);
        assertTrue(rise.atRest());
    }

    @Test
    public void aSheetStandingThereDoesNothing() {
        // The GIF picker opening in the comments' place, the keyboard coming and going.
        SheetRise rise = new SheetRise(DP, false);
        for (int i = 0; i < 400; i++) {
            rise.step(1f / 120f, i < 100 ? PLACE : i < 200 ? 63f : PLACE, WINDOW);
            assertTrue(rise.atRest());
        }
    }

    @Test
    public void onItsWayOutItGetsRounder() {
        SheetRise rise = new SheetRise(DP, true);
        for (int i = 0; i < 120; i++) rise.step(1f / 120f, PLACE, WINDOW);
        assertTrue(rise.atRest());
        float last = 0f;
        for (float top = PLACE; top < 1700f; top += 60f) {
            rise.step(1f / 120f, top, WINDOW);
            assertTrue(rise.rounder() >= last);
            assertEquals(0f, rise.behind(), 0f);
            last = rise.rounder();
        }
        assertEquals(JellyFeel.Sheet.ROUNDER * DP, last, 0.5f);
        rise.step(1f / 120f, WINDOW, WINDOW);
        assertTrue(rise.atRest());
    }

    @Test
    public void aFingerMovesItWithoutADome() {
        SheetRise rise = new SheetRise(DP, true);
        for (int i = 0; i < 120; i++) rise.step(1f / 120f, PLACE, WINDOW);
        // Up and down around its place.
        for (int i = 0; i < 240; i++) {
            rise.step(1f / 120f, PLACE + 80f * (float) Math.sin(i / 20f) - 300f, WINDOW);
            assertEquals(0f, rise.sides(), 0f);
            assertEquals(0f, rise.behind(), 0f);
        }
    }

    /** The phones the edge is looked at on: how wide they are, px, and their density. */
    private static final float[][] PHONES = {{1440f, 3.75f}, {1080f, 2.625f}};

    /**
     * How far down the sheet's top edge is at each px of its left half, {@code in} px inside it.
     * The first few px are left out: the corner is upright there.
     */
    private static float[] outline(SheetRise rise, float[] phone, float in) {
        float w = phone[0];
        float[] e = new float[10], y = new float[(int) (w / 2f)];
        rise.edge(e, w, 30f * phone[1], in);
        for (int x = 4; x < y.length; x++) {
            boolean corner = x < e[6];
            float from = 0f, to = 1f;
            for (int i = 0; i < 24; i++) {
                float t = (from + to) / 2f;
                if ((corner ? cubic(e, 0, t) : quad(e[6], e[8], w - e[6], t)) < x) from = t;
                else to = t;
            }
            y[x] = corner ? cubic(e, 1, from) : quad(e[7], e[9], e[7], from);
        }
        return y;
    }

    private static float cubic(float[] e, int i, float t) {
        float u = 1f - t;
        return u * u * u * e[i] + 3f * u * u * t * e[i + 2] + 3f * u * t * t * e[i + 4] + t * t * t * e[i + 6];
    }

    private static float quad(float a, float b, float c, float t) {
        float u = 1f - t;
        return u * u * a + 2f * u * t * b + t * t * c;
    }

    /** The plain sheet's, a rounded rectangle, as the glass draws it at rest. */
    private static float[] plain(float[] phone, float in) {
        float r = 30f * phone[1] - in;
        float[] y = new float[(int) (phone[0] / 2f)];
        for (int x = 4; x < y.length; x++) {
            float away = Math.max(0f, in + r - x);
            y[x] = in + r - (float) Math.sqrt(r * r - away * away);
        }
        return y;
    }

    private static float furthest(float[] a, float[] b) {
        float most = 0f;
        for (int x = 4; x < a.length; x++) most = Math.max(most, Math.abs(a[x] - b[x]));
        return most;
    }

    private static boolean bent(SheetRise rise) {
        return rise.sides() > 0f || rise.dip() > 0f || rise.behind() > 0f;
    }

    /**
     * Follows the edge from {@code from} s on, as drawn: bent, or plain where the glass draws that.
     * No column may move by much more than in the frame before, and what's on the sheet settles
     * without a last jump.
     */
    private static void follows(SheetRise rise, float[] phone, float from, float until, Tops tops) {
        float rim = 0.4f * phone[1], window = phone[0] * 20f / 9f;
        float[] before = null, lastBent = null, lastRim = null;
        float[] moved = new float[(int) (phone[0] / 2f)];
        int content = 0;
        boolean entering = from == 0f && tops.at(0f) >= window;
        for (float t = from; t < until; t += DT) {
            float top = tops.at(t);
            float behind = rise.behind();
            rise.step(DT, top, window);
            boolean comes = top >= window - 1f || entering && rise.behind() >= behind;
            if (top < window && !comes) entering = false;
            // Off the screen it's reset at once.
            if (top >= window - 1f) lastBent = null;
            if (bent(rise)) {
                lastBent = outline(rise, phone, 0f);
                lastRim = outline(rise, phone, rim);
            } else if (lastBent != null) {
                assertTrue("at " + t + " edge " + furthest(lastBent, plain(phone, 0f)), furthest(lastBent, plain(phone, 0f)) < 0.25f);
                assertTrue("rim " + furthest(lastRim, plain(phone, rim)), furthest(lastRim, plain(phone, rim)) < 0.25f);
                assertTrue("content " + content, content <= 1);
                lastBent = null;
            }
            content = Math.round(rise.contentBehind());
            float[] now = bent(rise) ? outline(rise, phone, 0f) : plain(phone, 0f);
            for (int x = 4; x < now.length; x++) {
                now[x] += top;
                if (before == null) continue;
                float move = now[x] - before[x];
                float limit = Math.abs(moved[x]) + 0.9f * phone[1];
                // Coming into view, it's still speeding up.
                assertTrue("at " + t + " column " + x + " moves " + move + " after " + moved[x],
                        comes || Math.abs(move) <= limit);
                moved[x] = move;
            }
            if (before == null) java.util.Arrays.fill(moved, 1000f);
            before = now;
        }
        assertTrue(rise.atRest());
        assertEquals(null, lastBent);
    }

    private interface Tops {
        float at(float t);
    }

    @Test
    public void theEdgeTurnsIntoThePlainOneWithoutAJump() {
        for (float[] phone : PHONES) {
            assertTrue(furthest(outline(new SheetRise(phone[1], false), phone, 0f), plain(phone, 0f)) < 0.15f);
            float scale = phone[0] / 1080f;
            SheetRise rise = new SheetRise(phone[1], false);
            follows(rise, phone, 0f, 1.5f, t -> instagram(t) * scale);
            // A finger takes it down and lets go, and it springs back up.
            float place = PLACE * scale;
            follows(rise, phone, 0f, 2f, t -> place + 700f * scale
                    * (float) (1 - Math.cos(Math.PI * Math.min(2f, t < 0.6f ? t / 0.6f : 1f + (t - 0.6f) / 0.5f))) / 2f);
            // Closed, it goes off the screen.
            follows(rise, phone, 0f, 1f, t -> place + 6000f * scale * t * t);
        }
    }

    @Test
    public void anotherPageInTheSheetGoesOnWithIt() {
        float[] phone = PHONES[0];
        float scale = phone[0] / 1080f;
        for (int page = 0; page < 80; page++) {
            SheetRise rise = new SheetRise(phone[1], false), whole = new SheetRise(phone[1], false);
            for (int i = 0; i < 120; i++) {
                // The page is replaced: the next one starts within the same frame.
                if (i == page) rise = SheetRise.goingOn(rise, 0);
                rise.step(DT, instagram(i * DT) * scale, 3200f);
                whole.step(DT, instagram(i * DT) * scale, 3200f);
                assertEquals(whole.contentBehind(), rise.contentBehind(), 0f);
                assertEquals(whole.sides(), rise.sides(), 0f);
            }
        }
        // Seen without it for a while: it doesn't come back.
        assertEquals(null, SheetRise.goingOn(new SheetRise(DP, false), 200));
    }

    // endregion

    // region Seek bar

    @Test
    public void theLensIsPlainWhileHeldStill() {
        SeekStretch stretch = new SeekStretch(DP);
        float x = 0f, longest = 1f;
        for (int i = 0; i < 60; i++) {
            stretch.step(DT, x += 20f * DP, 0f, true);
            longest = Math.max(longest, stretch.stretchX());
        }
        assertTrue(longest > 1.1f && longest < 1f + JellyFeel.Seek.STRETCH * 1.15f);
        assertTrue(stretch.joined() > 0.2f);
        for (int i = 0; i < 240; i++) stretch.step(DT, x, 0f, true);
        assertTrue(stretch.atRest());
        assertEquals(1f, stretch.stretchX(), 0f);
        assertEquals(0f, stretch.joined(), 0f);
    }

    @Test
    public void slowFramesStretchTheLensNoFurther() {
        for (float dt : new float[]{1f / 30f, 1f / 60f, 1f / 120f}) {
            SeekStretch stretch = new SeekStretch(DP);
            float x = 0f;
            for (float t = 0f; t < 1.5f; t += dt) {
                boolean moves = t < 0.4f;
                if (moves) x += 2400f * DP * dt;
                stretch.step(dt, x, 0f, true);
                assertTrue("" + stretch.stretchX(), stretch.stretchX() < 1f + JellyFeel.Seek.STRETCH * 1.2f
                        && stretch.stretchX() > 0.9f);
            }
            assertTrue(stretch.atRest());
        }
    }

    // endregion
}
