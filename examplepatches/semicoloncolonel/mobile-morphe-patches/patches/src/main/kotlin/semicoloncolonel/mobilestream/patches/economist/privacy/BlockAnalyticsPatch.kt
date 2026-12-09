package semicoloncolonel.mobilestream.patches.economist.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.economist.shared.Constants
import semicoloncolonel.mobilestream.patches.economist.shared.offFlags
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers

// ─────────────────────────────────────────────────────────────────────────────
// The Economist 4.114.0 turns most of its analytics on with remote flags:
// Tealium, Google Analytics, BlueConic, Airship event analytics, Brightcove
// video analytics, Permutive, and New Relic's ad, WebView, and load-time
// monitors. Those flags now read as off (EconomistFlags.TRACKING_FLAGS).
//
// The SDKs that start without a flag (Amplitude events, AppsFlyer, Conviva,
// New Relic, Firebase Analytics, and the rest) are stopped by the shared
// layers: the SDKs' manifest kill switches and the tracker host blocklist,
// which this build's OkHttp keeps its public API for.
//
// Not touched: sign-in, subscriptions, remote config (Amplitude Experiment and
// Firebase Remote Config), push, crash reporting, and consent.
// ─────────────────────────────────────────────────────────────────────────────

@Suppress("unused")
val blockAnalyticsPatch = bytecodePatch(
    name = "Block analytics & tracking",
    description = "Stops the app's analytics, audience targeting, and marketing services.",
    default = false,
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(analyticsKillSwitchesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        offFlags("trackingOff")
        blockTrackers()
    }
}
