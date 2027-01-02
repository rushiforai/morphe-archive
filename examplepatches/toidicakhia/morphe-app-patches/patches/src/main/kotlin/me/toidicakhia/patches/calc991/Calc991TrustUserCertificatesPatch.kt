package me.toidicakhia.patches.calc991

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.shared.Constants.CALC991_APKS_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CALC991_COMPATIBILITY
import me.toidicakhia.patches.util.trustUserCertificatesConfig

/**
 * Calc991 ships no network security config, so user-installed CAs are ignored
 * on API 24+. The app bundles OkHttp and the AppLovin shadow OkHttp but never
 * configures a CertificatePinner, and its hostname verifier is the standard
 * OkHostnameVerifier, so trusting user certificates in a new config covers
 * app and ad traffic for TLS inspection.
 */
@Suppress("unused")
val calc991TrustUserCertificatesPatch = patch(
    name = "Trust user certificates",
    description = "Trusts user-installed certificates for app traffic (OkHttp and WebView) so HTTPS can be inspected.",
    default = false,
) {
    compatibleWith(CALC991_COMPATIBILITY, CALC991_APKS_COMPATIBILITY)
    dependsOn(pairIpBypassPatch)

    execute {
        trustUserCertificatesConfig("network_security_config")
    }
}
