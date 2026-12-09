package app.zaxor.patches.maps.navigation

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.CATEGORY_OFFLINE
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch

/**
 * Local offline route & stop notes vault (Wave V, 100% device-only, zero telemetry).
 */
@Suppress("unused")
val offlineTripNotesPatch = bytecodePatch(
    name = "Local offline route & stop notes vault",
    description = "Adds a private 100% offline route and stop notes vault inside Zaxor Maps Customization for storing gate codes, fuel stops, and trip checklists strictly on-device.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_OFFLINE)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, app.zaxor.patches.maps.ui.customization.customizationScreenPatch)

    execute {
        markZaxorPatched("offlineTripNotesPatched")
    }
}
