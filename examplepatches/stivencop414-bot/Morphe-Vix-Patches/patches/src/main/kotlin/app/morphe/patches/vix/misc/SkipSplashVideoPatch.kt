package app.morphe.patches.vix.misc

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val skipSplashVideoPatch = patch(
    name = "Skip startup splash video",
    description = "Skips the animated splash intro video at app launch so ViX opens directly into the main UI.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.vix())

    execute {
        SkipSplashVideoFingerprint.method.apply {
            val insns = instructions.toList()
            val branchIndex = insns.take(6).indexOfFirst { it.opcode == Opcode.IF_EQZ }
            if (branchIndex < 0) {
                throw PatchException("Splash intro branch (if-eqz) not found in $definingClass->$name")
            }
            removeInstruction(branchIndex)
        }
    }
}