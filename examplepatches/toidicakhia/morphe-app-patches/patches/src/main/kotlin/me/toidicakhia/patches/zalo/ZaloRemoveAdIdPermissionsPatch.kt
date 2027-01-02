package me.toidicakhia.patches.zalo

import app.morphe.patcher.patch.*
import me.toidicakhia.patches.shared.Constants.ZALO_APKS_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.ZALO_COMPATIBILITY
import me.toidicakhia.patches.util.removePermissions
import org.w3c.dom.Document

private const val PATCH_NAME = "Zalo Remove ad ID permissions"
private const val ANDROID_MANIFEST = "AndroidManifest.xml"

private val AD_ID_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "android.permission.AD_SERVICES_CONFIG",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
)

private fun countAdIdPermissions(manifest: Document): Int {
    val permissions = manifest.getElementsByTagName("uses-permission")
    var count = 0
    for (index in 0 until permissions.length) {
        val name = permissions.item(index).attributes?.getNamedItem("android:name")?.nodeValue
        if (name in AD_ID_PERMISSIONS) count++
    }
    return count
}

@Suppress("unused")
val zaloRemoveAdIdPermissionsPatch = patch(
    name = "Remove ad ID permissions",
    description = "Removes advertising ID, ad-services and Play install-referrer permissions.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY, ZALO_APKS_COMPATIBILITY)

    execute {
        var removed = 0
        document(ANDROID_MANIFEST).use { manifest ->
            val before = countAdIdPermissions(manifest)
            manifest.removePermissions(AD_ID_PERMISSIONS)
            removed = before - countAdIdPermissions(manifest)
        }
        if (removed == 0) {
            throw PatchException("$PATCH_NAME: no ad ID permissions found in AndroidManifest.xml")
        }
    }
}
