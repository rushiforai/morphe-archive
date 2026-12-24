package semicoloncolonel.mobilestream.patches.groupon.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.groupon.shared.Constants
import semicoloncolonel.mobilestream.patches.groupon.shared.requireNativeLibsPatch
import semicoloncolonel.mobilestream.patches.shared.misc.filterJsRequests
import semicoloncolonel.mobilestream.patches.shared.privacy.TRACKER_BLOCKER
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers

// ─────────────────────────────────────────────────────────────────────────────
// Block analytics & tracking.
//
// Groupon 26.20.1 bundles Firebase Analytics, the Meta (Facebook) SDK, and
// Bloomreach Engagement (the Exponea customer-data platform, which logs what
// you browse and buy). The manifest kill switches turn off Firebase Analytics
// and Meta's auto-logged events and ad-ID collection. The host blocklist drops
// Firebase Analytics, Meta's app-event paths, and Bloomreach Engagement's
// collection host at every URL.openConnection call and at every OkHttp client
// whose public API this build keeps. The app's JavaScript requests go through
// React Native's networking module, where each URL is checked against the same
// blocklist. A blocked request fails like an offline network, which these SDKs
// already tolerate.
//
// Not touched: deals, sign-in, push, Meta's Graph API (sign-in), Crashlytics
// crash reporting, and Groupon's own first-party API.
// ─────────────────────────────────────────────────────────────────────────────

@Suppress("unused")
val blockAnalyticsPatch = bytecodePatch(
    name = "Block Groupon analytics & tracking",
    description = "Stops Firebase Analytics, the Meta (Facebook) SDK, and Bloomreach Engagement (Exponea) tracking.",
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(requireNativeLibsPatch, analyticsKillSwitchesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        filterJsRequests(TRACKER_BLOCKER)

        blockTrackers()
    }
}
