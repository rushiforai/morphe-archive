package org.ungoogled.patches.maps.ui.customization

import app.morphe.patcher.patch.bytecodePatch
import org.ungoogled.patches.maps.ui.markPatched
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS

@Suppress("unused")
val debugLogExportPatch = bytecodePatch(
    name = "Debug log export",
    description = "Adds a row in Customization to save the last five minutes of Maps logs as a ZIP file.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(customizationScreenPatch)

    execute {
        markPatched("debugLogExportPatched")
    }
}
