package app.brokenn.patches.zee5.analytics

import app.brokenn.patches.zee5.shared.COMPATIBILITY_ZEE5
import app.brokenn.patches.zee5.shared.silence
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val disableAnalyticsPatch = bytecodePatch(
    name = "Disable Analytics",
    description = "Removes all analytics and tracking SDKs including Firebase, CleverTap, AppsFlyer, Mixpanel, comScore and Lotame.",
) {
    compatibleWith(COMPATIBILITY_ZEE5)

    execute {
        analyticsFingerprints.forEach { it.silence() }
    }
}
