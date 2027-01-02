package app.template.patches.befriend

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addMethod
import app.template.patches.shared.Constants.COMPATIBILITY_BEFRIEND
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Request code used for the photo picker. Any value works, it only has to be
 * the same in the click handler and in `onActivityResult`.
 */
private const val PICK_IMAGE_REQUEST_CODE = 0x4d2

/**
 * Lets the pose verification step use an existing image instead of the live camera.
 *
 * The verification screen (`VerifyCameraFragment`) shows a camera preview with a capture
 * button. Pressing it takes a photo with CameraX, saves it to the cache and hands the
 * resulting `Uri` to `VerifyViewModel.setCapturedImage()`, which opens the preview screen
 * and uploads it to the verification endpoint.
 *
 * This patch replaces the capture button handler with a system photo picker and adds an
 * `onActivityResult` to the fragment that feeds the picked image into the very same
 * `setCapturedImage()` path, so the rest of the flow (preview, upload, result) is unchanged.
 */
@Suppress("unused")
val poseVerificationUploadPatch = patch(
    name = "Upload photo for pose verification",
    description = "Replaces the live camera capture in the pose verification step with a photo picker, " +
        "so an existing image can be uploaded instead of taking a new picture."
) {
    compatibleWith(COMPATIBILITY_BEFRIEND)

    execute {
        CaptureButtonFingerprint.let {
            // Receive the picked image and continue with the normal verification flow.
            it.classDef.addMethod(
                name = "onActivityResult",
                accessFlags = listOf(AccessFlags.PUBLIC),
                returnType = "V",
                parameters = listOf("I", "I", "Landroid/content/Intent;"),
                smali = """
                    const/16 v0, $PICK_IMAGE_REQUEST_CODE
                    if-ne p1, v0, :done
                    const/4 v0, -0x1
                    if-ne p2, v0, :done
                    if-eqz p3, :done
                    invoke-virtual {p3}, Landroid/content/Intent;->getData()Landroid/net/Uri;
                    move-result-object v0
                    if-eqz v0, :done
                    invoke-static {p0, v0}, Lcom/guppir/swipr/ui/verify/VerifyCameraFragment;->onViewCreated${'$'}lambda${'$'}4(Lcom/guppir/swipr/ui/verify/VerifyCameraFragment;Landroid/net/Uri;)LJd/A;
                    :done
                    return-void
                """
            )

            // Replace the capture button handler with a photo picker.
            it.method.addInstructions(
                0,
                """
                    new-instance v0, Landroid/content/Intent;
                    invoke-direct {v0}, Landroid/content/Intent;-><init>()V
                    const-string v1, "android.intent.action.GET_CONTENT"
                    invoke-virtual {v0, v1}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;
                    const-string v1, "image/*"
                    invoke-virtual {v0, v1}, Landroid/content/Intent;->setType(Ljava/lang/String;)Landroid/content/Intent;
                    const-string v1, "android.intent.category.OPENABLE"
                    invoke-virtual {v0, v1}, Landroid/content/Intent;->addCategory(Ljava/lang/String;)Landroid/content/Intent;
                    const/16 v1, $PICK_IMAGE_REQUEST_CODE
                    invoke-virtual {p0, v0, v1}, Landroidx/fragment/app/z;->startActivityForResult(Landroid/content/Intent;I)V
                    return-void
                """
            )
        }
    }
}
