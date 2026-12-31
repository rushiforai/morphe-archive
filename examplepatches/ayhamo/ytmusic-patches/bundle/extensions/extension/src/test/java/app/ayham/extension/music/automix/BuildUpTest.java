package app.ayham.extension.music.automix;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.function.DoublePredicate;
import java.util.function.DoubleUnaryOperator;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * versions.md "Auto's tools" rule 10, the build-up: the playing song's last beat rolling into the next
 * song's drop (test_automix_plan.mjs' cases, 2026-12-22).
 */
public class BuildUpTest {
    @Before
    @After
    public void clear() {
        Planner.forgetMoves();
    }

    private static Analysis.Curve curve(double step, int n, DoubleUnaryOperator f) {
        Analysis.Curve c = new Analysis.Curve();
        c.start = 0;
        c.step = step;
        c.values = new double[n];
        for (int i = 0; i < n; i++) c.values[i] = f.applyAsDouble(i * step);
        return c;
    }

    /** 120 BPM, bar 2 s, downbeats at 0.4 + 2k: its level in dB, bass and voice by time. */
    private static Analysis song(DoubleUnaryOperator level, DoubleUnaryOperator bass, DoublePredicate sung) {
        Analysis a = PlannerTest.song("s", 120, 200, 1);
        a.firstDownbeatSec = a.tailGrid.firstDownbeatSec = 0.4;
        a.introEndSec = 0;
        a.loudnessCurve = curve(0.1, 2000, level);
        a.bassCurve = curve(0.25, 800, bass);
        Analysis.VocalWindow w = new Analysis.VocalWindow();
        w.startSec = 0;
        w.fps = 20;
        w.curve = new float[4000];
        for (int i = 0; i < 4000; i++) w.curve[i] = sung.test(i / 20.0) ? 0.9f : 0.02f;
        a.vocals.add(w);
        return a;
    }

    private static Analysis plain() {
        return song(t -> -10, t -> 0.6, t -> false);
    }

    private static Analysis drop(double at, DoublePredicate sung) {
        return song(t -> t < at ? -16 : -10, t -> t < at ? 0.4 : 0.6, sung);
    }

    private static Analysis b() {
        return drop(32.4, t -> false);
    }

    /** Auto's plain blend of 4 bars: A 170.4-178.4 s, both at x1. */
    private static Planner.Plan plan() {
        Planner.Plan p = new Planner.Plan();
        p.style = "blend";
        p.bars = 4;
        p.durationSec = 8;
        p.mixOutTrackTime = 170.4;
        p.mixInTrackTime = 0.4;
        p.beatSec = 0.5;
        p.barSec = 2;
        p.curves = new Curves();
        p.curves.durationSec = 8;
        return p;
    }

    private static Planner.Build build(Planner.Plan p, Analysis a, Analysis b) {
        Planner.Picks t = Planner.autoTools(p, a, b, null, true);
        return t == null ? null : t.build;
    }

    private static double at(double[][] c, double x) {
        int k = 0;
        while (k < c.length && c[k][0] < x - 1e-9) k++;
        double[] q = c[Math.max(0, k - 1)], r = c[Math.min(k, c.length - 1)];
        return r[0] == q[0] ? r[1] : q[1] + (r[1] - q[1]) * (x - q[0]) / (r[0] - q[0]);
    }

    private static void rises(double[][] c) {
        for (int i = 1; i < c.length; i++) assertTrue(Arrays.deepToString(c), c[i][0] > c[i - 1][0]);
    }

