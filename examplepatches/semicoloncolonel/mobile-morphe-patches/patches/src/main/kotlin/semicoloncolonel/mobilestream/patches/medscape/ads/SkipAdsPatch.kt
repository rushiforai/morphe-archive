package semicoloncolonel.mobilestream.patches.medscape.ads

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.medscape.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.ads.skipWbmdAds

// Medscape 13.5.0. The ads come from WebMD's own ad SDK (com.wbmd.ads), which is
// shared with the other app. See WbmdAdSdk.kt.

@Suppress("unused")
val skipAdsPatch = bytecodePatch(
    name = "Skip ads",
    description = "Removes the banner, native, and full-screen ads.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    execute { skipWbmdAds() }
}
