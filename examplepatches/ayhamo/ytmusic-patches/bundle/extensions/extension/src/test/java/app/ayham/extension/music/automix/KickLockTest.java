package app.ayham.extension.music.automix;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Random;

import org.junit.Test;

public class KickLockTest {
    private static final int SR = 44100;

    /** 40 s of a 60 Hz kick (50 ms decay) every [beat] s from [offset]. */
    private static float[][] kicks(double beat, double offset) {
        return kicks(beat, offset, SR);
    }

    private static float[][] kicks(double beat, double offset, int SR) {
        float[] x = new float[40 * SR];
        for (double k = offset; k < 40; k += beat) {
            int a = (int) Math.round(k * SR);
            for (int i = 0; i < SR / 5 && a + i < x.length; i++) {
                double t = i / (double) SR;
                x[a + i] += (float) (0.8 * Math.sin(2 * Math.PI * 60 * t) * Math.exp(-t / 0.05));
            }
        }
        return new float[][]{x, x};
    }

    private static Planner.Plan blend(double beat) {
        Planner.Plan p = new Planner.Plan();
        p.style = "blend";
        p.beatSec = beat;
        p.mixOutTrackTime = 20;
        p.mixInTrackTime = 10;
        p.durationSec = 8;
        p.rate = 1;
        p.outRate = 1;
        return p;
    }

    @Test
    public void lateKickMovesTheCueOn() {
        KickLock.Side out = KickLock.kickSource(kicks(0.5, 0), SR, 0, 0, 40);
        KickLock.Side in = KickLock.kickSource(kicks(0.5, 0.03), SR, 0, 0, 40);
        KickLock.Result r = KickLock.kickLock(blend(0.5), out, in);
        assertNotNull(r);
        assertNull(r.toString(), r.none);
        assertEquals(r.toString(), 0.03, r.shift, 0.004);
    }

    @Test
    public void songsOf44And48kHzLockToo() {
        for (int[] r : new int[][]{{44100, 48000}, {48000, 44100}, {48000, 48000}}) {
            KickLock.Result k = KickLock.kickLock(blend(0.5), KickLock.kickSource(kicks(0.5, 0, r[0]), r[0], 0, 0, 40),
                    KickLock.kickSource(kicks(0.5, 0.03, r[1]), r[1], 0, 0, 40));
            assertNull(r[0] + " into " + r[1] + ": " + k, k.none);
            assertEquals(r[0] + " into " + r[1] + ": " + k, 0.03, k.shift, 0.002);
        }
    }

    @Test
    public void aMixInPlacedInTheEditorIsNotShifted() {
        // a late kick would move the cue, but the user placed the mix-in: it stays where they put it
        KickLock.Side out = KickLock.kickSource(kicks(0.5, 0), SR, 0, 0, 40);
        KickLock.Side in = KickLock.kickSource(kicks(0.5, 0.03), SR, 0, 0, 40);
        Planner.Plan p = blend(0.5);
        p.windowIn = true;
        KickLock.Result r = KickLock.kickLock(p, out, in);
        assertNotNull(r);
        assertEquals("the mix-in was placed in the editor", r.none);
        assertTrue(Double.isNaN(r.shift));
        assertFalse(Planner.kickLockAllowed(p));
    }

    @Test
    public void kicksInLineStayPut() {
        KickLock.Side out = KickLock.kickSource(kicks(0.5, 0), SR, 0, 0, 40);
        KickLock.Side in = KickLock.kickSource(kicks(0.5, 0), SR, 0, 0, 40);
        KickLock.Result r = KickLock.kickLock(blend(0.5), out, in);
        assertNotNull(r.toString(), r.none);
        assertTrue(Double.isNaN(r.shift));
    }

    @Test
    public void glideStepsKeepBothSongsOnTheBeat() {
        Planner.GlideSteps g = Planner.glideSteps(0.94, 16, 0.6);
        // the playing song starts near its own speed and ends near the next one's; the next ends near x1
        assertEquals(Math.pow(0.94, 0.5 / 16), g.outRate[0], 1e-12);
        assertEquals(Math.pow(0.94, -0.5 / 16), g.inRate[15], 1e-12);
        for (int k = 0; k < 16; k++) {
            // each output beat holds one beat of each song
            assertEquals(0.6, g.dur[k] * g.outRate[k], 1e-12);
            assertEquals(0.6 / 0.94, g.dur[k] * g.inRate[k], 1e-12);
        }
    }

