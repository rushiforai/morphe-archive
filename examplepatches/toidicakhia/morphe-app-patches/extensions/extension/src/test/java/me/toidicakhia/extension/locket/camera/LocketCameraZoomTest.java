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
// Tests for LocketCameraZoom session reflection cache and bounds updates.

package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LocketCameraZoomTest {

    public static final class StateWithoutZ {
    }

    public static final class StateWithZ {
        public final Object Z;

        StateWithZ(Object session) {
            this.Z = session;
        }
    }

    public static final class PolymorphicController {
        public final Object i;

        PolymorphicController(Object state) {
            this.i = state;
        }
    }

    @Test
    void polymorphicStateWithoutZDoesNotPoisonControllerSessionCache() {
        PolymorphicController withoutZ = new PolymorphicController(new StateWithoutZ());
        PolymorphicController withOpenZ = new PolymorphicController(new StateWithZ(new Object()));
        PolymorphicController withNullZ = new PolymorphicController(new StateWithZ(null));

        // First call sees a runtime state subclass without field "Z".
        assertFalse(LocketCameraZoom.hasOpenSession(withoutZ));
        // Second instance of the exact same controller class has a state subclass with non-null "Z".
        assertTrue(LocketCameraZoom.hasOpenSession(withOpenZ));
        // Same state subclass with null "Z" still reports closed.
        assertFalse(LocketCameraZoom.hasOpenSession(withNullZ));
        // Cached negative result for StateWithoutZ remains false.
        assertFalse(LocketCameraZoom.hasOpenSession(withoutZ));
    }

    @Test
    void captureUpdatesZoomBoundsForExistingController() {
        PolymorphicController controller = new PolymorphicController(new StateWithZ(new Object()));
        LocketCameraZoom.captureActive(controller, 1.0f, 5.0f);
        assertEquals(1.0f, LocketCameraZoom.capturedMinZoom(false));
        assertEquals(5.0f, LocketCameraZoom.capturedMaxZoom(false));

        LocketCameraZoom.captureActive(controller, 0.5f, 10.0f);
        assertEquals(0.5f, LocketCameraZoom.capturedMinZoom(false));
        assertEquals(10.0f, LocketCameraZoom.capturedMaxZoom(false));
    }
}
