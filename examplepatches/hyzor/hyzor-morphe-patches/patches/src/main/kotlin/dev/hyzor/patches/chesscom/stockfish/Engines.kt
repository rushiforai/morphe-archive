package dev.hyzor.patches.chesscom.stockfish

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourceFile
import java.io.BufferedInputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URI
import java.net.URISyntaxException
import java.net.URL
import java.security.DigestInputStream
import java.security.DigestOutputStream
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import java.security.cert.Certificate
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import java.util.logging.Logger
import java.util.zip.GZIPInputStream
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLPeerUnverifiedException
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

/** One Android ABI's Stockfish 19 build, and where its bytes come from. */
internal class Build(
    /** The ABI folder Android extracts it from, e.g. `arm64-v8a`. */
    val abi: String,
    val url: String,
    /** The published SHA-256 of the archive at [url]. */
    val archiveSha256: String,
    /** The engine's path inside that archive. */
    val member: String,
    val sha256: String,
)

/**
 * Stockfish 19 for the app's native ABIs. The engine is downloaded while patching instead of
 * being carried by the bundle, and both the archive and the engine in it are checked against
 * their published SHA-256.
 *
 * Upstream publishes Android builds for arm64-v8a and armeabi-v7a only. The x86_64 build here is
 * made from the same release's source with NDK r27c and published as this project's own release
 * asset; docs/apps/chess-com.md has the exact commands, so it can be rebuilt and re-published.
 */
internal object Engines {
    private val ARM64_V8A = Build(
        abi = "arm64-v8a",
        url = "https://github.com/official-stockfish/Stockfish/releases/download/sf_19/" +
            "stockfish-android-arm64-universal.tar.gz",
        archiveSha256 = "ebb24051aa4a222b4daaf049b882ecf1163d370c128fe02316602643f4d5e426",
        member = "stockfish/stockfish-android-arm64-universal",
        sha256 = "ffd8fc2004d3d19f9fdab95d84c92709aea92e8d3af405eda0b281b23cf1daf8",
    )

    /** The only 32-bit ARM build upstream publishes: NEON is assumed, and there is no non-NEON one. */
    private val ARMEABI_V7A = Build(
        abi = "armeabi-v7a",
        url = "https://github.com/official-stockfish/Stockfish/releases/download/sf_19/" +
            "stockfish-android-armv7-neon.tar.gz",
        archiveSha256 = "47c34963f1cdf4a6af34c1b5294f7a4e2679b3eb52698c324855af2c6486024b",
        member = "stockfish/stockfish-android-armv7-neon",
        sha256 = "993a3e8bce85a503abc900056019691057a83e13ae92c1a2cbb089b9680593f3",
    )

    private val X86_64 = Build(
        abi = "x86_64",
        url = "https://github.com/hyzor/hyzor-morphe-patches/releases/download/chess-engines/" +
            "stockfish-19-android-x86_64.tar.gz",
        archiveSha256 = "629d015285b3bb5b99e5354c0f19b19a8337cba9143b8147ed04ae7379a13d87",
        member = "stockfish/stockfish-android-x86_64",
        sha256 = "6c57c1e564b4bf87ef94c75bea888a6455680870c62eb9c5c32f7e0bd748a1e7",
    )

    private val BUILDS = listOf(ARM64_V8A, ARMEABI_V7A, X86_64)

    /** The ABIs Stockfish 19 is published for. */
    val abis: Set<String>
        get() = BUILDS.mapTo(LinkedHashSet()) { it.abi }

    /** The ABIs of the app's own native libraries, from its `lib/` archive entries. */
    fun abisIn(entries: List<String>): Set<String> =
        entries.mapTo(LinkedHashSet()) { it.removePrefix("lib/").substringBefore('/') }

