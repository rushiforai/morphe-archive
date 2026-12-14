/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.locket;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Regression tests for LOCKET-NEW-01 (Camera color/filter control visibility policy). */
public class LocketCameraColorControlTest {

    @Test
    public void hiddenWhenViewfinderIconsDisabled() {
        assertFalse(LocketGridDrawable.shouldShowColorControlButton(false, true, true, true, true));
    }

    @Test
    public void visibleWhenLiveFiltersAndQuickToggleEnabled() {
        assertTrue(LocketGridDrawable.shouldShowColorControlButton(true, true, true, false, false));
    }

    @Test
    public void visibleWhenOnlyProColorToneOrLutActive() {
        assertTrue(LocketGridDrawable.shouldShowColorControlButton(true, false, false, true, false));
        assertTrue(LocketGridDrawable.shouldShowColorControlButton(true, false, false, false, true));
    }

    @Test
    public void hiddenWhenAllColorStudiosOff() {
        assertFalse(LocketGridDrawable.shouldShowColorControlButton(true, false, true, false, false));
        assertFalse(LocketGridDrawable.shouldShowColorControlButton(true, true, false, false, false));
    }
}
