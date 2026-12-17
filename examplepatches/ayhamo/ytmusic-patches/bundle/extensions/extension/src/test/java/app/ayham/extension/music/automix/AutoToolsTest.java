package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import org.junit.After;
import org.junit.Test;

/**
 * versions.md "Auto's tools" rule 8 (no tool three times running) and editor.md §6 (the mix is over at
 * its window's end). The tools' picks on real pairs are checked by SpecFixturesTest's golden plans.
 */
public class AutoToolsTest {
    @After
    public void clear() {
        Planner.forgetMoves();
    }

    @Test
    public void aToolHeardTwiceIsAvoided() {
        Planner.forgetMoves();
        Planner.heard("blend", Arrays.asList("rise", "echoTail"));
        assertFalse(Planner.avoidedTool("rise"));
        assertTrue(Planner.heardLast("rise"));
        Planner.heard("blend", Arrays.asList("blend", "echoTail"));
        assertTrue(Planner.avoidedTool("echoTail"));
        assertFalse(Planner.avoidedTool("rise"));
        assertFalse(Planner.heardLast("rise"));
    }

    @Test
    public void aMixWithoutToolsBreaksTheRun() {
        Planner.forgetMoves();
        Planner.heard("blend", Collections.singletonList("cue"));
        Planner.heard("filter");
        Planner.heard("blend", Collections.singletonList("cue"));
        assertFalse(Planner.avoidedTool("cue"));
        assertEquals(3, Planner.recentTools().size());
        assertTrue(Planner.recentTools().get(1).isEmpty());
    }

    @Test
    public void endedCountsToolsOnlyWhenHeard() {
        Planner.forgetMoves();
        Planner.ended("blend", Collections.singletonList("looping"), false, true);
        Planner.ended("blend", Collections.singletonList("looping"), true, false);
        assertTrue(Planner.recentTools().isEmpty());
        Planner.ended("blend", Collections.singletonList("looping"), true, true);
        Planner.ended("blend", Collections.singletonList("looping"), true, true);
        assertTrue(Planner.avoidedTool("looping"));
    }

    /** Rule 1: Auto's tools only on v2's own plain blend; Automix v1's plan never has them (audit TEST-01). */
    @Test
    public void onlyV2sOwnBlendGetsTools() {
        Analysis a = PlannerTest.song("a", 124, 240, 1), b = PlannerTest.song("b", 124, 240, 1);
        Planner.Settings v1 = new Planner.Settings();
        v1.version = 1;
        Planner.Plan p = Planner.plan(v1, "a", "b", a, b, a.durationSec, 60, 60 + PlannerTest.EARLIEST_LEAD, null);
        assertNull(p.tools);
        assertFalse(p.toString(), p.toString().contains("Auto's tools"));
        // v2's own plan: when it got tools, it says so; when not, its tools are none
        Planner.Settings v2 = new Planner.Settings();
        v2.version = 3;
        Planner.Plan q = Planner.plan(v2, "a", "b", a, b, a.durationSec, 60, 60 + PlannerTest.EARLIEST_LEAD, null);
        assertEquals(q.toString(), q.tools != null, q.toString().contains("Auto's tools"));
    }

    @Test
    public void theMixIsOverAtItsWindowsEnd() {
        assertTrue(Automix.windowOpen(11.99, 12));
        assertFalse(Automix.windowOpen(12, 12));
        assertFalse(Automix.windowOpen(15, 12));
        assertTrue(Automix.windowOpen(Double.NaN, 12));
    }
}
