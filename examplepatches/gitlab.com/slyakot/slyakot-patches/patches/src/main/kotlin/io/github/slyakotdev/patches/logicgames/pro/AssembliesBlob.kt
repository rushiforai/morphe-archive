package io.github.slyakotdev.patches.logicgames.pro

import java.io.ByteArrayOutputStream

// The LogicGames family apps are .NET for Android (Xamarin) apps. The managed code
// is shipped in assemblies/assemblies.blob (an XABA assembly store), where each
// assembly is an XALZ-wrapped LZ4-compressed PE image. The first entry is the app's
// own DLL (LogicGames.dll, LogicGames2.dll, ParksSeasons.dll, ...).
//
// Both LogicGames patches edit that DLL by decompressing entry 0, applying byte/IL
// edits with per-method prefix checks, re-encoding entry 0 as an XALZ literal-only
// LZ4 block and rebuilding the XABA entry offsets (later entries shift). The edited
// blob is written back STORED (Morphe keeps it uncompressed), as the runtime
// requires. Edits are prefix-checked rather than gated on a whole-DLL checksum so
// the patches compose in any order. Which app is being patched is identified by
// detectLogicGamesProfile (the assemblies manifest names the first assembly).
internal const val ASSEMBLIES_BLOB_PATH = "assemblies/assemblies.blob"
internal const val ASSEMBLIES_MANIFEST_PATH = "assemblies/assemblies.manifest"

private const val XABA_HEADER_SIZE = 20
private const val XABA_ENTRY_SIZE = 24

/**
 * Identify which LogicGames-family app a blob belongs to, from the text of
 * assemblies/assemblies.manifest (its second line names the first assembly, e.g.
 * "LogicGames2"), falling back to the entry count + uncompressed DLL size.
 */
internal fun detectLogicGamesProfile(blob: ByteArray, manifestText: String?): LogicGamesProfile {
    if (manifestText != null) {
        val lines = manifestText.lineSequence().toList()
        if (lines.size > 1) {
            val name = lines[1].trim().split(Regex("\\s+")).lastOrNull()
            LOGICGAMES_PROFILES[name]?.let { return it }
        }
    }
    check(blob.size >= XABA_HEADER_SIZE + XABA_ENTRY_SIZE) { "Assembly store is truncated" }
    val entryCount = blob.u32le(8)
    val firstOffset = blob.u32le(XABA_HEADER_SIZE)
    check(firstOffset + 12 <= blob.size) { "Invalid first XABA entry offset $firstOffset" }
    check(String(blob, firstOffset, 4, Charsets.US_ASCII) == "XALZ") {
        "Expected the first assembly to be XALZ compressed"
    }
    val dllSize = blob.u32le(firstOffset + 8)
    val matches = LOGICGAMES_PROFILES.values.filter {
        it.entryCount == entryCount && it.dllSize == dllSize
    }
    check(matches.size == 1) {
        "Could not identify the app from its assembly store (entries=$entryCount, dllSize=$dllSize)"
    }
    return matches[0]
}

internal enum class IlReturn {
    VOID,
    FALSE,
    TRUE,
    NULL,
}

/**
 * A method body to neutralise inside LogicGames.dll (1.2.4.2).
 *
 * [fileOffset] points at the method body header and [codePrefixHex] is the first bytes of
 * the original IL code, checked before patching so a different DLL fails loudly.
 */
internal class IlMethodPatch(
    val method: String,
    val fileOffset: Int,
    val codeSize: Int,
    val codePrefixHex: String,
    val returnValue: IlReturn,
    // Number of leading IL bytes to keep instead of replacing with NOPs.
    val preservePrefixBytes: Int = 0,
)

