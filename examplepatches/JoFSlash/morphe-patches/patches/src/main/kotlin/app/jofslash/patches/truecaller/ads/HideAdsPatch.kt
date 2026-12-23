package app.jofslash.patches.truecaller.ads

import app.jofslash.patches.shared.blockNextGenGoogleAds
import app.jofslash.patches.truecaller.shared.Constants.COMPATIBILITY_TRUECALLER
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide Google ads",
    description = "Stops Google's ads from loading, also the ones you watch for a reward. Truecaller's own ads and other networks' can still show. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_TRUECALLER)

    execute {
        blockNextGenGoogleAds()
    }
}
