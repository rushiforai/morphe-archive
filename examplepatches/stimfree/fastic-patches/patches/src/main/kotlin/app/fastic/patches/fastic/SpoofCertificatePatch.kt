package app.fastic.patches.fastic

import app.fastic.patches.shared.Constants.COMPATIBILITY_FASTIC
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * SHA-1 of the certificate the original app is signed with (Play Store app signing key).
 * Firebase Installations and Remote Config send it in the X-Android-Cert header,
 * and the Firebase API key only accepts this certificate. Re-signed builds are
 * rejected with HTTP 403 and the app hangs on the splash screen.
 */
private const val ORIGINAL_CERT_SHA1 = "13:51:9B:B9:15:C5:AE:83:0C:DC:12:47:B6:6B:1B:64:F2:6B:3A:AF"

/**
 * The single helper that hashes the APK signature certificate.
 * It is called by Firebase Installations, Firebase Auth and both Remote Config clients,
 * so patching it fixes every X-Android-Cert header at once.
 */
internal object CertificateHashFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    definingClass = "Lcom/google/android/gms/common/util/AndroidUtilsLight;",
    returnType = "[B",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;")
)

@Suppress("unused")
val spoofCertificatePatch = patch(
    name = "Spoof signing certificate",
    description = "Reports the original signing certificate to Firebase so the app works after being re-signed.",
    default = true
) {
    compatibleWith(COMPATIBILITY_FASTIC)

    execute {
        CertificateHashFingerprint.method.replaceInstructions(
            0,
            """
                const/16 v0, 0x14
                new-array v0, v0, [B
                fill-array-data v0, :original_cert_sha1
                return-object v0
                :original_cert_sha1
                .array-data 1
                    0x13t
                    0x51t
                    0x9bt
                    0xb9t
                    0x15t
                    0xc5t
                    0xaet
                    0x83t
                    0x0ct
                    0xdct
                    0x12t
                    0x47t
                    0xb6t
                    0x6bt
                    0x1bt
                    0x64t
                    0xf2t
                    0x6bt
                    0x3at
                    0xaft
                .end array-data
            """
        )
    }
}
