package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY
import me.toidicakhia.patches.shared.gms.injectFirebaseCertSpoof
import me.toidicakhia.patches.shared.gms.isValidSha1Hex
import me.toidicakhia.patches.shared.option.certSha1Option

/**
 * Morphe re-signs the APK, so Firebase sees a different X-Android-Cert and
 * may reject Firebase Installations registration with 403, which breaks
 * the Firebase-backed Google Sign-In token exchange that follows it.
 * In 5.6.7 every Firebase SDK obtains the certificate SHA-1 digest from
 * the single AndroidUtilsLight producer, so returning the original
 * WiFi Master certificate digest for this package (and falling through
 * to the stock method for any other package) restores those flows.
 * The digest bytes are materialized directly in smali, so no extension
 * helper is needed.
 */
@Suppress("unused")
val wifiKeySpoofFirebaseCertPatch = bytecodePatch(
    name = "Spoof Firebase signing certificate",
    description = "Uses the original signing-certificate SHA-1 for Firebase requests " +
        "after repackaging, so Firebase registration and Google Sign-In keep working.",
    default = true,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)

    val originalCert by certSha1Option(
        key = "originalCertSha1",
        default = WIFIMASTER_ORIGINAL_CERT_SHA1.uppercase(),
        title = "Original Firebase SHA-1",
        description = "SHA-1 of WiFi Master's original signing certificate, sent as X-Android-Cert. " +
            "Keep in sync with the MicroG-RE support patch.",
        required = true,
        validator = { isValidSha1Hex(it) },
    )

    execute {
        val sha1 = originalCert
            ?: throw PatchException("Enter the original Firebase SHA-1.")
        if (!isValidSha1Hex(sha1)) {
            throw PatchException("The certificate SHA-1 must be exactly 40 hex characters.")
        }

        injectFirebaseCertSpoof(
            WiFiKeyFirebaseCertDigestFingerprint.matchSingle().method,
            "com.halo.wifikey.wifilocating",
            sha1,
        )
    }
}
