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
// Cap camera photo resolution.

package me.toidicakhia.patches.locket.camera

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketMarkerPatch

// 🐉 photo-resolution-patch-5c7191
@Suppress("unused")
val locketPhotoResolutionPatch = locketMarkerPatch(
    name = "Cap camera photo resolution",
    description = "Caps Locket's default camera photo output at 1440x1920 instead of the " +
            "sensor's full resolution. An explicit camera-config resolution still wins.",
    category = LocketCategories.CAMERA,
    markMethod = "markPhotoResolutionPatchApplied",
    default = true,
    includeExtraMenu = false,
    extraDependencies = listOf(locketCameraSettingsPatch),
)
