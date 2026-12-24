package app.crack.extension

import android.util.Log
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.regex.Pattern

/**
 * Palace plugins the user installed in the app from a URL, kept in
 * `files/crack-inject/url-plugins/`:
 *
 * - `index.json`, the only record of what is installed:
 *   `{ "plugins": [{ "id", "sha256", "enabled", ... }] }`. The plugin manager, a Palace
 *   plugin, writes it; this object only reads it.
 * - `<id>/<sha256>.hbc`, a plugin's Hermes bytecode, named by its SHA-256.
 *
 * [ScriptLoader] runs every enabled plugin of the index before Crack's bundle. The plugin
 * manager reaches the rest through [Bridge]:
 *
 * - `pluginStatus()`: `{ bytecodeVersion }`, the Hermes bytecode version this app runs.
 * - `downloadPlugin(url, sha256, id)`: downloads a plugin and keeps it only when it has
 *   that SHA-256 and is bytecode of this app's version. Answers its size.
 * - `runPlugin(id)`: runs the plugin the index names in the running app.
 */
internal object UrlPlugins {
    private const val TAG = "CrackInject"
    private const val DIRECTORY = "crack-inject/url-plugins"
    private val ID = Pattern.compile("[a-z0-9][a-z0-9-]{0,63}")
    private val SHA256 = Pattern.compile("[0-9a-f]{64}")

    /** The first eight bytes of Hermes bytecode, as a little-endian number. */
    private const val HERMES_MAGIC = 0x1F1903C103BC1FC6L

    /** The magic number, the version, the source hash, and the file's length. */
    private const val HEADER_BYTES = 36
    private const val MAX_BYTES = 16 shl 20
    private const val TIMEOUT_MS = 20_000

    /** Runs the plugin the index names in the running app. */
    fun run(id: String) {
        val file = installed(id)
        check(file)
        ScriptLoader.runNow(file)
    }

    /** The files of the enabled plugins, in the index's order. A plugin that cannot run is skipped. */
    fun enabled(): List<File> {
        val files = ArrayList<File>()
        val index = File(directory(), "index.json")
        if (!index.isFile) return files
        try {
            for (plugin in readIndex(index)) {
                if (!plugin.enabled) continue
                try {
                    val file = file(plugin.id, plugin.sha256)
                    check(file)
                    files.add(file)
                } catch (e: Exception) {
                    Log.e(TAG, "Skipping URL plugin ${plugin.id}", e)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Cannot read $index", e)
        }
        return files
    }

    /** The file of the plugin as the index names it, enabled or not. */
    private fun installed(id: String): File {
        val plugin = readIndex(File(directory(), "index.json")).find { it.id == id }
            ?: throw IllegalArgumentException("No URL plugin $id")
        return file(id, plugin.sha256)
    }

    private class Installed(val id: String, val sha256: String, val enabled: Boolean)

    /**
     * The index's plugins, read as the plugin manager reads them (`installedSchema` in its
     * `manager.ts`): an entry without a string ID and hash is left out, and only `true` enables a
     * plugin. `getString` and `optBoolean` would convert values of other types.
     */
    private fun readIndex(index: File): List<Installed> {
        val plugins = JSONObject(index.readText()).getJSONArray("plugins")
        val installed = ArrayList<Installed>()
        for (i in 0 until plugins.length()) {
            val plugin = plugins.optJSONObject(i)
            val id = plugin?.opt("id") as? String
            val sha256 = plugin?.opt("sha256") as? String
            if (id == null || sha256 == null) {
                Log.w(TAG, "Skipping malformed entry $i of $index")
                continue
            }
            installed.add(Installed(id, sha256, plugin.opt("enabled") == true))
        }
        return installed
    }

    fun download(url: String, sha256: String, id: String): Int {
        require(url.startsWith("https://")) { "Not an https URL: $url" }
        val file = file(id, sha256)
        val directory = file.parentFile!!
        directory.mkdirs()
        // A temporary file, so a download that is cut off or fails a check never has the plugin's name.
        val temp = File(directory, "${file.name}.tmp")
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            val code = connection.responseCode
            if (code != HttpURLConnection.HTTP_OK) throw IOException("HTTP $code from $url")

            val digest = MessageDigest.getInstance("SHA-256")
            var size = 0
            connection.inputStream.use { input ->
                temp.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buffer)
                        if (n == -1) break
                        size += n
                        if (size > MAX_BYTES) throw IOException("Larger than $MAX_BYTES bytes: $url")
                        digest.update(buffer, 0, n)
                        output.write(buffer, 0, n)
                    }
                }
            }
            val actual = digest.digest().joinToString("") { "%02x".format(it) }
            if (actual != sha256) throw IOException("SHA-256 is $actual, expected $sha256")
            check(temp)
            if (!temp.renameTo(file)) throw IOException("Cannot replace $file")
            Log.i(TAG, "Downloaded URL plugin $id from $url")
            return size
        } finally {
            connection.disconnect()
            temp.delete()
        }
    }

    /**
     * Throws unless the file is Hermes bytecode of the version this app runs. Hermes trusts
     * bytecode as it trusts native code, so a file that is not what it expects takes the app down.
     */
    private fun check(file: File) {
        val header = ByteArray(HEADER_BYTES)
        file.inputStream().use { if (!readFully(it, header)) throw IOException("Not Hermes bytecode: $file") }
        val fields = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN)
        if (fields.getLong(0) != HERMES_MAGIC) throw IOException("Not Hermes bytecode: $file")
        val version = fields.getInt(8)
        if (version != bytecodeVersion()) {
            throw IOException("Hermes bytecode version $version, this app runs ${bytecodeVersion()}: $file")
        }
        if (fields.getInt(32).toLong() and 0xFFFFFFFFL != file.length()) throw IOException("Cut off: $file")
    }

    private var bytecodeVersion = 0

    /** The version of the bytecode in the APK's own bundle, which is the version its Hermes runs. */
    @Synchronized
    fun bytecodeVersion(): Int {
        if (bytecodeVersion == 0) {
            val header = ByteArray(12)
            ScriptLoader.context.assets.open("index.android.bundle").use {
                if (!readFully(it, header)) throw IOException("Crack's bundle is cut off")
            }
            val fields = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN)
            if (fields.getLong(0) != HERMES_MAGIC) throw IOException("Crack's bundle is not Hermes bytecode")
            bytecodeVersion = fields.getInt(8)
        }
        return bytecodeVersion
    }

    private fun directory() = File(ScriptLoader.context.filesDir, DIRECTORY)

    /** Where a plugin's bytecode is kept. The patterns keep the path inside the directory. */
    private fun file(id: String, sha256: String): File {
        require(ID.matcher(id).matches()) { "Bad plugin ID: $id" }
        require(SHA256.matcher(sha256).matches()) { "Bad SHA-256: $sha256" }
        return File(File(directory(), id), "$sha256.hbc")
    }

    private fun readFully(input: InputStream, buffer: ByteArray): Boolean {
        var read = 0
        while (read < buffer.size) {
            val n = input.read(buffer, read, buffer.size - read)
            if (n == -1) return false
            read += n
        }
        return true
    }
}
