package semicoloncolonel.mobilestream.patches.drawnames.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.drawnames.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackersAtDns

// DrawNames 1.81.24 is a Flutter app with no OkHttp, so the shared OkHttp
// interceptor does not attach. The app's own screens talk to its server over
// Dart's HTTP stack, which this patch leaves alone. What it does cover is the
// Java-side tracking the bundled SDKs do: the manifest kill switches turn off
// Firebase Analytics collection and the advertising-id and ad-personalization
// signals, and turn off Meta's auto-logged app events and advertiser-id
// collection, and the URL and DNS layers route the SDKs' own java.net calls
// through the host blocklist.
//
// Not touched: sign-in, push alerts, and the app's own content and purchases.

@Suppress("unused")
val blockAnalyticsPatch = bytecodePatch(
    name = "Block analytics & tracking",
    description = "Stops the app's analytics, ad measurement, and marketing services.",
    default = false,
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(analyticsKillSwitchesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        blockTrackers()
        blockTrackersAtDns()
    }
}
