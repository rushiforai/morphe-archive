package app.template.patches.vianet.network

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_VIANET

@Suppress("unused")
val bypassCertificatePinningPatch = patch(
    name = "Bypass Vianet TLS certificate pinning",
    description = "Skips the OkHttp certificate pinner check so pinned hosts are accepted without validating the configured pins. Server-side TLS is unaffected.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VIANET)

    execute {
        CertificatePinningCheckFingerprint.method.returnEarly()
    }
}
