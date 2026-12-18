/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/shared/AArch64ElfScanner.kt
// Kotlin / JVM 11 / Clean-room ELF64 PT_LOAD(PF_X) parser and AArch64 instruction pattern scanner

package app.zaxor.patches.shared

/**
 * Clean-room ELF64 little-endian AArch64 executable-segment parser and instruction decoder.
 *
 * Restricts instruction pattern discovery to executable `PT_LOAD` (`PF_X`) program segments so
 * `.rodata`, `.data`, string tables, and symbol sections can never produce false pattern hits.
 * Falls back to the full post-header image only when an ELF image carries zero program headers.
 */
internal object AArch64ElfScanner {

    private const val ELF_HEADER_MIN_SIZE = 64
    private const val ELF_CLASS_64 = 2
    private const val ELF_DATA_LSB = 1
    private const val EM_AARCH64 = 0xb7
    private const val PT_LOAD = 1
    private const val PF_X = 1

    const val INSN_MOV_W0_WZR: Int = 0x2a1f03e0
    const val INSN_MOV_W0_ONE: Int = 0x52800020

    data class ExecutableRange(
        val startOffset: Int,
        val endOffsetExclusive: Int,
    )

    fun validateElf64AArch64(bytes: ByteArray) {
        require(
            bytes.size >= ELF_HEADER_MIN_SIZE &&
                bytes[0] == 0x7f.toByte() &&
                bytes[1] == 0x45.toByte() &&
                bytes[2] == 0x4c.toByte() &&
                bytes[3] == 0x46.toByte(),
        ) { "Unexpected ELF magic header (size=${bytes.size})" }
        require(
            (bytes[4].toInt() and 0xff) == ELF_CLASS_64 &&
                (bytes[5].toInt() and 0xff) == ELF_DATA_LSB &&
                readUInt16LE(bytes, 18) == EM_AARCH64,
        ) { "Expected 64-bit little-endian AArch64 ELF binary" }
    }

    /** Parses ELF64 program headers and returns 4-byte-aligned executable `PT_LOAD` (`PF_X`) byte ranges. */
    fun executableCodeRanges(bytes: ByteArray): List<ExecutableRange> {
        validateElf64AArch64(bytes)
        val phoff = readUInt64LE(bytes, 32)
        val phentsize = readUInt16LE(bytes, 54)
        val phnum = readUInt16LE(bytes, 56)

        if (phnum == 0 || phoff <= 0L || phentsize < 56) {
            return listOf(ExecutableRange(ELF_HEADER_MIN_SIZE, bytes.size))
        }

        val ranges = mutableListOf<ExecutableRange>()
        for (i in 0 until phnum) {
            val entryOffLong = phoff + i.toLong() * phentsize.toLong()
            if (entryOffLong < 0L || entryOffLong + 56L > bytes.size.toLong()) break
            val entryOff = entryOffLong.toInt()
            val pType = readUInt32LE(bytes, entryOff)
            val pFlags = readUInt32LE(bytes, entryOff + 4)
            if (pType != PT_LOAD || (pFlags and PF_X) == 0) continue

            val pOffset = readUInt64LE(bytes, entryOff + 8)
            val pFilesz = readUInt64LE(bytes, entryOff + 32)
            if (pOffset < 0L || pFilesz <= 0L) continue
            val alignedStart = ((pOffset + 3L) and -4L).coerceAtMost(bytes.size.toLong()).toInt()
            val clampedEnd = (pOffset + pFilesz).coerceAtMost(bytes.size.toLong()).toInt()
            if (clampedEnd - alignedStart >= 16) {
                ranges += ExecutableRange(alignedStart, clampedEnd)
            }
        }
        return if (ranges.isNotEmpty()) ranges else listOf(ExecutableRange(ELF_HEADER_MIN_SIZE, bytes.size))
    }

    /**
     * Locates the unique AArch64 signer-check failure return (`BL <verify>; CBZ W0, +16; MOV W0, WZR; B <exit>`)
     * within executable `PT_LOAD` segments and returns the file offset of the `MOV W0, WZR` instruction.
     */
    fun findSignerFailureReturnOffset(bytes: ByteArray): Int {
        val ranges = executableCodeRanges(bytes)
        val hits = mutableListOf<Int>()
        for (range in ranges) {
            val lastOffset = range.endOffsetExclusive - 16
            var offset = range.startOffset
            while (offset <= lastOffset) {
                val insCall = readUInt32LE(bytes, offset)
                val insCbz = readUInt32LE(bytes, offset + 4)
                val insFail = readUInt32LE(bytes, offset + 8)
                val insExit = readUInt32LE(bytes, offset + 12)
                if (isBranchWithLink(insCall) &&
                    isCbzW0(insCbz) &&
                    insFail == INSN_MOV_W0_WZR &&
                    isUnconditionalBranch(insExit)
                ) {
                    val cbzTarget = decodePcRelativeBranch(offset + 4, insCbz ushr 5, 19)
                    val exitTarget = decodePcRelativeBranch(offset + 12, insExit, 26)
                    if (cbzTarget == offset + 16 &&
                        exitTarget > offset + 12 &&
                        exitTarget < bytes.size &&
                        (exitTarget and 3) == 0
                    ) {
                        hits += offset + 8
                    }
                }
                offset += 4
            }
        }
        check(hits.size == 1) {
            "Expected 1 AArch64 signer failure return site across ${ranges.size} executable segment(s), found ${hits.size}"
        }
        return hits.single()
    }

