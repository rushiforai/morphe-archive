package app.leoo0x1.patches.pixelcamera.hardening

import app.leoo0x1.patches.pixelcamera.shared.Constants.COMPATIBILITY_PIXEL_CAMERA
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/**
 * Pixel Camera ships `android:allowBackup="true"` with a custom `CameraBackupAgent` that
 * adds the default SharedPreferences and serialises a proto. The backup rules only
 * exclude external storage and two datadownload paths, so preferences and databases were
 * eligible for cloud backup and device transfer.
 */
@Suppress("unused")
val disableBackupPatch = patch(
    name = "Disable app backup",
    description = "Turns off Android backup and removes Pixel Camera's custom backup agent, " +
        "so its settings, databases and serialised camera data can no longer be uploaded " +
        "through cloud backup or copied during device transfer."
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("The APK has no application element.")

            application.setAttribute("android:allowBackup", "false")
            if (application.hasAttribute("android:backupAgent")) {
                application.removeAttribute("android:backupAgent")
            }
        }
    }
}
