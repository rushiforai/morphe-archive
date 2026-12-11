/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.shared

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class AArch64ElfScannerTest {

    private fun buildSyntheticElf64(
        textOffset: Int = 256,
        textSize: Int = 64,
        rodataOffset: Int = 384,
        rodataSize: Int = 64,
        totalSize: Int = 512,
    ): ByteArray {
        val bytes = ByteArray(totalSize)
        // ELF64 little-endian AArch64 magic & header
        bytes[0] = 0x7f
        bytes[1] = 0x45
        bytes[2] = 0x4c
        bytes[3] = 0x46
        bytes[4] = 2 // ELFCLASS64
        bytes[5] = 1 // ELFDATA2LSB
        bytes[18] = 0xb7.toByte() // EM_AARCH64
        bytes[19] = 0
        // e_phoff = 64, e_phentsize = 56, e_phnum = 2
        AArch64ElfScanner.writeUInt32LE(bytes, 32, 64)
        bytes[54] = 56
        bytes[56] = 2

        // PHDR 0: PT_LOAD | PF_X (.text)
        AArch64ElfScanner.writeUInt32LE(bytes, 64, 1) // PT_LOAD
        AArch64ElfScanner.writeUInt32LE(bytes, 68, 5) // PF_R | PF_X
        AArch64ElfScanner.writeUInt32LE(bytes, 72, textOffset) // p_offset
        AArch64ElfScanner.writeUInt32LE(bytes, 96, textSize) // p_filesz

        // PHDR 1: PT_LOAD | PF_R (.rodata, non-executable)
        AArch64ElfScanner.writeUInt32LE(bytes, 120, 1) // PT_LOAD
        AArch64ElfScanner.writeUInt32LE(bytes, 124, 4) // PF_R only
        AArch64ElfScanner.writeUInt32LE(bytes, 128, rodataOffset)
        AArch64ElfScanner.writeUInt32LE(bytes, 152, rodataSize)
        return bytes
    }

    private fun writeSignerPattern(bytes: ByteArray, baseOffset: Int) {
        // BL +0x20 (imm26 = 8)
        AArch64ElfScanner.writeUInt32LE(bytes, baseOffset, 0x94000008.toInt())
        // CBZ W0, +12 (from baseOffset+4 -> baseOffset+16, imm19 = 3)
        AArch64ElfScanner.writeUInt32LE(bytes, baseOffset + 4, 0x34000060)
        // MOV W0, WZR
        AArch64ElfScanner.writeUInt32LE(bytes, baseOffset + 8, AArch64ElfScanner.INSN_MOV_W0_WZR)
        // B +0x10 (imm26 = 4)
        AArch64ElfScanner.writeUInt32LE(bytes, baseOffset + 12, 0x14000004)
    }

    @Test
    fun patchesExecutableSegmentAndIgnoresDuplicatePatternInRodata() {
        val elf = buildSyntheticElf64()
        writeSignerPattern(elf, 260) // inside executable .text
        writeSignerPattern(elf, 392) // decoy copy inside non-executable .rodata

        val patchedOffset = AArch64ElfScanner.patchSignerFailureReturnInPlace(elf)
        assertEquals(268, patchedOffset)
        assertEquals(AArch64ElfScanner.INSN_MOV_W0_ONE, AArch64ElfScanner.readUInt32LE(elf, 268))
        // Non-executable .rodata decoy must remain completely untouched
        assertEquals(AArch64ElfScanner.INSN_MOV_W0_WZR, AArch64ElfScanner.readUInt32LE(elf, 400))
    }

    @Test
    fun rejectsNonAArch64Binary() {
        val bad = ByteArray(128)
        bad[0] = 0x7f
        bad[1] = 0x45
        bad[2] = 0x4c
        bad[3] = 0x46
        bad[4] = 1 // 32-bit
        assertThrows(IllegalArgumentException::class.java) {
            AArch64ElfScanner.findSignerFailureReturnOffset(bad)
        }
    }
}
