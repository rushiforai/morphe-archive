package me.toidicakhia.patches.gnav.integrity

import app.morphe.patcher.patch.patch
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY
import me.toidicakhia.patches.shared.bypassPairIpLicenseClient

@Suppress("unused")
val gnavBypassPairIpPatch = patch(
    name = "Bypass PairIP",
    description = "Disables PairIP license verification and the \"Get this app from Play\" dialog so re-signed builds start without Google Play checks.",
    default = true,
) {
    compatibleWith(GNAV_COMPATIBILITY)

    execute {
        bypassPairIpLicenseClient(includeLocalChecks = true, minRequired = 8)
    }
}
