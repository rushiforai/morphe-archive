package app.zaxor.patches.maps.ui

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.addInstructionsAtLabel

private const val DISPLAY_CONTROL = "Lapp/zaxor/extension/maps/MapsDisplayControl;"

/**
 * Screen Orientation Lock (Portrait / Landscape / Reverse Landscape / Full Sensor) and
 * Immersive Fullscreen Mode on MapsActivity — ideal for car dashboards and handlebar mounts.
 */
@Suppress("unused")
val orientationAndImmersivePatch = bytecodePatch(
    name = "Orientation lock & immersive mode",
    description = "Adds live screen orientation lock (Portrait, Landscape, Reverse Landscape, Full Sensor) " +
        "and edge-to-edge immersive fullscreen mode on MapsActivity (off by default).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch)

    execute {
        val onResume = findMapsActivityMethod("onResume")
        onResume.addInstructionsAtLabel(0, "invoke-static/range { p0 .. p0 }, $DISPLAY_CONTROL->onResume(Landroid/app/Activity;)V")

        val onFocus = findMapsActivityMethod("onWindowFocusChanged", listOf("Z"))
        onFocus.addInstructionsAtLabel(
            0,
            "invoke-static/range { p0 .. p1 }, $DISPLAY_CONTROL->onWindowFocusChanged(Landroid/app/Activity;Z)V",
        )

        markZaxorPatched("displayControlPatched")
    }
}
