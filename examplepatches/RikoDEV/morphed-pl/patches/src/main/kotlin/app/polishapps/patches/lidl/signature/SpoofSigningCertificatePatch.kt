package app.polishapps.patches.lidl.signature

import app.morphe.patcher.patch.bytecodePatch
import app.polishapps.patches.shared.Constants.COMPATIBILITY_LIDL_PLUS
import app.polishapps.patches.shared.spoofCertificateHash

private const val ORIGINAL_CERT_SHA1 = "edf2cc49788026c4c843b6e16fa9f57836d1b2a8"

@Suppress("unused")
val spoofSigningCertificatePatch = bytecodePatch(
    name = "Spoof signing certificate",
    description = "Reports Lidl's original signing certificate to Firebase, so features set up by remote " +
        "configuration (such as the bottle deposit screen) work after the app is re-signed by patching.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LIDL_PLUS)

    execute {
        spoofCertificateHash(ORIGINAL_CERT_SHA1)
    }
}
