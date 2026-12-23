package app.jofslash.patches.getcontact.ads

import app.jofslash.patches.getcontact.shared.Constants.COMPATIBILITY_GETCONTACT
import app.jofslash.patches.shared.AdSdk
import app.jofslash.patches.shared.blockAds
import app.jofslash.patches.shared.blockNextGenGoogleAds
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Stops Google's ads from loading, also the ones you watch for a reward. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_GETCONTACT)

    execute {
        blockAds(AdSdk.APPLOVIN)
        blockNextGenGoogleAds()
    }
}
