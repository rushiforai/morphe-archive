package app.ayham.extension.music.automix;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;

import org.junit.Test;

/**
 * Spotify's bass band (editor.md §3 "The bass band", the extension's 9834354 and bb7cefe): the knob to
 * dB, the three filters' gains, the presets' bass, drawings, the import, and the decks playing it.
 */
public class BassBandTest {
    private static final double SR = Engine.SR;

    @Test
    public void theKnobAsDb() {
        // 0 out, 0.5 flat, 1 +6.02 dB; gain (y / 0.5)^1.5 below, y / 0.5 above
        assertEquals(-54, MixOverride.bassDbOfY(0), 0);
        assertEquals(0, MixOverride.bassDbOfY(0.5), 0);
        assertEquals(6.02, MixOverride.bassDbOfY(1), 0.01);
        assertEquals(-9.031, MixOverride.bassDbOfY(0.25), 0.01);
        assertEquals(3.522, MixOverride.bassDbOfY(0.75), 0.01);
        assertEquals(-54, MixOverride.bassDbOfY(0.0001), 0);
        assertEquals(-54, MixOverride.bassDbOfY(Double.NaN), 0);
        for (double y : new double[]{0.01, 0.1, 0.3, 0.5, 0.6, 0.9, 1}) assertEquals(y, MixOverride.yOfBassDb(MixOverride.bassDbOfY(y)), 1e-9);
        assertEquals(0, MixOverride.yOfBassDb(-54), 0);
        assertEquals(1, MixOverride.yOfBassDb(20), 0);
        assertEquals(-54, MixOverride.BASS_KILL_DB, 0);
        assertEquals(20 * Math.log10(2), MixOverride.BASS_BOOST_DB, 0);
    }

    @Test
    public void theStagesFromTheFittedTable() {
        // 0 dB exactly transparent; the fitted depths; interpolated between; held past the ends
        assertArrayEquals(new double[]{0, 0, 0}, MixOverride.bassStages(0), 0);
        assertArrayEquals(new double[]{-56.06, 20.94, -2.13}, MixOverride.bassStages(-54), 0);
        assertArrayEquals(new double[]{-56.06, 20.94, -2.13}, MixOverride.bassStages(-100), 0);
        assertArrayEquals(new double[]{-52.965, 18.855, -2.035}, MixOverride.bassStages(-51), 1e-9);
        assertArrayEquals(new double[]{-18.28, 1.26, -0.2}, MixOverride.bassStages(-18), 1e-12);
        assertEquals(5.91, MixOverride.bassStages(MixOverride.BASS_BOOST_DB)[0], 1e-9);
        assertArrayEquals(new double[]{5.91, 1.25, -0.25}, MixOverride.bassStages(9), 0);
        assertEquals(18, MixOverride.BASS_STAGES.length);
        assertEquals(309, MixOverride.BASS_PEAK_HZ, 0);
        assertEquals(0.585, MixOverride.BASS_PEAK_Q, 0);
        assertEquals(1475, MixOverride.BASS_DIP_HZ, 0);
        assertEquals(0.85, MixOverride.BASS_DIP_Q, 0);
    }

    private static Curves eq(String e) {
        return MixOverride.presetCurves(MixOverride.fromJson(Json.parse(
                "{\"preset\":\"custom\",\"lanes\":{\"volume\":\"crossfade\",\"eq\":\"" + e + "\",\"effect\":\"none\"}}")), 16, 0.5);
    }

    /** The points within the plan's 6-place rounding. */
    private static void near(double[][] want, double[][] got) {
        assertEquals(want.length, got.length);
        for (int i = 0; i < want.length; i++) assertArrayEquals(want[i], got[i], 1e-6);
    }

