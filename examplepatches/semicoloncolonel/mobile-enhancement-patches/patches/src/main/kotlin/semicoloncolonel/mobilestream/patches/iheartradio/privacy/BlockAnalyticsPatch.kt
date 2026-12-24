package semicoloncolonel.mobilestream.patches.iheartradio.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.iheartradio.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers
import semicoloncolonel.mobilestream.patches.shared.privacy.killAppsFlyer

// ─────────────────────────────────────────────────────────────────────────────
// Block analytics & tracking.
//
// iHeartRadio 10.68.0 is a native app that reports to comScore (audience
// measurement, with libcomScore.so), Braze / Appboy (marketing events, content
// cards, and geofences), Permutive (the audience-data platform the app uses to
// target ads, com.iheart.ads.permutive), AppsFlyer (install attribution),
// Firebase / Google Analytics, and the Meta (Facebook) SDK. Firebase Analytics
// and Meta's auto-logged events and ad-ID collection are turned off with their
// manifest kill switches. AppsFlyer's start and logEvent methods return early,
// so it never collects on the device. Every other service is stopped at the
// network: iHeartRadio keeps OkHttp's public API, so the shared interceptor
// attaches at every OkHttp client, and each URL.openConnection() call is
// checked against the same host blocklist, which already covers comScore
// (scorecardresearch.com), Braze, Permutive, AppsFlyer, Segment, and Firebase
// measurement (app-measurement.com). Sentry crash reports are blocked too, as
// in every app.
//
// Not touched: radio, music, podcasts, playback, sign-in (Google, Facebook
// graph API), Firebase Messaging push, Firebase Crashlytics crash reporting,
// and iHeartRadio's own first-party API. Blocking Braze stops its marketing
// pushes and in-app content cards; the app's Firebase Messaging push is left
// alone.
// ─────────────────────────────────────────────────────────────────────────────

@Suppress("unused")
val blockAnalyticsPatch = bytecodePatch(
    name = "Block iHeartRadio analytics & tracking",
    description = "Stops comScore, Braze, Permutive, AppsFlyer, the Meta (Facebook) SDK, and Firebase Analytics.",
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(analyticsKillSwitchesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        killAppsFlyer()

        blockTrackers()
    }
}
