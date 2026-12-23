package app.jofslash.patches.yahoomail.ads

import app.jofslash.patches.shared.AdSdk
import app.jofslash.patches.shared.blockAds
import app.jofslash.patches.yahoomail.shared.Constants.COMPATIBILITY_YAHOO_MAIL
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide Google ads",
    description = "Stops Google's ads from loading. Ads from Yahoo Mail's own servers and other networks can still show. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_YAHOO_MAIL)

    execute {
        blockAds(AdSdk.GOOGLE)
    }
}
