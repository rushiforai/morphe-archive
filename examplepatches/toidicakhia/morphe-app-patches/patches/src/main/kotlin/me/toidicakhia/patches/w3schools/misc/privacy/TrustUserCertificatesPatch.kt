// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/privacy/TrustUserCertificatesPatch.kt
package me.toidicakhia.patches.w3schools.misc.privacy

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.util.trustUserCertificatesConfig
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_PRIVACY
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS

/**
 * W3Schools ships no network security config; its Capacitor WebView and
 * OkHttp traffic trust the platform trust manager (no CertificatePinner is
 * configured). Creating a config that trusts user certificates and pointing
 * the manifest at it (keeping the stock cleartext setting) lets a debugging
 * proxy inspect HTTPS.
 */
@Suppress("unused")
val w3SchoolsTrustUserCertificatesPatch = patch(
    name = "Trust user certificates",
    description = "Trusts user-installed certificates for WebView and OkHttp traffic so HTTPS can be inspected.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_PRIVACY)
    dependsOn(pairipLicenseBypassPatch)

    execute {
        trustUserCertificatesConfig("network_security_config")
    }
}
