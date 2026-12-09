package app.template.patches.shared.cert

import app.morphe.patcher.patch.rawResourcePatch
import java.io.InputStream
import java.security.MessageDigest
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.util.logging.Logger

internal var extractedCertSha1: String? = null
    private set

private val log = Logger.getLogger("CertExtractor")

private fun ByteArray.toHex() = joinToString("") { "%02X".format(it) }

private fun parseCertFromStream(stream: InputStream): ByteArray? =
    CertificateFactory.getInstance("X.509")
        .generateCertificates(stream)
        .filterIsInstance<X509Certificate>()
        .firstOrNull()
        ?.encoded

private fun isCertEntry(name: String) =
    name.startsWith("META-INF/") && name.substringAfterLast('.') in setOf("RSA", "DSA", "EC")

/**
 * Internal dependency patch that extracts the original APK signing certificate SHA-1
 * from the input APK's v2/v3 signing block (via packageMetadata) or v1 META-INF cert.
 */
internal val extractApkCertificatePatch = rawResourcePatch {
    execute {
        extractedCertSha1 = null

        try {
            val cert = packageMetadata.signingCertificates.values.flatten().firstOrNull()
            if (cert != null) {
                extractedCertSha1 = MessageDigest.getInstance("SHA-1").digest(cert.encoded).toHex()
                log.info("Cert auto-extracted from APK signing block (v2/v3): SHA-1=$extractedCertSha1")
                return@execute
            }
        } catch (e: Exception) {
            log.info("packageMetadata signing block strategy skipped: ${e.message}")
        }

        try {
            val metaInfDir = get("META-INF", copy = false)
            val certFile = metaInfDir.listFiles()
                ?.firstOrNull { it.isFile && isCertEntry("META-INF/${it.name}") }
            if (certFile != null) {
                certFile.inputStream().use { parseCertFromStream(it) }?.let { encoded ->
                    extractedCertSha1 = MessageDigest.getInstance("SHA-1").digest(encoded).toHex()
                    log.info("Cert auto-extracted from META-INF/${certFile.name} (v1): SHA-1=$extractedCertSha1")
                    return@execute
                }
            }
        } catch (e: Exception) {
            log.info("Input APK META-INF strategy skipped: ${e.message}")
        }

        log.warning("Could not extract signing certificate SHA-1 from input APK.")
    }
}
