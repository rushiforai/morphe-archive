/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LocketPocketShutterTest {
    private enum Source { SOFTWARE_TAP, HARDWARE_TAP, SOFTWARE_LONG_PRESS, HARDWARE_LONG_PRESS, TIMEOUT }

    @Test public void suppressesOnlySoftwareTapWhileCoveredAndEnabled() {
        for (Source source : Source.values()) {
            if (source == Source.SOFTWARE_TAP) assertTrue(LocketPocketShutter.shouldBlock(source, true, true));
            else assertFalse(LocketPocketShutter.shouldBlock(source, true, true));
            assertFalse(LocketPocketShutter.shouldBlock(source, false, true));
            assertFalse(LocketPocketShutter.shouldBlock(source, true, false));
        }
        assertFalse(LocketPocketShutter.shouldBlock("SOFTWARE_TAP", true, true));
        assertFalse(LocketPocketShutter.shouldBlock(null, true, true));
    }

    @Test public void treatsMissingOrInvalidSensorReadingAsUncovered() {
        assertTrue(LocketPocketShutter.isCovered(0f, 5f));
        assertTrue(LocketPocketShutter.isCovered(4.99f, 5f));
        assertFalse(LocketPocketShutter.isCovered(5f, 5f));
        assertFalse(LocketPocketShutter.isCovered(-1f, 5f));
        assertFalse(LocketPocketShutter.isCovered(Float.NaN, 5f));
        assertFalse(LocketPocketShutter.isCovered(0f, Float.POSITIVE_INFINITY));
        assertFalse(LocketPocketShutter.isCovered(0f, 0f));
    }
}
