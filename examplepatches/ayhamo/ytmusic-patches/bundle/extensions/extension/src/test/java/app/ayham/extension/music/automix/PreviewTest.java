package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** The overview's ▶ Preview (editor.md §6): 10 s before the mix is heard, once the mix is built. */
public class PreviewTest {
    private static Planner.Plan plan(String style, double mixOut, double ramp) {
        Planner.Plan p = new Planner.Plan();
        p.style = style;
        p.mixOutTrackTime = mixOut;
        p.rampSongSec = ramp;
        p.durationSec = 16;
        return p;
    }

    private static Planner.LoopPlan loop(double loopStart) {
        Planner.LoopPlan l = new Planner.LoopPlan();
        l.out = new Planner.LoopSide();
        l.out.loopStart = loopStart;
        return l;
    }

    @Test
    public void aBlendIsPreviewedTenSecondsBeforeItsRamp() {
        Planner.Plan p = plan("blend", 180, 6);
        assertEquals(164, Overview.previewAt(p, null), 1e-9);
        // its takeover is still ahead of the seek by 10 s less the 4 s hand lead
        double takeover = p.mixOutTrackTime - Mix.HAND_LEAD * Mix.leadRate(p) - p.rampSongSec;
        assertEquals(6, takeover - Overview.previewAt(p, null), 1e-9);
    }

    @Test
    public void aMixWithoutARampIsPreviewedTenSecondsBeforeItsMixOut() {
        // a filter mix's ramp seconds don't play (Mix.blend ramps blends only)
        assertEquals(170, Overview.previewAt(plan("filter", 180, 6), null), 1e-9);
        assertEquals(170, Overview.previewAt(plan("blend", 180, 0), null), 1e-9);
    }

    @Test
    public void aLoopMixIsPreviewedTenSecondsBeforeItsLoop() {
        assertEquals(140, Overview.previewAt(null, loop(150)), 1e-9);
    }

    @Test
    public void theLateJumpIsTheOldOne() {
        // the hand lead, the tick's 14 s build lead + 3 s, the ramp: 27 s before a 6 s ramp's mix-out
        assertEquals(180 - 4 - (14 + 3 + 6), Overview.previewLateAt(plan("blend", 180, 6), null, 14), 1e-9);
        assertEquals(150 - 4 - 8, Overview.previewLateAt(null, loop(150), 14), 1e-9);
    }

    @Test
    public void itWaitsOnlyForAMixOfOurs() {
        Overview o = new Overview();
        o.plan = plan("blend", 180, 6);
        assertTrue(o.previewWaits());
        o.plan.fallback = true;   // Morphe's crossfade: nothing of ours to build
        assertFalse(o.previewWaits());
        o.loop = loop(150);
        assertTrue(o.previewWaits());
    }

    @Test
    public void thePressBuildsTheMixAtOnce() {
        // the tick's own lead: 14 s before the takeover
        assertFalse(Automix.buildNow(100, 120, false, false));
        assertTrue(Automix.buildNow(106, 120, false, false));
        // a waiting Preview: now, however far ahead
        assertTrue(Automix.buildNow(30, 120, false, true));
        // a loop mix still being looked for: not before 8 s ahead, Preview or not
        assertFalse(Automix.buildNow(30, 120, true, true));
        assertFalse(Automix.buildNow(108, 120, true, false));
        assertTrue(Automix.buildNow(112, 120, true, true));
    }

    @Test
    public void itSeeksOnceArmedElseJumpsAfterFiveSeconds() {
        assertEquals("seek", Automix.previewMove(true, 300));
        assertEquals("", Automix.previewMove(false, 4999));
        assertEquals("late", Automix.previewMove(false, 5000));
        assertEquals("seek", Automix.previewMove(true, 6000));
    }

    /** §14 rule 6: ■ from the farther of Preview's two points, so the late jump doesn't show ▶ again. */
    @Test
    public void thePlayButtonIsStopAfterEitherJump() {
        Overview o = new Overview();
        o.plan = plan("blend", 180, 6);
        o.D = 16;
        o.toId = "b";
        o.editable = true;
        o.previewAt = Overview.previewAt(o.plan, null);
        o.previewLateAt = Overview.previewLateAt(o.plan, null, 14);
        o.at = o.previewAt - 180;
        assertEquals("stop", o.playMode(false));
        o.at = o.previewLateAt - 180;
        assertEquals("stop", o.playMode(false));
        o.at = o.previewLateAt - 180 - 2;
        assertEquals("preview", o.playMode(false));
    }
}
