package app.dimen.patches.deresute.shared

import app.morphe.patcher.patch.PatchException
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Matches a single 32-bit AArch64 instruction word.
 */
internal sealed interface WordMatcher {
    fun matches(word: Int): Boolean

    /** Number of fixed bits for picking a high-selectivity anchor when scanning. */
    val selectivity: Int

    class Exact(val value: Int) : WordMatcher {
        override fun matches(word: Int) = word == value
        override val selectivity: Int = 32
    }

    class Masked(val value: Int, val mask: Int) : WordMatcher {
        override fun matches(word: Int) = (word and mask) == value
        override val selectivity: Int = Integer.bitCount(mask)
    }

    class AnyOf(private vararg val options: WordMatcher) : WordMatcher {
        override fun matches(word: Int) = options.any { it.matches(word) }
        override val selectivity: Int = 0
    }
}

internal object Arm64 {
    const val NOP = 0xD503201F.toInt()
    const val RET = 0xD65F03C0.toInt()

    /** Any `bl <rel26>`. */
    val BL: WordMatcher = WordMatcher.Masked(0x94000000.toInt(), 0xFC000000.toInt())

    /** Any `b <rel26>`. */
    val B: WordMatcher = WordMatcher.Masked(0x14000000, 0xFC000000.toInt())

    fun exact(word: Int): WordMatcher = WordMatcher.Exact(word)
    fun masked(value: Int, mask: Int): WordMatcher = WordMatcher.Masked(value, mask)
    fun anyOf(vararg options: WordMatcher): WordMatcher = WordMatcher.AnyOf(*options)

    /** `adrp x<rd>, #page` */
    fun adrp(rd: Int): WordMatcher = WordMatcher.Masked(0x90000000.toInt() or rd, 0x9F00001F.toInt())

    /** `add x<rd>, x<rn>, #imm` (with optional LSL #12) */
    fun addX(rd: Int, rn: Int): WordMatcher = WordMatcher.Masked(0x91000000.toInt() or (rn shl 5) or rd, 0xFF8003FF.toInt())

    /** `ldr x<rt>, [x<rn>, #imm]` (unsigned offset) */
    fun ldrX(rt: Int, rn: Int): WordMatcher = WordMatcher.Masked(0xF9400000.toInt() or (rn shl 5) or rt, 0xFFC003FF.toInt())

    /** `str x<rt>, [x<rn>, #imm]` (unsigned offset) */
    fun strX(rt: Int, rn: Int): WordMatcher = WordMatcher.Masked(0xF9000000.toInt() or (rn shl 5) or rt, 0xFFC003FF.toInt())

    /** `ldr w<rt>, [x<rn>, #imm]` (unsigned offset) */
    fun ldrW(rt: Int, rn: Int): WordMatcher = WordMatcher.Masked(0xB9400000.toInt() or (rn shl 5) or rt, 0xFFC003FF.toInt())

    /** `str w<rt>, [x<rn>, #imm]` (unsigned offset) */
    fun strW(rt: Int, rn: Int): WordMatcher = WordMatcher.Masked(0xB9000000.toInt() or (rn shl 5) or rt, 0xFFC003FF.toInt())

    /** `ldur x<rt>, [x<rn>, #simm9]` */
    fun ldurX(rt: Int, rn: Int): WordMatcher = WordMatcher.Masked(0xF8400000.toInt() or (rn shl 5) or rt, 0xFFE00FFF.toInt())

    /** `ldrb w<rt>, [x<rn>, #imm]` (unsigned offset) */
    fun ldrb(rt: Int, rn: Int): WordMatcher = WordMatcher.Masked(0x39400000 or (rn shl 5) or rt, 0xFFC003FF.toInt())

    /** `strb w<rt>, [x<rn>, #imm]` (unsigned offset) */
    fun strb(rt: Int, rn: Int): WordMatcher = WordMatcher.Masked(0x39000000 or (rn shl 5) or rt, 0xFFC003FF.toInt())

    /** `ldr s<rt>, [x<rn>, #imm]` (unsigned offset) */
    fun ldrS(rt: Int, rn: Int): WordMatcher = WordMatcher.Masked(0xBD400000.toInt() or (rn shl 5) or rt, 0xFFC003FF.toInt())