    /**
     * The engine ABIs for the Automatic option: the ABI Android extracts for the app on this
     * device when patching on Android; off-device, where the target device is unknown, every
     * supported ABI the app carries (or the single one an arm64-only build/--striplibs leaves).
     */
    fun automaticAbis(nativeAbis: Collection<String>): Set<String> {
        val inApp = abis.filter { it in nativeAbis }
        if (inApp.isEmpty()) throw PatchException(noBuild(nativeAbis))
        val device = deviceAbis()
        if (device.isEmpty()) {
            if (inApp.size > 1) {
                logger.info(
                    "Stockfish engine build: automatic off-device, writing every ABI the app carries " +
                        "(${inApp.joinToString(", ")})",
                )
            }
            return inApp.toSet()
        }
        // Android installs the app with the first device ABI the app ships and extracts only that
        // lib folder, so the engine has to be for that ABI, even when another supported one exists.
        val primary = device.firstOrNull { it in nativeAbis }
            ?: throw PatchException(
                "Stockfish 19 cannot pick an engine for this device: the app carries native code for " +
                    "${nativeAbis.sorted().joinToString(", ")} and the device runs " +
                    "${device.joinToString(", ")}. Pick an Engine build for another device, or leave " +
                    "out Stockfish analysis.",
            )
        if (primary !in abis) {
            throw PatchException(
                "Stockfish 19 has no build for the ABI Android extracts for this app on this device: " +
                    "it extracts $primary (the app carries ${nativeAbis.sorted().joinToString(", ")}; " +
                    "the device runs ${device.joinToString(", ")}), and engines are built for " +
                    "${abis.joinToString(", ")}. Leave out Stockfish analysis, or patch for a device " +
                    "whose app ABI has an engine.",
            )
        }
        logger.info("Stockfish engine build: automatic -> $primary (device ABIs: ${device.joinToString(", ")})")
        return setOf(primary)
    }

    /**
     * The ABIs this process's device runs, most preferred first. Read from Android's
     * `Build.SUPPORTED_ABIS` on the phone (Morphe Manager), with Android property lookups as a
     * fallback for a JVM that cannot see `android.os.Build`; empty on a desktop patcher, where the
     * target device is not the machine doing the patching.
     */
    private fun deviceAbis(): List<String> {
        val fromBuild = runCatching {
            val build = Class.forName("android.os.Build")
            val field = build.getField("SUPPORTED_ABIS").get(null) as? Array<*>
            field?.mapNotNull { it as? String }?.filter { it.isNotBlank() }.orEmpty()
        }.getOrDefault(emptyList())
        if (fromBuild.isNotEmpty()) return fromBuild

        val androidHost = isAndroidRuntime() ||
            File("/system/build.prop").isFile || File("/system/bin/getprop").canExecute()
        if (!androidHost) return emptyList()

        val fromProperties = listOf("ro.product.cpu.abilist", "ro.product.cpu.abi", "ro.product.cpu.abi2")
            .firstNotNullOfOrNull { name -> androidPropertyAbis(name).takeIf { it.isNotEmpty() } }
            .orEmpty()
        if (fromProperties.isNotEmpty()) return fromProperties
        return when (System.getProperty("os.arch").orEmpty().lowercase()) {
            "aarch64", "arm64" -> listOf("arm64-v8a")
            "armv7l", "armv8l", "arm" -> listOf("armeabi-v7a")
            "x86_64", "amd64" -> listOf("x86_64")
            "x86", "i386", "i686" -> listOf("x86")
            else -> emptyList()
        }
    }

    private fun isAndroidRuntime(): Boolean {
        val vm = System.getProperty("java.vm.name").orEmpty()
        val runtime = System.getProperty("java.runtime.name").orEmpty()
        return vm.contains("Dalvik", ignoreCase = true) || runtime.contains("Android", ignoreCase = true)
    }

    private fun androidPropertyAbis(name: String): List<String> {
        val value = System.getProperty(name)?.takeIf { it.isNotBlank() } ?: getprop(name) ?: return emptyList()
        return value.split(',').map { it.trim() }.filter { it.isNotEmpty() }
    }

    private fun getprop(name: String): String? {
        val executable = File("/system/bin/getprop")
        if (!executable.canExecute()) return null
        return runCatching {
            val process = ProcessBuilder(executable.path, name).redirectErrorStream(true).start()
            try {
                if (!process.waitFor(2, TimeUnit.SECONDS)) return@runCatching null
                process.inputStream.bufferedReader().use { it.readLine() }
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
            } finally {
                process.destroy()
                process.inputStream.close()
                process.errorStream.close()
                process.outputStream.close()
            }
        }.getOrNull()
    }

