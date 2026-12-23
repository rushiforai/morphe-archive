package app.jofslash.patches.deepl.privacy

import app.jofslash.patches.deepl.shared.Constants.COMPATIBILITY_DEEPL
import app.jofslash.patches.shared.disableSentry
import app.jofslash.patches.shared.editManifest
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val blockTrackingPatch = resourcePatch(
    name = "Block tracking",
    description = "Turns off Sentry's error reports.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_DEEPL)

    execute {
        editManifest {
            it.disableSentry()
        }
    }
}
