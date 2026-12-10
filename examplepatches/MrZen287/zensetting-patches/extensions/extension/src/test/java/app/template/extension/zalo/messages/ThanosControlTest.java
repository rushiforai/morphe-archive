package app.template.extension.zalo.messages;

import org.junit.Test;

import static org.junit.Assert.assertTrue;

// [Antigravity 2026-12-06] Unit tests for Thanos 60% control cap and particle count budget
public class ThanosControlTest {
    @Test
    public void effectiveMaxEnforcesSixtyPercentCapAlignedToStep() {
        for (ThanosEffect.Control control : ThanosEffect.Control.values()) {
            int capped = control.effectiveMax();
            assertTrue(control.name() + " effectiveMax >= min", capped >= control.min);
            assertTrue(control.name() + " effectiveMax <= 60% of max", capped <= Math.round(control.max * .60f));
            assertTrue(control.name() + " effectiveMax aligned to step", (capped - control.min) % control.step == 0);
        }
    }

    @Test
    public void computeTileSizeCapsTotalParticlesUnderBudget() {
        int tile = ThanosEffect.ChatDissolve.computeTileSize(720, 720, 600);
        int cols = (720 + tile - 1) / tile;
        int rows = (720 + tile - 1) / tile;
        assertTrue("Expected <= MAX_PARTICLES, got " + (cols * rows),
            cols * rows <= ThanosEffect.ChatDissolve.MAX_PARTICLES + 2 * cols + 2 * rows);
        assertTrue("Minimum tile size is 3", ThanosEffect.ChatDissolve.computeTileSize(10, 10, 100) >= 3);
    }
}
