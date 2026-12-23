package app.jofslash.patches.mega.ads

import app.jofslash.patches.mega.shared.Constants.COMPATIBILITY_MEGA
import app.jofslash.patches.shared.blockNextGenGoogleAds
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Stops Google's ads from loading, also the ones you watch for a reward. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_MEGA)

    execute {
        blockNextGenGoogleAds()
    }
}
