package app.syncit.patches.sync.links

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.syncit.patches.sync.Constants.SYNC_FOR_REDDIT
import app.syncit.patches.sync.extension.sharedExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/syncit/extension/KeepPreviewLinksPatch;"

@Suppress("unused")
val keepPreviewLinksPatch = patch(
    name = "Make preview links tappable",
    description = "Keeps links in the text under a post tappable in feed previews, " +
            "where Sync otherwise drops them. Only the links are restored, so the text keeps " +
            "the size chosen in the app's settings.",
    default = true
) {
    compatibleWith(SYNC_FOR_REDDIT)

    dependsOn(sharedExtensionPatch)

    execute {
        val method = parseBodyFingerprint.method
        val instructions = method.implementation!!.instructions.toList()

        // The one option the parser reads off its settings, which is whether a preview is
        // being built. Everything the fix needs comes after it.
        val previewCheck = instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.IGET_BOOLEAN &&
                    instruction.getReference<FieldReference>()?.definingClass == "Lnc/a;"
        }
        check(previewCheck >= 0) {
            "Could not find where the parser decides it is building a preview."
        }

        // The call that drops the spans. It is what releases the image loads, and only what
        // survives it is put back by the extension.
        val dropCall = instructions.withIndex().firstOrNull { (index, instruction) ->
            if (index <= previewCheck) return@firstOrNull false

            val reference = instruction.getReference<MethodReference>()
            reference?.definingClass == "Loc/c;" &&
                    reference.name == "p" &&
                    reference.returnType == "V" &&
                    reference.parameterTypes.isEmpty()
        }?.index

        // Nothing left to replace means another bundle already put its own keeper here, such as
        // Sync Up's "Keep the links in the text of a post". Its patch runs first and is
        // equivalent, so this one steps aside instead of failing the whole patch run.
        if (dropCall == null) {
            return@execute
        }

        val builderRegister =
            method.getInstruction<FiveRegisterInstruction>(dropCall).registerC

        // Keep the drop call itself, so another bundle's patch that replaces it still finds it.
        // Remember the links before it and put them back after it, whichever order the two
        // bundles are applied in.
        method.addInstructions(
            dropCall + 1,
            "invoke-static { v$builderRegister }, $EXTENSION_CLASS_DESCRIPTOR->restore(Loc/c;)V"
        )
        method.addInstructions(
            dropCall,
            "invoke-static { v$builderRegister }, $EXTENSION_CLASS_DESCRIPTOR->save(Loc/c;)V"
        )
    }
}
