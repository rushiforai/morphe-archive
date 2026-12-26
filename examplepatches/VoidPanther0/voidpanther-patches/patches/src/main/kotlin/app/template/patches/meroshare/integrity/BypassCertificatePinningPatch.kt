package app.template.patches.meroshare.integrity

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MEROSHARE

@Suppress("unused")
val bypassCertificatePinningPatch = patch(
    name = "Bypass certificate pinning",
    description = "Disables the client-side OkHttp certificate pinning check. Server-side checks are unaffected.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEROSHARE)

    execute {
        CertificatePinnerCheckFingerprint.method.returnEarly()
    }
}
