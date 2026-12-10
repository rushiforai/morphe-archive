package app.saketh.patches.webnovel.library

import app.morphe.patcher.patch.patch
import app.saketh.patches.shared.Constants.COMPATIBILITY_WEBNOVEL
import app.saketh.patches.webnovel.controls.patchControlsRuntime
import app.saketh.patches.webnovel.controls.registerFeature

@Suppress("unused")
val libraryBackupPatch = patch(
    name = "Library backup",
    description = "Exports Library books and reading positions to a file. Restores only missing books to the normal Library without replacing existing progress.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WEBNOVEL)
    dependsOn(patchControlsRuntime)

    execute {
        registerFeature("library_backup")
    }
}
