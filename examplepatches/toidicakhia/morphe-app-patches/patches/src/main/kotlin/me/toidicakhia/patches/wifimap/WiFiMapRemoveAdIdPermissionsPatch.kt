package me.toidicakhia.patches.wifimap

import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.shared.Constants.WIFIMAP_COMPATIBILITY
import me.toidicakhia.patches.util.removePermissions

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

private val AD_ID_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE"
)

@Suppress("unused")
val wiFiMapRemoveAdIdPermissionsPatch = resourcePatch(
    name = "Remove ad ID permissions",
    description = "Removes advertising ID, ad-services and install-referrer permissions.",
    default = true
) {
    compatibleWith(WIFIMAP_COMPATIBILITY)

    execute {
        document(ANDROID_MANIFEST).use { document ->
            document.removePermissions(AD_ID_PERMISSIONS)
        }
    }
}
