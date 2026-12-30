package app.template.patches.vianet.dashboard

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_VIANET
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val suppressDashboardNoticesPatch = patch(
    name = "Suppress Vianet dashboard notices",
    description = "Replaces the six server-driven dashboard notice messages with an empty string when the adapter binds them. UI-only: server data is unchanged.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VIANET)

    execute {
        DashboardMessageBindingFingerprint.let { fingerprint ->
            val matches = fingerprint.instructionMatches
            // Work from the last match to the first so earlier indexes stay valid.
            matches.indices.reversed().forEach { matchIndex ->
                val invokeMatch = matches[matchIndex]
                val resultRegister = (fingerprint.method.implementation!!.instructions[invokeMatch.index + 1]
                    as OneRegisterInstruction).registerA

                // Replace the model getter call and its move-result with an empty string.
                fingerprint.method.removeInstruction(invokeMatch.index + 1)
                fingerprint.method.replaceInstruction(
                    invokeMatch.index,
                    "const-string v$resultRegister, \"\"",
                )
            }
        }
    }
}
