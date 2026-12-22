package app.template.patches.shared.cert

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.stringOption
import java.io.ByteArrayInputStream
import java.io.File
import java.io.InputStream
import java.security.MessageDigest
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.util.Base64
import app.morphe.patcher.apk.ApkSignatureScheme
import app.template.patches.shared.Constants.COPILOT_ORIGINAL_CERT_B64
import java.util.logging.Logger
import java.util.zip.ZipInputStream

internal var autoSha256: String? = null
    private set
internal var autoSha1: String? = null
    private set
internal var autoBase64Der: String? = null
    private set
private var autoCertSource: String? = null
private var autoCertPriority = 0

/**
 * Reset certificate globals before a patch run. Without this, a previous run's
 * extracted/preseeded certificate could leak into the next app in the same
 * patcher JVM (e.g. batch patching from Morphe Manager or tests).
 */
internal fun resetCertificateState() {
    autoSha256 = null
    autoSha1 = null
    autoBase64Der = null
    autoCertSource = null
    autoCertPriority = 0
}

private val log = Logger.getLogger("CertExtractor")
private fun ByteArray.toHex() = joinToString("") { "%02X".format(it) }
private fun certSourcePriority(source: String) = when (source) {
    "preseed" -> 30
    "provided" -> 20
    "manual" -> 15
    "installed" -> 10
    else -> 5
}

internal fun populateFromEncoded(encoded: ByteArray, source: String = "extracted") {
    val priority = certSourcePriority(source)
    if (priority < autoCertPriority) {
        log.info("Cert: keeping source=$autoCertSource over lower-priority source=$source")
        return
    }
    autoSha256    = MessageDigest.getInstance("SHA-256").digest(encoded).toHex()
    autoSha1      = MessageDigest.getInstance("SHA-1").digest(encoded).toHex()
    autoBase64Der = Base64.getEncoder().encodeToString(encoded)
    autoCertSource = source
    autoCertPriority = priority
    log.info("Cert: source=$source SHA-1=$autoSha1")
}

internal fun seedCert(base64Der: String) {
    populateFromEncoded(Base64.getDecoder().decode(base64Der), "preseed")
}

/**
 * Returns the leaf signer from a certificate chain. A chain can carry intermediates
 * whose subject is not the app's signer; the leaf is the certificate whose subject
 * is not also an issuer in the same chain (or the first entry when the shape is
 * ambiguous). This mirrors the community signature-spoof patches and keeps us from
 * reporting an intermediate CA as the app identity on rotated APKs.
 */
internal fun selectLeafCertificate(chain: List<X509Certificate>): X509Certificate? {
    if (chain.isEmpty()) return null
    val issuers = chain.mapNotNull { runCatching { it.issuerX500Principal }.getOrNull() }.toSet()
    return chain.firstOrNull { cert ->
        runCatching { cert.subjectX500Principal !in issuers }.getOrDefault(true)
    } ?: chain.first()
}

/** Pick the newest supported signing scheme, then its leaf signer. */
private fun selectPreferredCertificate(
    byScheme: Map<ApkSignatureScheme, List<X509Certificate>>,
): X509Certificate? =
    listOf(ApkSignatureScheme.V31, ApkSignatureScheme.V3, ApkSignatureScheme.V2)
        .firstNotNullOfOrNull { scheme -> byScheme[scheme]?.let(::selectLeafCertificate) }

private val SHA1_HEX = Regex("^[0-9A-Fa-f]{40}$")
private val SHA256_HEX = Regex("^[0-9A-Fa-f]{64}$")

/**
 * Applies explicit `Provide Original app certificate` manual options. Returns true
 * when any manual value was supplied; returns false when all are blank.
 *
 * Manual input must win over input-APK auto extraction: on an already re-signed or
 * rotated APK the auto path can find the wrong signer, and silently ignoring the
 * user's override was a real Runna 9.1.0 bug (verified with the v3.1 original cert).
 * When Base64 DER is supplied both digests are derived from its bytes and any
 * supplied SHA values must match it; otherwise SHA-1 is required because all current
 * consumers (GmsCore, Firebase, signature hook) use it. A lone SHA-256 without DER
 * is rejected instead of leaving a silently unusable half-filled state.
 */
