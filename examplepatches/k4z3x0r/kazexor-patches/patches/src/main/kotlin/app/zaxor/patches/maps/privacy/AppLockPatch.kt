package app.zaxor.patches.maps.privacy

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.addInstructionsAtLabel
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.findMapsActivityMethod
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import org.w3c.dom.Element

private const val APP_LOCK = "Lapp/zaxor/extension/maps/MapsAppLock;"
private const val USE_BIOMETRIC = "android.permission.USE_BIOMETRIC"

private val appLockManifestPatch = resourcePatch(
    description = "Declares standard non-privileged android.permission.USE_BIOMETRIC for Maps App Lock.",
) {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val uses = manifest.getElementsByTagName("uses-permission")
            val exists = (0 until uses.length).any {
                (uses.item(it) as Element).getAttribute("android:name") == USE_BIOMETRIC
            }
            if (!exists) {
                val perm = manifest.createElement("uses-permission")
                perm.setAttribute("android:name", USE_BIOMETRIC)
                root.insertBefore(perm, root.firstChild)
            }
        }
    }
}

/**
 * Biometric / Device-Credential App Lock for Google Maps.
 * Protects Home/Work addresses, Offline Saved Places, Local Timeline, and history behind
 * system PIN/pattern/biometric lock with configurable re-lock timeout. Starts OFF in Customization.
 */
@Suppress("unused")
val appLockPatch = bytecodePatch(
    name = "Biometric & PIN app lock",
    description = "Adds an optional biometric / device-PIN lock with configurable re-lock timeout to protect " +
        "saved places, Home/Work addresses, and timeline. Safely bypassed if no device screen lock is set (off by default).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, appLockManifestPatch)

    execute {
        val onResume = findMapsActivityMethod("onResume")
        onResume.addInstructionsAtLabel(0, "invoke-static/range { p0 .. p0 }, $APP_LOCK->onResume(Landroid/app/Activity;)V")

        val onStop = findMapsActivityMethod("onStop")
        onStop.addInstructionsAtLabel(0, "invoke-static/range { p0 .. p0 }, $APP_LOCK->onStop(Landroid/app/Activity;)V")

        val onActivityResult = findMapsActivityMethod("onActivityResult", listOf("I", "I", "Landroid/content/Intent;"))
        onActivityResult.addInstructionsAtLabel(
            0,
            "invoke-static/range { p0 .. p2 }, $APP_LOCK->onActivityResult(Landroid/app/Activity;II)V",
        )

        markZaxorPatched("appLockPatched")
    }
}
