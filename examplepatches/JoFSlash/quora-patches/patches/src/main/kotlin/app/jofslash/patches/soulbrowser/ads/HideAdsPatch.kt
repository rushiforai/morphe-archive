package app.jofslash.patches.soulbrowser.ads

import app.jofslash.patches.shared.blockNextGenGoogleAds
import app.jofslash.patches.soulbrowser.shared.Constants.COMPATIBILITY_SOUL_BROWSER
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Stops Google's ads from loading, also the ones you watch for a reward. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_SOUL_BROWSER)

    execute {
        blockNextGenGoogleAds()
    }
}
