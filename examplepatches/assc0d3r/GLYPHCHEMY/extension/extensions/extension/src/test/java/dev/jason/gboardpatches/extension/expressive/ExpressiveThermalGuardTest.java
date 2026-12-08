package dev.jason.gboardpatches.extension.expressive;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class ExpressiveThermalGuardTest {
    @Test
    public void frameCapsFollowTier() {
        assertEquals(60, ExpressiveThermalGuard.targetFps(
                ExpressiveThermalGuard.Tier.FULL));
        assertEquals(30, ExpressiveThermalGuard.targetFps(
                ExpressiveThermalGuard.Tier.BALANCED));
        assertEquals(20, ExpressiveThermalGuard.targetFps(
                ExpressiveThermalGuard.Tier.ECO));
        assertEquals(1, ExpressiveThermalGuard.targetFps(
                ExpressiveThermalGuard.Tier.PAUSED));

        assertEquals(16L, ExpressiveThermalGuard.frameDelayMs(
                ExpressiveThermalGuard.Tier.FULL));
        assertEquals(33L, ExpressiveThermalGuard.frameDelayMs(
                ExpressiveThermalGuard.Tier.BALANCED));
        assertEquals(50L, ExpressiveThermalGuard.frameDelayMs(
                ExpressiveThermalGuard.Tier.ECO));
    }

    @Test
    public void ecoAndPausedSuppressParticlesAndEffects() {
        assertTrue(ExpressiveThermalGuard.particlesAllowed(
                ExpressiveThermalGuard.Tier.FULL));
        assertTrue(ExpressiveThermalGuard.particlesAllowed(
                ExpressiveThermalGuard.Tier.BALANCED));
        assertFalse(ExpressiveThermalGuard.particlesAllowed(
                ExpressiveThermalGuard.Tier.ECO));
        assertFalse(ExpressiveThermalGuard.particlesAllowed(
                ExpressiveThermalGuard.Tier.PAUSED));

        assertTrue(ExpressiveThermalGuard.effectsAllowed(
                ExpressiveThermalGuard.Tier.FULL));
        assertTrue(ExpressiveThermalGuard.effectsAllowed(
                ExpressiveThermalGuard.Tier.BALANCED));
        assertFalse(ExpressiveThermalGuard.effectsAllowed(
                ExpressiveThermalGuard.Tier.ECO));
        assertFalse(ExpressiveThermalGuard.effectsAllowed(
                ExpressiveThermalGuard.Tier.PAUSED));
    }
}