internal fun applyManualCertificate(
    sha1: String?,
    sha256: String?,
    base64Der: String?,
): Boolean {
    val rawSha1 = sha1?.trim()?.takeIf { it.isNotEmpty() }
    val rawSha256 = sha256?.trim()?.takeIf { it.isNotEmpty() }
    val rawBase64 = base64Der?.trim()?.takeIf { it.isNotEmpty() }
    if (rawSha1 == null && rawSha256 == null && rawBase64 == null) return false

    if (rawSha1 != null && !SHA1_HEX.matches(rawSha1)) {
        throw PatchException("Certificate manual option: manualCertSha1 must be 40 hex characters.")
    }
    if (rawSha256 != null && !SHA256_HEX.matches(rawSha256)) {
        throw PatchException("Certificate manual option: manualCertSha256 must be 64 hex characters.")
    }

    if (rawBase64 != null) {
        val cleaned = rawBase64.filterNot { it.isWhitespace() }
        val encoded = try {
            Base64.getDecoder().decode(cleaned)
        } catch (e: IllegalArgumentException) {
            throw PatchException("Certificate manual option: manualCertBase64 is not valid Base64.")
        }
        if (encoded.isEmpty()) {
            throw PatchException("Certificate manual option: manualCertBase64 decoded to an empty certificate.")
        }
        val computedSha1 = MessageDigest.getInstance("SHA-1").digest(encoded).toHex()
        val computedSha256 = MessageDigest.getInstance("SHA-256").digest(encoded).toHex()
        if (rawSha1 != null && !computedSha1.equals(rawSha1, ignoreCase = true)) {
            throw PatchException(
                "Certificate manual option: manualCertSha1 does not match manualCertBase64.",
            )
        }
        if (rawSha256 != null && !computedSha256.equals(rawSha256, ignoreCase = true)) {
            throw PatchException(
                "Certificate manual option: manualCertSha256 does not match manualCertBase64.",
            )
        }
        populateFromEncoded(encoded, "manual")
        log.info("Using manual cert values (SHA-1/SHA-256 derived from Base64 DER)")
        return true
    }

    val chosenSha1 = rawSha1
        ?: throw PatchException(
            "Certificate manual option: manualCertSha1 is required when manualCertBase64 is not supplied.",
        )
    autoSha1 = chosenSha1.uppercase()
    autoSha256 = rawSha256?.uppercase()
    autoBase64Der = null
    autoCertSource = "manual"
    autoCertPriority = certSourcePriority("manual")
    log.info("Using manual cert SHA-1 values (no Base64 DER supplied)")
    return true
}

private fun parseCertFromStream(stream: InputStream): ByteArray? =
    CertificateFactory.getInstance("X.509").generateCertificates(stream)
        .filterIsInstance<X509Certificate>().firstOrNull()?.encoded

private fun isCertEntry(name: String) =
    name.startsWith("META-INF/") && name.substringAfterLast('.') in setOf("RSA", "DSA", "EC")

private fun certFromApkBytes(apkBytes: ByteArray): ByteArray? {
    ZipInputStream(ByteArrayInputStream(apkBytes)).use { zis ->
        while (true) {
            val entry = zis.nextEntry ?: break
            if (!entry.isDirectory && isCertEntry(entry.name)) {
                val encoded = parseCertFromStream(zis)
                if (encoded != null) return encoded
            }
        }
    }
    return null
}

/**
 * Reads a signing certificate out of the APK Signing Block.
 *
 * **Scheme order matters.** An app that has had its Play signing key **rotated** carries
 * *two* signers: the current key (APK Signature Scheme v3, used on API 33+) and the
 * rotated/legacy key (v2, kept for API 24-32). Picking the wrong one breaks anything that
 * must present the app's *current* certificate — e.g. MicroG's
 * `SPOOFED_PACKAGE_SIGNATURE` for Google sign-in, which must be the current signer
 * (verified against Fitbit, whose v3 cert is `2cc914da…` while v2 is `fa6a1988…`).
 *
 * So: prefer **v3** and only fall back to v2. Within one scheme the first signer's first
 * certificate is the signer Android uses.
 */
private fun extractFromSigningBlock(apkBytes: ByteArray): ByteArray? {
    // Scheme preference, in order of "most current signer":
    //   v3.1 (0x1b93ad61) — APK Signature Scheme v3.1, added *for* signing-key rotation:
    //      it carries the NEW key for API 33+, while v3 keeps the legacy key for 24-32.
    //      On a rotated app (e.g. Fitbit) this is the certificate Android/GMS actually
    //      present on modern devices, and therefore the one MicroG must be told to spoof.
    //   v3   (0xf05368c0) — the current signer when there is no rotation (or the legacy
    //      signer when there is) — pick the highest minSdkVersion within the scheme.
    //   v2   (0x7109871a) — older apps without v3/v3.1.
    v3SignerCert(apkBytes, 0x1b93ad61.toInt())?.let { return it }
    v3SignerCert(apkBytes, 0xf05368c0.toInt())?.let { return it }
    return certFromSigningBlockScheme(apkBytes, 0x7109871a.toInt())
}