internal fun editLogicGamesDll(blob: ByteArray, transform: (ByteArray) -> Unit): ByteArray {
    check(String(blob, 0, 4, Charsets.US_ASCII) == "XABA") { "Not a Xamarin assembly store" }
    check(blob.u32le(4) == 1) { "Unsupported XABA version ${blob.u32le(4)}" }
    val entryCount = blob.u32le(8)
    check(blob.u32le(12) == entryCount) { "Unexpected XABA global entry count ${blob.u32le(12)}" }

    val tableEnd = XABA_HEADER_SIZE + entryCount * XABA_ENTRY_SIZE
    val firstOffset = blob.u32le(XABA_HEADER_SIZE)
    val firstSize = blob.u32le(XABA_HEADER_SIZE + 4)
    check(firstOffset >= tableEnd && firstOffset + firstSize <= blob.size) {
        "Invalid first XABA entry offset/size $firstOffset/$firstSize"
    }
    val entries = (0 until entryCount).map { index ->
        val recordOffset = XABA_HEADER_SIZE + index * XABA_ENTRY_SIZE
        val offset = blob.u32le(recordOffset)
        val size = blob.u32le(recordOffset + 4)
        check(offset >= firstOffset && offset + size <= blob.size) {
            "Invalid XABA entry $index offset/size $offset/$size"
        }
        offset to size
    }
    check(entries.first().first == firstOffset) { "Unexpected XABA entry order" }

    val logicGamesEntry = blob.copyOfRange(firstOffset, firstOffset + firstSize)
    check(String(logicGamesEntry, 0, 4, Charsets.US_ASCII) == "XALZ") {
        "Expected LogicGames.dll to be XALZ compressed"
    }
    val uncompressedSize = logicGamesEntry.u32le(8)

    val logicGamesDll = lz4Decompress(
        logicGamesEntry,
        start = 12,
        length = logicGamesEntry.size - 12,
        outputSize = uncompressedSize,
    )
    transform(logicGamesDll)

    val compressedDll = lz4StoreBlock(logicGamesDll)
    val newEntry = ByteArray(12 + compressedDll.size)
    // Preserve the XALZ magic and descriptor index field.
    System.arraycopy(logicGamesEntry, 0, newEntry, 0, 8)
    newEntry.putU32le(8, logicGamesDll.size)
    System.arraycopy(compressedDll, 0, newEntry, 12, compressedDll.size)

    val otherEntriesSize = entries.drop(1).sumOf { it.second }
    val newBlob = ByteArray(firstOffset + newEntry.size + otherEntriesSize)
    // Header, entry table and descriptors (including the assembly name hashes) are unchanged.
    System.arraycopy(blob, 0, newBlob, 0, firstOffset)

    var writeOffset = firstOffset
    entries.forEachIndexed { index, (oldOffset, oldSize) ->
        val recordOffset = XABA_HEADER_SIZE + index * XABA_ENTRY_SIZE
        if (index == 0) {
            System.arraycopy(newEntry, 0, newBlob, writeOffset, newEntry.size)
            newBlob.putU32le(recordOffset, writeOffset)
            newBlob.putU32le(recordOffset + 4, newEntry.size)
            writeOffset += newEntry.size
        } else {
            System.arraycopy(blob, oldOffset, newBlob, writeOffset, oldSize)
            newBlob.putU32le(recordOffset, writeOffset)
            newBlob.putU32le(recordOffset + 4, oldSize)
            writeOffset += oldSize
        }
    }
    check(writeOffset == newBlob.size) { "Rebuilt assembly store size mismatch" }
    return newBlob
}

internal fun patchIlMethod(dll: ByteArray, patch: IlMethodPatch) {
    val offset = patch.fileOffset
    check(offset >= 0 && offset + patch.codeSize <= dll.size) {
        "Method body ${patch.method} is outside LogicGames.dll"
    }

    val flags = dll[offset].toInt() and 0xFF
    val headerSize: Int
    val maxStack: Int
    val codeSize: Int
    when (flags and 0x3) {
        2 -> {
            // Tiny method header: 1 byte, code size in the upper 6 bits.
            headerSize = 1
            maxStack = 8
            codeSize = flags ushr 2
        }
        3 -> {
            // Fat method header: 12 bytes.
            val flags16 = dll.u16le(offset)
            check((flags16 and 0x8) == 0) {
                "Method ${patch.method} has exception handlers and cannot be patched this way"
            }
            headerSize = 12
            maxStack = dll.u16le(offset + 2)
            codeSize = dll.u32le(offset + 4)
        }
        else -> error("Unknown method header for ${patch.method} at 0x${offset.toString(16)}")
    }
    check(codeSize == patch.codeSize) {
        "Unexpected IL size $codeSize for ${patch.method} (expected ${patch.codeSize})"
    }

    val codeOffset = offset + headerSize
    val expectedPrefix = hexToBytes(patch.codePrefixHex)
    check(dll.copyOfRange(codeOffset, codeOffset + expectedPrefix.size).contentEquals(expectedPrefix)) {
        "Unexpected IL code for ${patch.method} at 0x${offset.toString(16)}"
    }

    // Replace the body with NOPs followed by a straight-line return. The method header
    // (including the local variable signature token) is left untouched.
    val originalCode = dll.copyOfRange(codeOffset, codeOffset + codeSize)
    dll.fill(0, codeOffset, codeOffset + codeSize)
    if (patch.preservePrefixBytes > 0) {
        System.arraycopy(
            originalCode,
            0,
            dll,
            codeOffset,
            patch.preservePrefixBytes,
        )
    }
    when (patch.returnValue) {
        IlReturn.VOID -> {
            dll[codeOffset + codeSize - 1] = 0x2A // ret
        }
        IlReturn.FALSE -> {
            check(maxStack >= 1) { "Method ${patch.method} has max stack 0" }
            dll[codeOffset + codeSize - 2] = 0x16 // ldc.i4.0
            dll[codeOffset + codeSize - 1] = 0x2A // ret
        }
        IlReturn.TRUE -> {
            check(maxStack >= 1) { "Method ${patch.method} has max stack 0" }
            dll[codeOffset + codeSize - 2] = 0x17 // ldc.i4.1
            dll[codeOffset + codeSize - 1] = 0x2A // ret
        }
        IlReturn.NULL -> {
            check(maxStack >= 1) { "Method ${patch.method} has max stack 0" }
            dll[codeOffset + codeSize - 2] = 0x14 // ldnull
            dll[codeOffset + codeSize - 1] = 0x2A // ret
        }
    }
}

