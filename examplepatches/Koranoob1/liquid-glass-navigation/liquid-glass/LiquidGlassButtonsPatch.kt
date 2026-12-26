package app.morphe.patches.youtube.layout.buttons.navigation

import app.morphe.patcher.patch.patch
import app.morphe.patches.youtube.layout.shortsactionbuttons.shortsActionButtonsLayoutPatch
import app.morphe.patches.youtube.layout.shortsicons.shortsIconStylePatch
import app.morphe.patches.youtube.misc.litho.rendernext.renderNextHookPatch
import app.morphe.patches.youtube.misc.toolbar.hookToolBar
import app.morphe.patches.youtube.misc.toolbar.toolBarHookPatch
import app.morphe.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.util.setExtensionIsPatchIncluded

private const val BUTTONS_EXTENSION = "Lapp/morphe/extension/youtube/patches/LiquidGlassButtons;"

/** Not shown in Manager: part of the "Liquid Glass UI" patch. */
val liquidGlassButtonsPatch = patch(
    description = "Adds circular glass surfaces to Shorts action and Shorts top bar buttons. Preserves original actions."
) {
    dependsOn(
        navigationBarPatch, toolBarHookPatch, shortsActionButtonsLayoutPatch, shortsIconStylePatch,
        // Where RenderNext views draw their icons (V12.30). Official 2.7 does not include it with the Shorts buttons.
        renderNextHookPatch,
    )
    compatibleWith(COMPATIBILITY_YOUTUBE)
    execute {
        setExtensionIsPatchIncluded(BUTTONS_EXTENSION)
        hookToolBar("$BUTTONS_EXTENSION->onToolbarButton")
    }
}
