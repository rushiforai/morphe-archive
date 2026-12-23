package app.jofslash.patches.weatherchannel.ads

import app.jofslash.patches.shared.AdSdk
import app.jofslash.patches.shared.blockAds
import app.jofslash.patches.weatherchannel.shared.Constants.COMPATIBILITY_WEATHER_CHANNEL
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Stops the banners, native and full-screen ads from loading. Ads you start yourself for a reward still work. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_WEATHER_CHANNEL)

    execute {
        blockAds(AdSdk.GOOGLE)
    }
}
