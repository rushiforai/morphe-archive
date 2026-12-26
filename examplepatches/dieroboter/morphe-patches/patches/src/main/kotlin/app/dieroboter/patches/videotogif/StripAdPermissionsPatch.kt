package app.dieroboter.patches.videotogif

import app.morphe.patcher.patch.resourcePatch
import app.dieroboter.patches.shared.Constants.COMPATIBILITY_VIDEO_TO_GIF
import org.w3c.dom.Element
import org.w3c.dom.Node

private val AD_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "BIND_GET_INSTALL_REFERRER_SERVICE",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "com.android.vending.CHECK_LICENSE"
)

/**
 * Candidate 4: strip the ad identifier permissions from the manifest.
 *
 * Removes AD_ID, the three Ad Services permissions, both install-referrer
 * permissions and the Play license-check permission. With "Unlock premium"
 * on, ads never render; this removes the tracking identifiers' permission
 * surface itself. No dependency is declared: unlike the AdMob app ID in the
 * WiFi FTP patch, nothing here makes an SDK throw when the permission is
 * absent — the ad SDKs simply get no identifier, and the install referrer
 * and license checks simply have no permission to bind with.
 */
@Suppress("unused")
val stripAdPermissionsPatch = resourcePatch(
    name = "Strip ad tracking permissions",
    description = "Removes the ad identifier and tracking permissions (AD_ID, the Ad " +
        "Services permissions, the install referrer permissions and the Play license " +
        "check permission) from the manifest.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VIDEO_TO_GIF)

    execute {
        document("AndroidManifest.xml").use { document ->
            // Scan both declaration forms: a tracking permission declared
            // as uses-permission-sdk-23 is still granted on modern
            // Android and must not survive the strip. Presence of the
            // sdk-23 form is not asserted; the removed name set is.
            val deadPermissions = mutableListOf<Node>()
            for (tag in listOf("uses-permission", "uses-permission-sdk-23")) {
                val permissions = document.getElementsByTagName(tag)
                for (i in 0 until permissions.length) {
                    val element = permissions.item(i) as Element
                    if (element.getAttribute("android:name") in AD_PERMISSIONS) {
                        deadPermissions += element
                    }
                }
            }
            val removedNames = deadPermissions
                .map { (it as Element).getAttribute("android:name") }
                .toSet()
            if (removedNames != AD_PERMISSIONS) {
                throw app.morphe.patcher.patch.PatchException(
                    "GIF Maker manifest anchor failed: expected permissions " +
                        "$AD_PERMISSIONS, found $removedNames."
                )
            }
            deadPermissions.forEach { it.parentNode?.removeChild(it) }
        }
    }
}
