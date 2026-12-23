package app.template.patches.ninjavpn.privacy

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.ninjavpn.NinjaDashboardResume
import app.template.patches.ninjavpn.NinjaDashboardStart
import app.template.patches.ninjavpn.NinjaRatingGate
import app.template.patches.ninjavpn.callsMethod
import app.template.patches.ninjavpn.forceMoveResultAfter
import app.template.patches.ninjavpn.requireUniqueMethod
import app.template.patches.shared.Constants.NINJAVPN_COMPATIBILITY
import app.template.patches.shared.patchLog

/**
 * Skips the first-run consent sheet, the Play install-referrer read and the rating sheet.
 *
 * ## Recon (1.4.8)
 *  - `Dashboard.onResume()` shows `Lyo;` (the UMP/consent view) until
 *    `Config$Act.CONSENT` exists, then calls `Dashboard.y()`.
 *  - `Dashboard.y()` constructs `Luf0;(Dashboard)` (Play Install Referrer) when
 *    `Config$Tag.REFERRER` is absent.
 *  - `Lkh0;->run()` opens the rating sheet when `Config$Act.RATING` exists and the
 *    server-provided policy says `rating=true`.
 *  - The referrer and rating values are also attached to the `manifest` request sent
 *    to the Ninja edge, so skipping them removes that telemetry too.
 *
 * Each patch point is the `move-result` that the app immediately branches on. The
 * underlying calls still run (side effects preserved); only their boolean result is
 * forced. Pair with "Disable trackers" for the actual analytics shutdown.
 */
@Suppress("unused")
val ninjaDisablePromptsPatch = bytecodePatch(
    name = "Disable prompts",
    description = "Skips the first-run consent sheet, the Play install-referrer read and the " +
        "rating sheet. The referrer/rating values are also no longer attached to the edge " +
        "manifest request.",
    default = true,
) {
    category("Privacy")
    compatibleWith(NINJAVPN_COMPATIBILITY)

    execute {
        NinjaDashboardResume
            .requireUniqueMethod("Dashboard.onResume consent gate")
            .forceMoveResultAfter(
                "Dashboard.onResume Config\$Act.CONSENT result",
                callsMethod("Lnj;", "l", "Z"),
                1,
            )

        NinjaDashboardStart
            .requireUniqueMethod("Dashboard.y referrer gate")
            .forceMoveResultAfter(
                "Dashboard.y Config\$Tag.REFERRER result",
                callsMethod("Lnj;", "l", "Z"),
                1,
            )

        NinjaRatingGate
            .requireUniqueMethod("kh0.run rating gate")
            .forceMoveResultAfter(
                "kh0.run Config\$Act.RATING result",
                callsMethod("Lnj;", "l", "Z"),
                0,
            )

        patchLog("Ninja VPN consent, referrer and rating prompts disabled")
    }
}
