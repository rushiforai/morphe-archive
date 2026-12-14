package dev.huniee.hayul.patches.signature

import app.morphe.patcher.apk.ApkSignatureScheme
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.resourceFile
import java.io.ByteArrayInputStream
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate

internal const val SIGNATURE_PATH = "dev.seola.apppatcher.sig.orig"

internal const val MARKER_PATH = "assets/hayul-morphe.txt"
internal const val MARKER_CONTENT = "hayul-morphe/1\n"

internal fun originalSignature(): String {
    val entries = listApkEntries()
    if (MARKER_PATH in entries) {
        if (resourceFile(MARKER_PATH).readText() != MARKER_CONTENT || SIGNATURE_PATH !in entries) {
            throw PatchException("The Hayul patch marker or the saved original certificate is invalid.")
        }
        return validateCertificateHex(resourceFile(SIGNATURE_PATH).readText().trim())
    }
    if (SIGNATURE_PATH in entries) {
        throw PatchException("This APK was patched with the legacy Hayul script (main.py). Use the original APK.")
    }

    val schemes = packageMetadata.signingCertificates
    val certificates = sequenceOf(ApkSignatureScheme.V31, ApkSignatureScheme.V3, ApkSignatureScheme.V2)
        .mapNotNull { schemes[it]?.takeIf { certs -> certs.isNotEmpty() } }
        .firstOrNull()
        ?: readV1Certificates(entries)
    if (certificates.size != 1) {
        throw PatchException("The original APK must have exactly one signing certificate. Found ${certificates.size}.")
    }
    return certificates.single().encoded.toCertificateHex()
}

private fun readV1Certificates(entries: List<String>): List<X509Certificate> {
    val factory = CertificateFactory.getInstance("X.509")
    return entries.filter {
        val name = it.uppercase()
        name.startsWith("META-INF/") && listOf(".RSA", ".DSA", ".EC").any(name::endsWith)
    }.flatMap { name ->
        resourceFile(name).inputStream().use { stream ->
            factory.generateCertificates(stream).map { it as X509Certificate }
        }
    }.distinctBy { it.encoded.toCertificateHex() }
}

private fun validateCertificateHex(hex: String): String {
    if (hex.isEmpty() || hex.length % 2 != 0 || hex.length > 131072 || hex.any { it.digitToIntOrNull(16) == null }) {
        throw PatchException("The saved original certificate is not valid hexadecimal DER data.")
    }
    val bytes = ByteArray(hex.length / 2) { index -> hex.substring(index * 2, index * 2 + 2).toInt(16).toByte() }
    try {
        val stream = ByteArrayInputStream(bytes)
        CertificateFactory.getInstance("X.509").generateCertificate(stream)
        if (stream.available() != 0) throw PatchException("The saved certificate contains trailing data.")
    } catch (exception: java.security.cert.CertificateException) {
        throw PatchException("The saved original certificate is not a valid DER-encoded X.509 certificate.", exception)
    }
    return hex.lowercase()
}

private fun ByteArray.toCertificateHex(): String {
    val alphabet = "0123456789abcdef"
    return buildString(size * 2) {
        for (byte in this@toCertificateHex) {
            val value = byte.toInt() and 255
            append(alphabet[value ushr 4])
            append(alphabet[value and 15])
        }
    }
}
