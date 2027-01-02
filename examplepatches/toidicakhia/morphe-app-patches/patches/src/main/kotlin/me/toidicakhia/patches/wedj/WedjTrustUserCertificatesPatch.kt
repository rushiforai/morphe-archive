package me.toidicakhia.patches.wedj

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.shared.Constants.WEDJ_COMPATIBILITY
import me.toidicakhia.patches.util.trustUserCertificatesConfig

/**
 * WeDJ ships no network security config, so user-installed CAs are ignored on
 * API 24+. Its traffic uses HttpURLConnection and WebView with no certificate
 * pinning, so trusting user certificates in a new config covers it for TLS
 * inspection.
 */
@Suppress("unused")
val wedjTrustUserCertificatesPatch = patch(
    name = "Trust user certificates",
    description = "Trusts user-installed certificates for app traffic (HttpURLConnection and WebView) so HTTPS can be inspected.",
    default = false,
) {
    compatibleWith(WEDJ_COMPATIBILITY)

    execute {
        trustUserCertificatesConfig("network_security_config")
    }
}