    @Test
    public void glideBlendOnBothDecks() {
        Planner.Plan p = blend(0.6);
        p.bars = 4;
        p.bpm = 100;
        p.glide = new Planner.Glide(0.94, 16, 0.6);
        Planner.GlideSteps g = Planner.glideSteps(0.94, 16, 0.6);
        p.durationSec = g.total;
        p.rate = g.inRate[0];
        Mix m = Mix.blend(p, "a", "b", 200);
        // both decks step once per beat: one beat of each song per output beat, the next ending at x1
        for (int k = 0; k < 16; k++) {
            double t = m.t0 + g.at[k] + g.dur[k] / 2;
            assertEquals(g.outRate[k], m.out.rateAt(t), 1e-9);
            assertEquals(g.inRate[k], m.in.rateAt(t), 1e-9);
        }
        assertEquals(1, m.in.rateAt(m.t0 + g.total + 0.2), 1e-9);
        assertEquals(20 + 16 * 0.6, m.out.trackAt(m.t0 + g.total), 1e-9);
        assertEquals(10 + 16 * 0.6 / 0.94, m.in.trackAt(m.t0 + g.total), 1e-9);
    }

    /** The weaker the match, the more it has to gain. */
    @Test
    public void whenTheKickLockMoves() {
        assertTrue(KickLock.moves(0.5, 0.2));
        assertTrue(KickLock.moves(0.488, 0.48));
        assertTrue(KickLock.moves(0.35, 0.35));
        assertFalse(KickLock.moves(0.45, 0.24));
        assertFalse(KickLock.moves(0.34, 0.6));
        assertFalse(KickLock.moves(0.9, 0.19));
    }

    @Test
    public void keysOnV2Table() {
        assertEquals(1, Planner.keyRelationship(Planner.parsedKey("A minor"), Planner.parsedKey("a MINOR")), 0);
        assertEquals(0.95, Planner.keyRelationship(Planner.parsedKey("C major"), Planner.parsedKey("A minor")), 0);
        assertEquals(0, Planner.keyRelationship(Planner.parsedKey("C major"), Planner.parsedKey("F# major")), 0);
        assertEquals(0.3, Planner.keyRelationship(Planner.parsedKey("Db major"), Planner.parsedKey("D major")), 0);
        assertNull(Planner.parsedKey("H major"));
    }

    @Test
    public void keyNamesAreRead() {
        assertArrayEquals(new int[]{1, 1}, Planner.parsedKey("C\u266F minor"));
        assertArrayEquals(new int[]{1, 0}, Planner.parsedKey("D\u266D major"));
        assertArrayEquals(new int[]{9, 1}, Planner.parsedKey("  a MINOR "));
        assertNull("only one sharp is read", Planner.parsedKey("C\u266F\u266F major"));
        assertNull(Planner.parsedKey(null));
    }

    private static float[] noise(Random r, int n) {
        float[] x = new float[n];
        for (int i = 0; i < n; i++) x[i] = r.nextFloat() * 2 - 1;
        return x;
    }

    @Test
    public void filteringInPlaceGivesTheSameSamples() {
        for (boolean lowpass : new boolean[]{true, false}) {
            float[] x = noise(new Random(1), 20000), before = x.clone();
            float[] y = KickLock.biquad(x, lowpass, 400, SR);
            assertArrayEquals("the input stays as it was", before, x, 0f);
            KickLock.biquad(x, x, lowpass, 400, SR);
            assertArrayEquals(y, x, 0f);
        }
    }

    @Test
    public void kickSourceIsTheDownmixFilteredTwice() {
        Random r = new Random(2);
        float[][] c = {noise(r, 3 * SR), noise(r, 3 * SR)};
        int a = SR / 2, n = 2 * SR;
        float[] mono = new float[n];
        for (float[] ch : c) for (int i = 0; i < n; i++) mono[i] = (float) (mono[i] + (double) ch[a + i] / 2);
        float[] low = KickLock.biquad(KickLock.biquad(mono, true, 400, SR), true, 400, SR);
        KickLock.Side s = KickLock.kickSource(c, SR, 0, 0.5, 2.5);
        float[] want = new float[n / 14];   // (44.1 kHz kept every 14 samples)
        for (int i = 0; i < want.length; i++) want[i] = low[i * 14];
        assertArrayEquals(want, s.data, 0f);
    }

    private static KickLock.Result lock(double shift, double late) {
        Planner.Plan p = blend(0.5);
        p.beatShift = shift;
        return KickLock.kickLock(p, KickLock.kickSource(kicks(0.5, 0), SR, 0, 0, 40), KickLock.kickSource(kicks(0.5, (late + 0.5) % 0.5), SR, 0, 0, 40));
    }

    @Test
    public void beatsFarOffTheGridAreFollowedWhereTheKicksAgree() {
        for (double late : new double[]{0.15, -0.12, 0.2}) {
            assertNotNull(late + " s: too far for the kicks alone", lock(0, late).none);
            KickLock.Result k = lock(late + 0.01, late);
            assertNull(k.toString(), k.none);
            assertEquals(k.toString(), late, k.shift, 0.004);
            assertTrue(k.beats);
            assertNotNull("a wrong hint", lock(late > 0 ? late - 0.25 : late + 0.25, late).none);
        }
        assertEquals("kicks 20 ms apart keep their own fix", 0.02, lock(0.15, 0.02).shift, 0.004);
    }
}
