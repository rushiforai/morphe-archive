/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.appearance;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class CustomFontWeightClampTest {
    @Test
    public void clampsInvalidWeightsToAndroidApi28ValidBounds() {
        assertEquals(400, CustomFont.clampWeight(0, false));
        assertEquals(700, CustomFont.clampWeight(0, true));
        assertEquals(400, CustomFont.clampWeight(-1, false));
        assertEquals(700, CustomFont.clampWeight(-100, true));
        assertEquals(1, CustomFont.clampWeight(1, false));
        assertEquals(500, CustomFont.clampWeight(500, false));
        assertEquals(1000, CustomFont.clampWeight(1000, true));
        assertEquals(1000, CustomFont.clampWeight(1200, false));
    }
}
