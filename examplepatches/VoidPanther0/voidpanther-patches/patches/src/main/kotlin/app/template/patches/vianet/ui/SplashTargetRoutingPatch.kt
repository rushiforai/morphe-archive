package app.template.patches.vianet.ui

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_VIANET
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val splashTargetRoutingPatch = patch(
    name = "Route Vianet deep-link targets to NotificationActivity",
    description = "Forces every non-empty target_page deep link to match the Notification route so Splash opens NotificationActivity instead of falling back to MainActivity.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VIANET)

    execute {
        SplashTargetRoutingFingerprint.let { fingerprint ->
            val equalityCall = fingerprint.instructionMatches.last()
            val resultIndex = equalityCall.index + 1
            val resultRegister =
                (fingerprint.method.implementation!!.instructions[resultIndex] as OneRegisterInstruction).registerA
            fingerprint.method.replaceInstruction(resultIndex, "const/4 v$resultRegister, 0x1")
        }
    }
}
