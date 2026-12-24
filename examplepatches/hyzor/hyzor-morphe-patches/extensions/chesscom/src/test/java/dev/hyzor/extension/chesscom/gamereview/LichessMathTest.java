package dev.hyzor.extension.chesscom.gamereview;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LichessMathTest {
    @Test
    public void equalPositionIsFiftyPercent() {
        assertEquals(50.0, LichessMath.winPercent(0f, 0), 1e-6);
        assertTrue(LichessMath.winPercent(0f, 3) > 97.5);
        assertTrue(LichessMath.winPercent(0f, -3) < 2.5);
    }

    @Test
    public void bigDropIsBlunderForMover() {
        assertEquals(LichessMath.BLUNDER, LichessMath.judgment(0f, 0, -10f, 0, true));
        assertEquals(LichessMath.BLUNDER, LichessMath.judgment(0f, 0, 10f, 0, false));
        assertNull(LichessMath.judgment(0f, 0, 0f, 0, true));
    }

    @Test
    public void losingForcedMateIsDetected() {
        assertTrue(LichessMath.lostMate(0f, 2, 0f, 0, true));
        assertFalse(LichessMath.lostMate(0f, 2, 0f, 2, true));
    }
}
