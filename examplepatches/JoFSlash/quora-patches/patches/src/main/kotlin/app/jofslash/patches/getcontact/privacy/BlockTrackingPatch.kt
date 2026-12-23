package app.jofslash.patches.getcontact.privacy

import app.jofslash.patches.getcontact.shared.Constants.COMPATIBILITY_GETCONTACT
import app.jofslash.patches.shared.blockAdjust
import app.jofslash.patches.shared.disableCrashlytics
import app.jofslash.patches.shared.disableFacebookEvents
import app.jofslash.patches.shared.disableFirebaseAnalytics
import app.jofslash.patches.shared.editManifest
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
    description = "Turns off Google Analytics for Firebase, Crashlytics' crash reports, the Facebook SDK's automatic events and Adjust.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_GETCONTACT)
    dependsOn(manifestPatch)

    execute {
        blockAdjust()
    }
}
