package app.jofslash.patches.app9gag.privacy

import app.jofslash.patches.app9gag.shared.Constants.COMPATIBILITY_NINE_GAG
import app.jofslash.patches.shared.disableCrashlytics
import app.jofslash.patches.shared.disableFacebookEvents
import app.jofslash.patches.shared.disableFirebaseAnalytics
import app.jofslash.patches.shared.editManifest
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val blockTrackingPatch = resourcePatch(
    name = "Block tracking",
    description = "Turns off Google Analytics for Firebase, Crashlytics' crash reports and the Facebook SDK's automatic events.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_NINE_GAG)

    execute {
        editManifest {
            it.disableFirebaseAnalytics()
            it.disableCrashlytics()
            it.disableFacebookEvents()
        }
    }
}
