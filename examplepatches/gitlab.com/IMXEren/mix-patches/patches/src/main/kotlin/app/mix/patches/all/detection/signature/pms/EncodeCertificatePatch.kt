/**
 * Copyright 2026 jkennethcarino, IMXEren.
 * https://github.com/jkennethcarino/adobo
 * https://github.com/IMXEren/mix-patches
 */

package app.mix.patches.all.detection.signature.pms

import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.io.File
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.util.Base64
import java.util.logging.Logger

internal var signature: String? = null
    private set

val encodeCertificatePatch = patch(
    description = "Extracts and encodes the digital certificate/signature to Base64."
) {
    execute {
        val certificateFile = listApkEntries("META-INF/")
            .firstOrNull { path ->
                val file = File(path)
                file.parent == "META-INF" && file.extension in setOf("RSA", "DSA", "EC")
            }
            ?.let { resourceFile(it) }

        if (certificateFile == null) {
            return@execute Logger
                .getLogger(this::class.java.name)
                .info("No META-INF/*.RSA, .DSA, or .EC found in APK.")
        }

        val certificateFactory = CertificateFactory.getInstance("X.509")
        val certificates = certificateFile
            .inputStream()
            .use { inputStream ->
                certificateFactory
                    .generateCertificates(inputStream)
                    .filterIsInstance<X509Certificate>()
            }

        signature = certificates
            .joinToString { certificate ->
                Base64
                    .getEncoder()
                    .encodeToString(certificate.encoded)
            }
    }
}
