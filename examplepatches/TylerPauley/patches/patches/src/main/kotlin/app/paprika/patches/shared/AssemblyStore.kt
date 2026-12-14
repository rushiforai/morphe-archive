package app.paprika.patches.shared

import app.morphe.patcher.patch.PatchException

/**
 * Reader and writer for the .NET for Android assembly store that ships as
 * `lib/<abi>/libassembly-store.so`.
 *
 * The store is a page-aligned `XABA` payload inside an ELF that the runtime reads as a
 * file: a header, a hash index, one descriptor per assembly, a manifest of assembly
 * file names, and finally the assembly payloads as `XALZ` (LZ4) blobs. Replacing an
 * assembly means rebuilding that payload with corrected descriptor offsets, growing the
 * ELF payload section, and moving the section header table accordingly. The ELF program
 * headers never describe the payload, so only the section header has to follow it.
 */
internal object AssemblyStore {
    private const val STORE_MAGIC = 0x41424158 // "XABA"
    private const val XALZ_MAGIC = 0x5A4C4158 // "XALZ"
    private const val XALZ_HEADER = 12
    private const val DESCRIPTOR_SIZE = 28
    private const val STORE_HEADER_SIZE = 20

    class Edit(val assemblyName: String, val apply: (ByteArray) -> Boolean)

    private class Entry(
        val mappingIndex: Int,
        /**
         * Index of this assembly in the runtime's compressed-assembly descriptor table
         * (`compressed_assembly_descriptors` in `libxamarin-app.so`). The XALZ header
         * carries it and the loader compares the declared uncompressed size against the
         * size recorded there at build time, so it has to survive a rebuild unchanged.
         * It is not the store's descriptor index: entry 0 has 119, Paprika.Android.dll
         * has 118.
         */
        val xalzIndex: Int,
        val dataOffset: Int,
        val dataSize: Int,
        val name: String,
        var content: ByteArray?,
        var modified: Boolean,
    )

    fun patch(store: ByteArray, edits: List<Edit>): ByteArray {
        // armeabi-v7a and x86 stores are ELF32; arm64-v8a and x86_64 stores are ELF64.
        val elf64 = store[4].toInt() == 2
        val sectionHeaders = if (elf64) Bytes.u64(store, 0x28).toInt() else Bytes.u32(store, 0x20)
        val sectionEntrySize = Bytes.u16(store, if (elf64) 0x3A else 0x2E)
        val sectionCount = Bytes.u16(store, if (elf64) 0x3C else 0x30)
        val shstrIndex = Bytes.u16(store, if (elf64) 0x3E else 0x32)
        val offsetField = if (elf64) 24 else 16
        val sizeField = if (elf64) 32 else 20
        val shstrHeader = sectionHeaders + shstrIndex * sectionEntrySize
        val shstrOffset = readPointer(store, shstrHeader + offsetField, elf64)

        fun sectionName(index: Int): String {
            val nameOffset = Bytes.u32(store, sectionHeaders + index * sectionEntrySize)
            val start = shstrOffset + nameOffset
            var end = start
            while (store[end] != 0.toByte()) end++
            return Bytes.ascii(store, start, end)
        }

        var payloadIndex = -1
        for (index in 0 until sectionCount) {
            if (sectionName(index) == "payload") {
                payloadIndex = index
                break
            }
        }
        if (payloadIndex < 0) throw PatchException("The assembly store ELF has no payload section")

        val payloadHeader = sectionHeaders + payloadIndex * sectionEntrySize
        val payloadOffset = readPointer(store, payloadHeader + offsetField, elf64)
        val payloadSize = readPointer(store, payloadHeader + sizeField, elf64)

        if (Bytes.u32(store, payloadOffset) != STORE_MAGIC) {
            throw PatchException("The assembly store does not start with XABA")
        }

        val entryCount = Bytes.u32(store, payloadOffset + 8)
        val indexSize = Bytes.u32(store, payloadOffset + 16)
        val descriptorOffset = payloadOffset + STORE_HEADER_SIZE + indexSize
        val manifestOffset = descriptorOffset + entryCount * DESCRIPTOR_SIZE

        // The manifest is a run of length-prefixed UTF-8 assembly file names, one per
        // descriptor, in descriptor order. It ends where the first payload begins.
        val names = ArrayList<String>(entryCount)
        var cursor = manifestOffset
        repeat(entryCount) {
            val length = Bytes.u32(store, cursor)
            cursor += 4
            names += Bytes.ascii(store, cursor, cursor + length)
            cursor += length
        }

        val entries = ArrayList<Entry>(entryCount)
        for (index in 0 until entryCount) {
            val descriptor = descriptorOffset + index * DESCRIPTOR_SIZE
            val mappingIndex = Bytes.u32(store, descriptor)
            val dataOffset = Bytes.u32(store, descriptor + 4)
            val dataSize = Bytes.u32(store, descriptor + 8)
            // Keep the XALZ header's own descriptor index; see Entry.xalzIndex.
            val xalzIndex = if (dataSize >= XALZ_HEADER) {
                val start = payloadOffset + dataOffset
                if (Bytes.u32(store, start) == XALZ_MAGIC) Bytes.u32(store, start + 4) else mappingIndex
            } else {
                mappingIndex
            }
            entries += Entry(mappingIndex, xalzIndex, dataOffset, dataSize, names[index], null, false)
        }

        val manifest = store.copyOfRange(manifestOffset, cursor)

        for (entry in entries) {
            if (entry.dataSize <= 0) continue
            val start = payloadOffset + entry.dataOffset
            val end = start + entry.dataSize
            if (end > payloadOffset + payloadSize) {
                throw PatchException("Assembly store entry ${entry.name} runs past the payload section")
            }
            val content = readEntry(store, start, entry.dataSize, entry.name)
            val applicable = edits.filter { it.assemblyName == entry.name }
            if (applicable.isEmpty()) continue
            var changed = false
            for (edit in applicable) {
                if (edit.apply(content)) changed = true
            }
            entry.content = content
            entry.modified = changed
        }

        val dataOffsetBase = STORE_HEADER_SIZE + indexSize + entryCount * DESCRIPTOR_SIZE + manifest.size
        val blobs = ArrayList<ByteArray>(entryCount)
        val newOffsets = IntArray(entryCount)
        val newSizes = IntArray(entryCount)
        var offset = dataOffsetBase

        for ((index, entry) in entries.withIndex()) {
            if (entry.dataSize <= 0) {
                newOffsets[index] = 0
                newSizes[index] = 0
                blobs += ByteArray(0)
                continue
            }
            val blob = if (entry.modified) {
                encodeEntry(checkedNotNull(entry.content), entry.xalzIndex)
            } else {
                store.copyOfRange(payloadOffset + entry.dataOffset, payloadOffset + entry.dataOffset + entry.dataSize)
            }
            newOffsets[index] = offset
            newSizes[index] = blob.size
            offset += blob.size
            blobs += blob
        }

        val newPayload = Bytes.Buffer(offset)
        newPayload.write(store, payloadOffset, STORE_HEADER_SIZE)
        newPayload.write(store, payloadOffset + STORE_HEADER_SIZE, indexSize)
        for ((index, entry) in entries.withIndex()) {
            val descriptor = Bytes.Buffer(DESCRIPTOR_SIZE)
            descriptor.write(fromInt(entry.mappingIndex))
            descriptor.write(fromInt(newOffsets[index]))
            descriptor.write(fromInt(newSizes[index]))
            descriptor.write(ByteArray(16))
            newPayload.write(descriptor.toByteArray())
        }
        newPayload.write(manifest)
        for (blob in blobs) newPayload.write(blob)

        val payload = newPayload.toByteArray()

        // Prove the rebuilt store decodes back to exactly what the edits produced before
        // any of it reaches the APK.
        for ((index, entry) in entries.withIndex()) {
            if (!entry.modified) continue
            val expected = checkedNotNull(entry.content)
            if (newOffsets[index] + newSizes[index] > payload.size) {
                throw PatchException(
                    "Store layout overflow for ${entry.name}: entry ${index} ends at " +
                        "${newOffsets[index] + newSizes[index]} in a ${payload.size} byte payload",
                )
            }
            val decoded = readEntry(payload, newOffsets[index], newSizes[index], entry.name)
            if (!decoded.contentEquals(expected)) {
                throw PatchException("The rebuilt assembly store does not decode ${entry.name} back")
            }
        }

        return rebuildElf(store, payloadOffset, payloadSize, payload, sectionHeaders, payloadHeader)
    }

