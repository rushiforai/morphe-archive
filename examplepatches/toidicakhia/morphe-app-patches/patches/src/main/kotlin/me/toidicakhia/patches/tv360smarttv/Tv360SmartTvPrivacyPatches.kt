package me.toidicakhia.patches.tv360smarttv

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.shared.Constants.TV360_SMARTTV_COMPATIBILITY
import me.toidicakhia.patches.util.removePermissions
import me.toidicakhia.patches.util.trustUserCertificatesConfig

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

private val LEGACY_STORAGE_PERMISSIONS = setOf(
    "android.permission.READ_EXTERNAL_STORAGE",
    "android.permission.WRITE_EXTERNAL_STORAGE",
)

@Suppress("unused")
val tv360SmartTvRemoveAdIdPermissionsPatch = patch(
    name = "Remove ad ID permissions",
    description = "Removes advertising ID, ad-services and install-referrer permissions.",
    default = true,
) {
    compatibleWith(TV360_SMARTTV_COMPATIBILITY)

    execute {
        document(ANDROID_MANIFEST).use { document ->
            document.removePermissions(AD_ID_PERMISSIONS)
        }
    }
}

@Suppress("unused")
val tv360SmartTvRemoveLegacyStoragePermissionsPatch = patch(
    name = "Remove legacy storage permissions",
    description = "Removes the legacy READ/WRITE_EXTERNAL_STORAGE permissions. Some storage features may be affected on older Android versions.",
    default = false,
) {
    compatibleWith(TV360_SMARTTV_COMPATIBILITY)

    execute {
        document(ANDROID_MANIFEST).use { document ->
            document.removePermissions(LEGACY_STORAGE_PERMISSIONS)
        }
    }
}

@Suppress("unused")
val tv360SmartTvTrustUserCertificatesPatch = patch(
    name = "Trust user certificates",
    description = "Trusts user-installed certificates for app traffic (OkHttp and WebView) for TLS inspection.",
    default = false,
) {
    compatibleWith(TV360_SMARTTV_COMPATIBILITY)

    execute {
        trustUserCertificatesConfig("network_security_config", fallbackCleartext = true)
    }
}