    /** `cbz x<rt>, #rel19` */
    fun cbzX(rt: Int): WordMatcher = WordMatcher.Masked(0xB4000000.toInt() or rt, 0xFF00001F.toInt())

    /** `cbnz w<rt>, #rel19` */
    fun cbnzW(rt: Int): WordMatcher = WordMatcher.Masked(0x35000000 or rt, 0xFF00001F.toInt())

    /** `tbnz w<rt>, #<bit>, #rel14` (bit < 32) */
    fun tbnz(rt: Int, bit: Int): WordMatcher = WordMatcher.Masked(0x37000000 or (bit shl 19) or rt, 0xFFF8001F.toInt())

    /** Any `movz w<rd>, #imm16` (hw = 0). */
    fun movzWAny(rd: Int): WordMatcher = WordMatcher.Masked(0x52800000 or rd, 0xFFE0001F.toInt())

    /** Encodes `movz w<rd>, #imm16` (0..65535). */
    fun movzW(rd: Int, imm16: Int): Int {
        require(imm16 in 0..0xFFFF) { "movz immediate out of range: $imm16" }
        return 0x52800000 or (imm16 shl 5) or (rd and 0x1F)
    }

    /** Encodes `movz w<rd>, #imm16, lsl #16`. */
    fun movzWHigh(rd: Int, imm16: Int): Int {
        require(imm16 in 0..0xFFFF) { "movz high immediate out of range: $imm16" }
        return 0x52A00000 or (imm16 shl 5) or (rd and 0x1F)
    }
}

/**
 * Minimal ELF64 PT_LOAD segment table for resolving AArch64 PC-relative (`adrp`+`add`/`ldr`)
 * references into `.rodata` without loading the full binary into memory.
 */
