package app.jofslash.patches.lingq.privacy

import app.jofslash.patches.lingq.shared.Constants.COMPATIBILITY_LINGQ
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
    compatibleWith(COMPATIBILITY_LINGQ)

    execute {
        editManifest {
            it.disableFirebaseAnalytics()
            it.disableCrashlytics()
        }
    }
}
