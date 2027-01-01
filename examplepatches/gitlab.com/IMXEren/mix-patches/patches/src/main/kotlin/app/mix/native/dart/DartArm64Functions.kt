/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.native.dart

import app.mix.native.NativeInstruction
import app.mix.native.arm64.Arm64Decoder
import app.mix.native.arm64.Arm64Library

private fun word(bytes: ByteArray, offset: Int): Int =
    (bytes[offset].toInt() and 0xff) or
        ((bytes[offset + 1].toInt() and 0xff) shl 8) or
        ((bytes[offset + 2].toInt() and 0xff) shl 16) or
        (bytes[offset + 3].toInt() shl 24)

internal fun candidateOffsets(library: Arm64Library, predicate: (NativeInstruction) -> Boolean): List<Int> {
    val code = library.codeSection
    val bytes = library.elf.bytes
    val result = mutableListOf<Int>()
    for (index in 0 until (code.size / 4).toInt()) {
        val offset = (code.fileOffset + index * 4L).toInt()
        val instruction = Arm64Decoder.decode(word(bytes, offset), code.address + index * 4L)
        if (predicate(instruction)) result += offset
    }
    return result
}

internal fun decoded(library: Arm64Library, offset: Int, count: Int): List<NativeInstruction> {
    val address = library.elf.fileOffsetToVa(offset.toLong()) ?: return emptyList()
    return library.decodeRange(address, address + count * 4L)
}

internal fun dartFrameEntries(library: Arm64Library): List<Int> =
    candidateOffsets(library) { it.mnemonic == "stp" && it.rt == 29 && it.rt2 == 30 }

internal fun nextDartFrameEntry(library: Arm64Library, entries: List<Int>, after: Int): Int? =
    entries.firstOrNull { offset ->
        if (offset <= after) false else {
            val prologue = decoded(library, offset, 3)
            prologue.size == 3 && prologue[0].rn == (prologue[1].word ushr 16 and 31) &&
                prologue[1].mnemonic == "mov" && prologue[1].rd == 29 &&
                prologue[2].mnemonic == "sub" && prologue[2].rd == prologue[0].rn &&
                prologue[2].rn == prologue[0].rn
        }
    }

internal fun isIndexedFrameLoad(instruction: NativeInstruction, indexRegister: Int, destination: Int): Boolean =
    (instruction.word and 0xffe0fc00.toInt()) == 0xf8606800.toInt() &&
        instruction.rn == 29 && ((instruction.word ushr 16) and 31) == indexRegister && instruction.rt == destination
