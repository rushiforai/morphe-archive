package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.pictures

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/pictures/PhotoPicker;"
private const val START =
    "Landroidx/fragment/app/Fragment;->startActivityForResult(Landroid/content/Intent;I)V"

/** The Gallery button of the box that uploads a picture into some text. */
internal val uploadIntoTextFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/UploadImageDialogFragment;",
    name = "onGalleryButtonClicked",
    returnType = "V",
    parameters = emptyList(),
)

/** The button on the submit screen that chooses the picture of a picture post. */
internal val submitPictureFingerprint = Fingerprint(
    name = "onClick",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    strings = listOf("image/png", "image/jpg", "image/jpeg", "android.intent.action.GET_CONTENT"),
)

@Suppress("unused")
val photoPickerPatch = bytecodePatch(
    name = "Choose pictures with the photo picker",
    description = "Opens Android's photo picker instead of the file browser when choosing a " +
            "picture to upload.",
    default = true,
) {
    category("2. Media")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->instead(Landroid/content/Intent;)Landroid/content/Intent;",
        )
        Fingerprint(
            definingClass = EXTENSION_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)

        listOf(uploadIntoTextFingerprint, submitPictureFingerprint).forEach { fingerprint ->
            fingerprint.method.apply {
                val instructions = implementation!!.instructions.toList()
                // Only a request for a picture: the same method may start other things.
                if (instructions.none {
                        it.opcode == Opcode.CONST_STRING &&
                            it.getReference<StringReference>()?.string == "android.intent.action.GET_CONTENT"
                    }
                ) {
                    throw PatchException("${fingerprint.method.name} no longer asks for a picture")
                }
                val at = instructions.indexOfFirst {
                    it.opcode == Opcode.INVOKE_VIRTUAL &&
                        it.getReference<MethodReference>()?.toString() == START
                }
                if (at < 0) throw PatchException("${fingerprint.method.name} no longer starts the picker")
                val intent = (instructions[at] as FiveRegisterInstruction).registerD
                addInstructions(
                    at,
                    """
                    invoke-static { v$intent }, $EXTENSION_CLASS_DESCRIPTOR->instead(Landroid/content/Intent;)Landroid/content/Intent;
                    move-result-object v$intent
                    """,
                )
            }
        }
    }
}
