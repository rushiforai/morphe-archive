/*
 * Ported from semicoloncolonel/mobile-enhancement-patches
 * (https://github.com/semicoloncolonel/mobile-enhancement-patches), GPL-3.0.
 */

package dev.hyzor.patches.yahoofinance.privacy

import app.morphe.patcher.patch.patch
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.yahoofinance.shared.Constants.YAHOO_FINANCE
import dev.hyzor.patches.yahoofinance.shared.applyAnalyticsKillSwitches
import dev.hyzor.patches.yahoofinance.shared.blockTrackers
import dev.hyzor.patches.yahoofinance.shared.blockTrackersAtDns
import dev.hyzor.patches.yahoofinance.shared.offFlags
import dev.hyzor.patches.yahoofinance.shared.yahoofinanceExtensionPatch

// ─────────────────────────────────────────────────────────────────────────────
// Block analytics & tracking.
//
// Yahoo Finance 26.25.1 ships AppsFlyer, comScore, Chartbeat, Embrace, Google
// Analytics with Yahoo's server-side forwarding, and Yahoo's own beacons. The
// app's switches for them read as off (FinanceFlags.ANALYTICS), and their hosts
// are blocked where the app opens connections: URL.openConnection() and name
// lookups, since OkHttp is renamed in this build.
//
// Not touched: sign-in (Phoenix), Plaid and Yodlee brokerage linking, Google
// Play billing, push, and quotes.
// ─────────────────────────────────────────────────────────────────────────────

@Suppress("unused")
val blockAnalyticsPatch = patch(
    name = "Block Yahoo Finance analytics & tracking",
    description = "Stops the app's analytics, ad measurement, and marketing services.",
) {
    compatibleWith(YAHOO_FINANCE)
    dependsOn(yahoofinanceExtensionPatch, spoofCertificateHeaderPatch)

    execute {
        applyAnalyticsKillSwitches()
        offFlags("analyticsOff")
        blockTrackers()
        blockTrackersAtDns()
    }
}
