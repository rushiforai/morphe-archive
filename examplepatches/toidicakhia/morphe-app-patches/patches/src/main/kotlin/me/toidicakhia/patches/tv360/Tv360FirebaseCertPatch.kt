package me.toidicakhia.patches.tv360

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.TV360_COMPATIBILITY
import me.toidicakhia.patches.shared.gms.isValidSha1Hex
import me.toidicakhia.patches.shared.option.certSha1Option

internal const val TV360_ORIGINAL_CERT_SHA1 = "c7e1e476cbc1ab070eae801654d3a064853f4ad3"

private const val CERT_SPOOF_CLASS = "Lme/toidicakhia/extension/shared/CertSpoof;"

/**
 * Morphe re-signs the APK, so Firebase and Facebook see a different
 * signing-certificate hash after repackaging. Firebase Installations and
 * Remote Config send the certificate SHA-1 as `X-Android-Cert` and may reject
 * registration with 403 on a re-signed build.
 *
 * In TV360 6.7.4 two helpers compute the certificate hash:
 * `Lo27;->a(Context, String)[B` returns the SHA-1 digest bytes used for the
 * `X-Android-Cert` header, and `Lfg6;->a(Context)String` returns the
 * Base64-encoded hash used in Facebook/analytics bundles. Both are patched to
 * report the original certificate.
 */
@Suppress("unused")
val tv360SpoofFirebaseCertPatch = patch(
    name = "Spoof Firebase signing certificate",
    description = "Uses the original signing-certificate SHA-1 for Firebase and Facebook certificate checks after repackaging.",
    default = true,
) {
    compatibleWith(TV360_COMPATIBILITY)
    dependsOn(tv360PairIpBypassPatch)
    extendWith("extensions/extension.mpe")

    val originalCert by certSha1Option(
        key = "originalCertSha1",
        default = TV360_ORIGINAL_CERT_SHA1.uppercase(),
        title = "Original Firebase SHA-1",
        description = "SHA-1 of TV360's original signing certificate, sent as X-Android-Cert.",
        required = true,
        validator = { isValidSha1Hex(it) },
    )

    execute {
        val sha1 = originalCert
            ?: throw PatchException("Enter the original Firebase SHA-1.")
        if (!isValidSha1Hex(sha1)) {
            throw PatchException("The certificate SHA-1 must be exactly 40 hex characters.")
        }

        // GMS certificate digest producer: only this package gets the
        // original digest; other packages keep the stock behaviour.
        GmsPackageCertDigestFingerprint.matchSingle().method.addInstructions(
            0,
            """
                const-string v0, "com.viettel.tv360"
                invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :tv360_cert_original
                const-string v0, "$sha1"
                invoke-static {v0}, $CERT_SPOOF_CLASS->sha1FromHex(Ljava/lang/String;)[B
                move-result-object v0
                return-object v0
                :tv360_cert_original
            """.trimIndent(),
        )

        // Facebook/analytics certificate hash string (Base64 of the SHA-1
        // digest, no wrapping).
        AppCertificateHashStringFingerprint.matchSingle().method.addInstructions(
            0,
            """
                const-string v0, "$sha1"
                invoke-static {v0}, $CERT_SPOOF_CLASS->sha1FromHex(Ljava/lang/String;)[B
                move-result-object v0
                const/4 v1, 0x0
                invoke-static {v0, v1}, Landroid/util/Base64;->encodeToString([BI)Ljava/lang/String;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )
    }
}
