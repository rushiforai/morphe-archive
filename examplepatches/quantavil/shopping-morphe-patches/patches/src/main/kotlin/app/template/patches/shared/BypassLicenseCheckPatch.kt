package app.template.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.PRICE_HISTORY_COMPATIBILITY

/**
 * Google's Play "pairip" licence check. It runs from `Application.attachBaseContext` and from a
 * content provider, asks the Play Store whether this install came from Play, and on failure puts
 * a "Something went wrong, check that Google Play is enabled" dialog over the app. A patched copy
 * is re-signed and installed from outside Play, so it always fails. The class names are Google's
 * own and are not obfuscated.
 */
internal val LicenseCheckFingerprint = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

@Suppress("unused")
val bypassLicenseCheckPatch = patch(
    name = "Bypass Play license check",
    description = "Stops the Google Play license check that blocks the app with " +
        "\"Something went wrong\" when it is installed outside the Play Store. Without this " +
        "patch the patched app cannot be used.",
    default = true,
) {
    compatibleWith(PRICE_HISTORY_COMPATIBILITY)

    execute {
        LicenseCheckFingerprint.method.addInstructions(0, "return-void")
    }
}
