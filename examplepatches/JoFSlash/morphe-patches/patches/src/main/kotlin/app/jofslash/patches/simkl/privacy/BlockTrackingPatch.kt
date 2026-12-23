package app.jofslash.patches.simkl.privacy

import app.jofslash.patches.shared.disableFirebaseAnalytics
import app.jofslash.patches.shared.editManifest
import app.jofslash.patches.simkl.shared.Constants.COMPATIBILITY_SIMKL
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val blockTrackingPatch = resourcePatch(
    name = "Block tracking",
    description = "Turns off Google Analytics for Firebase.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_SIMKL)

    execute {
        editManifest {
            it.disableFirebaseAnalytics()
        }
    }
}
