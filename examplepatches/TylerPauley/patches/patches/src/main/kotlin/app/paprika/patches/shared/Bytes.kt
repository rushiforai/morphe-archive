package app.paprika.patches.shared

/**
 * Little-endian readers over plain [ByteArray]. The patches run inside the patcher JVM,
 * but they are also executed on Android by Morphe Manager, so nothing beyond java.io and
 * the JDK collections is used here.
 */
internal object Bytes {
    fun u16(b: ByteArray, offset: Int): Int =
        (b[offset].toInt() and 0xFF) or ((b[offset + 1].toInt() and 0xFF) shl 8)

    fun u32(b: ByteArray, offset: Int): Int =
        (b[offset].toInt() and 0xFF) or
            ((b[offset + 1].toInt() and 0xFF) shl 8) or
            ((b[offset + 2].toInt() and 0xFF) shl 16) or
            ((b[offset + 3].toInt() and 0xFF) shl 24)

    fun u64(b: ByteArray, offset: Int): Long {
        var value = 0L
        for (i in 7 downTo 0) {
            value = (value shl 8) or (b[offset + i].toLong() and 0xFF)
        }
        return value
    }

    fun putU16(b: ByteArray, offset: Int, value: Int) {
        b[offset] = (value and 0xFF).toByte()
        b[offset + 1] = ((value ushr 8) and 0xFF).toByte()
    }

    fun putU32(b: ByteArray, offset: Int, value: Int) {
        b[offset] = (value and 0xFF).toByte()
        b[offset + 1] = ((value ushr 8) and 0xFF).toByte()
        b[offset + 2] = ((value ushr 16) and 0xFF).toByte()
        b[offset + 3] = ((value ushr 24) and 0xFF).toByte()
    }

    fun putU64(b: ByteArray, offset: Int, value: Long) {
        for (i in 0 until 8) {
            b[offset + i] = ((value ushr (8 * i)) and 0xFF).toByte()
        }
    }

    fun ascii(b: ByteArray, offset: Int, end: Int): String {
        val builder = StringBuilder(end - offset)
        var i = offset
        while (i < end) {
            builder.append(b[i].toInt().toChar())
            i++
        }
        return builder.toString()
    }

    /** Reads a JSON/IL style growable buffer without pulling in java.io. */
    class Buffer(initial: Int = 1 shl 16) {
        var data = ByteArray(initial)
            private set
        var size = 0
            private set

        fun ensure(extra: Int) {
            if (size + extra <= data.size) return
            var capacity = data.size
            while (capacity < size + extra) capacity = capacity shl 1
            data = data.copyOf(capacity)
        }

        fun writeByte(value: Int) {
            ensure(1)
            data[size++] = (value and 0xFF).toByte()
        }

        fun write(bytes: ByteArray, offset: Int = 0, length: Int = bytes.size) {
            ensure(length)
            System.arraycopy(bytes, offset, data, size, length)
            size += length
        }

        fun toByteArray(): ByteArray = data.copyOf(size)
    }
}
