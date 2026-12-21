package app.ghostknow.patches.kaivpn

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_KAIVPN

/**
 * Skip the PairIP "not downloaded from Google Play" check.
 *
 * Kai VPN embeds the PairIP license-check library (the same one as in VPN Cat
 * Master). Its entry point `LicenseClient.checkLicense(Context)` runs a local
 * installer check (the installing package must be com.android.vending) and
 * then verifies the license against the Google Play licensing service. Any
 * re-signed build — including Morphe-patched ones — trips both checks: the app
 * then shows a Play paywall and calls `System.exit(0)`, so it appears to
 * crash right after launch.
 *
 * Returning early from `checkLicense` skips the whole chain: no installer
 * check, no licensing-service connection, no paywall, no exit. The check state
 * is only consumed inside the library itself, so leaving it untouched is safe.
 */
@Suppress("unused")
val licenseBypassPatch = patch(
    name = "Skip Google Play license check",
    description = "Skips the PairIP license check (installer source + Play licensing service) so the patched app starts without the \"not from Google Play\" paywall or immediate exit.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_KAIVPN)
    execute {
        LicenseCheckFingerprint.method.addInstructions(
            0,
            """
            return-void
            """.trimIndent(),
        )
    }
}
