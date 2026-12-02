package app.morphe.patches.minimilitia

import java.io.File
import java.io.RandomAccessFile

internal data class NativeBinaryPatch(
    val offset: Long,
    val expectedOriginalHex: String,
    val replacementHex: String,
    val description: String,
)

internal object MiniMilitiaNativeEditor {
    fun applyPatches(soFile: File, patches: List<NativeBinaryPatch>) {
        require(soFile.exists()) { "Missing native library: ${soFile.absolutePath}" }

        RandomAccessFile(soFile, "rw").use { raf ->
            val fileLength = raf.length()
            for (patch in patches) {
                val expected = hexToBytes(patch.expectedOriginalHex)
                val replacement = hexToBytes(patch.replacementHex)
                require(expected.size == replacement.size) {
                    "Patch size mismatch for ${patch.description}: ${expected.size} != ${replacement.size}"
                }
                require(patch.offset + expected.size <= fileLength) {
                    "Offset 0x${patch.offset.toString(16)} out of bounds for ${soFile.name} ($fileLength)"
                }

                val actual = ByteArray(expected.size)
                raf.seek(patch.offset)
                raf.readFully(actual)
                if (!actual.contentEquals(expected)) {
                    throw IllegalStateException(
                        "Byte mismatch at 0x${patch.offset.toString(16)} (${patch.description}): " +
                            "expected ${expected.toHex()}, found ${actual.toHex()}",
                    )
                }

                raf.seek(patch.offset)
                raf.write(replacement)
            }
        }
    }

    private fun hexToBytes(hex: String): ByteArray {
        val clean = hex.replace(" ", "")
        require(clean.length % 2 == 0) { "Invalid hex string length: ${clean.length}" }
        return ByteArray(clean.length / 2) { i ->
            clean.substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
    }

    private fun ByteArray.toHex(): String = joinToString(" ") { "%02x".format(it) }
}