/** Slice of the APK Signing Block value for the first pair with [wantedPairId], or null. */
private fun signingBlockPairValue(apkBytes: ByteArray, wantedPairId: Int): ByteArray? {
    val buf = java.nio.ByteBuffer.wrap(apkBytes).order(java.nio.ByteOrder.LITTLE_ENDIAN)
    var eocdOffset = -1
    for (i in apkBytes.size - 22 downTo maxOf(0, apkBytes.size - 65557)) {
        if (buf.getInt(i) == 0x06054b50.toInt()) { eocdOffset = i; break }
    }
    if (eocdOffset < 0) return null
    val blockEnd = buf.getInt(eocdOffset + 16)
    if (blockEnd < 32) return null
    val magic = byteArrayOf(0x41,0x50,0x4b,0x20,0x53,0x69,0x67,0x20,0x42,0x6c,0x6f,0x63,0x6b,0x20,0x34,0x32)
    if (!apkBytes.copyOfRange(blockEnd - 16, blockEnd).contentEquals(magic)) return null
    val blockSize = buf.getLong(blockEnd - 24)
    var pos = blockEnd - blockSize.toInt() - 8 + 8
    val pairsEnd = blockEnd - 24
    while (pos < pairsEnd - 12) {
        val pairLen = buf.getLong(pos).toInt()
        val pairId = buf.getInt(pos + 8)
        val valueStart = pos + 12
        if (pairId == wantedPairId) return apkBytes.copyOfRange(valueStart, pos + 8 + pairLen)
        if (pairLen <= 4) break
        pos = valueStart + pairLen - 4
    }
    return null
}

/**
 * Parse the APK Signature Scheme **v3** signers and return the certificate of the signer
 * with the **highest minSdkVersion** — i.e. the current signing key when Play has rotated
 * the key (older signers are kept for legacy platform ranges).
 */
private fun v3SignerCert(apkBytes: ByteArray, pairId: Int): ByteArray? {
    val value = signingBlockPairValue(apkBytes, pairId) ?: return null
    return try {
        val v = java.nio.ByteBuffer.wrap(value).order(java.nio.ByteOrder.LITTLE_ENDIAN)
        val signersLen = v.int
        val signersEnd = v.position() + signersLen
        var best: Pair<Int, ByteArray>? = null
        while (v.position() + 4 <= signersEnd) {
            val signerLen = v.int
            val signerEnd = v.position() + signerLen
            // signed data: digests, certificates, [minSdk, maxSdk, attrs]
            val signedDataLen = v.int
            val signedDataEnd = v.position() + signedDataLen
            val digestsLen = v.int
            v.position(v.position() + digestsLen)
            val certsLen = v.int
            val certsEnd = v.position() + certsLen
            val certLen = v.int
            val cert = if (certLen in 1 until value.size) {
                ByteArray(certLen).also { v.get(it) }
            } else null
            v.position(certsEnd)
            // signed data ends with minSdk(4) maxSdk(4) attrs(len-prefixed) when present
            v.position(signedDataEnd)
            // outside the signed data: minSdk(4), maxSdk(4), signatures, public key
            val minSdk = v.int
            if (cert != null && (best == null || minSdk > best!!.first)) best = minSdk to cert
            v.position(signerEnd)
            if (signerLen <= 0) break
        }
        best?.second
    } catch (_: Exception) {
        null
    }
}

