package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.missing

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.gallery.galleryResponseFingerprint
import app.morphe.patches.util.requireExtensionMethods
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/missing/MissingMedia;"

private const val FAILED_METHOD = "failed(Ljava/lang/Object;Ljava/lang/String;I)V"

private const val ALBUMS_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/missing/MissingAlbums;"

private const val READ_METHOD = "read(Ljava/lang/String;)V"

private const val WORDING_METHOD =
    "wording(Landroid/app/Activity;Ljava/lang/String;)Ljava/lang/String;"

@Suppress("unused")
val missingMediaPatch = bytecodePatch(
    name = "Say why media is missing",
    description = "Says when a picture, GIF, video, or album was deleted from Reddit, RedGifs, " +
            "Imgur, or Streamable, where Sync showed a general error.",
    default = true,
) {
    category("2. Media")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->$FAILED_METHOD",
            "$ALBUMS_CLASS_DESCRIPTOR->$READ_METHOD",
            "$ALBUMS_CLASS_DESCRIPTOR->$WORDING_METHOD",
        )

        // Both screens find their message by its ButterKnife name, so a build where it was
        // renamed fails here rather than quietly saying nothing on a device.
        listOf(viewerErrorFingerprint, peekErrorFingerprint).forEach { fingerprint ->
            if (fingerprint.classDef.fields.none { it.name == "mErrorMessage" }) {
                throw PatchException("${fingerprint.classDef.type} has no mErrorMessage")
            }

            // At the top, where nothing can branch over it: the screen, the address, and
            // Sync's error number are still the parameters there.
            fingerprint.method.apply {
                val first = implementation!!.registerCount - 3
                if (first + 2 > 15) {
                    throw PatchException("The parameters of $name are out of reach of a call")
                }
                addInstruction(
                    0,
                    "invoke-static { v$first, v${first + 1}, v${first + 2} }, " +
                        "$EXTENSION_CLASS_DESCRIPTOR->$FAILED_METHOD",
                )
            }
        }

        // A Reddit gallery's answer, read as Sync reads it, so that a removed one's reason is
        // known by the time the album says it could not load. Reddit strips a removed post's
        // pictures and says who removed it beside the empty post.
        galleryResponseFingerprint.method.apply {
            val readIntoString = indexOfFirstInstructionOrThrow {
                opcode == Opcode.INVOKE_DIRECT &&
                    getReference<MethodReference>()?.let {
                        it.definingClass == "Ljava/lang/String;" && it.name == "<init>" &&
                            it.parameterTypes.singleOrNull() == "[B"
                    } == true
            }
            val register = getInstruction<FiveRegisterInstruction>(readIntoString).registerC
            if (register > 15) {
                throw PatchException("The gallery's answer is held in v$register, out of reach")
            }
            addInstruction(
                readIntoString + 1,
                "invoke-static { v$register }, $ALBUMS_CLASS_DESCRIPTOR->$READ_METHOD",
            )
        }

        // "Error loading album" is a constant handed straight on, so the reason stands in for
        // it in the same register. The screen is the last register, being the method's only
        // parameter, and is left as it was for the call that follows.
        albumErrorFingerprint.method.apply {
            val words = indexOfFirstInstructionOrThrow { opcode == Opcode.CONST_STRING }
            val register = getInstruction<OneRegisterInstruction>(words).registerA
            val self = implementation!!.registerCount - 1
            if (register > 15 || self > 15 || register == self) {
                throw PatchException("The album's message is out of reach of a call")
            }
            addInstructions(
                words + 1,
                """
                invoke-static { v$self, v$register }, $ALBUMS_CLASS_DESCRIPTOR->$WORDING_METHOD
                move-result-object v$register
                """,
            )
        }
    }
}
