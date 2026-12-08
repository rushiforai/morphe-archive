package app.degener.patches.xamarin

import app.morphe.patcher.patch.PatchException
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * The assembly store of Xamarin.Android (`assemblies/assemblies.blob`, format "XABA" version 1): a header, one
 * descriptor per assembly (offsets and sizes of its data, debug data and config file in the store), hash tables
 * and the data. An assembly is either a plain PE file or LZ4 compressed behind an "XALZ" header, which names the
 * slot the runtime decompresses it to and its decompressed size.
 */
internal class AssemblyStore(private val blob: ByteArray) {
    private val buffer = ByteBuffer.wrap(blob).order(ByteOrder.LITTLE_ENDIAN)
    private val count: Int

    init {
        if (blob.size < 20 || buffer.getInt(0) != XABA || buffer.getInt(4) != 1) {
            throw PatchException("assemblies.blob is not an assembly store of format XABA version 1")
        }
        count = buffer.getInt(8)
    }

    /** The PE image of the assembly at [index], decompressed. */
    fun read(index: Int): ByteArray {
        val (offset, size) = data(index)
        val image = if (buffer.getInt(offset) == XALZ) {
            Lz4.decompress(blob, offset + 12, size - 12, buffer.getInt(offset + 8))
        } else {
            blob.copyOfRange(offset, offset + size)
        }
        if (image.size < 2 || image[0] != 'M'.code.toByte() || image[1] != 'Z'.code.toByte()) {
            throw PatchException("Assembly $index of the assembly store is not a PE file")
        }
        return image
    }

    /**
     * A copy of the store with the assembly at [index] replaced by [image], which must be as large as the original.
     * A compressed assembly stays compressed in its slot, so the runtime finds it where it expects it.
     */
    fun replace(index: Int, image: ByteArray): ByteArray {
        val (offset, size) = data(index)
        val data = if (buffer.getInt(offset) == XALZ) {
            if (image.size != buffer.getInt(offset + 8)) throw PatchException("The changed assembly changed its size")
            val compressed = Lz4.compress(image)
            if (!Lz4.decompress(compressed, 0, compressed.size, image.size).contentEquals(image)) {
                throw PatchException("LZ4 compression of the changed assembly failed its check")
            }
            ByteBuffer.allocate(12 + compressed.size).order(ByteOrder.LITTLE_ENDIAN)
                .putInt(XALZ).putInt(buffer.getInt(offset + 4)).putInt(image.size).put(compressed).array()
        } else {
            image
        }

        val end = offset + size
        val delta = data.size - size
        val result = ByteArray(blob.size + delta)
        System.arraycopy(blob, 0, result, 0, offset)
        System.arraycopy(data, 0, result, offset, data.size)
        System.arraycopy(blob, end, result, end + delta, blob.size - end)

        // Moves what follows the replaced data. Nothing may lie inside it.
        val out = ByteBuffer.wrap(result).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until count) {
            for (field in 0 until 3) {
                val at = DESCRIPTORS + i * 24 + field * 8
                val regionOffset = buffer.getInt(at)
                val regionSize = buffer.getInt(at + 4)
                if (regionSize == 0 || i == index && field == 0) continue
                if (regionOffset < end && regionOffset + regionSize > offset) {
                    throw PatchException("Assembly store regions overlap")
                }
                if (regionOffset >= end) out.putInt(at, regionOffset + delta)
            }
        }
        out.putInt(DESCRIPTORS + index * 24 + 4, data.size)
        return result
    }

    private fun data(index: Int): Pair<Int, Int> {
        if (index !in 0 until count) throw PatchException("The assembly store has no assembly $index")
        val offset = buffer.getInt(DESCRIPTORS + index * 24)
        val size = buffer.getInt(DESCRIPTORS + index * 24 + 4)
        if (offset < 0 || size < 12 || offset + size > blob.size) throw PatchException("Assembly $index is out of bounds")
        return offset to size
    }

    companion object {
        private const val XABA = 0x41424158 // "XABA"
        private const val XALZ = 0x5A4C4158 // "XALZ"
        private const val DESCRIPTORS = 20

        /** The index of assembly [name] in the primary store, from `assemblies/assemblies.manifest`. */
        fun indexOf(manifest: String, name: String): Int {
            // Columns: hash32 hash64 store-id store-index name
            val row = manifest.lineSequence().map { it.trim().split(Regex("\\s+")) }
                .firstOrNull { it.size == 5 && it[4] == name && it[2] == "000" }
                ?: throw PatchException("$name is not in the primary assembly store")
            return row[3].toInt()
        }
    }
}
