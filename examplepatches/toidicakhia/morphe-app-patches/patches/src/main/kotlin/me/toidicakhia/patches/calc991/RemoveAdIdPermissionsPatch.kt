package me.toidicakhia.patches.calc991

import app.morphe.patcher.patch.*
import me.toidicakhia.patches.shared.Constants.CALC991_APKS_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CALC991_COMPATIBILITY
import me.toidicakhia.patches.util.removePermissions

private const val PATCH_NAME = "Calc991 Remove ad ID permissions"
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

@Suppress("unused")
val calc991RemoveAdIdPermissionsPatch = patch(
    name = "Remove ad ID permissions",
    description = "Removes advertising ID, ad-services and Play install-referrer permissions.",
    default = true,
) {
    compatibleWith(CALC991_COMPATIBILITY, CALC991_APKS_COMPATIBILITY)
    dependsOn(pairIpBypassPatch)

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

private fun countAdIdPermissions(manifest: org.w3c.dom.Document): Int {
    val permissions = manifest.getElementsByTagName("uses-permission")
    var count = 0
    for (index in 0 until permissions.length) {
        val name = permissions.item(index).attributes?.getNamedItem("android:name")?.nodeValue
        if (name in AD_ID_PERMISSIONS) count++
    }
    return count
}
