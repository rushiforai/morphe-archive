package dev.betteronenote.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val sendKeyEventFingerprint = fingerprint {
    returns("Z")
    parameters("Landroid/view/KeyEvent;")
    strings("IMECommand: sendKeyEvent reset input connection after moving to a new line")
}

private val playbackLineSplitFingerprint = fingerprint {
    returns("Z")
    strings(
        "Simulation: playback start (Line split)",
        "Simulation: playback end (Line split)",
    )
}

@Suppress("unused")
val fixCursorJumpPatch = bytecodePatch(
    name = "Fix typing cursor jump",
    description = "Fixes the cursor jumping to the left of the first typed character after pressing Enter on Android keyboards (e.g. 'fun' becoming 'unf').",
) {
    compatibleWith(ONENOTE_COMPATIBILITY)
    dependsOn(nonRootSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        fixEnterKeyResetInput()
        fixLineSplitCursorReset()
    }
}

private fun BytecodePatchContext.fixEnterKeyResetInput() {
    val method = sendKeyEventFingerprint.method
    val instructions = method.implementation?.instructions?.toList()
        ?: throw PatchException("OMInputConnection.sendKeyEvent has no implementation")

    val finalReturn = instructions.lastOrNull { it.opcode == Opcode.RETURN } as? OneRegisterInstruction
        ?: throw PatchException("Could not find final return in OMInputConnection.sendKeyEvent")
    val returnReg = finalReturn.registerA

    val resetLogIndex = instructions.indexOfFirst { insn ->
        insn.opcode == Opcode.CONST_STRING &&
            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ==
            "IMECommand: sendKeyEvent reset input connection after moving to a new line"
    }
    if (resetLogIndex < 0) {
        throw PatchException("Could not locate Enter-key resetInput block in OMInputConnection.sendKeyEvent")
    }

    // OMInputConnection.sendKeyEvent called WorkArea.resetInput() on both ACTION_DOWN and ACTION_UP
    // of Enter (keyCode 66). ACTION_UP does not trigger a native setWorkArea callback, leaving
    // WorkArea.mWorkAreaOffset == -1 so the 2nd typed char inserted at -1 + 1 = 0 (left of 1st char).
    method.replaceInstruction(resetLogIndex, "return v$returnReg")

    // Record active InputConnection so the Insert Date/Time ribbon action can commit text at cursor.
    method.addInstructions(
        0,
        "invoke-static/range {p0 .. p0}, Ldev/betteronenote/extension/BetterPageBridge;->onInputConnectionActive(Landroid/view/inputmethod/InputConnection;)V",
    )
}

private fun BytecodePatchContext.fixLineSplitCursorReset() {
    val method = playbackLineSplitFingerprint.method
    val instructions = method.implementation?.instructions?.toList()
        ?: throw PatchException("Line-split playback method has no implementation")

    // Neutralize the legacy Gboard v6+ branch that forcibly resets the new-line selection to 0.
    for (i in 0 until instructions.size - 5) {
        if (
            instructions[i].opcode == Opcode.MOVE_RESULT &&
            instructions[i + 1].opcode == Opcode.IF_EQZ &&
            instructions[i + 2].opcode == Opcode.MOVE &&
            instructions[i + 3].opcode == Opcode.MOVE &&
            instructions[i + 4].opcode == Opcode.SUB_INT_2ADDR &&
            instructions[i + 5].opcode == Opcode.SUB_INT_2ADDR
        ) {
            val reg = (instructions[i] as OneRegisterInstruction).registerA
            method.replaceInstruction(i, "const/4 v$reg, 0x0")
            return
        }
    }

    throw PatchException("Could not locate Gboard line-split cursor reset sequence")
}
