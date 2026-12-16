package app.castlebusters.patches.oldskins.bundle

import app.castlebusters.patches.oldskins.bundle.UnityFsBundle.Companion.COMPRESSION_LZ4
import app.castlebusters.patches.oldskins.bundle.UnityFsBundle.Companion.FLAG_INFO_AT_END
import app.castlebusters.patches.oldskins.bundle.UnityFsBundle.Companion.FLAG_INFO_COMBINED
import java.io.ByteArrayOutputStream
import java.io.Closeable
import java.io.DataOutputStream
import java.io.File
import java.io.RandomAccessFile

/**
 * Streams a UnityFS bundle to [file]: the data stream is written through [write] and stored as
 * 128 KiB LZ4 blocks, followed by the block and directory info, as Unity's own LZ4 bundles are.
 */
class UnityFsWriter(
    file: File,
    private val header: BundleHeader,
    private val nodes: List<BundleNode>,
) : Closeable {
    private val output = RandomAccessFile(file, "rw")
    private val sizeFieldPosition: Long
    private val chunk = ByteArray(BLOCK_SIZE)
    private var chunkLength = 0
    private val compressed = ByteArray(Lz4.maxCompressedLength(BLOCK_SIZE))
    private val hashTable = IntArray(Lz4.HASH_SIZE)
    private val blocks = mutableListOf<Pair<Int, Int>>() // uncompressed, compressed

    init {
        output.setLength(0)
        writeCString("UnityFS")
        output.writeInt(header.format)
        writeCString(header.playerVersion)
        writeCString(header.engineVersion)
        sizeFieldPosition = output.filePointer
        output.writeLong(0) // total size, info sizes: filled in by close()
        output.writeInt(0)
        output.writeInt(0)
        output.writeInt(FLAG_INFO_AT_END or FLAG_INFO_COMBINED or COMPRESSION_LZ4)
        if (header.alignedAfterHeader) {
            output.write(ByteArray((UnityFsBundle.align16(output.filePointer) - output.filePointer).toInt()))
        }
    }

    fun write(src: ByteArray, offset: Int, length: Int) {
        var off = offset
        var left = length
        while (left > 0) {
            val n = minOf(left, BLOCK_SIZE - chunkLength)
            System.arraycopy(src, off, chunk, chunkLength, n)
            chunkLength += n
            off += n
            left -= n
            if (chunkLength == BLOCK_SIZE) flushBlock()
        }
    }

    private fun flushBlock() {
        if (chunkLength == 0) return
        val size = Lz4.compress(chunk, chunkLength, compressed, hashTable)
        output.write(compressed, 0, size)
        blocks += chunkLength to size
        chunkLength = 0
    }

    override fun close() {
        flushBlock()

        val info = ByteArrayOutputStream()
        DataOutputStream(info).run {
            write(ByteArray(16)) // uncompressed data hash, unused
            writeInt(blocks.size)
            for ((uncompressedSize, compressedSize) in blocks) {
                writeInt(uncompressedSize)
                writeInt(compressedSize)
                writeShort(COMPRESSION_LZ4)
            }
            writeInt(nodes.size)
            for (node in nodes) {
                writeLong(node.offset)
                writeLong(node.size)
                writeInt(node.flags)
                write(node.path.toByteArray(Charsets.UTF_8))
                write(0)
            }
        }
        val infoBytes = info.toByteArray()
        val infoCompressed = ByteArray(Lz4.maxCompressedLength(infoBytes.size))
        val infoSize = Lz4.compress(infoBytes, infoBytes.size, infoCompressed)
        output.write(infoCompressed, 0, infoSize)

        val end = output.filePointer
        output.seek(sizeFieldPosition)
        output.writeLong(end)
        output.writeInt(infoSize)
        output.writeInt(infoBytes.size)
        output.close()
    }

    private fun writeCString(value: String) {
        output.write(value.toByteArray(Charsets.UTF_8))
        output.write(0)
    }

    companion object {
        const val BLOCK_SIZE = 0x20000
    }
}
