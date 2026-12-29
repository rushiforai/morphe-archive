package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.Test;

/**
 * The extension's 262468f (thebigbasel reels, 2026-12-14) on the phone: B's cue jumps (mix-file.md
 * rule 2, override cues.in, plan cuesIn), a looped A to the window's end (editor.md §13 rule 4), the
 * saved bars at A's playlist speed (spotify-mixes.md rule 10) and the missed takeover's line. The
 * cases of test_automix_plan.mjs and automix_engine_audit_tests.mjs the phone has the logic for.
 */
public class CueJumpsTest {
    private static final String A = "rCwSRV7P6hY", B = "0X3Y2m9wj5c";

    @SuppressWarnings("unchecked")
    private static MixOverride ov(String json) {
        return MixOverride.fromJson((Map<String, Object>) Json.parse(json));
    }

    /** test_automix_plan.mjs song(): conf 1, the downbeat at 0.4 s, no intro. */
    private static Analysis song(String id, double bpm, double dur) {
        Analysis a = PlannerTest.song(id, bpm, dur, 1);
        a.firstDownbeatSec = 0.4;
        a.tailGrid.firstDownbeatSec = 0.4;
        a.introEndSec = 0;
        return a;
    }

    private static final String LANES = "\"preset\":\"custom\",\"bars\":8,\"lanes\":{\"volume\":\"overlap\",\"eq\":\"none\",\"effect\":\"none\"}";
    /** Ya Tabtab > Bel Bont: B's line from 145.8 s loops 1.714 s for 13 s, then B jumps to 37 s. */
    private static final String SAVED = "{\"v\":1," + LANES + ",\"window\":{\"out\":{\"sec\":54.1},\"in\":{\"sec\":145.8}},"
            + "\"cues\":{\"in\":[[13,37,4],[0.5,145.8,1.7144],[0.52,3],[200,1],[\"x\",2]]}}";

    private static String cues(double[][] c) {
        return c == null ? "null" : Json.write(cueList(c));
    }

    private static Object cueList(double[][] c) {
        java.util.List<Object> l = new java.util.ArrayList<>();
        for (double[] q : c) {
            java.util.List<Object> r = new java.util.ArrayList<>();
            for (double v : q) r.add(MixFile.jsNumber(v));
            l.add(r);
        }
        return l;
    }

    @Test
    public void keptInTimeOrderFiftyMsApartTheLastNotLooping() {
        MixOverride o = ov(SAVED);
        assertEquals("[[\"0.5\",\"145.8\",\"1.714\"],[\"13\",\"37\"]]", cues(o.cuesIn));
        // none left: nothing saved, and an empty list is none
        assertNull(ov("{\"v\":1,\"preset\":\"rise\",\"cues\":{\"in\":[]}}").cuesIn);
        assertNull(ov("{\"v\":1,\"cues\":{\"in\":[[0.01,3],[121,4],[3,-1],[3,3601]]}}"));
        // cues alone are an edit (the PC's Object.keys(n).length)
        assertNotNull(ov("{\"v\":1,\"cues\":{\"in\":[[3,4]]}}"));
        // a loop mix plays none (rule 2: not the loop preset)
        assertNull(ov("{\"v\":1,\"preset\":\"loop\",\"cues\":{\"in\":[[3,4]]}}").cuesIn);
        // at most 16; a loop over 16 s or under 50 ms is no loop
        StringBuilder many = new StringBuilder();
        for (int i = 1; i <= 20; i++) many.append(i > 1 ? "," : "").append("[").append(i).append(",").append(i).append(",2]");
        MixOverride m = ov("{\"v\":1,\"cues\":{\"in\":[" + many + "]}}");
        assertEquals(16, m.cuesIn.length);
        assertEquals(2, m.cuesIn[15].length);
        assertEquals(2, ov("{\"v\":1,\"cues\":{\"in\":[[1,2,17],[2,3]]}}").cuesIn[0].length);
        assertEquals(2, ov("{\"v\":1,\"cues\":{\"in\":[[1,2,0.04],[2,3]]}}").cuesIn[0].length);
    }

