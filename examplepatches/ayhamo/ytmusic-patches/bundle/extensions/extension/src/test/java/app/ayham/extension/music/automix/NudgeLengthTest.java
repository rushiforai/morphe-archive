package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The hand-over's speed nudges: ~70% of the error, at most 8% off the deck's rate. Capped at 1 s,
 * 287 ms after the seek took six steps (287, 239, 166, 107, 42, 20) and the hand-over was forced
 * 8 s late (phone, 2026-11-29). A large error now runs at the cap for longer.
 */
public class NudgeLengthTest {

    /** Small errors stay as they were: a 1 s nudge under the cap, 100 ms at the least. */
    @Test
    public void smallErrorsAreUnchanged() {
        assertEquals(1 - 0.7 * 42 / 1000.0, Engine.nudgeRate(42), 1e-6);
        assertEquals(1000, Engine.nudgeMs(42, Engine.nudgeRate(42)), 1);
        assertEquals(1 + 0.7 * 20 / 1000.0, Engine.nudgeRate(-20), 1e-6);
        assertEquals(1000, Engine.nudgeMs(-20, Engine.nudgeRate(-20)), 1);
        assertEquals(1000, Engine.nudgeMs(107, Engine.nudgeRate(107)), 1);
    }

    /** At the 8% cap the nudge runs long enough to take ~70% of the error, up to 2.5 s. */
    @Test
    public void largeErrorsRunLongerAtTheCap() {
        float sp = Engine.nudgeRate(287);
        assertEquals(0.92f, sp, 1e-6);
        long d = Engine.nudgeMs(287, sp);
        assertEquals(2500, d); // 201 ms at 8% wants 2.51 s: capped
        assertEquals(0.08 * d, 200, 1);
        assertEquals(1.08f, Engine.nudgeRate(-200), 1e-6);
        assertEquals(1750, Engine.nudgeMs(-200, Engine.nudgeRate(-200)));
        assertEquals(Engine.NUDGE_MAX_MS, Engine.nudgeMs(590, Engine.nudgeRate(590)));
    }

    /** 287 ms converges in three steps (ideal, without the speed change's own latency). */
    @Test
    public void largeErrorConvergesInAFewSteps() {
        double err = 287;
        int steps = 0;
        while (Math.abs(err) > 15) {
            float sp = Engine.nudgeRate(Math.round(err));
            err -= (1 - sp) * Engine.nudgeMs(Math.round(err), sp);
            steps++;
        }
        assertTrue("steps " + steps, steps <= 3);
    }

    /** The addon's next song stops being nudged once it is in time for the hand-over (each nudge restarts its settle). */
    @Test
    public void theAddonsNextSongIsHeldOnlyToTheHandOversTolerance() {
        assertEquals(8, Engine.okMs(false));
        assertEquals(Engine.ALIGNED_MS, Engine.okMs(true));
        // the 2026-12-11 run: 11 ms was nudged again, keeping the addon from locking
        assertTrue(11 <= Engine.okMs(true));
        assertTrue(11 > Engine.okMs(false));
    }

    /** A seek's landing teaches the next seek's lead (the emulator's: 260 ms ahead landed 263 ms ahead). */
    @Test
    public void aSeeksLandingTeachesTheNextLead() {
        assertEquals(-3, Engine.nextLead(260, 263));
        assertEquals(-464, Engine.nextLead(260, 724));
        assertEquals(1000, Engine.nextLead(260, -5000));
        assertEquals(-1000, Engine.nextLead(-464, 900));
    }
}