private fun certFromSigningBlockScheme(apkBytes: ByteArray, wantedPairId: Int): ByteArray? {
    val buf = java.nio.ByteBuffer.wrap(apkBytes).order(java.nio.ByteOrder.LITTLE_ENDIAN)
    var eocdOffset = -1
    for (i in apkBytes.size - 22 downTo maxOf(0, apkBytes.size - 65557)) {
        if (buf.getInt(i) == 0x06054b50.toInt()) { eocdOffset = i; break }
    }
    if (eocdOffset < 0) return null
    val cdOffset = buf.getInt(eocdOffset + 16)
    val blockEnd = cdOffset
    if (blockEnd < 32) return null
    val magic = byteArrayOf(0x41,0x50,0x4b,0x20,0x53,0x69,0x67,0x20,0x42,0x6c,0x6f,0x63,0x6b,0x20,0x34,0x32)
    if (!apkBytes.copyOfRange(blockEnd - 16, blockEnd).contentEquals(magic)) return null
    val blockSize = buf.getLong(blockEnd - 24)
    val blockStart = blockEnd - blockSize.toInt() - 8
    if (blockStart < 0) return null
    var pos = blockStart + 8
    val pairsEnd = blockEnd - 24
    while (pos < pairsEnd - 12) {
        val pairLen  = buf.getLong(pos).toInt()
        val pairId   = buf.getInt(pos + 8)
        val valueStart = pos + 12
        val valueEnd   = pos + 8 + pairLen
        if (pairId == wantedPairId) {
            if (valueEnd > valueStart + 28) {
                try {
                    val v = java.nio.ByteBuffer.wrap(apkBytes, valueStart, valueEnd - valueStart)
                        .order(java.nio.ByteOrder.LITTLE_ENDIAN)
                    v.int; v.int; v.int
                    val digestsLen = v.int; v.position(v.position() + digestsLen)
                    v.int
                    val certLen = v.int
                    if (certLen > 0 && certLen < apkBytes.size) {
                        val certBytes = ByteArray(certLen); v.get(certBytes)
                        val cert = CertificateFactory.getInstance("X.509")
                            .generateCertificate(ByteArrayInputStream(certBytes)) as? X509Certificate
                        if (cert != null) return cert.encoded
                    }
                } catch (_: Exception) {}
            }
        }
        pos = valueStart + pairLen - 4
        if (pairLen <= 4) break
    }
    return null
}

internal fun extractFromFile(file: File, source: String = "extracted"): Boolean {
    val fileBytes = file.readBytes()
    var apkBytes: ByteArray? = null
    ZipInputStream(ByteArrayInputStream(fileBytes)).use { outer ->
        while (true) {
            val entry = outer.nextEntry ?: break
            if (!entry.isDirectory && (entry.name == "base.apk" || entry.name.endsWith("/base.apk"))) {
                log.info("Bundle: reading base.apk from ${file.name}")
                apkBytes = outer.readBytes(); break
            }
        }
    }
    val targetBytes = apkBytes ?: fileBytes
    extractFromSigningBlock(targetBytes)?.let { populateFromEncoded(it, source); return true }
    certFromApkBytes(targetBytes)?.let { populateFromEncoded(it, source); return true }
    return false
}

/**
 * Reads the signing certificate from the original app.
 *
 * Other patches (GmsCore, Firebase, Signature spoof) all depend on this.
 * Apply this patch together with those — no options needed if the original
 * app is still installed on your device.
 *
 * If the original app is already uninstalled or replaced, provide its path below.
 * You can also paste cert values directly if you already have them
 * (e.g. from APKMirror or apksigner).
 */