    @Test
    public void anEditKeepsThemAndAChangeIsListed() {
        MixOverride o = ov(SAVED);
        // an edit in the editor (a copy of the saved override with the change) keeps them
        MixOverride edit = o.copy();
        edit.bars = 16;
        assertEquals(cues(o.cuesIn), cues(MixOverride.normalize(edit).cuesIn));
        // a change of cues is a change: listed when a file replaces the saved mix
        MixOverride was = o.copy();
        was.cuesIn = null;
        List<String> ch = MixFile.changes(was, o);
        assertTrue(String.valueOf(ch), ch.contains("B cues: none → 0.5 s: B 145.8 s looping 1.714 s, 13 s: B 37 s"));
        assertTrue(!MixFile.same(was, o));
        assertTrue(MixFile.same(o, o.copy()));
        // a mix file carries them, and reads them back the same
        String file = MixFile.text(MixFile.write(Collections.singletonList(new MixFile.Mix(new MixFile.Song(A, null, null), new MixFile.Song(B, null, null), o))));
        assertTrue(file, file.contains("\"cues\""));
        assertTrue(MixFile.same(o, MixFile.read(file).mixes.get(0).override));
    }

    private static Planner.Plan go(MixOverride pick) {
        return Planner.plan(new Planner.Settings(), "a", "b", song("a", 140, 263), song("b", 140, 202), 263, 20, 24.5, null, pick, 1, 1);
    }

    private static MixOverride synced(String cuesJson) {
        MixOverride o = ov(SAVED);
        o.beatMatch = "sync";
        o.gridBpm = 140;
        o.cuesIn = cuesJson == null ? null : ov("{\"v\":1,\"cues\":{\"in\":" + cuesJson + "}}").cuesIn;
        return o;
    }

    @Test
    public void aPlainBlendCarriesThemOnesPastTheEndLeftOut() {
        Planner.Plan p = go(synced("[[0.5,145.8,1.714],[13,37],[40,90]]"));
        assertEquals("blend", p.style);
        assertTrue(String.valueOf(p.durationSec), p.durationSec > 13.1 && p.durationSec < 40);
        assertEquals("[[\"0.5\",\"145.8\",\"1.714\"],[\"13\",\"37\"]]", cues(p.cuesIn));
        assertTrue(String.valueOf(p.warnings), p.warnings.stream().anyMatch(w -> w.contains("1 of B's cue jumps lie outside the mix")));
        // no cues: nothing new on the plan
        assertNull(go(synced(null)).cuesIn);
        assertNull(go(null).cuesIn);
        // a crossfade (beat match off) plays them too (2026-12-22)
        MixOverride off = synced("[[3,40]]");
        off.beatMatch = "off";
        Planner.Plan x = go(off);
        assertEquals("crossfade", x.style);
        assertEquals("[[\"3\",\"40\"]]", cues(x.cuesIn));
        Mix xm = Mix.blend(x, "a", "b", 263);
        assertEquals(40.5, xm.in.trackAt(xm.t0 + 3.5), 1e-6);
        // a cue at or before B's late entry is left out; the last kept loses its loop
        MixOverride late = synced("[[1,50,2],[4,60,2],[6,70]]");
        late.in.delaySec = 1;
        Planner.Plan l = go(late);
        assertEquals("[[\"4\",\"60\",\"2\"],[\"6\",\"70\"]]", cues(l.cuesIn));
        MixOverride cut = synced("[[4,60,2],[40,70]]");
        assertEquals("[[\"4\",\"60\"]]", cues(go(cut).cuesIn));
    }

    private static final String SAVED_A = "{\"v\":1," + LANES + ",\"window\":{\"out\":{\"sec\":60}},"
            + "\"cues\":{\"out\":[[3,52.94,1.7144],[0,54.22,0.4286],[3.01,9],[-1,5]]}}";

