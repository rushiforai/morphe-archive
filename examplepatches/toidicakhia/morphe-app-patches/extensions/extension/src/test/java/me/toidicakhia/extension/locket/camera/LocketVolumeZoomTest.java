/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Unit tests for LocketVolumeZoom stop selection helpers.

package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LocketVolumeZoomTest {

    private static final float[] STOPS = {0.5f, 1.0f, 2.0f, 3.0f, 5.0f};

    @Test
    void nextStopStepsUpAndWrapsWithinBounds() {
        assertEquals(2.0f, LocketVolumeZoom.nextStop(1.0f, 0.5f, 5.0f, STOPS), 1e-5f);
        assertEquals(3.0f, LocketVolumeZoom.nextStop(2.0f, 0.5f, 5.0f, STOPS), 1e-5f);
        assertEquals(0.5f, LocketVolumeZoom.nextStop(5.0f, 0.5f, 5.0f, STOPS), 1e-5f);
        // Restricted range filters out 0.5x and 5.0x.
        assertEquals(1.0f, LocketVolumeZoom.nextStop(3.0f, 1.0f, 3.0f, STOPS), 1e-5f);
    }

    @Test
    void prevStopStepsDownAndWrapsWithinBounds() {
        assertEquals(1.0f, LocketVolumeZoom.prevStop(2.0f, 0.5f, 5.0f, STOPS), 1e-5f);
        assertEquals(0.5f, LocketVolumeZoom.prevStop(1.0f, 0.5f, 5.0f, STOPS), 1e-5f);
        assertEquals(5.0f, LocketVolumeZoom.prevStop(0.5f, 0.5f, 5.0f, STOPS), 1e-5f);
        // Restricted range filters out 0.5x and 5.0x.
        assertEquals(3.0f, LocketVolumeZoom.prevStop(1.0f, 1.0f, 3.0f, STOPS), 1e-5f);
    }

    @Test
    void nanCurrentReturnsFirstOrLastInRangeStop() {
        assertEquals(1.0f, LocketVolumeZoom.nextStop(Float.NaN, 1.0f, 3.0f, STOPS), 1e-5f);
        assertEquals(3.0f, LocketVolumeZoom.prevStop(Float.NaN, 1.0f, 3.0f, STOPS), 1e-5f);
    }

    @Test
    void emptyNullOrOutOfRangeStopsReturnNaN() {
        assertTrue(Float.isNaN(LocketVolumeZoom.nextStop(1.0f, 1.0f, 3.0f, null)));
        assertTrue(Float.isNaN(LocketVolumeZoom.prevStop(1.0f, 1.0f, 3.0f, new float[0])));
        assertTrue(Float.isNaN(LocketVolumeZoom.nextStop(1.0f, 10.0f, 20.0f, STOPS)));
        assertTrue(Float.isNaN(LocketVolumeZoom.prevStop(1.0f, 10.0f, 20.0f, STOPS)));
    }
}
