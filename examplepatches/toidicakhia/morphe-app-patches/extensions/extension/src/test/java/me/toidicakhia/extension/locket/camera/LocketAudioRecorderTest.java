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
// Tests for extension-side microphone capture decisions and alignment.

package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LocketAudioRecorderTest {

    @Test
    void captureRequiresEnabledToggleAndPermission() {
        assertTrue(LocketAudioRecorder.resolveShouldCapture(false, true, true, true));
        assertFalse(LocketAudioRecorder.resolveShouldCapture(true, true, true, true));
        assertFalse(LocketAudioRecorder.resolveShouldCapture(false, false, true, true));
        assertFalse(LocketAudioRecorder.resolveShouldCapture(false, true, false, true));
        assertFalse(LocketAudioRecorder.resolveShouldCapture(false, true, true, false));
    }

    @Test
    void audioOffsetMatchesStartLatencyAndIsBounded() {
        assertEquals(0L, LocketAudioRecorder.resolveAudioOffsetUs(0L, 5L));
        assertEquals(125_000L, LocketAudioRecorder.resolveAudioOffsetUs(1_000_000L, 126_000_000L));
        assertEquals(-75_000L, LocketAudioRecorder.resolveAudioOffsetUs(100_000_000L, 25_000_000L));
        assertEquals(2_000_000L,
                LocketAudioRecorder.resolveAudioOffsetUs(1_000_000L, 9_000_000_000L));
        assertEquals(-2_000_000L,
                LocketAudioRecorder.resolveAudioOffsetUs(9_000_000_000L, 1_000_000L));
    }
}
