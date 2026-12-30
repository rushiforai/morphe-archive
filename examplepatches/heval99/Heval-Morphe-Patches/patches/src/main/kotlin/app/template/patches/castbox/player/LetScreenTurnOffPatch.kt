package app.template.patches.castbox.player

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_CASTBOX
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

// 2026-12-24, 11.27.0: the audio player only. A playing video keeps the screen on through its own switch
// (CastboxNewPlayerFragment.B(Z)V), which stays.
@Suppress("unused")
val letScreenTurnOffPatch = bytecodePatch(
    name = LET_SCREEN_TURN_OFF,
    description = "Stops the audio player from keeping the screen on.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CASTBOX)

    execute {
        PlayerOnCreateFingerprint.method.turnOffKeepScreenOn()

        // onStart: Window.addFlags(0) adds nothing.
        val (flag, call) = PlayerOnStartFingerprint.instructionMatches.map { it.index }
        PlayerOnStartFingerprint.method.apply {
            val load = getInstruction(flag)
            val register = (load as OneRegisterInstruction).registerA
            if (load.opcode != Opcode.CONST_16 || getInstruction<FiveRegisterInstruction>(call).registerD != register) {
                throw PatchException("$LET_SCREEN_TURN_OFF: $definingClass->$name does not add the flag 128")
            }
            replaceInstruction(flag, "const/16 v$register, 0x0")
        }
    }
}
