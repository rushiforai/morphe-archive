package app.stickwarlegacy.patches.license

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.charset.StandardCharsets
import java.security.MessageDigest

/**
 * Repairs the three PairIP-hardened native libraries offline.
 *
 * Google's PairIP adds an encrypted DT_INIT routine to libunity.so, libil2cpp.so and
 * libdiscord_partner_sdk.so. At runtime that routine decrypts protected code/data
 * regions, restores the GOT slots whose .rela.plt entries were removed from the ELF,
 * and then returns. It also refuses to run on a repacked APK, which makes the native
 * libraries unusable without the original Google Play signature.
 *
 * This patcher:
 *  - applies the decrypted code/data bytes recovered from the original signed runtime,
 *  - recreates the removed JUMP_SLOT relocations and symbol table entries,
 *  - neutralizes the PairIP DT_INIT stub.
 */
internal object NativeLibraryPatcher {
    private const val RESOURCE_NAME = "stickwarlegacy/native_patches.bin"

    private val EXPECTED_ORIGINAL_SHA256 = mapOf(
        "lib/arm64-v8a/libunity.so" to "2f8fe61dac7b1e28cfc2fce3525a849d49144a0f0954b190b76fed54f75cc096",
        "lib/arm64-v8a/libil2cpp.so" to "a104a9a32d0b55334680f9b96ecac0904f14dfc52051cbb176dac433737e659e",
        "lib/arm64-v8a/libdiscord_partner_sdk.so" to "1a7c79ead1901fc01fe77477e8782f189e1286d0c7be10b8b388f9fe6be8e44a",
    )

    private const val PT_LOAD = 1
    private const val PT_DYNAMIC = 2
    private const val PT_PHDR = 6
    private const val PF_R = 4
    private const val SHT_DYNSYM = 11

    private const val DT_PLTRELSZ = 2L
    private const val DT_STRTAB = 5L
    private const val DT_SYMTAB = 6L
    private const val DT_STRSZ = 10L
    private const val DT_INIT = 12L
    private const val DT_JMPREL = 23L
    private const val DT_VERSYM = 0x6ffffff0L

    private const val R_AARCH64_JUMP_SLOT = 0x402L
    private const val PAGE_ALIGN = 0x4000L
    private const val BTI_C = 0xd503245f.toInt()
    private const val RET = 0xd65f03c0.toInt()

    private data class BytePatch(val fileOffset: Int, val bytes: ByteArray)
    private data class Relocation(val slot: Long, val symbolType: Int, val name: String)
    private data class LibraryPatch(
        val path: String,
        val bytePatches: List<BytePatch>,
        val relocations: List<Relocation>,
    )
    private data class Phdr(
        var type: Int,
        var flags: Int,
        var offset: Long,
        var vaddr: Long,
        var paddr: Long,
        var filesz: Long,
        var memsz: Long,
        var align: Long,
    )

    fun applyTo(context: ResourcePatchContext) {
        val patches = loadPatches()
        for (library in patches) {
            val expected = EXPECTED_ORIGINAL_SHA256[library.path]
                ?: throw PatchException("Unsupported native library in patch data: ${library.path}")
            val file = context.get(library.path, true)
            val original = file.readBytes()
            if (sha256(original) != expected) {
                throw PatchException("Unsupported ${library.path}; expected Stick War: Legacy 2026.1.3480")
            }
            file.writeBytes(repairLibrary(original, library))
        }
    }

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { (it.toInt() and 0xff).toString(16).padStart(2, '0') }

    private fun loadPatches(): List<LibraryPatch> {
        val stream = NativeLibraryPatcher::class.java.classLoader
            ?.getResourceAsStream(RESOURCE_NAME)
            ?: throw PatchException("Native patch data resource \"$RESOURCE_NAME\" not found")
        val buffer = ByteBuffer.wrap(stream.use { it.readBytes() }).order(ByteOrder.LITTLE_ENDIAN)
        val magic = ByteArray(4).also(buffer::get)
        if (!magic.contentEquals("SWNP".toByteArray(Charsets.US_ASCII))) {
            throw PatchException("Invalid native patch data magic")
        }
        val version = buffer.int
        if (version != 1) throw PatchException("Unsupported native patch data version: $version")

        return List(buffer.int) {
            val path = buffer.readUtf8()
            val bytePatches = List(buffer.int) {
                val offset = buffer.int
                val bytes = ByteArray(buffer.int).also(buffer::get)
                BytePatch(offset, bytes)
            }
            val relocations = List(buffer.int) {
                val slot = buffer.long
                val type = buffer.get().toInt() and 0xff
                Relocation(slot, type, buffer.readUtf8())
            }
            LibraryPatch(path, bytePatches, relocations)
        }
    }

