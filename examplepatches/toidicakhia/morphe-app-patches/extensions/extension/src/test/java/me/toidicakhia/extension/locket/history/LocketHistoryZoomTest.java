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
package me.toidicakhia.extension.locket.history;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.camera.LocketRecordVideo;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class LocketHistoryZoomTest {

    @AfterEach
    void tearDown() {
        LocketSettings.unmarkApplied("recordVideo");
    }

    @Test
    void stepPanTracksTranslationAtZeroAndNinetyDegrees() {
        float[] out = new float[2];
        LocketHistoryZoom.stepPan(0f, 0f, 20f, -10f, 2f, 2f, 0f, out);
        assertEquals(40f, out[0], 1e-3f);
        assertEquals(-20f, out[1], 1e-3f);

        // Zooming further scales the existing offset proportionally instead of snapping to centre.
        LocketHistoryZoom.stepPan(out[0], out[1], 0f, 0f, 2f, 3f, 0f, out);
        assertEquals(60f, out[0], 1e-3f);
        assertEquals(-30f, out[1], 1e-3f);

        // At 90 degrees clockwise, local +X maps to screen +Y and local +Y maps to screen -X.
        LocketHistoryZoom.stepPan(0f, 0f, 10f, 5f, 2f, 2f, 90f, out);
        assertEquals(-10f, out[0], 1e-3f);
        assertEquals(20f, out[1], 1e-3f);

        // Zooming back to 1.0 resets translation to zero.
        LocketHistoryZoom.stepPan(60f, -30f, 10f, 10f, 2f, 1f, 0f, out);
        assertEquals(0f, out[0], 1e-3f);
        assertEquals(0f, out[1], 1e-3f);
    }

    @Test
    void computeClampedTranslationClampsEdgesAndInterpolatesRelease() {
        LocketHistoryZoom.PanState state = new LocketHistoryZoom.PanState();
        float[] out = new float[2];

        // At 2x on a 1000x1000 card, max translation is +/-500px.
        state.tx = 900f;
        state.ty = -800f;
        LocketHistoryZoom.computeClampedTranslation(state, 2f, 1000f, 1000f, out);
        assertEquals(500f, out[0], 1e-3f);
        assertEquals(-500f, out[1], 1e-3f);
        assertEquals(500f, state.tx, 1e-3f);
        assertEquals(-500f, state.ty, 1e-3f);

        // During release from 3x down to 2x (halfway to 1x), offset scales to 50%.
        state.releasing = true;
        state.releaseZoom = 3f;
        state.releaseTx = 400f;
        state.releaseTy = -200f;
        LocketHistoryZoom.computeClampedTranslation(state, 2f, 1000f, 1000f, out);
        assertEquals(200f, out[0], 1e-3f);
        assertEquals(-100f, out[1], 1e-3f);

        // Returning to 1x zeroes translation and clears releasing state.
        LocketHistoryZoom.computeClampedTranslation(state, 1f, 1000f, 1000f, out);
        assertEquals(0f, out[0], 1e-3f);
        assertEquals(0f, out[1], 1e-3f);
        assertFalse(state.releasing);
    }

    @Test
    void shouldHideModePillFollowsSettingAndAppliedState() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        ReflectField cachedField = Reflect.declaredField(LocketPreferences.class, "cachedPreferences");
        Object previous = cachedField.get(null);
        cachedField.set(null, prefs);
        try {
            LocketSettings.unmarkApplied("recordVideo");
            LocketSettings.HIDE_CAMERA_MODE_PILL.set(prefs, true);
            assertFalse(LocketRecordVideo.shouldHideModePill());

            LocketSettings.markApplied("recordVideo");
            LocketSettings.HIDE_CAMERA_MODE_PILL.set(prefs, false);
            assertFalse(LocketRecordVideo.shouldHideModePill());

            LocketSettings.HIDE_CAMERA_MODE_PILL.set(prefs, true);
            assertTrue(LocketRecordVideo.shouldHideModePill());
        } finally {
            cachedField.set(null, previous);
        }
    }
}
