package me.toidicakhia.patches.tv360smarttv

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.TV360_SMARTTV_COMPATIBILITY
import me.toidicakhia.patches.shared.gms.injectFirebaseCertSpoof
import me.toidicakhia.patches.shared.gms.isValidSha1Hex
import me.toidicakhia.patches.shared.option.certSha1Option

internal const val TV360_SMARTTV_ORIGINAL_CERT_SHA1 = "af4428b83277da55a5183541cea64029f3d704ff"

/**
 * Morphe re-signs the APK, so Firebase sees a different X-Android-Cert and
 * may reject Firebase Installations / Remote Config / FCM registration with
 * 403. In TV360 SmartTV 6.5 every Firebase SDK reads the SHA-1 certificate
 * digest from `AndroidUtilsLight.getPackageCertificateHashBytes(Context, String)`,
 * so returning the original digest for this package covers Firebase
 * Installations, Remote Config and FCM without touching other packages.
 */
@Suppress("unused")
val tv360SmartTvSpoofFirebaseCertPatch = patch(
    name = "Spoof Firebase signing certificate",
    description = "Uses the original signing-certificate SHA-1 for Firebase requests after repackaging.",
    default = true,
) {
    compatibleWith(TV360_SMARTTV_COMPATIBILITY)

    val originalCert by certSha1Option(
        key = "originalCertSha1",
        default = TV360_SMARTTV_ORIGINAL_CERT_SHA1.uppercase(),
        title = "Original Firebase SHA-1",
        description = "SHA-1 of TV360 SmartTV's original signing certificate, sent as X-Android-Cert.",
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
            FirebaseCertDigestFingerprint.matchSingle().method,
            "com.viettel.tv360.tv",
            sha1,
        )
    }
}
