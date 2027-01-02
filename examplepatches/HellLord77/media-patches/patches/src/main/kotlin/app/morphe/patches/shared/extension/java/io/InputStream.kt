package app.morphe.patches.shared.extension.java.io

import java.io.EOFException
import java.io.IOException
import java.io.InputStream

// https://github.com/openjdk/jdk/blob/master/src/java.base/share/classes/java/io/InputStream.java
@Throws(IOException::class)
fun InputStream.skipNBytesCompat(n: Long) {
    var n = n
    while (n > 0) {
        when (val ns = skip(n)) {
            in 1..n -> {
                n -= ns
            }

            0L -> {
                if (read() == -1) {
                    throw EOFException()
                }
                n--
            }

            else -> {
                throw IOException("Unable to skip exactly")
            }
        }
    }
}
