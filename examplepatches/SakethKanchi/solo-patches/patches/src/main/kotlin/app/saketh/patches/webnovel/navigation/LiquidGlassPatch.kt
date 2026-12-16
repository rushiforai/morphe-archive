package app.saketh.patches.webnovel.navigation

import app.morphe.patcher.patch.patch
import app.saketh.patches.shared.Constants.COMPATIBILITY_WEBNOVEL
import app.saketh.patches.webnovel.controls.registerFeature

@Suppress("unused")
val liquidGlassBarPatch = patch(
    name = "Liquid glass bar",
    description = "Adds a translucent finish to the floating bottom bar, with live blur on Android 12 or newer.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WEBNOVEL)
    dependsOn(bottomBarStylePatch)

    execute {
        registerFeature("liquid_glass")
    }
}
