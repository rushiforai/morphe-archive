package app.charlesattend.patches.bereal.savepost

import app.charlesattend.patches.shared.Constants.COMPATIBILITY_BEREAL
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val EXTENSION_CLASS = "Lapp/charlesattend/extension/bereal/SavePostPatch;"

@Suppress("unused")
val savePostToGalleryPatch = bytecodePatch(
    name = "Save posts to gallery",
    description = "Saves the photos and videos of each BeReal that you post to the Pictures/BeReal folder.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEREAL)

    extendWith("extensions/extension.mpe")

    execute {
        // After the error check, the server has accepted the post and p1 is still the local post.
        CreatePostFingerprint.method.addInstructions(
            CreatePostFingerprint.instructionMatches.first().index + 1,
            "invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->savePost(Ljava/lang/Object;)V",
        )
    }
}
