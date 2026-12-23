package app.jofslash.patches.sofascore.ads

import app.jofslash.patches.shared.AdSdk
import app.jofslash.patches.shared.blockAds
import app.jofslash.patches.sofascore.shared.Constants.COMPATIBILITY_SOFASCORE
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Stops the banners and full-screen ads from loading. Ads you start yourself for a reward still work. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_SOFASCORE)

    execute {
        blockAds(AdSdk.GOOGLE)
    }
}
