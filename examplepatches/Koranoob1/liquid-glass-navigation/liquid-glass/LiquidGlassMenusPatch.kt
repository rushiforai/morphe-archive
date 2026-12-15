package app.morphe.patches.youtube.layout.glassmenus

import app.morphe.patcher.patch.patch
import app.morphe.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.util.setExtensionIsPatchIncluded

/** Default-selected, independently deselectable enhancement of the official Glass menus patch. */
val liquidGlassMenusPatch = patch(
    name = "Liquid Glass menus",
    description = "Adds V11.1 clearer convex glass, rounded corners and a directional rim to eligible Morphe glass menus. Requires the standard Glass menus setting. Android 13+ for refraction. Preserves original menu behavior and blur fallback.",
    default = true
) {
    dependsOn(glassMenusPatch)
    compatibleWith(COMPATIBILITY_YOUTUBE)
    execute {
        setExtensionIsPatchIncluded(
            "Lapp/morphe/extension/shared/patches/glassmenus/LiquidGlassMenuStyle;"
        )
    }
}
