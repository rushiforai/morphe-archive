package app.ghostknow.patches.vpncat

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_VPNCATMASTER

/**
 * Skip the PairIP "not downloaded from Google Play" check.
 *
 * The app embeds the PairIP license-check library. Its entry point
 * `LicenseClient.checkLicense(Context)` runs a local installer check (the
 * installing package must be `com.android.vending`) and then verifies the
 * license against the Google Play licensing service; on failure it shows the
 * "Something went wrong ... Check that Google Play is enabled ..." error dialog
 * or a paywall. Any re-signed build (including Morphe-patched ones) trips both
 * checks.
 *
 * Returning early from `checkLicense` skips the whole chain: no installer
 * check, no licensing-service connection, no dialog, no paywall. The check
 * state is only consumed inside the library itself, so leaving it untouched is
 * safe.
 */
@Suppress("unused")
val licenseBypassPatch = patch(
    name = "Skip Google Play license check",
    description = "Skips the PairIP license check (installer source + Play licensing service) so the patched app starts without the \"not from Google Play\" error dialog or paywall.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VPNCATMASTER)
    execute {
        LicenseCheckFingerprint.method.addInstructions(
            0,
            """
            return-void
            """.trimIndent(),
        )
    }
}