    @Test
    public void thePresetsTakeTheBandOut() {
        // Start over the first beat, End over the last (0.5 s beats, 16 s); Center at the middle. Each ramp moves
        // the EQ knob in a straight line (17 points through bassDbOfY: -9 dB at its middle, out at its end; editor.md §3)
        near(MixOverride.down(7.75, 8.25), eq("centerBassSwap").out.get("bassDb"));
        assertEquals(-9.0309, eq("centerBassSwap").out.get("bassDb")[8][1], 1e-4);
        near(MixOverride.down(0, 0.5), eq("startBassSwap").out.get("bassDb"));
        near(MixOverride.up(0, 0.5), eq("startBassSwap").in.get("bassDb"));
        near(MixOverride.down(15.5, 16), eq("endBassSwap").out.get("bassDb"));
        double[][] endIn = eq("endBassSwap").in.get("bassDb");
        assertArrayEquals(new double[]{0, -54}, endIn[0], 0);
        assertArrayEquals(new double[]{16, 0}, endIn[endIn.length - 1], 1e-9);
        // Quick bass cut: A's bass untouched, B's out for the window and in over its last beat (Spotify's)
        assertNull(eq("quickBassCut").out.get("bassDb"));
        near(eq("endBassSwap").in.get("bassDb"), eq("quickBassCut").in.get("bassDb"));
        // 3-band fade: A's highs and mids set on the knob to sound as Spotify's (measured 2026-12-11), B's in by the centre
        near(new double[][]{{0, 0}, {4.8, -6}, {8, -12}, {11.2, -18}, {16, -20}}, eq("threeBandFade").out.get("highDb"));
        near(new double[][]{{0, 0}, {3.2, -2}, {8, -6}, {11.2, -10.5}, {16, -15}}, eq("threeBandFade").out.get("midDb"));
        assertArrayEquals(new double[][]{{0, -18}, {8, 0}}, eq("threeBandFade").in.get("midDb"));
        // Auto's own swap unchanged: the planner's -18 dB on the shelf alone
        assertEquals(-18, Planner.BASS_CUT_DB, 0);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void aDrawingsBassRunsFromTheKillToTheBoost() {
        Object d = MixOverride.normalizeDrawing("eq", Json.parse(
                "{\"unit\":\"beat\",\"out\":{\"bass\":[[0,-80],[4,9]],\"high\":[[0,-30]]},\"in\":{}}"));
        MixOverride.Drawing dr = (MixOverride.Drawing) d;
        assertArrayEquals(new double[][]{{0, -54}, {4, 6.021}}, dr.out.get("bass"));
        assertArrayEquals(new double[][]{{0, -18}}, dr.out.get("high"));
        // the editor's heights: the knob
        assertEquals(0.5, DrawEdit.norm("bassDb", 0), 1e-9);
        assertEquals(-54, DrawEdit.value("bassDb", 0), 0);
    }

    private static String track(String id) {
        return "{\"uri\":\"spotify:track:" + id + "\",\"title\":\"" + id + "\",\"artists\":[\"X\"],\"durationMs\":300000,\"youtubeVideoId\":\"" + id + "\"}";
    }

    private static MixFile.Read read(String mix) {
        return MixFile.read("{\"format\":\"spotify-mix-export\",\"version\":3,\"playlist\":{\"name\":\"T\",\"tracks\":[]},\"mixes\":[" + mix + "]}");
    }

    private static MixOverride.Drawing eqOf(MixFile.Read r) {
        assertNull(r.refused);
        assertEquals(1, r.mixes.size());
        return r.mixes.get(0).override.drawn[1];
    }

    @Test
    public void anImportedLowKnobUsesTheMeasuredMapping() {
        // y 0.5 held for 8 beats, then down to 0 over 8: the slope in 8 steps (not a line in dB)
        MixOverride.Drawing d = eqOf(read("{\"index\":1,\"from\":" + track("rCwSRV7P6hY") + ",\"to\":" + track("0X3Y2m9wj5c")
                + ",\"fromStartMs\":100000,\"durationMs\":8000,\"bars\":4,\"fromBpm\":120,\"style\":{\"volume\":7,\"eq\":4,\"filter\":0},"
                + "\"curves\":{\"eq\":{\"from\":{\"low\":[{\"start\":0,\"end\":1,\"points\":[[0,0.5],[0.5,0.5],[1,0]]}]}}}}"));
        double[][] bass = d.out.get("bass");
        assertEquals(10, bass.length);
        assertArrayEquals(new double[]{0, 0}, bass[0], 0);
        assertArrayEquals(new double[]{8, 0}, bass[1], 0);
        // y 0.25 at beat 12: (0.25 / 0.5)^1.5, -9.03 dB
        assertArrayEquals(new double[]{12, -9.031}, bass[5], 0);
        assertArrayEquals(new double[]{16, -54}, bass[9], 0);
        // a low knob that only boosts is kept (it was left out as "never below 0 dB")
        MixOverride.Drawing up = eqOf(read("{\"index\":1,\"from\":" + track("rCwSRV7P6hY") + ",\"to\":" + track("0X3Y2m9wj5c")
                + ",\"fromStartMs\":100000,\"durationMs\":8000,\"bars\":4,\"fromBpm\":120,\"style\":{\"volume\":7,\"eq\":4,\"filter\":0},"
                + "\"curves\":{\"eq\":{\"from\":{\"low\":[{\"start\":0,\"end\":1,\"points\":[[0,0.5],[1,1]]}]}}}}"));
        double[][] b = up.out.get("bass");
        assertArrayEquals(new double[]{16, 6.021}, b[b.length - 1], 0);
    }

    /** bb7cefe: a segment with start == end is an instant jump, kept as two points at one x (Feel This Moment -> Domino). */
    @Test
    @SuppressWarnings("unchecked")
    public void anInstantJumpStaysAJump() {
        // the DJ club Mixes export's own curves for this pair (16 bars, End bass swap)
        String eq = "{\"from\":{\"low\":[{\"start\":0,\"end\":0.5,\"points\":[[0,0.5],[1,0.5]]},{\"start\":0.5,\"end\":0.5,\"points\":[[0,0.5],[1,0]]},"
                + "{\"start\":0.5,\"end\":1,\"points\":[[0,0],[0.333333,0],[0.666667,0],[1,0]]}]},"
                + "\"to\":{\"low\":[{\"start\":0,\"end\":0.40625,\"points\":[[0,0],[1,0]]},{\"start\":0.40625,\"end\":0.5,\"points\":[[0,0],[1,1]]},"
                + "{\"start\":0.5,\"end\":1,\"points\":[[0,1],[0.333333,1],[0.666667,0.5],[1,0.5]]}]}}";
        MixOverride.Drawing d = eqOf(read("{\"index\":1,\"from\":" + track("0YYWgKTgAQw") + ",\"to\":" + track("FMtgC9lYt2w")
                + ",\"fromStartMs\":197250,\"toStartMs\":52778,\"durationMs\":28560,\"bars\":16,\"fromBpm\":134.453781,"
                + "\"style\":{\"basePresetId\":10,\"eq\":10,\"eqName\":\"End bass swap\",\"filter\":10,\"looping\":0},\"curves\":{\"eq\":" + eq + "}}"));
        double[][] out = d.out.get("bass"), in = d.in.get("bass");
        // A: flat to beat 32, then out at once and held (before: [32, -1.74] then a 4-beat ramp to -54)
        assertArrayEquals(new double[][]{{0, 0}, {32, 0}, {32, -54}}, Arrays.copyOf(out, 3));
        for (int i = 2; i < out.length; i++) assertEquals(Arrays.deepToString(out), -54, out[i][1], 0);
        // B: out to beat 26, the knob up to 1 (+6.02 dB) by beat 32, then the Bezier back to flat
        assertArrayEquals(new double[][]{{0, -54}, {26, -54}}, Arrays.copyOf(in, 2));
        boolean at32 = false;
        for (double[] p : in) if (p[0] == 32 && !at32) {
            assertEquals(6.021, p[1], 0);
            at32 = true;
        }
        assertTrue(at32);
        assertArrayEquals(new double[]{64, 0}, in[in.length - 1], 0);
        // every drawing as saved keeps all its points: never three at one x
        for (double[][] pts : new double[][][]{out, in}) {
            StringBuilder j = new StringBuilder("{\"unit\":\"beat\",\"out\":{\"bass\":[");
            for (int i = 0; i < pts.length; i++) j.append(i > 0 ? "," : "").append('[').append(pts[i][0]).append(',').append(pts[i][1]).append(']');
            MixOverride.Drawing again = (MixOverride.Drawing) MixOverride.normalizeDrawing("eq", Json.parse(j.append("]},\"in\":{}}").toString()));
            assertArrayEquals(pts, again.out.get("bass"));
            for (int i = 2; i < pts.length; i++) assertFalse(pts[i - 1][0] == pts[i][0] && pts[i - 2][0] == pts[i][0]);
        }
    }

    // ---- the decks: the shelf and its two peaks ----

    /** A stereo sine of [hz] through one deck's chain for [sec] seconds; the rms of its last half. */
    private static double through(Mix.Deck d, double hz, double sec) {
        Biquad[] f = Engine.chain();
        double[] band = {Double.NaN, 0, 0, 0, 0};
        int blocks = (int) Math.ceil(sec * SR / Engine.BLOCK);
        float[] buf = new float[Engine.BLOCK * 2];
        double sum = 0;
        int n = 0;
        for (int b = 0; b < blocks; b++) {
            long frame = (long) b * Engine.BLOCK;
            for (int i = 0; i < Engine.BLOCK; i++) {
                float v = (float) (0.5 * Math.sin(2 * Math.PI * hz * (frame + i) / SR));
                buf[2 * i] = v;
                buf[2 * i + 1] = v;
            }
            Engine.shape(d, f, buf, frame, false, band);
            if (b >= blocks / 2) for (int i = 0; i < Engine.BLOCK; i++) {
                sum += buf[2 * i] * buf[2 * i];
                n++;
            }
        }
        return Math.sqrt(sum / n);
    }

    private static Mix.Deck deck(boolean band, double db) {
        Mix.Deck d = new Mix.Deck();
        d.gain.set(1, 0);
        d.lowDb.set(db, 0);
        d.bassBand = band;
        return d;
    }

    @Test
    public void theKillPlaysAsSpotifysCut() {
        // within 2.5 dB of Spotify's measured cut (5 at 85 Hz), against the same deck at rest
        double[][] spotify = {{85, -45}, {120, -33}, {170, -20}, {240, -10}, {340, -3.4}, {480, -1}};
        for (double[] s : spotify) {
            double cut = 20 * Math.log10(through(deck(true, -54), s[0], 1) / through(deck(true, 0), s[0], 1));
            assertEquals(s[0] + " Hz", s[1], cut, s[0] == 85 ? 5 : 2.5);
        }
        // the mids and highs within 0.6 dB of flat while the bass is out
        for (double hz : new double[]{1000, 2000, 3000, 6000, 12000}) {
            double cut = 20 * Math.log10(through(deck(true, -54), hz, 0.5) / through(deck(true, 0), hz, 0.5));
            assertTrue(hz + " Hz: " + cut, Math.abs(cut) < 0.6);
        }
        // Auto's swap (the shelf alone) at -18 dB is only the shelf's: 85 Hz about -17 dB, not the band out
        double shelf = 20 * Math.log10(through(deck(false, -18), 85, 1) / through(deck(false, 0), 85, 1));
        assertEquals(-17, shelf, 1.5);
    }

    @Test
    public void atRestTheBandChangesNothing() {
        // all three gains 0 dB: the deck plays as the shelf alone at 0 dB
        Biquad[] f = Engine.chain(), g = Engine.chain();
        double[] band = {Double.NaN, 0, 0, 0, 0}, none = band.clone();
        float[] a = new float[Engine.BLOCK * 2], b = new float[Engine.BLOCK * 2];
        java.util.Random r = new java.util.Random(7);
        for (int k = 0; k < 20; k++) {
            for (int i = 0; i < a.length; i++) a[i] = b[i] = (float) (r.nextDouble() * 2 - 1);
            Engine.shape(deck(true, 0), f, a, (long) k * Engine.BLOCK, false, band);
            Engine.shape(deck(false, 0), g, b, (long) k * Engine.BLOCK, false, none);
            for (int i = 0; i < a.length; i++) assertEquals(b[i], a[i], 1e-6);
        }
        assertArrayEquals(new double[]{0, 0, 0, 0}, Arrays.copyOf(band, 4), 0);
    }

    private static Planner.Plan plan(Planner.Settings s, Analysis a, Analysis b, MixOverride ov) {
        return Planner.plan(s, "a", "b", a, b, a.durationSec, 60, 60 + PlannerTest.EARLIEST_LEAD, null, ov);
    }

    @Test
    public void aPresetMixPlaysTheBandAndAutoTheShelf() {
        Planner.Settings s = new Planner.Settings();
        s.version = 3;
        Analysis a = PlannerTest.song("a", 120, 200, 0.9), b = PlannerTest.song("b", 120, 180, 0.9);
        Planner.Plan wave = plan(s, a, b, MixOverride.fromJson(Json.parse("{\"preset\":\"wave\"}")));
        Mix m = Mix.blend(wave, "a", "b", 200);
        assertTrue(m.out.bassBand && m.in.bassBand);
        assertEquals(-54, m.out.lowDb.at(m.t0 + m.D - 0.1), 1e-9);
        Planner.Plan auto = plan(s, a, b, null);
        Mix ma = Mix.blend(auto, "a", "b", 200);
        assertFalse(ma.out.bassBand || ma.in.bassBand);
    }
}
