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

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import org.junit.jupiter.api.Test;

class LocketCameraZoomTest {

    public static final class StateWithoutZ {}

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

    public static final class RatioValueA {
        public final float a;

        RatioValueA(float ratio) {
            this.a = ratio;
        }
    }

    public static final class RatioStateA {
        public final AtomicReference<Object> i;
        public final Object Z = new Object();

        RatioStateA(Object value) {
            this.i = new AtomicReference<>(value);
        }
    }

    public static final class RatioControllerA {
        public final Object i;

        RatioControllerA(Object state) {
            this.i = state;
        }
    }

    public static final class RatioValueB {
        public final float a;
        public final int padding = 7;

        RatioValueB(float ratio) {
            this.a = ratio;
        }
    }

    public static final class RatioStateB {
        public final Object i;
        public final Object Z = new Object();

        RatioStateB(Object value) {
            this.i = value;
        }
    }

    public static final class RatioControllerB {
        public final Object i;
        public final String tag = "B";

        RatioControllerB(Object state) {
            this.i = state;
        }
    }

    public static final class ControllerWithoutI {
        public final Object other = new Object();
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

    @Test
    void currentRatioUsesPerClassFieldCachesAcrossMultipleControllerTypes() {
        // First capture a class lacking field "i" to ensure a negative lookup does not poison others.
        ControllerWithoutI noHolder = new ControllerWithoutI();
        LocketCameraZoom.captureActive(noHolder, 1.0f, 2.0f);
        assertTrue(Float.isNaN(LocketCameraZoom.currentRatio(false)));

        // Controller A uses AtomicReference<RatioValueA>.
        RatioControllerA ctrlA = new RatioControllerA(new RatioStateA(new RatioValueA(1.75f)));
        LocketCameraZoom.captureActive(ctrlA, 1.0f, 5.0f);
        assertEquals(1.75f, LocketCameraZoom.currentRatio(false), 1e-5f);

        // Controller B uses a direct RatioValueB (distinct controller, state, and value classes).
        RatioControllerB ctrlB = new RatioControllerB(new RatioStateB(new RatioValueB(3.25f)));
        LocketCameraZoom.captureActive(ctrlB, 0.5f, 10.0f);
        assertEquals(3.25f, LocketCameraZoom.currentRatio(false), 1e-5f);

        // Switching back to Controller A still reads its own cached fields accurately.
        LocketCameraZoom.captureActive(ctrlA, 1.0f, 5.0f);
        assertEquals(1.75f, LocketCameraZoom.currentRatio(false), 1e-5f);
    }

    @Test
    void pruneTrackedEnforcesMaxTrackedEvenWhenAllSessionsAreOpen() throws Exception {
        for (int i = 0; i < 24; i++) {
            PolymorphicController open = new PolymorphicController(new StateWithZ(new Object()));
            LocketCameraZoom.capture(open, 1.0f, 4.0f);
        }
        ReflectField trackedField = Reflect.declaredField(LocketCameraZoom.class, "TRACKED");
        List<?> tracked = (List<?>) trackedField.get(null);
        assertTrue(tracked.size() <= 16, "Expected TRACKED <= 16, got " + tracked.size());
    }
}
