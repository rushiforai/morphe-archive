/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.shortsseekbar;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class SeekbarGeometryTest {
    @Test
    public void navigationSpaceIsNotSubtractedTwice() {
        // The same window with the bottom navigation bar shown and hidden.
        assertEquals(400, SeekbarGeometry.lift(872, 72, 50));
        assertEquals(428, SeekbarGeometry.lift(928, 72, 50));
        assertEquals(72, 872 - SeekbarGeometry.lift(872, 72, 100));
        assertEquals(72, 928 - SeekbarGeometry.lift(928, 72, 100));
    }

    @Test
    public void smallWindowOrTransientLayoutNeverMovesBarDown() {
        assertEquals(0, SeekbarGeometry.lift(48, 72, 100));
        assertEquals(0, SeekbarGeometry.lift(-12, 72, 50));
        assertEquals(0, SeekbarGeometry.lift(928, 72, 0));
    }
}
