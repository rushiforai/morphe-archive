package app.ayham.extension.music.automix;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** The drawing editor's rules (editor.md §10 rule 6, automix-overview.js), apart from the screen. */
public class DrawEditTest {
    private static double[][] pts(double... xv) {
        double[][] r = new double[xv.length / 2][];
        for (int i = 0; i < r.length; i++) r[i] = new double[]{xv[2 * i], xv[2 * i + 1]};
        return r;
    }

    private static void same(double[][] want, double[][] got) {
        assertEquals(want.length, got.length);
        for (int i = 0; i < want.length; i++) assertArrayEquals("point " + i, want[i], got[i], 1e-9);
    }

    @Test
    public void xSnapsToAQuarterBeatOrTenMs() {
        assertEquals(2.25, DrawEdit.snap(2.2, "beat", false), 0);
        assertEquals(2.5, DrawEdit.snap(2.4, "beat", false), 0);
        assertEquals(1.23, DrawEdit.snap(1.234, "sec", false), 0);
        assertEquals(2.2, DrawEdit.snap(2.2, "beat", true), 0);
        assertEquals(0, DrawEdit.snap(-1, "beat", false), 0);
    }

    @Test
    public void heightsAndValuesAsThePc() {
        // the bass on Spotify's knob (editor.md §3 "The bass band"): flat in the middle, out at the bottom, +6.02 dB at the top
        assertEquals(0.5, DrawEdit.norm("bassDb", 0), 1e-9);
        assertEquals(0, DrawEdit.norm("bassDb", -54), 1e-9);
        assertEquals(1, DrawEdit.norm("bassDb", MixOverride.BASS_BOOST_DB), 1e-9);
        assertEquals(-9.031, DrawEdit.value("bassDb", 0.25), 1e-9);
        assertEquals(6.021, DrawEdit.value("bassDb", 1), 1e-9);
        assertEquals(-54, DrawEdit.value("bassDb", 0), 1e-9);
        assertEquals(1, DrawEdit.norm("midDb", 0), 1e-9);
        assertEquals(0, DrawEdit.norm("highDb", -18), 1e-9);
        assertEquals(-9, DrawEdit.value("highDb", 0.5), 1e-9);
        assertEquals(20000, DrawEdit.value("lowpassHz", 1), 0);
        assertEquals(20, DrawEdit.value("highpassHz", 1), 0);
        assertEquals(632, DrawEdit.value("lowpassHz", 0.5), 0);
        assertEquals(1, DrawEdit.value("gain", 1.4), 0);
        assertEquals(0.5, DrawEdit.norm("highpassHz", DrawEdit.value("highpassHz", 0.5)), 1e-3);
    }

    @Test
    public void drawStartsFromTheShapeWithTheOtherCurvesOpen() {
        MixOverride.Drawing shape = new MixOverride.Drawing("beat");
        shape.out.put("bass", pts(0, 0, 8, -18));
        MixOverride.Drawing d = DrawEdit.start(1, shape, "beat");
        same(pts(0, 0, 8, -18), DrawEdit.points(d, "bassDb", true));
        same(pts(0, 0), DrawEdit.points(d, "bassDb", false));
        same(pts(0, 0), DrawEdit.points(d, "highDb", true));
        assertEquals(1, shape.out.size()); // the shape itself unchanged
        MixOverride.Drawing fx = DrawEdit.start(2, "none", "sec");
        assertEquals("sec", fx.unit);
        same(pts(0, 20000), DrawEdit.points(fx, "lowpassHz", false));
        same(pts(0, 20), DrawEdit.points(fx, "highpassHz", true));
        // a volume lane gets no open point: its shape has both decks
        assertTrue(DrawEdit.start(0, null, "beat").out.isEmpty());
    }

