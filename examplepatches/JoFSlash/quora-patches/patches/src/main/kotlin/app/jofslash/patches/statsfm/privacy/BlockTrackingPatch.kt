package app.jofslash.patches.statsfm.privacy

import app.jofslash.patches.shared.blockAppsFlyer
import app.jofslash.patches.shared.disableCrashlytics
import app.jofslash.patches.shared.disableFacebookEvents
import app.jofslash.patches.shared.disableFirebaseAnalytics
import app.jofslash.patches.shared.disableSentry
import app.jofslash.patches.shared.editManifest
import app.jofslash.patches.statsfm.shared.Constants.COMPATIBILITY_STATS_FM
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

private val manifestPatch = resourcePatch {
    execute {
        editManifest {
            it.disableFirebaseAnalytics()
            it.disableCrashlytics()
            it.disableFacebookEvents()
            it.disableSentry()
        }
    }
}

@Suppress("unused")
val blockTrackingPatch = bytecodePatch(
    name = "Block tracking",
    description = "Turns off Google Analytics for Firebase, Crashlytics' crash reports, the Facebook SDK's automatic events, AppsFlyer and Sentry's error reports.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_STATS_FM)
    dependsOn(manifestPatch)

    execute {
        blockAppsFlyer()
    }
}
