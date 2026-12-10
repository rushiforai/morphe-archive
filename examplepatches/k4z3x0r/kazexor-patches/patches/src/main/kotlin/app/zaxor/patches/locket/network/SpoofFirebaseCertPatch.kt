/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/network/SpoofFirebaseCertPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Self-contained Firebase X-Android-Cert spoofing for Locket

package app.zaxor.patches.locket.network

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SETTINGS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import com.android.tools.smali.dexlib2.AccessFlags

private const val ORIGINAL_CERT_SHA1 = "187A27D3D7364A044307F56E66230F973DCCD5B7"
private val SHA1_HEX = Regex("^[0-9A-Fa-f]{40}$")

private val certProducerSpecs = listOf(
    "LKd/c;" to "g",                                                      // Firebase Installations
    "Lcom/google/firebase/remoteconfig/internal/e;" to "l",               // Remote Config
    "Lcom/google/firebase/remoteconfig/internal/ConfigFetchHttpClient;" to "i",
    "LKc/p;" to "d",                                                      // Firebase App Check
    "Lcom/google/android/gms/internal/firebase-auth-api/zzaen;" to "zza", // Firebase Auth
)

internal val locketCertProducerFingerprints = certProducerSpecs.map { (owner, methodName) ->
    Fingerprint(
        definingClass = owner,
        name = methodName,
        parameters = emptyList(),
        returnType = "Ljava/lang/String;",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    )
}

/**
 * Replaces the 5 Google/Firebase SDK methods that compute the `X-Android-Cert` header from the
 * APK signing certificate with Locket's original release SHA-1 so Firebase Installations, Remote
 * Config, App Check, and Firebase Auth continue working after Morphe re-signs the APK.
 */
@Suppress("unused")
val spoofFirebaseCertPatch = patch(
    name = "Spoof Firebase signing certificate",
    description = "Spoofs Locket's original release certificate SHA-1 for Firebase Installations, Remote Config, App Check, and Auth requests after re-signing. [Patch-time base dependency]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SETTINGS)

    val originalCert by stringOption(
        key = "originalCertSha1",
        default = ORIGINAL_CERT_SHA1,
        title = "Original Firebase SHA-1",
        description = "40-character uppercase SHA-1 of Locket's original signing certificate sent in X-Android-Cert.",
        required = true,
    ) { value -> value != null && SHA1_HEX.matches(value.trim()) }

    execute {
        val sha1 = originalCert?.trim()?.uppercase()
            ?: throw PatchException("Enter Locket's original signing certificate SHA-1.")
        if (!SHA1_HEX.matches(sha1)) {
            throw PatchException("The certificate SHA-1 must be exactly 40 hex characters (got '$sha1').")
        }

        locketCertProducerFingerprints.forEach { fingerprint ->
            fingerprint.method.addInstructions(
                0,
                """
                    const-string v0, "$sha1"
                    return-object v0
                """.trimIndent(),
            )
        }
    }
}
