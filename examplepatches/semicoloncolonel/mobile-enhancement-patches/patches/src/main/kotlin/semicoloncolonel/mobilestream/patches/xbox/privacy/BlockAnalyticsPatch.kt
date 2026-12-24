package semicoloncolonel.mobilestream.patches.xbox.privacy

import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.shared.misc.isOptionOn
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers
import semicoloncolonel.mobilestream.patches.shared.privacy.gatedAnalyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.xbox.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Block analytics & tracking (OPT-IN, default OFF).
//
// The Xbox app is a React Native (Hermes) app, so its screens and logic live
// in index.android.bundle, not in the Java this patch touches. It ships no
// third-party ad SDK; its telemetry is Microsoft's own: App Center
// (in.appcenter.ms), 1DS / OneCollector (events.data.microsoft.com), and
// Application Insights (dc.services.visualstudio.com, applicationinsights.io).
// Each of these uploads over OkHttp or HttpURLConnection, and the app keeps
// OkHttp's public names, so both shared layers apply (see BlockTrackers.kt):
// the host blocklist is enforced at every OkHttp client and every
// URL.openConnection() call site, which includes the React Native networking
// stack that carries the JavaScript layer's own telemetry. The manifest kill
// switches turn off Firebase's own collection.
//
// This patch edits no JavaScript, so App Center CodePush over-the-air updates
// are not affected.
//
// Not touched: Xbox Live services, Microsoft account sign-in (XAL,
// login.live.com), push (Firebase messaging), or Sentry crash reporting.
//
// Off by default: a re-signed Xbox build can get a Microsoft account flagged
// or banned on integrity-heavy services, so this is opt-in and carries that
// warning.
// ─────────────────────────────────────────────────────────────────────────────

@Suppress("unused")
val blockAnalyticsPatch: BytecodePatch = bytecodePatch(
    name = "Block Xbox analytics & tracking",
    description = "Stops the app's analytics, ad measurement, and marketing services.",
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(gatedAnalyticsKillSwitchesPatch { isOptionOn(blockAnalyticsPatch, "analytics") })

    extendWith("extensions/extension.mpe")

    booleanOption(
        key = "analytics",
        default = false,
        title = "Analytics and tracking services",
        description = "Stops the app's analytics, ad measurement, and marketing services.",
    )

    execute {
        if (!isOptionOn(blockAnalyticsPatch, "analytics")) return@execute

        blockTrackers()
    }
}
