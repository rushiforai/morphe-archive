package semicoloncolonel.mobilestream.patches.gowish.privacy

import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.gowish.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.filterJsRequests
import semicoloncolonel.mobilestream.patches.shared.misc.requireNativeLibsPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.TRACKER_BLOCKER
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackersAtDns

// ─────────────────────────────────────────────────────────────────────────────
// GoWish 9.3.7 — Block analytics & tracking (OPT-IN, default OFF).
//
// GoWish is a React Native (Expo) app that ships AppsFlyer, Adjust, Firebase
// Analytics, Amplitude (events plus rrweb session replay), and Sentry (error,
// performance, and session replay). The manifest kill switch deactivates
// Firebase Analytics, and the shared host blocklist stops AppsFlyer
// (appsflyersdk.com), Adjust (adjust.com), Firebase/Google Analytics
// (app-measurement.com, google-analytics.com), Amplitude (api2.amplitude.com,
// api.eu.amplitude.com, and the sr-client-cfg session-replay config), and
// Sentry (ingest.sentry.io) at every URL.openConnection() call and OkHttp
// client. The app's JavaScript sends through React Native's NetworkingModule,
// where the same blocklist is applied to each request URL.
//
// Kept reachable: Amplitude Experiment flag hosts (*.lab.amplitude.com), which
// serve feature configuration the app needs, and gtm.gowish.com, GoWish's own
// first-party host.
//
// Not touched: the paid "GoWish plus" tier (Google Play Billing), sign-in,
// push, and images. Blocking Sentry's ingest also stops its crash reports; the
// patch is off by default, so this applies only when a user turns it on.
// ─────────────────────────────────────────────────────────────────────────────

private val requireNativeLibs = requireNativeLibsPatch("GoWish", "libreactnative.so")

@Suppress("unused")
val blockAnalyticsPatch: BytecodePatch = bytecodePatch(
    name = "Block analytics & tracking",
    description = "Stops the app's analytics, session replay, and marketing services.",
    default = false,
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(requireNativeLibs, analyticsKillSwitchesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        filterJsRequests(TRACKER_BLOCKER)

        blockTrackers()
        blockTrackersAtDns()
    }
}
