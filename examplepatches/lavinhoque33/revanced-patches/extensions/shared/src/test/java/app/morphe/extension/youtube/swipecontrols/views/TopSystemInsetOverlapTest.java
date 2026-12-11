/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-10.
 */
package app.morphe.extension.youtube.swipecontrols.views;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class TopSystemInsetOverlapTest {

    @Test
    public void edgeToEdgeViewIsMovedBelowTheWholeInset() {
        assertEquals(96, SwipeControlsOverlayLayoutKt.topSystemInsetOverlap(96, 0));
    }

    @Test
    public void viewPartlyUnderTheInsetIsMovedByTheOverlapOnly() {
        assertEquals(36, SwipeControlsOverlayLayoutKt.topSystemInsetOverlap(96, 60));
    }

    @Test
    public void viewAlreadyBelowTheInsetOrWithoutInsetIsNotMoved() {
        assertEquals(0, SwipeControlsOverlayLayoutKt.topSystemInsetOverlap(96, 96));
        assertEquals(0, SwipeControlsOverlayLayoutKt.topSystemInsetOverlap(96, 300));
        assertEquals(0, SwipeControlsOverlayLayoutKt.topSystemInsetOverlap(0, 0));
    }
}
