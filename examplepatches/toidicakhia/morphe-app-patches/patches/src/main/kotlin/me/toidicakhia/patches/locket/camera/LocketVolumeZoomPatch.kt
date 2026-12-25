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
// Volume up/down step through zoom stops while the camera is open.

package me.toidicakhia.patches.locket.camera

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketActivityHookPatch
import me.toidicakhia.patches.locket.locketCameraControlsPatch

/**
 * Makes the volume keys step through zoom stops while the camera
 * controls are visible (switch in Locket Extra, off by default);
 * outside the camera they keep controlling media volume.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketVolumeZoomPatch = locketActivityHookPatch(
    name = "Volume key zoom",
    description = "Volume up/down step through zoom stops while the camera is open. " +
        "Controlled by a Locket Extra switch (off by default).",
    category = LocketCategories.CAMERA,
    markMethod = "markVolumeZoomPatchApplied",
    helperClass = "Lme/toidicakhia/extension/locket/camera/LocketVolumeZoom;",
    default = false,
    extraDependencies = listOf(locketCameraZoomClampPatch, locketCameraControlsPatch),
)
