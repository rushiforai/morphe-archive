package app.template.patches.nagarik.screenshot

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_NAGARIK_APP
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val allowScreenshotsPatch = patch(
    name = "Allow screenshots",
    description = "Clears the FLAG_SECURE constant used by screen_protector, so the app can be " +
        "screenshotted and recorded. This exposes any screen the app marked as protected, " +
        "including identity documents.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NAGARIK_APP)

    execute {
        ScreenProtectorFlagsFingerprint.let { fingerprint ->
            // Both the On and Off branches reuse this register, so zeroing it
            // neuters setFlags and clearFlags in one instruction.
            val match = fingerprint.instructionMatches.first()
            val register = match.getInstruction<OneRegisterInstruction>().registerA
            fingerprint.method.replaceInstruction(match.index, "const/16 v$register, 0x0")
        }
    }
}
