package semicoloncolonel.mobilestream.patches.fetch.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.fetch.shared.Constants
import semicoloncolonel.mobilestream.patches.fetch.shared.requireNativeLibsPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers

// ─────────────────────────────────────────────────────────────────────────────
// Block analytics & tracking.
//
// Fetch Rewards 4.73.0 sends Firebase Analytics, Facebook, AppsFlyer, Iterable,
// and Embrace, which are turned off with the shared manifest kill switches and
// the shared host blocklist. Fetch is a native (Jetpack Compose) app, so its
// SDKs send through URL.openConnection and OkHttp, which the shared layer
// covers; it keeps OkHttp's public API, so the blocking interceptor attaches.
//
// Not touched, on purpose: sign-in, points, receipts, offers, rewards, and any
// earning or redemption flow. The app's own fraud and integrity checks (Google
// Play Integrity, reCAPTCHA Enterprise, FingerprintJS, and Adjoe Protection) are
// also left alone: the shared blocklist carries only ad and analytics hosts, so
// it does not touch them, and disabling them would risk the account rather than
// protect it.
//
// Ban risk: this patch still requires a re-signed install, which Fetch's
// server-side integrity stack can detect on its own. See the per-app warning in
// Supported apps and Known issues.
// ─────────────────────────────────────────────────────────────────────────────

@Suppress("unused")
val blockAnalyticsPatch = bytecodePatch(
    name = "Block Fetch Rewards analytics & tracking",
    description = "Stops Firebase Analytics, Facebook, AppsFlyer, Iterable, and Embrace. Does not touch sign-in, " +
        "points, receipts, offers, or the app's fraud and integrity checks.",
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(analyticsKillSwitchesPatch, requireNativeLibsPatch)

    extendWith("extensions/extension.mpe")

    execute {
        blockTrackers()
    }
}
