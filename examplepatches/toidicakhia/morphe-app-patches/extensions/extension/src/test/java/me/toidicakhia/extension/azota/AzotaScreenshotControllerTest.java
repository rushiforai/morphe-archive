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
package me.toidicakhia.extension.azota;

import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AzotaScreenshotControllerTest {

    @BeforeEach
    void setUp() {
        AzotaSettings.resetForTest();
        AzotaScreenshotController.resetForTest();
    }

    @Test
    void secureRequestedPreservedWhenDelegatedToScreenshotOn() {
        assertFalse(AzotaScreenshotController.wasSecureRequested());
        // Simulate screenshotOff(): onSecureRequested(true) -> delegates to screenshotOn()
        // which calls onSecureRequested(false) -> screenshotOff() restores onSecureRequested(true).
        AzotaScreenshotController.onSecureRequested(true);
        assertTrue(AzotaScreenshotController.wasSecureRequested());
        AzotaScreenshotController.onSecureRequested(false);
        assertFalse(AzotaScreenshotController.wasSecureRequested());
        AzotaScreenshotController.onSecureRequested(true);
        assertTrue(AzotaScreenshotController.wasSecureRequested());
    }

    @Test
    void applyFlagSecureStateHandlesNullSafely() {
        AzotaScreenshotController.applyFlagSecureState(null);
    }

    @Test
    void applyCaptureCallbackStateHonorsSubAndMasterToggles() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        AzotaSettings.setPrefsForTest(prefs, new InMemorySharedPreferences());
        FakeNoScreenshotPlugin fake = new FakeNoScreenshotPlugin();
        AzotaScreenshotController.registerPlugin(fake, "regCb", "unregCb");

        assertTrue(AzotaScreenshotController.applyCaptureCallbackState());
        assertEquals(1, fake.unregCount);
        assertEquals(0, fake.regCount);

        AzotaSettings.SUPPRESS_CAPTURE_CALLBACKS.set(prefs, false);
        assertTrue(AzotaScreenshotController.applyCaptureCallbackState());
        assertEquals(1, fake.regCount);

        // Master toggle OFF overrides child ON and re-registers callbacks
        AzotaSettings.SUPPRESS_CAPTURE_CALLBACKS.set(prefs, true);
        AzotaSettings.ALLOW_SCREENSHOTS_MASTER.set(prefs, false);
        assertTrue(AzotaScreenshotController.applyCaptureCallbackState());
        assertEquals(2, fake.regCount);

        AzotaScreenshotController.clearPlugin();
        assertFalse(AzotaScreenshotController.applyCaptureCallbackState());
    }

    @Test
    void applyCaptureCallbackStateReturnsFalseOnMissingOrThrowingMethod() {
        FakeNoScreenshotPlugin fake = new FakeNoScreenshotPlugin();
        AzotaScreenshotController.registerPlugin(fake, "missing", "missing");
        assertFalse(AzotaScreenshotController.applyCaptureCallbackState());

        AzotaScreenshotController.registerPlugin(fake, "throwingMethod", "throwingMethod");
        assertFalse(AzotaScreenshotController.applyCaptureCallbackState());
    }

    private static final class FakeNoScreenshotPlugin {
        int regCount;
        int unregCount;

        private void regCb() {
            regCount++;
        }

        private void unregCb() {
            unregCount++;
        }

        private void throwingMethod() {
            throw new IllegalStateException("boom");
        }
    }
}
