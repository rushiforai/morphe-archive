package app.jofslash.patches.weatherchannel.privacy

import app.jofslash.patches.shared.blockAppsFlyer
import app.jofslash.patches.shared.disableCrashlytics
import app.jofslash.patches.shared.disableFacebookEvents
import app.jofslash.patches.shared.disableFirebaseAnalytics
import app.jofslash.patches.shared.editManifest
import app.jofslash.patches.weatherchannel.shared.Constants.COMPATIBILITY_WEATHER_CHANNEL
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

private val manifestPatch = resourcePatch {
    execute {
        editManifest {
            it.disableFirebaseAnalytics()
            it.disableCrashlytics()
            it.disableFacebookEvents()
        }
    }
}

@Suppress("unused")
val blockTrackingPatch = bytecodePatch(
    name = "Block tracking",
    description = "Turns off Google Analytics for Firebase, Crashlytics' crash reports, the Facebook SDK's automatic events and AppsFlyer.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_WEATHER_CHANNEL)
    dependsOn(manifestPatch)

    execute {
        blockAppsFlyer()
    }
}