    /**
     * Writes each of [abis]'s engine into the app's `lib/<abi>/libstockfish.so`, the folder Android
     * extracts a native library from before the app may run it. [nativeAbis] is what the app itself
     * ships, so a failure can say which ABIs it has.
     *
     * [archive] is a Stockfish archive downloaded by hand, used for the ABI whose bytes it holds.
     * That is the way in for a patcher that cannot make the download, for example one whose
     * certificate store is empty.
     */
    fun install(abis: Collection<String>, nativeAbis: Collection<String>, archive: File?) {
        val builds = BUILDS.filter { it.abi in abis }
        if (builds.isEmpty()) throw PatchException(noBuild(nativeAbis))
        val supplied = archive?.takeIf { it.isFile }?.let { file -> file to sha256(file) }
        for (build in builds) {
            val engine = File(System.getProperty("java.io.tmpdir"), "morphe-stockfish-19-${build.sha256.take(16)}")
            if (!engine.isFile || sha256(engine) != build.sha256) {
                if (supplied != null && supplied.second == build.archiveSha256) {
                    logger.info("Taking Stockfish 19 (${build.abi}) from ${supplied.first.name}")
                    supplied.first.inputStream().use { unpack(it, build, engine) }
                } else {
                    download(build, engine)
                }
            }
            val target = resourceFile("lib/${build.abi}/libstockfish.so")
            target.parentFile.mkdirs()
            engine.copyTo(target, overwrite = true)
            logger.info("Stockfish 19 (${build.abi}) written to lib/${build.abi}/libstockfish.so")
        }
    }

    /** What to say when the app has no ABI a build is published for. */
    private fun noBuild(nativeAbis: Collection<String>): String {
        val has = if (nativeAbis.isEmpty()) {
            "no native libraries"
        } else {
            "the native ABIs " + nativeAbis.sorted().joinToString(", ")
        }
        return "Stockfish 19 has no build for this app: it has $has, and engines are built for " +
            "${abis.joinToString(", ")}. Leave out Stockfish analysis, or patch a build of the app " +
            "that carries one of those ABI folders."
    }

    /** The pauses before the second and third tries: a connection that fails often works the next time. */
    private val RETRY_PAUSES_MS = longArrayOf(5_000, 15_000)
    private const val CONNECT_TIMEOUT_MS = 45_000
    private const val READ_TIMEOUT_MS = 60_000
    private const val GITHUB = "github.com"
    private const val BUFFER = 64 * 1024

    private val logger = Logger.getLogger("Stockfish analysis")

    /** Downloads [build] into [engine], trying again after a failure; the last failure says what to check. */
    private fun download(build: Build, engine: File) {
        for (attempt in 0..RETRY_PAUSES_MS.size) {
            try {
                downloadOnce(build, engine)
                return
            } catch (e: IOException) {
                if (attempt == RETRY_PAUSES_MS.size) throw PatchException(failure(build, e), e)
                val pause = RETRY_PAUSES_MS[attempt]
                logger.warning(
                    "Stockfish 19 (${build.abi}) download failed (${describe(e)}), trying again in ${pause / 1000} s",
                )
                Thread.sleep(pause)
            }
        }
    }

    private fun downloadOnce(build: Build, engine: File) {
        try {
            transfer(build, engine, Trust.JAVA)
        } catch (e: IOException) {
            // A JVM with no trust anchors cannot authenticate anything over HTTPS, which is a broken
            // key store in the app doing the patching rather than a blocked network, and without this
            // retry the engine can never be fetched on such a device.
            if (!trustStoreEmpty(e)) throw e
            downloadWithoutTrustStore(build, engine)
        }
    }

