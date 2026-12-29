package app.agcclean.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel

private const val PREVIEW_PROVIDER = "Lcom/google/android/apps/camera/contentprovider/CameraContentProvider;"
private const val GALLERY_PREVIEW = "$EXTENSION_PACKAGE/GalleryPreview;"

@Suppress("unused")
val galleryPreviewPatch = patch(
    name = "Preview of an unfinished photo",
    description = "Lets the gallery show a photo that is still being processed. AGC sent the gallery to Google's camera for the preview.",
    default = true,
) {
    compatibleWith(AGC)
    extendWith(EXTENSION)

    execute {
        method("Lhob;", "<init>", "Ljava/lang/String;", "I", "Ljava/lang/String;").addInstructions(
            0,
            """
                invoke-static { }, $GALLERY_PREVIEW->authority()Ljava/lang/String;
                move-result-object p3
            """,
        )

        // Only apps signed by Google were let in, which a patched Google Photos is not.
        method(PREVIEW_PROVIDER, "a").apply {
            addInstructions(
                0,
                """
                    invoke-virtual { p0 }, $PREVIEW_PROVIDER->getContext()Landroid/content/Context;
                    move-result-object v0
                    invoke-static { v0 }, $GALLERY_PREVIEW->callerMayReadPhotos(Landroid/content/Context;)Z
                    move-result v0
                    if-eqz v0, :only_google
                    return-void
                """,
                ExternalLabel("only_google", instructions[0]),
            )
        }
    }
}
