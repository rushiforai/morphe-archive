package tools.sunbird.patches

import app.morphe.patcher.patch.PatchException
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * The loader's name inside the APK. It replaces `liblog.so` in the host's `DT_NEEDED`
 * list, so it is the same length (9 bytes) to fit the `.dynstr` entry in place. The
 * loader itself depends on `liblog.so`, which keeps the host's log imports bound.
 */
const val INJECTED = "libplm.so"
private const val REPLACED = "liblog.so"
private const val DT_NEEDED = 1L

/**
 * Renames the host library's single `DT_NEEDED` `liblog.so` to `libplm.so` in place, so
 * Android loads the loader at `dlopen` and its constructor starts the runtime. Both names
 * are 9 bytes, so the `.dynstr` entry is rewritten without moving anything. Throws when
 * the one expected entry is missing or appears more than once.
 */
fun renameHostDependency(elf: ByteArray) {
    val at = neededNameOffset(elf)
    INJECTED.toByteArray(Charsets.US_ASCII).copyInto(elf, at)
}

/** File offset of the `liblog.so` string the host's single `DT_NEEDED` entry names. */
private fun neededNameOffset(elf: ByteArray): Int {
    if (elf.size < 5 || elf[0] != 0x7f.toByte() || elf[1] != 'E'.code.toByte() ||
        elf[2] != 'L'.code.toByte() || elf[3] != 'F'.code.toByte()
    ) {
        throw PatchException("Host library is not an ELF file.")
    }
    val is64 = elf[4].toInt() == 2
    val buffer = ByteBuffer.wrap(elf).order(ByteOrder.LITTLE_ENDIAN)

    val dynamic = sectionRange(buffer, is64, ".dynamic")
        ?: throw PatchException("Host library has no .dynamic section.")
    val strings = sectionRange(buffer, is64, ".dynstr")
        ?: throw PatchException("Host library has no .dynstr section.")
    val stringsEnd = strings.first + strings.second

    // Elf64_Dyn and Elf32_Dyn are two words each, 8 bytes in ELF64 and 4 in ELF32.
    val word = if (is64) 8 else 4
    val needle = "$REPLACED\u0000".toByteArray(Charsets.US_ASCII)

    val hits = mutableListOf<Int>()
    var entry = dynamic.first
    while (entry + 2 * word <= dynamic.first + dynamic.second) {
        val tag = readWord(buffer, entry, word)
        val value = readWord(buffer, entry + word, word)
        if (tag == DT_NEEDED) {
            val at = strings.first + value.toInt()
            if (at in strings.first until stringsEnd && matches(elf, at, needle)) {
                hits.add(at)
            }
        }
        entry += 2 * word
    }

    if (hits.size != 1) {
        throw PatchException("Expected one DT_NEEDED $REPLACED in the host library, found ${hits.size}.")
    }
    return hits[0]
}

/** File offset and size of the named section, or null when it is absent. */
private fun sectionRange(buffer: ByteBuffer, is64: Boolean, name: String): Pair<Int, Int>? {
    val shoff = if (is64) buffer.getLong(0x28) else buffer.getInt(0x20).toLong()
    val shentsize = (if (is64) buffer.getShort(0x3a) else buffer.getShort(0x2e)).toInt() and 0xffff
    val shnum = (if (is64) buffer.getShort(0x3c) else buffer.getShort(0x30)).toInt() and 0xffff
    val shstrndx = (if (is64) buffer.getShort(0x3e) else buffer.getShort(0x32)).toInt() and 0xffff

    val offsetField = if (is64) 0x18 else 0x10
    val sizeField = if (is64) 0x20 else 0x14
    val header = { index: Int -> (shoff + index.toLong() * shentsize).toInt() }

    val stringTable = readWord(buffer, header(shstrndx) + offsetField, if (is64) 8 else 4).toInt()
    for (index in 0 until shnum) {
        val entry = header(index)
        val nameOffset = buffer.getInt(entry)
        if (sectionName(buffer, stringTable + nameOffset) == name) {
            val offset = readWord(buffer, entry + offsetField, if (is64) 8 else 4).toInt()
            val size = readWord(buffer, entry + sizeField, if (is64) 8 else 4).toInt()
            return offset to size
        }
    }
    return null
}

/** Reads a little-endian word of `width` bytes (4 or 8) as an unsigned value. */
private fun readWord(buffer: ByteBuffer, at: Int, width: Int): Long =
    if (width == 8) buffer.getLong(at) else buffer.getInt(at).toLong() and 0xffff_ffffL

/** The null-terminated ASCII section name at `at` in the section header string table. */
private fun sectionName(buffer: ByteBuffer, at: Int): String {
    val bytes = buffer.array()
    var end = at
    while (end < bytes.size && bytes[end].toInt() != 0) end++
    return String(bytes, at, end - at, Charsets.US_ASCII)
}

/** Whether `needle` sits at `at` in `data`. */
private fun matches(data: ByteArray, at: Int, needle: ByteArray): Boolean {
    if (at + needle.size > data.size) return false
    for (offset in needle.indices) {
        if (data[at + offset] != needle[offset]) return false
    }
    return true
}
