package app.morphe.patches.youtube.layout.buttons.navigation

import app.morphe.patcher.patch.patch
import app.morphe.patches.youtube.layout.shortsactionbuttons.shortsActionButtonsLayoutPatch
import app.morphe.patches.youtube.layout.shortsicons.shortsIconStylePatch
import app.morphe.patches.youtube.misc.toolbar.hookToolBar
import app.morphe.patches.youtube.misc.toolbar.toolBarHookPatch
import app.morphe.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.util.setExtensionIsPatchIncluded

private const val BUTTONS_EXTENSION = "Lapp/morphe/extension/youtube/patches/LiquidGlassButtons;"

val liquidGlassButtonsPatch = patch(
    name = "Liquid Glass buttons",
    description = "Adds circular translucent glass surfaces and directional rims to supported toolbar and Shorts action buttons. Preserves original actions. No video capture or refraction in this initial button style.",
    default = true
) {
    dependsOn(navigationBarPatch, toolBarHookPatch, shortsActionButtonsLayoutPatch, shortsIconStylePatch)
    compatibleWith(COMPATIBILITY_YOUTUBE)
    execute {
        setExtensionIsPatchIncluded(BUTTONS_EXTENSION)
        hookToolBar("$BUTTONS_EXTENSION->onToolbarButton")
    }
}