    /**
     * Fetches [build] again for a patcher whose Java has no certificates of its own. Android keeps
     * its own copy, and those are used first: the same check as everywhere else, from a store that
     * does exist on the device. Only when they can't be read — or the server can't be authenticated
     * with them either, a TLS-terminating proxy for one — is the check dropped. The archive and the
     * engine are pinned by SHA-256 either way, so a connection that cannot be authenticated still
     * cannot deliver anything but the published bytes.
     */
    private fun downloadWithoutTrustStore(build: Build, engine: File) {
        val android = androidTls()
        if (android != null) {
            try {
                transfer(build, engine, Trust(android, checkHost = true))
                return
            } catch (e: IOException) {
                // Anything but an authentication failure is a network one, so it belongs to the
                // ordinary retry in download(), which tries this checked path again with pauses.
                if (!cannotAuthenticate(e)) throw e
                logger.warning(
                    "$GITHUB can't be checked with Android's certificates either (${describe(e)}), so the " +
                        "download is retried without a certificate check",
                )
            }
        }
        logger.warning(
            "This patcher's Java has no certificates of its own" +
                (if (android == null) " and Android's can't be read" else "") +
                ", so $GITHUB cannot be authenticated: downloading Stockfish 19 (${build.abi}) without the " +
                "certificate check. The archive is still compared with its SHA-256, so only the published " +
                "bytes are accepted.",
        )
        transfer(build, engine, Trust(uncheckedTls(), checkHost = false))
    }

    /**
     * How a connection checks its server: with the patcher's own certificates ([JAVA], the default),
     * with a store built from Android's, or with no check at all, which only
     * [downloadWithoutTrustStore] does and only after the first two are impossible.
     */
    private class Trust(val socketFactory: SSLSocketFactory?, val checkHost: Boolean) {
        companion object {
            /** The JVM's own TLS: its default trust store, and host name checks. */
            val JAVA = Trust(socketFactory = null, checkHost = true)
        }
    }

    /** Where Android keeps its certificates: the updatable ones since Android 14, the system's before. */
    private val ANDROID_CERTIFICATES =
        listOf("/apex/com.android.conscrypt/cacerts", "/system/etc/security/cacerts")

    /**
     * A TLS factory that checks servers against Android's own certificates, or null when this patcher
     * isn't on Android and the two certificate folders don't exist, or none in them can be read.
     */
    private fun androidTls(): SSLSocketFactory? {
        val reader = try {
            CertificateFactory.getInstance("X.509")
        } catch (e: GeneralSecurityException) {
            return null
        }
        for (dir in ANDROID_CERTIFICATES) {
            val certificates = File(dir).listFiles().orEmpty()
                .mapNotNull { file -> certificate(reader, file)?.let { file.name to it } }
            if (certificates.isEmpty()) continue
            try {
                val store = KeyStore.getInstance(KeyStore.getDefaultType()).apply { load(null, null) }
                for ((name, certificate) in certificates) store.setCertificateEntry(name, certificate)
                val trust = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
                trust.init(store)
                val context = SSLContext.getInstance("TLS")
                context.init(null, trust.trustManagers, SecureRandom())
                logger.info(
                    "This patcher's Java has no certificates of its own, so Android's are used " +
                        "(${certificates.size} from $dir)",
                )
                return context.socketFactory
            } catch (e: GeneralSecurityException) {
                logger.warning("Android's certificates in $dir can't be used (${describe(e)})")
            } catch (e: IOException) {
                logger.warning("Android's certificates in $dir can't be read (${describe(e)})")
            }
        }
        return null
    }

    /** The certificate in [file], or null when it isn't one. */
    private fun certificate(reader: CertificateFactory, file: File): Certificate? = try {
        file.inputStream().use { reader.generateCertificate(it) }
    } catch (e: GeneralSecurityException) {
        null
    } catch (e: IOException) {
        null
    }

    private fun transfer(build: Build, engine: File, trust: Trust) {
        val connection = open(build, trust)
        try {
            unpack(connection.inputStream, build, engine)
        } finally {
            connection.disconnect()
        }
    }

