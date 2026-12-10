package me.toidicakhia.patches.locket.network

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val CERT_SPOOF = "Lme/toidicakhia/extension/locket/network/LocketCertSpoof;"
private const val ORIGINAL_CERT_SHA1 = "187A27D3D7364A044307F56E66230F973DCCD5B7"
private val SHA1_HEX = Regex("^[0-9A-Fa-f]{40}$")

/**
 * Morphe re-signs the APK, so Firebase sees a different X-Android-Cert and
 * rejects requests (notably firebaseinstallations.googleapis.com) with 403.
 *
 * <p>In 2.2.0 every Firebase SDK obtains the certificate SHA-1 from one
 * digest producer. Replacing that method's result with the digest of the
 * original Locket certificate covers Firebase Installations, Remote Config,
 * App Check and Firebase Auth at once.
 */
@Suppress("unused")
val locketSpoofFirebaseCertPatch = bytecodePatch(
    name = "Spoof Firebase signing certificate",
    description = "Uses the original signing-certificate SHA-1 for Firebase requests after repackaging.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.NETWORK)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    val originalCert by stringOption(
        key = "originalCertSha1",
        default = ORIGINAL_CERT_SHA1,
        title = "Original Firebase SHA-1",
        description = "SHA-1 of Locket's original signing certificate, sent as X-Android-Cert.",
        required = true
    )

    execute {
        val sha1 = originalCert?.trim()?.uppercase()
            ?: throw PatchException("Enter the original Firebase SHA-1.")
        if (!SHA1_HEX.matches(sha1)) {
            throw PatchException("The certificate SHA-1 must be exactly 40 hex characters.")
        }

        // Prepend the spoofed digest return instead of replacing the body:
        // the stock method carries try/catch entries that would otherwise
        // point outside the rewritten instruction range.
        LocketCertDigestFingerprint.matchSingle().method.apply {
            addInstructions(
                0,
                """
                    const-string v0, "$sha1"
                    invoke-static {v0}, $CERT_SPOOF->sha1FromHex(Ljava/lang/String;)[B
                    move-result-object v0
                    return-object v0
                """.trimIndent()
            )
        }
    }
}
