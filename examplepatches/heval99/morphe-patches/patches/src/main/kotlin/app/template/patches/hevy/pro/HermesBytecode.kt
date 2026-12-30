package app.template.patches.hevy.pro

import app.morphe.patcher.patch.PatchException

/**
 * Minimal read-only view of a Hermes bytecode (HBC) file, versions 96 and 99 only: the function
 * headers and the string table, which is all the Hevy patch needs. Field order, bitfields and
 * alignment follow BytecodeFileFormat.h of the matching Hermes release; every value is
 * little-endian and every bitfield is LSB-first.
 *
 * - v96: legacy Hermes, tag hermes-2025-09-01-RNv0.82.0-265ef62ff3eb7289d17e366664ac0da82303e101.
 * - v99: Hermes V1, tag hermes-v260318099.0.0 (a20043445be03cb9e0e79709c66ce257e3e090bf; the
 *   format files are identical up to hermes-v260318099.0.9).
 */
internal class HermesBytecode(val bytes: ByteArray) {

    /** A function header, after following the large (overflowed) header when there is one. */
    class Function(
        val id: Int,
        /** File offset of the first bytecode instruction. */
        val offset: Int,
        val paramCount: Int,
        val bytecodeSize: Int,
        /** String id of the function name. */
        val nameId: Int,
        val frameSize: Int,
    )

    /** The parts of the file layout that differ between the supported versions. */
    private class Layout(
        /** u32 fields of BytecodeFileHeader between sourceHash and BytecodeOptions. */
        val headerU32Fields: Int,
        val smallFunctionHeaderSize: Int,
        val largeFunctionHeaderSize: Int,
    )

    val version: Int
    val fileLength: Long
    val functions: List<Function>

    private val layout: Layout
    private val stringCount: Int
    private val smallStringTableStart: Int
    private val overflowStringTableStart: Int
    private val overflowStringCount: Int
    private val stringStorageStart: Int
    private val stringStorageSize: Int

    init {
        if (bytes.size < HEADER_SIZE || u64(0) != MAGIC) {
            throw PatchException("Not a Hermes bytecode file (bad magic)")
        }
        version = u32(8).toInt()
        layout = LAYOUTS[version] ?: throw PatchException(
            "Unsupported Hermes bytecode version $version (only ${LAYOUTS.keys.joinToString()} are supported)",
        )

        // BytecodeFileHeader: magic u64, version u32, sourceHash[20], then u32 fields in this
        // order. The first eight are the same in v96 and v99; only those are kept.
        var cursor = 8 + 4 + 20
        fun next(): Long = u32(cursor).also { cursor += 4 }
        fileLength = next()
        next() // globalCodeIndex
        val functionCount = next().toCount("functionCount")
        val stringKindCount = next().toCount("stringKindCount")
        val identifierCount = next().toCount("identifierCount")
        stringCount = next().toCount("stringCount")
        overflowStringCount = next().toCount("overflowStringCount")
        stringStorageSize = next().toCount("stringStorageSize")
        // v96: bigIntCount, bigIntStorageSize, regExpCount, regExpStorageSize, arrayBufferSize,
        // objKeyBufferSize, objValueBufferSize, segmentID, cjsModuleCount, functionSourceCount,
        // debugInfoOffset (11).
        // v99: arrayBufferSize is literalValueBufferSize and objValueBufferSize is replaced by
        // objShapeTableCount + numStringSwitchImms (12).
        repeat(layout.headerU32Fields - 8) { next() }
        cursor += 1 // BytecodeOptions

        if (fileLength != bytes.size.toLong()) {
            throw PatchException("Hermes header says $fileLength bytes, but the file has ${bytes.size}")
        }

        // The header is padded to a 32-byte boundary (0x80 in both versions); the function
        // headers follow.
        cursor = alignUp(cursor, 32)
        check(cursor == HEADER_SIZE)
        val headerSize = layout.smallFunctionHeaderSize
        if (cursor.toLong() + functionCount.toLong() * headerSize > bytes.size) {
            throw PatchException("Hermes function headers run past the end of the file")
        }
        functions = (0 until functionCount).map { id ->
            val at = cursor + id * headerSize
            if (version == 96) readFunction96(id, at) else readFunction99(id, at)
        }
        cursor += functionCount * headerSize

        // Every following segment is aligned to 4 bytes (BYTECODE_ALIGNMENT = alignof(uint32_t)).
        // Up to the string storage the segments and their entries are the same in v96 and v99.
        cursor = alignUp(cursor, 4) + stringKindCount * 4 // StringKind::Entry, RLE count:31 kind:1
        cursor = alignUp(cursor, 4) + identifierCount * 4 // identifier hashes
        smallStringTableStart = alignUp(cursor, 4)
        cursor = smallStringTableStart + stringCount * 4 // SmallStringTableEntry
        overflowStringTableStart = alignUp(cursor, 4)
        cursor = overflowStringTableStart + overflowStringCount * 8 // OverflowStringTableEntry
        stringStorageStart = alignUp(cursor, 4)
        if (stringStorageStart.toLong() + stringStorageSize > bytes.size) {
            throw PatchException("Hermes string storage runs past the end of the file")
        }
    }

