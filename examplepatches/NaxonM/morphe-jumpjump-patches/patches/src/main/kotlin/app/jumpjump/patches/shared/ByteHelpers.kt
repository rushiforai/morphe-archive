package app.jumpjump.patches.shared

import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal fun hexToBytes(hex: String): ByteArray {
    val clean = hex.replace(" ", "")
    require(clean.length % 2 == 0) { "Hex string length must be even: $clean" }
    val out = ByteArray(clean.length / 2)
    var i = 0
    while (i < clean.length) {
        out[i / 2] = clean.substring(i, i + 2).toInt(16).toByte()
        i += 2
    }
    return out
}

internal fun patchBytesChecked(
    buf: ByteArray,
    offset: Int,
    expected: ByteArray,
    replacement: ByteArray,
    label: String,
) {
    require(offset >= 0 && offset + expected.size <= buf.size && offset + replacement.size <= buf.size) {
        "$label: offset 0x${offset.toString(16)} out of range (size=${buf.size})"
    }
    val curExpected = buf.copyOfRange(offset, offset + expected.size)
    val curReplaced = buf.copyOfRange(offset, offset + replacement.size)
    if (curExpected.contentEquals(expected)) {
        System.arraycopy(replacement, 0, buf, offset, replacement.size)
        return
    }
    if (curReplaced.contentEquals(replacement)) {
        return
    }
    error("$label: unexpected bytes at 0x${offset.toString(16)}: ${curExpected.toHex()}")
}

internal fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

internal fun writeUInt32LE(buf: ByteArray, offset: Int, value: Int) {
    buf[offset] = (value and 0xFF).toByte()
    buf[offset + 1] = ((value ushr 8) and 0xFF).toByte()
    buf[offset + 2] = ((value ushr 16) and 0xFF).toByte()
    buf[offset + 3] = ((value ushr 24) and 0xFF).toByte()
}

internal fun encodeAdrp(rd: Int, pcVa: Long, targetVa: Long): Int {
    val pageDiff = (targetVa and -0x1000L) - (pcVa and -0x1000L)
    require(pageDiff >= -(1L shl 32) && pageDiff < (1L shl 32)) { "ADRP out of range" }
    val imm = (pageDiff ushr 12) and ((1L shl 21) - 1L)
    val immLo = (imm and 3L).toInt()
    val immHi = ((imm ushr 2) and 0x7FFFFL).toInt()
    return 0x90000000.toInt() or (immLo shl 29) or (immHi shl 5) or (rd and 0x1F)
}

internal fun Instruction.stringRefValue(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

internal fun Instruction.methodRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference
