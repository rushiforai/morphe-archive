package app.ch4s3r.patches.recipekeeper

import app.morphe.patcher.patch.PatchException

/**
 * Recipe Keeper is a .NET-for-Android app. Its feature gating lives in managed CIL inside
 * `RecipeKeeper.Core.dll`, which is LZ4-packed into the `XABA` assembly store held in the
 * `payload` section of `lib/<abi>/libassembly-store.so`. These helpers unpack that store,
 * rewrite the two Pro-gate method bodies, and repack the store — storing the patched
 * assembly uncompressed so only an LZ4 decompressor is needed, no compressor.
 *
 * Gate methods in `RecipeKeeper.Core.DataModel.LicensingCore` (build 3.46.1.0 / vc105):
 *   get_IsPro       -> return true           (unlocks sync and every IsPro check)
 *   get_MaxRecipes  -> return Int32.MaxValue (removes the 20-recipe free cap)
 */

private const val PAYLOAD_FILE_OFFSET = 0x4000
private const val ELF_CLASS_64 = 2
private const val SECTION_HEADER_SIZE = 64
private const val ASSEMBLY_STORE_DESCRIPTOR_SIZE = 28

private val XABA_MAGIC = byteArrayOf('X'.code.toByte(), 'A'.code.toByte(), 'B'.code.toByte(), 'A'.code.toByte())
private val XALZ_MAGIC = byteArrayOf('X'.code.toByte(), 'A'.code.toByte(), 'L'.code.toByte(), 'Z'.code.toByte())

/**
 * Each entry is the full method body (tiny-format header byte + IL) to find, and the
 * replacement body of exactly the same length (constant-return IL padded with `nop`).
 * The bodies carry build-specific metadata tokens, so a mismatch means a different build.
 */
internal val isProPatch = MethodBodyPatch(
    find = hexToBytes(
        "da" +
            "28db0200066fd90300062c0c" +
            "28db0200066fdb0300062d1c" +
            "28db0200066fd90300062d0e" +
            "28db0200066fda03000616fe012a162a172a",
    ),
    replacement = byteArrayOf(0xDA.toByte(), 0x17, 0x2A) + ByteArray(52),
    name = "LicensingCore.get_IsPro",
)

internal val maxRecipesPatch = MethodBodyPatch(
    find = hexToBytes(
        "86" +
            "28db0200066fd90300062c0f" +
            "28db0200066fdb0300062d03" +
            "1f142a20ffffff7f2a",
    ),
    replacement = byteArrayOf(0x86.toByte(), 0x20, 0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x7F, 0x2A) + ByteArray(27),
    name = "LicensingCore.get_MaxRecipes",
)

internal class MethodBodyPatch(val find: ByteArray, val replacement: ByteArray, val name: String) {
    init {
        require(find.size == replacement.size) { "$name: find and replacement must be equal length" }
    }
}

/**
 * Patch the assembly store `.so`: rewrite the two gate methods in the assembly that contains
 * them and return the rebuilt `.so` bytes. Throws [PatchException] if the store, the target
 * assembly, or a method body cannot be found (e.g. a different app build).
 */
