package app.jofslash.patches.filesbygoogle.privacy

import app.jofslash.patches.filesbygoogle.shared.Constants.COMPATIBILITY_FILES_BY_GOOGLE
import app.jofslash.patches.shared.disableFirebaseAnalytics
import app.jofslash.patches.shared.editManifest
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val blockTrackingPatch = resourcePatch(
    name = "Block tracking",
    description = "Turns off Google Analytics for Firebase.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_FILES_BY_GOOGLE)

    execute {
        editManifest {
            it.disableFirebaseAnalytics()
        }
    }
}
