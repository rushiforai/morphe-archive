package app.ch4s3r.patches.recipekeeper

import app.morphe.patcher.patch.PatchException

/**
 * Recipe Keeper is a .NET-for-Android app. Its feature gating lives in managed CIL that is
 * LZ4-packed into the `XABA` assembly store held in the `payload` section of
 * `lib/<abi>/libassembly-store.so`. These helpers unpack that store, rewrite the Pro-gate
 * method bodies across the affected assemblies, and repack the store — storing each patched
 * assembly uncompressed so only an LZ4 decompressor is needed, no compressor.
 *
 * The root licence signal is `RecipeKeeper.DataModel.Licensing.get_IsProUpgradeLicenseActive`
 * in the head assembly; every other check (the recipe-limit gate, sync, and
 * `RecipeKeeper.Core.DataModel.LicensingCore.IsPro` / `MaxRecipes`) reads it. Forcing it true,
 * and forcing the Core aggregates directly as defence in depth, unlocks every Pro feature.
 * The caller must also drop the matching `libaot-*.dll.so` images so Mono JIT-compiles the
 * patched IL instead of running the original AOT-compiled (and cross-assembly inlined) code.
 */

private const val PAYLOAD_FILE_OFFSET = 0x4000
private const val ELF_CLASS_64 = 2
private const val SECTION_HEADER_SIZE = 64
private const val ASSEMBLY_STORE_DESCRIPTOR_SIZE = 28

private val XABA_MAGIC = byteArrayOf('X'.code.toByte(), 'A'.code.toByte(), 'B'.code.toByte(), 'A'.code.toByte())
private val XALZ_MAGIC = byteArrayOf('X'.code.toByte(), 'A'.code.toByte(), 'L'.code.toByte(), 'Z'.code.toByte())

/**
 * A method body to rewrite: [find] is the full tiny-format body (header byte + IL), and
 * [replacement] is a constant-return body of exactly the same length (padded with `nop`).
 * The bodies carry build-specific metadata tokens, so a mismatch means a different build.
 */
internal class MethodBodyPatch(val find: ByteArray, val replacement: ByteArray, val name: String) {
    init {
        require(find.size == replacement.size) { "$name: find and replacement must be equal length" }
    }
}

private fun returnTrueBody(originalBody: ByteArray, name: String) =
    MethodBodyPatch(originalBody, byteArrayOf(originalBody[0], 0x17, 0x2A) + ByteArray(originalBody.size - 3), name)

// RecipeKeeper.DataModel.Licensing.get_IsProUpgradeLicenseActive: ldarg.0; ldfld; ret  ->  true
internal val isProUpgradeLicenseActivePatch =
    returnTrueBody(hexToBytes("1e027b700300042a"), "Licensing.get_IsProUpgradeLicenseActive")

// RecipeKeeper.Core.DataModel.LicensingCore.get_IsPro  ->  true
internal val isProPatch = returnTrueBody(
    hexToBytes(
        "da28db0200066fd90300062c0c28db0200066fdb0300062d1c28db0200066fd90300062d0e28db0200066fda03000616fe012a162a172a",
    ),
    "LicensingCore.get_IsPro",
)

// RecipeKeeper.Core.DataModel.LicensingCore.get_MaxRecipes  ->  Int32.MaxValue
internal val maxRecipesPatch = MethodBodyPatch(
    find = hexToBytes("8628db0200066fd90300062c0f28db0200066fdb0300062d031f142a20ffffff7f2a"),
    replacement = byteArrayOf(0x86.toByte(), 0x20, 0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x7F, 0x2A) + ByteArray(27),
    name = "LicensingCore.get_MaxRecipes",
)

/**
 * A set of [patches] that all live in one assembly, located by its store-unique [anchor] method
 * body. Anchoring on a whole assembly is necessary because a short getter body (e.g. the licence
 * getter) is not unique across the ~100 assemblies in the store, only within its own assembly.
 */