    /** A's cue jumps (test_automix_plan.mjs, 2026-12-22): from 0 s on, the last one still looping. */
    @Test
    public void asJumpsAreSavedListedAndPlanned() {
        MixOverride o = ov(SAVED_A);
        String kept = "[[\"0\",\"54.22\",\"0.429\"],[\"3\",\"52.94\",\"1.714\"]]";
        assertEquals(kept, cues(o.cuesOut));
        assertNull(o.cuesIn);
        assertEquals("{\"out\":[[0,54.22,0.429],[3,52.94,1.714]]}", Json.write(o.toJson().get("cues")));
        MixOverride both = o.copy();
        both.cuesIn = new double[][]{{5, 30, 2}};
        assertEquals("{\"out\":[[0,54.22,0.429],[3,52.94,1.714]],\"in\":[[5,30]]}", Json.write(MixOverride.normalize(both).toJson().get("cues")));
        // A's alone are an edit; a loop mix plays none
        assertNotNull(ov("{\"v\":1,\"cues\":{\"out\":[[0,4]]}}"));
        assertNull(ov("{\"v\":1,\"preset\":\"loop\",\"cues\":{\"out\":[[0,4]]}}").cuesOut);
        MixOverride was = o.copy();
        was.cuesOut = null;
        List<String> ch = MixFile.changes(was, o);
        assertTrue(String.valueOf(ch), ch.contains("A cues: none → 0 s: A 54.22 s looping 0.429 s, 3 s: A 52.94 s looping 1.714 s"));
        assertTrue(!MixFile.same(was, o));

        MixOverride sync = o.copy();
        sync.beatMatch = "sync";
        sync.gridBpm = 140;
        sync.cuesOut = new double[][]{o.cuesOut[0], o.cuesOut[1], {90, 3}};
        Planner.Plan p = go(sync);
        assertEquals("blend", p.style);
        assertEquals(kept, cues(p.cuesOut));
        assertNull(p.cuesIn);
        assertTrue(String.valueOf(p.warnings), p.warnings.stream().anyMatch(w -> w.contains("1 of A's cue jumps lie outside the mix")));
        MixOverride off = o.copy();
        off.beatMatch = "off";
        off.gridBpm = 140;
        Planner.Plan x = go(off);
        assertEquals("crossfade", x.style);
        assertEquals(kept, cues(x.cuesOut));
        assertNull(go(null).cuesOut);
    }

    private static Mix outMix(double[][] cues, double loopSec, double rate, double mixOut, double D) {
        Planner.Plan p = go(synced(null)).copy();
        p.mixOutTrackTime = mixOut;
        p.durationSec = D;
        p.outRate = rate;
        p.loopSec = loopSec;
        p.cuesOut = cues;
        p.curves = MixOverride.presetCurves(ov(SAVED), D, p.beatSec);
        p.preset = "custom";
        return Mix.blend(p, "a", "b", 263);
    }

    @Test
    public void asDeckJumps() {
        Mix m = outMix(new double[][]{{4, 90, 0.5}, {6, 90, 0.25}, {7, 40}}, 0, 1.03, 100, 8);
        // straight on before the first jump, as without any
        assertEquals(m.takeoverSong, m.out.trackAt(0), 1e-9);
        assertEquals(100 + 3.9 * 1.03, m.out.trackAt(m.t0 + 3.9), 1e-6);
        // the loop is A's own seconds, played at the mix's rate
        for (double t = 4.01; t < 6; t += 0.13) assertEquals(90 + (t - 4) * 1.03 % 0.5, m.out.trackAt(m.t0 + t), 1e-6);
        for (double t = 6.01; t < 7; t += 0.13) assertEquals(90 + (t - 6) * 1.03 % 0.25, m.out.trackAt(m.t0 + t), 1e-6);
        assertEquals(40 + 0.5 * 1.03, m.out.trackAt(m.t0 + 7.5), 1e-6);
        // a Looping lane plays up to the first jump, and not at all when that is at the mix's start
        Mix l = outMix(new double[][]{{4, 90}}, 1, 1, 100, 8);
        assertEquals(0, l.out.loopB, 0);
        for (double t = 0.01; t < 4; t += 0.31) assertEquals(100 + t % 1, l.out.trackAt(l.t0 + t), 1e-6);
        assertEquals(91, l.out.trackAt(l.t0 + 5), 1e-6);
        Mix z = outMix(new double[][]{{0, 90}}, 1, 1, 100, 8);
        assertEquals(93, z.out.trackAt(z.t0 + 3), 1e-6);
        assertEquals(99.5, z.out.trackAt(z.t0 - 0.5), 1e-6);
        // the last jump loops to the window's end
        Mix e = outMix(new double[][]{{2, 90, 0.5}}, 0, 1, 262, 20);
        for (double t = 2.01; t < 20; t += 0.7) assertTrue(e.out.trackAt(e.t0 + t) >= 90 && e.out.trackAt(e.t0 + t) < 90.5 + 1e-6);
        assertTrue(e.out.stopAt >= e.t0 + e.D);
    }

