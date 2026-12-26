package app.template.patches.khalti.pairip

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_KHALTI

@Suppress("unused")
val disablePairIpLicenseCheckPatch = patch(
    name = "Disable PairIP license check",
    description = "Disables the local PairIP license check; server-side checks are unaffected.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_KHALTI)

    execute {
        // Void method: returns before binding to the licensing service, the JWS
        // verification, the error dialog and the delayed app shutdown.
        PairIpCheckLicenseFingerprint.method.returnEarly()
    }
}
