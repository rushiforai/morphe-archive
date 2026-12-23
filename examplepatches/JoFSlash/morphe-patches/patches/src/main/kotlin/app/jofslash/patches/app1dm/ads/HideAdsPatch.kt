package app.jofslash.patches.app1dm.ads

import app.jofslash.patches.app1dm.shared.Constants.COMPATIBILITY_ONE_DM
import app.jofslash.patches.shared.AdSdk
import app.jofslash.patches.shared.blockAds
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Stops the banners, native and full-screen ads from loading. Ads you start yourself for a reward still work. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_ONE_DM)

    execute {
        blockAds(AdSdk.GOOGLE, AdSdk.APPLOVIN)
    }
}
