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
// Battery level caption card and placeholder.

package me.toidicakhia.patches.locket.captions

import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.camera.locketCaptureBridgePatch

@Suppress("unused")
val locketBatteryTagPatch = locketActivityHookPatch(
    name = "Battery caption",
    description = "Adds a battery level caption card, and {battery} for custom captions.",
    category = LocketCategories.CAPTIONS,
    markMethod = "markBatteryTagPatchApplied",
    helperClass = "Lme/toidicakhia/extension/locket/captions/LocketBatteryTag;",
    extraDependencies = listOf(locketCaptureBridgePatch, locketCustomCaptionsPatch),
)