    /** A stretch of A past its end is silent, not a mix that can't be built. */
    @Test
    public void asSplicedAudioIsSilentPastItsEnd() throws Exception {
        Engine.Source src = (a, b) -> {
            Engine.Region r = new Engine.Region();
            long f0 = (long) Math.floor(a * Engine.SR), f1 = Math.max(f0, (long) Math.ceil(Math.min(b, 263) * Engine.SR));
            r.start = f0 / (double) Engine.SR;
            r.left = new float[(int) (f1 - f0)];
            for (int i = 0; i < r.left.length; i++) r.left[i] = (float) ((f0 + i) / (double) Engine.SR / 1000);
            r.right = r.left;
            return r;
        };
        // A runs out at 263 s, 3 s into the mix; 5 s in it jumps past its end, 6 s in back to 90 s
        Mix m = outMix(new double[][]{{5, 300}, {6, 90, 0.5}}, 0, 1, 260, 10);
        Engine.Region g = Engine.cueRegion(m.out, m.out.needFrom, m.out.needTo, src, 263);
        assertNotNull(g);
        java.util.function.DoubleUnaryOperator heard = (t) -> g.left[(int) Math.round((m.out.deckAt(m.t0 + t) - g.start) * Engine.SR)] * 1000;
        assertEquals(262, heard.applyAsDouble(2), 2e-2);
        assertEquals(0, heard.applyAsDouble(4), 0);
        assertEquals(0, heard.applyAsDouble(5.5), 0);
        assertEquals(90.25, heard.applyAsDouble(6.25), 2e-2);
        assertEquals(90.25, heard.applyAsDouble(9.75), 2e-2);
        assertTrue(!Engine.stopsEarly(m, g, 263));
        // its last jump past the song's end is silence too, not a refusal
        Mix p = outMix(new double[][]{{2, 258}}, 0, 1, 250, 10);
        assertTrue(!Engine.stopsEarly(p, Engine.cueRegion(p.out, p.out.needFrom, p.out.needTo, src, 263), 263));
        // a long song's last jump running off its decoded opening (0-150 s): no mix, not a silent A
        Engine.Source head = (a, b) -> src.read(a, a < 150 ? Math.min(b, 150) : b);
        Mix h = outMix(new double[][]{{2, 145}}, 0, 1, 230, 20), ok = outMix(new double[][]{{2, 131}}, 0, 1, 230, 18);
        assertTrue(Engine.stopsEarly(h, Engine.cueRegion(h.out, h.out.needFrom, h.out.needTo, head, 263), 263));
        assertTrue(!Engine.stopsEarly(ok, Engine.cueRegion(ok.out, ok.out.needFrom, ok.out.needTo, head, 263), 263));
        // not decoded where a jump goes: no deck
        assertNull(Engine.cueRegion(m.out, m.out.needFrom, m.out.needTo, (a, b) -> a < 100 ? null : src.read(a, b), 263));
    }

    /** bigbasel #7: B's line from 146.84 s of a 159 s song, then back to 6 s. */
    @Test
    public void bsLineNearItsEndKeepsItsMixIn() {
        String near = "{\"v\":1," + LANES + ",\"beatMatch\":\"sync\",\"gridBpm\":140,\"window\":{\"out\":{\"sec\":102.6},\"in\":{\"sec\":146.84}}";
        java.util.function.Function<String, Planner.Plan> goB = (json) -> Planner.plan(new Planner.Settings(), "a", "b", song("a", 140, 204), song("b", 140, 159),
                204, 20, 24.5, null, ov(json), 1, 1);
        assertEquals(146.84, goB.apply(near + ",\"cues\":{\"in\":[[10.15,6.15]]}}").mixInTrackTime, 1e-9);
        double without = goB.apply(near + "}").mixInTrackTime;
        assertTrue(String.valueOf(without), without < 146);
        // the editor's limit for the mix-in: up to the first cue's run, not the whole mix
        Planner.Plan p = goB.apply(near + ",\"cues\":{\"in\":[[10.15,6.15]]}}");
        double[] lim = Planner.windowLimits(p, 204, 159, 24.5);
        assertEquals(159 - 0.3 - 10.15 * p.rate, lim[3], 1e-9);
        // the window's end is the last cue's stretch: no "too close to hand it over"
        assertTrue(String.valueOf(p.warnings), p.warnings == null || p.warnings.stream().noneMatch(w -> w.contains("too close")));
    }

