package me.toidicakhia.patches.t2s

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.shared.Constants.T2S_COMPATIBILITY
import me.toidicakhia.patches.util.addUserTrustAnchors
import me.toidicakhia.patches.util.removePermissions

private const val ANDROID_MANIFEST = "AndroidManifest.xml"
private const val NETWORK_SECURITY_CONFIG = "res/xml/network_security_config.xml"

private val AD_ID_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "android.permission.AD_SERVICES_CONFIG",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
)

private val LEGACY_STORAGE_PERMISSIONS = setOf(
    "android.permission.READ_EXTERNAL_STORAGE",
    "android.permission.WRITE_EXTERNAL_STORAGE",
)

@Suppress("unused")
val t2sRemoveAdIdPermissionsPatch = patch(
    name = "Remove ad ID permissions",
    description = "Removes advertising ID, ad-services and install-referrer permissions.",
    default = true,
) {
    compatibleWith(T2S_COMPATIBILITY)

    execute {
        document(ANDROID_MANIFEST).use { document ->
            document.removePermissions(AD_ID_PERMISSIONS)
        }
    }
}

@Suppress("unused")
val t2sRemoveLegacyStoragePermissionsPatch = patch(
    name = "Remove legacy storage permissions",
    description = "Removes READ_EXTERNAL_STORAGE and WRITE_EXTERNAL_STORAGE, which are not needed on Android 10+.",
    default = false,
) {
    compatibleWith(T2S_COMPATIBILITY)

    execute {
        document(ANDROID_MANIFEST).use { document ->
            document.removePermissions(LEGACY_STORAGE_PERMISSIONS)
        }
    }
}

@Suppress("unused")
val t2sTrustUserCertificatesPatch = patch(
    name = "Trust user certificates",
    description = "Trusts user-installed certificates for native and WebView traffic so HTTPS traffic can be inspected.",
    default = false,
) {
    compatibleWith(T2S_COMPATIBILITY)

    execute {
        document(NETWORK_SECURITY_CONFIG).use { config ->
            config.addUserTrustAnchors(createIfMissing = true)
        }
    }
}
