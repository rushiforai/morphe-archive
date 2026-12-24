package semicoloncolonel.mobilestream.patches.alexa.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.alexa.shared.Constants
import semicoloncolonel.mobilestream.patches.primevideo.misc.renameSharedPermissionsPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockMinervaMetrics
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackersAtDns

// Alexa 2.2.739222.0 sends device metrics through Amazon's Minerva client,
// the same one Prime Video uses, to *.prod.service.minerva.devices.a2z.com.
// Minerva reports every batch as uploaded without sending it, and the host is
// also on TrackerBlocker's list, enforced at URLConnection, at OkHttp where the
// app keeps OkHttp's public API, and at DNS. Alexa has no Firebase Analytics.
//
// Crash reports are left alone, as in most apps' Block analytics & tracking:
// Disable Bugsnag stops them.
//
// Not touched: sign-in, voice requests, devices, routines, and skills.
@Suppress("unused")
val blockAnalyticsPatch = bytecodePatch(
    name = "Block Amazon Alexa analytics & tracking",
    description = "Stops Alexa's device metrics. Disable Bugsnag stops its crash reports.",
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    // A re-signed Alexa that keeps Amazon's permission names blocks installing
    // other Amazon apps, so every Alexa patch renames them.
    dependsOn(Constants.REQUIRE_NATIVE_LIBS, renameSharedPermissionsPatch)
    dependsOn(analyticsKillSwitchesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        if (!blockMinervaMetrics()) {
            throw PatchException("Amazon's Minerva metrics client was not found; this Alexa version is not supported.")
        }
        blockTrackers()
        blockTrackersAtDns()
    }
}
