package semicoloncolonel.mobilestream.patches.bumble.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.bumble.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackersAtDns
import semicoloncolonel.mobilestream.patches.shared.privacy.killAppsFlyer

// ─────────────────────────────────────────────────────────────────────────────
// Block analytics & tracking (OPT-IN, default OFF).
//
// Bumble 5.495.0 ships a heavy behavioral/engagement stack (static teardown
// 2026-12-01): AppsFlyer (attribution), Braze (sdk.iad-01.braze.com /
// sondheim.braze.com — lifecycle + auto-push nudges), Statsig (experimentation),
// Sentry (session telemetry), Facebook App Events. The shared host blocklist
// (BlockTrackers.kt) already covers appsflyer.com/appsflyersdk.com, braze.com +
// subdomains / appboy.com, Sentry ingest hosts, Statsig event logging
// (prodregistryv2.org, NOT its flag host), and graph.facebook.com. These SDKs
// connect through URL.openConnection, which blockTrackers() hooks. Bumble and
// Bumble For Friends rename OkHttp, so the OkHttp interceptor layer does not
// attach. Bumble's Snowplow collector (com-bumble-prod1.collector.snplow.net,
// enabled by the server flag ALLOW_SNOWPLOW) sends through that renamed OkHttp,
// so the DNS layer (blockTrackersAtDns) is added: OkHttp's default DNS still
// resolves through InetAddress.getAllByName, so blocked hosts fail there,
// whichever client sends to them. That also covers logz.io log shipping and
// GIPHY analytics. Sentry session replay stays off: no code or manifest
// value sets its sample rates. The manifest kill switches disable Firebase
// Analytics + Meta auto-logged events / ad-ID collection.
//
// NOT touched: anti-fraud / integrity (Arkose, Veriff, Probity, Play Integrity, DexGuard),
// GetStream chat + video, Firebase Cloud Messaging, Play Billing, crash
// reporting, and anything behind a paywall. This patch removes NO paid feature.
//
// FEASIBILITY CAVEAT (see dating-apps-teardown-deep-dive.md): shipping this
// requires a re-signed APK, which Bumble's DexGuard reports to its Jinba backend
// as IS_REPACKAGED and which Arkose/Veriff fingerprint independently. Account/
// device ban risk is UNVERIFIED and must be settled by an on-device throwaway
// test before release. Do not ship untested.
//
// First-party event endpoints (api.cloud.bumble.com Jinba) are inseparable
// from core function and are left alone.
// ─────────────────────────────────────────────────────────────────────────────

@Suppress("unused")
val blockAnalyticsPatch = bytecodePatch(
    name = "Block analytics & tracking",
    description = "Stops the app's analytics, ad measurement, and marketing services.",
    default = false,
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY, Constants.BFF_COMPATIBILITY)

    dependsOn(analyticsKillSwitchesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        // AppsFlyer never starts collecting/uploading (host list also blocks it).
        killAppsFlyer()

        blockTrackers()
        blockTrackersAtDns()
    }
}
