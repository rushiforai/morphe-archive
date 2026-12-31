package app.template.patches.pixelcamera

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_PIXEL_CAMERA

private const val REVIEW_HELPER_CLASS = "Lapp/template/extension/PixelCamPhotosReviewHelper;"

@Suppress("unused")
val pixelCameraPhotosReviewPatch = patch(
    name = "Fix Photos preview black screen",
    description = "Defers launching Google Photos from the preview thumbnail until background Portrait/HDR+ processing finishes so it does not open a black screen.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA)

    extendWith("extensions/extension.mpe")

    execute {
        PhotosReviewLaunchFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $REVIEW_HELPER_CLASS->shouldDeferLaunch(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :proceed_review
                return-void
                :proceed_review
            """
        )
    }
}
