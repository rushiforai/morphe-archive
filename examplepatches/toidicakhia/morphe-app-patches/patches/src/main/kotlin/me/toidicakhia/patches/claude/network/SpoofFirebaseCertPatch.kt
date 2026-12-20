/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.claude.network

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import me.toidicakhia.patches.claude.system.CLAUDE_ORIGINAL_CERT_SHA1
import me.toidicakhia.patches.shared.Constants.CLAUDE_COMPATIBILITY
import me.toidicakhia.patches.shared.gms.isValidSha1Hex
import me.toidicakhia.patches.shared.option.certSha1Option

private const val CERT_HEX_ENCODER_CLASS = "Lo16/l;"

/**
 * Firebase Installations transport: builds the `X-Android-Cert` request
 * header (SHA-1 fingerprint of the signing certificate) right after the
 * `X-Android-Package` header, then adds the API key. The header value is
 * the result of the hex-encoder call patched below.
 */
private object FirebaseInstallationsTransportFingerprint : Fingerprint(
    definingClass = "Lp38/f;",
    name = "D",
    parameters = listOf(
        "Ljava/net/URL;",
        "Ljava/lang/String;",
    ),
    returnType = "Ljava/net/HttpURLConnection;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf(
        "X-Android-Cert",
        "X-Android-Package",
        "x-goog-api-key",
    )
)

/**
 * ML Kit / Places credential helper: returns the SHA-1 fingerprint of the
 * package signing certificate. Single-purpose helper; its only caller is
 * the header builder that also sets `X-Android-Cert`.
 */
private object MlKitCertFingerprintFingerprint : Fingerprint(
    definingClass = "Lo68/ch9;",
    name = "B",
    parameters = listOf(
        "Landroid/content/pm/PackageManager;",
        "Ljava/lang/String;",
    ),
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * Morphe re-signs the APK, so Firebase sees a different X-Android-Cert and
 * rejects requests (notably firebaseinstallations.googleapis.com) with
 * 403, which breaks FCM registration; Google Sign-In likewise checks the
 * original certificate SHA-1 against its OAuth client. Reporting the
 * original SHA-1 in both header producers restores those flows.
 */
@Suppress("unused")
val claudeSpoofFirebaseCertPatch = bytecodePatch(
    name = "Spoof Firebase signing certificate",
    description = "Uses the original signing-certificate SHA-1 for Firebase requests " +
            "after repackaging, so push registration and Google Sign-In keep working.",
    default = true
) {
    compatibleWith(CLAUDE_COMPATIBILITY)

    val originalCert by certSha1Option(
        key = "originalCertSha1",
        default = CLAUDE_ORIGINAL_CERT_SHA1.uppercase(),
        title = "Original Firebase SHA-1",
        description = "SHA-1 of Claude's original signing certificate, sent as X-Android-Cert.",
        required = true,
        validator = { isValidSha1Hex(it) },
    )

    execute {
        val sha1 = originalCert
            ?: throw PatchException("Enter the original Firebase SHA-1.")
        if (!isValidSha1Hex(sha1)) {
            throw PatchException("The certificate SHA-1 must be exactly 40 hex characters.")
        }

        // Firebase Installations: overwrite the move-result right after the
        // hex-encoder call with the spoofed digest. The encoder itself is a
        // generic helper, so the result register is patched instead.
        val transport = FirebaseInstallationsTransportFingerprint.match().method
        val encoderIndex = transport.indexOfFirstInstructionOrThrow {
            opcode == Opcode.INVOKE_STATIC &&
                    (this as? ReferenceInstruction)?.reference.let { ref ->
                        ref is MethodReference &&
                                ref.definingClass == CERT_HEX_ENCODER_CLASS &&
                                ref.name == "B" &&
                                ref.parameterTypes.map { it.toString() } ==
                                listOf("[B", "Z") &&
                                ref.returnType == "Ljava/lang/String;"
                    }
        }
        val resultIndex = encoderIndex + 1
        val result = transport.implementation!!.instructions[resultIndex]
        if (result.opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Expected move-result-object after the cert hex encoder call.")
        }
        val register = (result as OneRegisterInstruction).registerA
        transport.replaceInstruction(
            resultIndex,
            "const-string v$register, \"$sha1\""
        )

        // ML Kit / Places helper: it exists only to produce this fingerprint,
        // so return the spoofed digest immediately.
        MlKitCertFingerprintFingerprint.match().method.addInstructions(
            0,
            """
                const-string v0, "$sha1"
                return-object v0
            """.trimIndent()
        )
    }
}
