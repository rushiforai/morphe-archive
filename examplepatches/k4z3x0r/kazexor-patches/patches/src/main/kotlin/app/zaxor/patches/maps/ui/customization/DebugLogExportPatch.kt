package app.zaxor.patches.maps.ui.customization

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.markPatched

@Suppress("unused")
val debugLogExportPatch = bytecodePatch(
    name = "Debug log export",
    description = "Optional: adds a Diagnostics row in Customization to save the last 60 seconds of Maps logs as a ZIP archive via Android's document picker.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(customizationScreenPatch)

    execute {
        markPatched("debugLogExportPatched")
    }
}