    /**
     * Streams the archive (never holding it in memory, as Morphe Manager patches on a phone),
     * unpacks the engine from it and checks the archive and the engine against their SHA-256.
     */
    private fun unpack(source: InputStream, build: Build, engine: File) {
        val partial = File(engine.path + ".part")
        try {
            val archiveDigest = MessageDigest.getInstance("SHA-256")
            val engineDigest = MessageDigest.getInstance("SHA-256")
            val found = DigestInputStream(BufferedInputStream(source, BUFFER), archiveDigest).use { raw ->
                val gzip = GZIPInputStream(raw, BUFFER)
                val copied = Tar(gzip).copy(build.member) { member ->
                    DigestOutputStream(partial.outputStream().buffered(BUFFER), engineDigest)
                        .use { member.copyTo(it, BUFFER) }
                }
                // The archive's checksum is over every byte of it, not just the part Stockfish is in.
                drain(gzip)
                drain(raw)
                copied
            }
            val archive = hex(archiveDigest.digest())
            if (archive != build.archiveSha256) {
                throw PatchException(
                    "The Stockfish 19 archive for ${build.abi} does not match its published SHA-256 " +
                        "($archive instead of ${build.archiveSha256}). Patch again; if it keeps happening, " +
                        "something changed the download.",
                )
            }
            if (!found) {
                throw PatchException("The Stockfish 19 archive for ${build.abi} has no ${build.member}.")
            }
            val unpacked = hex(engineDigest.digest())
            if (unpacked != build.sha256) {
                throw PatchException(
                    "Stockfish 19 for ${build.abi} from the archive does not match its SHA-256 " +
                        "($unpacked instead of ${build.sha256}).",
                )
            }
            if (!partial.renameTo(engine)) partial.copyTo(engine, overwrite = true)
        } finally {
            partial.delete()
        }
    }

    /**
     * The archive's connection. GitHub answers with a redirect to its download server; it is
     * followed here rather than by the connection, so a failure can say which of the two didn't answer.
     */
    private fun open(build: Build, trust: Trust): HttpURLConnection {
        var url = try {
            URI(build.url).toURL()
        } catch (e: URISyntaxException) {
            throw IOException("Invalid Stockfish URL ${build.url}", e)
        } catch (e: IllegalArgumentException) {
            throw IOException("Invalid Stockfish URL ${build.url}", e)
        }
        repeat(5) {
            val connection = connect(url, trust)
            val code = try {
                connection.responseCode
            } catch (e: IOException) {
                connection.disconnect()
                throw Unanswered(url.host, e)
            }
            if (code == HttpURLConnection.HTTP_OK) return connection
            val location = connection.getHeaderField("Location")
            connection.disconnect()
            if (code !in 300..399 || location == null) throw IOException("${url.host} answered $code")
            url = try {
                url.toURI().resolve(location).toURL()
            } catch (e: URISyntaxException) {
                throw IOException("${url.host} sent an invalid redirect '$location'", e)
            } catch (e: IllegalArgumentException) {
                throw IOException("${url.host} sent an invalid redirect '$location'", e)
            }
            if (url.protocol != "https") throw IOException("${url.host} sent the download to ${url.protocol}")
        }
        throw IOException("Too many redirects from ${build.url}")
    }

    /** [url]'s connection, checking its server as [trust] says. */
    private fun connect(url: URL, trust: Trust): HttpURLConnection {
        val connection = (url.openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = false
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
        }
        val factory = trust.socketFactory ?: return connection
        (connection as HttpsURLConnection).apply {
            sslSocketFactory = factory
            if (!trust.checkHost) hostnameVerifier = HostnameVerifier { _, _ -> true }
        }
        return connection
    }

    /**
     * A TLS factory that accepts any certificate, for a patcher whose Java and Android stores both
     * can't be used. Accepting any certificate is only sound because the payload it carries is
     * pinned by SHA-256 above it; the alternative is such a patcher never getting the engine at all.
     */
    private fun uncheckedTls(): SSLSocketFactory = try {
        SSLContext.getInstance("TLS").apply { init(null, arrayOf(TrustAnything), SecureRandom()) }.socketFactory
    } catch (e: GeneralSecurityException) {
        // A runtime without a usable TLS provider is a third failure mode of its own: say which,
        // rather than reporting a network error for it.
        throw PatchException(
            "This patcher's certificate store is empty and it cannot open an unchecked TLS " +
                "connection either (${e.javaClass.simpleName}: ${e.message}), so Stockfish 19 cannot be " +
                "downloaded here. Patch on a computer with Morphe Desktop or the Morphe CLI, or hand an " +
                "archive to the \"Downloaded Stockfish archive\" option.",
            e,
        )
    }

