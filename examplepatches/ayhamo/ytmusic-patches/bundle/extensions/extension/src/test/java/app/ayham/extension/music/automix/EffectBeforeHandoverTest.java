package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Automix v2 (the extension's 22b0677 and e4af409, versions.md "Tempo", "Beatmatch or do nothing",
 * "Tempo too far apart"): the glide up to 12%, and an effect before the hand-over.
 */
public class EffectBeforeHandoverTest {
    @Before
    public void noHistory() {
        Planner.forgetMoves();
    }

    @After
    public void forget() {
        Planner.forgetMoves();
    }

    private static Planner.Settings v2() {
        Planner.Settings s = new Planner.Settings();
        return s;
    }

    private static Planner.Plan plan(Analysis a, Analysis b) {
        return PlannerTest.plan(v2(), a, b, 60);
    }

    @Test
    public void tenPercentApartGlides() {
        // 8% until 2026-12-01: then no beat match; now the glide, each song at x1.0 at its loud end
        Planner.Plan p = plan(PlannerTest.song("a", 120, 200, 0.9), PlannerTest.song("b", 132, 180, 0.9));
        assertEquals("blend", p.style);
        assertNotNull(p.glide);
        assertEquals(1, p.outRate, 1e-9);
        // 13% apart: still no beat match
        Planner.Plan far = plan(PlannerTest.song("a", 120, 200, 0.9), PlannerTest.song("b", 136, 180, 0.9));
        assertFalse("blend".equals(far.style) && far.glide != null);
        assertTrue(far.reason, far.reason.startsWith("tempos 13% apart (v2 stretches at most 12%)"));
    }

    @Test
    public void slowerByElevenPercentGlidesToo() {
        // the glide slows a song only at its quiet end
        Planner.Plan p = plan(PlannerTest.song("a", 133, 200, 0.9), PlannerTest.song("b", 120, 180, 0.9));
        assertEquals("blend", p.style);
        assertNotNull(p.glide);
    }

    @Test
    public void nextSongWithNoGridTakesTheTempoLadder() {
        // was a straight hand-over; now a filter mix (no beat match) as for tempos too far apart
        Planner.Plan p = plan(PlannerTest.song("a", 120, 200, 0.9), PlannerTest.song("b", 120, 180, 0.1));
        assertFalse(p.reason, p.handoff);
        assertEquals("filter", p.style);
        assertEquals("next song has no beat grid: a filter mix (no beat match)", p.reason);
    }

    /** Sub-bass styles apart no longer refuse a blend (versions.md "One search for the blend"). */
    @Test
    public void subBassClashStillBlends() {
        Analysis a = PlannerTest.song("a", 120, 200, 0.9), b = PlannerTest.song("b", 120, 180, 0.9);
        a.subBassRatio = 0.2;
        b.subBassRatio = 1.2;
        Planner.Plan p = plan(a, b);
        assertEquals(p.toString(), "blend", p.style);
        assertNull(p.toString(), p.shape);
        assertEquals(4, p.bars);
    }

    @Test
    public void anEchoOutBeforeTheHandover() {
        Planner.Plan p = ladder();
        assertEquals("echo", p.shape);
        // (the last bar whose 8 beats of echo still fit before the song's end)
        assertEquals("no blend: an echo out (2 bars earlier, off a sung beat)", p.reason);
        // an echo out the last two times: the hand-over, saying why
        Planner.heard("echo");
        Planner.heard("echo");
        Planner.Plan h = ladder();
        assertTrue(h.handoff);
        assertTrue(h.reason, h.reason.startsWith("no blend, and no echo out fits"));
    }

    private static Planner.Plan ladder() {
        Analysis a = Planner.asOutgoing(PlannerTest.song("a", 120, 200, 0.9)), b = PlannerTest.song("b", 120, 180, 0.9);
        return Planner.echoOrHandoff(new Planner.Settings(), a, b, Planner.gridOf(a), Planner.gridOf(b), 60, 60 + PlannerTest.EARLIEST_LEAD, "no blend", new Planner.Sung(), false);
    }

    /** The vocal mask over [from, to) at 10 fps, sung (0.9) over [sungFrom, sungTo). */
    private static Analysis.VocalWindow mask(double from, double to, double sungFrom, double sungTo) {
        Analysis.VocalWindow w = new Analysis.VocalWindow();
        w.startSec = from;
        w.fps = 10;
        w.curve = new float[(int) Math.round((to - from) * 10)];
        for (int i = 0; i < w.curve.length; i++) {
            double t = from + i / 10.0;
            w.curve[i] = t >= sungFrom && t < sungTo ? 0.9f : 0f;
        }
        return w;
    }