internal class AssemblyPatch(val anchor: ByteArray, val name: String, val patches: List<MethodBodyPatch>)

// RecipeKeeper.dll (head): located by set_IsProUpgradeLicenseActive's body, unique across the store.
private val headAssemblyAnchor =
    hexToBytes("9a02037d70030004027b7003000428dd09000a027b6b0300042c0b027b6b0300046f5f0d00062a")

internal val recipeKeeperAssemblyPatches = listOf(
    AssemblyPatch(headAssemblyAnchor, "RecipeKeeper.dll", listOf(isProUpgradeLicenseActivePatch)),
    AssemblyPatch(isProPatch.find, "RecipeKeeper.Core.dll", listOf(isProPatch, maxRecipesPatch)),
)

/**
 * Patch the assembly store `.so`: rewrite every gate method across the assemblies that contain
 * them and return the rebuilt `.so` bytes. Throws [PatchException] if the store or any gate
 * method cannot be found (e.g. a different app build).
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

    val patchedAssemblies = HashMap<Int, ByteArray>()
    val appliedGroups = HashSet<String>()
    for (entry in 0 until entryCount) {
        var assembly = decompressAssembly(store, dataOffsets[entry], dataSizes[entry])
        var changed = false
        for (group in recipeKeeperAssemblyPatches) {
            if (indexOf(assembly, group.anchor, 0) < 0) continue
            if (!appliedGroups.add(group.name)) {
                throw PatchException("${group.name}: identifying anchor matched in more than one assembly")
            }
            for (patch in group.patches) {
                assembly = applyMethodPatch(assembly, patch)
            }
            changed = true
        }
        if (changed) patchedAssemblies[entry] = assembly
    }
    for (group in recipeKeeperAssemblyPatches) {
        if (group.name !in appliedGroups) {
            throw PatchException("${group.name}: expected gate methods not found (unexpected app build)")
        }
    }

    val newStore = rebuildStore(store, descriptorTableOffset, entryCount, dataOffsets, dataSizes, patchedAssemblies)

    setPayloadSectionSize(sectionHeaderTable, newStore.size)
    val head = assemblyStore.copyOf(PAYLOAD_FILE_OFFSET)
    writeLongLe(head, 0x28, (PAYLOAD_FILE_OFFSET + newStore.size).toLong())
    return concat(head, newStore, sectionHeaderTable)
}

/** Rewrite the data region in data-offset order, substituting patched (uncompressed) assemblies. */
private fun rebuildStore(
    store: ByteArray,
    descriptorTableOffset: Int,
    entryCount: Int,
    dataOffsets: IntArray,
    dataSizes: IntArray,
    patchedAssemblies: Map<Int, ByteArray>,
): ByteArray {
    val entriesByOffset = (0 until entryCount).sortedBy { dataOffsets[it] }
    val regionStart = dataOffsets[entriesByOffset.first()]

    val newOffsets = IntArray(entryCount)
    val newSizes = IntArray(entryCount)
    val blocks = ArrayList<ByteArray>(entryCount)
    var cursor = regionStart
    for (entry in entriesByOffset) {
        val block = patchedAssemblies[entry]
            ?: store.copyOfRange(dataOffsets[entry], dataOffsets[entry] + dataSizes[entry])
        newOffsets[entry] = cursor
        newSizes[entry] = block.size
        blocks.add(block)
        cursor += block.size
    }

    val header = store.copyOf(regionStart)
    for (entry in 0 until entryCount) {
        val base = descriptorTableOffset + entry * ASSEMBLY_STORE_DESCRIPTOR_SIZE
        writeIntLe(header, base + 4, newOffsets[entry])
        writeIntLe(header, base + 8, newSizes[entry])
    }

    val parts = ArrayList<ByteArray>(blocks.size + 1)
    parts.add(header)
    parts.addAll(blocks)
    return concat(*parts.toTypedArray())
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
    if (first < 0) {
        throw PatchException("${patch.name}: method body not found in the target assembly")
    }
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
