package app.southstar21.patches.pinterest.layout.bar

import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.pinterest.misc.extension.pinterestSharedExtensionPatch
import app.southstar21.patches.pinterest.shared.Constants.COMPATIBILITY_PINTEREST

@Suppress("unused")
val pinterestLiquidGlassNavBarPatch = bytecodePatch(
    name = "Liquid Glass navigation bar",
    description = "Turns the bottom tab bar into a floating bar in one of three styles: Liquid Glass, " +
        "Solid or Material 3 Expressive. Hold Home, or open southstar21 Patches in Pinterest's settings, " +
        "to change it.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PINTEREST)
    dependsOn(pinterestSharedExtensionPatch)
}