fun patchRecipeKeeperAssemblyStore(assemblyStore: ByteArray): ByteArray {
    if (assemblyStore[4].toInt() != ELF_CLASS_64) {
        throw PatchException("libassembly-store.so is not a 64-bit ELF; only arm64-v8a is supported")
    }

    val sectionHeaderTableOffset = readLongLe(assemblyStore, 0x28).toInt()
    val store = assemblyStore.copyOfRange(PAYLOAD_FILE_OFFSET, sectionHeaderTableOffset)
    val sectionHeaderTable = assemblyStore.copyOfRange(sectionHeaderTableOffset, assemblyStore.size)

    if (!regionEquals(store, 0, XABA_MAGIC)) {
        throw PatchException("payload section does not start with an XABA assembly store")
    }
    val entryCount = readIntLe(store, 8)
    val indexSize = readIntLe(store, 16)
    val descriptorTableOffset = 20 + indexSize

    val dataOffsets = IntArray(entryCount)
    val dataSizes = IntArray(entryCount)
    for (entry in 0 until entryCount) {
        val base = descriptorTableOffset + entry * ASSEMBLY_STORE_DESCRIPTOR_SIZE
        dataOffsets[entry] = readIntLe(store, base + 4)
        dataSizes[entry] = readIntLe(store, base + 8)
    }

    val coreEntry = findAssemblyContaining(store, dataOffsets, dataSizes, isProPatch.find)
        ?: throw PatchException("RecipeKeeper.Core assembly not found in the store")

    var patchedAssembly = decompressAssembly(store, dataOffsets[coreEntry], dataSizes[coreEntry])
    patchedAssembly = applyMethodPatch(patchedAssembly, isProPatch)
    patchedAssembly = applyMethodPatch(patchedAssembly, maxRecipesPatch)

    val coreDataOffset = dataOffsets[coreEntry]
    val coreOldSize = dataSizes[coreEntry]
    val sizeDelta = patchedAssembly.size - coreOldSize

    for (entry in 0 until entryCount) {
        if (dataOffsets[entry] > coreDataOffset) dataOffsets[entry] += sizeDelta
    }
    dataSizes[coreEntry] = patchedAssembly.size

    val regionStart = firstDataOffset(descriptorTableOffset, entryCount, store)

    val header = store.copyOf(regionStart)
    for (entry in 0 until entryCount) {
        val base = descriptorTableOffset + entry * ASSEMBLY_STORE_DESCRIPTOR_SIZE
        writeIntLe(header, base + 4, dataOffsets[entry])
        writeIntLe(header, base + 8, dataSizes[entry])
    }

    val prefixData = store.copyOfRange(regionStart, coreDataOffset)
    val suffixData = store.copyOfRange(coreDataOffset + coreOldSize, store.size)
    val newStore = concat(header, prefixData, patchedAssembly, suffixData)

    setPayloadSectionSize(sectionHeaderTable, newStore.size)
    val head = assemblyStore.copyOf(PAYLOAD_FILE_OFFSET)
    writeLongLe(head, 0x28, (PAYLOAD_FILE_OFFSET + newStore.size).toLong())

    return concat(head, newStore, sectionHeaderTable)
}

private fun firstDataOffset(descriptorTableOffset: Int, entryCount: Int, store: ByteArray): Int {
    var smallest = Int.MAX_VALUE
    for (entry in 0 until entryCount) {
        val offset = readIntLe(store, descriptorTableOffset + entry * ASSEMBLY_STORE_DESCRIPTOR_SIZE + 4)
        if (offset in 1 until smallest) smallest = offset
    }
    return smallest
}

private fun findAssemblyContaining(
    store: ByteArray,
    dataOffsets: IntArray,
    dataSizes: IntArray,
    needle: ByteArray,
): Int? {
    for (entry in dataOffsets.indices) {
        val assembly = decompressAssembly(store, dataOffsets[entry], dataSizes[entry])
        if (indexOf(assembly, needle, 0) >= 0) return entry
    }
    return null
}

private fun decompressAssembly(store: ByteArray, offset: Int, size: Int): ByteArray {
    if (!regionEquals(store, offset, XALZ_MAGIC)) {
        return store.copyOfRange(offset, offset + size)
    }
    val uncompressedSize = readIntLe(store, offset + 8)
    return lz4DecompressBlock(store, offset + 12, size - 12, uncompressedSize)
}

private fun applyMethodPatch(assembly: ByteArray, patch: MethodBodyPatch): ByteArray {
    val first = indexOf(assembly, patch.find, 0)
    if (first < 0) throw PatchException("${patch.name}: method body not found (unexpected app build)")
    if (indexOf(assembly, patch.find, first + 1) >= 0) {
        throw PatchException("${patch.name}: method body matched more than once")
    }
    val result = assembly.copyOf()
    System.arraycopy(patch.replacement, 0, result, first, patch.replacement.size)
    return result
}

