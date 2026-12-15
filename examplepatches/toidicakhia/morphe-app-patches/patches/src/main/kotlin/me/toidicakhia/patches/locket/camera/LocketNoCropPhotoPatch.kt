package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private object CropResultFingerprint : Fingerprint(
    definingClass = "Lcom/canhub/cropper/CropImageActivity;",
    name = "v",
    parameters = listOf("Landroid/net/Uri;", "Ljava/lang/Exception;", "I"),
    returnType = "V"
)

@Suppress("unused")
val locketNoCropPhotoPatch = bytecodePatch(
    name = "Fit photos uncropped",
    description = "Optional toggle that keeps full portrait/landscape gallery photos inside a " +
        "1:1 blurred backdrop instead of the forced square centre-crop when sending a Moment.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, Lme/toidicakhia/extension/locket/LocketSettings;->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, Lme/toidicakhia/extension/locket/LocketSettings;->markPhotoNoCropPatchApplied()V")
        }
        CropResultFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, Lme/toidicakhia/extension/locket/camera/LocketNoCropPhoto;->replaceCropResult(Landroid/app/Activity;Landroid/net/Uri;)Landroid/net/Uri;
                move-result-object p1
            """.trimIndent()
        )
    }
}
