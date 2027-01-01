/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-10.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.settings.preference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class OverlayButtonDragMathTest {
    @Test
    public void dropsRespectIconMidpointsAndEmptySpaceAtBothEnds() {
        assertEquals(0, OverlayButtonDragMath.insertionIndex(100, 48, 0));
        assertEquals(0, OverlayButtonDragMath.insertionIndex(-50, 48, 4));
        assertEquals(1, OverlayButtonDragMath.insertionIndex(71, 48, 4));
        assertEquals(2, OverlayButtonDragMath.insertionIndex(73, 48, 4));
        assertEquals(4, OverlayButtonDragMath.insertionIndex(250, 48, 4));
    }

    @Test
    public void edgeScrollOnlyHappensInsideTheBands() {
        int height = 440;
        int band = 36;
        int max = 8;

        assertEquals(0, OverlayButtonDragMath.edgeScrollStep(band, height, band, max));
        assertEquals(0, OverlayButtonDragMath.edgeScrollStep(height / 2f, height, band, max));
        assertEquals(0, OverlayButtonDragMath.edgeScrollStep(height - band, height, band, max));

        assertTrue(OverlayButtonDragMath.edgeScrollStep(band - 1, height, band, max) < 0);
        assertTrue(OverlayButtonDragMath.edgeScrollStep(height - band + 1, height, band, max) > 0);
    }

    @Test
    public void edgeScrollGrowsWithDepthAndNeverExceedsTheMaximum() {
        int height = 440;
        int band = 36;
        int max = 8;

        int shallow = OverlayButtonDragMath.edgeScrollStep(height - band + 4, height, band, max);
        int deep = OverlayButtonDragMath.edgeScrollStep(height - 4, height, band, max);
        assertTrue(shallow >= 1);
        assertTrue(deep > shallow);
        assertEquals(max, OverlayButtonDragMath.edgeScrollStep(height + 300, height, band, max));
        assertEquals(-max, OverlayButtonDragMath.edgeScrollStep(-300, height, band, max));
        assertEquals(-1, OverlayButtonDragMath.edgeScrollStep(band - 1, height, band, max));
    }

    @Test
    public void edgeScrollIsOffWithoutAViewOrABand() {
        assertEquals(0, OverlayButtonDragMath.edgeScrollStep(0, 0, 36, 8));
        assertEquals(0, OverlayButtonDragMath.edgeScrollStep(0, 440, 0, 8));
        assertEquals(0, OverlayButtonDragMath.edgeScrollStep(0, 440, 36, 0));
    }
}
