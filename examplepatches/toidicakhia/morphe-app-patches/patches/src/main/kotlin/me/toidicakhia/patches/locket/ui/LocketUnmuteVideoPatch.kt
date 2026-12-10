package me.toidicakhia.patches.locket.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

/**
 * Plays Locket videos with sound instead of muting them. In 2.2.0 the
 * moment player writes its volume through the Media3 player wrapper; the
 * requested volume is replaced with 1.0 at the field write, so every
 * moment player stays audible.
 */
@Suppress("unused")
val locketUnmuteVideoPatch = bytecodePatch(
    name = "Unmute video playback",
    description = "Plays Locket videos with sound instead of muting them.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.APPEARANCE)

    execute {
        val method = LocketPlayerVolumeFingerprint.matchSingle().method
        val body = method.instructions.toList()
        val index = body.indexOfFirst { instruction ->
            instruction.opcode == Opcode.IPUT &&
                (instruction as? ReferenceInstruction)?.reference?.toString() == "Lkj3;->H:F"
        }
        if (index < 0) {
            throw PatchException("Could not locate the player volume write.")
        }
        val valueRegister = (body[index] as TwoRegisterInstruction).registerA
        method.addInstruction(index, "const v$valueRegister, 0x3f800000")
    }
}
