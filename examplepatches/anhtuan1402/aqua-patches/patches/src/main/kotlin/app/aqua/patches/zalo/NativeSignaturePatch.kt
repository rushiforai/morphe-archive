package app.aqua.patches.zalo

import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.aqua.patches.shared.Constants.COMPATIBILITY_ZALO
import java.nio.file.Files

private const val LIBRARY = "lib/arm64-v8a/libnative_utils.so"
private const val ELF64 = 2
private const val LITTLE_ENDIAN = 1
private const val AARCH64 = 0xb7
private const val MOV_W0_WZR = 0x2a1f03e0
private const val MOV_W0_ONE = 0x52800020

private fun readUInt32LittleEndian(bytes: ByteArray, offset: Int): Int =
    (bytes[offset].toInt() and 0xff) or
        ((bytes[offset + 1].toInt() and 0xff) shl 8) or
        ((bytes[offset + 2].toInt() and 0xff) shl 16) or
        ((bytes[offset + 3].toInt() and 0xff) shl 24)

private fun writeUInt32LittleEndian(bytes: ByteArray, offset: Int, value: Int) {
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

private fun findSignerFailureOffset(bytes: ByteArray): Int {
    check(bytes.size >= 0x40 && bytes.copyOfRange(0, 4).contentEquals(byteArrayOf(0x7f, 0x45, 0x4c, 0x46))) {
        "Unexpected Zalo native library format"
    }
    check(
        bytes[4].toInt() == ELF64 && bytes[5].toInt() == LITTLE_ENDIAN &&
            (bytes[18].toInt() and 0xff) == AARCH64 && bytes[19].toInt() == 0,
    ) {
        "Unexpected Zalo native library architecture"
    }

    val matches = (0..bytes.size - 16 step 4).filter { offset ->
        val call = readUInt32LittleEndian(bytes, offset)
        val checkResult = readUInt32LittleEndian(bytes, offset + 4)
        val failureReturn = readUInt32LittleEndian(bytes, offset + 8)
        val exit = readUInt32LittleEndian(bytes, offset + 12)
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
    if (matches.size == 1) {
        return matches.single() + 8
    }

    // Zalo 26.12.02+ ARM64: locate the function referencing the "signatures" NUL-terminated string
    // and force its epilogue return instruction (mov w0, w<rd>) to return 1 (mov w0, #1).
    val sigNeedle = "signatures\u0000".toByteArray(Charsets.US_ASCII)
    val sigAddr = (0..bytes.size - sigNeedle.size).firstOrNull { i ->
        sigNeedle.indices.all { j -> bytes[i + j] == sigNeedle[j] } &&
            (i == 0 || bytes[i - 1] == 0.toByte())
    } ?: error("Unexpected Zalo native signer instruction pattern (signatures string not found)")

    val xrefOffset = (0..bytes.size - 20 step 4).firstOrNull { off ->
        val i0 = readUInt32LittleEndian(bytes, off)
        if ((i0 and 0x9f000000.toInt()) != 0x90000000.toInt()) return@firstOrNull false
        val immlo = (i0 ushr 29) and 3
        val immhi = (i0 ushr 5) and 0x7ffff
        val imm = signExtend((immhi shl 2) or immlo, 21) shl 12
        val page = (off and 0xfff.inv()) + imm
        val rd = i0 and 0x1f
        (1..4).any { j ->
            val i1 = readUInt32LittleEndian(bytes, off + j * 4)
            (i1 and 0xffc00000.toInt()) == 0x91000000.toInt() &&
                ((i1 ushr 5) and 0x1f) == rd &&
                page + ((i1 ushr 10) and 0xfff) == sigAddr
        }
    } ?: error("Unexpected Zalo native signer instruction pattern (signatures xref not found)")

    // Walk forward from the xref to the function's epilogue (mov w0, w<reg> followed by ldp ... ret).
    val returnOffset = (xrefOffset..(xrefOffset + 0x1000).coerceAtMost(bytes.size - 40) step 4).firstOrNull { off ->
        val mov = readUInt32LittleEndian(bytes, off)
        val isMovW0Reg = (mov and 0xffe0ffe0.toInt()) == 0x2a0003e0
        if (!isMovW0Reg) return@firstOrNull false
        val hasRetSoon = (1..8).any { j -> readUInt32LittleEndian(bytes, off + j * 4) == 0xd65f03c0.toInt() }
        val hasLdpSoon = (1..7).any { j ->
            (readUInt32LittleEndian(bytes, off + j * 4) and 0xffc003ff.toInt()) == 0xa9400000.toInt() ||
                (readUInt32LittleEndian(bytes, off + j * 4) and 0xffc00000.toInt()) == 0xa9400000.toInt()
        }
        hasRetSoon && hasLdpSoon
    } ?: error("Unexpected Zalo native signer instruction pattern (verifier return not found)")

    return returnOffset
}

@Suppress("unused")
val nativeSignaturePatch = patch(
    name = "Native signature fix",
    description = "Allow Zalo ARM64 to start after patching and re-signing. ARMv7 is not supported.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    execute {
        val arm64Entries = listApkEntries("lib/arm64-v8a/")
        if (LIBRARY !in arm64Entries) {
            val hasArmV7 = "lib/armeabi-v7a/libnative_utils.so" in listApkEntries("lib/armeabi-v7a/")
            val hint = if (hasArmV7) {
                "Detected ARMv7 (armeabi-v7a) APK only. Please use the ARM64 (arm64-v8a) Zalo APK/APKM."
            } else {
                "Missing $LIBRARY. Please use the ARM64 (arm64-v8a) Zalo APK/APKM."
            }
            error(hint)
        }
        val file = resourceFile(LIBRARY).toPath()
        val bytes = Files.readAllBytes(file)
        val offset = findSignerFailureOffset(bytes)
        writeUInt32LittleEndian(bytes, offset, MOV_W0_ONE)
        Files.write(file, bytes)
    }
}
