// patches/src/main/kotlin/app/w3s/patches/w3schools/misc/pairip/PairipLicenseBypassPatch.kt
package app.w3s.patches.w3schools.misc.pairip

import app.morphe.patcher.patch.patch
import app.w3s.patches.w3schools.shared.requireMinMatches
import app.w3s.patches.w3schools.shared.stubVoid

/**
 * Internal patch that disables Pairip's runtime Play license check so re-signed builds launch.
 */
val pairipLicenseBypassPatch = patch {
    execute {
        val matched = listOf(
            PairipCheckLicenseFingerprint,
            PairipInitializeLicenseCheckFingerprint,
            PairipConnectToLicensingServiceFingerprint,
        ).count { it.stubVoid() }

        requireMinMatches("Pairip license check", matched, minRequired = 1)
    }
}