    /** A plan with B's cues as automix_engine_audit_tests.mjs gives them (bigbasel #8): x1.0, 17 s. */
    private static Mix cueMix(double[][] cues) {
        Planner.Plan p = go(synced("[[0.5,145.8,1.714],[13,37]]")).copy();
        p.mixInTrackTime = 145.8;
        p.durationSec = 17;
        p.rate = 1;
        p.cuesIn = cues;
        return Mix.blend(p, "a", "b", 263);
    }

    @Test
    public void theDeckPlaysThemAndTheTakeoverComesAfterTheLast() {
        Mix m = cueMix(new double[][]{{0.5, 145.8, 1.714}, {13, 37}});
        java.util.function.DoubleUnaryOperator at = (dt) -> Math.round(m.in.trackAt(m.t0 + dt) * 1000) / 1000.0;
        assertEquals("before the first cue B plays straight from its mix-in", 146.05, at.applyAsDouble(0.25), 1e-9);
        assertEquals(145.8, at.applyAsDouble(0.5), 1e-9);
        assertEquals(Math.round((145.8 + 2 % 1.714) * 1000) / 1000.0, at.applyAsDouble(2.5), 1e-9);
        assertEquals(37, at.applyAsDouble(13), 1e-9);
        assertEquals("after the last cue B plays on from it", 41, at.applyAsDouble(17), 1e-9);
        // YT's player (it can't jump) takes over on the last cue's stretch, CUE_TAKEOVER_SEC in at least
        assertTrue(m.elementAt >= m.t0 + 13 + Mix.CUE_TAKEOVER_SEC - 1e-9);
        // lined up from where B will be at the takeover, at its rate: the last cue's line
        double rate = m.in.rateAt(m.elementAt);
        assertEquals(37 + (m.elementAt - m.t0 - 13) * 1, m.in.trackAt(m.elementAt), 1e-6);
        assertTrue(rate > 0);
        // the deck's own line holds it all: its seconds from before the mix-in to 30 s past the takeover
        assertTrue(m.in.needFrom > 0);
        assertTrue(m.in.needTo >= m.in.deckAt(m.elementAt) + 30 - 1e-9);
        // a pause, a skip: B's second as heard
        assertEquals(37000, Engine.incomingSpotMs(m, m.t0 + 13));
        // a cue jump far back (to 6 s, 10 s in): the deck's line stays above 0
        Mix back = cueMix(new double[][]{{10.15, 6.15}});
        assertTrue(back.in.needFrom >= 1 - 1e-9);
        assertEquals(6.15, back.in.trackAt(back.t0 + 10.15), 1e-9);
        assertEquals(145.8 + 5, back.in.trackAt(back.t0 + 5), 1e-9);
    }

    @Test
    public void aJumpMaySetBsSpeedFromThereOn() {
        // kept with a loop of 0, to 0.0001, 0.5 to 2 only, and never on A's
        MixOverride o = ov("{\"v\":1,\"cues\":{\"in\":[[3,40,1.5,1.05004],[6,50,null,3],[9,60,2,0.9]],\"out\":[[1,2,1,1.2],[4,5]]}}");
        assertEquals("[[\"3\",\"40\",\"1.5\",\"1.05\"],[\"6\",\"50\"],[\"9\",\"60\",\"0\",\"0.9\"]]", cues(o.cuesIn));
        assertEquals("[[\"1\",\"2\",\"1\"],[\"4\",\"5\"]]", cues(o.cuesOut));
        assertEquals("3 s: B 40 s looping 1.5 s at x1.05, 6 s: B 50 s, 9 s: B 60 s at x0.9", MixOverride.cueText(o.cuesIn, "B"));
        String file = MixFile.text(MixFile.write(Collections.singletonList(new MixFile.Mix(new MixFile.Song(A, null, null), new MixFile.Song(B, null, null), o))));
        assertTrue(MixFile.same(o, MixFile.read(file).mixes.get(0).override));
        // on the plan each cue says its speed: it holds until the next one with its own
        Planner.Plan p = go(synced("[[2,30],[4,40,0,1.05],[6,50],[13,37,0,0.98]]"));
        assertEquals("[[\"2\",\"30\"],[\"4\",\"40\",\"0\",\"1.05\"],[\"6\",\"50\",\"0\",\"1.05\"],[\"13\",\"37\",\"0\",\"0.98\"]]", cues(p.cuesIn));

        Mix m = cueMix(new double[][]{{2, 30}, {4, 40, 0, 1.05}, {6, 50, 0, 1.05}, {13, 37, 0, 1.04}});
        assertEquals(31, m.in.trackAt(m.t0 + 3), 1e-6);
        assertEquals(40 + 1.05, m.in.trackAt(m.t0 + 5), 1e-6);
        assertEquals(50 + 6 * 1.05, m.in.trackAt(m.t0 + 12), 1e-6);
        assertEquals(1.04, m.in.rateAt(m.t0 + 15), 1e-9);
        assertEquals(37 + 4 * 1.04, m.in.trackAt(m.t0 + 17), 1e-6);
        // the glide back starts from the last cue's speed, not the mix's x1, and ends before YT takes over
        assertTrue(m.in.rateAt(m.t0 + 17.1) > 1.035 && m.in.rateAt(m.t0 + 19) < 1.03 && m.in.rateAt(m.t0 + 19) > 1.01);
        assertEquals(1, m.in.rateAt(m.elementAt), 1e-9);
        assertTrue(m.elementAt >= m.t0 + 17 + 4);
        // the song plays straight on over the mix's end and the whole glide: no jump at any knot
        for (double t = m.t0 + 13; t < m.elementAt + 5; t += 0.05) {
            double step = m.in.trackAt(t + 0.05) - m.in.trackAt(t);
            assertTrue("at " + (t - m.t0) + ": " + step, step > 0.0499 && step < 0.0521);
        }
    }

