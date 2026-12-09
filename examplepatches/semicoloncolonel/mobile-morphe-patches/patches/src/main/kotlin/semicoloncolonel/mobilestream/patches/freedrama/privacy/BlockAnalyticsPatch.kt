package semicoloncolonel.mobilestream.patches.freedrama.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.freedrama.pairip.disablePairipVmPatch
import semicoloncolonel.mobilestream.patches.freedrama.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackersAtDns

// ─────────────────────────────────────────────────────────────────────────────
// Block analytics & tracking (OPT-IN, default OFF).
//
// Third-party SDKs in the 6.2.0 build and the hosts they send to: AppsFlyer
// (attribution, appsflyer.com / appsflyersdk.com) and Firebase / Google
// Analytics (app-measurement.com, google-analytics.com). The app keeps OkHttp's
// public API, so the shared OkHttp interceptor attaches, and the URL/DNS layers
// cover the rest. The manifest kill switches also turn off Firebase's own
// collection at source.
//
// Not touched: Crashlytics crash reporting (not analytics; left per the repo's
// convention), the app's own content API, sign-in, coin and subscription
// billing, and ads/playback.
// ─────────────────────────────────────────────────────────────────────────────

@Suppress("unused")
val blockAnalyticsPatch = bytecodePatch(
    name = "Block analytics & tracking",
    description = "Stops the app's analytics and attribution services.",
    default = false,
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    // The app cannot run without the Pairip bypass.
    dependsOn(disablePairipVmPatch, analyticsKillSwitchesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        blockTrackers()
        blockTrackersAtDns()
    }
}
