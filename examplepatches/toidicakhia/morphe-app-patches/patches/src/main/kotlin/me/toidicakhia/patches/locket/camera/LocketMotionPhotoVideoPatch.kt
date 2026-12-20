package me.toidicakhia.patches.locket.camera

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketMarkerPatch

@Suppress("unused")
val locketMotionPhotoVideoPatch = locketMarkerPatch(
    name = "Upload motion photos as videos",
    description = "Optional toggle that extracts the embedded video from a user-uploaded " +
        "gallery motion (live) photo and sends it through the video pipeline instead of a still " +
        "photo. Requires the gallery videos patch. Known issue: still uploads still photo on " +
        "some devices/versions; conversion is being investigated.",
    category = LocketCategories.CAMERA,
    markMethod = "markMotionPhotoVideoPatchApplied",
    default = true,
    extraDependencies = listOf(locketVideoUploadPatch),
)
