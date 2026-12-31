package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LocketPocketShutterTest {
    @Test
    void blocksOnlyNewCapturesWithEnabledListeningCoveredSensor() {
        assertTrue(LocketPocketShutter.shouldBlock(true, true, true, false));
        assertFalse(LocketPocketShutter.shouldBlock(false, true, true, false));
        assertFalse(LocketPocketShutter.shouldBlock(true, false, true, false));
        assertFalse(LocketPocketShutter.shouldBlock(true, true, false, false));
        assertFalse(LocketPocketShutter.shouldBlock(true, true, true, true));
    }

    @Test
    void proximityUsesMaximumRangeAsFarBoundary() {
        assertTrue(LocketPocketShutter.isNear(0f, 5f));
        assertTrue(LocketPocketShutter.isNear(4.9f, 5f));
        assertFalse(LocketPocketShutter.isNear(5f, 5f));
        assertFalse(LocketPocketShutter.isNear(Float.NaN, 5f));
        assertFalse(LocketPocketShutter.isNear(-1f, 5f));
    }
}
