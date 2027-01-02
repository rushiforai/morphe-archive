package me.toidicakhia.patches.netmonster

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.shared.Constants.NETMONSTER_COMPATIBILITY
import me.toidicakhia.patches.util.trustUserCertificatesConfig

/**
 * NetMonster ships no network security config, so user-installed CAs are
 * ignored on API 24+. Its OkHttp traffic has no CertificatePinner configured
 * and its hostname verifier is the standard OkHostnameVerifier, so trusting
 * user certificates in a new config is enough for TLS inspection.
 */
@Suppress("unused")
val netMonsterTrustUserCertificatesPatch = patch(
    name = "Trust user certificates",
    description = "Trusts user-installed certificates for app traffic (OkHttp and map SDK) so HTTPS can be inspected.",
    default = false,
) {
    compatibleWith(NETMONSTER_COMPATIBILITY)

    // The repacked app only starts with the PairIP license check bypassed.
    dependsOn(netMonsterBypassPairIpPatch)

    execute {
        trustUserCertificatesConfig("network_security_config")
    }
}
