package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.rich

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/rich/RichContent;"

private const val DECORATE_METHOD = "decorate(Loc/c;)V"

private const val PLAIN_METHOD =
    "plain(Ljava/lang/String;)Ljava/lang/String;"

private const val PREVIEW_COLUMN = "selftext_processed_preview"

/** The handler the parse fills the builder through. */
private const val CONVERTER_CLASS = "Lnc/d;"

/**
 * Has no name, so it is not offered to users directly. The patches that draw something into a
 * post or a comment depend on it.
 *
 * What it is for is written up on the extension class it installs. In short, it gives the bundle
 * one place to turn a marker a patch wrote into a body into something drawn, and it reaches every
 * body the app draws because it hooks the one parse they all go through.
 */
val richContent = bytecodePatch(
    description = "Lets the extension draw into the body of a post or a comment.",
    default = false,
) {
    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        parseBodyHtmlFingerprint.method.apply {
            // The builder is handed to the handler that fills it, so the instruction that builds
            // the handler is what says which register holds it — rather than the parameter it
            // arrived in, which this method goes on to reuse.
            val built = indexOfFirstInstructionOrThrow {
                val reference = getReference<MethodReference>()
                reference?.definingClass == CONVERTER_CLASS && reference.name == "<init>"
            }

            // The second register of the call, not the first: a constructor is handed the
            // instance it is building in registerC, so the first real argument is registerD.
            // Taking registerC gives the handler itself, which patches perfectly well and then
            // fails verification the moment a body is drawn — VerifyError naming nc.d where
            // oc.c was expected, which takes the app down rather than the screen.
            val builder = getInstruction<FiveRegisterInstruction>(built).registerD
            if (builder > 15) {
                throw PatchException("The builder is in v$builder, which a call cannot reach")
            }

            // Then the parse itself, which fills it. Everything is in place directly after.
            val parsed = indexOfFirstInstructionOrThrow(built) {
                val reference = getReference<MethodReference>()
                reference?.definingClass == CONVERTER_CLASS && reference.returnType == "Loc/c;"
            }

            addInstructions(
                parsed + 1,
                "invoke-static { v$builder }, $EXTENSION_CLASS_DESCRIPTOR->$DECORATE_METHOD"
            )
        }

        // The shortened copy kept for a feed row is plain text, made by stripping the tags out
        // of the built HTML, and is drawn without ever being parsed again. A marker left in it
        // is therefore shown to the reader exactly as written, so it is taken out here instead.
        storePostFingerprint.method.apply {
            val named = indexOfFirstInstructionOrThrow {
                opcode == Opcode.CONST_STRING &&
                        getReference<StringReference>()?.string == PREVIEW_COLUMN
            }

            val put = getInstruction<FiveRegisterInstruction>(named + 1)
            val reference = put.getReference<MethodReference>()
            if (reference?.definingClass != "Landroid/content/ContentValues;" ||
                reference.name != "put"
            ) {
                throw PatchException("The shortened copy is not stored where it was named")
            }

            val preview = put.registerE
            if (preview > 15) {
                throw PatchException("The copy is in v$preview, which a call cannot reach")
            }

            addInstructions(
                named,
                """
                    invoke-static { v$preview }, $EXTENSION_CLASS_DESCRIPTOR->$PLAIN_METHOD
                    move-result-object v$preview
                """
            )
        }
    }
}