    /** editor.md §12 rule 6: a drawing keeps the time it came with, through Draw… and every edit. */
    @Test
    public void anEffectsDrawingKeepsItsEchoAndDelayTime() {
        MixOverride.Drawing fx = new MixOverride.Drawing("beat");
        fx.out.put("echo", pts(0, 0, 8, 1));
        fx.echoBeats = 0.5;
        fx.delayBeats = 0.75;
        MixOverride.Drawing c = DrawEdit.copy(fx);
        assertEquals(0.5, c.echoBeats, 0);
        assertEquals(0.75, c.delayBeats, 0);
        MixOverride.Drawing started = DrawEdit.start(3, fx, "beat");
        assertEquals(0.5, started.echoBeats, 0);
        assertEquals(0.75, started.delayBeats, 0);
        MixOverride.Drawing edited = DrawEdit.withPoints(started, "echoSend", true, pts(0, 0, 4, 1));
        assertEquals(0.5, edited.echoBeats, 0);
        assertEquals(0.75, edited.delayBeats, 0);
    }

    @Test
    public void addingKeepsOrderStepsAndTheLimit() {
        DrawEdit.Edit e = DrawEdit.add(pts(0, 1, 8, 0), new double[]{4, 0.5});
        assertEquals(1, e.i);
        same(pts(0, 1, 4, 0.5, 8, 0), e.pts);
        // a second at one x is a step (after the first), a third is nothing
        e = DrawEdit.add(e.pts, new double[]{4, 0});
        assertEquals(2, e.i);
        same(pts(0, 1, 4, 0.5, 4, 0, 8, 0), e.pts);
        DrawEdit.Edit third = DrawEdit.add(e.pts, new double[]{4, 1});
        assertNull(third.pts);
        assertNull(third.refused);
        double[][] full = new double[128][];
        for (int i = 0; i < 128; i++) full[i] = new double[]{i, 1};
        DrawEdit.Edit over = DrawEdit.add(full, new double[]{200, 0});
        assertNull(over.pts);
        assertEquals("128 points is the most for one line", over.refused);
    }

    /** editor.md §10 (2026-12-22): it passes its neighbours, which come back when it does; a step keeps its other point. */
    @Test
    public void aDraggedPointPassesItsNeighbours() {
        double[][] p = pts(0, 1, 4, 0.8, 8, 0.5, 16, 0);
        DrawEdit.Edit e = DrawEdit.move(p, 1, new double[]{10, 0.2});
        same(pts(0, 1, 10, 0.2, 16, 0), e.pts);
        assertEquals(1, e.i);
        same(pts(0, 1, 5, 0.2, 8, 0.5, 16, 0), DrawEdit.move(p, 1, new double[]{5, 0.2}).pts);
        double[][] step = pts(0, 1, 8, 1, 8, 0, 16, 0);
        same(pts(0, 1, 8, 1, 8, 0.3, 16, 0), DrawEdit.move(step, 2, new double[]{6, 0.3}).pts);
        for (double x : new double[]{-1, 0, 4, 8, 12, 16}) {
            for (int i = 0; i < 4; i++) {
                double[][] r = DrawEdit.move(step, i, new double[]{x, 0.5}).pts;
                for (int k = 1; k < r.length; k++) assertTrue("in order", r[k][0] >= r[k - 1][0]);
                for (int k = 2; k < r.length; k++) assertTrue("never three at one x", r[k][0] > r[k - 2][0]);
            }
        }
    }

    @Test
    public void freehandTakesThePlaceOfThePointsUnderIt() {
        double[][] line = pts(0, 1, 6, 0.9, 9, 0.1, 16, 0);
        DrawEdit.Pen pen = new DrawEdit.Pen();
        for (int k = 0; k <= 80; k++) pen.add(4 + k / 10.0, k / 80.0);
        same(pts(0, 1, 4, 0, 12, 1, 16, 0), pen.on(line, "gain").pts);
        // back over itself: the newest pass counts, still in order
        for (int k = 80; k >= 40; k--) pen.add(4 + k / 10.0, 0.5);
        double[][] r = pen.on(line, "gain").pts;
        for (int k = 1; k < r.length; k++) assertTrue(r[k][0] > r[k - 1][0]);
        assertEquals(0.5, r[r.length - 2][1], 1e-9);
        // the very top and bottom are easy to hit
        assertEquals(1, DrawEdit.edge(0.97), 0);
        assertEquals(0, DrawEdit.edge(0.03), 0);
        assertEquals(0.5, DrawEdit.edge(0.5), 0);
    }

