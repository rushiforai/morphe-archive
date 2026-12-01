package io.nachtalb.patches.truenas

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

private object InitializeLicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "initializeLicenseCheck",
    returnType = "V",
    parameters = listOf(),
)

@Suppress("unused")
val disableLicenseCheckPatch = patch(
    name = "Disable Play license check",
    description = "Removes the Google Play license check, which blocks the app with a " +
        "\"Get this app from Play\" screen when the patched app is not installed by the Play Store.",
) {
    compatibleWith(COMPATIBILITY_TRUENAS_COMPANION)

    execute {
        InitializeLicenseCheckFingerprint.method.returnEarly()
    }
}
