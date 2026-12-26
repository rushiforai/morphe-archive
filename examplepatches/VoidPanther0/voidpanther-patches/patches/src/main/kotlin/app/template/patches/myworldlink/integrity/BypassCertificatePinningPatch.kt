package app.template.patches.myworldlink.integrity

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MYWORLDLINK

@Suppress("unused")
val bypassCertificatePinningPatch = patch(
    name = "Bypass certificate pinning",
    description = "Disables the OkHttp certificate pinning check to allow local network inspection. Server-side checks are unaffected.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MYWORLDLINK)

    execute {
        CertificatePinnerCheckFingerprint.method.returnEarly()
    }
}
