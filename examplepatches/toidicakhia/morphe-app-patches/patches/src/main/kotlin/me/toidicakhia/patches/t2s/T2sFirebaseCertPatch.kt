package me.toidicakhia.patches.t2s

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.shared.Constants.T2S_COMPATIBILITY
import me.toidicakhia.patches.shared.gms.isValidSha1Hex
import me.toidicakhia.patches.shared.option.certSha1Option

internal const val T2S_ORIGINAL_CERT_SHA1 = "2d93aeacfb5350f1cd27be724ab1e23cf03d9a90"

/**
 * Morphe re-signs the APK, so Firebase Installations sees a different
 * X-Android-Cert and may reject registration with 403, breaking Firebase
 * Crashlytics/Analytics registration on a re-signed build. In 13.2.5 the
 * Firebase Installations request builder Ll/pu1;->c(String, URL) computes the
 * package signature's SHA-1 hex digest inline and sets it as the
 * X-Android-Cert header, so forcing the original digest there restores the
 * header without touching other apps.
 */
@Suppress("unused")
val t2sSpoofFirebaseCertPatch = patch(
    name = "Spoof Firebase signing certificate",
    description = "Uses the original signing-certificate SHA-1 for Firebase requests after repackaging.",
    default = true,
) {
    compatibleWith(T2S_COMPATIBILITY)

    val originalCert by certSha1Option(
        key = "originalCertSha1",
        default = T2S_ORIGINAL_CERT_SHA1.uppercase(),
        title = "Original Firebase SHA-1",
        description = "SHA-1 of T2S's original signing certificate, sent as X-Android-Cert.",
        required = true,
        validator = { isValidSha1Hex(it) },
    )

    execute {
        val sha1 = originalCert
            ?: throw PatchException("Enter the original Firebase SHA-1.")
        if (!isValidSha1Hex(sha1)) {
            throw PatchException("The certificate SHA-1 must be exactly 40 hex characters.")
        }

        val method = T2sFirebaseCertHeaderFingerprint.matchSingle().method
        val instructions = method.implementation?.instructions
            ?: throw PatchException("Firebase Installations request builder has no implementation.")

        // Locate the X-Android-Cert header write and override its value
        // register immediately before addRequestProperty, after the inline
        // signature digest computation. Other headers keep their stock values.
        val certKeyIndex = instructions.indexOfFirst { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "X-Android-Cert"
        }
        if (certKeyIndex == -1) {
            throw PatchException("Could not find X-Android-Cert header write in Lpu1;->c.")
        }
        val certAddIndex = (certKeyIndex + 1 until instructions.size).firstOrNull { index ->
            ((instructions[index] as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
                reference.definingClass in setOf(
                    "Ljava/net/URLConnection;",
                    "Ljava/net/HttpURLConnection;",
                ) && reference.name == "addRequestProperty"
            } == true
        } ?: throw PatchException("Could not find X-Android-Cert addRequestProperty call in Lpu1;->c.")

        // Stock builds format the digest with zu7.D (uppercase hex), so keep
        // the same casing to match the original certificate header.
        method.addInstructions(certAddIndex, "const-string v0, \"${sha1.uppercase()}\"")
    }
}
