package app.leoo0x1.patches.pixelcamera.privacy

import app.leoo0x1.patches.pixelcamera.shared.Constants.COMPATIBILITY_PIXEL_CAMERA
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/**
 * Permissions Pixel Camera requests for geotagging, Wi-Fi QR joining, Wear casting,
 * legacy libraries or system-only declarations that are not needed for taking photos or
 * videos.
 *
 * `CAMERA`, `RECORD_AUDIO`, `READ_MEDIA_IMAGES` and `READ_MEDIA_VIDEO` are deliberately
 * kept: the app's own permission gate (`Liip.b`) requires all four and otherwise shows a
 * permissions error instead of opening the camera.
 */
private val REMOVED_PERMISSIONS = setOf(
    // Geotagging and Wi-Fi QR/Wear scanning.
    "android.permission.ACCESS_FINE_LOCATION",
    "android.permission.ACCESS_COARSE_LOCATION",
    "android.permission.NEARBY_WIFI_DEVICES",
    "android.permission.ACCESS_LOCAL_NETWORK",
    "android.permission.MANAGE_WIFI_NETWORK_SELECTION",
    // Unused library and legacy declarations.
    "android.permission.READ_SYNC_SETTINGS",
    "android.permission.WRITE_SYNC_SETTINGS",
    "android.permission.USE_CREDENTIALS",
    "android.permission.ACCESS_NOTIFICATION_POLICY",
    "android.permission.WRITE_SETTINGS",
    "android.permission.NFC",
    // Primes storage metric collection.
    "android.permission.GET_PACKAGE_SIZE",
    // Boot-time work: Sideline HAL updater and KeepAlive prewarm.
    "android.permission.RECEIVE_BOOT_COMPLETED",
    "android.permission.INSTALL_PACKAGE_UPDATES",
    // System-only / sidelined HAL update declarations with no app use.
    "android.permission.INTERACT_ACROSS_USERS",
    "android.permission.ACCESS_BLOBS_ACROSS_USERS",
    "android.permission.ALLOCATE_AGGRESSIVE",
    // Camera Coach (AICore binding) and C2PA timestamp authority.
    "com.google.android.apps.aicore.service.BIND_SERVICE",
    "com.google.android.apps.tsa.permission.GET_TIMESTAMP",
)

/**
 * Drops the permissions that only enable optional or unused integrations, leaving the
 * camera, microphone and media permissions required by the app's own gate untouched.
 */
@Suppress("unused")
val removePermissionsPatch = patch(
    name = "Remove privacy-invasive permissions",
    description = "Removes 19 permissions Pixel Camera only needs for geotagging, nearby " +
        "Wi-Fi/local network features, Wear casting, the Sideline HAL updater, Primes " +
        "storage metrics, Camera Coach (AICore) and C2PA timestamps. Camera, microphone " +
        "and media permissions stay so the app still opens and captures normally."
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("uses-permission")
                .filter { it.attribute("android:name") in REMOVED_PERMISSIONS }
                .toList()
                .forEach { it.remove() }
        }
    }
}
