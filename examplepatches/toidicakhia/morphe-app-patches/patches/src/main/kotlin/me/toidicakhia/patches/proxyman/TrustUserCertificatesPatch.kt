package me.toidicakhia.patches.proxyman

import app.morphe.patcher.patch.*
import me.toidicakhia.patches.shared.Constants.PROXYMAN_COMPATIBILITY
import me.toidicakhia.patches.util.trustUserCertificatesConfig

@Suppress("unused")
val proxymanTrustUserCertificatesPatch = patch(
    name = "Trust user certificates",
    description = "Trusts user-installed certificates for Proxyman's own and SDK traffic so HTTPS can be inspected.",
    default = false,
) {
    compatibleWith(PROXYMAN_COMPATIBILITY)
    dependsOn(proxymanBypassPairIpPatch)

    execute {
        trustUserCertificatesConfig("network_security_config", fallbackCleartext = true)
    }
}
