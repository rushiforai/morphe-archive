package semicoloncolonel.mobilestream.patches.kcl.privacy

import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.kcl.shared.Constants
import semicoloncolonel.mobilestream.patches.kcl.shared.requireNativeLibsPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackersAtDns

// ─────────────────────────────────────────────────────────────────────────────
// Block analytics & tracking.
//
// Krazy Coupon Lady 2026.36.0 is a native Jetpack Compose app that sends to
// Segment (its event hub), Amplitude, Adjust (install attribution), Braze
// (marketing events and content cards), Datadog (session monitoring), the Meta
// SDK, and Firebase Analytics. Firebase Analytics and the Meta SDK are turned
// off with their manifest kill switches. Adjust's start methods return early,
// so it never collects on the device. Every other service is stopped at the
// network: the app's OkHttp is R8-renamed, so the shared OkHttp interceptor
// does not attach, and hosts are instead blocked at URL.openConnection() and
// at DNS (OkHttp's system resolver), where the one blocklist covers Segment,
// Amplitude, Braze, Datadog, and Google Analytics. Sentry crash reports are
// blocked too, as in every app.
//
// Not touched: deals, coupons, search, sign-in (Google, Facebook, Firebase
// Auth), rewards, Firebase Messaging push, and Firestore. Blocking Braze stops
// its marketing pushes and in-app content cards.
// ─────────────────────────────────────────────────────────────────────────────

@Suppress("unused")
val blockAnalyticsPatch: BytecodePatch = bytecodePatch(
    name = "Block Krazy Coupon Lady analytics & tracking",
    description = "Stops Segment, Amplitude, Adjust, Braze, Datadog, the Meta SDK, and Firebase Analytics.",
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(requireNativeLibsPatch, analyticsKillSwitchesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        blockTrackers()
        blockTrackersAtDns()
    }
}
