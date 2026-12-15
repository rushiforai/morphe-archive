package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private object StoragePutFileFingerprint : Fingerprint(
    definingClass = "Lwpe;",
    name = "h",
    parameters = listOf("Landroid/net/Uri;", "Llpe;"),
    returnType = "Ldwf;"
)

@Suppress("unused")
val locketExifScrubberPatch = bytecodePatch(
    name = "Strip upload metadata",
    description = "Adds a live switch to strip JPEG metadata and MP4/MOV GPS tags before local file uploads.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, Lme/toidicakhia/extension/locket/LocketSettings;->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, Lme/toidicakhia/extension/locket/LocketSettings;->markExifScrubberPatchApplied()V")
        }
        StoragePutFileFingerprint.matchSingle().method.addInstruction(
            0,
            "invoke-static {p1}, Lme/toidicakhia/extension/locket/privacy/LocketExifScrubber;->scrubBeforeUpload(Landroid/net/Uri;)V"
        )
    }
}
