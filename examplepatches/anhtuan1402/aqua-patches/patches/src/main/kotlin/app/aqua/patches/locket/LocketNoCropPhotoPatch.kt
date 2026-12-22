package app.aqua.patches.locket

import app.aqua.patches.shared.Constants.COMPATIBILITY_LOCKET
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle

private object LocketCropResultFingerprint : Fingerprint(
    definingClass = "Lcom/canhub/cropper/CropImageActivity;",
    name = "u",
    parameters = listOf("Landroid/net/Uri;", "Ljava/lang/Exception;", "I"),
    returnType = "V",
)

@Suppress("unused")
val locketNoCropPhotoPatch = patch(
    name = "No-crop photo fit",
    description = "Allows uploading full uncropped photos with a blurred background fit instead of forcing a square crop.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    dependsOn(locketSettingsCorePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerLocketSetting("cameraPatchRegistered")

        LocketCropResultFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $LOCKET_NO_CROP_PHOTO->replaceCropResult(Landroid/app/Activity;Landroid/net/Uri;)Landroid/net/Uri;
                move-result-object p1
            """.trimIndent(),
        )
    }
}
