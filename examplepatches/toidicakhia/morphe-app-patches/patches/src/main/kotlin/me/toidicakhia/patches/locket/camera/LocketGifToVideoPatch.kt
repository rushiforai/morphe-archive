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
// Convert animated GIF gallery picks into video moments.

package me.toidicakhia.patches.locket.camera

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketMarkerPatch

@Suppress("unused")
val locketGifToVideoPatch = locketMarkerPatch(
    name = "GIF to video",
    description = "Converts an animated GIF picked from the gallery into a video Moment through Locket's video pipeline.",
    category = LocketCategories.CAMERA,
    markMethod = "markGifToVideoPatchApplied",
    default = true,
    extraDependencies = listOf(locketVideoUploadPatch),
)
