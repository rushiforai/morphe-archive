package app.jofslash.patches.stremio.privacy

import app.jofslash.patches.shared.disableFacebookEvents
import app.jofslash.patches.shared.disableFirebaseAnalytics
import app.jofslash.patches.shared.editManifest
import app.jofslash.patches.stremio.shared.Constants.COMPATIBILITY_STREMIO
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val blockTrackingPatch = resourcePatch(
    name = "Block tracking",
    description = "Turns off Google Analytics for Firebase and the Facebook SDK's automatic events.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_STREMIO)

    execute {
        editManifest {
            it.disableFirebaseAnalytics()
            it.disableFacebookEvents()
        }
    }
}
