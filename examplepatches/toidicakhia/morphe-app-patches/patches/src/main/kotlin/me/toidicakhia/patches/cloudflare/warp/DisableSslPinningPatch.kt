package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY
import me.toidicakhia.patches.util.trustUserCertificatesConfig

private const val PATCH = "Disable SSL pinning"
private const val NETWORK_SECURITY_CONFIG_NAME = "network_security_config"

private val warpTrustUserCertificatesPatch = patch(
    description = "Trust user-added certificates",
) {
    execute {
        trustUserCertificatesConfig(NETWORK_SECURITY_CONFIG_NAME)
    }
}

@Suppress("unused")
val disableSslPinningPatch = patch(name = PATCH,
    description = "Bypasses OkHttp certificate pinning for TLS inspection.", default = false) {
    compatibleWith(WARP_COMPATIBILITY)
    dependsOn(warpAboutPatch)
    dependsOn(warpExtraPatch)
    dependsOn(warpTrustUserCertificatesPatch)
    extendWith("extensions/extension.mpe")

    execute {
        var patched = false
        for (fingerprint in listOf(WarpCertificatePinnerCheckFingerprint,
            WarpCertificatePinnerCheckOkHttpFingerprint)) {
            val method = fingerprint.methodOrNull ?: continue
            method.addVoidSwitchGate("disableSslPinning", "warp_extra_ssl_pinning_continue")
            patched = true
        }
        if (!patched) {
            throw PatchException("$PATCH: neither OkHttp CertificatePinner.check nor check\$okhttp matched")
        }
    }
}
