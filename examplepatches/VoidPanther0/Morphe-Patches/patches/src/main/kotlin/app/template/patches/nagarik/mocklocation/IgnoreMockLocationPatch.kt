package app.template.patches.nagarik.mocklocation

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_NAGARIK_APP
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val ignoreMockLocationPatch = patch(
    name = "Ignore mock location flag",
    description = "Reports locations as not coming from a mock provider. This changes only " +
        "the flag the app reads; the location request itself is untouched.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NAGARIK_APP)

    execute {
        MockLocationFlagFingerprint.let { fingerprint ->
            val callMatch = fingerprint.instructionMatches[0]
            val resultMatch = fingerprint.instructionMatches[1]
            val register = resultMatch.getInstruction<OneRegisterInstruction>().registerA

            // Replace invoke + move-result with a constant false. Remove the
            // move-result first: it is invalid without the invoke before it.
            fingerprint.method.removeInstruction(resultMatch.index)
            fingerprint.method.replaceInstruction(callMatch.index, "const/4 v$register, 0x0")
        }
    }
}
