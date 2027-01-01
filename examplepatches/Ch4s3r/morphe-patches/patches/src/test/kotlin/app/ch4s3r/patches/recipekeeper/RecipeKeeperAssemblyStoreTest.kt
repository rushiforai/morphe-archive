package app.ch4s3r.patches.recipekeeper

import app.morphe.patcher.patch.PatchException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class RecipeKeeperAssemblyStoreTest {
    @Test
    fun `forces the pro licence across head and core while leaving other assemblies untouched`() {
        val untouchedBefore = byteArrayOf(1, 2, 3, 4, 5, 6, 7, 8)
        val untouchedAfter = byteArrayOf(9, 10, 11, 12, 13, 14, 15, 16)
        val headAnchor = recipeKeeperAssemblyPatches.first { it.name == "RecipeKeeper.dll" }.anchor
        val head = filler(16) + headAnchor + filler(16) + isProUpgradeLicenseActivePatch.find + filler(16)
        val core = filler(40) + isProPatch.find + filler(24) + maxRecipesPatch.find + filler(40)

        val patched =
            patchRecipeKeeperAssemblyStore(buildAssemblyStore(listOf(untouchedBefore, head, core, untouchedAfter)))

        val patchedHead = assemblyContaining(patched, isProUpgradeLicenseActivePatch.replacement)
        assertTrue(indexOf(patchedHead, isProUpgradeLicenseActivePatch.replacement) >= 0, "licence getter forced true")
        assertEquals(-1, indexOf(patchedHead, isProUpgradeLicenseActivePatch.find), "original licence getter gone")

        val patchedCore = assemblyContaining(patched, isProPatch.replacement)
        assertTrue(indexOf(patchedCore, isProPatch.replacement) >= 0, "IsPro body replaced")
        assertTrue(indexOf(patchedCore, maxRecipesPatch.replacement) >= 0, "MaxRecipes body replaced")
        assertEquals(-1, indexOf(patchedCore, isProPatch.find), "original IsPro body gone")
        assertEquals(-1, indexOf(patchedCore, maxRecipesPatch.find), "original MaxRecipes body gone")

        assertAssemblyPresent(patched, untouchedBefore)
        assertAssemblyPresent(patched, untouchedAfter)
        assertStoreIsConsistent(patched)
    }

    @Test
    fun `rejects an app build whose gate methods do not match`() {
        val unrelatedCore = filler(64)
        assertFailsWith<PatchException> {
            patchRecipeKeeperAssemblyStore(buildAssemblyStore(listOf(unrelatedCore)))
        }
    }

    @Test
    fun `rejects a build that is missing any one gate method`() {
        // Head licence getter is absent, so the patch must refuse to apply a partial unlock.
        val coreOnly = filler(40) + isProPatch.find + filler(24) + maxRecipesPatch.find + filler(40)
        assertFailsWith<PatchException> {
            patchRecipeKeeperAssemblyStore(buildAssemblyStore(listOf(coreOnly)))
        }
    }

    @Test
    fun `decompresses an LZ4 block that uses a back-reference match`() {
        // literals "abc" then match(offset=3, length=9) -> "abcabcabcabc"
        val block = byteArrayOf(0x35, 'a'.code.toByte(), 'b'.code.toByte(), 'c'.code.toByte(), 0x03, 0x00)
        val decoded = lz4DecompressBlock(block, 0, block.size, 12)
        assertEquals("abcabcabcabc", String(decoded, Charsets.US_ASCII))
    }

    // --- store fixture helpers ---

    private val payloadOffset = 0x4000
    private val descriptorSize = 28
    private val namesLength = 8

    private fun buildAssemblyStore(assemblies: List<ByteArray>): ByteArray {
        val blocks = assemblies.mapIndexed { index, bytes -> xalzBlock(index, bytes) }
        val headerLength = 20 + assemblies.size * descriptorSize + namesLength

        val store = ArrayList<Byte>()
        putAscii(store, "XABA")
        putIntLe(store, 1)
        putIntLe(store, assemblies.size)
        putIntLe(store, assemblies.size * 2)
        putIntLe(store, 0) // index size

        var dataOffset = headerLength
        val offsets = IntArray(assemblies.size)
        for (index in blocks.indices) {
            offsets[index] = dataOffset
            putIntLe(store, index)
            putIntLe(store, dataOffset)
            putIntLe(store, blocks[index].size)
            repeat(4) { putIntLe(store, 0) }
            dataOffset += blocks[index].size
        }
        repeat(namesLength) { store.add(0) }
        blocks.forEach { block -> block.forEach { store.add(it) } }

        val storeBytes = store.toByteArray()
        val sectionHeaderTableOffset = payloadOffset + storeBytes.size

        val file = ByteArray(sectionHeaderTableOffset + 2 * 64)
        file[0] = 0x7F; file[1] = 'E'.code.toByte(); file[2] = 'L'.code.toByte(); file[3] = 'F'.code.toByte()
        file[4] = 2 // ELF64
        file[5] = 1 // little-endian
        writeLongLe(file, 0x28, sectionHeaderTableOffset.toLong())
        System.arraycopy(storeBytes, 0, file, payloadOffset, storeBytes.size)
        // section header 1 = payload (sh_offset at +24, sh_size at +32)
        writeLongLe(file, sectionHeaderTableOffset + 64 + 24, payloadOffset.toLong())
        writeLongLe(file, sectionHeaderTableOffset + 64 + 32, storeBytes.size.toLong())
        return file
    }

    private fun xalzBlock(descriptorIndex: Int, data: ByteArray): ByteArray {
        val out = ArrayList<Byte>()
        putAscii(out, "XALZ")
        putIntLe(out, descriptorIndex)
        putIntLe(out, data.size)
        appendLiteralLz4(out, data)
        return out.toByteArray()
    }

    private fun appendLiteralLz4(out: MutableList<Byte>, data: ByteArray) {
        val length = data.size
        if (length < 15) {
            out.add((length shl 4).toByte())
        } else {
            out.add(0xF0.toByte())
            var remaining = length - 15
            while (remaining >= 255) {
                out.add(255.toByte()); remaining -= 255
            }
            out.add(remaining.toByte())
        }
        data.forEach { out.add(it) }
    }

    private fun assemblyContaining(file: ByteArray, needle: ByteArray): ByteArray {
        val store = storeOf(file)
        val entryCount = readIntLe(store, 8)
        val indexSize = readIntLe(store, 16)
        val descriptorTableOffset = 20 + indexSize
        for (entry in 0 until entryCount) {
            val base = descriptorTableOffset + entry * descriptorSize
            val offset = readIntLe(store, base + 4)
            val size = readIntLe(store, base + 8)
            val block = store.copyOfRange(offset, offset + size)
            val raw = if (String(block, 0, 4, Charsets.US_ASCII) == "XALZ") {
                lz4DecompressBlock(block, 12, block.size - 12, readIntLe(block, 8))
            } else {
                block
            }
            if (indexOf(raw, needle) >= 0) return raw
        }
        error("assembly with needle not found")
    }

    private fun assertAssemblyPresent(file: ByteArray, assembly: ByteArray) {
        assertTrue(indexOf(assemblyContaining(file, assembly), assembly) >= 0)
    }

    private fun assertStoreIsConsistent(file: ByteArray) {
        val store = storeOf(file)
        val entryCount = readIntLe(store, 8)
        val descriptorTableOffset = 20 + readIntLe(store, 16)
        val offsets = (0 until entryCount).map { readIntLe(store, descriptorTableOffset + it * descriptorSize + 4) }
        val sizes = (0 until entryCount).map { readIntLe(store, descriptorTableOffset + it * descriptorSize + 8) }
        val ordered = offsets.indices.sortedBy { offsets[it] }
        for (i in 0 until ordered.size - 1) {
            val current = ordered[i]
            assertEquals(offsets[current] + sizes[current], offsets[ordered[i + 1]], "blocks contiguous")
        }
        val last = ordered.last()
        assertEquals(offsets[last] + sizes[last], store.size, "last block reaches store end")

        val sectionHeaderTableOffset = readLongLe(file, 0x28).toInt()
        assertEquals(payloadOffset + store.size, sectionHeaderTableOffset, "e_shoff updated")
        assertEquals(store.size.toLong(), readLongLe(file, sectionHeaderTableOffset + 64 + 32), "payload sh_size updated")
    }

    private fun storeOf(file: ByteArray): ByteArray =
        file.copyOfRange(payloadOffset, readLongLe(file, 0x28).toInt())

    private fun filler(length: Int) = ByteArray(length) { 0x2A }

    private fun indexOf(haystack: ByteArray, needle: ByteArray): Int {
        val last = haystack.size - needle.size
        for (start in 0..last) {
            var matched = true
            for (j in needle.indices) if (haystack[start + j] != needle[j]) { matched = false; break }
            if (matched) return start
        }
        return -1
    }

    private fun putAscii(out: MutableList<Byte>, text: String) = text.forEach { out.add(it.code.toByte()) }
    private fun putIntLe(out: MutableList<Byte>, value: Int) {
        for (i in 0 until 4) out.add((value ushr (8 * i)).toByte())
    }

    private fun readIntLe(buffer: ByteArray, offset: Int): Int =
        (buffer[offset].toInt() and 0xFF) or
            ((buffer[offset + 1].toInt() and 0xFF) shl 8) or
            ((buffer[offset + 2].toInt() and 0xFF) shl 16) or
            ((buffer[offset + 3].toInt() and 0xFF) shl 24)

    private fun readLongLe(buffer: ByteArray, offset: Int): Long {
        var value = 0L
        for (i in 0 until 8) value = value or ((buffer[offset + i].toLong() and 0xFF) shl (8 * i))
        return value
    }

    private fun writeLongLe(buffer: ByteArray, offset: Int, value: Long) {
        for (i in 0 until 8) buffer[offset + i] = (value ushr (8 * i)).toByte()
    }

    private fun List<Byte>.toByteArray(): ByteArray = ByteArray(size) { this[it] }
}
