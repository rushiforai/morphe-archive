package app.streetview.patches.photosphere

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.streetview.patches.shared.Constants.COMPATIBILITY_STREET_VIEW

@Suppress("unused")
val fixPhotoSphereSavePatch = patch(
    name = "Fix Photo Sphere save",
    description = "Saves captured Photo Spheres to Pictures/panoramas on Android 11+ by skipping the obsolete WRITE_EXTERNAL_STORAGE permission check that leaves the saved file empty.",
    default = true
) {
    compatibleWith(COMPATIBILITY_STREET_VIEW)

    execute {
        val method = PhotoSphereSavePermissionFingerprint.method
        val permissionBranch = PhotoSphereSavePermissionFingerprint.instructionMatches[3].index
        method.replaceInstruction(permissionBranch, "nop")
    }
}
