package io.github.slyakotdev.patches.weathernetwork.shared

import app.morphe.patcher.patch.resourceFile
import java.security.MessageDigest

/** Edits the 8.0.0.12544 Hermes bundle in place and updates its checksum. */
internal fun editHermesBundle8(edit: (ByteArray) -> Unit) {
    val file = resourceFile("assets/index.android.bundle")
    val bytes = file.readBytes()
    check(bytes.size == 14_794_840 && bytes[0] == 0xc6.toByte() && bytes[1] == 0x1f.toByte()) {
        "Unexpected Hermes bundle in The Weather Network 8.0.0.12544"
    }
    edit(bytes)
    // The final 20 bytes are the SHA-1 of the rest of the Hermes bundle.
    val digest = MessageDigest.getInstance("SHA-1")
    digest.update(bytes, 0, bytes.size - 20)
    System.arraycopy(digest.digest(), 0, bytes, bytes.size - 20, 20)
    file.writeBytes(bytes)
}

internal fun readIntLe(bytes: ByteArray, offset: Int): Int =
    (bytes[offset].toInt() and 0xff) or
        ((bytes[offset + 1].toInt() and 0xff) shl 8) or
        ((bytes[offset + 2].toInt() and 0xff) shl 16) or
        ((bytes[offset + 3].toInt() and 0xff) shl 24)

internal fun writeIntLe(bytes: ByteArray, offset: Int, value: Int) {
    bytes[offset] = (value and 0xff).toByte()
    bytes[offset + 1] = ((value ushr 8) and 0xff).toByte()
    bytes[offset + 2] = ((value ushr 16) and 0xff).toByte()
    bytes[offset + 3] = ((value ushr 24) and 0xff).toByte()
}
