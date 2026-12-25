package app.morphe.extension.shared.patches.privacy

import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * The one thing a cleaned photo's EXIF still says: which way up it is. Everything else in EXIF
 * (place, camera, dates, thumbnail) is left out by writing a new block instead of editing the old.
 */
internal object MinimalExif {
    const val UPRIGHT = 1
    private const val ORIENTATION_TAG = 0x0112
    private const val SHORT = 3
    private const val TIFF_MAGIC = 42
    private const val TIFF_HEAD = 8
    private const val ENTRY = 12
    private const val VALUE_AT = 8
    private const val ROTATED_LAST = 8
    private const val WITH_ENTRY = 26
    private val HEADER = byteArrayOf(0x45, 0x78, 0x69, 0x66, 0, 0) // "Exif", 0, 0

    /** Bytes [block] returns with an orientation. */
    const val SIZE = 6 + WITH_ENTRY

    fun startsHere(bytes: ByteArray): Boolean =
        bytes.size >= HEADER.size && HEADER.indices.all { bytes[it] == HEADER[it] }

    /** The orientation (1 to 8) of the TIFF structure at [start]; 1 when it names none. */
    fun orientation(bytes: ByteArray, start: Int): Int =
        runCatching { find(bytes, start) }.getOrNull()?.takeIf { it in UPRIGHT..ROTATED_LAST }
            ?: UPRIGHT

    private fun find(bytes: ByteArray, start: Int): Int? {
        val order =
            when (bytes[start].toInt().toChar()) {
                'I' -> ByteOrder.LITTLE_ENDIAN
                'M' -> ByteOrder.BIG_ENDIAN
                else -> return null
            }
        val tiff = ByteBuffer.wrap(bytes, start, bytes.size - start).slice().order(order)
        if (tiff.getShort(2).toInt() != TIFF_MAGIC) return null
        val directory = tiff.getInt(4)
        val count = tiff.getShort(directory).toInt() and 0xFFFF
        return (0 until count)
            .map { directory + 2 + it * ENTRY }
            .firstOrNull { tiff.getShort(it).toInt() == ORIENTATION_TAG }
            ?.takeIf { tiff.getShort(it + 2).toInt() == SHORT }
            ?.let { tiff.getShort(it + VALUE_AT).toInt() }
    }

    /** An EXIF block, "Exif" header included, that holds [orientation] and nothing else. */
    fun block(orientation: Int): ByteArray =
        ByteBuffer.allocate(SIZE)
            .put(HEADER)
            .put(byteArrayOf(0x4D, 0x4D)) // big-endian
            .putShort(TIFF_MAGIC.toShort())
            .putInt(TIFF_HEAD)
            .putShort(1) // one entry
            .putShort(ORIENTATION_TAG.toShort())
            .putShort(SHORT.toShort())
            .putInt(1) // one value
            .putShort(orientation.toShort())
            .putShort(0)
            .putInt(0) // no second directory
            .array()
}
