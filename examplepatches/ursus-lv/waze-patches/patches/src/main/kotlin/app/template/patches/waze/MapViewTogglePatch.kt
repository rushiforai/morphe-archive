package app.template.patches.waze

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

@Suppress("unused")
val mapViewTogglePatch = patch(
    name = "2D/3D map button",
    description = "Adds a switch for the map view under the compass. A tap goes on to the next one: " +
        "3D, Auto or 2D.",
    default = true
) {
    category("Map controls")

    compatibleWith(COMPATIBILITY_WAZE)

    dependsOn(mapControlsPatch)

    execute {
        HasMapViewFingerprint.method.addInstructions(0, RETURN_TRUE)
    }
}
