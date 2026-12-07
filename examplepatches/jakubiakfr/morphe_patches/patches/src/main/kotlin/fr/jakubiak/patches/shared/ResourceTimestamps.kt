package fr.jakubiak.patches.shared

import app.morphe.patcher.patch.PatchException
import java.nio.ByteBuffer
import java.util.zip.CRC32

// Layout of a node in the resource trees rcc writes (format versions 2 and 3).
private const val NODE_SIZE = 22
private const val FLAGS = 4
private const val CHILD_COUNT = 6
private const val FIRST_CHILD = 10
private const val DATA_OFFSET = 10
private const val MODIFIED = 14
private const val COMPRESSED = 1
private const val DIRECTORY = 2

private class FileNode(val position: Int, val flags: Int, val dataOffset: Int)

/**
 * Gives every changed resource a new modification time. Qt caches compiled QML on the device and
 * only compiles a source again when its time changes, so an app updated over an earlier install
 * would otherwise keep running the old code.
 *
 * [compressed] holds the offsets of known compressed entries, which locate the data arrays.
 */
internal fun touchChangedResources(original: ByteArray, library: ByteArray, compressed: List<Int>) {
    val before = ByteBuffer.wrap(original)
    val after = ByteBuffer.wrap(library)
    val times = mutableListOf<Pair<Int, Long>>()
    var covered = 0

    resourceTrees(before).forEach { files ->
        val base = findDataArray(before, files, compressed) ?: return@forEach
        files.distinctBy { it.dataOffset }.forEach { node ->
            val start = base + node.dataOffset
            val end = start + 4 + before.getInt(start)
            val changes = (start until end).count { original[it] != library[it] }
            if (changes == 0) return@forEach
            covered += changes
            // Derived from the content, so builds with different edits get different times.
            val checksum = CRC32().apply { update(library, start, end - start) }.value
            files.filter { it.dataOffset == node.dataOffset }.forEach {
                val time = it.position + MODIFIED
                times += time to before.getLong(time) + 1 + checksum
            }
        }
    }

    // Every edited byte has to belong to a resource that now gets a new time.
    val changed = original.indices.count { original[it] != library[it] }
    if (changed != covered) {
        throw PatchException("${changed - covered} edited bytes belong to no known Qt resource")
    }
    times.forEach { (offset, time) -> after.putLong(offset, time) }
}

/** The start of the data array of a tree, whose entries follow each other without gaps. */
private fun findDataArray(library: ByteBuffer, files: List<FileNode>, compressed: List<Int>): Int? {
    val offsets = files.map { it.dataOffset }.distinct().sorted()
    if (offsets.first() != 0) return null
    val candidates = files.filter { it.flags and COMPRESSED != 0 }
    return compressed.asSequence()
        .flatMap { entry -> candidates.asSequence().map { entry - it.dataOffset } }
        .firstOrNull { base -> base >= 0 && isDataArray(library, base, offsets) }
}

private fun isDataArray(library: ByteBuffer, base: Int, offsets: List<Int>): Boolean =
    offsets.indices.all { i ->
        val start = base.toLong() + offsets[i]
        if (start < 0 || start > library.limit() - 4) return@all false
        val end = start + 4 + library.getInt(start.toInt())
        if (end < start + 4 || end > library.limit()) return@all false
        i == offsets.lastIndex || end == base.toLong() + offsets[i + 1]
    }

/** The files of every resource tree in the library. */
private fun resourceTrees(library: ByteBuffer): List<List<FileNode>> =
    (0..library.limit() - NODE_SIZE).asSequence()
        // A root is an unnamed directory whose first child is the next node.
        .filter {
            library.getInt(it) == 0 && library.getShort(it + FLAGS).toInt() == DIRECTORY &&
                library.getInt(it + FIRST_CHILD) == 1
        }
        .mapNotNull { readTree(library, it) }
        .toList()

private fun readTree(library: ByteBuffer, root: Int): List<FileNode>? {
    val files = mutableListOf<FileNode>()
    val queue = ArrayDeque(listOf(0))
    val seen = mutableSetOf<Int>()
    while (queue.isNotEmpty()) {
        val index = queue.removeFirst()
        val position = root + index * NODE_SIZE
        if (!seen.add(index) || index > 20000 || position > library.limit() - NODE_SIZE) return null
        val flags = library.getShort(position + FLAGS).toInt()
        if (flags and DIRECTORY != 0) {
            val count = library.getInt(position + CHILD_COUNT)
            val first = library.getInt(position + FIRST_CHILD)
            if (count !in 0..5000 || first <= index) return null
            repeat(count) { queue.add(first + it) }
        } else {
            files += FileNode(position, flags, library.getInt(position + DATA_OFFSET))
        }
    }
    return files.ifEmpty { null }
}
