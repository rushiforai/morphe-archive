package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY
import me.toidicakhia.patches.util.trustUserCertificatesConfig

private const val PATCH = "Disable SSL pinning"
private const val NETWORK_SECURITY_CONFIG_NAME = "network_security_config"

private val warpTrustUserCertificatesPatch = resourcePatch(
    description = "Trust user-added certificates",
) {
    execute {
        trustUserCertificatesConfig(NETWORK_SECURITY_CONFIG_NAME)
    }
}

@Suppress("unused")
val disableSslPinningPatch = bytecodePatch(name = PATCH,
    description = "Bypasses OkHttp certificate pinning for TLS inspection.", default = false) {
    compatibleWith(WARP_COMPATIBILITY)
    dependsOn(warpTrustUserCertificatesPatch)

    execute {
        var patched = false
        for (fingerprint in listOf(WarpCertificatePinnerCheckFingerprint,
            WarpCertificatePinnerCheckOkHttpFingerprint)) {
            val method = fingerprint.methodOrNull ?: continue
            method.returnEarly()
            patched = true
        }
        if (!patched) {
            throw PatchException("$PATCH: neither OkHttp CertificatePinner.check nor check\$okhttp matched")
        }
    }
}