    @Test
    public void bsEffectsAreBackAtRestJustAfterTheWindow() {
        Mix.Lane l = new Mix.Lane(0).set(0, 1).lin(-12, 10);
        l.toRest(10);
        assertEquals(-12, l.at(10), 1e-9);
        assertEquals("a ramp, not a step", -6, l.at(10.03), 1e-6);
        assertEquals(0, l.at(10.06), 1e-9);
        assertEquals(0, l.at(50), 0);
        // one that ends at rest, or an empty one, is left as it is
        Mix.Lane at = new Mix.Lane(20000).set(500, 1).lin(20000, 10), none = new Mix.Lane(20);
        at.toRest(10);
        none.toRest(10);
        assertEquals(2, at.pts.size());
        assertTrue(none.empty());
    }

    @Test
    public void withoutCuesTheDeckIsAsBefore() {
        Planner.Plan p = go(synced(null));
        Mix m = Mix.blend(p, "a", "b", 263);
        assertNull(m.in.cueV);
        for (double t = m.t0 - 1; t < m.elementAt; t += 0.37) assertEquals(m.in.deckAt(t), m.in.trackAt(t), 0);
        assertEquals(m.in.trackAt(m.elementAt) + 30, m.in.needTo, 1e-9);
        assertEquals(p.mixInTrackTime - 1, m.in.needFrom, 1e-9);
    }

    @Test
    public void theDecksPiecesAndItsSplicedAudio() throws Exception {
        Mix m = cueMix(new double[][]{{0.5, 145.8, 1.714}, {13, 37}});
        // the pieces: the run from the mix-in, the loop's rounds, then B from 37 s on
        List<double[]> pcs = m.in.pieces(m.in.needFrom, m.in.needTo);
        assertEquals(145.8 - 1, pcs.get(0)[1], 1e-9);
        assertEquals(1.5, pcs.get(0)[2], 1e-9);
        double loopTotal = 0;
        for (int k = 1; k < pcs.size() - 1; k++) {
            assertEquals(145.8, pcs.get(k)[1], 1e-9);
            assertTrue(pcs.get(k)[2] <= 1.714 + 1e-9);
            loopTotal += pcs.get(k)[2];
        }
        assertEquals(12.5, loopTotal, 1e-6);
        assertEquals(37, pcs.get(pcs.size() - 1)[1], 1e-9);
        // in order, end to end
        for (int k = 1; k < pcs.size(); k++) assertEquals(pcs.get(k - 1)[0] + pcs.get(k - 1)[2], pcs.get(k)[0], 1e-9);
        // the audio: a song whose every sample is its own second (/ 1000), read back on the deck's line
        int[] reads = {0};
        Engine.Source src = (a, b) -> {
            reads[0]++;
            Engine.Region r = new Engine.Region();
            long f0 = (long) Math.floor(a * Engine.SR), f1 = (long) Math.ceil(Math.min(b, 202) * Engine.SR);
            r.start = f0 / (double) Engine.SR;
            r.left = new float[(int) (f1 - f0)];
            for (int i = 0; i < r.left.length; i++) r.left[i] = (float) ((f0 + i) / (double) Engine.SR / 1000);
            r.right = r.left;
            return r;
        };
        Engine.Region g = Engine.cueRegion(m.in, m.in.needFrom, m.in.needTo, src);
        assertNotNull(g);
        assertTrue("a loop's span read once for its whole rounds: " + reads[0], reads[0] <= 5);
        for (double t = m.t0 - 0.5; t < m.elementAt + 20; t += 0.0917) {
            double v = m.in.deckAt(t), want = m.in.trackAt(t);
            int i = (int) Math.round((v - g.start) * Engine.SR);
            // away from a splice the deck's audio is B's own second there
            boolean nearSplice = false;
            for (double[] pc : pcs) nearSplice |= Math.abs(v - pc[0]) < Engine.CUE_XF_SEC + 0.002;
            if (nearSplice) continue;
            assertEquals("at mix " + t, want, g.left[i] * 1000, 2e-3);
        }
        // not decoded where a cue goes: no deck
        Engine.Source none = (a, b) -> a > 100 ? null : src.read(a, b);
        assertNull(Engine.cueRegion(m.in, m.in.needFrom, m.in.needTo, none));
    }

