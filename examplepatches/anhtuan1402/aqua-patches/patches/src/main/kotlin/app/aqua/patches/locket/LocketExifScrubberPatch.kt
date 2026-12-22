package app.aqua.patches.locket

import app.aqua.patches.shared.Constants.COMPATIBILITY_LOCKET
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle

@Suppress("unused")
val locketExifScrubberPatch = patch(
    name = "Scrub EXIF metadata",
    description = "Strips GPS location and device EXIF metadata from photos before uploading.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    dependsOn(locketSettingsCorePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerLocketSetting("privacyPatchRegistered")

        LocketStoragePutFileFingerprint.matchSingle().method.addInstruction(
            0,
            "invoke-static {p1}, $LOCKET_EXIF_SCRUBBER->scrubBeforeUpload(Landroid/net/Uri;)V",
        )
    }
}
