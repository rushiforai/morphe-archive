package me.toidicakhia.patches.vtvgotv

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.shared.Constants.VTVGOTV_COMPATIBILITY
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

@Suppress("unused")
val vtvgotvRemoveAdIdPermissionsPatch = patch(
    name = "Remove ad ID permissions",
    description = "Removes advertising ID, ad-services and install-referrer permissions.",
    default = true,
) {
    compatibleWith(VTVGOTV_COMPATIBILITY)

    execute {
        document(ANDROID_MANIFEST).use { document ->
            document.removePermissions(AD_ID_PERMISSIONS)
        }
    }
}

@Suppress("unused")
val vtvgotvTrustUserCertificatesPatch = patch(
    name = "Trust user certificates",
    description = "Trusts user-installed certificates for native and WebView traffic so HTTPS traffic can be inspected.",
    default = false,
) {
    compatibleWith(VTVGOTV_COMPATIBILITY)

    execute {
        document(NETWORK_SECURITY_CONFIG).use { config ->
            config.addUserTrustAnchors(createIfMissing = false)
        }
    }
}