    /** editor.md §6: whole beats from where the song was, inside the limits; no beat match: to 10 ms. */
    @Test
    public void aDraggedSongLandsOnABeat() {
        assertEquals(101.01, MixOverride.landing(100.01, 101.2, 0.5, 0, 200), 1e-9);
        assertEquals(100.01, MixOverride.landing(100.01, 100.2, 0.5, 0, 200), 1e-9);
        assertEquals(101.23, MixOverride.landing(100.01, 101.2312, 0.01, 0, 200), 1e-9);
        assertEquals("a step back inside", 100.51, MixOverride.landing(100.01, 100.9, 0.5, 0, 100.95), 1e-9);
        assertTrue(Double.isNaN(MixOverride.landing(100, 100.4, 1, 100.2, 100.6)));
    }

    @Test
    public void aVolumeDeckKeepsItsLastPoint() {
        DrawEdit.Edit e = DrawEdit.delete("gain", pts(0, 1), 0);
        assertNull(e.pts);
        assertEquals("A volume line keeps at least one point", e.refused);
        same(pts(0, 1), DrawEdit.delete("gain", pts(0, 1, 4, 0), 1).pts);
        assertEquals(0, DrawEdit.delete("bassDb", pts(0, -3), 0).pts.length);
    }

    @Test
    public void repeatCopiesTheSpanAlongTheWindow() {
        MixOverride.Drawing d = new MixOverride.Drawing("beat");
        // a gate in beats 0-2, then a point past the window's end (16 beats)
        d.out.put("gain", pts(0, 1, 1, 1, 1, 0, 1.5, 0, 1.5, 1, 5, 0.4, 20, 0));
        d.in.put("gain", pts(0, 0, 16, 1));
        DrawEdit.Repeated r = DrawEdit.repeat(d, "gain", 0, 2, 16);
        assertNull(r.refused);
        double[][] out = DrawEdit.points(r.d, "gain", true);
        assertEquals(8 * 5 + 1, out.length);
        same(pts(1, 1, 1, 0, 1.5, 0, 1.5, 1, 2, 1), java.util.Arrays.copyOfRange(out, 1, 6));
        same(pts(14, 1, 15, 1, 15, 0, 15.5, 0, 15.5, 1, 20, 0), java.util.Arrays.copyOfRange(out, 35, 41));
        // B's point at 0 copied too, its point at 16 (the end) kept
        double[][] in = DrawEdit.points(r.d, "gain", false);
        assertEquals(9, in.length);
        same(pts(14, 0, 16, 1), java.util.Arrays.copyOfRange(in, 7, 9));
        // the drawing it came from unchanged
        assertEquals(7, DrawEdit.points(d, "gain", true).length);
    }

    @Test
    public void repeatIsRefusedPastTheLimit() {
        MixOverride.Drawing d = new MixOverride.Drawing("beat");
        d.out.put("gain", pts(0, 1, 0.25, 0, 0.5, 1, 0.75, 0));
        d.in.put("gain", pts(0, 0));
        DrawEdit.Repeated r = DrawEdit.repeat(d, "gain", 0, 1, 64);
        assertNull(r.d);
        assertEquals("128 points is the most for one line", r.refused);
        assertNull(DrawEdit.repeat(d, "gain", 0, 0, 64).d);
        assertNull(DrawEdit.repeat(d, "gain", 30, 2, 64).d); // nothing in the span
    }

