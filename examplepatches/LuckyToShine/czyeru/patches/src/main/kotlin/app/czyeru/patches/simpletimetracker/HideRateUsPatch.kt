package app.czyeru.patches.simpletimetracker

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.czyeru.patches.shared.Constants.COMPATIBILITY_SIMPLE_TIME_TRACKER
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideRateUsPatch = bytecodePatch(
    name = "Hide Rate Us",
    description = "Removes the Rate Us Play Store row from Settings while keeping version and feedback entries.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SIMPLE_TIME_TRACKER)

    execute {
        SettingsRatingExecuteFingerprint.method.apply {
            val rateBlockIndex = instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.SGET_OBJECT &&
                    ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.name == "RateUs"
            }
            if (rateBlockIndex < 0) throw PatchException("SettingsBlock.RateUs not found.")

            val addIndex = (rateBlockIndex until instructions.size).firstOrNull { i ->
                val insn = instructions[i]
                insn.opcode == Opcode.INVOKE_INTERFACE &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == "add"
            } ?: throw PatchException("Collection.add for SettingsBlock.RateUs not found.")

            removeInstruction(addIndex)
        }
    }
}
