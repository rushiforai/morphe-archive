/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.patches.shared.signature

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.util.getEndEntityCertificate
import java.security.MessageDigest
import java.security.cert.X509Certificate

internal fun X509Certificate.digest(algorithm: String): String =
    MessageDigest.getInstance(algorithm).digest(encoded).joinToString("") { "%02x".format(it) }

/**
 * The certificate the app was published with, read from the APK being patched.
 *
 * Refuses an APK that is not signed with one of the compatibility's declared certificates:
 * spoofing the certificate of a re-signed APK would spoof the wrong one.
 */
internal fun stockCertificate(compatibility: Compatibility): X509Certificate {
    val certificate = getEndEntityCertificate(packageMetadata.signingCertificates)
    val sha256 = certificate.digest("SHA-256")
    val declared = compatibility.signatures.orEmpty()
    if (declared.isNotEmpty() && sha256 !in declared) {
        throw PatchException(
            "This ${compatibility.name} APK is signed with $sha256, not the developer certificate. " +
                "Patch the original APK instead.",
        )
    }
    return certificate
}