    private fun ByteBuffer.readUtf8(): String {
        val length = short.toInt() and 0xffff
        val bytes = ByteArray(length).also(this::get)
        return String(bytes, StandardCharsets.UTF_8)
    }

    private fun repairLibrary(original: ByteArray, patch: LibraryPatch): ByteArray {
        val patched = original.copyOf()
        for (bytePatch in patch.bytePatches) {
            val end = bytePatch.fileOffset + bytePatch.bytes.size
            if (bytePatch.fileOffset < 0 || end > patched.size) {
                throw PatchException("Native patch out of bounds for ${patch.path}")
            }
            bytePatch.bytes.copyInto(patched, bytePatch.fileOffset)
        }

        val ePhOff = patched.readU64(0x20).toInt()
        val ePhentSize = patched.readU16(0x36)
        val ePhNum = patched.readU16(0x38)
        if (patched.readU32(0) != 0x464c457f || ePhentSize != 56) {
            throw PatchException("Unexpected native library format: ${patch.path}")
        }

        val phdrs = List(ePhNum) { index ->
            val off = ePhOff + index * 56
            Phdr(
                type = patched.readU32(off),
                flags = patched.readU32(off + 4),
                offset = patched.readU64(off + 8),
                vaddr = patched.readU64(off + 16),
                paddr = patched.readU64(off + 24),
                filesz = patched.readU64(off + 32),
                memsz = patched.readU64(off + 40),
                align = patched.readU64(off + 48),
            )
        }

        fun vaddrToOffset(vaddr: Long): Int {
            for (p in phdrs) {
                if (p.type == PT_LOAD && vaddr >= p.vaddr && vaddr < p.vaddr + p.filesz) {
                    return (p.offset + vaddr - p.vaddr).toInt()
                }
            }
            throw PatchException("Unmapped ELF address 0x${vaddr.toString(16)} in ${patch.path}")
        }

        val dynamic = phdrs.firstOrNull { it.type == PT_DYNAMIC }
            ?: throw PatchException("Missing PT_DYNAMIC in ${patch.path}")
        val dynamicTags = mutableMapOf<Long, MutableList<Int>>()
        for (index in 0 until (dynamic.filesz / 16).toInt()) {
            val entryOffset = (dynamic.offset + index * 16L).toInt()
            val tag = patched.readU64(entryOffset)
            if (tag != 0L) {
                dynamicTags.getOrPut(tag) { mutableListOf() }.add(entryOffset)
            }
        }
        fun tagValue(tag: Long): Long =
            dynamicTags[tag]?.firstOrNull()?.let { patched.readU64(it + 8) }
                ?: throw PatchException("Missing dynamic tag 0x${tag.toString(16)} in ${patch.path}")

        fun setTagValue(tag: Long, value: Long) {
            val entries = dynamicTags[tag]
                ?: throw PatchException("Missing dynamic tag 0x${tag.toString(16)} in ${patch.path}")
            for (entryOffset in entries) patched.writeU64(entryOffset + 8, value)
        }

        val symtabVa = tagValue(DT_SYMTAB)
        val strtabVa = tagValue(DT_STRTAB)
        val strSz = tagValue(DT_STRSZ).toInt()
        val versymVa = tagValue(DT_VERSYM)
        val jmprelVa = tagValue(DT_JMPREL)
        val pltRelSz = tagValue(DT_PLTRELSZ).toInt()
        val initVa = tagValue(DT_INIT)

        val symtabOff = vaddrToOffset(symtabVa)
        val strtabOff = vaddrToOffset(strtabVa)
        val versymOff = vaddrToOffset(versymVa)
        val jmprelOff = vaddrToOffset(jmprelVa)

        val eShOff = patched.readU64(0x28).toInt()
        val eShentSize = patched.readU16(0x3a)
        val eShNum = patched.readU16(0x3c)
        var symCount = -1
        for (index in 0 until eShNum) {
            val off = eShOff + index * eShentSize
            if (patched.readU32(off + 4) == SHT_DYNSYM && patched.readU64(off + 16) == symtabVa) {
                symCount = (patched.readU64(off + 32) / 24).toInt()
                break
            }
        }
        if (symCount <= 0) throw PatchException("Could not locate dynamic symbol table in ${patch.path}")

        val originalRelocations = pltRelSz / 24
        val newRelocationCount = patch.relocations.size
        val newSymCount = symCount + newRelocationCount

        class SegmentBuilder {
            val bytes = ByteArrayOutputStream()
            fun addAligned(chunk: ByteArray): Int {
                while (bytes.size() % 8 != 0) bytes.write(0)
                val offset = bytes.size()
                bytes.write(chunk)
                return offset
            }
        }

        val newSymtab = ByteArrayOutputStream(newSymCount * 24).apply {
            write(patched, symtabOff, symCount * 24)
            var nameOffset = strSz
            for (reloc in patch.relocations) {
                val nameBytes = reloc.name.toByteArray(StandardCharsets.ISO_8859_1)
                writeU32(this, nameOffset)
                write(0x10 or (reloc.symbolType and 0xf))
                write(0)
                writeU16(this, 0)
                writeU64(this, 0)
                writeU64(this, 0)
                nameOffset += nameBytes.size + 1
            }
        }.toByteArray()

        val newStrTab = ByteArrayOutputStream().apply {
            write(patched, strtabOff, strSz)
            for (reloc in patch.relocations) {
                write(reloc.name.toByteArray(StandardCharsets.ISO_8859_1))
                write(0)
            }
        }.toByteArray()

        val newVersym = ByteArrayOutputStream(newSymCount * 2).apply {
            write(patched, versymOff, symCount * 2)
            repeat(newRelocationCount) { writeU16(this, 1) }
        }.toByteArray()

        val newJmprel = ByteArrayOutputStream((originalRelocations + newRelocationCount) * 24).apply {
            write(patched, jmprelOff, originalRelocations * 24)
            for ((index, reloc) in patch.relocations.withIndex()) {
                writeU64(this, reloc.slot)
                writeU64(this, ((symCount + index).toLong() shl 32) or R_AARCH64_JUMP_SLOT)
                writeU64(this, 0)
            }
        }.toByteArray()

        val segment = SegmentBuilder()
        val symtabOffsetInSegment = segment.addAligned(newSymtab)
        val versymOffsetInSegment = segment.addAligned(newVersym)
        val strtabOffsetInSegment = segment.addAligned(newStrTab)
        val jmprelOffsetInSegment = segment.addAligned(newJmprel)
        val segmentBytes = segment.bytes.toByteArray()

        val loadSegments = phdrs.filter { it.type == PT_LOAD }
        val newSegmentVaddr = alignUp(loadSegments.maxOf { it.vaddr + it.memsz }, PAGE_ALIGN)
        val newSegmentFileOffset = alignUp(patched.size.toLong(), PAGE_ALIGN)

        setTagValue(DT_SYMTAB, newSegmentVaddr + symtabOffsetInSegment)
        setTagValue(DT_VERSYM, newSegmentVaddr + versymOffsetInSegment)
        setTagValue(DT_STRTAB, newSegmentVaddr + strtabOffsetInSegment)
        setTagValue(DT_STRSZ, newStrTab.size.toLong())
        setTagValue(DT_JMPREL, newSegmentVaddr + jmprelOffsetInSegment)
        setTagValue(DT_PLTRELSZ, newJmprel.size.toLong())

        // Keep the BTI landing pad and turn PairIP's DT_INIT routine into a plain return.
        val initOffset = vaddrToOffset(initVa)
        if (patched.readU32(initOffset) != BTI_C) {
            throw PatchException("Unexpected DT_INIT prologue in ${patch.path}")
        }
        patched.writeU32(initOffset + 4, RET)

        val lastLoadIndex = phdrs.indexOfLast { it.type == PT_LOAD }
        val newPhdrs = phdrs.toMutableList().apply {
            add(
                lastLoadIndex + 1,
                Phdr(
                    type = PT_LOAD,
                    flags = PF_R,
                    offset = newSegmentFileOffset,
                    vaddr = newSegmentVaddr,
                    paddr = newSegmentVaddr,
                    filesz = segmentBytes.size.toLong(),
                    memsz = segmentBytes.size.toLong(),
                    align = PAGE_ALIGN,
                ),
            )
        }
        val newPhnum = newPhdrs.size
        if (ePhOff + newPhnum * 56 > patched.size) {
            throw PatchException("Program header table does not fit in ${patch.path}")
        }
        for ((index, phdr) in newPhdrs.withIndex()) {
            val off = ePhOff + index * 56
            patched.writeU32(off, phdr.type)
            patched.writeU32(off + 4, phdr.flags)
            patched.writeU64(off + 8, phdr.offset)
            patched.writeU64(off + 16, phdr.vaddr)
            patched.writeU64(off + 24, phdr.paddr)
            patched.writeU64(off + 32, phdr.filesz)
            patched.writeU64(off + 40, phdr.memsz)
            patched.writeU64(off + 48, phdr.align)
        }
        patched.writeU16(0x38, newPhnum)
        val phdrTableSize = newPhnum.toLong() * 56
        for ((index, phdr) in newPhdrs.withIndex()) {
            if (phdr.type == PT_PHDR) {
                val off = ePhOff + index * 56
                patched.writeU64(off + 32, phdrTableSize)
                patched.writeU64(off + 40, phdrTableSize)
            }
        }

        val resultSize = newSegmentFileOffset + segmentBytes.size
        if (resultSize > Int.MAX_VALUE) throw PatchException("Patched library too large: ${patch.path}")
        return ByteArray(resultSize.toInt()).apply {
            patched.copyInto(this)
            segmentBytes.copyInto(this, newSegmentFileOffset.toInt())
        }
    }

