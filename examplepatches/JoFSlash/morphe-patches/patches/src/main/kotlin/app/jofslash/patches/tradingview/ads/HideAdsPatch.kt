package app.jofslash.patches.tradingview.ads

import app.jofslash.patches.shared.methodOf
import app.jofslash.patches.shared.returnEarly
import app.jofslash.patches.tradingview.shared.Constants.COMPATIBILITY_TRADINGVIEW
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Stops the ad banners from loading. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_TRADINGVIEW)

    execute {
        // Asks Google for the banner and adds it to the screen.
        methodOf("Lcom/tradingview/tradingviewapp/lib/ads/manager/AdBannerView;", "show").returnEarly()
    }
}
