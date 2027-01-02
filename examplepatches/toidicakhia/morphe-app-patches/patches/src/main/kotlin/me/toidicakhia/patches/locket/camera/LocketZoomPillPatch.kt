package me.toidicakhia.patches.locket.camera

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketMarkerPatch

@Suppress("unused")
val locketZoomPillPatch = locketMarkerPatch(
    name = "Three-stop zoom pill",
    description = "Adds a bottom-center camera zoom pill with exactly three ratios editable in Locket Extra.",
    category = LocketCategories.CAMERA,
    markMethod = "markZoomPillPatchApplied",
    default = false,
    extraDependencies = listOf(locketZoomPickerPatch),
)

@Suppress("unused")
val locketHideCornerZoomPatch = locketMarkerPatch(
    name = "Hide corner zoom button",
    description = "Hides the native corner zoom button.",
    category = LocketCategories.CAMERA,
    markMethod = "markHideCornerZoomPatchApplied",
    default = false,
    extraDependencies = listOf(locketZoomPickerPatch),
)
