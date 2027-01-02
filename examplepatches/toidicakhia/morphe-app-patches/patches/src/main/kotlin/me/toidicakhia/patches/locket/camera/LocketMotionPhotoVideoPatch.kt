package me.toidicakhia.patches.locket.camera

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketMarkerPatch

@Suppress("unused")
val locketMotionPhotoVideoPatch = locketMarkerPatch(
    name = "Upload motion photos as videos",
    description = "Optional toggle that extracts the embedded video from a user-uploaded " +
        "gallery motion (live) photo and sends it through the video pipeline instead of a still " +
        "photo. Requires the gallery videos patch. Providers that strip the embedded video, " +
        "or report a streaming length, are handled by spooling the photo first; files with no " +
        "embedded MP4 still upload as a still photo.",
    category = LocketCategories.CAMERA,
    markMethod = "markMotionPhotoVideoPatchApplied",
    default = true,
    extraDependencies = listOf(locketVideoUploadPatch),
)
