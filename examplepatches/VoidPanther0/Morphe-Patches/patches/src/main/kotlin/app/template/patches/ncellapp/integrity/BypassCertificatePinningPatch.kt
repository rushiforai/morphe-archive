package app.template.patches.ncellapp.integrity

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_NCELL_APP

@Suppress("unused")
val bypassCertificatePinningPatch = patch(
    name = "Bypass Ncell certificate pinning",
    description = "Skips installation of the OkHttp certificate pinner built from the " +
        "React Native pin config. Server-side checks are unaffected.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NCELL_APP)

    execute {
        SslPublicKeyPinningInitFingerprint.method.returnEarly()
    }
}