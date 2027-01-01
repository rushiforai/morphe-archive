package me.toidicakhia.patches.proxyman

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.shared.Constants.PROXYMAN_COMPATIBILITY
import me.toidicakhia.patches.shared.bypassPairIpLicenseClient

@Suppress("unused")
val proxymanBypassPairIpPatch = patch(
    name = "Bypass PairIP",
    description = "Bypasses the PairIP license check so re-signed builds start without its signature, installer and Play redirect checks.",
    default = true,
) {
    compatibleWith(PROXYMAN_COMPATIBILITY)

    execute {
        // The manifest Application and the license content provider both start
        // the check. A repacked APK is no longer a Play installation, so the
        // check would close the app or open the license activity.
        bypassPairIpLicenseClient()
    }
}
