package semicoloncolonel.mobilestream.patches.watchduty.privacy

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers
import semicoloncolonel.mobilestream.patches.watchduty.shared.Constants
import semicoloncolonel.mobilestream.patches.watchduty.shared.Edit
import semicoloncolonel.mobilestream.patches.watchduty.shared.editWebBundle

// ─────────────────────────────────────────────────────────────────────────────
// Watch Duty 2026.11.18 sends analytics from two places.
//
// The web bundle (WebView traffic, which the tracker blocklist cannot see):
//   - PostHog product analytics and experiments (us.i.posthog.com).
//   - Sentry error and session telemetry, which also starts the native Sentry
//     SDK through the Capacitor plugin.
//   Both read their keys from the bundled ENV object, and the app skips each
//   service when its key is empty, as its own development builds do. The two
//   keys are emptied. PostHog's only flag is the Support Us copy experiment, so
//   no feature depends on it.
//
// Native: Firebase Analytics, which the bundle calls through the Capacitor
//   plugin, is stopped by its manifest kill switch, and the shared tracker
//   blocklist covers the native SDKs' own connections.
//
// Not touched: push alerts (FCM), sign-in, memberships, and maps.
// ─────────────────────────────────────────────────────────────────────────────

private val webAnalyticsPatch = resourcePatch {
    execute {
        editWebBundle(
            Edit(
                label = "the PostHog key",
                pattern = "VITE_POSTHOG_PUBLIC_KEY:`[^`]*`",
                replacement = "VITE_POSTHOG_PUBLIC_KEY:``",
            ),
            Edit(
                label = "the Sentry DSN",
                pattern = "VITE_SENTRY_DSN:`[^`]*`",
                replacement = "VITE_SENTRY_DSN:``",
            ),
        )
    }
}

@Suppress("unused")
val blockAnalyticsPatch = bytecodePatch(
    name = "Block analytics & tracking",
    description = "Stops the app's PostHog, Sentry, and Firebase analytics.",
    default = false,
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(analyticsKillSwitchesPatch, webAnalyticsPatch)

    extendWith("extensions/extension.mpe")

    execute {
        blockTrackers()
    }
}
