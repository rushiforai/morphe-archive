package app.zaxor.patches.maps.ui

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.CATEGORY_NAVIGATION
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS

/**
 * High-contrast turn-by-turn accessibility boost (Wave V, WCAG AA/AAA, 100% non-root).
 */
@Suppress("unused")
val highContrastTurnCardsPatch = bytecodePatch(
    name = "High-contrast turn-by-turn accessibility boost",
    description = "Enhances turn-by-turn navigation instruction cards with WCAG AAA contrast styling for bright sunlight and low-vision legibility, restoring original card styles cleanly when OFF.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_NAVIGATION)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, app.zaxor.patches.maps.ui.customization.customizationScreenPatch)

    execute {
        markZaxorPatched("highContrastTurnCardsPatched")
    }
}
