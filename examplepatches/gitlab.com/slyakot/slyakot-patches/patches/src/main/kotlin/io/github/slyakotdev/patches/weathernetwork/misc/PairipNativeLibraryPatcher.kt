package io.github.slyakotdev.patches.weathernetwork.misc

import hoodles.morphe.patches.shared.misc.pairip.native.RelocationEntry
import java.io.File
import java.io.InputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Patch data for one PairIP-encrypted arm64 library in the 7.18.1.11215 build. */
internal data class PairipLibrarySpec(
    val key: String,
    val fileName: String,
    val textOffset: Long,
    val dataOffset: Int,
)

internal object PairipNativeLibraryPatcher {
    // .text XOR covers the first 0xc7b0 bytes in all three libraries. Section
    // offsets are from the original 7.18.1.11215 config.arm64_v8a split.
    private val KESTREAM_SIZE = 0xc7b0

    val libraries = listOf(
        PairipLibrarySpec("comScore", "libcomScore.so", 0xc2200L, 0x1c5330),
        PairipLibrarySpec("embrace", "libembrace-native.so", 0x9e26cL, 0x156d18),
        PairipLibrarySpec("quickjs", "libquickjs.so", 0x3f310L, 0xcd728),
    )

    fun bundled(name: String): InputStream =
        PairipNativeLibraryPatcher::class.java.classLoader?.getResourceAsStream("weathernetwork/$name")
            ?: error("Missing bundled resource weathernetwork/$name")

    fun patch(file: File, spec: PairipLibrarySpec, workspace: File) {
        val keystream = bundled("pairip/${spec.key}.ks").use { it.readBytes() }
        check(keystream.size == KESTREAM_SIZE) {
            "Unexpected keystream size for ${spec.fileName}: ${keystream.size}"
        }
        val dataPatch = bundled("pairip/${spec.key}.data").use { it.readBytes() }
        check(dataPatch.size % 5 == 0) {
            "Malformed .data patch for ${spec.fileName}"
        }

        // XOR the encrypted start of .text and apply PairIP's non-relocation .data
        // bytes before adding the stripped GOT relocations.
        RandomAccessFile(file, "rw").use { raf ->
            val text = ByteArray(KESTREAM_SIZE)
            raf.seek(spec.textOffset)
            raf.readFully(text)
            for (i in 0 until KESTREAM_SIZE) {
                text[i] = (text[i].toInt() xor keystream[i].toInt()).toByte()
            }
            raf.seek(spec.textOffset)
            raf.write(text)

            val patch = ByteBuffer.wrap(dataPatch).order(ByteOrder.LITTLE_ENDIAN)
            while (patch.remaining() >= 5) {
                val offset = patch.int
                val value = patch.get()
                check(offset >= 0) { "Invalid .data offset $offset in ${spec.fileName}" }
                raf.seek(spec.dataOffset.toLong() + offset)
                raf.write(value.toInt())
            }
        }

        val relocations = bundled("pairip/${spec.key}.relocs").bufferedReader(Charsets.UTF_8)
            .useLines { lines ->
                lines.mapNotNull { line ->
                    val trimmed = line.trim()
                    if (trimmed.isEmpty()) return@mapNotNull null
                    val parts = trimmed.split(Regex("\\s+"))
                    check(parts.size == 2) { "Malformed relocation line: $line" }
                    RelocationEntry(parts[0].toLong(), parts[1])
                }.toList()
            }
        check(relocations.isNotEmpty()) { "No relocations bundled for ${spec.fileName}" }
        check(NativeElfPatcher.addRelocations(file, relocations, workspace)) {
            "Could not add ELF relocations to ${spec.fileName}"
        }
    }

    fun pairipcoreStub(): ByteArray =
        bundled("libpairipcore_stub.so").use { it.readBytes() }
}
