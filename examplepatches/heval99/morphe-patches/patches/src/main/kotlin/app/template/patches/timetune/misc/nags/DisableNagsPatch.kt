package app.template.patches.timetune.misc.nags

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_TIMETUNE
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val disableNagsPatch = bytecodePatch(
    name = "Disable nags",
    description = "Hides the support-the-developer heart and prompt.",
) {
    compatibleWith(COMPATIBILITY_TIMETUNE)

    execute {
        // 1. Never raise the support flag.
        SupportAnnouncementWriterFingerprint.method.returnEarly()

        // 2. A flag raised before patching reads false in the schedule menu (no heart icon, no
        //    heart in the Settings title) and on the settings screen (no announcement dialog).
        //    The getter's result register is overwritten right after its move-result.
        listOf(SupportHeartMenuFingerprint, SupportDialogFingerprint).forEach { fingerprint: Fingerprint ->
            val method = fingerprint.method
            val moveResultIndex = fingerprint.instructionMatches[1].index + 1
            check(method.getInstruction(moveResultIndex).opcode == Opcode.MOVE_RESULT) {
                "${method.definingClass}->${method.name}: no move-result after the support flag read"
            }
            val register = method.getInstruction<OneRegisterInstruction>(moveResultIndex).registerA
            method.requireNoBranchTargetAt(moveResultIndex + 1, "support flag read")
            // const/16 takes any 8-bit register; const/4 would fail above v15.
            method.addInstructionChecked(moveResultIndex + 1, "const/16 v$register, 0x0")
        }
    }
}