    /**
     * The trust manager of [uncheckedTls]'s context. Accepting any certificate is only sound
     * because the payload it carries is pinned by SHA-256 above it; the alternative is a patcher
     * with an empty key store never getting the engine at all.
     */
    private object TrustAnything : X509TrustManager {
        override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit

        override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit

        override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
    }

    /** A server that couldn't be reached. */
    private class Unanswered(val host: String, cause: IOException) : IOException(cause.message, cause)

    /** "SocketTimeoutException: Connect timed out": an exception's message alone can be just a host. */
    private fun describe(e: Throwable): String {
        val cause = if (e is Unanswered) e.cause ?: e else e
        return "${cause.javaClass.simpleName}: ${cause.message}"
    }

    /**
     * Whether the failure is the Android-certificate retry being refused rather than a network one:
     * a rejected certificate chain or a host name that doesn't match, which a TLS-terminating proxy
     * causes, for one. A handshake that fails for a transport reason — the remote end dropping it,
     * for one — is a network failure like any other and keeps the checks, so download() retries
     * them with pauses.
     */
    private fun cannotAuthenticate(e: Throwable): Boolean {
        var cause: Throwable? = e
        repeat(20) {
            val current = cause ?: return false
            if (current is CertificateException || current is SSLPeerUnverifiedException) return true
            // The JDK's certificate-path builder reports a rejected chain through a
            // GeneralSecurityException of its own (SunCertPathBuilderException), not a public
            // certificate one, so the class name catches it on the other JDKs too.
            if (current.javaClass.name.contains("CertPath")) return true
            cause = current.cause
        }
        return false
    }

    /**
     * Whether the failure is a patcher with no trusted certificates rather than a network one: the
     * PKIX validator throws when its trust anchors are empty, which is a broken or missing key store
     * in the app doing the patching (Morphe Manager on some ROMs, for one), not a blocked connection.
     */
    private fun trustStoreEmpty(e: Throwable): Boolean {
        var cause: Throwable? = e
        repeat(20) {
            val current = cause ?: return false
            if (current is java.security.InvalidAlgorithmParameterException &&
                current.message?.contains("trustAnchors") == true
            ) {
                return true
            }
            cause = current.cause
        }
        return false
    }

    private fun failure(build: Build, e: IOException): String {
        val start = "Couldn't download Stockfish 19 for ${build.abi} (${RETRY_PAUSES_MS.size + 1} tries)"
        val end = "then patch again, or leave out Stockfish analysis."
        val archive = " A stockfish archive downloaded on another device can be handed to the patch's " +
            "\"Downloaded Stockfish archive\" option instead."
        return when (val host = (e as? Unanswered)?.host) {
            null -> "$start: ${describe(e)}. Check the internet connection, $end$archive"
            GITHUB -> "$start: $GITHUB didn't answer (${describe(e)}). Check the internet connection and that " +
                "no VPN, DNS or ad blocker or firewall blocks $GITHUB, $end$archive"
            else -> "$start: $GITHUB answered, but its download server $host didn't (${describe(e)}). " +
                "Something on this device or network is likely blocking that server, such as a VPN, a DNS " +
                "or ad blocker or a firewall. Check that ${build.url} downloads in the browser, $end$archive"
        }
    }

