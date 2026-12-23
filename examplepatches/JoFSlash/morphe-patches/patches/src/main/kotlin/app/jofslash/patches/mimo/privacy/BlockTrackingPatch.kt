package app.jofslash.patches.mimo.privacy

import app.jofslash.patches.mimo.shared.Constants.COMPATIBILITY_MIMO
import app.jofslash.patches.shared.blockAdjust
import app.jofslash.patches.shared.disableCrashlytics
import app.jofslash.patches.shared.disableFirebaseAnalytics
import app.jofslash.patches.shared.editManifest
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

private val manifestPatch = resourcePatch {
    execute {
        editManifest {
            it.disableFirebaseAnalytics()
            it.disableCrashlytics()
        }
    }
}

@Suppress("unused")
val blockTrackingPatch = bytecodePatch(
    name = "Block tracking",
    description = "Turns off Google Analytics for Firebase, Crashlytics' crash reports and Adjust.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_MIMO)
    dependsOn(manifestPatch)

    execute {
        blockAdjust()
    }
}
