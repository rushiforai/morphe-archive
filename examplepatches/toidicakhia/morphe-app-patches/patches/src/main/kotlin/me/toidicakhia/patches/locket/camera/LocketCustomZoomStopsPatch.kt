/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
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
// Extended zoom tap stops.

package me.toidicakhia.patches.locket.camera

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketMarkerPatch

// 🐉 custom-zoom-stops-4f8220
/**
 * Lets the zoom button cycle through a custom list of tap stops
 * (chosen in Locket Extra, limited to the active lens's range)
 * instead of the stock 0.5/1/2/3/5 set. Inert until a list is saved.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketCustomZoomStopsPatch = locketMarkerPatch(
    name = "Extended zoom tap stops",
    description = "Cycles the viewfinder zoom button live through extended zoom tap stops " +
        "(default 0.5, 1, 2, 3), configurable in Locket Extra.",
    category = LocketCategories.CAMERA,
    markMethod = "markZoomTapStopsPatchApplied",
    default = true,
    extraDependencies = listOf(locketZoomPickerPatch),
)
