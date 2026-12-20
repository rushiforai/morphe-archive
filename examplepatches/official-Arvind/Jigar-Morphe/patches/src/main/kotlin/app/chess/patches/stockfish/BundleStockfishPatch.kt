/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.chess.patches.stockfish

import app.chess.patches.shared.Constants.COMPATIBILITY_CHESS
import app.jigar.patches.universal.addMenuFlag
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.KeyStore
import java.security.MessageDigest
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.util.logging.Logger
import java.util.zip.GZIPInputStream
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

private const val STOCKFISH_URL =
    "https://github.com/official-Arvind/Jigar-Morphe/releases/download/stockfish-19-arm64/libstockfish-19-arm64.so.gz"
private const val EXPECTED_GZ_SHA256 =
    "7e6273bf76fb6649791c973a82387b9375bf4a4382b2d6e1c7f6c0e84ce941cb"
private const val EXPECTED_RAW_SHA256 =
    "86f55263b7be77139ad361fb5c69e13077abea8e83065dbaabb06ea126c0e155"

/**
 * Downloads Stockfish 19 (arm64-v8a) on demand at patch time, verifies SHA-256, caches it in the
 * temp directory, and writes lib/arm64-v8a/libstockfish.so so Chess runs full Stockfish 19 on
 * non-rooted phones with zero Termux setup while keeping the .mpp bundle tiny (~2 MB).
 *
 * Loads Android's system CA store (/apex/com.android.conscrypt/cacerts or /system/etc/security/cacerts)
 * when Morphe Manager's stripped embedded JVM has no default cacerts file.
 */
@Suppress("unused")
val bundleStockfishPatch = resourcePatch(
    name = "Bundle Stockfish 19 (Chess)",
    description = "Downloads Stockfish 19 (arm64-v8a) at patch time into lib/arm64-v8a/libstockfish.so for standalone non-root use.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHESS)
    dependsOn(menuPatch)

    val localBinaryPath by stringOption(
        key = "stockfishPath",
        default = "",
        title = "Local Stockfish binary path (optional)",
        description = "Optional local arm64-v8a Stockfish binary path for offline patching instead of downloading.",
    )

    execute {
        val log = Logger.getLogger("JigarChessStockfish")
        val target = get("lib/arm64-v8a/libstockfish.so", copy = true)
        target.parentFile?.mkdirs()

        val custom = localBinaryPath?.trim().orEmpty()
        if (custom.isNotEmpty()) {
            val localFile = File(custom)
            if (localFile.isFile && localFile.length() > 100_000L) {
                localFile.copyTo(target, overwrite = true)
                document("AndroidManifest.xml").use { it.addMenuFlag("app.jigar.menu.chessstockfish19") }
                log.info("Chess: bundled local Stockfish binary from $custom (${localFile.length()} bytes)")
                return@execute
            } else {
                log.warning("Chess: local stockfishPath not found or too small: $custom; falling back to download")
            }
        }

        val cacheDir = File(System.getProperty("java.io.tmpdir"), "jigar-stockfish-cache")
        cacheDir.mkdirs()
        val cachedRaw = File(cacheDir, "libstockfish-19-arm64.so")

        if (cachedRaw.isFile && sha256(cachedRaw).equals(EXPECTED_RAW_SHA256, ignoreCase = true)) {
            cachedRaw.copyTo(target, overwrite = true)
            document("AndroidManifest.xml").use { it.addMenuFlag("app.jigar.menu.chessstockfish19") }
            log.info("Chess: bundled cached Stockfish 19 (${cachedRaw.length()} bytes)")
            return@execute
        }

        val tempGz = File(cacheDir, "libstockfish-19-arm64.so.gz.part")
        val tempRaw = File(cacheDir, "libstockfish-19-arm64.so.part")
        try {
            log.info("Chess: downloading Stockfish 19 (arm64-v8a, ~76 MB compressed)...")
            downloadWithRedirects(STOCKFISH_URL, tempGz, buildSslSocketFactory(log))
            val gzHash = sha256(tempGz)
            check(gzHash.equals(EXPECTED_GZ_SHA256, ignoreCase = true)) {
                "Stockfish .gz SHA-256 mismatch: expected $EXPECTED_GZ_SHA256, got $gzHash"
            }

            GZIPInputStream(FileInputStream(tempGz).buffered()).use { input ->
                FileOutputStream(tempRaw).buffered().use { output ->
                    input.copyTo(output, bufferSize = 64 * 1024)
                }
            }
            val rawHash = sha256(tempRaw)
            check(rawHash.equals(EXPECTED_RAW_SHA256, ignoreCase = true)) {
                "Stockfish binary SHA-256 mismatch: expected $EXPECTED_RAW_SHA256, got $rawHash"
            }

            if (cachedRaw.exists()) cachedRaw.delete()
            if (!tempRaw.renameTo(cachedRaw)) {
                tempRaw.copyTo(cachedRaw, overwrite = true)
            }
            cachedRaw.copyTo(target, overwrite = true)
            document("AndroidManifest.xml").use { it.addMenuFlag("app.jigar.menu.chessstockfish19") }
            log.info("Chess: downloaded and bundled Stockfish 19 (${cachedRaw.length()} bytes)")
        } finally {
            tempGz.delete()
            tempRaw.delete()
        }
    }
}

