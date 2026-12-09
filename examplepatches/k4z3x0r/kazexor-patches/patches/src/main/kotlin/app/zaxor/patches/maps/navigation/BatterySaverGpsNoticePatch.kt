package app.zaxor.patches.maps.navigation

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.CATEGORY_NAVIGATION
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch

/**
 * Battery-saver GPS accuracy diagnostic pill (Wave V, 100% non-root).
 */
@Suppress("unused")
val batterySaverGpsNoticePatch = bytecodePatch(
    name = "Battery-saver GPS accuracy diagnostic pill",
    description = "Surfaces a non-blocking diagnostic pill on MapsActivity whenever Android Battery Saver or critical low battery may throttle background GNSS accuracy, clearing automatically when OFF.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_NAVIGATION)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, app.zaxor.patches.maps.ui.customization.customizationScreenPatch)

    execute {
        markZaxorPatched("batterySaverGpsNoticePatched")
    }
}
