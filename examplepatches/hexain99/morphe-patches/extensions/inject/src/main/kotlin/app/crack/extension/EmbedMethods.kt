package app.crack.extension

import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.regex.Pattern

/**
 * Text encoders that run on the device, behind [Bridge]'s embed methods: downloading an encoder
 * pack's files, and turning a text into a vector with the pack that is loaded. The encoder is `libpalace_embed.so`,
 * a tokenizer and the Tract inference engine, which only the patches that need it add to the app.
 *
 * Packs are directories under `files/crack-inject/embed/`. One pack is loaded at a time, and
 * every call that touches it holds this object's lock, so a text is never run on a pack being released.
 */
internal object EmbedMethods {
    private const val LIBRARY = "palace_embed"
    private const val ROOT = "crack-inject/embed"
    private val NAME = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._-]*")
    private const val CONNECT_TIMEOUT_MS = 30_000
    private const val READ_TIMEOUT_MS = 60_000
    private const val MAX_REDIRECTS = 5

    /** A download that is running: how far it is, and whether it was asked to stop. */
    private class Transfer {
        @Volatile
        var done = 0L

        @Volatile
        var total = -1L

        @Volatile
        var cancelled = false
    }

    private val transfers = ConcurrentHashMap<String, Transfer>()
    private var libraryLoaded: Boolean? = null

    /** The loaded encoder's address in the native library, or 0. */
    private var encoder = 0L
    private var loadedPack: String? = null

    @JvmStatic
    private external fun load(directory: String): Long

    @JvmStatic
    private external fun embed(encoder: Long, text: String): FloatArray

    @JvmStatic
    private external fun release(encoder: Long)

    /** Whether the app carries the encoder library. Loads it on the first call. */
    @Synchronized
    fun available(): Boolean {
        libraryLoaded?.let { return it }
        val loaded = try {
            System.loadLibrary(LIBRARY)
            true
        } catch (e: UnsatisfiedLinkError) {
            false
        }
        libraryLoaded = loaded
        return loaded
    }

    private fun packDirectory(pack: String) = File(File(ScriptLoader.context.filesDir, ROOT), pack)

    /**
     * Downloads [url] as the pack's file [name]. The file appears under that name only
     * once all of it has arrived with the SHA-256 [sha256], in lower-case hex; until then it
     * is `name.part`, which a failed or cancelled download deletes.
     */
    fun download(url: String, pack: String, name: String, sha256: String) {
        val key = "${name(pack)}/${name(name)}"
        val transfer = Transfer()
        if (transfers.putIfAbsent(key, transfer) != null) throw IOException("$key is already being downloaded")
        val directory = packDirectory(pack)
        val part = File(directory, "$name.part")
        try {
            directory.mkdirs()
            val connection = open(url)
            try {
                transfer.total = connection.contentLengthLong
                val digest = MessageDigest.getInstance("SHA-256")
                connection.inputStream.use { input ->
                    part.outputStream().use { output ->
                        val buffer = ByteArray(256 * 1024)
                        while (true) {
                            val n = input.read(buffer)
                            if (n == -1) break
                            if (transfer.cancelled) throw IOException("Cancelled")
                            digest.update(buffer, 0, n)
                            output.write(buffer, 0, n)
                            transfer.done += n
                        }
                    }
                }
                val hex = digest.digest().joinToString("") { "%02x".format(it) }
                if (hex != sha256) throw IOException("$key has SHA-256 $hex, not $sha256")
            } finally {
                connection.disconnect()
            }
            val file = File(directory, name)
            if (!part.renameTo(file)) throw IOException("Cannot replace $file")
        } finally {
            part.delete()
            transfers.remove(key)
        }
    }

    /** Opens an HTTPS URL, following redirects to other hosts, which HttpURLConnection does not do by itself across protocols. */
    private fun open(url: String): HttpURLConnection {
        var next = url
        var redirects = 0
        while (true) {
            val parsed = URL(next)
            if (parsed.protocol != "https") throw IOException("Not an HTTPS URL: $next")
            val connection = parsed.openConnection() as HttpURLConnection
            connection.connectTimeout = CONNECT_TIMEOUT_MS
            connection.readTimeout = READ_TIMEOUT_MS
            connection.instanceFollowRedirects = false
            val status = connection.responseCode
            if (status in 300..399 && redirects < MAX_REDIRECTS) {
                val location = connection.getHeaderField("Location")
                connection.disconnect()
                if (location == null) throw IOException("Redirect without a location from $next")
                next = URL(parsed, location).toString()
                redirects++
                continue
            }
            if (status != 200) {
                connection.disconnect()
                throw IOException("HTTP $status from $next")
            }
            return connection
        }
    }

    /** How far the download of the pack's file is, as the bytes done and the total, or null when none runs. A total of -1 is unknown. */
    fun progress(pack: String, name: String): DoubleArray? {
        val transfer = transfers["${name(pack)}/${name(name)}"] ?: return null
        return doubleArrayOf(transfer.done.toDouble(), transfer.total.toDouble())
    }

    fun cancel(pack: String, name: String) {
        transfers["${name(pack)}/${name(name)}"]?.cancelled = true
    }

    /** The names of the pack's whole files, sorted, then their sizes in bytes. */
    fun files(pack: String): Array<Any> {
        val files = packDirectory(name(pack)).listFiles { file -> file.isFile && !file.name.endsWith(".part") }.orEmpty()
        files.sort()
        return arrayOf(Array(files.size) { files[it].name }, DoubleArray(files.size) { files[it].length().toDouble() })
    }

    @Synchronized
    fun remove(pack: String) {
        name(pack)
        if (pack == loadedPack) unload()
        val directory = packDirectory(pack)
        directory.listFiles()?.forEach { it.delete() }
        directory.delete()
    }

    @Synchronized
    fun loadPack(pack: String) {
        name(pack)
        if (pack == loadedPack) return
        check(available()) { "The app has no encoder library" }
        unload()
        encoder = load(packDirectory(pack).path)
        loadedPack = pack
    }

    @Synchronized
    fun unload() {
        if (encoder != 0L) release(encoder)
        encoder = 0
        loadedPack = null
    }

    /** The text's vector by the pack, which must be the one loaded: a pack switched since gives no vector of another space. */
    @Synchronized
    fun embedText(pack: String, text: String): FloatArray {
        check(encoder != 0L && name(pack) == loadedPack) { "The pack $pack is not loaded" }
        return embed(encoder, text)
    }

    /** Checks that a value names a pack or one of its files, so it cannot point outside the packs' directory. */
    private fun name(value: String): String {
        require(NAME.matcher(value).matches()) { "Not a pack or file name: $value" }
        return value
    }
}