    private fun drain(input: InputStream) {
        val buffer = ByteArray(BUFFER)
        while (input.read(buffer) >= 0) {
            // Read to the end so the digest covers every byte; the bytes themselves are not used.
        }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(BUFFER)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                digest.update(buffer, 0, n)
            }
        }
        return hex(digest.digest())
    }

    private fun hex(bytes: ByteArray): String {
        val digits = "0123456789abcdef"
        val out = StringBuilder(bytes.size * 2)
        for (byte in bytes) {
            val value = byte.toInt() and 0xFF
            out.append(digits[value shr 4]).append(digits[value and 0xF])
        }
        return out.toString()
    }

    /** Just enough of the tar format (ustar headers, GNU long names) to stream one file out of an archive. */
    private class Tar(private val input: InputStream) {
        private val header = ByteArray(BLOCK)

        /** Hands [name]'s contents to [write]; false when the archive ends without it. */
        fun copy(name: String, write: (InputStream) -> Unit): Boolean {
            var longName: String? = null
            while (readFully(header)) {
                if (header.all { it == 0.toByte() }) return false
                val size = size()
                val type = header[156].toInt().toChar()
                val entry = longName ?: name()
                longName = null
                when {
                    type == 'L' -> {
                        // The archive is read before its SHA-256 is known, so the two places the
                        // reader allocates or writes are bounded: a connection that cannot be
                        // authenticated (see downloadOnce) must not be able to exhaust the patcher.
                        if (size > MAX_LONG_NAME) malformed("a $size-byte file name")
                        val bytes = ByteArray(size.toInt())
                        if (!readFully(bytes)) return false
                        longName = String(bytes, Charsets.UTF_8).trimEnd('\u0000')
                        skip(padding(size))
                    }
                    (type == '0' || type == '\u0000') && entry == name -> {
                        if (size > MAX_MEMBER) malformed("$name as $size bytes")
                        val member = Bounded(input, size)
                        write(member)
                        skip(member.left + padding(size))
                        return true
                    }
                    else -> skip(size + padding(size))
                }
            }
            return false
        }

        private fun malformed(what: String): Nothing = throw PatchException(
            "The Stockfish 19 archive is malformed: it declares $what. Patch again, and if it keeps " +
                "happening, something between this device and GitHub is changing the download.",
        )

        private fun name(): String {
            val name = text(0, 100)
            val prefix = if (String(header, 257, 5, Charsets.US_ASCII) == "ustar") text(345, 155) else ""
            return if (prefix.isEmpty()) name else "$prefix/$name"
        }

        private fun text(offset: Int, length: Int): String {
            var end = offset
            while (end < offset + length && header[end] != 0.toByte()) end++
            return String(header, offset, end - offset, Charsets.UTF_8)
        }

        /** The size field: octal digits, or big-endian binary when its top bit is set. */
        private fun size(): Long {
            if (header[124].toInt() and 0x80 != 0) {
                var value = 0L
                for (i in 125 until 136) value = (value shl 8) or (header[i].toLong() and 0xFF)
                return value
            }
            return text(124, 12).trim().ifEmpty { "0" }.toLong(8)
        }

        private fun padding(size: Long) = (BLOCK - size % BLOCK) % BLOCK

        private fun readFully(buffer: ByteArray): Boolean {
            var read = 0
            while (read < buffer.size) {
                val n = input.read(buffer, read, buffer.size - read)
                if (n < 0) return false
                read += n
            }
            return true
        }

        private fun skip(count: Long) {
            var left = count
            val buffer = ByteArray(BLOCK)
            while (left > 0) {
                val n = input.read(buffer, 0, minOf(left, BLOCK.toLong()).toInt())
                if (n < 0) throw IOException("The Stockfish archive ends early")
                left -= n
            }
        }

        /** [size] bytes of the archive, then the end. */
        private class Bounded(private val input: InputStream, size: Long) : InputStream() {
            var left = size
                private set

            override fun read(): Int {
                if (left <= 0) return -1
                val b = input.read()
                if (b >= 0) left--
                return b
            }

            override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
                if (left <= 0) return -1
                val n = input.read(buffer, offset, minOf(length.toLong(), left).toInt())
                if (n > 0) left -= n
                return n
            }
        }

        private companion object {
            const val BLOCK = 512

            /** A tar name longer than this is not an entry; the engine itself is 100,695,968 bytes. */
            const val MAX_LONG_NAME = 4 * 1024L
            const val MAX_MEMBER = 128L * 1024 * 1024
        }
    }
}
