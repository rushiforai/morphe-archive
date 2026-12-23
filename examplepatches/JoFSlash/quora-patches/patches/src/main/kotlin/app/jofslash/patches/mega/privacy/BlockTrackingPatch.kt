package app.jofslash.patches.mega.privacy

import app.jofslash.patches.mega.shared.Constants.COMPATIBILITY_MEGA
import app.jofslash.patches.shared.disableCrashlytics
import app.jofslash.patches.shared.disableFirebaseAnalytics
import app.jofslash.patches.shared.editManifest
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val blockTrackingPatch = resourcePatch(
    name = "Block tracking",
    description = "Turns off Google Analytics for Firebase and Crashlytics' crash reports.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_MEGA)

    execute {
        editManifest {
            it.disableFirebaseAnalytics()
            it.disableCrashlytics()
        }
    }
}
