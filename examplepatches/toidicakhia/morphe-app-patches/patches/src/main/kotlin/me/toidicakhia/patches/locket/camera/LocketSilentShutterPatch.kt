package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketPhotoShutterSoundFingerprint
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

/**
 * VisionCamera consults its region flags (JP/KR) and the capture request before
 * playing the shutter click. Returning false from that decision removes the
 * click on every capture.
 */
@Suppress("unused")
val locketSilentShutterPatch = bytecodePatch(
    name = "Force-silent shutter",
    description = "Silences the camera shutter sound, including regions where Android " +
        "forces the click (for example Japan and Korea).",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)

    execute {
        LocketPhotoShutterSoundFingerprint.matchSingle().method.apply {
            removeInstructions(0, instructions.count())
            addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return v0
                """.trimIndent()
            )
        }
    }
}