internal class Elf64Map private constructor(
    private val loads: List<Segment>,
) {
    private class Segment(val fileOffset: Long, val vaddr: Long, val fileSize: Long)

    fun fileOffsetToVaddr(fileOffset: Long): Long? {
        for (seg in loads) {
            if (fileOffset >= seg.fileOffset && fileOffset < seg.fileOffset + seg.fileSize) {
                return seg.vaddr + (fileOffset - seg.fileOffset)
            }
        }
        return null
    }

    fun vaddrToFileOffset(vaddr: Long): Long? {
        for (seg in loads) {
            if (vaddr >= seg.vaddr && vaddr < seg.vaddr + seg.fileSize) {
                return seg.fileOffset + (vaddr - seg.vaddr)
            }
        }
        return null
    }

    private fun decodeAdrpPage(adrpWord: Int, adrpFileOffset: Long): Long? {
        if ((adrpWord and 0x9F000000.toInt()) != 0x90000000.toInt()) return null
        val pc = fileOffsetToVaddr(adrpFileOffset) ?: return null
        val immlo = (adrpWord ushr 29) and 0x3
        val immhi = (adrpWord ushr 5) and 0x7FFFF
        var imm = (immhi shl 2) or immlo
        if ((imm and (1 shl 20)) != 0) imm -= (1 shl 21)
        return (pc and 0xFFF.inv().toLong()) + (imm.toLong() shl 12)
    }

    /** Resolves an `adrp xN` + `add xN, xN, #imm` pair to its target virtual address. */
    fun decodeAdrpAdd(file: RandomAccessFile, adrpFileOffset: Long, addFileOffset: Long = adrpFileOffset + 4L): Long? {
        val w0 = file.readWordLE(adrpFileOffset)
        val w1 = file.readWordLE(addFileOffset)
        if ((w1 and 0xFF800000.toInt()) != 0x91000000.toInt()) return null
        val rd = w0 and 0x1F
        val rn = (w1 ushr 5) and 0x1F
        if (rd != rn) return null
        val page = decodeAdrpPage(w0, adrpFileOffset) ?: return null
        var imm = (w1 ushr 10) and 0xFFF
        if (((w1 ushr 22) and 1) != 0) imm = imm shl 12
        return page + imm.toLong()
    }

    /** Resolves an `adrp xN` + `ldr sM, [xN, #imm]` pair to its target virtual address. */
    fun decodeAdrpLdrS(file: RandomAccessFile, adrpFileOffset: Long, ldrFileOffset: Long = adrpFileOffset + 4L): Long? {
        val w0 = file.readWordLE(adrpFileOffset)
        val w1 = file.readWordLE(ldrFileOffset)
        if ((w1 and 0xFFC00000.toInt()) != 0xBD400000.toInt()) return null
        val rd = w0 and 0x1F
        val rn = (w1 ushr 5) and 0x1F
        if (rd != rn) return null
        val page = decodeAdrpPage(w0, adrpFileOffset) ?: return null
        val imm = ((w1 ushr 10) and 0xFFF) shl 2
        return page + imm.toLong()
    }

    /** Checks whether a NUL-terminated ASCII/UTF-8 string at [vaddr] equals [expected] + NUL. */
    fun matchesCStringAt(file: RandomAccessFile, vaddr: Long, expected: String): Boolean {
        val fileOffset = vaddrToFileOffset(vaddr) ?: return false
        val expectedBytes = expected.toByteArray(Charsets.UTF_8)
        if (fileOffset < 0 || fileOffset + expectedBytes.size + 1 > file.length()) return false
        val actual = ByteArray(expectedBytes.size + 1)
        file.seek(fileOffset)
        file.readFully(actual)
        for (i in expectedBytes.indices) {
            if (actual[i] != expectedBytes[i]) return false
        }
        return actual[expectedBytes.size] == 0.toByte()
    }

    /** Checks whether the 32-bit little-endian float bits at [vaddr] equal [expectedBits]. */
    fun matchesFloatBitsAt(file: RandomAccessFile, vaddr: Long, expectedBits: Int): Boolean {
        val fileOffset = vaddrToFileOffset(vaddr) ?: return false
        if (fileOffset < 0 || fileOffset + 4 > file.length()) return false
        return file.readWordLE(fileOffset) == expectedBits
    }

    companion object {
        private const val PT_LOAD = 1

        fun parse(file: RandomAccessFile): Elf64Map {
            if (file.length() < 64) {
                throw PatchException("libil2cpp.so is truncated or not a valid ELF64 binary.")
            }
            val ehdr = ByteArray(64)
            file.seek(0)
            file.readFully(ehdr)
            if (ehdr[0] != 0x7F.toByte() || ehdr[1] != 'E'.code.toByte() ||
                ehdr[2] != 'L'.code.toByte() || ehdr[3] != 'F'.code.toByte() ||
                ehdr[4] != 2.toByte() || ehdr[5] != 1.toByte()
            ) {
                throw PatchException("libil2cpp.so is not a little-endian 64-bit ELF binary.")
            }
            val headerBuf = ByteBuffer.wrap(ehdr).order(ByteOrder.LITTLE_ENDIAN)
            val phoff = headerBuf.getLong(32)
            val phentsize = headerBuf.getShort(54).toInt() and 0xFFFF
            val phnum = headerBuf.getShort(56).toInt() and 0xFFFF

            val loads = ArrayList<Segment>(phnum)
            val phBytes = ByteArray(phentsize * phnum)
            file.seek(phoff)
            file.readFully(phBytes)
            val phBuf = ByteBuffer.wrap(phBytes).order(ByteOrder.LITTLE_ENDIAN)
            for (i in 0 until phnum) {
                val base = i * phentsize
                val pType = phBuf.getInt(base)
                if (pType == PT_LOAD) {
                    val pOffset = phBuf.getLong(base + 8)
                    val pVaddr = phBuf.getLong(base + 16)
                    val pFilesz = phBuf.getLong(base + 32)
                    loads.add(Segment(pOffset, pVaddr, pFilesz))
                }
            }
            return Elf64Map(loads)
        }
    }
}

/**
 * Describes a patch target inside `libil2cpp.so` by its v11.7.0 [knownOffset], its AArch64
 * instruction [pattern], and an optional [extraCheck] (e.g. verifying `.rodata` strings/floats).
 */
internal class Arm64Signature(
    val name: String,
    val knownOffset: Long,
    val pattern: List<WordMatcher>,
    val extraCheck: ((RandomAccessFile, Elf64Map, Long) -> Boolean)? = null,
) {
    /** Index of the most selective word matcher in [pattern] for fast chunk scanning. */
    val anchorIndex: Int = pattern.indices.maxByOrNull { pattern[it].selectivity } ?: 0
    val anchor: WordMatcher = pattern[anchorIndex]

    fun matchesWords(words: IntArray, start: Int): Boolean {
        for (i in pattern.indices) {
            if (!pattern[i].matches(words[start + i])) return false
        }
        return true
    }

    fun matchesAt(file: RandomAccessFile, elf: Elf64Map, offset: Long): Boolean {
        val byteCount = pattern.size * 4
        if (offset < 0 || offset + byteCount > file.length()) return false
        val words = IntArray(pattern.size)
        file.readWordsLE(offset, ByteArray(byteCount), byteCount, words)
        if (!matchesWords(words, 0)) return false
        return extraCheck?.invoke(file, elf, offset) ?: true
    }
}

