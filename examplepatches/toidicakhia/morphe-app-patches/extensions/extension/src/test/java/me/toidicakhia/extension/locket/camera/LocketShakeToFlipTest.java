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
package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LocketShakeToFlipTest {

    private final LocketShakeToFlip.FlickDetector detector = new LocketShakeToFlip.FlickDetector();

    @Test
    void detectsOpposingPeaksAlongAnyAxis() {
        settle(0, 160);
        assertFalse(detector.sample(180, 12, 9.8f, 0));
        assertTrue(detector.sample(240, -12, 9.8f, 0));

        settle(260, 1300);
        assertFalse(detector.sample(1320, 0, -2.2f, 0));
        assertTrue(detector.sample(1380, 0, 21.8f, 0));

        settle(1400, 2440);
        assertFalse(detector.sample(2460, 0, 9.8f, -12));
        assertTrue(detector.sample(2520, 0, 9.8f, 12));
    }

    @Test
    void ignoresSlowTiltAndIsolatedBumps() {
        settle(0, 160);
        for (int step = 0; step <= 60; step++) {
            double angle = step * Math.PI / 120;
            assertFalse(detector.sample(180 + step * 20L,
                    9.8f * (float) Math.sin(angle), 9.8f * (float) Math.cos(angle), 0));
        }
        assertFalse(detector.sample(1400, 23, 0, 0));
        assertFalse(detector.sample(1460, 9.8f, 0, 0));
    }

    @Test
    void rejectsPeaksOnDifferentAxesOrOutsideTheFlickWindow() {
        settle(0, 160);
        assertFalse(detector.sample(180, 12, 9.8f, 0));
        assertFalse(detector.sample(240, 0, 9.8f, -12));
        assertFalse(detector.sample(400, 0, 9.8f, 0));
        assertFalse(detector.sample(460, -12, 9.8f, 0));
    }

    @Test
    void suppressesRepeatedMotionUntilCooldownAndQuietPeriodPass() {
        settle(0, 160);
        assertFalse(detector.sample(180, 12, 9.8f, 0));
        assertTrue(detector.sample(240, -12, 9.8f, 0));

        // Preview rebinding can interrupt the sensor stream after the flip.
        detector.reset();
        settle(260, 420);
        assertFalse(detector.sample(440, 12, 9.8f, 0));
        assertFalse(detector.sample(500, -12, 9.8f, 0));
        for (long time = 520; time <= 1400; time += 60) {
            int direction = (time - 520) % 120 == 0 ? 1 : -1;
            assertFalse(detector.sample(time, direction * 12, 9.8f, 0));
        }

        settle(1420, 1700);
        assertFalse(detector.sample(1720, 12, 9.8f, 0));
        assertTrue(detector.sample(1780, -12, 9.8f, 0));
    }

    @Test
    void dropsPartialGestureWhenPreviewIsInterrupted() {
        settle(0, 160);
        assertFalse(detector.sample(180, 12, 9.8f, 0));
        detector.reset();
        assertFalse(detector.sample(240, -12, 9.8f, 0));
    }

    private void settle(long start, long end) {
        for (long time = start; time <= end; time += 20) {
            assertFalse(detector.sample(time, 0, 9.8f, 0));
        }
    }
}
