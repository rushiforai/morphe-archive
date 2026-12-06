/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-05.
 */

package app.morphe.extension.youtube.swipecontrols.controller.gesture.core;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import app.morphe.extension.youtube.swipecontrols.controller.gesture.core.SwipeDetector.SwipeDirection;

public class SwipeDetectorTest {
    private static final float PLAIN = 1f;
    private static final float SHORTS = 1.5f;

    @Test
    public void plainDominanceNeverLeavesAMovementUndecided() {
        for (int x = -10; x <= 10; x++) {
            for (int y = -10; y <= 10; y++) {
                if (x == 0 && y == 0) continue;

                SwipeDirection direction = SwipeDetectorKt.classifySwipe(x, y, PLAIN);
                assertEquals("(" + x + ", " + y + ")",
                        Math.abs(y) > Math.abs(x) ? SwipeDirection.VERTICAL : SwipeDirection.HORIZONTAL,
                        direction);
            }
        }
    }

    @Test
    public void shortsKeepsDiagonalMovementForTheNativePager() {
        assertEquals(SwipeDirection.NONE, SwipeDetectorKt.classifySwipe(10f, 10f, SHORTS));
        assertEquals(SwipeDirection.NONE, SwipeDetectorKt.classifySwipe(14f, 10f, SHORTS));
        assertEquals(SwipeDirection.NONE, SwipeDetectorKt.classifySwipe(-14f, -10f, SHORTS));
    }

    @Test
    public void shortsLocksHorizontalOnlyWhenItClearlyDominates() {
        assertEquals(SwipeDirection.HORIZONTAL, SwipeDetectorKt.classifySwipe(15f, 10f, SHORTS));
        assertEquals(SwipeDirection.HORIZONTAL, SwipeDetectorKt.classifySwipe(-40f, 3f, SHORTS));
        assertEquals(SwipeDirection.HORIZONTAL, SwipeDetectorKt.classifySwipe(30f, 0f, SHORTS));
    }

    @Test
    public void shortsStillLocksVerticalSwipesImmediately() {
        assertEquals(SwipeDirection.VERTICAL, SwipeDetectorKt.classifySwipe(9f, 10f, SHORTS));
        assertEquals(SwipeDirection.VERTICAL, SwipeDetectorKt.classifySwipe(0f, -30f, SHORTS));
    }
}