private fun lz4Decompress(src: ByteArray, start: Int, length: Int, outputSize: Int): ByteArray {
    val out = ByteArray(outputSize)
    var ip = start
    val end = start + length
    var op = 0
    while (ip < end) {
        val token = src[ip++].toInt() and 0xFF

        var literalLength = token ushr 4
        if (literalLength == 15) {
            while (true) {
                check(ip < end) { "Truncated LZ4 literal length" }
                val b = src[ip++].toInt() and 0xFF
                literalLength += b
                if (b != 255) break
            }
        }
        check(ip + literalLength <= end && op + literalLength <= outputSize) {
            "Invalid LZ4 literal run"
        }
        System.arraycopy(src, ip, out, op, literalLength)
        ip += literalLength
        op += literalLength
        if (ip == end) break

        check(ip + 2 <= end) { "Truncated LZ4 match offset" }
        val matchOffset = (src[ip].toInt() and 0xFF) or ((src[ip + 1].toInt() and 0xFF) shl 8)
        ip += 2
        check(matchOffset in 1..op) { "Invalid LZ4 match offset $matchOffset" }

        var matchLength = token and 0x0F
        if (matchLength == 15) {
            while (true) {
                check(ip < end) { "Truncated LZ4 match length" }
                val b = src[ip++].toInt() and 0xFF
                matchLength += b
                if (b != 255) break
            }
        }
        matchLength += 4
        check(op + matchLength <= outputSize) { "LZ4 match overflows output" }
        var matchPos = op - matchOffset
        repeat(matchLength) {
            out[op++] = out[matchPos++]
        }
    }
    check(op == outputSize) { "Decompressed size $op does not match expected $outputSize" }
    return out
}

// LZ4 block consisting of a single literal run (valid input for LZ4_decompress_safe).
private fun lz4StoreBlock(data: ByteArray): ByteArray {
    val out = ByteArrayOutputStream(data.size + 16)
    val length = data.size
    if (length < 15) {
        out.write(length shl 4)
    } else {
        out.write(0xF0)
        var remaining = length - 15
        while (remaining >= 255) {
            out.write(255)
            remaining -= 255
        }
        out.write(remaining)
    }
    out.write(data)
    return out.toByteArray()
}

internal fun hexToBytes(hex: String): ByteArray {
    require(hex.length % 2 == 0) { "Odd-length hex string" }
    return ByteArray(hex.length / 2) { index ->
        val high = Character.digit(hex[index * 2], 16)
        val low = Character.digit(hex[index * 2 + 1], 16)
        require(high >= 0 && low >= 0) { "Invalid hex string" }
        ((high shl 4) or low).toByte()
    }
}

internal fun ByteArray.u16le(offset: Int): Int =
    (this[offset].toInt() and 0xFF) or ((this[offset + 1].toInt() and 0xFF) shl 8)

internal fun ByteArray.u32le(offset: Int): Int =
    (this[offset].toInt() and 0xFF) or
        ((this[offset + 1].toInt() and 0xFF) shl 8) or
        ((this[offset + 2].toInt() and 0xFF) shl 16) or
        ((this[offset + 3].toInt() and 0xFF) shl 24)

internal fun ByteArray.putU32le(offset: Int, value: Int) {
    this[offset] = (value and 0xFF).toByte()
    this[offset + 1] = ((value ushr 8) and 0xFF).toByte()
    this[offset + 2] = ((value ushr 16) and 0xFF).toByte()
    this[offset + 3] = ((value ushr 24) and 0xFF).toByte()
}
