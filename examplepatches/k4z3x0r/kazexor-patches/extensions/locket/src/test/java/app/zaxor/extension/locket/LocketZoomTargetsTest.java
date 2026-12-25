/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class LocketZoomTargetsTest {
    private static final List<Float> STOPS =
            LocketCameraStudioEngine.parseZoomStops("5x, .5x, 3x, 1x, 2x, 2x");

    @Test
    public void sortsAndWrapsWithinTheActiveHardwareRange() {
        assertEquals(2f, active(1f, 1f, 3f), 0f);
        assertEquals(3f, active(2.5f, 1f, 3f), 0f);
        assertEquals(1f, active(3f, 1f, 3f), 0f);
    }

    @Test
    public void skipsTheReportedStopAfterCameraRounding() {
        assertEquals(3f, active(1.998f, 1f, 3f), 0f);
        assertEquals(1f, active(2.998f, 1f, 3f), 0f);
    }

    @Test
    public void alternateLensIsOptInAndTheGapStaysUnavailable() {
        List<Float> stops = Arrays.asList(.5f, .8f, 1f, 2f);
        assertEquals(.5f, LocketZoomTargets.next(stops, 2f, 1f, 2f, .5f, .7f), 0f);
        assertEquals(1f, LocketZoomTargets.next(stops, .5f, .5f, .7f, 1f, 2f), 0f);
        assertEquals(1f, LocketZoomTargets.next(stops, 2f, 1f, 2f, .7f, .5f), 0f);
    }

    @Test
    public void invalidOrStaleCameraStateHasNoCustomTarget() {
        assertTrue(Float.isNaN(active(Float.NaN, 1f, 3f)));
        assertTrue(Float.isNaN(active(.5f, 1f, 3f)));
        assertTrue(Float.isNaN(active(1f, 0f, 3f)));
        assertTrue(Float.isNaN(active(1f, 3f, 1f)));
    }

    @Test
    public void unsupportedAndInvalidRatiosAreSkippedWithoutClampingThemToNewStops() {
        assertTrue(Float.isNaN(LocketZoomTargets.next(
                Arrays.asList(null, Float.NaN, Float.POSITIVE_INFINITY, 0f, -1f, .5f, 5f),
                1f, 1f, 3f, Float.NaN, Float.NaN)));
        assertEquals(2f, active(2f, 2f, 2f), 0f);
    }

    private static float active(float current, float min, float max) {
        return LocketZoomTargets.next(STOPS, current, min, max, Float.NaN, Float.NaN);
    }
}