    @Test
    public void aDrawingKeepsTheLengthShown() {
        assertEquals(8, DrawEdit.barsToSave(8, 4, "blend"));
        assertEquals(4, DrawEdit.barsToSave(0, 4, "blend"));
        assertEquals(0, DrawEdit.barsToSave(0, 6, "blend"));
        assertEquals(0, DrawEdit.barsToSave(0, 4, "crossfade"));
    }

    /** editor.md §10: Reset, and an import over the edit, come back whole. */
    @Test
    public void undoBringsAResetEditBackWhole() {
        DrawEdit.Undo u = new DrawEdit.Undo();
        MixOverride o = new MixOverride();
        o.preset = "smooth";
        o.bars = 8;
        o.beatMatch = "off";
        o.out = MixOverride.positionOf(100, 0.4, 0.5, false, false);
        u.pushWhole("a>b", null);
        assertTrue("nothing to bring back", !u.has("a>b"));
        u.pushWhole("a>b", o);
        MixOverride imported = new MixOverride();
        imported.preset = "fade";
        imported.bars = 16;
        MixOverride back = u.undo("a>b", imported);
        assertEquals(Json.write(o.toJson()), Json.write(back.toJson()));
        assertNull(u.undo("a>b", back));
    }

    @Test
    public void undoGoesBackPerPairAndKeepsAHandPickedLength() {
        DrawEdit.Undo u = new DrawEdit.Undo();
        String[] smooth = MixOverride.lanesOf("smooth");
        MixOverride.Drawing d1 = DrawEdit.start(0, MixOverride.shapeDrawing("volume", "smooth", 8, 0.5, null, "beat"), "beat");
        assertNotNull(d1);
        u.push("a|b", null, 4);
        MixOverride first = DrawEdit.withDrawing(null, smooth, 0, d1, 4);
        assertEquals("custom", first.preset);
        assertEquals("draw", first.volume);
        assertEquals("centerBassSwap", first.eq);
        assertTrue(first.hasDrawing());
        MixOverride.Drawing d2 = DrawEdit.withPoints(d1, "gain", true, pts(0, 1, 8, 0));
        u.push("a|b", first, 4);
        MixOverride second = DrawEdit.withDrawing(first, first.lanes(), 0, d2, 4);
        assertFalse(first.drawn[0] == second.drawn[0]);
        // another pair's step is dropped on the way back
        u.push("c|d", null, 2);
        MixOverride back = u.undo("a|b", second);
        assertTrue(back.drawn[0] == d1);
        assertEquals(4, back.bars);
        // a length picked by hand since stays
        back.bars = 16;
        MixOverride auto = u.undo("a|b", back);
        assertNull(auto.preset);
        assertFalse(auto.hasDrawing());
        assertEquals(16, auto.bars);
        assertNull(u.undo("a|b", auto));
        assertFalse(u.has("c|d"));
    }

    @Test
    public void undoKeepsFiftySteps() {
        DrawEdit.Undo u = new DrawEdit.Undo();
        for (int i = 0; i < 60; i++) u.push("p", null, i);
        int n = 0;
        MixOverride o = new MixOverride();
        while ((o = u.undo("p", o)) != null) n++;
        assertEquals(50, n);
    }

    /** The place a first edit saved goes back with it, unless the window was moved since. */
    @Test
    public void undoTakesThePlaceBackUnlessItWasMoved() {
        for (double moved : new double[]{0, 0.01}) {
            MixOverride placed = new MixOverride();
            placed.preset = "custom";
            placed.bars = 8;
            placed.out = new MixOverride.Position(90, 0, 0, 178.5);
            placed.in = new MixOverride.Position(4, 0, 0, 7.68);
            DrawEdit.Undo u = new DrawEdit.Undo();
            u.push("a|b", null, 8, placed);
            MixOverride now = placed.copy();
            now.in.sec += moved;
            MixOverride back = u.undo("a|b", now);
            assertNull(back.preset);
            assertEquals(0, back.bars);
            assertEquals(moved > 0, back.out != null);
            assertEquals(moved > 0, back.in != null);
        }
    }
}
