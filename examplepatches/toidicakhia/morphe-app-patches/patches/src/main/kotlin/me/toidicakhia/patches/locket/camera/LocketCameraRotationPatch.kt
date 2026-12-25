/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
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
// Camera orientation rotation.

package me.toidicakhia.patches.locket.camera

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketConfigTogglePatch

/**
 * Lets the camera viewfinder rotate with the device by publishing
 * `android_orientation_rotation_enabled=true` (the stock camera config
 * disables rotation when this key is present and false). Applies after
 * restart.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketCameraRotationPatch = locketConfigTogglePatch(
    name = "Camera orientation rotation",
    description = "Rotates camera controls and captured photo orientation when holding the phone " +
        "sideways while keeping the screen in portrait. Applies after restart.",
    category = LocketCategories.CAMERA,
    markMethod = "markCameraRotationPatchApplied",
)
