package app.template.patches.qfxcinemas.integrity

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_QFX_CINEMAS

@Suppress("unused")
val bypassOkHttpCertificatePinningPatch = patch(
    name = "Bypass QFX OkHttp certificate pinning",
    description = "Skips OkHttp certificate pin checks so pinned connections are not rejected by the client. Server-side checks are unaffected.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_QFX_CINEMAS)

    execute {
        CertificatePinnerCheckFingerprint.method.returnEarly()
    }
}
