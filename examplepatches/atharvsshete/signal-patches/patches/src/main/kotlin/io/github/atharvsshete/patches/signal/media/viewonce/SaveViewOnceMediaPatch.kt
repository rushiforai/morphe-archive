package io.github.atharvsshete.patches.signal.media.viewonce

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import io.github.atharvsshete.patches.signal.shared.Constants.COMPATIBILITY_SIGNAL

private const val VIEWER = "Lorg/thoughtcrime/securesms/revealable/ViewOnceMessageActivity;"
private const val PART_AUTHORITY = "Lorg/thoughtcrime/securesms/mms/PartAuthority;"
private const val EXTENSION = "Lio/github/atharvsshete/extension/signal/ViewOnceMediaSaver;"
private const val ATTACHMENT_PARAMETERS = "Landroid/content/Context;Landroid/net/Uri;"

@Suppress("unused")
val saveViewOnceMediaPatch = patch(
    name = "Save view-once media",
    description = "Automatically saves opened view-once photos to Pictures/Signal and videos to Movies/Signal on Android 10 and later.",
    default = false
) {
    compatibleWith(COMPATIBILITY_SIGNAL)
    extendWith("extensions/signal.mpe")

    execute {
        val viewer = mutableClassDefByOrNull(VIEWER)
            ?: throw PatchException("Could not find the view-once viewer.")
        val displayMedia = viewer.methods.singleOrNull {
            it.name == "displayMedia" &&
                it.parameterTypes == listOf("Landroid/net/Uri;") &&
                it.returnType == "V" && it.implementation != null
        } ?: throw PatchException("Could not find the view-once media display method.")

        val partAuthority = classDefByOrNull(PART_AUTHORITY)
            ?: throw PatchException("Could not find Signal's attachment reader.")
        val extension = mutableClassDefBy(EXTENSION)
        val bridges = mapOf(
            "getAttachmentContentType" to "Ljava/lang/String;",
            "getAttachmentStream" to "Ljava/io/InputStream;"
        )

        for ((name, returnType) in bridges) {
            val target = partAuthority.methods.singleOrNull {
                it.name == name && it.returnType == returnType &&
                    it.parameterTypes.joinToString("") == ATTACHMENT_PARAMETERS
            } ?: throw PatchException("Could not find Signal's $name attachment method.")
            val bridge = extension.methods.single { it.name == name }
            bridge.removeInstructions(0, bridge.implementation!!.instructions.size)
            bridge.addInstructions(
                0,
                """
                invoke-static/range {p0 .. p1}, $target
                move-result-object p0
                return-object p0
                """
            )
        }

        displayMedia.addInstructions(
            0,
            "invoke-static/range {p0 .. p1}, $EXTENSION->saveOnOpen(Landroid/app/Activity;Landroid/net/Uri;)V"
        )
    }
}
