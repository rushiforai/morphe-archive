package app.morphe.patches.youtube.layout.buttons.navigation

import app.morphe.patcher.patch.patch
import app.morphe.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.util.setExtensionIsPatchIncluded

/** Default-selected, independently deselectable enhancement of the upstream Navigation bar patch. */
val liquidGlassNavigationPatch = patch(
    name = "Liquid Glass navigation",
    description = "Adds configurable v10.2 Liquid Glass lenses, presets, touch animation and battery-saver fallback. Enable the standard glass navigation bar and open Morphe settings > Navigation > Liquid Glass. Android 13+ for refraction.",
    default = true
) {
    dependsOn(navigationBarPatch)
    compatibleWith(COMPATIBILITY_YOUTUBE)
    execute {
        setExtensionIsPatchIncluded(
            "Lapp/morphe/extension/youtube/patches/YouTubeGlassNavigationBar;"
        )
    }
}
