package app.jofslash.patches.app9gag.ads

import app.jofslash.patches.app9gag.shared.Constants.COMPATIBILITY_NINE_GAG
import app.jofslash.patches.shared.blockNextGenGoogleAds
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide Google ads",
    description = "Stops Google's ads from loading, also the ones you watch for a reward. 9GAG's own ads and other networks' can still show. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_NINE_GAG)

    execute {
        blockNextGenGoogleAds()
    }
}