val extractApkCertificatePatch = rawResourcePatch(
    name = "Provide Original app certificate",
    description = "Automatically reads the signing certificate from the APK you are patching — " +
        "no original app installed or file provided needed. " +
        "Only fill the options below if you are patching an APK that was already re-signed " +
        "(e.g. a previously patched build): in that case point to the original APK file, " +
        "or enter the certificate manually.",
    default = false,
) {
    val originalApkPath by stringOption(
        key = "originalApkPath",
        default = null,
        title = "Path to original APK (if uninstalled)",
        description = "Full path to the original APK or .apks bundle. " +
            "Example: /sdcard/Download/Waze.apks",
        required = false,
    ) { path -> path == null || File(path).let { it.exists() && it.isFile } }

    val manualCertSha1 by stringOption(
        key = "manualCertSha1",
        default = null,
        title = "Certificate SHA-1 (manual)",
        description = "40-char hex. Found on APKMirror under app signature info.",
        required = false,
    ) { it == null || it.isBlank() || it.trim().matches(SHA1_HEX) }

    val manualCertSha256 by stringOption(
        key = "manualCertSha256",
        default = null,
        title = "Certificate SHA-256 (manual)",
        description = "64-char hex. Optional companion to SHA-1.",
        required = false,
    ) { it == null || it.isBlank() || it.trim().matches(SHA256_HEX) }

    val manualCertBase64 by stringOption(
        key = "manualCertBase64",
        default = null,
        title = "Certificate Base64 DER (manual)",
        description = "Needed only for Signature spoof patch. " +
            "Get it with: apksigner verify --print-certs original.apk",
        required = false,
    ) { it == null || it.isNotBlank() }

    execute {
        resetCertificateState()
        // Pre-seeded cert takes top priority (e.g. SpotifyCertSeedPatch)
        if (autoCertSource == "preseed") {
            log.info("Using pre-seeded cert.")
            return@execute
        }

        // Manual values are explicit user input and must override auto extraction.
        if (applyManualCertificate(manualCertSha1, manualCertSha256, manualCertBase64)) {
            return@execute
        }

        // Strategy 0a: packageMetadata.signingCertificates — Morphe parses the APK signing block
        // (v2/v3) from the input APK before any patch runs. Works for APK, APKS, APKM, XAPK —
        // Morphe extracts base.apk from split bundles before constructing the patch context.
        // Zero config, zero file I/O, zero reflection. Most reliable source.
        try {
            val byScheme = packageMetadata.signingCertificates
            // Prefer the newest signature scheme. On an app whose Play signing key was
            // **rotated** (Fitbit, and any app that used Play App Signing rotation), the
            // legacy key lives in v2/v3 for API 24-32 while the CURRENT key lives in
            // **v3.1** for API 33+. Everything that must present the app's *current*
            // certificate — MicroG's SPOOFED_PACKAGE_SIGNATURE for Google sign-in in
            // particular — needs v3.1, so scheme order matters here.
            val cert = selectPreferredCertificate(byScheme)
            if (cert != null) {
                populateFromEncoded(cert.encoded, "input-apk-signing-block")
                log.info("Cert auto-extracted from input APK signing block (preferred scheme)")
                return@execute
            }
        } catch (e: Exception) {
            log.info("packageMetadata signing block strategy skipped: ${e.message}")
        }

        // Strategy 0b: META-INF v1 signature — fallback for APKs signed only with JAR/v1 scheme.
        // get() operates on base.apk content so works for all split formats too.
        try {
            val metaInfDir = get("META-INF", copy = false)
            val certFile = metaInfDir.listFiles()
                ?.firstOrNull { it.isFile && isCertEntry("META-INF/${it.name}") }
            if (certFile != null) {
                certFile.inputStream().use { parseCertFromStream(it) }?.let { encoded ->
                    populateFromEncoded(encoded, "input-apk-v1")
                    log.info("Cert auto-extracted from input APK META-INF/${certFile.name} (v1)")
                    return@execute
                }
            }
        } catch (e: Exception) {
            log.info("Input APK META-INF strategy skipped: ${e.message}")
        }

        // Known-certificate fallback for the Microsoft Copilot split base: its v3-only
        // signing block is not surfaced by the raw-resource package metadata on desktop
        // and it carries no v1 META-INF certificate. The package name + pinned original
        // Microsoft cert lets signature spoofing and MSAL login work with zero options.
        if (packageMetadata.packageName == "com.microsoft.office.officehubrow") {
            populateFromEncoded(Base64.getDecoder().decode(COPILOT_ORIGINAL_CERT_B64), "known")
            log.info("Cert auto-populated from pinned Copilot original certificate")
            return@execute
        }

        val path = originalApkPath
        if (!path.isNullOrBlank()) {
            val file = File(path)
            if (!file.exists()) {
                log.warning("File not found: $path")
            } else {
                log.info("Reading cert from provided path: ${file.name}")
                if (extractFromFile(file, "provided")) return@execute
            }
        }
        // Strategy 1: installed app sourceDir
        try {
            val manifestText = get("AndroidManifest.xml").readText()
            val pkgName = Regex("""package="([^"]+)"""").find(manifestText)?.groupValues?.get(1)
                ?: throw Exception("pkg not found")
            val ctx = Class.forName("android.app.ActivityThread")
                .getDeclaredMethod("currentApplication").apply { isAccessible = true }
                .invoke(null) ?: throw Exception("null ctx")
            val pm = ctx.javaClass.getMethod("getPackageManager").invoke(ctx)
                ?: throw Exception("null pm")
            val pkgInfo = pm.javaClass
                .getMethod("getPackageInfo", String::class.java, Int::class.java)
                .invoke(pm, pkgName, 0) ?: throw Exception("null pkgInfo")
            val appInfo = try {
                pkgInfo.javaClass.getMethod("getApplicationInfo").invoke(pkgInfo)
            } catch (_: Exception) { pkgInfo.javaClass.getField("applicationInfo").get(pkgInfo) }
                ?: throw Exception("null appInfo")
            val sourceDir = try {
                appInfo.javaClass.getMethod("getSourceDir").invoke(appInfo)
            } catch (_: Exception) { appInfo.javaClass.getField("sourceDir").get(appInfo) }
                as? String ?: throw Exception("null sourceDir")
            log.info("Reading cert from installed app: $sourceDir")
            if (extractFromFile(File(sourceDir), "installed")) return@execute
        } catch (e: Exception) {
            log.info("Installed app strategy failed: ${e.message}")
        }
        log.warning("No cert found. Provide original APK path or manual cert values.")
    }
}
