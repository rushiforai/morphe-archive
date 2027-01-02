package me.toidicakhia.patches.chessdna

import app.morphe.patcher.patch.*
import me.toidicakhia.patches.shared.Constants.CHESSDNA_APKS_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CHESSDNA_COMPATIBILITY
import me.toidicakhia.patches.shared.bypassPairIpLicenseClient

private const val PATCH_NAME = "Chess DNA Bypass PairIP"

/**
 * Chess DNA 1.0.21 ships PairIP 1.x (license check only): no PairIP VM,
 * startup launcher or signature check classes are present. The generated
 * `com.pairip.application.Application` runs `LicenseClient.checkLicense()`
 * in `attachBaseContext`, which rejects re-signed/repacked builds with the
 * Play licensing error dialog ("Something went wrong").
 *
 * Stubbing the Play licensing client and its local installer checks lets the
 * re-signed app start normally. The manifest keeps PairIP's Application
 * wrapper; only its license entry points and dialog triggers are neutralized.
 */
@Suppress("unused")
val chessDnaBypassPairIpPatch = patch(
    name = "Bypass PairIP",
    description = "Bypasses the PairIP license check and the Play licensing error dialog so re-signed builds start without Google Play signature or installer checks.",
    default = true,
) {
    compatibleWith(CHESSDNA_COMPATIBILITY, CHESSDNA_APKS_COMPATIBILITY)

    execute {
        bypassPairIpLicenseClient(includeLocalChecks = true, minRequired = 4)
    }
}
