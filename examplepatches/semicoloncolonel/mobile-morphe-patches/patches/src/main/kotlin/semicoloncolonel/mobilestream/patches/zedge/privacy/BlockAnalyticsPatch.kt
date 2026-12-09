package semicoloncolonel.mobilestream.patches.zedge.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.zedge.pairip.disablePairipVmCheckPatch
import semicoloncolonel.mobilestream.patches.zedge.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackersAtDns

// ─────────────────────────────────────────────────────────────────────────────
// Block analytics & tracking (Zedge 9.46.1, OPT-IN, default OFF).
//
// Third-party analytics in this build: Sentry (error + performance + Session
// Replay), Firebase / Google Analytics (app-measurement.com,
// google-analytics.com), and Firebase Crashlytics. The shared manifest kill
// switch deactivates Firebase Analytics collection, and the shared host
// blocklist stops Sentry (ingest.sentry.io and the regional ingest hosts) and
// Firebase / Google Analytics at every URL.openConnection() call, OkHttp client,
// and DNS lookup. Zedge keeps OkHttp's public API, so the shared interceptor
// attaches.
//
// Not touched: Firebase Crashlytics crash reporting (not analytics; left per the
// repo's convention), Zedge's own first-party content and event API, sign-in,
// push, billing, and the paid Zedge+ tier.
// ─────────────────────────────────────────────────────────────────────────────

@Suppress("unused")
val blockAnalyticsPatch = bytecodePatch(
    name = "Block analytics & tracking",
    description = "Stops the app's analytics, session replay, and attribution services.",
    default = false,
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    // The app cannot run without the Pairip bypass.
    dependsOn(disablePairipVmCheckPatch, analyticsKillSwitchesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        blockTrackers()
        blockTrackersAtDns()
    }
}
