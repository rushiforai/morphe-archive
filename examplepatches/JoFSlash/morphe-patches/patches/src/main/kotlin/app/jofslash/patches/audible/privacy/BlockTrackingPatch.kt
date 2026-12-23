package app.jofslash.patches.audible.privacy

import app.jofslash.patches.audible.shared.Constants.COMPATIBILITY_AUDIBLE
import app.jofslash.patches.shared.disableCrashlytics
import app.jofslash.patches.shared.editManifest
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val blockTrackingPatch = resourcePatch(
    name = "Block tracking",
    description = "Turns off Crashlytics' crash reports.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_AUDIBLE)

    execute {
        editManifest {
            it.disableCrashlytics()
        }
    }
}
