package app.template.patches.hamropatro.update

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_HAMRO_PATRO
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val bypassUpdatePromptPatch = patch(
    name = "Bypass update prompt",
    description = "Skips the deep-link update prompt by forcing the parsed version code to " +
        "zero before it is compared. The server can still reject old clients.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMRO_PATRO)

    execute {
        UpdatePromptFingerprint.let { fingerprint ->
            // IF_LE compares the server version against the current version code.
            val match = fingerprint.instructionMatches[4]
            val register = match.getInstruction<TwoRegisterInstruction>().registerA
            fingerprint.method.addInstructions(match.index, "const/16 v$register, 0x0")
        }
    }
}