    /** Rewrites the unique signer-check `MOV W0, WZR` to `MOV W0, #1` in-place and returns its offset. */
    fun patchSignerFailureReturnInPlace(bytes: ByteArray): Int {
        val offset = findSignerFailureReturnOffset(bytes)
        writeUInt32LE(bytes, offset, INSN_MOV_W0_ONE)
        return offset
    }

    /**
     * Fallback for newer Zalo NDK builds where the compiler allocates a callee-saved Wd register
     * (`MOV Wd, WZR`, e.g. W20/W21) instead of `W0` in `BL; CBZ W0, +16; MOV Wd, WZR; B <exit>`.
     */
    fun patchSignerFailureReturnsAdaptiveInPlace(bytes: ByteArray): List<Int> {
        val ranges = executableCodeRanges(bytes)
        val w0Hits = mutableListOf<Int>()
        val anyRegHits = mutableListOf<Pair<Int, Int>>() // (offset, rd)
        for (range in ranges) {
            val lastOffset = range.endOffsetExclusive - 16
            var offset = range.startOffset
            while (offset <= lastOffset) {
                val insCall = readUInt32LE(bytes, offset)
                val insCbz = readUInt32LE(bytes, offset + 4)
                val insFail = readUInt32LE(bytes, offset + 8)
                val insExit = readUInt32LE(bytes, offset + 12)
                if (isBranchWithLink(insCall) &&
                    isCbzW0(insCbz) &&
                    (insFail and 0xffffffe0.toInt()) == INSN_MOV_W0_WZR &&
                    isUnconditionalBranch(insExit)
                ) {
                    val cbzTarget = decodePcRelativeBranch(offset + 4, insCbz ushr 5, 19)
                    val exitTarget = decodePcRelativeBranch(offset + 12, insExit, 26)
                    if (cbzTarget in (offset + 16)..(offset + 28) &&
                        (cbzTarget and 3) == 0 &&
                        exitTarget > offset + 12 &&
                        exitTarget < bytes.size &&
                        (exitTarget and 3) == 0
                    ) {
                        val rd = insFail and 0x1f
                        if (rd == 0) w0Hits += offset + 8
                        anyRegHits += (offset + 8) to rd
                        // Also patch any adjacent failure-return stub before cbzTarget (e.g. 26.12.02 MOV W21, WZR; B)
                        var extra = offset + 16
                        while (extra + 8 <= cbzTarget) {
                            val extraFail = readUInt32LE(bytes, extra)
                            val extraExit = readUInt32LE(bytes, extra + 4)
                            if ((extraFail and 0xffffffe0.toInt()) == INSN_MOV_W0_WZR &&
                                (extraFail and 0x1f) == rd &&
                                isUnconditionalBranch(extraExit)
                            ) {
                                anyRegHits += extra to rd
                                extra += 8
                            } else {
                                break
                            }
                        }
                    }
                }
                offset += 4
            }
        }
        if (w0Hits.size == 1) {
            val off = w0Hits.single()
            writeUInt32LE(bytes, off, INSN_MOV_W0_ONE)
            return listOf(off)
        }
        check(anyRegHits.isNotEmpty()) {
            "Expected >=1 AArch64 signer failure return site across ${ranges.size} executable segment(s), found 0"
        }
        return anyRegHits.map { (off, rd) ->
            writeUInt32LE(bytes, off, INSN_MOV_W0_ONE or rd)
            off
        }
    }

    fun isBranchWithLink(insn: Int): Boolean = (insn and 0xfc000000.toInt()) == 0x94000000.toInt()

    fun isCbzW0(insn: Int): Boolean = (insn and 0xff00001f.toInt()) == 0x34000000

    fun isUnconditionalBranch(insn: Int): Boolean = (insn and 0xfc000000.toInt()) == 0x14000000

    fun decodePcRelativeBranch(insnOffset: Int, rawImmediate: Int, bitWidth: Int): Int {
        val mask = (1 shl bitWidth) - 1
        val shift = Int.SIZE_BITS - bitWidth
        val signedImm = ((rawImmediate and mask) shl shift) shr shift
        return insnOffset + (signedImm shl 2)
    }

    fun readUInt16LE(bytes: ByteArray, offset: Int): Int =
        (bytes[offset].toInt() and 0xff) or ((bytes[offset + 1].toInt() and 0xff) shl 8)

    fun readUInt32LE(bytes: ByteArray, offset: Int): Int =
        (bytes[offset].toInt() and 0xff) or
            ((bytes[offset + 1].toInt() and 0xff) shl 8) or
            ((bytes[offset + 2].toInt() and 0xff) shl 16) or
            ((bytes[offset + 3].toInt() and 0xff) shl 24)

    fun readUInt64LE(bytes: ByteArray, offset: Int): Long =
        (readUInt32LE(bytes, offset).toLong() and 0xffffffffL) or
            ((readUInt32LE(bytes, offset + 4).toLong() and 0xffffffffL) shl 32)

    fun writeUInt32LE(bytes: ByteArray, offset: Int, value: Int) {
        bytes[offset] = value.toByte()
        bytes[offset + 1] = (value ushr 8).toByte()
        bytes[offset + 2] = (value ushr 16).toByte()
        bytes[offset + 3] = (value ushr 24).toByte()
    }
}
