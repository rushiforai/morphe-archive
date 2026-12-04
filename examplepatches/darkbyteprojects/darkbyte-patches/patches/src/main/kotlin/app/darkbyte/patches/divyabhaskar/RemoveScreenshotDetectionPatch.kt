package app.darkbyte.patches.divyabhaskar

import app.darkbyte.patches.shared.Constants.DIVYABHASKAR_COMPATIBILITY
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private val disableScreenCaptureCallbackPatch = patch {
    execute {
        RegisterScreenCaptureCallbackFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
    }
}

private val removeMainActivityFlagSecurePatch = patch {
    execute {
        val method = MainActivitySecureFlagFingerprint.method
        val instructions = method.implementation!!.instructions
        for ((index, insn) in instructions.withIndex()) {
            if (insn.opcode == Opcode.CONST_16 && insn is NarrowLiteralInstruction && insn.narrowLiteral == 8192) {
                val reg = (insn as OneRegisterInstruction).registerA
                method.replaceInstruction(index, "const/16 v$reg, 0x0")
            }
        }
    }
}

private val removeWebViewFlagSecurePatch = patch {
    execute {
        val method = WebViewSecureFlagFingerprint.method
        val instructions = method.implementation!!.instructions
        for ((index, insn) in instructions.withIndex()) {
            if (insn.opcode == Opcode.CONST_16 && insn is NarrowLiteralInstruction && insn.narrowLiteral == 8192) {
                val reg = (insn as OneRegisterInstruction).registerA
                method.replaceInstruction(index, "const/16 v$reg, 0x0")
            }
        }
    }
}

@Suppress("unused")
val removeScreenshotDetectionPatch = patch(
    name = "Remove Screenshot Detection",
    description = "Removes FLAG_SECURE (blank screen in screen mirroring) and disables screenshot detection callbacks.",
    default = true
) {
    compatibleWith(DIVYABHASKAR_COMPATIBILITY)

    dependsOn(disableScreenCaptureCallbackPatch)
    dependsOn(removeMainActivityFlagSecurePatch)
    dependsOn(removeWebViewFlagSecurePatch)
}