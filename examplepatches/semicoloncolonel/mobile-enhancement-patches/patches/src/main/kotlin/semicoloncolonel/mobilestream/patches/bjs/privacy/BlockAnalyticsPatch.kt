package semicoloncolonel.mobilestream.patches.bjs.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.bjs.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.filterJsRequests
import semicoloncolonel.mobilestream.patches.shared.privacy.TRACKER_BLOCKER
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers

// BJ's 15.15.0. LogRocket session replay, mParticle, AppsFlyer, New Relic,
// Adobe Analytics, Optimizely event logging, Firebase Analytics, and the Meta
// SDK's automatic events. The native SDKs send through OkHttp, which keeps
// its public API here, and URL.openConnection(). The JavaScript ones send
// through React Native's NetworkingModule, where each URL is checked against
// the same blocklist.
//
// Not touched: sign-in and the checks that run with it (Akamai Bot Manager
// and Riskified), OneTrust consent, Airship push, Optimizely's feature flags,
// the cart, payment, and the membership card.
@Suppress("unused")
val blockAnalyticsPatch = bytecodePatch(
    name = "Block analytics & tracking",
    description = "Stops LogRocket session replay, mParticle, AppsFlyer, New Relic, Adobe Analytics, " +
        "and Firebase Analytics.",
    default = false,
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(analyticsKillSwitchesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        filterJsRequests(TRACKER_BLOCKER)
        blockTrackers()
    }
}