    private fun alignUp(value: Long, alignment: Long): Long =
        (value + alignment - 1) / alignment * alignment

    private fun ByteArray.readU16(offset: Int): Int =
        (this[offset].toInt() and 0xff) or ((this[offset + 1].toInt() and 0xff) shl 8)

    private fun ByteArray.readU32(offset: Int): Int =
        (this[offset].toInt() and 0xff) or
            ((this[offset + 1].toInt() and 0xff) shl 8) or
            ((this[offset + 2].toInt() and 0xff) shl 16) or
            ((this[offset + 3].toInt() and 0xff) shl 24)

    private fun ByteArray.readU64(offset: Int): Long =
        (readU32(offset).toLong() and 0xffffffffL) or
            (readU32(offset + 4).toLong() shl 32)

    private fun ByteArray.writeU16(offset: Int, value: Int) {
        this[offset] = value.toByte()
        this[offset + 1] = (value ushr 8).toByte()
    }

    private fun ByteArray.writeU32(offset: Int, value: Int) {
        this[offset] = value.toByte()
        this[offset + 1] = (value ushr 8).toByte()
        this[offset + 2] = (value ushr 16).toByte()
        this[offset + 3] = (value ushr 24).toByte()
    }

    private fun ByteArray.writeU64(offset: Int, value: Long) {
        writeU32(offset, value.toInt())
        writeU32(offset + 4, (value ushr 32).toInt())
    }

    private fun writeU16(out: ByteArrayOutputStream, value: Int) {
        out.write(value and 0xff)
        out.write((value ushr 8) and 0xff)
    }

    private fun writeU32(out: ByteArrayOutputStream, value: Int) {
        out.write(value and 0xff)
        out.write((value ushr 8) and 0xff)
        out.write((value ushr 16) and 0xff)
        out.write((value ushr 24) and 0xff)
    }

    private fun writeU64(out: ByteArrayOutputStream, value: Long) {
        writeU32(out, value.toInt())
        writeU32(out, (value ushr 32).toInt())
    }
}
