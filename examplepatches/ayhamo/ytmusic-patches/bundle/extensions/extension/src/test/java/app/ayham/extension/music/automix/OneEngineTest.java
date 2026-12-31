package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Older behaviour that features ran on unseen until 2026-12-22: one engine, honest costs, the fade that really plays. */
public class OneEngineTest {
    private static Planner.Plan plan(String style, String shape) {
        Planner.Plan p = new Planner.Plan();
        p.style = style;
        p.shape = shape;
        return p;
    }

    @Test
    public void aMixThatIsNotBeatMatchedIsNoCleanMixForBestMix() {
        assertEquals(0, BestMix.planned(plan("blend", null)), 0);
        assertEquals(4, BestMix.planned(plan("blend", "dropin")), 0);
        assertEquals(4, BestMix.planned(plan("blend", "muffle")), 0);
        assertEquals(12, BestMix.planned(plan("blend", "echo")), 0);
        assertEquals(12, BestMix.planned(plan("filter", null)), 0);
        Planner.Plan p = plan("crossfade", null);
        p.handoff = true;
        assertEquals(20, BestMix.planned(p), 0);
        p.segue = true;   // a change as radio does it
        assertEquals(12, BestMix.planned(p), 0);
    }

    private static Planner.Plan fallback() {
        Planner.Plan p = plan("crossfade", null);
        p.fallback = true;
        p.durationSec = 12;
        p.mixOutTrackTime = 187.7;
        return p;
    }

    @Test
    public void aFallbackShowsMorphesOwnFade() {
        Planner.Plan p = fallback();
        Automix.morphesFade(p, 200, 3);
        assertEquals(3, p.durationSec, 0);
        assertEquals(197, p.mixOutTrackTime, 0);
        assertTrue(Automix.describePlan(p, 10, null).startsWith("crossfading in 10 s · 3 s"));
    }

    @Test
    public void withMorphesCrossfadeOffNoFadeIsPromised() {
        Planner.Plan p = fallback();
        Automix.morphesFade(p, 200, 0);
        assertTrue(p.noFade);
        assertFalse(Automix.describePlan(p, 10, null).contains("crossfading"));
    }

    @Test
    public void aHandOverIsOursAndKeepsItsLength() {
        Planner.Plan p = fallback();
        p.handoff = true;
        Automix.morphesFade(p, 200, 0);
        assertFalse(p.noFade);
        assertEquals(12, p.durationSec, 0);
    }

    @Test
    public void morphesSavedLengthIsRead() {
        assertEquals(5, Automix.fadeSec("MILLISECONDS_5000"), 0);
        assertEquals(3, Automix.fadeSec(null), 0);
    }
}
