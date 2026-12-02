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
 * Automix v2 (the extension's ff58096 and 569ba50, versions.md "Tempo", "Beatmatch or do nothing",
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
        s.version = 3;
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
        // Classic's -10% no longer applies to v2: the glide slows a song only at its quiet end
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

    @Test
    public void subBassClashEchoesOutBeforeTheHandover() {
        Analysis a = PlannerTest.song("a", 120, 200, 0.9), b = PlannerTest.song("b", 120, 180, 0.9);
        a.subBassRatio = 0.2;
        b.subBassRatio = 1.2;
        Planner.Plan p = plan(a, b);
        assertEquals("echo", p.shape);
        // (the last bar whose 8 beats of echo still fit before the song's end)
        assertEquals("different sub-bass styles (1.00 apart): an echo out (2 bars earlier, off a sung beat)", p.reason);
        // an echo out the last two times: the hand-over, saying why
        Planner.heard("echo");
        Planner.heard("echo");
        Planner.Plan h = plan(a, b);
        assertTrue(h.handoff);
        assertTrue(h.reason, h.reason.startsWith("different sub-bass styles (1.00 apart), and no echo out fits"));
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
}
