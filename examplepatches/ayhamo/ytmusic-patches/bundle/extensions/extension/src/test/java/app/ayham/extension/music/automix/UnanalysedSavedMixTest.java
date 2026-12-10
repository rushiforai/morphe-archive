package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * A saved mix and a song not analysed yet (editor.md §6, extension 8556df1; The Hills -> After Hours,
 * 2026-12-03): the mix as saved, on its window in seconds and its file's tempo, without beat match, with
 * a note; planned again with beat match once both songs are analysed.
 */
public class UnanalysedSavedMixTest {
    private static final String SAVED = "{\"v\":1,\"preset\":\"custom\",\"lanes\":{\"volume\":{\"unit\":\"beat\",\"out\":[[0,1],[32,1],[32,0]],\"in\":[[0,1],[32,1]]},"
            + "\"eq\":\"centerBassSwap\",\"effect\":\"none\"},\"bars\":8,\"window\":{\"out\":{\"sec\":203.972},\"in\":{\"sec\":17.69}},\"gridBpm\":113.07}";

    private static Planner.Plan plan(Analysis a, Analysis b, double dur, double pos, String saved) {
        return Planner.plan(new Planner.Settings(), "a", "b", a, b, dur, pos, pos + 4.5, null,
                saved == null ? null : MixOverride.fromJson(Json.parse(saved)));
    }

    private static boolean says(Planner.Plan p, String what) {
        if (p.warnings != null) for (String w : p.warnings) if (w.contains(what)) return true;
        return false;
    }

    @Test
    public void aSavedMixPlaysAsSavedWhileASongIsNotAnalysed() {
        Analysis[][] cases = {{null, null}, {PlannerTest.song("a", 113.07, 243, 0.9), null}, {null, PlannerTest.song("b", 108, 362, 0.9)}};
        for (Analysis[] c : cases) {
            Planner.Plan p = plan(c[0], c[1], 243, 20, SAVED);
            String w = String.valueOf(p.warnings);
            assertEquals(w, "custom", p.preset);
            assertTrue(w, p.unanalysed);
            assertFalse(w, p.fallback);
            assertEquals(w, 203.972, p.mixOutTrackTime, 1e-6);
            assertEquals(w, 17.69, p.mixInTrackTime, 1e-6);   // B's length unknown: as saved
            assertEquals(w, 8 * 240 / 113.07, p.durationSec, 1e-6);
            assertEquals(w, 1, p.rate, 1e-9);                   // no beat match
            assertTrue(w, says(p, "a song not analysed in time: the saved mix plays without beat match"));
            // the drawn volume lane on the file's beat: A cut at beat 32
            double[][] out = p.curves.out.get("gain");
            assertEquals(java.util.Arrays.deepToString(out), 32 * 60 / 113.07, out[out.length - 1][0], 0.01);
        }
        // both analysed: the usual beat-matched plan, not marked
        Planner.Plan both = plan(PlannerTest.song("a", 113.07, 243, 0.9), PlannerTest.song("b", 113.07, 362, 0.9), 243, 20, SAVED);
        assertEquals("custom", both.preset);
        assertFalse(both.unanalysed);
        assertFalse(says(both, "not analysed"));
    }

    @Test
    public void aSavedPresetWithNoWindowOrLengthSaysThePlainFadePlays() {
        Planner.Plan p = plan(null, null, 150, 10, "{\"v\":1,\"preset\":\"custom\",\"lanes\":{\"volume\":\"crossfade\",\"eq\":\"none\",\"effect\":\"none\"}}");
        assertTrue(p.fallback);
        assertNull(p.preset);
        assertFalse(p.unanalysed);
        assertTrue(String.valueOf(p.warnings), says(p, "a plain fade instead of the saved mix"));
        // no pick: the placeholder as before, no note
        assertNull(plan(null, null, 150, 10, null).warnings);
    }

    @Test
    public void plannedAgainOnceBothAreAnalysedWithTimeToSpare() {
        Planner.Plan p = plan(null, null, 243, 20, SAVED);
        // up to the hand-over's lead and 6 s before the mix-out (203.972 - 4 - 6)
        assertTrue(Automix.replanUnanalysed(p, true, 193.9));
        assertFalse(Automix.replanUnanalysed(p, true, 194.0));
        assertFalse(Automix.replanUnanalysed(p, false, 100));
        Planner.Plan both = plan(PlannerTest.song("a", 113.07, 243, 0.9), PlannerTest.song("b", 113.07, 362, 0.9), 243, 20, SAVED);
        assertFalse(Automix.replanUnanalysed(both, true, 100));
        assertFalse(Automix.replanUnanalysed(null, true, 100));
    }
}
