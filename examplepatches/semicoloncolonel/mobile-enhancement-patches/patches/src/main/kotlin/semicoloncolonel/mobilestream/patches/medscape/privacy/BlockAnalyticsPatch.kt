package semicoloncolonel.mobilestream.patches.medscape.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.medscape.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers

// Medscape 13.5.0. The trackers send over HttpURLConnection and OkHttp, which
// the shared layer checks against the host blocklist, plus the SDKs' manifest
// kill switches. Covered: Adobe Analytics, AppsFlyer, comScore, Contentsquare,
// Meta app events, and Firebase/Google Analytics.
//
// Not touched: Airship, which also delivers the news alerts, and OneTrust,
// which keeps the privacy choices.

@Suppress("unused")
val blockAnalyticsPatch = bytecodePatch(
    name = "Block analytics & tracking",
    description = "Stops the app's analytics, attribution, and audience-measurement services.",
    default = false,
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(analyticsKillSwitchesPatch)
    extendWith("extensions/extension.mpe")

    execute { blockTrackers() }
}
