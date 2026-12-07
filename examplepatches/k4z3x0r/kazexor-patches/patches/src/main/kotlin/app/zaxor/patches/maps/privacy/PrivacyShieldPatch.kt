package app.zaxor.patches.maps.privacy

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.addInstructionsAtLabel
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.findMapsActivityMethod
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch

private const val PRIVACY_SHIELD = "Lapp/zaxor/extension/maps/MapsPrivacyShield;"

/**
 * Recents & Screenshot Privacy Shield for Google Maps.
 * Offers Off, Hide in Recents only (API 33+ setRecentsScreenshotEnabled(false) without breaking
 * screenshots), or Full Shield (FLAG_SECURE). Starts OFF by default in Customization.
 */
@Suppress("unused")
val privacyShieldPatch = bytecodePatch(
    name = "Recents & screenshot privacy shield",
    description = "Adds live privacy shield modes to blank Maps' thumbnail in Android Recent Apps " +
        "(keeping screenshots working on Android 13+) or enable full FLAG_SECURE screenshot blocking (off by default).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch)

    execute {
        val onResume = findMapsActivityMethod("onResume")
        onResume.addInstructionsAtLabel(0, "invoke-static/range { p0 .. p0 }, $PRIVACY_SHIELD->onResume(Landroid/app/Activity;)V")

        val onPause = findMapsActivityMethod("onPause")
        onPause.addInstructionsAtLabel(0, "invoke-static/range { p0 .. p0 }, $PRIVACY_SHIELD->onPause(Landroid/app/Activity;)V")

        markZaxorPatched("privacyShieldPatched")
    }
}
