package app.morphe.patches.youtube.layout.buttons.navigation

import app.morphe.patcher.patch.patch
import app.morphe.patches.youtube.layout.buttons.overlay.liquidGlassPlayerPatch
import app.morphe.patches.youtube.layout.glassmenus.liquidGlassMenusPatch
import app.morphe.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.util.setExtensionIsPatchIncluded

/** The one patch of this bundle shown in Manager: navigation bar, menus, Shorts and player buttons. Selected by default. */
val liquidGlassNavigationPatch = patch(
    name = "Liquid Glass UI",
    description = "Draws the navigation bar, menus, Shorts buttons and video player buttons as Liquid Glass. The glass navigation bar and " +
        "Glass menus settings must be on. The look is changed in Morphe settings > Navigation > Liquid Glass. " +
        "Refraction needs Android 13+.",
    default = true
) {
    dependsOn(navigationBarPatch, liquidGlassMenusPatch, liquidGlassButtonsPatch, liquidGlassPlayerPatch)
    compatibleWith(COMPATIBILITY_YOUTUBE)
    execute {
        setExtensionIsPatchIncluded(
            "Lapp/morphe/extension/youtube/patches/YouTubeGlassNavigationBar;"
        )
    }
}
