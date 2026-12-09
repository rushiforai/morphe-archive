// ELF64/AArch64 signer failure pattern scanner adapted from Nezumi-2711/morphe-patches (GPL-3.0).
package io.github.segfawlt.zalo.patches.integrity

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import io.github.segfawlt.zalo.patches.shared.Constants.COMPATIBILITY_ZALO

private const val LIB_PATH = "lib/arm64-v8a/libnative_utils.so"
private const val ELF64 = 2
private const val LITTLE_ENDIAN = 1
private const val AARCH64 = 0xb7
private const val MOV_W0_WZR = 0x2a1f03e0
private const val MOV_W0_ONE = 0x52800020
private const val RET_INSN = 0xd65f03c0.toInt()
private val SYSTEM_CLASS_BYTES = "java/lang/System\u0000".toByteArray(Charsets.US_ASCII)

private fun readUInt32LE(bytes: ByteArray, offset: Int): Int =
    (bytes[offset].toInt() and 0xff) or
        ((bytes[offset + 1].toInt() and 0xff) shl 8) or
        ((bytes[offset + 2].toInt() and 0xff) shl 16) or
        ((bytes[offset + 3].toInt() and 0xff) shl 24)

private fun writeUInt32LE(bytes: ByteArray, offset: Int, value: Int) {
    bytes[offset] = value.toByte()
    bytes[offset + 1] = (value ushr 8).toByte()
    bytes[offset + 2] = (value ushr 16).toByte()
    bytes[offset + 3] = (value ushr 24).toByte()
}

private fun signExtend(value: Int, bits: Int): Int {
    val shift = Int.SIZE_BITS - bits
    return (value shl shift) shr shift
}

private fun branchTarget(offset: Int, instruction: Int, immediateBits: Int): Int {
    val immediate = instruction and ((1 shl immediateBits) - 1)
    return offset + (signExtend(immediate, immediateBits) shl 2)
}

private fun findBytes(haystack: ByteArray, needle: ByteArray): Int {
    outer@ for (i in 0..haystack.size - needle.size) {
        for (j in needle.indices) {
            if (haystack[i + j] != needle[j]) continue@outer
        }
        return i
    }
    return -1
}

private fun validateElf64Aarch64(bytes: ByteArray) {
    if (bytes.size < 0x40 || !bytes.copyOfRange(0, 4).contentEquals(byteArrayOf(0x7f, 0x45, 0x4c, 0x46))) {
        throw PatchException("Unexpected Zalo native library ELF header")
    }
    if (bytes[4].toInt() != ELF64 || bytes[5].toInt() != LITTLE_ENDIAN ||
        (bytes[18].toInt() and 0xff) != AARCH64 || bytes[19].toInt() != 0
    ) {
        throw PatchException("Unexpected Zalo native library architecture (expected ELF64 LE AArch64)")
    }
}

private fun findSignerFailureOffset(bytes: ByteArray): Int {
    val matches = (0..bytes.size - 16 step 4).filter { offset ->
        val call = readUInt32LE(bytes, offset)
        val checkResult = readUInt32LE(bytes, offset + 4)
        val failureReturn = readUInt32LE(bytes, offset + 8)
        val exit = readUInt32LE(bytes, offset + 12)
        val checkTarget = branchTarget(offset + 4, checkResult ushr 5, 19)
        val exitTarget = branchTarget(offset + 12, exit, 26)

        (call and 0xfc000000.toInt()) == 0x94000000.toInt() &&
            (checkResult and 0xff00001f.toInt()) == 0x34000000 &&
            failureReturn == MOV_W0_WZR &&
            (exit and 0xfc000000.toInt()) == 0x14000000 &&
            checkTarget == offset + 16 &&
            exitTarget > offset + 12 &&
            exitTarget < bytes.size &&
            exitTarget % 4 == 0
    }
    if (matches.size != 1) {
        throw PatchException("Expected 1 native signer failure pattern, found ${matches.size}")
    }
    return matches.single() + 8
}

private fun findSystemExitHelperOffset(bytes: ByteArray): Int {
    val strAddr = findBytes(bytes, SYSTEM_CLASS_BYTES)
    if (strAddr < 0) {
        throw PatchException("Missing 'java/lang/System' string in $LIB_PATH")
    }
    val targetLong = strAddr.toLong()
    val prologues = linkedSetOf<Int>()

    for (offset in 0..bytes.size - 20 step 4) {
        val i0 = readUInt32LE(bytes, offset)
        // ADRP Rd, imm (op=1, bits[28:24]=10000)
        if ((i0 and 0x9f000000.toInt()) != 0x90000000.toInt()) continue
        val rd = i0 and 0x1f
        val immlo = (i0 ushr 29) and 0x3
        val immhi = (i0 ushr 5) and 0x7ffff
        val imm21 = signExtend((immhi shl 2) or immlo, 21)
        val page = (offset.toLong() and 0xfffL.inv()) + (imm21.toLong() shl 12)

        for (delta in 1..4) {
            val i1 = readUInt32LE(bytes, offset + delta * 4)
            // ADD Xd, Xn, #imm12 (sf=1, op=0, S=0, 100010, sh=0)
            if ((i1 and 0xffc00000.toInt()) != 0x91000000.toInt()) continue
            val rn = (i1 ushr 5) and 0x1f
            val rd1 = i1 and 0x1f
            if (rn != rd || rd1 != rd) continue
            val imm12 = (i1 ushr 10) and 0xfff
            if (page + imm12 == targetLong) {
                val prologue = (4..64 step 4).firstNotNullOfOrNull { back ->
                    val candidate = offset - back
                    if (candidate < 0) return@firstNotNullOfOrNull null
                    val insn = readUInt32LE(bytes, candidate)
                    // STP x29, x30, [sp, #-imm]! (pre-indexed frame setup)
                    if ((insn and 0xffc07fff.toInt()) == 0xa9807bfd.toInt()) candidate else null
                } ?: throw PatchException("Found System.exit ADRP+ADD at 0x${offset.toString(16)} without frame prologue")
                prologues.add(prologue)
                break
            }
        }
    }

    if (prologues.size != 1) {
        throw PatchException("Expected 1 System.exit helper prologue, found ${prologues.size}: ${prologues.map { "0x${it.toString(16)}" }}")
    }
    return prologues.single()
}

@Suppress("unused")
val nativeIntegrityBypassPatch = patch(
    name = "Bypass native signature check",
    description = "Neutralizes native signature verification and System.exit exit-helper via version-safe AArch64 pattern scanning.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    execute {
        val soFile = resourceFile(LIB_PATH, copy = true)
        if (!soFile.isFile) {
            val libs = listApkEntries("lib/")
            throw PatchException("Missing $LIB_PATH (available lib entries: $libs)")
        }

        val data = soFile.readBytes()
        validateElf64Aarch64(data)

        val signerFailOffset = findSignerFailureOffset(data)
        val systemExitOffset = findSystemExitHelperOffset(data)

        writeUInt32LE(data, signerFailOffset, MOV_W0_ONE)
        writeUInt32LE(data, systemExitOffset, RET_INSN)
        soFile.writeBytes(data)
    }
}
