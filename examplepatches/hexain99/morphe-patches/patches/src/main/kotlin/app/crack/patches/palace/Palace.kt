package app.crack.patches.palace

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.resourceFile
import org.tukaani.xz.XZInputStream
import java.io.DataInputStream

private const val RESOURCES = "crack-inject"
private const val ASSETS = "assets/crack-inject"

/** The size of a tar archive's headers, and what it pads each file to a multiple of. */
private const val TAR_BLOCK = 512

/** Reads a resource of this patches file, or null when it has none of that name. */
private fun patchResourceOrNull(name: String): ByteArray? =
    object {}.javaClass.classLoader.getResourceAsStream(name)?.use { it.readBytes() }

/** Reads a resource of this patches file. */
internal fun patchResource(name: String): ByteArray =
    patchResourceOrNull(name) ?: throw PatchException("Resource $name not found")

private fun writeAsset(path: String, content: ByteArray) =
    resourceFile("$ASSETS/$path", false).apply { parentFile.mkdirs() }.writeBytes(content)

/**
 * Unpacks the native library [name] for [abi], which the patches file carries as XZ, or gives null
 * when it has none. The reader checks the library against the checksum the stream ends with.
 */
private fun patchLibraryOrNull(abi: String, name: String): ByteArray? =
    object {}.javaClass.classLoader.getResourceAsStream("$RESOURCES/lib/$abi/$name.xz")?.use { XZInputStream(it).readBytes() }

/**
 * The native libraries the extension loads: `palace.native`'s Nitro module, and AndroidX
 * Bundled SQLite, the SQLite of the plugins' databases.
 */
private val NATIVE_LIBRARIES = listOf("libpalace.so", "libsqliteJni.so")

/** The ABIs the APK has native libraries for, the directories of `lib/`, sorted. */
private fun apkAbis() =
    listApkEntries("lib/").mapNotNull { it.removePrefix("lib/").split('/').takeIf { parts -> parts.size == 2 }?.first() }.toSortedSet()

/**
 * Adds the extension's native libraries to the APK's `lib/<abi>/` for each ABI the APK already has
 * libraries for. Android picks an app's ABI by the libraries it carries, so a library for another
 * ABI would make a device pick one that Crack's own libraries are missing from. The patcher stores
 * them uncompressed and aligned, as Crack's own, so Android loads them from the APK.
 */
internal fun embedNativeLibraries() {
    val abis = apkAbis()
    if (abis.isEmpty()) throw PatchException("The APK has no native libraries, so there is no ABI to add the extension's for")
    abis.forEach { abi ->
        NATIVE_LIBRARIES.forEach { name ->
            val library = patchLibraryOrNull(abi, name)
                ?: throw PatchException("The patches file has no $name for $abi")
            resourceFile("lib/$abi/$name", false).apply { parentFile.mkdirs() }.writeBytes(library)
        }
    }
}

/** The text encoders behind `palace.native`'s embed methods, a tokenizer and the Tract inference engine, built for arm64 only. */
private const val EMBED_LIBRARY = "libpalace_embed.so"

/**
 * Adds the encoder library to the APK for each of its ABIs the patches file has it for. On another
 * ABI the app runs without it, and `embedAvailable` answers false.
 */
internal fun embedEncoderLibrary() {
    apkAbis().forEach { abi ->
        patchLibraryOrNull(abi, EMBED_LIBRARY)?.let {
            resourceFile("lib/$abi/$EMBED_LIBRARY", false).apply { parentFile.mkdirs() }.writeBytes(it)
        }
    }
}

/**
 * Embeds Palace, the JavaScript runtime that plugins are written against, in the app. The Gradle
 * task `buildPalace` compiles its scripts, `src/main/palace/NN-*.js`, into one Hermes bytecode file,
 * the resource `crack-inject/palace.hbc`, which the extension runs before every plugin and before
 * Crack's bundle. Only the Palace patch calls this.
 */
internal fun embedPalace() = writeAsset("palace.hbc", patchResource("$RESOURCES/palace.hbc"))

/**
 * The plugin that holds the credentials of the model providers, which the user enters in its own
 * screen in the app's settings, and calls a provider with one of them. A patch whose plugin calls
 * a model embeds this one too; embedding it from several patches writes the same file.
 */
