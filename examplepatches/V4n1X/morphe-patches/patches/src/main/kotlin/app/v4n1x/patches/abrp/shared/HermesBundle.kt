package app.v4n1x.patches.abrp.shared

import app.morphe.patcher.patch.PatchException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

internal const val HERMES_BUNDLE_PATH = "assets/index.android.bundle"
internal const val ABRP_HERMES_VERSION = 99

private const val HERMES_MAGIC = 0x1F1903C103BC1FC6L
private const val FILE_LENGTH_OFFSET = 32
private const val FOOTER_SIZE = 20

internal const val LOAD_CONST_UNDEFINED = 0x93.toByte()
internal const val LOAD_CONST_TRUE = 0x95.toByte()
internal const val RET = 0x76.toByte()
private const val UNREACHABLE = 0x00.toByte()

internal fun String.hexToByteArray(): ByteArray =
    chunked(2).map { it.toInt(16).toByte() }.toByteArray()

internal fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

internal fun ByteArray.sha1(from: Int, to: Int): ByteArray =
    MessageDigest.getInstance("SHA-1").digest(copyOfRange(from, to))

internal fun ByteArray.sha256(): String =
    MessageDigest.getInstance("SHA-256").digest(this).toHex()

internal fun ByteArray.indexOf(pattern: ByteArray, from: Int = 0): Int {
    outer@ for (i in from..size - pattern.size) {
        for (j in pattern.indices) {
            if (this[i + j] != pattern[j]) continue@outer
        }
        return i
    }
    return -1
}

internal fun ByteArray.replaceExactlyOne(pattern: ByteArray, replacement: ByteArray, what: String) {
    require(pattern.size == replacement.size) { "$what: the replacement must keep the bytecode size" }
    val at = indexOf(pattern)
    if (at < 0) throw PatchException("$what: pattern not found in $HERMES_BUNDLE_PATH")
    if (indexOf(pattern, at + 1) >= 0) throw PatchException("$what: pattern is not unique in $HERMES_BUNDLE_PATH")
    replacement.copyInto(this, at)
}

internal fun ByteArray.verifyHermesHeader() {
    val header = ByteBuffer.wrap(this).order(ByteOrder.LITTLE_ENDIAN)
    if (size < FILE_LENGTH_OFFSET + Int.SIZE_BYTES + FOOTER_SIZE ||
        header.long != HERMES_MAGIC ||
        header.getInt(8) != ABRP_HERMES_VERSION ||
        header.getInt(FILE_LENGTH_OFFSET) != size
    ) {
        throw PatchException("Unexpected Hermes header in $HERMES_BUNDLE_PATH")
    }
    val footerOffset = size - FOOTER_SIZE
    if (!sha1(0, footerOffset).contentEquals(copyOfRange(footerOffset, size))) {
        throw PatchException("Invalid Hermes footer in $HERMES_BUNDLE_PATH")
    }
}

internal fun ByteArray.refreshHermesFooter() {
    val footerOffset = size - FOOTER_SIZE
    sha1(0, footerOffset).copyInto(this, footerOffset)
}

/**
 * Applies an in-place bytecode edit to a copy of the bundle, after validating the
 * Hermes v99 header and SHA-1 footer, and refreshes the footer afterwards.
 */
internal fun patchHermesBundle(input: ByteArray, edit: ByteArray.() -> Unit): ByteArray {
    val output = input.copyOf()
    output.verifyHermesHeader()
    output.edit()
    output.refreshHermesFooter()
    return output
}

/** `LoadConstTrue r0; Ret r0`, padded with repeated loads to [size]. */
internal fun returnTrue(size: Int): ByteArray {
    require(size >= 4 && (size - 4) % 2 == 0) { "The replacement size must be at least 4 and even" }
    val code = byteArrayOf(LOAD_CONST_TRUE, 0, RET, 0)
    return code + loadTrue(0, size - code.size)
}

/** Repeat a 2-byte `LoadConstTrue` to preserve the bytecode size and valid instruction boundaries. */
internal fun loadTrue(register: Byte, size: Int): ByteArray {
    require(size % 2 == 0) { "The replacement size must be a multiple of 2" }
    return ByteArray(size) { i -> if (i % 2 == 0) LOAD_CONST_TRUE else register }
}

/** `LoadConstTrue r0; Ret r0`, padded with 1-byte `Unreachable` to any [size]. */
internal fun returnTruePadded(size: Int): ByteArray {
    require(size >= 4) { "The replacement size must be at least 4" }
    val code = byteArrayOf(LOAD_CONST_TRUE, 0, RET, 0)
    return code + ByteArray(size - code.size) { UNREACHABLE }
}

/** `LoadConstUndefined r0; Ret r0`, padded with 1-byte `Unreachable` to [size]. */
internal fun returnUndefined(size: Int): ByteArray {
    require(size >= 4) { "The replacement size must be at least 4" }
    val code = byteArrayOf(LOAD_CONST_UNDEFINED, 0, RET, 0)
    return code + ByteArray(size - code.size) { UNREACHABLE }
}

/**
 * Replaces one JS function body with `return undefined`, guarding against partial or
 * shifted matches by checking the full function's size and SHA-256 digest.
 */
internal fun ByteArray.noopFunction(
    prefixHex: String,
    size: Int,
    sha256Hex: String,
    what: String,
) {
    val prefix = prefixHex.hexToByteArray()
    val at = indexOf(prefix)
    if (at < 0) throw PatchException("$what: function signature not found in $HERMES_BUNDLE_PATH")
    if (indexOf(prefix, at + 1) >= 0) throw PatchException("$what: function signature is not unique in $HERMES_BUNDLE_PATH")
    if (at + size > this.size) throw PatchException("$what: function extends past $HERMES_BUNDLE_PATH")
    val body = copyOfRange(at, at + size)
    if (body.sha256() != sha256Hex) throw PatchException("$what: unexpected function body in $HERMES_BUNDLE_PATH")
    returnUndefined(size).copyInto(this, at)
}
