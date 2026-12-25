package app.morphe.patches.youtube.layout.glassmenus

import app.morphe.patcher.patch.patch
import app.morphe.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.util.setExtensionIsPatchIncluded

/** Enhancement of the official Glass menus patch. Not shown in Manager: part of the "Liquid Glass UI" patch. */
val liquidGlassMenusPatch = patch(
    description = "Adds clearer convex glass with rounded corners and a directional rim to the Morphe glass menus."
) {
    dependsOn(glassMenusPatch)
    compatibleWith(COMPATIBILITY_YOUTUBE)
    execute {
        setExtensionIsPatchIncluded(
            "Lapp/morphe/extension/shared/patches/glassmenus/LiquidGlassMenuStyle;"
        )
    }
}
