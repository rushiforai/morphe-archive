/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-10.
 */

package app.morphe.extension.youtube.settings.preference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class OverlayButtonDragMathTest {
    private static final int ROW = 100;
    private static final int COUNT = 16;

    /** The slot of a finger at the vertical center of the row that is at this place in an unscrolled list. */
    private static float centerOf(int row) {
        return row * ROW + ROW / 2f;
    }

    @Test
    public void scrollOffsetCountsTheRowsAboveAndTheCutOffPartOfTheFirstRow() {
        assertEquals(0, OverlayButtonDragMath.scrollOffset(0, 0, ROW));
        assertEquals(0, OverlayButtonDragMath.scrollOffset(3, 300, ROW));
        assertEquals(1000 + 30, OverlayButtonDragMath.scrollOffset(10, -30, ROW));
    }

    @Test
    public void draggingDownByTwoRowsLandsTwoSlotsLowerWithoutScroll() {
        int start = OverlayButtonDragMath.slotAt(centerOf(0), 0, ROW, COUNT);
        int end = OverlayButtonDragMath.slotAt(centerOf(2), 0, ROW, COUNT);
        assertEquals(0, start);
        assertEquals(2, end);
    }

    @Test
    public void draggingUpByTwoRowsLandsTwoSlotsHigher() {
        int start = OverlayButtonDragMath.slotAt(centerOf(9), 0, ROW, COUNT);
        int end = OverlayButtonDragMath.slotAt(centerOf(7), 0, ROW, COUNT);
        assertEquals(9, start);
        assertEquals(7, end);
    }

    @Test
    public void slotIsTheSameForAnyScrollOffsetOfTheSameContentPoint() {
        // The row 7 is under a finger at y=170 when the list is scrolled by 530, whichever way it got there.
        int offset = OverlayButtonDragMath.scrollOffset(5, -30, ROW);
        assertEquals(530, offset);
        assertEquals(7, OverlayButtonDragMath.slotAt(170, offset, ROW, COUNT));

        // The same finger position after the list scrolled by two more rows is two slots lower.
        assertEquals(9, OverlayButtonDragMath.slotAt(170, offset + 2 * ROW, ROW, COUNT));
    }

    @Test
    public void draggingDownByTwoRowsWithAScrolledListLandsTwoSlotsLower() {
        int offset = OverlayButtonDragMath.scrollOffset(4, -20, ROW);
        int startY = 150;
        int start = OverlayButtonDragMath.slotAt(startY, offset, ROW, COUNT);
        int end = OverlayButtonDragMath.slotAt(startY + 2 * ROW, offset, ROW, COUNT);
        assertEquals(start + 2, end);
    }

    @Test
    public void slotIsClampedToTheListAtBothEnds() {
        assertEquals(0, OverlayButtonDragMath.slotAt(-500, 0, ROW, COUNT));
        assertEquals(0, OverlayButtonDragMath.slotAt(-1, 0, ROW, COUNT));
        assertEquals(COUNT - 1, OverlayButtonDragMath.slotAt(COUNT * ROW + 500, 0, ROW, COUNT));
        assertEquals(COUNT - 1, OverlayButtonDragMath.slotAt(50, (COUNT - 1) * ROW, ROW, COUNT));
        assertEquals(-1, OverlayButtonDragMath.slotAt(50, 0, ROW, 0));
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
