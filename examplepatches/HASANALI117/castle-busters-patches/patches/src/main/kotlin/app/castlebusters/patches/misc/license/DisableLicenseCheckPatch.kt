package app.castlebusters.patches.misc.license

import app.castlebusters.patches.shared.Constants.COMPATIBILITY_CASTLE_BUSTERS
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

/**
 * Google Play's automatic protection: `com.pairip.application.Application.attachBaseContext` and
 * `LicenseContentProvider.onCreate` both start the check through this one method. A patched app is
 * re-signed, so the check fails and Play's "Get this game from Play" paywall closes the game.
 */
internal object CheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

@Suppress("unused")
val disableLicenseCheckPatch = patch(
    name = "Disable Play license check",
    description = "Stops the Google Play license check that closes the game when it is not installed from Google Play. " +
        "Required for any patched install.",
) {
    compatibleWith(COMPATIBILITY_CASTLE_BUSTERS)

    execute {
        CheckLicenseFingerprint.method.addInstruction(0, "return-void")
    }
}
