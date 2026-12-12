package semicoloncolonel.mobilestream.patches.nytgames.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.nytgames.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers

// ─────────────────────────────────────────────────────────────────────────────
// Block analytics & tracking (OPT-IN, default OFF).
//
// Third-party SDKs in NYT Games 6.51.0: AppsFlyer, Datadog, Iterate (in-app
// surveys), and Firebase Analytics. The app keeps OkHttp's public names, so
// both shared layers apply: URLConnection and OkHttp (see BlockTrackers.kt).
//
// Not touched: Statsig (the app's feature flags), DataDome (bot protection on
// NYT's own servers), Crashlytics, sign-in, and puzzle loading.
// ─────────────────────────────────────────────────────────────────────────────

@Suppress("unused")
val blockAnalyticsPatch = bytecodePatch(
    name = "Block analytics & tracking",
    description = "Stops the app's analytics, ad measurement, and marketing services.",
    default = false,
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(analyticsKillSwitchesPatch)

    extendWith("extensions/extension.mpe")

    execute { blockTrackers() }
}
