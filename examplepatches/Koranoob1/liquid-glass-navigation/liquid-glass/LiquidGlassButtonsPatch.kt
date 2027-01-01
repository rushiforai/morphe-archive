package app.morphe.patches.youtube.layout.buttons.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.youtube.layout.shortsactionbuttons.shortsActionButtonsLayoutPatch
import app.morphe.patches.youtube.layout.shortsicons.shortsIconStylePatch
import app.morphe.patches.youtube.misc.litho.rendernext.renderNextHookPatch
import app.morphe.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.shared.YouTubeActivityOnCreateFingerprint
import app.morphe.util.setExtensionIsPatchIncluded

private const val BUTTONS_EXTENSION = "Lapp/morphe/extension/youtube/patches/LiquidGlassButtons;"
private const val PRESS_EXTENSION = "Lapp/morphe/extension/youtube/patches/LiquidGlassShortsPress;"

/** Not shown in Manager: part of the "Liquid Glass UI" patch. */
val liquidGlassButtonsPatch = patch(
    description = "Adds circular glass surfaces to Shorts action and Shorts top bar buttons. Preserves original actions."
) {
    dependsOn(
        navigationBarPatch, shortsActionButtonsLayoutPatch, shortsIconStylePatch,
        // Where RenderNext views draw their icons (V12.30). Official 2.7 does not include it with the Shorts buttons.
        renderNextHookPatch,
    )
    compatibleWith(COMPATIBILITY_YOUTUBE)
    execute {
        setExtensionIsPatchIncluded(BUTTONS_EXTENSION)

        // Before a Short is opened, see onActivityCreated().
        YouTubeActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $PRESS_EXTENSION->onActivityCreated(Landroid/app/Activity;)V"
        )
    }
}
