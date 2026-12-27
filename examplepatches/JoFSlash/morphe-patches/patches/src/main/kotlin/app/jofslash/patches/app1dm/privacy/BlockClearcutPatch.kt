package app.jofslash.patches.app1dm.privacy

import app.jofslash.patches.app1dm.shared.Constants.COMPATIBILITY_ONE_DM
import app.jofslash.patches.shared.blockClearcut
import app.jofslash.patches.shared.editManifest
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val blockClearcutPatch = resourcePatch(
    name = "Block Clearcut logs",
    description = "Stops the Clearcut (Firelog) logs that Google's libraries in the app send to Google, " +
            "such as push delivery events. Push messages still arrive.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_ONE_DM)

    execute {
        editManifest { it.blockClearcut() }
    }
}
