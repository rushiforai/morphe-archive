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
// Unit tests for LocketGridOverlay native Compose refresh delegation.

package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;

import me.toidicakhia.extension.locket.ui.LocketComposeBridge;

import org.junit.jupiter.api.Test;

class LocketGridOverlayTest {

    @Test
    void applyRefreshesNativeComposeCameraChannelWithoutDecorViewOverlay() {
        int before = LocketComposeBridge.observeCameraTick();
        LocketGridOverlay.apply(null);
        assertEquals(before + 1, LocketComposeBridge.observeCameraTick());
    }
}
