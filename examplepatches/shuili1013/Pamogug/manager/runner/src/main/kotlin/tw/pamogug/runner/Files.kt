package tw.pamogug.runner

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.channels.FileChannel
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption
import java.security.MessageDigest
import java.util.Properties

/** Makes [bytes] the content of this file so that a crash or power loss leaves either the old content or the new. */
internal fun File.replaceWith(bytes: ByteArray, readOnly: Boolean = false) {
    parentFile?.mkdirs()
    val part = File.createTempFile(name, ".part", parentFile)
    try {
        FileOutputStream(part).use { out ->
            // Before anything is written: Android 14 refuses to load dex from a file that can still be changed.
            if (readOnly && !part.setReadOnly()) throw IOException("Cannot make $name read-only")
            out.write(bytes)
            out.fd.sync()
        }
        Files.move(part.toPath(), toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
        // Makes the rename itself durable. Not possible everywhere, and nothing is lost where it is not.
        runCatching { FileChannel.open(parentFile!!.toPath(), StandardOpenOption.READ).use { it.force(true) } }
    } finally {
        part.delete()
    }
}

internal fun File.replaceWith(properties: Map<String, String>) {
    val out = java.io.ByteArrayOutputStream()
    Properties().apply { putAll(properties) }.store(out, null)
    replaceWith(out.toByteArray())
}

/** Null if the file does not exist. */
@Throws(IOException::class)
internal fun File.readProperties(): Map<String, String>? {
    if (!isFile) return null
    val read = try {
        Properties().apply { inputStream().use(::load) }
    } catch (e: IllegalArgumentException) {
        throw IOException("Malformed $name", e)
    }
    return read.entries.associate { (key, value) -> key.toString() to value.toString() }
}

internal fun ByteArray.sha256(): String = MessageDigest.getInstance("SHA-256").digest(this).joinToString("") { "%02x".format(it) }
