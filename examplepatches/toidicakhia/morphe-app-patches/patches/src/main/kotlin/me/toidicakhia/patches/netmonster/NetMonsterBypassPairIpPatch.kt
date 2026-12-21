package me.toidicakhia.patches.netmonster

import app.morphe.patcher.patch.bytecodePatch
import me.toidicakhia.patches.shared.Constants.NETMONSTER_COMPATIBILITY
import me.toidicakhia.patches.shared.bypassPairIpLicenseClient

@Suppress("unused")
val netMonsterBypassPairIpPatch = bytecodePatch(
    name = "Bypass PairIP",
    description = "Bypasses the PairIP license check so the repacked app starts without its signature and installer checks.",
    default = true,
) {
    compatibleWith(NETMONSTER_COMPATIBILITY)

    execute {
        // PairIP's license check is invoked from its generated Application
        // (attachBaseContext) and content provider. Repacked APKs are not
        // recognized as Play installations, so skipping the check avoids the
        // paywall/exit path before the app starts.
        bypassPairIpLicenseClient()
    }
}
