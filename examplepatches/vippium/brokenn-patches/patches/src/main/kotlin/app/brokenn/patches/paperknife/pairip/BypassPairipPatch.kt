package app.brokenn.patches.paperknife.pairip

import app.brokenn.patches.paperknife.shared.Constants.COMPATIBILITY_PAPERKNIFE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly

private val licenseCheckFingerprint = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

@Suppress("unused")
val bypassPairipPatch = bytecodePatch(
    name = "Bypass PairIP License check",
    description = "Skips the PairIP license check that blocks the app after it is re-signed.",
) {
    compatibleWith(COMPATIBILITY_PAPERKNIFE)

    execute {
        licenseCheckFingerprint.method.returnEarly()
    }
}
