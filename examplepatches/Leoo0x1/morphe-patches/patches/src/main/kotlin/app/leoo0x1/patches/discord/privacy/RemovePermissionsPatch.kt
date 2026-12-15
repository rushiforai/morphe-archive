package app.leoo0x1.patches.discord.privacy

import app.leoo0x1.patches.discord.shared.Constants.COMPATIBILITY_DISCORD
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/**
 * Permissions that only exist for tracking, attribution and features that do not need
 * an APK-level grant.
 *
 * Voice, video, attachments and push keep working; nothing on this list is used by them.
 */
private val REMOVED_PERMISSIONS = setOf(
    // Contact sync uploads hashed address book numbers to find accounts.
    "android.permission.READ_CONTACTS",
    // Sticky notification intents, unused by the current notification code.
    "android.permission.BROADCAST_STICKY",
    // Re-arms WorkManager and notification jobs after a reboot.
    "android.permission.RECEIVE_BOOT_COMPLETED",
    // Draw-over-other-apps grant for the in-call bubble.
    "android.permission.SYSTEM_ALERT_WINDOW",
    // Advertising ID and Privacy Sandbox attribution, only used by AppsFlyer.
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    // Play install referrer attribution.
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    // OEM cross-app data permissions: Samsung's app info and Huawei AppGallery data.
    "com.samsung.android.mapsagent.permission.READ_APP_INFO",
    "com.huawei.appmarket.service.commondata.permission.GET_COMMON_DATA",
)

/**
 * Discord requests 34 permissions. Nine of them grant tracking or cross-app access
 * without being needed for chat, media or push notifications.
 */
@Suppress("unused")
val removePermissionsPatch = patch(
    name = "Remove privacy-invasive permissions",
    description = "Removes the permissions Discord only needs for contact sync, " +
        "advertising ID, install attribution, the in-call overlay and OEM cross-app " +
        "data access. Reading contacts, the advertising ID and the install referrer " +
        "then fail closed."
) {
    compatibleWith(COMPATIBILITY_DISCORD)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("uses-permission")
                .filter { it.attribute("android:name") in REMOVED_PERMISSIONS }
                .toList()
                .forEach { it.remove() }
        }
    }
}
