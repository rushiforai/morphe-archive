package dev.rea.morphe.patches.common

import app.morphe.patcher.apk.ApkSignatureScheme
import app.morphe.patcher.patch.packageMetadata
import java.security.MessageDigest

private const val HEX_DIGITS = "0123456789abcdef"

internal fun currentSigningCertificateSha1(): String? {
    val certificates = packageMetadata.signingCertificates
    val certificate = certificates[ApkSignatureScheme.V2]?.firstOrNull()
        ?: certificates[ApkSignatureScheme.V3]?.firstOrNull()
        ?: certificates.values.asSequence().flatten().firstOrNull()
        ?: return null
    val digest = MessageDigest.getInstance("SHA-1").digest(certificate.encoded)
    val result = StringBuilder(digest.size * 2)
    for (byte in digest) {
        val value = byte.toInt() and 0xff
        result.append(HEX_DIGITS[value ushr 4])
        result.append(HEX_DIGITS[value and 0x0f])
    }
    return result.toString()
}
