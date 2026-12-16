package app.castlebusters.patches.oldskins.bundle

import java.io.ByteArrayInputStream
import java.io.Closeable
import java.io.DataInputStream
import java.io.File
import java.io.RandomAccessFile

/** One file stored inside a bundle, addressed in the bundle's uncompressed data stream. */
data class BundleNode(val offset: Long, val size: Long, val flags: Int, val path: String)

/** The header fields a rewritten bundle needs from its original. */
data class BundleHeader(
    val format: Int,
    val playerVersion: String,
    val engineVersion: String,
    val alignedAfterHeader: Boolean,
)

/**
 * Read-only view of a UnityFS bundle whose data blocks are uncompressed or LZ4 compressed.
 *
 * The bundle's files are stored back to back in one data stream, split into blocks that are
 * compressed one by one. [read] serves any range of that uncompressed stream, decompressing
 * only the blocks it touches and keeping the most recent ones in a small cache.
 */
class UnityFsBundle(val file: File) : Closeable {
    private val input = RandomAccessFile(file, "r")

    val header: BundleHeader
    val nodes: List<BundleNode>
    val dataSize: Long

    // Per block: uncompressed size, compressed size, compression, file offset, data stream offset.
    private val blockUncompressed: IntArray
    private val blockCompressed: IntArray
    private val blockCompression: IntArray
    private val blockFileOffset: LongArray
    private val blockDataOffset: LongArray

    init {
        val signature = readCString()
        require(signature == "UnityFS") { "${file.name} is not a UnityFS bundle ($signature)" }
        val format = input.readInt()
        val playerVersion = readCString()
        val engineVersion = readCString()
        input.readLong() // total size
        val infoCompressed = input.readInt()
        val infoUncompressed = input.readInt()
        val flags = input.readInt()

        val aligned = format >= 7 || isAtLeast(engineVersion, 2019, 4, 15)
        if (aligned) input.seek(align16(input.filePointer))
        header = BundleHeader(format, playerVersion, engineVersion, aligned)

        var dataStart: Long
        val infoBytes = ByteArray(infoCompressed)
        if (flags and FLAG_INFO_AT_END != 0) {
            dataStart = input.filePointer
            input.seek(input.length() - infoCompressed)
            input.readFully(infoBytes)
        } else {
            input.readFully(infoBytes)
            dataStart = input.filePointer
        }
        if (flags and FLAG_PADDING_BEFORE_BLOCKS != 0) dataStart = align16(dataStart)

        val info = DataInputStream(
            ByteArrayInputStream(decode(infoBytes, infoCompressed, infoUncompressed, flags and COMPRESSION_MASK))
        )
        info.skipBytes(16) // uncompressed data hash
        val count = info.readInt()
        blockUncompressed = IntArray(count)
        blockCompressed = IntArray(count)
        blockCompression = IntArray(count)
        blockFileOffset = LongArray(count)
        blockDataOffset = LongArray(count)
        var fileOffset = dataStart
        var dataOffset = 0L
        for (i in 0 until count) {
            blockUncompressed[i] = info.readInt()
            blockCompressed[i] = info.readInt()
            blockCompression[i] = info.readUnsignedShort() and COMPRESSION_MASK
            blockFileOffset[i] = fileOffset
            blockDataOffset[i] = dataOffset
            fileOffset += blockCompressed[i].toUInt().toLong()
            dataOffset += blockUncompressed[i].toUInt().toLong()
        }
        dataSize = dataOffset

        nodes = List(info.readInt()) {
            BundleNode(info.readLong(), info.readLong(), info.readInt(), info.readCString())
        }
    }

    /** Copies [length] bytes of the uncompressed data stream, starting at [position], into [dst]. */
    fun read(position: Long, dst: ByteArray, dstOffset: Int, length: Int) {
        require(position >= 0 && position + length <= dataSize) { "Read past the end of ${file.name}" }
        var pos = position
        var off = dstOffset
        var left = length
        while (left > 0) {
            val index = blockIndexOf(pos)
            val block = block(index)
            val inBlock = (pos - blockDataOffset[index]).toInt()
            val n = minOf(left, block.size - inBlock)
            System.arraycopy(block, inBlock, dst, off, n)
            pos += n
            off += n
            left -= n
        }
    }

    private fun blockIndexOf(position: Long): Int {
        var lo = 0
        var hi = blockDataOffset.size - 1
        while (lo < hi) {
            val mid = (lo + hi + 1) ushr 1
            if (blockDataOffset[mid] <= position) lo = mid else hi = mid - 1
        }
        return lo
    }

    private val cache = object : LinkedHashMap<Int, ByteArray>(CACHE_BLOCKS * 2, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Int, ByteArray>) = size > CACHE_BLOCKS
    }

    private fun block(index: Int): ByteArray = cache.getOrPut(index) {
        val compressed = ByteArray(blockCompressed[index])
        input.seek(blockFileOffset[index])
        input.readFully(compressed)
        decode(compressed, compressed.size, blockUncompressed[index], blockCompression[index])
    }

    private fun decode(data: ByteArray, length: Int, uncompressed: Int, compression: Int): ByteArray = when (compression) {
        COMPRESSION_NONE -> data
        COMPRESSION_LZ4, COMPRESSION_LZ4HC -> ByteArray(uncompressed).also {
            Lz4.decompress(data, 0, length, it, uncompressed)
        }
        else -> throw UnsupportedOperationException("${file.name} uses unsupported compression $compression")
    }

    private fun readCString(): String {
        val bytes = java.io.ByteArrayOutputStream()
        while (true) {
            val b = input.read()
            if (b <= 0) break
            bytes.write(b)
        }
        return bytes.toString("UTF-8")
    }

    override fun close() = input.close()

    companion object {
        const val FLAG_INFO_COMBINED = 0x40
        const val FLAG_INFO_AT_END = 0x80
        const val FLAG_PADDING_BEFORE_BLOCKS = 0x200
        const val COMPRESSION_MASK = 0x3F
        const val COMPRESSION_NONE = 0
        const val COMPRESSION_LZ4 = 2
        const val COMPRESSION_LZ4HC = 3

        private const val CACHE_BLOCKS = 8

        internal fun align16(position: Long) = (position + 15) and 15L.inv()

        private fun isAtLeast(version: String, major: Int, minor: Int, patch: Int): Boolean {
            val parts = Regex("\\d+").findAll(version).map { it.value.toInt() }.take(3).toList()
            if (parts.size < 3) return false
            for ((have, want) in parts.zip(listOf(major, minor, patch))) {
                if (have != want) return have > want
            }
            return true
        }
    }
}

internal fun DataInputStream.readCString(): String {
    val bytes = java.io.ByteArrayOutputStream()
    while (true) {
        val b = read()
        if (b <= 0) break
        bytes.write(b)
    }
    return bytes.toString("UTF-8")
}
