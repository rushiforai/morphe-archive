package app.jofslash.patches.busuu.ads

import app.jofslash.patches.busuu.shared.Constants.COMPATIBILITY_BUSUU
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
    compatibleWith(COMPATIBILITY_BUSUU)

    execute {
        blockAds(AdSdk.GOOGLE, AdSdk.APPLOVIN, AdSdk.IRONSOURCE)
    }
}
