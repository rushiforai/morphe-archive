package app.template.patches.foodmandu.network

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_FOODMANDU

@Suppress("unused")
val bypassOkHttpCertificatePinningPatch = patch(
    name = "Bypass Foodmandu OkHttp certificate pinning",
    description = "Skips OkHttp certificate pin checks so pinned connections are not rejected by the client. Server-side checks are unaffected.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FOODMANDU)

    execute {
        CertificatePinnerCheckFingerprint.method.returnEarly()
    }
}
