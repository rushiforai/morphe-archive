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
// One photo from the back and front cameras.

package me.toidicakhia.patches.locket.camera

import me.toidicakhia.patches.locket.*

@Suppress("unused")
val locketDualCameraPatch = locketMarkerPatch(
    name = "Dual camera",
    description = "Adds a viewfinder tool that takes one photo with the back and front cameras, " +
        "with a small picture you can move or swap. Photos only.",
    category = LocketCategories.CAMERA,
    markMethod = "markDualCameraPatchApplied",
    extraDependencies = listOf(locketCaptureBridgePatch, locketViewfinderDrawerPatch),
)
