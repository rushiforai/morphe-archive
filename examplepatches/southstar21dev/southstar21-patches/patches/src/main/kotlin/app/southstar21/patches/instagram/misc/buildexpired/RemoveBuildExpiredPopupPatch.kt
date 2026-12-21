package app.southstar21.patches.instagram.misc.buildexpired

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.instagram.shared.Constants.COMPATIBILITY_INSTAGRAM

// Ported from https://github.com/brosssh/instagram-morphe-patches-library (GPLv3).
@Suppress("unused")
val removeBuildExpiredPopupPatch = bytecodePatch(
    name = "Remove build expired popup",
    description = "Removes the popup Instagram shows once the installed version has aged, asking you to update.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        // The int parameter is the age in days: always report a build that is 1 day old. Its
        // register is p<index + 1>, p0 being the manager itself.
        SnoozeExpirationManagerInitFingerprint.method.apply {
            check(parameterTypes.none { it.toString() == "J" || it.toString() == "D" }) { "$name: a wide parameter moves the registers" }
            val age = parameterTypes.size - 3 + 1
            addInstruction(0, "const/4 p$age, 0x1")
        }
    }
}
