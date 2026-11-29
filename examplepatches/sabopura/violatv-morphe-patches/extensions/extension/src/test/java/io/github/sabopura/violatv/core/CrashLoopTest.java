package io.github.sabopura.violatv.core;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;

import org.junit.Test;

/** The crash-loop search on its own: every culprit is found within log2(n)+1 starts after the third crash. */
public class CrashLoopTest {
    private static final int[] FEATURES = {1, 2, 3, 4, 5, 6, 7};

    /** Simulates starts of an app that crashes early while [culprit] runs, until the search settles. */
    private static CrashLoop settle(int culprit, int[] candidates, int[] startsUsed) {
        CrashLoop state = CrashLoop.CLEAR;
        boolean crashedLastTime = true;
        for (int start = 1; start <= 30; start++) {
            if (crashedLastTime) state = state.afterEarlyCrash(candidates);
            boolean running = Arrays.stream(state.stopped()).noneMatch(f -> f == culprit);
            crashedLastTime = culprit >= 0 && running;
            if (!crashedLastTime) {
                state = state.survived();
                if (!state.searching()) {
                    startsUsed[0] = start;
                    return state;
                }
            }
            if (state.culprit == CrashLoop.NOT_VIOLATV) {
                startsUsed[0] = start;
                return state;
            }
        }
        throw new AssertionError("the search did not settle");
    }

    @Test
    public void everyCulpritIsFoundQuickly() {
        for (int culprit : FEATURES) {
            int[] starts = new int[1];
            CrashLoop state = settle(culprit, FEATURES, starts);
            assertEquals(culprit, state.culprit);
            assertFalse(state.searching());
            // Three crashes start the search, then at most log2(7)+1 = 3.8 halvings.
            assertTrue("culprit " + culprit + " took " + starts[0] + " starts", starts[0] <= CrashLoop.CRASHES + 4);
            assertArrayEquals(new int[] {culprit}, state.stopped());
        }
    }

    @Test
    public void twoCrashesDoNotStartASearch() {
        CrashLoop state = CrashLoop.CLEAR.afterEarlyCrash(FEATURES).afterEarlyCrash(FEATURES);
        assertFalse(state.searching());
        assertEquals(0, state.stopped().length);
        assertEquals(0, state.survived().early);
    }

    @Test
    public void whenViolaTVIsNotTheCauseTheSearchEndsForGood() {
        CrashLoop state = CrashLoop.CLEAR;
        for (int i = 0; i < 12; i++) state = state.afterEarlyCrash(FEATURES);
        assertEquals(CrashLoop.NOT_VIOLATV, state.culprit);
        assertEquals(0, state.stopped().length);
        assertSame(state, state.afterEarlyCrash(FEATURES));
    }

    @Test
    public void withNothingToStopThereIsNoSearch() {
        CrashLoop state = CrashLoop.CLEAR;
        for (int i = 0; i < 5; i++) state = state.afterEarlyCrash(new int[0]);
        assertFalse(state.searching());
    }

    @Test
    public void aCulpritStaysStoppedWhileAnotherSearchRuns() {
        CrashLoop found = new CrashLoop(0, new int[0], new int[0], 4);
        CrashLoop next = found.afterEarlyCrash(new int[] {1, 2}).afterEarlyCrash(new int[] {1, 2}).afterEarlyCrash(new int[] {1, 2});
        assertTrue(next.searching());
        assertTrue(Arrays.stream(next.stopped()).anyMatch(f -> f == 4));
    }

    @Test
    public void theStateSurvivesItsOneLineForm() {
        CrashLoop state = new CrashLoop(2, new int[] {3, 5, 9}, new int[] {3, 5}, 7);
        CrashLoop read = CrashLoop.read(state.write());
        assertEquals(2, read.early);
        assertArrayEquals(new int[] {3, 5, 9}, read.suspects);
        assertArrayEquals(new int[] {3, 5}, read.trial);
        assertEquals(7, read.culprit);
        assertEquals(CrashLoop.CLEAR.write(), CrashLoop.read(CrashLoop.CLEAR.write()).write());
        assertSame(CrashLoop.CLEAR, CrashLoop.read(null));
        assertSame(CrashLoop.CLEAR, CrashLoop.read("not a state"));
    }
}
