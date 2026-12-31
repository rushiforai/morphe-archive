/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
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
// Unit tests for LocketCameraControls camera preview matching and raw surface fallback gating.

package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LocketCameraControlsTest {

    @BeforeEach
    void setUp() {
        LocketCameraControls.resetObservedCameraViewForTest();
    }

    @AfterEach
    void tearDown() {
        LocketCameraControls.resetObservedCameraViewForTest();
    }

    @Test
    void isNamedCameraClassNameRecognizesObfuscatedAndStandardCameraViews() {
        assertTrue(LocketCameraControls.isNamedCameraClassName("pvb"));
        assertTrue(LocketCameraControls.isNamedCameraClassName("defpackage.pvb"));
        assertTrue(LocketCameraControls.isNamedCameraClassName("androidx.camera.view.PreviewView"));
        assertTrue(LocketCameraControls.isNamedCameraClassName("com.example.CameraView"));
    }

    @Test
    void isNamedCameraClassNameRejectsNonCameraAndBlankClassNames() {
        assertFalse(LocketCameraControls.isNamedCameraClassName("android.view.TextureView"));
        assertFalse(LocketCameraControls.isNamedCameraClassName("android.view.SurfaceView"));
        assertFalse(LocketCameraControls.isNamedCameraClassName("x9c"));
        assertFalse(LocketCameraControls.isNamedCameraClassName("defpackage.pvb2"));
        assertFalse(LocketCameraControls.isNamedCameraClassName("defpackage.xpvb"));
        assertFalse(LocketCameraControls.isNamedCameraClassName("defpackage.pvb$Inner"));
        assertFalse(LocketCameraControls.isNamedCameraClassName(null));
        assertFalse(LocketCameraControls.isNamedCameraClassName(""));
    }

    @Test
    void shouldAllowRawSurfaceFallbackRequiresNeitherNamedCameraNorHistoryActive() {
        assertFalse(LocketCameraControls.shouldAllowRawSurfaceFallback(true, false));
        assertFalse(LocketCameraControls.shouldAllowRawSurfaceFallback(false, true));
        assertFalse(LocketCameraControls.shouldAllowRawSurfaceFallback(true, true));
        assertTrue(LocketCameraControls.shouldAllowRawSurfaceFallback(false, false));
    }

    @Test
    void previewLookupsAreNullSafe() {
        assertNull(LocketCameraControls.findPreviewHost(null));
        assertNull(LocketCameraControls.findPreviewRect(null, null));
        assertNull(LocketCameraControls.findNamedPreviewRect(null, null));
        assertNull(LocketCameraControls.findPreviewView(null, null, null));
    }
}
