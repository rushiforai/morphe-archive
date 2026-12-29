package app.yair.patches.runcam.permissions

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.yair.patches.runcam.shared.Constants.COMPATIBILITY_RUNCAM

/**
 * Permissions the app declares but never uses:
 * - CAMERA: no code in the app asks for it or opens the phone's camera.
 * - WRITE_SETTINGS: only used by a Wi-Fi hotspot helper library the app never calls.
 */
private val UNUSED_PERMISSIONS = setOf(
    "android.permission.CAMERA",
    "android.permission.WRITE_SETTINGS",
)

@Suppress("unused")
val removeUnusedPermissionsPatch = patch(
    name = "Remove unused permissions",
    description = "Removes the camera and \"modify system settings\" permissions, which the app declares but never uses.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RUNCAM)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("uses-permission")
                .filter { it.attribute("android:name") in UNUSED_PERMISSIONS }
                .toList()
                .forEach { it.remove() }
        }
    }
}