private fun setPayloadSectionSize(sectionHeaderTable: ByteArray, newSize: Int) {
    val sectionCount = sectionHeaderTable.size / SECTION_HEADER_SIZE
    var patched = false
    for (section in 0 until sectionCount) {
        val base = section * SECTION_HEADER_SIZE
        if (readLongLe(sectionHeaderTable, base + 24).toInt() == PAYLOAD_FILE_OFFSET) {
            writeLongLe(sectionHeaderTable, base + 32, newSize.toLong())
            patched = true
        }
    }
    if (!patched) throw PatchException("payload section header not found in the ELF")
}

/** Standard LZ4 block decompression into a buffer of exactly [uncompressedSize] bytes. */
internal fun lz4DecompressBlock(source: ByteArray, sourceOffset: Int, sourceLength: Int, uncompressedSize: Int): ByteArray {
    val output = ByteArray(uncompressedSize)
    var input = sourceOffset
    val inputEnd = sourceOffset + sourceLength
    var outputPosition = 0

    while (outputPosition < uncompressedSize) {
        val token = source[input++].toInt() and 0xFF

        var literalLength = token ushr 4
        if (literalLength == 15) {
            var next: Int
            do {
                next = source[input++].toInt() and 0xFF
                literalLength += next
            } while (next == 255)
        }
        System.arraycopy(source, input, output, outputPosition, literalLength)
        input += literalLength
        outputPosition += literalLength
        if (outputPosition >= uncompressedSize) break

        val matchOffset = (source[input++].toInt() and 0xFF) or ((source[input++].toInt() and 0xFF) shl 8)
        var matchLength = token and 0x0F
        if (matchLength == 15) {
            var next: Int
            do {
                next = source[input++].toInt() and 0xFF
                matchLength += next
            } while (next == 255)
        }
        matchLength += 4

        var matchPosition = outputPosition - matchOffset
        repeat(matchLength) {
            output[outputPosition++] = output[matchPosition++]
        }
        if (input > inputEnd) throw PatchException("corrupt LZ4 block while decompressing assembly")
    }
    return output
}

internal fun hexToBytes(hex: String): ByteArray {
    val result = ByteArray(hex.length / 2)
    for (i in result.indices) {
        result[i] = hex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
    }
    return result
}

private fun indexOf(haystack: ByteArray, needle: ByteArray, from: Int): Int {
    val last = haystack.size - needle.size
    var start = from
    while (start <= last) {
        var matched = true
        for (j in needle.indices) {
            if (haystack[start + j] != needle[j]) {
                matched = false
                break
            }
        }
        if (matched) return start
        start++
    }
    return -1
}

private fun regionEquals(buffer: ByteArray, offset: Int, expected: ByteArray): Boolean {
    if (offset < 0 || offset + expected.size > buffer.size) return false
    for (i in expected.indices) if (buffer[offset + i] != expected[i]) return false
    return true
}

private fun readIntLe(buffer: ByteArray, offset: Int): Int =
    (buffer[offset].toInt() and 0xFF) or
        ((buffer[offset + 1].toInt() and 0xFF) shl 8) or
        ((buffer[offset + 2].toInt() and 0xFF) shl 16) or
        ((buffer[offset + 3].toInt() and 0xFF) shl 24)

private fun writeIntLe(buffer: ByteArray, offset: Int, value: Int) {
    buffer[offset] = value.toByte()
    buffer[offset + 1] = (value ushr 8).toByte()
    buffer[offset + 2] = (value ushr 16).toByte()
    buffer[offset + 3] = (value ushr 24).toByte()
}

private fun readLongLe(buffer: ByteArray, offset: Int): Long {
    var value = 0L
    for (i in 0 until 8) value = value or ((buffer[offset + i].toLong() and 0xFF) shl (8 * i))
    return value
}

private fun writeLongLe(buffer: ByteArray, offset: Int, value: Long) {
    for (i in 0 until 8) buffer[offset + i] = (value ushr (8 * i)).toByte()
}

private fun concat(vararg parts: ByteArray): ByteArray {
    val result = ByteArray(parts.sumOf { it.size })
    var position = 0
    for (part in parts) {
        System.arraycopy(part, 0, result, position, part.size)
        position += part.size
    }
    return result
}
