package app.akkay.patches.sai

import app.akkay.patches.shared.Constants.COMPATIBILITY_SAI
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val disableLicenseCheckPatch = patch(
    name = "Disable License Check",
    description = "Disables Google Play Pairip license verification so the patched app runs without Play Store install checks.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SAI)

    execute {
        PairipCheckLicenseFingerprint.method.returnEarly()
        PairipInitializeLicenseCheckFingerprint.method.returnEarly()
    }
}