    /**
     * editor.md §13 rule 4 (bigbasel #9, 2026-12-14): a looped A plays to the window's end. On the
     * phone the outgoing deck loops [mix-out, mix-out + loopSec] until its stop at the window's end;
     * it never stops where A's audio would have run out unlooped.
     */
    @Test
    public void aLoopedAPlaysToTheWindowsEnd() {
        Planner.Plan p = go(synced(null)).copy();
        p.mixOutTrackTime = 255;   // 8 s before A's end: unlooped, A would run out 8 s in
        p.durationSec = 20;
        p.loopSec = 2.308;
        p.curves = MixOverride.presetCurves(ov(SAVED), p.durationSec, p.beatSec);
        p.preset = "custom";
        Mix m = Mix.blend(p, "a", "b", 263);
        assertTrue(m.out.stopAt >= m.t0 + m.D);
        for (double t = m.t0; t < m.t0 + m.D; t += 0.5) {
            double s = m.out.trackAt(t);
            assertTrue("at " + t + ": " + s, s >= 255 - 1e-9 && s < 255 + 2.308 + 1e-9);
        }
        // the deck's audio is read up to the loop's end, whatever the window's length
        assertTrue(m.out.needTo >= 255 + 2.308);
    }

    /**
     * spotify-mixes.md rule 10 (bigbasel #9): DJ mix with beat match Off between DALOONA x1.06 and
     * Dammi Falastini x1.0397 at 104 BPM: 16 bars are 64 of A's beats at its speed; a 4-beat loop
     * stays 4 of A's beats in its song seconds.
     */
    @Test
    public void savedBarsAreAsBarsAtItsSpeed() {
        MixOverride pick = ov("{\"v\":1,\"preset\":\"custom\",\"bars\":16,\"beatMatch\":\"off\",\"gridBpm\":104,"
                + "\"lanes\":{\"volume\":\"overlap\",\"eq\":\"none\",\"effect\":\"none\",\"looping\":\"loop4\"},\"window\":{\"out\":{\"sec\":100},\"in\":{\"sec\":0}}}");
        java.util.function.BiFunction<Double, Double, Planner.Plan> go = (so, si) -> Planner.plan(new Planner.Settings(), "a", "b",
                song("a", 104, 200), song("b", 106, 200), 200, 20, 24.5, null, pick, so, si);
        Planner.Plan x1 = go.apply(1.0, 1.0), p = go.apply(1.06, 1.0397);
        assertEquals(64 * 60 / 104.0, x1.durationSec, 1e-6);
        assertEquals(64 * 60 / 104.0 / 1.06, p.durationSec, 1e-6);
        assertEquals(4 * 60 / 104.0, p.loopSec, 1e-6);
        assertEquals(1.0397, p.rate, 1e-9);
    }

    @Test
    public void aMissedTakeoverSaysWhy() {
        assertEquals("the takeover at 150.25 s was missed (the decks still loading the songs' audio): planned again from 150.90 s",
                Automix.missedLine(150.25, "the decks still loading the songs' audio", 150.9));
    }
}
