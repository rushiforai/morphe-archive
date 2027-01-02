package me.toidicakhia.patches.chessdna

import app.morphe.patcher.patch.*
import me.toidicakhia.patches.shared.Constants.CHESSDNA_APKS_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CHESSDNA_COMPATIBILITY
import me.toidicakhia.patches.util.removePermissions
import me.toidicakhia.patches.util.trustUserCertificatesConfig
import org.w3c.dom.Document

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

internal val CHESSDNA_AD_ID_PERMISSIONS = setOf(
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
        if (name in CHESSDNA_AD_ID_PERMISSIONS) count++
    }
    return count
}

/**
 * Chess DNA ships no network security config and has no CertificatePinner in
 * its Java code. Its web app and native SDK traffic use the platform trust
 * manager, so a config that trusts user certificates lets a debugging proxy
 * inspect the WebView and Java HTTPS traffic. Dart's own BoringSSL trust store
 * (used by the Flutter engine) still reads the system CA store only.
 */
@Suppress("unused")
val chessDnaTrustUserCertificatesPatch = patch(
    name = "Trust user certificates",
    description = "Trusts user-installed certificates for WebView and Java HTTPS traffic so HTTPS can be inspected.",
    default = false,
) {
    compatibleWith(CHESSDNA_COMPATIBILITY, CHESSDNA_APKS_COMPATIBILITY)
    dependsOn(chessDnaBypassPairIpPatch)

    execute {
        trustUserCertificatesConfig("network_security_config")
    }
}

/**
 * Removes the advertising ID, Ad Services and Play Install Referrer
 * permissions declared by the Firebase Analytics/measurement dependencies.
 * The app's own attribution code treats a failed Install Referrer lookup as
 * an empty UTM value.
 */
@Suppress("unused")
val chessDnaRemoveAdIdPermissionsPatch = patch(
    name = "Remove ad ID permissions",
    description = "Removes advertising ID, ad-services and Play install-referrer permissions.",
    default = true,
) {
    compatibleWith(CHESSDNA_COMPATIBILITY, CHESSDNA_APKS_COMPATIBILITY)
    dependsOn(chessDnaBypassPairIpPatch)

    execute {
        var removed = 0
        document(ANDROID_MANIFEST).use { manifest ->
            val before = countAdIdPermissions(manifest)
            manifest.removePermissions(CHESSDNA_AD_ID_PERMISSIONS)
            removed = before - countAdIdPermissions(manifest)
        }
        if (removed == 0) {
            throw PatchException("Chess DNA Remove ad ID permissions: no ad ID permissions found in AndroidManifest.xml")
        }
    }
}