    @Test
    public void rollsIntoTheDrop() {
        Planner.Plan p = plan();
        p.curves.out.put("rate", new double[][]{{0, 1}});
        Planner.Picks t = Planner.autoTools(p, plain(), b(), null, true);
        assertNotNull(t.build);
        assertNull(t.lane);
        assertNull(t.fx);
        assertNull(t.looping);
        assertNull(t.cue);
        Planner.applyTools(p, t);
        assertEquals("the window ends on the drop", 32.4, p.mixInTrackTime + p.durationSec, 1e-6);
        double[][] want = {{4, 173.9, 0.5}, {6, 173.9, 0.25}, {7, 173.9, 0.125}};
        for (int k = 0; k < 3; k++) assertArrayEquals(want[k], p.cuesOut[k], 1e-9);
        assertEquals(Arrays.asList("build", "echoTail"), p.tools.moves);
        assertTrue(p.tools.build);
        assertEquals("custom", p.preset);
        assertTrue("the tempo stays", p.curves.out.containsKey("rate"));
        double[][] g = p.curves.out.get("gain"), in = p.curves.in.get("gain"), bass = p.curves.in.get("bassDb");
        for (double[][] c : new double[][][]{g, in, bass, p.curves.out.get("highpassHz"), p.curves.out.get("echoSend")}) rises(c);
        double[][] heard = {{5.9, 1}, {6.1, 1}, {6.2, 0}, {6.35, 1}, {7.2, 1}, {7.1, 0}, {8, 0}};
        for (double[] h : heard) assertEquals("A at " + h[0], h[1], at(g, h[0]), 1e-6);
        assertEquals(0.75, at(in, 5.9), 1e-9);
        assertEquals(0.45, at(in, 7.5), 1e-9);
        assertEquals(1, at(in, 8), 1e-9);
        assertEquals(-54, at(bass, 7.9), 1e-9);
        assertEquals(0, at(bass, 8), 1e-9);

        // (without the loudness trim, which turns A down over the window as in any mix)
        p.trim = null;
        // on the decks: A's last beat repeats, then half of it, then a quarter; B reaches its drop at the end
        Mix m = Mix.blend(p, "a", "b", 200);
        assertEquals(174.3, m.out.trackAt(m.t0 + 3.9), 1e-6);
        assertEquals(173.9, m.out.trackAt(m.t0 + 4.5), 1e-6);
        assertEquals(174.0, m.out.trackAt(m.t0 + 6.35), 1e-6);
        assertEquals(173.925, m.out.trackAt(m.t0 + 7.9), 1e-6);
        assertEquals(32.4, m.in.trackAt(m.t0 + 8), 1e-6);
        assertEquals(1, m.out.gain.at(m.t0 + 5.9), 1e-6);
        assertEquals(0, m.out.gain.at(m.t0 + 6.2), 1e-6);
        assertTrue(m.fx);
        assertEquals(0.25, m.echoSec, 1e-9);
    }

    /** A sped up to B's tempo: the chops keep the mix's beat, and none runs past the drop. */
    @Test
    public void aSpedUpSongKeepsTheMixsBeat() {
        Planner.Plan p = plan();
        p.outRate = 1.05;
        p.durationSec = p.curves.durationSec = 7.619;
        Planner.applyTools(p, Planner.autoTools(p, plain(), b(), null, true));
        assertNotNull(p.tools);
        assertTrue(p.tools.build);
        rises(p.curves.out.get("gain"));
        assertEquals(7.619, p.curves.out.get("gain")[p.curves.out.get("gain").length - 1][0], 1e-9);
    }

    @Test
    public void onlyWhereItFits() {
        // mid-line at the roll's start: a bar later or earlier (4 bars: over 2, else 3)
        assertEquals(2, build(plan(), song(t -> -10, t -> 0.6, t -> t >= 174 && t < 175.4), b()).cues[0][0], 1e-9);
        assertNull("never inside a line", build(plan(), song(t -> -10, t -> 0.6, t -> t >= 170 && t < 178), b()));
        Analysis unknown = plain();
        unknown.vocals.clear();
        assertNull("its voice unknown", build(plan(), unknown, b()));
        assertNull("B sings before its drop", build(plan(), plain(), drop(32.4, t -> t > 20 && t < 32.4)));
        assertNull("no drop", build(plan(), plain(), plain()));
        assertNull("too far into the song", build(plan(), plain(), drop(90.4, t -> false)));
        assertNull("a drop without a beat", build(plan(), plain(), song(t -> t < 32.4 ? -16 : -10, t -> 0.1, t -> false)));
        assertNull("A already quiet", build(plan(), song(t -> t >= 170 ? -20 : -10, t -> 0.6, t -> false), b()));
        Analysis weak = b();
        weak.gridConfidence = 0.5;
        assertNull("a weak grid", build(plan(), plain(), weak));
        Analysis noLevel = b();
        noLevel.loudnessCurve = null;
        assertNull("its level unknown", build(plan(), plain(), noLevel));
        Planner.Plan two = plan();
        two.bars = 2;
        two.durationSec = 4;
        assertNull("under 4 bars", build(two, plain(), b()));
        Planner.Plan clash = plan();
        clash.harmonic = new Planner.Harmonic();
        clash.harmonic.severeClash = true;
        assertNull("the keys clash", build(clash, plain(), b()));
        Planner.Plan glide = plan();
        glide.glide = new Planner.Glide(1.05, 16, 0.5);
        assertNull("a glide", build(glide, plain(), b()));
    }