    private fun readEntry(store: ByteArray, start: Int, size: Int, name: String): ByteArray {
        if (Bytes.u32(store, start) != XALZ_MAGIC) {
            return store.copyOfRange(start, start + size)
        }
        val uncompressed = Bytes.u32(store, start + 8)
        return try {
            Lz4Block.decompress(store, start + XALZ_HEADER, size - XALZ_HEADER, uncompressed)
        } catch (error: IllegalStateException) {
            throw PatchException("Could not unpack ${name}: ${error.message}")
        }
    }

    private fun encodeEntry(content: ByteArray, mappingIndex: Int): ByteArray {
        val compressed = try {
            Lz4Block.compressVerified(content)
        } catch (error: IllegalStateException) {
            throw PatchException("Could not repack the patched assembly: ${error.message}")
        }
        val blob = Bytes.Buffer(XALZ_HEADER + compressed.size)
        blob.write(fromInt(XALZ_MAGIC))
        blob.write(fromInt(mappingIndex))
        blob.write(fromInt(content.size))
        blob.write(compressed)
        return blob.toByteArray()
    }

    private fun rebuildElf(
        original: ByteArray,
        payloadOffset: Int,
        payloadSize: Int,
        payload: ByteArray,
        sectionHeaders: Int,
        payloadHeader: Int,
    ): ByteArray {
        val elf64 = original[4].toInt() == 2
        val delta = payload.size - payloadSize
        val tailStart = payloadOffset + payloadSize
        val tail = original.size - tailStart
        val output = ByteArray(original.size + delta)

        System.arraycopy(original, 0, output, 0, payloadOffset)
        System.arraycopy(payload, 0, output, payloadOffset, payload.size)
        System.arraycopy(original, tailStart, output, payloadOffset + payload.size, tail)

        val newSectionHeaders = sectionHeaders + delta
        val newPayloadHeader = newSectionHeaders + payloadHeader - sectionHeaders
        if (elf64) {
            Bytes.putU64(output, 0x28, newSectionHeaders.toLong())
            Bytes.putU64(output, newPayloadHeader + 32, payload.size.toLong())
        } else {
            Bytes.putU32(output, 0x20, newSectionHeaders)
            Bytes.putU32(output, newPayloadHeader + 20, payload.size)
        }
        return output
    }

    private fun readPointer(store: ByteArray, offset: Int, elf64: Boolean): Int =
        if (elf64) Bytes.u64(store, offset).toInt() else Bytes.u32(store, offset)

    private fun fromInt(value: Int): ByteArray {
        val bytes = ByteArray(4)
        Bytes.putU32(bytes, 0, value)
        return bytes
    }

    private fun checkedNotNull(value: ByteArray?): ByteArray =
        value ?: throw PatchException("Assembly store entry content was not read")
}
