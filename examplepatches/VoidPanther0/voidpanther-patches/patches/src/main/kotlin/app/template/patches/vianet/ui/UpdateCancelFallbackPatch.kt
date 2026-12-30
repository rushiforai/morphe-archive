package app.template.patches.vianet.ui

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_VIANET
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val updateCancelFallbackPatch = patch(
    name = "Fallback to app after Vianet update cancel or failure",
    description = "Forces the cancelled and failed in-app update result paths to the normal app-completion handler instead of calling finishAffinity, so dismissing the update still enters the app.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VIANET)

    execute {
        listOf(
            SplashUpdateCancelResultFingerprint,
            SplashUpdateFailedResultFingerprint,
        ).forEach { fingerprint ->
            val finishFlagCheck = fingerprint.instructionMatches.last()
            val register = finishFlagCheck.getInstruction<OneRegisterInstruction>().registerA
            fingerprint.method.replaceInstruction(finishFlagCheck.index, "const/4 v$register, 0x0")
        }
    }
}
