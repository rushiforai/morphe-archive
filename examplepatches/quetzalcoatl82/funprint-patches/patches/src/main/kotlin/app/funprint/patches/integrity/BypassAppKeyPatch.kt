package app.funprint.patches.integrity

import app.funprint.patches.shared.FUNPRINT_COMPATIBILITY
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val bypassAppKeyPatch = patch(
    name = "Bypass appkey",
    description = "L'appkey DCloud è legata alla firma Play. Questa patch la considera valida, ignora dc_checkappkey e blocca il reload che fa ripartire lo splash.",
    default = true,
) {
    compatibleWith(FUNPRINT_COMPATIBILITY)
    dependsOn(spoofSignaturePatch)

    execute {
        AppKeysFingerprint.method.returnEarly(true)
        AppKeyDialogFingerprint.method.returnEarly()
        ReloadPageFingerprint.method.returnEarly()
        ReloadPageActionFingerprint.method.returnEarly()

        ReportJsExceptionFingerprint.method.addInstructions(
            0,
            """
                if-eqz p2, :fp_not_appkey
                const-string t0, "dc_checkappkey"
                invoke-virtual {p2, t0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                move-result t0
                if-eqz t0, :fp_not_appkey
                return-void
                :fp_not_appkey
                nop
            """,
        )

        forceAppKeySuccess()
        skipAppKeyAbort()
    }
}

/**
 * The manifest check merges success and failure into one register, then calls setStatus(4)
 * and returns when that register is 0. Force the register to 1 at the merge point.
 */
private fun forceAppKeySuccess() {
    val method = AppKeyGateFingerprint.method
    val instructions = method.instructions.toList()
    val setStatus = instructions.indexOfLast { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference
        reference is MethodReference && reference.name == "setStatus"
    }
    if (setStatus < 0) {
        throw PatchException("Il controllo dell'appkey non chiama più setStatus.")
    }
    val literal = (setStatus - 1 downTo maxOf(0, setStatus - 4)).firstOrNull { index ->
        val instruction = instructions[index]
        instruction is NarrowLiteralInstruction && instruction.narrowLiteral == 4
    } ?: throw PatchException("setStatus non è più preceduto dalla costante 4.")
    val branch = (literal - 1 downTo maxOf(0, literal - 4)).firstOrNull { index ->
        instructions[index].opcode == Opcode.IF_NEZ || instructions[index].opcode == Opcode.IF_EQZ
    } ?: throw PatchException("Manca il salto che decide se l'appkey è valida.")
    val register = (instructions[branch] as OneRegisterInstruction).registerA
    val target = branchTarget(instructions, branch)
    // The branch either skips setStatus(4) or lands on it. Force the register so the failure path is not taken.
    val skipsFailure = target > setStatus
    val success = when (instructions[branch].opcode) {
        Opcode.IF_NEZ -> skipsFailure
        Opcode.IF_EQZ -> !skipsFailure
        else -> throw PatchException("Salto sull'appkey inatteso.")
    }
    val value = if (success) "0x1" else "0x0"
    // The label is the merge of the success and failure paths, so the write has to sit on that label.
    method.addInstructionsAtControlFlowLabel(branch, "const/16 v$register, $value")
}

/**
 * When the app status is already 4, startup shows the appkey dialog and returns.
 * Jump to the same place the method goes when the status is fine.
 * The short Weex callback that only displays the dialog has no such branch and is left alone;
 * the dialog method itself returns immediately.
 */
private fun skipAppKeyAbort() {
    var skipped = 0
    AppKeyAbortFingerprint.matchAll().forEach { match ->
        val invoke = match.instructionMatches.first().index
        val instructions = match.method.instructions.toList()
        val branch = (invoke - 1 downTo maxOf(0, invoke - 8)).firstOrNull { index ->
            val opcode = instructions[index].opcode
            opcode == Opcode.IF_NE || opcode == Opcode.IF_EQ
        } ?: return@forEach
        val target = branchTarget(instructions, branch)
        match.method.addInstructions(
            branch,
            "goto :fp_continue",
            ExternalLabel("fp_continue", target),
        )
        skipped++
    }
    if (skipped == 0) {
        throw PatchException("Nessun avvio interrotto dall'appkey. Il controllo è cambiato in questa versione.")
    }
}

private fun branchTarget(instructions: List<Instruction>, branchIndex: Int): Int {
    val branch = instructions[branchIndex] as OffsetInstruction
    var units = 0
    val starts = IntArray(instructions.size)
    for (index in instructions.indices) {
        starts[index] = units
        units += instructions[index].codeUnits
    }
    val target = starts[branchIndex] + branch.codeOffset
    val index = starts.indexOf(target)
    if (index < 0) {
        throw PatchException("Il salto sull'appkey non punta a un'istruzione del metodo.")
    }
    return index
}
