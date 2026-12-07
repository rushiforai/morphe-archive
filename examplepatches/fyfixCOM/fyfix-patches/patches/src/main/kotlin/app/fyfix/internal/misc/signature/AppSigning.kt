/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Adapted from hxreborn/morphe-patches (GPL-3.0-only), file
 * patches/src/main/kotlin/app/morphe/patches/shared/misc/signature/SpoofSignature.kt,
 * reduced to the stock certificate lookup. The Ijiami hook needs the stock
 * developer certificate, and this bundle only patches stock APKs.
 */
package app.fyfix.internal.misc.signature

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.fyfix.patches.moviebox.shared.MOVIEBOX_COMPATIBILITY
import java.security.MessageDigest
import java.security.cert.X509Certificate

private val DECLARED_SIGNATURES = mapOf(
    MOVIEBOX_COMPATIBILITY.packageName to MOVIEBOX_COMPATIBILITY.signatures.orEmpty(),
)

/**
 * Returns the certificate the APK was signed with, refusing re-signed packages whose
 * certificate is not one of the stock certificates declared for [packageName].
 */
internal fun PackageMetadata.stockSigningCertificate(): X509Certificate {
    val certificate = signingCertificates.values
        .firstOrNull { it.isNotEmpty() }
        ?.firstOrNull()
        ?: throw PatchException("The app being patched is not signed", null)

    val declared = DECLARED_SIGNATURES[packageName].orEmpty()
    if (declared.isNotEmpty()) {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(certificate.encoded)
            .joinToString("") { "%02x".format(it) }
        if (digest !in declared) {
            throw PatchException(
                "The app being patched is not signed with the $packageName developer certificate " +
                    "($digest). Patch a stock APK instead.",
                null,
            )
        }
    }

    return certificate
}
