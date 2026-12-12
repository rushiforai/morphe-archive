package semicoloncolonel.mobilestream.patches.samsclub.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.samsclub.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackersAtDns

// Sam's Club 26.11.50. Quantum Metric session replay (quantummetric.com),
// Firebase Analytics, and the Meta SDK's automatic events, which are turned
// off with their manifest kill switches. Hosts are blocked at OkHttp,
// URLConnection, and DNS.
//
// Not touched: sign-in and the fraud checks that run with it (PerimeterX,
// ThreatMetrix, BehavioSec, iovation, and Prove), Airship push, the cart,
// payment, and the membership card.
@Suppress("unused")
val blockAnalyticsPatch = bytecodePatch(
    name = "Block analytics & tracking",
    description = "Stops Quantum Metric session replay, Firebase Analytics, and Meta app events.",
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
