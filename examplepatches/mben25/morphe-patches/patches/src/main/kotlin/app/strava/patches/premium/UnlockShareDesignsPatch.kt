package app.strava.patches.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.strava.patches.shared.Constants.COMPATIBILITY_STRAVA

private object SharingItemIsLockedFingerprint : Fingerprint(
    definingClass = "Lcom/strava/sharing/domain/models/SharingCarouselItem\$Local;",
    name = "isLocked",
    returnType = "Z",
)

@Suppress("unused")
val unlockShareDesignsPatch = bytecodePatch(
    name = "Unlock share designs",
    description = "Makes every sticker and share-image design in the activity share carousel " +
        "selectable, including the subscriber-only ones.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_STRAVA)

    execute {
        SharingItemIsLockedFingerprint.method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
    }
}
