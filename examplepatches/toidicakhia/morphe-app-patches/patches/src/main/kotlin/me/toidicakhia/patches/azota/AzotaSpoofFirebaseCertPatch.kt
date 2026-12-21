package me.toidicakhia.patches.azota

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import me.toidicakhia.patches.shared.gms.FirebaseCertDigestFingerprint
import me.toidicakhia.patches.shared.gms.injectFirebaseCertSpoof
import me.toidicakhia.patches.shared.gms.isValidSha1Hex
import me.toidicakhia.patches.shared.option.certSha1Option

/**
 * Re-signing the APK changes `X-Android-Cert` seen by Firebase, which can break
 * Firebase Auth, FCM, and Remote Config requests. This patch prepends a pure-smali
 * package-scoped guard to the Firebase/GMS certificate digest helper so requests for
 * Azota Student return the original signing-certificate SHA-1 bytes while other
 * packages continue through the stock implementation.
 */
@Suppress("unused")
val azotaSpoofFirebaseCertPatch = bytecodePatch(
    name = "Spoof Firebase signing certificate",
    description = "Uses the original signing-certificate SHA-1 for Firebase requests after repackaging, so Firebase Auth, FCM, and Remote Config keep working.",
    default = true,
) {
    compatibleWith(AzotaConstants.COMPATIBILITY)
    dependsOn(azotaPairIpBypassPatch)

    val originalCert by certSha1Option(
        key = "originalCertSha1",
        default = AzotaConstants.ORIGINAL_CERT_SHA1.uppercase(),
        title = "Original Firebase SHA-1",
        description = "SHA-1 of Azota Student's original signing certificate, sent as X-Android-Cert. Keep in sync with the MicroG-RE support patch.",
        uppercase = true,
        required = true,
        validator = { isValidSha1Hex(it) },
    )

    execute {
        val sha1 = originalCert?.takeIf(::isValidSha1Hex)
            ?: throw PatchException("The original Firebase certificate SHA-1 must be exactly 40 hex characters.")
        val method = FirebaseCertDigestFingerprint.match().method
        injectFirebaseCertSpoof(method, AzotaConstants.PACKAGE_NAME, sha1)
    }
}