    private static void sameBits(double want, double got) {
        assertEquals(Double.doubleToLongBits(want), Double.doubleToLongBits(got));
    }

    /** The copies a plan makes of a song share its curve: one walk for all of them. */
    @Test
    public void theUsualLevelIsWalkedOncePerSong() {
        Planner.USUAL_LEVEL.clear();
        Analysis a = b();
        double want = Planner.usualLevelWalk(a);
        assertTrue(want > 0);
        for (Analysis x : new Analysis[]{a, a.copy(), Planner.asOutgoing(a)}) sameBits(want, Planner.usualLevel(x));
        assertEquals(1, Planner.USUAL_LEVEL.misses);
        Analysis shorter = a.copy();
        shorter.durationSec = 30;   // (its quiet part alone)
        double low = Planner.usualLevel(shorter);
        sameBits(Planner.usualLevelWalk(shorter), low);
        assertTrue(low < want);
        assertEquals(2, Planner.USUAL_LEVEL.misses);
        // a song with no level known is remembered too
        Planner.USUAL_LEVEL.clear();
        Analysis none = song(t -> Double.NaN, t -> 0.6, t -> false);
        assertTrue(Double.isNaN(Planner.usualLevel(none)));
        assertTrue(Double.isNaN(Planner.usualLevel(none)));
        assertEquals(1, Planner.USUAL_LEVEL.misses);
        Planner.USUAL_LEVEL.clear();
    }

    @Test
    public void theDropIsLookedForOncePerWindow() {
        Planner.DROPS.clear();
        Analysis a = plain(), next = b();
        Planner.Build one = build(plan(), a, next), two = build(plan(), a, next.copy());
        assertNotNull(one);
        assertNotNull(two);
        assertEquals(1, Planner.DROPS.misses);
        sameBits(one.mixIn, two.mixIn);
        sameBits(one.clash, two.clash);
        sameBits(one.rollAt, two.rollAt);
        assertTrue(Arrays.deepEquals(one.cues, two.cues));
        assertEquals(one.why, two.why);
        Planner.Plan longer = plan();
        longer.bars = 8;
        longer.durationSec = longer.curves.durationSec = 16;
        longer.mixOutTrackTime = 162.4;
        assertEquals(16.4, build(longer, a, next).mixIn, 1e-6);
        assertEquals(2, Planner.DROPS.misses);
        // no drop: looked for once as well
        Planner.DROPS.clear();
        Analysis flat = plain();
        assertNull(build(plan(), a, flat));
        assertNull(build(plan(), a, flat));
        assertEquals(1, Planner.DROPS.misses);
        Planner.DROPS.clear();
    }

    /** 8 bars: a 4-bar roll; mid-line there, a bar later before a bar earlier. */
    @Test
    public void anEightBarWindow() {
        Planner.Plan p = plan();
        p.bars = 8;
        p.durationSec = p.curves.durationSec = 16;
        p.mixOutTrackTime = 162.4;
        assertArrayEquals(new double[]{8, 169.9, 0.5}, build(p, plain(), b()).cues[0], 1e-9);
        assertArrayEquals(new double[]{12, 169.9, 0.25}, build(p, plain(), b()).cues[1], 1e-9);
        assertArrayEquals(new double[]{14, 169.9, 0.125}, build(p, plain(), b()).cues[2], 1e-9);
        assertEquals(10, build(p, song(t -> -10, t -> 0.6, t -> t >= 170 && t < 171), b()).cues[0][0], 1e-9);
        assertEquals(6, build(p, song(t -> -10, t -> 0.6, t -> t >= 170 && t < 173), b()).cues[0][0], 1e-9);
    }

