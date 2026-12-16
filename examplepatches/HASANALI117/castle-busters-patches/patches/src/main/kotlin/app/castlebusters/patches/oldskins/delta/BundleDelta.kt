package app.castlebusters.patches.oldskins.delta

import app.castlebusters.patches.oldskins.bundle.BundleHeader
import app.castlebusters.patches.oldskins.bundle.BundleNode
import app.castlebusters.patches.oldskins.bundle.UnityFsBundle
import app.castlebusters.patches.oldskins.bundle.UnityFsWriter
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.EOFException
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import java.security.MessageDigest

/**
 * A recipe that rebuilds a bundle from two source bundles.
 *
 * The target bundle's data stream is described as a sequence of operations over the
 * concatenated data streams of the sources (`primary` first, then `secondary`):
 * COPY a range of source bytes, or ADD bytes stored in the delta itself.
 * Because the sources are verified by hash first, the result is exact.
 *
 * Layout (big endian, the whole file GZIP compressed):
 * ```
 * magic "CBBD", version u8
 * primary   source: sha256 of the bundle file (32 bytes), data size (i64)
 * secondary source: sha256 of the bundle file (32 bytes), data size (i64)
 * target: format (i32), player version (UTF), engine version (UTF), aligned (bool),
 *         data size (i64), sha256 of the data stream (32 bytes),
 *         node count (i32), nodes: offset (i64), size (i64), flags (i32), path (UTF)
 * operations, until END:
 *   COPY: tag 0, source offset relative to the end of the previous copy (zigzag varint), length (varint)
 *   ADD:  tag 1, length (varint), bytes
 *   END:  tag 2
 * ```
 */