    // v96 SmallFuncHeader, four u32 words:
    //   offset:25 paramCount:7 | bytecodeSizeInBytes:15 functionName:17 |
    //   infoOffset:25 frameSize:7 | environmentSize, highestReadCacheIndex,
    //   highestWriteCacheIndex, flags (u8 each).
    // flags: prohibitInvoke:2 strictMode:1 hasExceptionHandler:1 hasDebugInfo:1 overflowed:1 kind:2.
    private fun readFunction96(id: Int, at: Int): Function {
        val w0 = u32(at)
        val w1 = u32(at + 4)
        val w2 = u32(at + 8)
        val flags = bytes[at + 15].toInt() and 0xFF
        val offset = w0 and 0x1FFFFFFL
        val infoOffset = w2 and 0x1FFFFFFL

        if (((flags shr 5) and 1) == 0) {
            return function(
                id,
                offset = offset,
                paramCount = w0 ushr 25,
                bytecodeSize = w1 and 0x7FFFL,
                nameId = w1 ushr 15,
                frameSize = w2 ushr 25,
            )
        }

        // Overflowed: the large FunctionHeader (all u32: offset, paramCount, bytecodeSizeInBytes,
        // functionName, infoOffset, frameSize, environmentSize, then three u8) lives at
        // (infoOffset << 16) | offset.
        val large = (infoOffset shl 16) or offset
        val at2 = largeHeader(id, large)
        return function(
            id,
            offset = u32(at2),
            paramCount = u32(at2 + 4),
            bytecodeSize = u32(at2 + 8),
            nameId = u32(at2 + 12),
            frameSize = u32(at2 + 20),
        )
    }

    // v99 SmallFuncHeader, 12 bytes:
    //   offset:25 paramCount:5 loopDepth:2 |
    //   bytecodeSizeInBytes:14 functionName:8 numberRegCount:5 nonPtrRegCount:5 |
    //   frameSize, readCacheSize, writeCacheSize:7 privateNameCacheSize:1, flags (u8 each).
    // flags: same bits as v96 (overflowed is bit 5).
    private fun readFunction99(id: Int, at: Int): Function {
        val w0 = u32(at)
        val w1 = u32(at + 4)
        val flags = bytes[at + 11].toInt() and 0xFF
        val nameField = (w1 ushr 14) and 0xFFL

        if (((flags shr 5) and 1) == 0) {
            return function(
                id,
                offset = w0 and 0x1FFFFFFL,
                paramCount = (w0 ushr 25) and 0x1FL,
                bytecodeSize = w1 and 0x3FFFL,
                nameId = nameField,
                frameSize = (bytes[at + 8].toInt() and 0xFF).toLong(),
            )
        }

        // Overflowed: the 24 low bits of offset and the 8 bits of functionName hold the file
        // offset of the large FunctionHeader, (functionName << 24) | offset. That header is packed:
        // u32 offset, paramCount, loopDepth, bytecodeSizeInBytes, functionName, numberRegCount,
        // nonPtrRegCount, frameSize, then u8 readCacheSize, writeCacheSize, privateNameCacheSize,
        // flags.
        if ((w0 and 0x1000000L) != 0L) {
            throw PatchException("Hermes function #$id has a malformed large-header offset")
        }
        val at2 = largeHeader(id, (nameField shl 24) or (w0 and 0xFFFFFFL))
        if (((bytes[at2 + 35].toInt() shr 5) and 1) != 0) {
            throw PatchException("Hermes function #$id large header is itself marked overflowed")
        }
        return function(
            id,
            offset = u32(at2),
            paramCount = u32(at2 + 4),
            bytecodeSize = u32(at2 + 12),
            nameId = u32(at2 + 16),
            frameSize = u32(at2 + 28),
        )
    }

