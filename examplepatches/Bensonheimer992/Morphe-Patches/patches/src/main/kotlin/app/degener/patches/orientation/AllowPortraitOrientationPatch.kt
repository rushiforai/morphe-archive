package app.degener.patches.orientation

import app.degener.patches.shared.Constants.COMPATIBILITY_360_ONLINE
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private val LANDSCAPE_ORIENTATIONS = setOf("landscape", "sensorLandscape", "reverseLandscape", "userLandscape")

@Suppress("unused")
val allowPortraitOrientationPatch = patch(
    name = "Allow portrait orientation",
    description = "Removes the landscape lock of the app, so it rotates with the device and can be used in portrait.",
) {
    compatibleWith(COMPATIBILITY_360_ONLINE)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val locked = manifest.elements("activity")
                .filter { it.attribute("android:screenOrientation") in LANDSCAPE_ORIENTATIONS }
                .toList()
            if (locked.isEmpty()) throw PatchException("No activity is locked to landscape")

            // fullUser follows the sensor in all four orientations but respects the system rotation lock.
            locked.forEach { it.setAttribute("android:screenOrientation", "fullUser") }
        }
    }
}
