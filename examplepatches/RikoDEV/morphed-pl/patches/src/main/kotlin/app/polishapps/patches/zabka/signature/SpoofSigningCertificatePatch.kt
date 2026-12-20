package app.polishapps.patches.zabka.signature

import app.morphe.patcher.patch.bytecodePatch
import app.polishapps.patches.shared.spoofCertificateHash
import app.polishapps.patches.shared.Constants.COMPATIBILITY_ZABKA

private const val ORIGINAL_CERT_SHA1 = "fab089d9e5b41002f29848fc8034a391ee177077"

@Suppress("unused")
val spoofSigningCertificatePatch = bytecodePatch(
    name = "Spoof signing certificate",
    description = "Reports Żabka's original signing certificate to Firebase, so login works after the app is " +
        "re-signed by patching.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZABKA)

    execute {
        spoofCertificateHash(ORIGINAL_CERT_SHA1)
    }
}