private fun buildSslSocketFactory(log: Logger): SSLSocketFactory? {
    // Check if default JVM trust store already has CA certs (desktop / Termux JVM).
    try {
        val defaultTmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
        defaultTmf.init(null as KeyStore?)
        val x509 = defaultTmf.trustManagers.filterIsInstance<X509TrustManager>().firstOrNull()
        if (x509 != null && x509.acceptedIssuers.isNotEmpty()) {
            return null
        }
    } catch (_: Throwable) {
        // Morphe Manager's stripped embedded JVM has no cacerts; load Android's system CA directory.
    }

    val caDirs = listOf(
        File("/apex/com.android.conscrypt/cacerts"),
        File("/system/etc/security/cacerts"),
    )
    val dir = caDirs.firstOrNull { it.isDirectory && !it.listFiles().isNullOrEmpty() } ?: return null
    return try {
        val cf = CertificateFactory.getInstance("X.509")
        val ks = KeyStore.getInstance(KeyStore.getDefaultType()).apply { load(null, null) }
        var loaded = 0
        for (certFile in dir.listFiles().orEmpty()) {
            if (!certFile.isFile) continue
            try {
                FileInputStream(certFile).buffered().use { fis ->
                    val cert = cf.generateCertificate(fis) as? X509Certificate ?: return@use
                    ks.setCertificateEntry("android_ca_${loaded++}", cert)
                }
            } catch (_: Throwable) {
                // Skip unreadable or non-X509 entries.
            }
        }
        if (loaded == 0) return null
        val tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm()).apply { init(ks) }
        val ctx = SSLContext.getInstance("TLS").apply { init(null, tmf.trustManagers, null) }
        log.info("Chess: loaded $loaded Android system CA certs from ${dir.absolutePath}")
        ctx.socketFactory
    } catch (error: Throwable) {
        log.warning("Chess: failed loading Android system CAs from ${dir.absolutePath}: $error")
        null
    }
}

private fun downloadWithRedirects(urlString: String, outFile: File, sslFactory: SSLSocketFactory?) {
    var currentUrl = urlString
    repeat(8) {
        val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
            if (this is HttpsURLConnection && sslFactory != null) {
                sslSocketFactory = sslFactory
            }
            instanceFollowRedirects = false
            connectTimeout = 25_000
            readTimeout = 180_000
            setRequestProperty("User-Agent", "Jigar-Morphe-Patcher/1.0")
        }
        try {
            val code = conn.responseCode
            if (code in 300..399) {
                val loc = conn.getHeaderField("Location")
                    ?: error("Redirect $code missing Location header for $currentUrl")
                currentUrl = URL(URL(currentUrl), loc).toString()
            } else if (code in 200..299) {
                conn.inputStream.buffered().use { input ->
                    FileOutputStream(outFile).buffered().use { output ->
                        input.copyTo(output, bufferSize = 64 * 1024)
                    }
                }
                return
            } else {
                error("HTTP $code downloading $currentUrl")
            }
        } finally {
            conn.disconnect()
        }
    }
    error("Too many redirects downloading $urlString")
}

private fun sha256(file: File): String {
    val md = MessageDigest.getInstance("SHA-256")
    FileInputStream(file).buffered().use { input ->
        val buf = ByteArray(64 * 1024)
        while (true) {
            val n = input.read(buf)
            if (n <= 0) break
            md.update(buf, 0, n)
        }
    }
    return md.digest().joinToString("") { "%02x".format(it) }
}
