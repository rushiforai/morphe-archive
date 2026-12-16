package arpit.morphe.patches.tractive.pairip

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.bytecodePatch
import arpit.morphe.patches.tractive.shared.Constants.COMPATIBILITY_TRACTIVE

/**
 * `com.pairip.application.Application` (the manifest's application class) calls this from
 * `attachBaseContext`, and `com.pairip.licensecheck.LicenseContentProvider.onCreate` calls it
 * again for the isolated licensing process.
 */
private object PairIpCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

/**
 * Disables PairIP's license check.
 *
 * Tractive ships Google's PairIP licensing wrapper: the manifest points at
 * `com.pairip.application.Application`, which runs `LicenseClient.checkLicense(context)` before
 * `super.attachBaseContext(...)`. The check talks to the Play licensing service and compares the
 * installed signature with the one baked into `LicenseClient.licensePubKey`, so a patched,
 * re-signed build gets reported as not licensed and the app shuts itself down.
 *
 * The whole kill is this one static method: the provider that runs the isolated-process check
 * calls it too, and nothing else drives the licensing state. Replacing the body removes the
 * service connection, the retries, the eventual shutdown timer and `LicenseActivity`.
 */
@Suppress("unused")
val disablePairIpPatch = bytecodePatch(
    name = "Disable PairIP license check",
    description = "Stops PairIP's licensing wrap from checking the APK signature, so a patched " +
        "(re-signed) build keeps running instead of shutting itself down.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TRACTIVE)

    execute {
        // `.locals 2` stays declared; the method returns nothing, so no register is touched.
        PairIpCheckLicenseFingerprint.method.replaceInstructions(0, "return-void")
    }
}