    private fun largeHeader(id: Int, large: Long): Int {
        if (large < 0 || large + layout.largeFunctionHeaderSize > bytes.size) {
            throw PatchException("Hermes function #$id has its large header outside the file")
        }
        return large.toInt()
    }

    private fun function(id: Int, offset: Long, paramCount: Long, bytecodeSize: Long, nameId: Long, frameSize: Long): Function {
        if (offset + bytecodeSize > bytes.size) {
            throw PatchException("Hermes function #$id bytecode runs past the end of the file")
        }
        return Function(id, offset.toInt(), paramCount.toInt(), bytecodeSize.toInt(), nameId.toInt(), frameSize.toInt())
    }

    /** Resolves string [id] through the small string table (and the overflow table if needed). */
    fun string(id: Int): String {
        if (id !in 0 until stringCount) throw PatchException("Hermes string id $id out of range")
        // SmallStringTableEntry: isUTF16:1 offset:23 length:8. Length 0xFF means the offset
        // indexes OverflowStringTableEntry (u32 offset, u32 length).
        val entry = u32(smallStringTableStart + id * 4)
        val utf16 = (entry and 1L) == 1L
        var offset = (entry ushr 1) and 0x7FFFFFL
        var length = entry ushr 24
        if (length == 0xFFL) {
            if (offset >= overflowStringCount) throw PatchException("Hermes string $id has a bad overflow index")
            val overflow = overflowStringTableStart + offset.toInt() * 8
            offset = u32(overflow)
            length = u32(overflow + 4)
        }
        val byteLength = if (utf16) length * 2 else length
        if (offset + byteLength > stringStorageSize) throw PatchException("Hermes string $id runs past the string storage")
        val start = stringStorageStart + offset.toInt()
        return if (utf16) {
            String(bytes, start, byteLength.toInt(), Charsets.UTF_16LE)
        } else {
            String(bytes, start, byteLength.toInt(), Charsets.ISO_8859_1)
        }
    }

    /** The string with this [id], or null when there is none. */
    fun stringOrNull(id: Int): String? = if (id in 0 until stringCount) string(id) else null

    /** Ids of every string-table entry equal to [value]. */
    fun stringIds(value: String): List<Int> = (0 until stringCount).filter { string(it) == value }

    private fun Long.toCount(field: String): Int {
        if (this > bytes.size) throw PatchException("Hermes header field $field is out of range: $this")
        return toInt()
    }

    private fun u32(at: Int): Long =
        (bytes[at].toLong() and 0xFF) or
            ((bytes[at + 1].toLong() and 0xFF) shl 8) or
            ((bytes[at + 2].toLong() and 0xFF) shl 16) or
            ((bytes[at + 3].toLong() and 0xFF) shl 24)

    private fun u64(at: Int): Long = u32(at) or (u32(at + 4) shl 32)

    private fun alignUp(value: Int, alignment: Int): Int = (value + alignment - 1) / alignment * alignment

    companion object {
        private const val MAGIC = 0x1F1903C103BC1FC6L

        /** sizeof(BytecodeFileHeader) in both versions (fields + padding to 32 bytes). */
        private const val HEADER_SIZE = 128

        private val LAYOUTS = mapOf(
            96 to Layout(headerU32Fields = 19, smallFunctionHeaderSize = 16, largeFunctionHeaderSize = 7 * 4 + 3),
            99 to Layout(headerU32Fields = 20, smallFunctionHeaderSize = 12, largeFunctionHeaderSize = 8 * 4 + 4),
        )
    }
}
