package app.jofslash.patches.mcpedl.privacy

import app.jofslash.patches.mcpedl.shared.Constants.COMPATIBILITY_MCPEDL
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
    compatibleWith(COMPATIBILITY_MCPEDL)

    execute {
        editManifest {
            it.disableFirebaseAnalytics()
        }
    }
}
