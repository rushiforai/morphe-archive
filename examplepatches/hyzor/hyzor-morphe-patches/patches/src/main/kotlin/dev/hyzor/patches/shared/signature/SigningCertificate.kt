/*
 * Copyright 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 *
 * Ported from the shared signature helpers in hxreborn/morphe-patches
 * (GPL-3.0-only).
 */

package dev.hyzor.patches.shared.signature

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.apk.ApkSignatureScheme
import app.morphe.patcher.patch.PatchException
import java.security.MessageDigest
import java.security.cert.X509Certificate

internal fun X509Certificate.digest(algorithm: String): ByteArray = MessageDigest.getInstance(algorithm).digest(encoded)

/** The certificate the stock APK was signed with, from its v3/v2 signing block. */
internal fun PackageMetadata.stockSigningCertificate(): X509Certificate = signingCertificates[ApkSignatureScheme.V3]?.firstOrNull()
    ?: signingCertificates[ApkSignatureScheme.V2]?.firstOrNull()
    ?: signingCertificates.values.flatten().firstOrNull()
    ?: throw PatchException("The app being patched has no parseable signing certificate")

private val HEX_DIGITS = "0123456789ABCDEF".toCharArray()

/** Uppercase hex without `java.util.HexFormat`, which is absent on Android 26. */
internal fun ByteArray.toHexString(): String {
    val chars = CharArray(size * 2)
    for (index in indices) {
        val value = this[index].toInt() and 0xFF
        chars[index * 2] = HEX_DIGITS[value ushr 4]
        chars[index * 2 + 1] = HEX_DIGITS[value and 0x0F]
    }
    return String(chars)
}
