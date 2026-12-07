package app.zaxor.patches.maps.misc

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.addInstructionsAtLabel
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.findMapsActivityMethod
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch

private const val KEEP_AWAKE = "Lapp/zaxor/extension/maps/MapsKeepAwake;"

/**
 * Original Zaxor Feature: Keep Screen Awake toggle on MapsActivity using Android's standard
 * WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON (100% non-root, off by default in Customization).
 */
@Suppress("unused")
val keepScreenAwakePatch = bytecodePatch(
    name = "Keep screen awake",
    description = "Adds a live Customization toggle to keep the screen awake while viewing Google Maps " +
        "(even outside active turn-by-turn navigation). Uses standard FLAG_KEEP_SCREEN_ON (off by default).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch)

    execute {
        val onResume = findMapsActivityMethod("onResume")
        onResume.addInstructionsAtLabel(0, "invoke-static/range { p0 .. p0 }, $KEEP_AWAKE->apply(Landroid/app/Activity;)V")
        markZaxorPatched("keepAwakePatched")
    }
}
