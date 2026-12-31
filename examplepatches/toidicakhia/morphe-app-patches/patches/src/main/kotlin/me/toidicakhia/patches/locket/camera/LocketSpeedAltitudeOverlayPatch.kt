/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.patches.locket.camera

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketMarkerPatch

@Suppress("unused")
val locketSpeedAltitudeOverlayPatch = locketMarkerPatch(
    name = "Speedometer / Altitude Overlay",
    description = "Shows live GPS speed and altitude on the camera viewfinder. A Locket Extra switch controls it.",
    category = LocketCategories.CAMERA,
    markMethod = "markSpeedAltitudeOverlayPatchApplied",
    extraDependencies = listOf(locketViewfinderDrawerPatch),
)
