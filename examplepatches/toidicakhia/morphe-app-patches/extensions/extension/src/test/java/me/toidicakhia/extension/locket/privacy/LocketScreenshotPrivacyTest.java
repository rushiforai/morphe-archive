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
// Handles screenshot privacy tests for Locket.

package me.toidicakhia.extension.locket.privacy;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import me.toidicakhia.extension.locket.lock.LocketBiometricLock;

class LocketScreenshotPrivacyTest {

    @Test
    void shouldSkipClearFlagsRespectsBiometricLockState() {
        assertTrue(LocketScreenshotPrivacy.shouldSkipClearFlags(true),
                "Must skip clearing FLAG_SECURE while biometric lock is active");
        assertFalse(LocketScreenshotPrivacy.shouldSkipClearFlags(false),
                "Must allow clearing FLAG_SECURE when biometric lock is inactive");
    }

    @Test
    void biometricLockDefaultsToUnlocked() {
        assertFalse(LocketBiometricLock.isLocked(),
                "LocketBiometricLock.isLocked() must default to false");
    }
}
