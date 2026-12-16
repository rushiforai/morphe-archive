package app.castlebusters.generator.unity

/**
 * Little-endian cursor over [buf], reading from [pos] up to [end]. Positions are absolute in
 * [buf], so [align] lines up with the start of the buffer, as Unity aligns within a file.
 */
class LeReader(val buf: ByteArray, var pos: Int = 0, val end: Int = buf.size) {
    private fun need(n: Int) {
        if (n < 0 || pos + n > end) throw IndexOutOfBoundsException("Reading $n bytes at $pos runs past $end")
    }

    fun u8(): Int {
        need(1)
        return buf[pos++].toInt() and 0xFF
    }

    fun i8(): Int = u8().toByte().toInt()

    fun i16(): Int {
        need(2)
        val v = (buf[pos].toInt() and 0xFF) or (buf[pos + 1].toInt() shl 8)
        pos += 2
        return v.toShort().toInt()
    }

    fun u16(): Int = i16() and 0xFFFF

    fun i32(): Int {
        need(4)
        val v = (buf[pos].toInt() and 0xFF) or
            ((buf[pos + 1].toInt() and 0xFF) shl 8) or
            ((buf[pos + 2].toInt() and 0xFF) shl 16) or
            (buf[pos + 3].toInt() shl 24)
        pos += 4
        return v
    }

    fun u32(): Long = i32().toLong() and 0xFFFFFFFFL

    fun i64(): Long {
        val lo = i32().toLong() and 0xFFFFFFFFL
        val hi = i32().toLong()
        return (hi shl 32) or lo
    }

    fun beI32(): Int {
        need(4)
        val v = ((buf[pos].toInt() and 0xFF) shl 24) or
            ((buf[pos + 1].toInt() and 0xFF) shl 16) or
            ((buf[pos + 2].toInt() and 0xFF) shl 8) or
            (buf[pos + 3].toInt() and 0xFF)
        pos += 4
        return v
    }

    fun beI64(): Long {
        val hi = beI32().toLong()
        val lo = beI32().toLong() and 0xFFFFFFFFL
        return (hi shl 32) or lo
    }

    fun bytes(n: Int): ByteArray {
        need(n)
        return buf.copyOfRange(pos, pos + n).also { pos += n }
    }

    fun align(n: Int = 4) {
        pos += (n - pos % n) % n
    }

    /** A zero-terminated UTF-8 string. */
    fun cString(): String {
        val start = pos
        while (true) {
            need(1)
            if (buf[pos++].toInt() == 0) break
        }
        return String(buf, start, pos - 1 - start, Charsets.UTF_8)
    }
}

/** Growable little-endian output, aligned relative to its own start. */
class LeWriter(capacity: Int = 256) {
    private var buf = ByteArray(capacity)
    var size = 0
        private set

    private fun room(n: Int) {
        if (size + n > buf.size) buf = buf.copyOf(maxOf(buf.size * 2, size + n))
    }

    fun u8(v: Int) {
        room(1)
        buf[size++] = v.toByte()
    }

    fun i16(v: Int) {
        room(2)
        buf[size++] = v.toByte()
        buf[size++] = (v shr 8).toByte()
    }

    fun i32(v: Int) {
        room(4)
        buf[size++] = v.toByte()
        buf[size++] = (v shr 8).toByte()
        buf[size++] = (v shr 16).toByte()
        buf[size++] = (v shr 24).toByte()
    }

    fun i64(v: Long) {
        i32(v.toInt())
        i32((v ushr 32).toInt())
    }

    fun beI32(v: Int) {
        room(4)
        buf[size++] = (v shr 24).toByte()
        buf[size++] = (v shr 16).toByte()
        buf[size++] = (v shr 8).toByte()
        buf[size++] = v.toByte()
    }

    fun beI64(v: Long) {
        beI32((v ushr 32).toInt())
        beI32(v.toInt())
    }

    fun bytes(v: ByteArray, offset: Int = 0, length: Int = v.size - offset) {
        room(length)
        System.arraycopy(v, offset, buf, size, length)
        size += length
    }

    fun align(n: Int = 4) {
        val pad = (n - size % n) % n
        room(pad)
        size += pad // the buffer is zero filled past size
    }

    fun cString(v: String) {
        bytes(v.toByteArray(Charsets.UTF_8))
        u8(0)
    }

    fun toByteArray(): ByteArray = buf.copyOf(size)
}