    /** Auto's whole plan for the pair takes it; an edit of A's or B's jumps, or a preset, doesn't. */
    @Test
    public void autosOwnPlanTakesIt() {
        Planner.Settings s = new Planner.Settings();
        Analysis next = b();
        next.introEndSec = 32.4;   // (no intro: a drop-in instead)
        Planner.Plan p = Planner.plan(s, "a", "b", plain(), next, 200, 60, 60 + PlannerTest.EARLIEST_LEAD, null);
        assertTrue(p.toString(), p.tools != null && p.tools.build);
        assertEquals(32.4, p.mixInTrackTime + p.durationSec * p.rate, 1e-6);
        double end = p.mixOutTrackTime + p.durationSec * p.outRate;
        for (double[] c : p.cuesOut) assertTrue(c[1] >= p.mixOutTrackTime && c[1] + c[2] <= end);
        MixOverride o = new MixOverride();
        o.cuesOut = new double[][]{{0, 150, 0.5}};
        Planner.Plan q = Planner.plan(s, "a", "b", plain(), next, 200, 60, 60 + PlannerTest.EARLIEST_LEAD, null, o, 1, 1);
        assertNull(q.tools);
        assertEquals(150, q.cuesOut[0][1], 1e-9);
    }

    /** versions.md "Auto's tools" rule 1: the plan names the tools it plays, and none when it has none. */
    @Test
    public void theToolsAreNamed() {
        Planner.Plan p = real(null);
        assertTrue(p.toString(), p.tools != null && p.toString().contains("Auto's tools"));
        p.tools = null;
        assertFalse(p.toString(), p.toString().contains("Auto's tools"));
    }

    private static Planner.Plan real(MixOverride o) {
        Planner.Settings s = new Planner.Settings();
        s.noHistory = true;
        Analysis next = b();
        next.introEndSec = 32.4;
        return o == null ? Planner.plan(s, "a", "b", plain(), next, 200, 60, 60 + PlannerTest.EARLIEST_LEAD, null)
                : Planner.plan(s, "a", "b", plain(), next, 200, 60, 60 + PlannerTest.EARLIEST_LEAD, null, o, 1, 1);
    }

    private static MixOverride seed(Planner.Plan p) {
        assertTrue(RollEdit.fresh(null, p));
        return RollEdit.seed(null, p, p.durationSec, p.barSec / 4, "beat", MixOverride.positionOf(p.mixOutTrackTime, 0.4, 0.5, false, false),
                MixOverride.positionOf(p.mixInTrackTime, 0.4, 0.5, false, false));
    }

    /** B before its drop is quieter than B as a whole: A isn't turned down for it, on Auto or in a saved roll. */
    @Test
    public void aPlaysOnFull() {
        Planner.Plan p = plan();
        Planner.applyTools(p, Planner.autoTools(p, plain(), b(), null, true));
        assertEquals(0, p.trim.outDb, 0);
        assertTrue("the trim would have: " + p.trim.diffDb, p.trim.diffDb > 1);
        assertEquals(0, real(seed(real(null))).trim.outDb, 0);
    }

    /** versions.md "The mix's ceiling" rule 6: a drop-in turns A down by 1.5 dB at least, B's side as it was. */
    @Test
    public void aDropInMakesRoom() {
        assertEquals(-1.5, Planner.dropInTrim(null).outDb, 0);
        assertEquals(0, Planner.dropInTrim(null).inDb, 0);
        assertEquals(-1.5, Planner.dropInTrim(new Planner.Trim(-3, 0, -3)).outDb, 0);
        assertEquals(-3, Planner.dropInTrim(new Planner.Trim(-3, 0, -3)).inDb, 0);
        assertEquals(-4, Planner.dropInTrim(new Planner.Trim(4, -4, 0)).outDb, 0);
        Planner.Settings s = new Planner.Settings();
        s.noHistory = true;
        // (A sings until its last bars and B all along: too much of any blend is sung by both)
        Planner.Plan p = Planner.plan(s, "a", "b", song(t -> -10, t -> 0.6, t -> t < 193.1), drop(32.4, t -> true), 200, 60, 60 + PlannerTest.EARLIEST_LEAD, null);
        assertEquals(p.toString(), "dropin", p.shape);
        assertTrue(p.toString(), p.trim.outDb <= -1.5);
    }

