package me.toidicakhia.patches.vtvgotv

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.VTVGOTV_COMPATIBILITY
import me.toidicakhia.patches.shared.gms.injectFirebaseCertSpoof
import me.toidicakhia.patches.shared.gms.isValidSha1Hex
import me.toidicakhia.patches.shared.option.certSha1Option

internal const val VTVGOTV_ORIGINAL_CERT_SHA1 = "4a659e758c7170c3a2252f21fac6362dfa353ff5"

/**
 * Morphe re-signs the APK, so Firebase sees a different X-Android-Cert and
 * may reject Firebase Installations / FCM registration with 403. In 13.01.01
 * every Firebase SDK obtains the certificate SHA-1 from Lvk1;->E, so
 * returning the original digest for this package (and falling through to the
 * stock method for any other package) covers Installations, Remote Config and
 * FCM without touching unrelated certificate lookups.
 */
@Suppress("unused")
val vtvgotvSpoofFirebaseCertPatch = patch(
    name = "Spoof Firebase signing certificate",
    description = "Uses the original signing-certificate SHA-1 for Firebase requests after repackaging.",
    default = true,
) {
    compatibleWith(VTVGOTV_COMPATIBILITY)

    val originalCert by certSha1Option(
        key = "originalCertSha1",
        default = VTVGOTV_ORIGINAL_CERT_SHA1.uppercase(),
        title = "Original Firebase SHA-1",
        description = "SHA-1 of VTV Go for Smart TV's original signing certificate, sent as X-Android-Cert.",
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
            "vn.vtv.vtvgotv",
            sha1,
        )
    }
}
