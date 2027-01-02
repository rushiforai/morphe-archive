package me.toidicakhia.patches.quickedit

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.shared.Constants.QUICKEDIT_COMPATIBILITY
import me.toidicakhia.patches.util.trustUserCertificatesConfig

/**
 * QuickEdit already ships `res/xml/network_security_config.xml` whose
 * base-config trusts only system CAs (user CAs appear only under
 * debug-overrides). Adding user anchors with overridePins lets its OkHttp
 * traffic accept a debugging proxy; the app configures no certificate pinning.
 */
@Suppress("unused")
val quickEditTrustUserCertificatesPatch = patch(
    name = "Trust user certificates",
    description = "Trusts user-installed certificates for app traffic (OkHttp and WebView) so HTTPS can be inspected.",
    default = false,
) {
    compatibleWith(QUICKEDIT_COMPATIBILITY)

    execute {
        trustUserCertificatesConfig("network_security_config")
    }
}