internal const val AI_PLUGIN = "ai"

/**
 * The plugin that puts a message going out together with what other plugins add to it, and lets
 * each chat choose which of them do. It also tells other plugins what happens in a chat, such as
 * a finished reply. A patch whose plugin uses it embeds this one too; embedding it from several
 * patches writes the same file.
 */
internal const val CHAT_PLUGIN = "chat"

/**
 * The Hermes bytecode of every plugin and chunk, by its path in the plugins' build output, such as
 * `about.hbc` or `chunks/<name>.hbc`. The patches file carries them all as one tar archive in XZ,
 * `crack-inject/plugins.tar.xz`, which the Gradle task `packPlugins` writes and the first plugin
 * embedded unpacks whole. This reads what that task writes, plain files with paths under 100
 * characters, and fails on any other entry. Reading to the end of the stream has the reader check
 * it against the checksum it ends with.
 */
private val pluginBytecodes: Map<String, ByteArray> by lazy {
    DataInputStream(XZInputStream(patchResource("$RESOURCES/plugins.tar.xz").inputStream())).use { input ->
        val files = HashMap<String, ByteArray>()
        val header = ByteArray(TAR_BLOCK)
        fun field(offset: Int, length: Int) =
            String(header, offset, length, Charsets.ISO_8859_1).substringBefore('\u0000').trim()
        while (true) {
            input.readFully(header)
            if (header.all { it == 0.toByte() }) break
            val path = field(0, 100)
            val type = header[156].toInt().toChar()
            if (type != '0' && type != '\u0000') throw PatchException("The patches file's plugin bytecode has $path, which is not a plain file")
            val content = ByteArray(field(124, 12).toInt(8)).also { input.readFully(it) }
            input.readFully(ByteArray((TAR_BLOCK - content.size % TAR_BLOCK) % TAR_BLOCK))
            files[path] = content
        }
        input.readBytes()
        files
    }
}

private fun pluginBytecode(path: String): ByteArray =
    pluginBytecodes[path] ?: throw PatchException("The patches file has no plugin bytecode $path")

/**
 * Embeds the Palace plugin `<id>.hbc` in the app. Call it from the `execute` block
 * of a patch that depends on [palacePatch]. The Gradle task `buildPlugins` builds that
 * file, Hermes bytecode, from the plugin's sources in `crack/plugins/<id>`.
 *
 * The build builds what several plugins use, such as a library, once, into chunks, and lists the
 * ones a plugin requires in `crack-inject/plugins/<id>.chunks`, a file name a line. Those go to
 * `chunks/`, which the extension runs before the plugins; several plugins that require one chunk
 * write the same file.
 *
 * The plugin reads [options] as `api.options`.
 */
internal fun embedPalacePlugin(id: String, options: Map<String, String> = emptyMap()) {
    writeAsset("plugins/$id.hbc", pluginBytecode("$id.hbc"))
    patchResourceOrNull("$RESOURCES/plugins/$id.chunks")?.toString(Charsets.UTF_8)?.lines()?.filter { it.isNotEmpty() }?.forEach {
        writeAsset("chunks/$it", pluginBytecode("chunks/$it"))
    }
    if (options.isNotEmpty()) {
        // Bytecode cannot be added to, so the options are a script of their own. Palace keeps
        // options until a plugin's first stage reads them, whichever of the two runs first.
        val json = options.entries.joinToString(",") { "${it.key.toJavaScript()}:${it.value.toJavaScript()}" }
        writeAsset("plugins/$id.options.js", "palace.plugins.configure(${id.toJavaScript()},{$json});\n".toByteArray(Charsets.UTF_8))
    }
}

/** This string as a JavaScript string literal. */
private fun String.toJavaScript() = buildString {
    append('"')
    this@toJavaScript.forEach {
        when {
            it == '"' || it == '\\' -> append('\\').append(it)
            // Control characters, and the two line separators a string literal cannot hold.
            it < ' ' || it == '\u2028' || it == '\u2029' -> append("\\u%04x".format(it.code))
            else -> append(it)
        }
    }
    append('"')
}
