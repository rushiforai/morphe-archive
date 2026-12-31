package me.toidicakhia.patches.tv360

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.shared.Constants.TV360_COMPATIBILITY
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

private val UNNECESSARY_PERMISSIONS = setOf(
    "android.permission.READ_PHONE_STATE",
    "android.permission.READ_EXTERNAL_STORAGE",
    "android.permission.WRITE_EXTERNAL_STORAGE",
)

@Suppress("unused")
val tv360RemoveAdIdPermissionsPatch = patch(
    name = "Remove ad ID permissions",
    description = "Removes advertising ID, ad-services and install-referrer permissions.",
    default = true,
) {
    compatibleWith(TV360_COMPATIBILITY)
    dependsOn(tv360PairIpBypassPatch)

    execute {
        document(ANDROID_MANIFEST).use { document ->
            document.removePermissions(AD_ID_PERMISSIONS)
        }
    }
}

@Suppress("unused")
val tv360RemoveUnnecessaryPermissionsPatch = patch(
    name = "Remove phone-state and legacy storage permissions",
    description = "Removes READ_PHONE_STATE and the legacy external-storage permissions. Some carrier or storage features may be affected on older Android versions.",
    default = false,
) {
    compatibleWith(TV360_COMPATIBILITY)
    dependsOn(tv360PairIpBypassPatch)

    execute {
        document(ANDROID_MANIFEST).use { document ->
            document.removePermissions(UNNECESSARY_PERMISSIONS)
        }
    }
}

@Suppress("unused")
val tv360TrustUserCertificatesPatch = patch(
    name = "Trust user certificates",
    description = "Trusts user-installed certificates for app traffic (OkHttp and WebView) for TLS inspection.",
    default = false,
) {
    compatibleWith(TV360_COMPATIBILITY)
    dependsOn(tv360PairIpBypassPatch)

    execute {
        trustUserCertificatesConfig("network_security_config", fallbackCleartext = true)
    }
}
