package app.linksheet.patches.samsung

import app.linksheet.patches.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

@Suppress("unused")
val unsupportedBrowserBypass = patch(
    name = "Bypass 'Unsupported browser' error",
    description = "Bypasses the 'Unsupported browser' error that the Samsung-app launched login page shows by spoofing the launching browser to be Chrome",
    default = true
) {
    compatibleWith(Constants.SAMSUNG_SMART_THINGS, Constants.SAMSUNG_HEALTH)

    execute {
        val method = SvcParamBuilderFingerprint.method
        val secondSbAppendIndex = SvcParamBuilderFingerprint.instructionMatches.last().index
        val packageNameRegister = method.getInstruction<FiveRegisterInstruction>(secondSbAppendIndex).registerD
        SvcParamBuilderFingerprint.method.addInstruction(
            secondSbAppendIndex,
            """const-string v${packageNameRegister}, "com.android.chrome""""
        )
    }
}
