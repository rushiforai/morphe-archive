package app.template.patches.eyecon.ui

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_EYECON
import app.template.patches.shared.addInstructionChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideAiChatButtonPatch = bytecodePatch(
    name = "Hide AI chat button",
    description = "Hides the AI chat button on the main screen.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_EYECON)

    execute {
        // The method reads a static ()Z "AI chat available" check first and hides the button when
        // it is false. That check also gates Premium AI features and a deep link, so it is left
        // alone and only its result in this method is forced to false.
        val method = AiButtonFingerprint.method
        val insns = method.implementation?.instructions?.toList()
            ?: throw PatchException("Hide AI chat button: ${method.name} has no implementation")
        val focusedAt = insns.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "isFocused"
        }
        val callAt = insns.indexOfFirst { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            insn.opcode == Opcode.INVOKE_STATIC && ref != null && ref.returnType == "Z" && ref.parameterTypes.isEmpty()
        }
        if (callAt < 0 || focusedAt < 0 || callAt > focusedAt) {
            throw PatchException("Hide AI chat button: no static ()Z check before isFocused in ${method.name}")
        }
        val result = insns.getOrNull(callAt + 1)
        if (result?.opcode != Opcode.MOVE_RESULT) {
            throw PatchException("Hide AI chat button: the static ()Z check is not followed by move-result")
        }
        if (insns[callAt + 1].location.labels.isNotEmpty() || insns.getOrNull(callAt + 2)?.location?.labels?.isNotEmpty() == true) {
            throw PatchException("Hide AI chat button: branch target next to the check")
        }
        val register = (result as OneRegisterInstruction).registerA
        // The check must feed a branch on the same register, or a later build with another static ()Z
        // call first would have the wrong flag forced while the patch still reports Applied.
        // 4.2026.12.14.1611 hoists one const of another register (the hidden-state value) between the
        // move-result and the branch; skip it only when it leaves the result register alone.
        var branchAt = callAt + 2
        val between = insns.getOrNull(branchAt)
        if ((between?.opcode == Opcode.CONST_4 || between?.opcode == Opcode.CONST_16) &&
            (between as OneRegisterInstruction).registerA != register
        ) {
            if (insns.getOrNull(branchAt + 1)?.location?.labels?.isNotEmpty() == true) {
                throw PatchException("Hide AI chat button: branch target next to the check")
            }
            branchAt++
        }
        val branch = insns.getOrNull(branchAt)
        if ((branch?.opcode != Opcode.IF_EQZ && branch?.opcode != Opcode.IF_NEZ) ||
            (branch as OneRegisterInstruction).registerA != register
        ) {
            throw PatchException("Hide AI chat button: the static ()Z check does not feed a branch on v$register")
        }
        method.addInstructionChecked(callAt + 2, "const/${if (register < 16) "4" else "16"} v$register, 0x0")
    }
}
