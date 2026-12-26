package dev.jason.gboardpatches.patches.gboard.features.smartspace

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.custom.gboardpatches.patches.shared.commitFunnel
import dev.jason.gboardpatches.patches.gboard.features.toolbar.gboardImeServiceCapturePatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch

private const val INPUT_CONNECTION = "Landroid/view/inputmethod/InputConnection;"
private const val CHAR_SEQUENCE = "Ljava/lang/CharSequence;"
private const val HELPER_CLASS = "Ldev/jason/gboardpatches/extension/typing/SmartSpaceRuntime;"

internal val gboardSmartSpaceBytecodePatch = bytecodePatch(
    name = "Smart Space Commit Hook",
    description = "Calls SmartSpaceRuntime.onPunctuationCommitted from Gboard's commit path.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8Release())
    dependsOn(gboardPatchesExtensionCarrierPatch)
    dependsOn(gboardImeServiceCapturePatch)

    execute {
        val commit = commitFunnel { mutableClassDefByOrNull(it) }
        if (!commit.callsSmartSpaceRuntime()) {
            val isStatic = commit.accessFlags and AccessFlags.STATIC.value != 0
            val base = if (isStatic) 0 else 1
            val connectionReg = "p" + (commit.parameterTypes.indexOf(INPUT_CONNECTION) + base)
            val textReg = "p" + (commit.parameterTypes.indexOf(CHAR_SEQUENCE) + base)
            val index = commit.instructions.size - 1
            commit.addInstructions(
                if (index < 0) 0 else index,
                "invoke-static {$connectionReg, $textReg}, $HELPER_CLASS->onPunctuationCommitted($INPUT_CONNECTION$CHAR_SEQUENCE)V",
            )
        }
        check(commit.callsSmartSpaceRuntime()) {
            "Gboard Smart Space commit hook was not installed."
        }
    }
}

private fun MutableMethod.callsSmartSpaceRuntime(): Boolean =
    instructions.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference != null && reference.definingClass == HELPER_CLASS && reference.name == "onPunctuationCommitted"
    }