internal fun RandomAccessFile.readWordLE(offset: Long): Int {
    val bytes = ByteArray(4)
    seek(offset)
    readFully(bytes)
    return ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).int
}

internal fun RandomAccessFile.readWordsLE(
    offset: Long,
    buffer: ByteArray,
    byteCount: Int,
    words: IntArray,
): Int {
    seek(offset)
    readFully(buffer, 0, byteCount)
    val wordCount = byteCount / 4
    ByteBuffer.wrap(buffer, 0, byteCount).order(ByteOrder.LITTLE_ENDIAN).asIntBuffer().get(words, 0, wordCount)
    return wordCount
}

internal fun RandomAccessFile.writeWordsLE(offset: Long, vararg words: Int) {
    val buf = ByteBuffer.allocate(words.size * 4).order(ByteOrder.LITTLE_ENDIAN)
    for (w in words) buf.putInt(w)
    seek(offset)
    write(buf.array())
}

/**
 * Resolves all [signatures] in [file], checking each signature's [Arm64Signature.knownOffset]
 * first in O(1) and falling back to a single chunked streaming scan over the binary for any
 * signatures that moved in a newer game version.
 *
 * Throws [PatchException] if any signature is missing or matches more than once.
 */
internal fun resolveSignatures(
    file: RandomAccessFile,
    elf: Elf64Map,
    signatures: List<Arm64Signature>,
    skipKnownOffsets: Boolean = false,
): Map<Arm64Signature, Long> {
    val resolved = LinkedHashMap<Arm64Signature, Long>(signatures.size)
    val remaining = mutableListOf<Arm64Signature>()

    for (sig in signatures) {
        if (!skipKnownOffsets && sig.matchesAt(file, elf, sig.knownOffset)) {
            resolved[sig] = sig.knownOffset
        } else {
            remaining.add(sig)
        }
    }

    if (remaining.isEmpty()) return resolved

    val maxPatternWords = remaining.maxOf { it.pattern.size }
    val chunkWords = 1 shl 20 // 4 MiB per read.
    val overlapWords = maxPatternWords - 1
    val buffer = ByteArray((chunkWords + overlapWords) * 4)
    val words = IntArray(chunkWords + overlapWords)
    val end = file.length() and 3L.inv()

    val hits = remaining.associateWith { mutableListOf<Long>() }

    var chunkStart = 0L
    while (chunkStart < end) {
        val byteCount = minOf(buffer.size.toLong(), end - chunkStart).toInt()
        val wordCount = file.readWordsLE(chunkStart, buffer, byteCount, words)

        for (sig in remaining) {
            val sigHits = hits.getValue(sig)
            if (sigHits.size > 1) continue
            val plen = sig.pattern.size
            val maxStart = minOf(chunkWords, wordCount - plen + 1)
            val anchorIndex = sig.anchorIndex
            val anchor = sig.anchor
            for (start in 0 until maxStart) {
                if (!anchor.matches(words[start + anchorIndex])) continue
                if (!sig.matchesWords(words, start)) continue
                val candidateOffset = chunkStart + start * 4L
                val extraOk = sig.extraCheck?.invoke(file, elf, candidateOffset) ?: true
                if (extraOk) {
                    sigHits.add(candidateOffset)
                    if (sigHits.size > 1) break
                }
            }
        }
        chunkStart += chunkWords * 4L
    }

    for (sig in remaining) {
        val sigHits = hits.getValue(sig)
        val match = sigHits.singleOrNull() ?: throw PatchException(
            if (sigHits.isEmpty()) {
                "${sig.name} was not found in ${Constants.LIBIL2CPP}. This app version may not be supported."
            } else {
                "${sig.name} matched more than once in ${Constants.LIBIL2CPP}. Refusing to patch ambiguous location."
            }
        )
        resolved[sig] = match
    }

    return resolved
}
