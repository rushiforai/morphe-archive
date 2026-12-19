/*
 * Copyright (C) 2026 AbShaheen184
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Local replacement for Morphe's patch library certificate helpers, which this bundle does not
 * depend on. Keeps the same behaviour: the leaf certificate of the stock APK is returned and the
 * declared SHA-256 signatures of the app are enforced when the bundle knows them.
 */
package app.morphe.patches.shared.misc.signature

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.shared.compat.AppCompatibilities
import java.security.MessageDigest
import java.security.cert.X509Certificate

internal fun PackageMetadata.stockSigningCertificate(): X509Certificate {
    val v3Signer = if (signingCertificates.values.all { it.isEmpty() }) readV3Signer() else null
    val certificate = v3Signer?.let { it.lineage.firstOrNull() ?: it.certificate }
        ?: endEntityCertificate()
        ?: throw PatchException("The app being patched is not signed")

    val declaredSha256 = declaredSignatures(packageName)
    if (declaredSha256.isNotEmpty()) {
        val signerCertificates = listOf(certificate) + v3Signer?.let { listOf(it.certificate) + it.lineage }.orEmpty()
        val signerSha256 = signerCertificates.map { signer ->
            MessageDigest.getInstance("SHA-256").digest(signer.encoded).joinToString("") { "%02x".format(it) }
        }
        if (signerSha256.none { it in declaredSha256 }) {
            throw PatchException(
                "The app being patched is not signed with the $packageName developer certificate " +
                    "(${signerSha256.first()}). Patch a stock APK instead.",
            )
        }
    }

    return certificate
}

/** The leaf certificate of the highest signing scheme that holds certificates. */
private fun PackageMetadata.endEntityCertificate(): X509Certificate? {
    val certificates = signingCertificates.values.lastOrNull { it.isNotEmpty() } ?: return null
    if (certificates.size == 1) return certificates.first()

    val issuerPrincipals = certificates.map { it.issuerX500Principal }.toSet()
    return certificates.firstOrNull { !issuerPrincipals.contains(it.subjectX500Principal) }
        ?: certificates.first()
}

private fun declaredSignatures(packageName: String): Set<String> =
    AppCompatibilities::class.java.methods
        .filter { it.returnType == Compatibility::class.java && it.parameterTypes.isEmpty() }
        .map { it.invoke(AppCompatibilities) as Compatibility }
        .filter { it.packageName == packageName }
        .flatMap { it.signatures.orEmpty() }
        .toSet()
