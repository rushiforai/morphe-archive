package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Random;
import java.util.function.DoubleUnaryOperator;

import org.junit.Before;
import org.junit.Test;

/** The bass swap that waits for the next song's bass, and the measured beats where the kicks can't be compared. */
public class BassAndBeatsTest {
    private static final int SR = 11025;

    @Before
    public void noHistory() {
        Planner.forgetMoves();
    }

    private static Analysis bass(DoubleUnaryOperator f) {
        Analysis a = PlannerTest.song("s", 120, 200, 0.9);
        a.bassCurve = new Analysis.Curve();
        a.bassCurve.step = 0.1;
        a.bassCurve.values = new double[2000];
        for (int i = 0; i < 2000; i++) a.bassCurve.values[i] = f.applyAsDouble(i * 0.1);
        return a;
    }

    /** A 16 s blend of 8 bars from 100 s of the playing song, 20 s of the next, whose bass starts [in] s into it. */
    private static Planner.Swap swap(double in, double[][] sung) {
        Planner.Swap mid = new Planner.Swap();
        mid.at = 0.5;
        // (0.05 s aside, so no 0.1 s step of the curve sits on a bar line)
        return Planner.bassSwap(mid, bass(t -> 1), bass(t -> t < 20 + in - 0.05 ? 0 : 1), 100, 16, 20, 1, 8, sung);
    }

    @Test
    public void theBassWaitsForTheNextSongs() {
        Planner.Swap s = swap(12, new double[0][]);
        assertEquals("for the bass", s.moved);
        assertEquals(0.75, s.at, 1e-9);
        assertEquals("no later than it has to", 0.625, swap(10, new double[0][]).at, 1e-9);
    }

    @Test
    public void itComesEarlierWhereThePlayingSongsBassEnds() {
        Planner.Swap mid = new Planner.Swap();
        mid.at = 0.5;
        Planner.Swap s = Planner.bassSwap(mid, bass(t -> t < 103.95 ? 1 : 0), bass(t -> 1), 100, 16, 20, 1, 8, new double[0][]);
        assertEquals("for the bass", s.moved);
        assertEquals(0.25, s.at, 1e-9);
    }

    @Test
    public void itStaysWhereThePlayingSongSings() {
        // sung from 9 s into the blend on: every later bar
        Planner.Swap s = swap(12, new double[][]{{109, 130}});
        assertNull(s.moved);
        assertEquals(0.5, s.at, 1e-9);
    }

    @Test
    public void lessThanASecondIsNotWorthIt() {
        assertNull(swap(8.8, new double[0][]).moved);
        assertNotNull(swap(9.3, new double[0][]).moved);
        assertNull("bass all along", swap(0, new double[0][]).moved);
        Planner.Swap mid = new Planner.Swap();
        assertEquals("no bass curve", mid, Planner.bassSwap(mid, PlannerTest.song("a", 120, 200, 0.9), bass(t -> 1), 100, 16, 20, 1, 8, null));
    }

    @Test
    public void theMixStylesTurnAtTheSwap() {
        for (String style : new String[]{"smooth", "blend", "melt"}) {
            MixOverride o = new MixOverride();
            o.preset = style;
            Curves half = MixOverride.presetCurves(o, 16, 0.5, 0.5, null), later = MixOverride.presetCurves(o, 16, 0.5, 0.5, null, 0.75);
            double[][] a = half.in.get("bassDb"), b = later.in.get("bassDb");
            assertEquals(style, a[a.length - 1][0] + 4, b[b.length - 1][0], 1e-6);
            Curves same = MixOverride.presetCurves(o, 16, 0.5, 0.5, null, 0.5);
            for (String k : half.out.keySet()) assertTrue(style + " " + k, java.util.Arrays.deepEquals(half.out.get(k), same.out.get(k)));
        }
    }

    @Test
    public void thePlayingSongHoldsUntilTheSwap() {
        Planner.Plan p = blend();
        p.durationSec = 16;
        p.bpm = 120;
        p.swapAt = 0.75;
        p.swapMoved = "off a sung line, +2 bars";
        float before = Mix.djShape(p, 16, 1601)[1][1100];
        p.swapMoved = Planner.FOR_THE_BASS;
        float held = Mix.djShape(p, 16, 1601)[1][1100];
        assertTrue(before + " -> " + held, held > before + 0.05);
    }

    @Test
    public void aNextSongThatComesInLateKeepsTheSwap() {
        assertEquals(Planner.FOR_THE_BASS, placed(null).swapMoved);
        Planner.Plan late = placed(9.0);
        assertNull(late.swapMoved);
        assertEquals(0.5, late.swapAt, 1e-9);
    }

    /** 8 bars from 150 s of the playing song into the next from 0:00, whose bass starts 10 s in. */
    private static Planner.Plan placed(Double delay) {
        MixOverride o = new MixOverride();
        o.bars = 8;
        o.out = new MixOverride.Position(75, 0, 0, 150.5);
        o.in = new MixOverride.Position(0, 0, 0, 0.5);
        if (delay != null) o.in.delaySec = delay;
        return Planner.plan(new Planner.Settings(), "a", "b", bass(t -> 1), bass(t -> t < 10.45 ? 0 : 1), 200, 20, 24.5, null, o, 1, 1);
    }

