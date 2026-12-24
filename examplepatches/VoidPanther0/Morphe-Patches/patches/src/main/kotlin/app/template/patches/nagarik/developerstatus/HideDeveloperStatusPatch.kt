package app.template.patches.nagarik.developerstatus

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_NAGARIK_APP
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val hideDeveloperStatusPatch = patch(
    name = "Hide developer options and USB debugging status",
    description = "Reports developer options and USB debugging as disabled to the safe_device " +
        "plugin. This only hides the status from the app; the system settings are unchanged.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NAGARIK_APP)

    execute {
        SafeDeviceDeveloperStatusFingerprint.let { fingerprint ->
            // Last match first: both edits replace one instruction, so the
            // earlier index stays valid.
            listOf(9, 4).forEach { filterIndex ->
                val match = fingerprint.instructionMatches[filterIndex]
                val register = match.getInstruction<TwoRegisterInstruction>().registerA
                fingerprint.method.replaceInstruction(match.index, "const/4 v$register, 0x0")
            }
        }
    }
}
