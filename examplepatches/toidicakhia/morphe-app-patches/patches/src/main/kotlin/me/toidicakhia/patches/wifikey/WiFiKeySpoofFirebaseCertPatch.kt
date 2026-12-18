package me.toidicakhia.patches.wifikey

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY
import me.toidicakhia.patches.shared.option.certSha1Option

private const val ORIGINAL_CERT_SHA1 = "0227113EC27989FCF07860430D8D7FB2ADB5E150"
private val SHA1_HEX = Regex("^[0-9A-Fa-f]{40}$")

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
    default = true
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)

    val originalCert by certSha1Option(
        key = "originalCertSha1",
        default = ORIGINAL_CERT_SHA1,
        title = "Original Firebase SHA-1",
        description = "SHA-1 of WiFi Master's original signing certificate, sent as X-Android-Cert. " +
                "Keep in sync with the MicroG-RE support patch.",
        required = true
    )

    execute {
        val sha1 = originalCert
            ?: throw PatchException("Enter the original Firebase SHA-1.")
        if (!SHA1_HEX.matches(sha1)) {
            throw PatchException("The certificate SHA-1 must be exactly 40 hex characters.")
        }

        // Prepend conditional: only this package gets the spoofed digest;
        // the producer also answers for other packages, which keep the
        // stock behaviour below. The method has three registers
        // (v0, p0 = Context, p1 = package name), so the spoof path builds
        // the 20-byte digest in v0 using p0/p1 as scratch after the
        // package comparison has been made.
        val prologue = buildString {
            append("const-string v0, \"com.halo.wifikey.wifilocating\"\n")
            append("invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z\n")
            append("move-result v0\n")
            append("if-eqz v0, :wifikey_cert_original\n")
            append("const/16 p0, 0x14\n")
            append("new-array v0, p0, [B\n")
            sha1.chunked(2).forEachIndexed { index, byte ->
                append("const/16 p0, 0x$byte\n")
                append("const/16 p1, 0x${index.toString(16)}\n")
                append("aput-byte p0, v0, p1\n")
            }
            append("return-object v0\n")
            append(":wifikey_cert_original")
        }

        WiFiKeyFirebaseCertDigestFingerprint.matchSingle().method.addInstructions(0, prologue)
    }
}
