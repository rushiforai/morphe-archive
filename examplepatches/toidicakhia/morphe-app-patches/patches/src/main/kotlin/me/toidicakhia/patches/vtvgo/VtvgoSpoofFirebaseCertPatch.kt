package me.toidicakhia.patches.vtvgo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.VTVGO_COMPATIBILITY

private const val CERT_SPOOF_CLASS = "Lme/toidicakhia/extension/vtvgo/CertSpoof;"
private const val ORIGINAL_CERT_SHA1 = "4A659E758C7170C3A2252F21FAC6362DFA353FF5"
private val SHA1_HEX = Regex("^[0-9A-Fa-f]{40}$")

/**
 * Morphe re-signs the APK, so Firebase sees a different X-Android-Cert and
 * may reject Firebase Installations / FCM registration with 403.
 *
 * In 12.12.10 every Firebase SDK obtains the certificate SHA-1 from one
 * digest producer. Returning the original VTVGo certificate digest for this
 * package (and falling through to the stock method for any other package)
 * covers Firebase Installations, Remote Config, FCM and Firebase Auth.
 */
@Suppress("unused")
val vtvgoSpoofFirebaseCertPatch = bytecodePatch(
    name = "Spoof Firebase signing certificate",
    description = "Uses the original signing-certificate SHA-1 for Firebase requests after repackaging.",
    default = true
) {
    compatibleWith(VTVGO_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    val originalCert by stringOption(
        key = "originalCertSha1",
        default = ORIGINAL_CERT_SHA1,
        title = "Original Firebase SHA-1",
        description = "SHA-1 of VTVGo's original signing certificate, sent as X-Android-Cert.",
        required = true
    )

    execute {
        val sha1 = originalCert?.trim()?.uppercase()
            ?: throw PatchException("Enter the original Firebase SHA-1.")
        if (!SHA1_HEX.matches(sha1)) {
            throw PatchException("The certificate SHA-1 must be exactly 40 hex characters.")
        }

        // Prepend conditional: only this package gets the spoofed digest;
        // the producer also answers for other packages, which keep the
        // stock behaviour below.
        FirebaseCertDigestFingerprint.matchSingle().method.addInstructions(
            0,
            """
                const-string v0, "vn.vtv.vtvgo"
                invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :vtvgo_cert_original
                const-string v0, "$sha1"
                invoke-static {v0}, $CERT_SPOOF_CLASS->sha1FromHex(Ljava/lang/String;)[B
                move-result-object v0
                return-object v0
                :vtvgo_cert_original
            """.trimIndent()
        )
    }
}
