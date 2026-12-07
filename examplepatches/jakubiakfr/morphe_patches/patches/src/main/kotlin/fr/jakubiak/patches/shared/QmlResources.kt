package fr.jakubiak.patches.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.util.zip.DataFormatException
import java.util.zip.Deflater
import java.util.zip.Inflater

private const val MAX_SOURCE_SIZE = 1 shl 20
private const val APP_LIBRARY = "lib/arm64-v8a/libremarkable_mobile_arm64-v8a.so"

/** A zlib compressed Qt resource: 4 byte stored length, 4 byte source length, zlib stream. */
private class Entry(val offset: Int, val streamCapacity: Int, val source: String)

private class QmlEdit(val anchor: String, val everyMatch: Boolean, val edit: (String) -> String)

private val qmlEdits = mutableListOf<QmlEdit>()
private val libraryEdits = mutableListOf<(ByteArray) -> Unit>()

/**
 * Applies the QML edits of all patches in one pass, because a rewritten resource can only be
 * recompressed into its original space once. Every patch using [editQml] must depend on this.
 */
val qmlResourcesPatch = patch {
    execute {
        qmlEdits.clear()
        libraryEdits.clear()
    }

    // Runs after every dependent patch has queued its edits.
    finalize {
        val file = resourceFile(APP_LIBRARY)
        val original = file.readBytes()
        val library = original.copyOf()
        val sources = applyQmlEdits(library)
        libraryEdits.forEach { it(library) }
        touchChangedResources(original, library, sources)
        file.writeBytes(library)
    }
}

/** Queues a rewrite of the one compressed QML source that contains [anchor]. */
fun editQml(anchor: String, edit: (String) -> String) {
    qmlEdits += QmlEdit(anchor, false, edit)
}

/** Queues a rewrite of every compressed QML source that contains [anchor]. */
fun editEveryQml(anchor: String, edit: (String) -> String) {
    qmlEdits += QmlEdit(anchor, true, edit)
}

/** Queues a size preserving edit of the library, run after the compressed sources are written. */
fun editAppLibrary(edit: (ByteArray) -> Unit) {
    libraryEdits += edit
}

/**
 * Rewrites sources in place. The library keeps its size; a rewritten source must compress into
 * the original stream.
 */
private fun applyQmlEdits(library: ByteArray): List<Int> {
    val sources = compressedSources(library).toList()
    val edited = LinkedHashMap<Entry, String>()
    qmlEdits.forEach { change ->
        // Anchors are matched against the original sources, so patches do not depend on order.
        val matches = sources.filter { change.anchor in it.source }
        if (matches.isEmpty() || (!change.everyMatch && matches.size > 1)) {
            throw PatchException("Unexpected number of QML sources containing \"${change.anchor}\": ${matches.size}")
        }
        matches.forEach { edited[it] = change.edit(edited[it] ?: it.source) }
    }

    edited.forEach { (entry, text) ->
        // Comments and indentation are dropped to make room for the added code.
        if ('`' in text) throw PatchException("Cannot minify QML with template literals: ${entry.offset}")
        val source = text.lineSequence()
            .map { it.trim() }
            .filterNot { it.isEmpty() || it.startsWith("//") }
            .joinToString("\n")
            .encodeToByteArray()

        val stream = compress(source)
        if (stream.size > entry.streamCapacity) {
            val start = entry.source.take(200)
            throw PatchException("Edited QML needs ${stream.size} bytes, only ${entry.streamCapacity} fit: $start")
        }
        ByteBuffer.wrap(library, entry.offset, 8).putInt(stream.size + 4).putInt(source.size)
        stream.copyInto(library, entry.offset + 8)
    }
    return sources.map { it.offset }
}

/** Replaces [target], which must occur exactly once. */
fun String.replaceOnce(target: String, replacement: String): String {
    val first = indexOf(target)
    if (first < 0 || first != lastIndexOf(target)) {
        throw PatchException("Expected exactly one \"$target\"")
    }
    return replaceRange(first, first + target.length, replacement)
}

private fun compressedSources(library: ByteArray) = sequence {
    val buffer = ByteBuffer.wrap(library)
    for (offset in 0..library.size - 10) {
        // zlib header of a deflate stream with a 32 KiB window.
        if (library[offset + 8] != 0x78.toByte()) continue
        val header = (0x78 shl 8) or (library[offset + 9].toInt() and 0xff)
        if (header % 31 != 0) continue

        val stored = buffer.getInt(offset)
        val size = buffer.getInt(offset + 4)
        if (stored <= 4 || stored > library.size - offset - 4 || size <= 0 || size > MAX_SOURCE_SIZE) continue
        val source = inflate(library, offset + 8, stored - 4, size) ?: continue
        yield(Entry(offset, stored - 4, source.decodeToString()))
    }
}

private fun inflate(data: ByteArray, offset: Int, length: Int, size: Int): ByteArray? {
    val inflater = Inflater()
    return try {
        inflater.setInput(data, offset, length)
        val out = ByteArray(size)
        var written = 0
        while (written < size && !inflater.finished()) {
            val count = inflater.inflate(out, written, size - written)
            if (count == 0) break
            written += count
        }
        if (written == size) out else null
    } catch (_: DataFormatException) {
        null
    } finally {
        inflater.end()
    }
}

private fun compress(source: ByteArray): ByteArray {
    val deflater = Deflater(Deflater.BEST_COMPRESSION)
    return try {
        deflater.setInput(source)
        deflater.finish()
        val out = ByteArrayOutputStream()
        val chunk = ByteArray(4096)
        while (!deflater.finished()) out.write(chunk, 0, deflater.deflate(chunk))
        out.toByteArray()
    } finally {
        deflater.end()
    }
}
