// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/pairip/PairipLicenseBypassPatch.kt
package me.toidicakhia.patches.w3schools.misc.pairip

import app.morphe.patcher.patch.bytecodePatch
import me.toidicakhia.patches.w3schools.shared.requireMinMatches
import me.toidicakhia.patches.w3schools.shared.stubVoid

/**
 * Internal patch that disables Pairip's runtime Play license check so re-signed builds launch.
 */
val pairipLicenseBypassPatch = bytecodePatch {
    execute {
        val matched = listOf(
            PairipCheckLicenseFingerprint,
            PairipInitializeLicenseCheckFingerprint,
            PairipConnectToLicensingServiceFingerprint,
        ).count { it.stubVoid() }

        requireMinMatches("Pairip license check", matched, minRequired = 1)
    }
}