    /** editor.md §7 "The build-up": the first edit saves it whole, and that pick plans the same mix. */
    @Test
    public void theFirstEditKeepsTheRoll() {
        Planner.Plan p = real(null);
        MixOverride o = MixOverride.normalize(MixOverride.fromJson(Json.parse(Json.write(MixOverride.normalize(seed(p)).toJson()))));
        assertEquals(p.bars, o.bars);
        Planner.Plan q = real(o);
        assertEquals(p.mixOutTrackTime, q.mixOutTrackTime, 2e-3);
        assertEquals(p.mixInTrackTime, q.mixInTrackTime, 2e-3);
        assertEquals(p.durationSec, q.durationSec, 1e-6);
        assertEquals(p.cuesOut.length, q.cuesOut.length);
        for (int i = 0; i < p.cuesOut.length; i++) assertArrayEquals(p.cuesOut[i], q.cuesOut[i], 1e-6);
        Mix a = Mix.blend(p, "a", "b", 200), b = Mix.blend(q, "a", "b", 200);
        for (double t = 0.05; t < p.durationSec; t += 0.1) {
            assertEquals("A at " + t, a.out.gain.at(a.t0 + t), b.out.gain.at(b.t0 + t), 0.02);
            assertEquals("B at " + t, a.in.gain.at(a.t0 + t), b.in.gain.at(b.t0 + t), 0.02);
        }
        assertEquals(a.echoSec, b.echoSec, 1e-6);
    }

    /** A length that isn't round: each curve keeps its last point, on the drop (lost on the emulator, 2026-12-22). */
    @Test
    public void theFirstEditKeepsTheDrop() {
        for (double d : new double[]{60 / 126.3 * 16, 60 / 131.9 * 16, 60 / 118.7 * 16, 60 / 122.0 * 16, 60 / 127.1 * 16}) {
            Planner.Plan p = plan();
            p.outRate = p.rate = 8 / d;
            p.durationSec = p.curves.durationSec = d;
            p.barSec = d / 4;
            Planner.applyTools(p, Planner.autoTools(p, plain(), b(), null, true));
            MixOverride o = seed(p);
            Object[][] want = {{0, "gain", true, 0.0}, {0, "gain", false, 1.0}, {1, "bassDb", false, 0.0}, {2, "highpassHz", true, 400.0}, {3, "echoSend", true, 0.5}};
            for (Object[] w : want) {
                double[][] pts = DrawEdit.points(o.drawn[(int) w[0]], (String) w[1], (boolean) w[2]);
                assertEquals(d + " " + w[1], 16, pts[pts.length - 1][0], 2e-3);
                assertEquals(d + " " + w[1], (double) w[3], pts[pts.length - 1][1], 1e-6);
            }
        }
    }

