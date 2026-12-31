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

    /** Rule 2: at most 1 step apart on the circle of fifths, a minor key as its relative major; an unknown key is never close. */
    @Test
    public void keysAStepApartAreClose() {
        assertTrue(close("C minor", "Ab major"));
        assertTrue(close("F major", "A minor"));
        assertTrue(close("C major", "C major"));
        assertFalse(close("C major", "D major"));
        assertFalse(close("C major", "F# major"));
        assertFalse(close(null, "C major"));
        assertFalse(close("C major", "?"));
    }

    private static boolean close(String a, String b) {
        Analysis x = new Analysis(), y = new Analysis();
        x.keyName = a;
        y.keyName = b;
        return Planner.keysClose(x, y);
    }

    /** The blend planned for a pair that plays a loop mix isn't heard: its tools don't count. */
    @Test
    public void aLoopMixHasNoToolsOfTheBlendBehindIt() {
        Planner.forgetMoves();
        Planner.Plan p = new Planner.Plan();
        p.style = "blend";
        p.tools = new Planner.Tools();
        p.tools.moves.add("rise");
        Planner.ended(p, true, true, true);
        assertEquals(Collections.singletonList("loop"), Planner.recentMoves());
        assertFalse(Planner.heardLast("rise"));
        Planner.ended(p, false, true, true);
        assertTrue(Planner.heardLast("rise"));
    }

    @Test
    public void theMixIsOverAtItsWindowsEnd() {
        assertTrue(Automix.windowOpen(11.99, 12));
        assertFalse(Automix.windowOpen(12, 12));
        assertFalse(Automix.windowOpen(15, 12));
        assertTrue(Automix.windowOpen(Double.NaN, 12));
    }
}
