package app.southstar21.extension.youtubemusic.player;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CoverSpinTest {
    private static final float FRAME = 1 / 60f;

    private static void run(CoverSpin spin, boolean playing, float seconds) {
        for (int i = 0; i < Math.round(seconds / FRAME); i++) spin.step(playing, FRAME);
    }

    @Test
    public void turnsAtItsSpeed() {
        CoverSpin spin = new CoverSpin();
        run(spin, true, CoverSpin.START_SECONDS);
        float from = spin.angle();
        run(spin, true, 2f);
        assertEquals(2f * CoverSpin.DEGREES_PER_SECOND, spin.angle() - from, 0.1f);
    }

    @Test
    public void slowsToAStopAndGoesOnFromThere() {
        CoverSpin spin = new CoverSpin();
        run(spin, true, 2f);
        float paused = spin.angle(), before = paused, step = Float.MAX_VALUE;
        while (spin.moving()) {
            spin.step(false, FRAME);
            float moved = spin.angle() - before;
            assertTrue(moved >= 0f && moved <= step + 0.001f);
            step = moved;
            before = spin.angle();
        }
        assertTrue(spin.angle() - paused > 10f);
        assertTrue(step < 0.01f);
        float rest = spin.angle();
        run(spin, false, 1f);
        assertEquals(rest, spin.angle(), 0f);
        spin.step(true, FRAME);
        assertTrue(spin.moving());
        assertEquals(rest, spin.angle(), 0.1f);
    }

    @Test
    public void goesRoundAndNeverJumps() {
        CoverSpin spin = new CoverSpin();
        run(spin, true, 30f);
        assertTrue(spin.angle() >= 0f && spin.angle() < 360f);
        float before = spin.angle();
        spin.step(true, 20f);
        assertEquals(3f, (spin.angle() - before + 360f) % 360f, 0.01f);
        spin.halt();
        assertFalse(spin.moving());
    }

    @Test
    public void straightensUpTheShorterWay() {
        assertEquals(300f, CoverSpin.rotation(300f, 1f), 0f);
        assertEquals(-30f, CoverSpin.rotation(300f, 0.5f), 0f);
        assertEquals(45f, CoverSpin.rotation(90f, 0.5f), 0f);
        assertEquals(0f, CoverSpin.rotation(300f, 0f), 0f);
    }

    @Test
    public void coversItsShapeWhileTurned() {
        assertEquals(1f, CoverSpin.fill(45f, 1f, 48f, 48f), 0.001f);
        assertEquals(1f, CoverSpin.fill(0f, 0.3f, 100f, 130f), 0.001f);
        assertEquals(1f, CoverSpin.fill(90f, 0f, 48f, 48f), 0.001f);
        assertEquals(1.3f, CoverSpin.fill(90f, 0f, 100f, 130f), 0.001f);
        assertEquals((float) Math.sqrt(2), CoverSpin.fill(-45f, 0f, 48f, 48f), 0.001f);
    }

    /** Every point of the upright shape's edge lies in the turned picture. */
    @Test
    public void leavesNoCornerEmpty() {
        float w = 100f, h = 134f;
        for (int degrees = -180; degrees < 180; degrees += 7) {
            for (float round = 0f; round <= 1f; round += 0.25f) {
                float s = CoverSpin.fill(degrees, round, w, h), c = Math.min(w, h) / 2f * round;
                double turn = Math.toRadians(degrees);
                for (int i = 0; i < 360; i += 3) {
                    double at = Math.toRadians(i);
                    double x = Math.signum(Math.cos(at)) * (w / 2f - c) + c * Math.cos(at);
                    double y = Math.signum(Math.sin(at)) * (h / 2f - c) + c * Math.sin(at);
                    double u = x * Math.cos(turn) + y * Math.sin(turn), v = -x * Math.sin(turn) + y * Math.cos(turn);
                    assertTrue(Math.abs(u) <= s * w / 2f + 0.01 && Math.abs(v) <= s * h / 2f + 0.01);
                }
            }
        }
    }
}
