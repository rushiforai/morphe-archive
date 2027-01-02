package me.toidicakhia.patches.gnav.privacy

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY
import me.toidicakhia.patches.util.trustUserCertificatesConfig

/**
 * G Navigation ships no network security config, so user-installed CAs are
 * ignored on API 24+. Its OkHttp and HttpURLConnection traffic trust the
 * platform trust manager (no CertificatePinner is configured), so pointing
 * the manifest at a config that trusts user certificates is enough for TLS
 * inspection.
 */
@Suppress("unused")
val gnavTrustUserCertificatesPatch = patch(
    name = "Trust user certificates",
    description = "Trusts user-installed certificates for app traffic (OkHttp and HttpURLConnection) so HTTPS can be inspected.",
    default = false,
) {
    compatibleWith(GNAV_COMPATIBILITY)
    dependsOn(gnavBypassIntegrityPatch)

    execute {
        trustUserCertificatesConfig("network_security_config")
    }
}