class BundleDelta(
    val primary: Source,
    val secondary: Source,
    val header: BundleHeader,
    val nodes: List<BundleNode>,
    val targetSize: Long,
    val targetSha256: ByteArray,
) {
    class Source(val sha256: ByteArray, val dataSize: Long)

    companion object {
        private const val MAGIC = 0x43424244 // "CBBD"
        private const val VERSION = 1
        internal const val OP_COPY = 0
        internal const val OP_ADD = 1
        internal const val OP_END = 2

        fun sha256(file: File): ByteArray = FileInputStream(file).use { input ->
            val digest = MessageDigest.getInstance("SHA-256")
            val buffer = ByteArray(1 shl 16)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                digest.update(buffer, 0, n)
            }
            digest.digest()
        }

        fun hex(bytes: ByteArray) = bytes.joinToString("") { "%02x".format(it) }

        internal fun writeHeader(out: DataOutputStream, delta: BundleDelta) = with(out) {
            writeInt(MAGIC)
            writeByte(VERSION)
            for (source in listOf(delta.primary, delta.secondary)) {
                write(source.sha256)
                writeLong(source.dataSize)
            }
            writeInt(delta.header.format)
            writeUTF(delta.header.playerVersion)
            writeUTF(delta.header.engineVersion)
            writeBoolean(delta.header.alignedAfterHeader)
            writeLong(delta.targetSize)
            write(delta.targetSha256)
            writeInt(delta.nodes.size)
            for (node in delta.nodes) {
                writeLong(node.offset)
                writeLong(node.size)
                writeInt(node.flags)
                writeUTF(node.path)
            }
        }

        private fun readHeader(input: DataInputStream): BundleDelta = with(input) {
            require(readInt() == MAGIC) { "Not a bundle delta" }
            val version = readUnsignedByte()
            require(version == VERSION) { "Unsupported bundle delta version $version" }
            val sources = List(2) { Source(readBytes(32), readLong()) }
            val header = BundleHeader(readInt(), readUTF(), readUTF(), readBoolean())
            val targetSize = readLong()
            val targetSha256 = readBytes(32)
            val nodes = List(readInt()) { BundleNode(readLong(), readLong(), readInt(), readUTF()) }
            BundleDelta(sources[0], sources[1], header, nodes, targetSize, targetSha256)
        }

        private fun DataInputStream.readBytes(count: Int) = ByteArray(count).also { readFully(it) }

        /** Reads only the header of [delta], to check which sources it expects. */
        fun readHeader(delta: InputStream): BundleDelta =
            readHeader(DataInputStream(java.util.zip.GZIPInputStream(delta)))

        /**
         * Rebuilds the target bundle into [output] from [delta] and the two source bundle files.
         * Throws if either source is not the exact file the delta was made from,
         * or if the result does not match the hash recorded in the delta.
         */
        fun apply(delta: InputStream, primaryFile: File, secondaryFile: File, output: File) {
            val input = DataInputStream(java.util.zip.GZIPInputStream(delta, 1 shl 16).buffered(1 shl 16))
            val recipe = readHeader(input)

            for ((file, source) in listOf(primaryFile to recipe.primary, secondaryFile to recipe.secondary)) {
                val actual = sha256(file)
                if (!actual.contentEquals(source.sha256)) {
                    throw IllegalArgumentException(
                        "${file.name} is not the expected file (sha256 ${hex(actual)}, expected ${hex(source.sha256)})"
                    )
                }
            }

            UnityFsBundle(primaryFile).use { primary ->
                UnityFsBundle(secondaryFile).use { secondary ->
                    UnityFsWriter(output, recipe.header, recipe.nodes).use { writer ->
                        val digest = MessageDigest.getInstance("SHA-256")
                        val buffer = ByteArray(1 shl 16)
                        var written = 0L
                        var cursor = 0L

                        fun emit(length: Int) {
                            writer.write(buffer, 0, length)
                            digest.update(buffer, 0, length)
                            written += length
                        }

                        while (true) {
                            when (val op = input.readUnsignedByte()) {
                                OP_COPY -> {
                                    var position = cursor + readZigzag(input)
                                    var left = readVarLong(input)
                                    cursor = position + left
                                    while (left > 0) {
                                        val n = minOf(left, buffer.size.toLong()).toInt()
                                        readSources(primary, secondary, position, buffer, n)
                                        emit(n)
                                        position += n
                                        left -= n
                                    }
                                }
                                OP_ADD -> {
                                    var left = readVarLong(input)
                                    while (left > 0) {
                                        val n = minOf(left, buffer.size.toLong()).toInt()
                                        input.readFully(buffer, 0, n)
                                        emit(n)
                                        left -= n
                                    }
                                }
                                OP_END -> break
                                else -> throw IllegalStateException("Corrupt bundle delta (operation $op)")
                            }
                        }

                        check(written == recipe.targetSize) { "Rebuilt $written bytes, expected ${recipe.targetSize}" }
                        check(digest.digest().contentEquals(recipe.targetSha256)) { "Rebuilt bundle does not match the delta" }
                    }
                }
            }
        }

        private fun readSources(primary: UnityFsBundle, secondary: UnityFsBundle, position: Long, dst: ByteArray, length: Int) {
            val inPrimary = (primary.dataSize - position).coerceIn(0, length.toLong()).toInt()
            if (inPrimary > 0) primary.read(position, dst, 0, inPrimary)
            if (inPrimary < length) {
                secondary.read(position + inPrimary - primary.dataSize, dst, inPrimary, length - inPrimary)
            }
        }

        internal fun writeVarLong(out: DataOutputStream, value: Long) {
            var v = value
            while (v and 0x7FL.inv() != 0L) {
                out.writeByte(((v and 0x7F) or 0x80).toInt())
                v = v ushr 7
            }
            out.writeByte(v.toInt())
        }

        internal fun writeZigzag(out: DataOutputStream, value: Long) = writeVarLong(out, (value shl 1) xor (value shr 63))

        private fun readVarLong(input: DataInputStream): Long {
            var result = 0L
            var shift = 0
            while (true) {
                val b = input.read()
                if (b < 0) throw EOFException()
                result = result or ((b and 0x7F).toLong() shl shift)
                if (b and 0x80 == 0) return result
                shift += 7
            }
        }

        private fun readZigzag(input: DataInputStream): Long {
            val v = readVarLong(input)
            return (v ushr 1) xor -(v and 1)
        }
    }
}
