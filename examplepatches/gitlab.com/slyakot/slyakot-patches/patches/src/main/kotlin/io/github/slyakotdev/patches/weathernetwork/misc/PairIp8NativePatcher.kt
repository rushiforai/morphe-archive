package io.github.slyakotdev.patches.weathernetwork.misc

import java.io.File
import java.io.InputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Applies the recovered PairIP native `.data` patches for 8.0.0.12544. */
internal object PairIp8NativePatcher {
    private const val RESOURCE_PREFIX = "weathernetwork/pairip8/"

    /**
     * PairIP encrypts small `.data` blocks of these libraries; the native
     * library's DT_INIT runs a VM program at load time to decrypt them. The
     * recovered plaintext bytes are stored as a compact (file offset, length,
     * bytes) table.
     */
    val libraries = listOf(
        "libreactnative.so" to "reactnative.patch",
        "libhermesvm.so" to "hermesvm.patch",
    )

    fun bundled(name: String): InputStream =
        PairIp8NativePatcher::class.java.classLoader?.getResourceAsStream("$RESOURCE_PREFIX$name")
            ?: error("Missing bundled resource $RESOURCE_PREFIX$name")

    fun patch(library: File, patchResource: String) {
        val bytes = bundled(patchResource).use { it.readBytes() }
        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val count = buffer.int
        check(count in 1..1000) { "Malformed PairIP 8.0 patch table: $count entries" }
        RandomAccessFile(library, "rw").use { file ->
            repeat(count) {
                val offset = buffer.int.toLong() and 0xffffffffL
                val length = buffer.int
                check(length in 1..4096) { "Malformed patch entry length: $length" }
                val data = ByteArray(length)
                buffer.get(data)
                file.seek(offset)
                file.write(data)
            }
        }
        check(!buffer.hasRemaining()) { "Trailing data in PairIP 8.0 patch table" }
    }
}