    @Test
    public void theRollFollowsItsSong() {
        MixOverride o = seed(real(null));
        double at = o.cuesOut[0][1];
        RollEdit.move(o, 1);
        for (double[] c : o.cuesOut) assertEquals(at + 1, c[1], 1e-9);
        assertTrue(RollEdit.isRoll(o.cuesOut));
        MixOverride auto = o.copy();
        RollEdit.presetPicked(auto, true);
        assertNull(auto.cuesOut);
        assertNull(auto.out);
        assertEquals("the length stays", o.bars, auto.bars);
        MixOverride smooth = o.copy();
        RollEdit.presetPicked(smooth, false);
        assertNull(smooth.cuesOut);
        assertNotNull(smooth.out);
        MixOverride given = o.copy();
        RollEdit.toAuto(given);
        assertNull(given.preset);
        assertNull(given.cuesOut);
        assertNull(given.in);
        assertTrue(!given.hasDrawing());
        // other jumps (a DJ's, from a mix file) are left alone
        MixOverride dj = new MixOverride();
        dj.preset = "smooth";
        dj.cuesOut = new double[][]{{4, 85.3, 2}};
        RollEdit.move(dj, 1);
        RollEdit.toAuto(dj);
        assertEquals("smooth", dj.preset);
        assertEquals(85.3, dj.cuesOut[0][1], 1e-9);
        // undone: Auto's own again, and back
        DrawEdit.Undo u = new DrawEdit.Undo();
        u.push("a>b", null, o.bars);
        MixOverride back = u.undo("a>b", o);
        assertNull(back.cuesOut);
        assertNull(back.out);
        u.push("a>b", o, 0);
        back = u.undo("a>b", given);
        assertTrue(RollEdit.isRoll(back.cuesOut));
        assertEquals(o.out.sec, back.out.sec, 1e-9);
    }

    /** editor.md §7: a saved build-up plays as saved only while its window does; else Auto plans the pair, said. */
    @Test
    public void aSavedBuildUpThatNoLongerFitsIsAutosAgain() {
        Planner.Settings s = new Planner.Settings();
        s.noHistory = true;
        Analysis next = b();
        next.introEndSec = 32.4;
        MixOverride o = seed(real(null));
        Planner.Plan p = real(o);
        assertTrue(String.valueOf(p.warnings), RollEdit.isRoll(p.cuesOut) && RollEdit.fits(o, p));
        assertEquals("custom", p.preset);
        // its mix-out has passed
        double late = p.mixOutTrackTime + 1;
        Planner.Plan q = Planner.plan(s, "a", "b", plain(), next, 200, late, late + PlannerTest.EARLIEST_LEAD, null, o, 1, 1);
        assertTrue(String.valueOf(q.warnings), String.valueOf(q.warnings).contains("the saved build-up doesn't fit here any more"));
        assertNull(q.preset);
        assertTrue(q.mixOutTrackTime >= late);
        assertTrue("the saved edit itself stays", RollEdit.isRoll(o.cuesOut) && "custom".equals(o.preset));
        // a length that isn't the roll's
        o.cuesOut[o.cuesOut.length - 1][0] += 0.5;
        assertTrue(!RollEdit.fits(o, p));
    }

    /** editor.md §14 rule 3: the overview draws A through its roll. */
    @Test
    public void theOverviewDrawsTheRoll() {
        Overview o = new Overview();
        Planner.Plan p = o.plan = real(null);
        o.curves = p.curves;
        o.D = p.durationSec;
        double[] c = p.cuesOut[0];
        assertEquals(p.mixOutTrackTime + (c[0] - 0.1) * p.outRate, o.outTrack(c[0] - 0.1), 1e-6);
        assertEquals(c[1] + 0.1 * p.outRate, o.outTrack(c[0] + 0.1), 1e-6);
        assertEquals("the second time round", o.outTrack(c[0] + 0.1), o.outTrack(c[0] + 0.1 + c[2] / p.outRate), 1e-6);
        assertTrue(Double.isNaN(o.outTrack(o.D + 1)));
        p.cuesIn = new double[][]{{2, 50}};
        assertEquals(p.mixInTrackTime + 1.9 * p.rate, o.inTrack(1.9), 1e-6);
        assertEquals(50 + 0.5 * p.rate, o.inTrack(2.5), 1e-6);
        assertEquals(50 + (o.D - 2) * p.rate + 1, o.inTrack(o.D + 1), 1e-6);
    }

    /** Heard on either of the last two mixes: not again; Best Mix (no history) still sees it. */
    @Test
    public void notTwiceWithinThreeMixes() {
        Planner.heard("blend", Arrays.asList("build", "echoTail"));
        assertNull(build(plan(), plain(), b()));
        Planner.heard("blend");
        assertNull(build(plan(), plain(), b()));
        assertNotNull(Planner.autoTools(plan(), plain(), b(), null, false).build);
        Planner.heard("blend");
        assertNotNull(build(plan(), plain(), b()));
    }
}
