/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SearchCursorMotionTest {
    private final SearchCursorMotion cursor = new SearchCursorMotion();

    @Test
    public void rapidReversalStartsAtLastDrawnPositionAndRefocusDoesNotGlideFromOldText() {
        cursor.update(0, 0, 10);
        cursor.update(10, 4, 90);
        cursor.update(90, 4, 90);
        assertEquals(70f, cursor.x, 0f);

        cursor.update(100, 1, 30);
        assertEquals(70f, cursor.x, 0f);
        cursor.update(260, 1, 30);
        assertEquals(30f, cursor.x, 0f);

        cursor.reset();
        cursor.update(270, 1, 200);
        assertEquals(200f, cursor.x, 0f);
        assertTrue(cursor.delay > 0);
    }

    @Test
    public void idleRedrawDoesNotPostponeFadeAndEachScheduledFrameChangesOpacity() {
        cursor.update(0, 0, 10);
        long firstFade = cursor.delay;
        cursor.update(500, 0, 10);
        assertEquals(firstFade, 500 + cursor.delay);

        long now = 500;
        while (now < 1700) {
            int previous = cursor.alpha;
            assertTrue(cursor.delay > 0);
            now += cursor.delay;
            cursor.update(now, 0, 10);
            assertNotEquals(previous, cursor.alpha);
            if (now == 1100) assertEquals(0, cursor.alpha);
        }
        assertEquals(1700, now);
        assertEquals(255, cursor.alpha);
    }

    @Test
    public void editAtSameHorizontalPositionRestoresInvisibleCursorWithoutPostingMovementFrames() {
        cursor.update(0, 2, 40);
        cursor.update(1100, 2, 40);
        assertEquals(0, cursor.alpha);

        cursor.update(1101, 3, 40);
        assertEquals(255, cursor.alpha);
        assertTrue(cursor.delay >= 500);
    }
}
