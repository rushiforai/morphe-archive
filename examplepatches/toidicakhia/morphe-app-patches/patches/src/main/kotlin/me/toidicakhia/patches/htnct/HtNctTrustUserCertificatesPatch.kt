package me.toidicakhia.patches.htnct

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.shared.Constants.HTNCT_COMPATIBILITY
import me.toidicakhia.patches.util.trustUserCertificatesConfig

/**
 * NCT already ships `res/xml/network_security_config.xml`, but its base-config
 * only trusts system CAs (user CAs appear only under debug-overrides). Adding
 * user anchors with overridePins to the existing config lets OkHttp and
 * WebView accept a debugging proxy; the app configures no certificate pinning.
 */
@Suppress("unused")
val htNctTrustUserCertificatesPatch = patch(
    name = "Trust user certificates",
    description = "Trusts user-installed certificates for app traffic (OkHttp and WebView) so HTTPS traffic can be inspected.",
    default = false,
) {
    compatibleWith(HTNCT_COMPATIBILITY)

    execute {
        trustUserCertificatesConfig("network_security_config", fallbackCleartext = true)
    }
}