    @Test
    public void echoOutReachesBack24SecondsAsTheLastTry() {
        // sung over its last 20 s: no unsung catch beat within 12 s of the end; one 21 s back
        Analysis a = PlannerTest.song("a", 120, 200, 0.9), b = PlannerTest.song("b", 120, 180, 0.9);
        a.vocals.add(mask(100, 200, 180, 200));
        Planner.Grid g = Planner.gridOf(a), tg = Planner.gridOf(b);
        Planner.Sung none = new Planner.Sung();
        assertNull(Planner.echoOut(a, b, g, tg, 60, "x", none));
        Planner.Plan e = Planner.echoOut(a, b, g, tg, 60, "x", none, Planner.V2_LAST_REACH_SEC);
        assertNotNull(e);
        assertEquals(178.5, e.mixOutTrackTime, 1e-9);
        assertEquals("x (10 bars earlier, off a sung beat)", e.reason);
    }

    @Test
    public void aShorterFilterMixWhenBothWouldSingAndNoEchoFits() {
        // 25% apart; the playing song sung to its end (no echo out, 12 or 24 s back), the next from 4.5 s:
        // the 8-bar filter mix has both singing over 30% of it, the same exit with 2 bars doesn't
        Analysis a = PlannerTest.song("a", 120, 200, 0.9), b = PlannerTest.song("b", 150, 180, 0.9);
        a.vocals.add(mask(100, 200, 100, 200));
        b.vocals.add(mask(0, 60, 4.5, 60));
        Planner.Plan p = plan(a, b);
        assertEquals(p.reason, "filter", p.style);
        assertTrue(p.reason, p.bars < Planner.FILTER_MAX_BARS);
        assertTrue(p.clash <= Planner.V2_CLASH_MAX);
        assertTrue(p.reason, p.reason.startsWith("tempos 25% apart (v2 stretches at most 12%): a filter mix (no beat match) ("));
        assertTrue(p.reason, p.reason.endsWith(" bars, off a sung line)") || p.reason.contains(" earlier, off a sung line)"));
    }

    /** Both songs sung throughout, the next one but for a second around each of its bars [clear] (counted from the mix's start). */
    private static Planner.Plan sungPair(int... clear) {
        Analysis a = PlannerTest.song("a", 120, 200, 0.9), b = PlannerTest.song("b", 120, 180, 0.9);
        a.vocals.add(mask(100, 200, 100, 200));
        Analysis.VocalWindow w = mask(0, 60, 0, 60);
        b.vocals.add(w);
        Planner.Plan p = plan(a, b);
        if (clear.length == 0) return p;
        for (int bar : clear) {
            double at = p.mixInTrackTime + bar / (double) p.bars * p.durationSec;
            for (int i = (int) Math.max(0, Math.round((at - 0.7) * 10)); i <= Math.round((at + 0.7) * 10); i++) w.curve[i] = 0;
        }
        return plan(a, b);
    }

    @Test
    public void aMuffleIsTheLastResortWhenBothSingOnEveryBar() {
        Planner.Plan p = sungPair();
        assertEquals(p.reason, "muffle", p.shape);
        assertTrue(p.reason, p.reason.endsWith(": a muffle (the last resort: both sing on every bar)"));
        assertEquals(0.5, p.swapAt, 1e-9);
        // the muffle heard the last two times: the straight hand-over as before
        Planner.heard("muffle");
        Planner.heard("muffle");
        assertTrue(sungPair().handoff);
    }

    @Test
    public void aMufflesSwapLeavesABarBothSingOn() {
        int bars = sungPair().bars, mid = bars / 2;
        assertTrue("" + bars, bars >= 4);
        Planner.Plan later = sungPair(mid + 1);
        assertEquals(later.reason, "muffle", later.shape);
        assertTrue(later.reason, later.reason.endsWith(": a muffle (the playing song closes behind a low-pass)"));
        assertEquals((mid + 1) / (double) bars, later.swapAt, 1e-9);
        assertEquals("off a bar both sing on, +1 bar", later.swapMoved);
        // as near on both sides: the earlier bar
        Planner.Plan tie = sungPair(mid - 1, mid + 1);
        assertEquals((mid - 1) / (double) bars, tie.swapAt, 1e-9);
        assertEquals("off a bar both sing on, -1 bar", tie.swapMoved);
        // the blend's first and last bars don't count
        assertTrue(sungPair(0, bars).reason.contains("the last resort"));
    }
}
