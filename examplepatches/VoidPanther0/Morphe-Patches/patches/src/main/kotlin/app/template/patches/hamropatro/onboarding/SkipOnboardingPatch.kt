package app.template.patches.hamropatro.onboarding

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_HAMRO_PATRO
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val skipOnboardingPatch = patch(
    name = "Skip onboarding",
    description = "Treats onboarding as already completed, so the onboarding activity " +
        "finishes instead of showing its screens.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMRO_PATRO)

    execute {
        OnboardingCreateFingerprint.let { fingerprint ->
            // IF_NEZ branches to the onboarding UI when the flag is set.
            val match = fingerprint.instructionMatches[3]
            val register = match.getInstruction<OneRegisterInstruction>().registerA
            fingerprint.method.addInstructions(match.index, "const/4 v$register, 0x0")
        }
    }
}
