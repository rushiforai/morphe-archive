package me.toidicakhia.patches.universalcopy

import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.shared.Constants.UNIVERSAL_COPY_APKM_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.UNIVERSAL_COPY_COMPATIBILITY
import me.toidicakhia.patches.util.removePermissions

private const val ANDROID_MANIFEST = "AndroidManifest.xml"
private const val INTERNET_PERMISSION = "android.permission.INTERNET"

@Suppress("unused")
val removeInternetPermissionPatch = resourcePatch(
    name = "Remove Internet permission",
    description = "Removes the INTERNET permission. Network features and ads will no longer work.",
    default = true
) {
    compatibleWith(UNIVERSAL_COPY_COMPATIBILITY, UNIVERSAL_COPY_APKM_COMPATIBILITY)
    dependsOn(bypassPairIpPatch)

    execute {
        document(ANDROID_MANIFEST).use { document ->
            document.removePermissions(setOf(INTERNET_PERMISSION))
        }
    }
}
