package app.morphe.patches.shared.extension.java.io

import java.io.FileInputStream
import java.io.IOException
import kotlin.math.min

// https://github.com/openjdk/jdk/blob/master/src/java.base/share/classes/java/io/FilterInputStream.java
@Throws(IOException::class)
fun FileInputStream.readNBytesCompat(len: Int): ByteArray {
    require(len >= 0) { "len < 0" }
    if (len == 0) return ByteArray(0)

    val length = channel.size()
    val position = channel.position()
    val size = length - position

    if (length <= 0 || size <= 0) return readNBytesCompat(len)

    val capacity = min(len.toLong(), size).toInt()
    val buf = ByteArray(capacity)

    var remaining = capacity
    var nread = 0
    var n: Int
    do {
        n = read(buf, nread, remaining)
        if (n > 0) {
            nread += n
            remaining -= n
        } else if (n == 0) {
            val b = read().toByte()
            if (b.toInt() == -1) break
            buf[nread++] = b
            remaining--
        }
    } while (n >= 0 && remaining > 0)
    return if (capacity == nread) buf else buf.copyOf(nread)
}