    // ---- the measured beats ----

    private static Planner.Plan blend() {
        Planner.Plan p = new Planner.Plan();
        p.style = "blend";
        p.beatSec = 0.5;
        p.mixOutTrackTime = 20;
        p.mixInTrackTime = 10;
        p.durationSec = 8;
        p.rate = 1;
        p.outRate = 1;
        return p;
    }

    /** Beats every half second, [late] s after the grid, spread evenly up to [loose] s to both sides (half of it in the middle). */
    private static Analysis beats(double late, double loose) {
        Analysis a = PlannerTest.song("s", 120, 40, 0.9);
        double[] b = new double[70];
        for (int i = 0; i < b.length; i++) b[i] = 1 + i * 0.5 + late + loose * (i % 5 - 2) / 2;
        a.headBeats = new Analysis.BeatSide();
        a.headBeats.beats = b;
        a.tailBeats = a.headBeats;
        return a;
    }

    private static double near(double late) {
        return Planner.beatGap(blend(), beats(0, 0), beats(late, 0));
    }

    @Test
    public void aSteadyGapBetweenTheBeatsIsMeasured() {
        assertEquals(-0.041, near(-0.041), 1e-4);
        assertEquals(0.051, near(0.051), 1e-4);
        assertEquals(0.119, near(0.119), 1e-4);
        assertEquals("39 ms early", 0, near(-0.039), 0);
        assertEquals("49 ms late", 0, near(0.049), 0);
        assertEquals("too far", 0, near(0.125), 0);
        assertEquals("too far", 0, near(-0.125), 0);
        assertEquals("unsteady", 0, Planner.beatGap(blend(), beats(0, 0), beats(0.07, 0.04)), 0);
        assertEquals("steady enough", 0.07, Planner.beatGap(blend(), beats(0, 0), beats(0.07, 0.02)), 1e-3);
    }

    @Test
    public void theGapIsInTheNextSongsOwnTime() {
        // the next song at 1.25x: its beats 0.625 s apart are heard 0.5 s apart
        Planner.Plan p = blend();
        p.rate = 1.25;
        Analysis b = beats(0, 0);
        double[] own = new double[60];
        for (int i = 0; i < own.length; i++) own[i] = (10 + 0.1) + (i - 10) * 0.625;
        b.headBeats.beats = own;
        assertEquals(0.1, Planner.beatGap(p, beats(0, 0), b), 1e-4);
    }

    @Test
    public void withBothSongsAtAPlaylistSpeed() {
        Planner.Plan p = blend();
        p.outRate = p.rate = 1.25;
        // 0.1 s of the next song, heard as 0.08 s
        assertEquals(0.1, Planner.beatGap(p, beats(0, 0), beats(0.1, 0)), 1e-4);
    }

    @Test
    public void theNewStartIsNotBeforeTheSong() {
        Planner.Plan p = blend();
        p.mixInTrackTime = 0.02;
        Analysis b = beats(0, 0);
        double[] own = new double[40];
        for (int i = 0; i < own.length; i++) own[i] = 0.02 - 0.06 + (i + 1) * 0.5;
        b.headBeats.beats = own;
        assertEquals(0, Planner.beatGap(p, beats(0, 0), b), 0);
        p.mixInTrackTime = 0.5 + 0.02;
        assertEquals(-0.06, Planner.beatGap(p, beats(0, 0), b), 1e-4);
    }

    private static KickLock.Side noise(int seed) {
        Random r = new Random(seed);
        float[] x = new float[40 * SR];
        for (int i = 0; i < x.length; i++) x[i] = r.nextFloat() * 2 - 1;
        return KickLock.kickSource(new float[][]{x}, SR, 0, 0, 40);
    }

    private static KickLock.Side kicks(double offset) {
        float[] x = new float[40 * SR];
        for (double k = offset; k < 40; k += 0.5) {
            int a = (int) Math.round(k * SR);
            for (int i = 0; i < SR / 5 && a + i < x.length; i++) x[a + i] += (float) (0.8 * Math.sin(2 * Math.PI * 60 * i / SR) * Math.exp(-i / (0.05 * SR)));
        }
        return KickLock.kickSource(new float[][]{x}, SR, 0, 0, 40);
    }

    @Test
    public void theBeatsDecideOnlyWhereTheKicksCannot() {
        Planner.Plan p = blend();
        assertNotNull("nothing to compare", KickLock.kickLock(p, noise(1), noise(2)).none);
        p.beatGap = 0.07;
        KickLock.Result r = KickLock.kickLock(p, noise(1), noise(2));
        assertNull(r.toString(), r.none);
        assertEquals(0.07, r.shift, 0);
        assertTrue(r.beats);
        assertNotNull("kicks in line stay", KickLock.kickLock(p, kicks(0), kicks(0)).none);
        assertEquals("the kicks' own move", 0.03, KickLock.kickLock(p, kicks(0), kicks(0.03)).shift, 0.004);
        p.windowIn = true;
        r = KickLock.kickLock(p, noise(1), noise(2));
        assertNotNull("placed in the editor", r.none);
        assertTrue(Double.isNaN(r.shift));
    }
}
