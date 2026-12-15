package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

@Suppress("unused")
val locketMotionPhotoVideoPatch = bytecodePatch(
    name = "[Indev] Upload motion photos as videos",
    description = "[Indev] Optional toggle that extracts the embedded video from a user-uploaded " +
        "gallery motion (live) photo and sends it through the video pipeline instead of a still " +
        "photo. Requires the gallery videos patch. Known issue: still uploads still photo on " +
        "some devices/versions; conversion is being investigated.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch, locketVideoUploadPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, Lme/toidicakhia/extension/locket/LocketSettings;->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, Lme/toidicakhia/extension/locket/LocketSettings;->markMotionPhotoVideoPatchApplied()V")
        }
    }
}
