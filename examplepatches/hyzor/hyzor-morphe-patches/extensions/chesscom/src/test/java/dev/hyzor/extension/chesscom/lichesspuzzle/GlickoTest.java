package dev.hyzor.extension.chesscom.lichesspuzzle;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class GlickoTest {
    @Test
    public void startsAtLichessPuzzleDefaults() {
        Glicko start = Glicko.start();
        assertEquals(1500.0, start.rating, 0.0);
        assertEquals(500.0, start.deviation, 0.0);
        assertEquals(0.09, start.volatility, 0.0);
    }

    @Test
    public void solvingRaisesRatingAndFailingLowersIt() {
        Glicko start = Glicko.start();
        Glicko solved = start.after(1500, 1);
        Glicko failed = start.after(1500, 0);
        assertTrue(solved.rating > start.rating);
        assertTrue(failed.rating < start.rating);
        assertTrue(solved.deviation >= 45 && solved.deviation <= 500);
        assertTrue(failed.deviation >= 45 && failed.deviation <= 500);
    }

    @Test
    public void deviationStaysWithinLichessBounds() {
        Glicko glicko = Glicko.start();
        for (int i = 0; i < 200; i++) {
            glicko = glicko.after(1500, i % 2);
            assertTrue(glicko.deviation >= 45 && glicko.deviation <= 500);
            assertTrue(Double.isFinite(glicko.rating));
            assertTrue(glicko.volatility > 0);
        }
    }
}
