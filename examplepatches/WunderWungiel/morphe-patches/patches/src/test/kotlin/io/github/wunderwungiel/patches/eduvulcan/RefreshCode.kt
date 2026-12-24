package io.github.wunderwungiel.patches.eduvulcan

import io.github.wunderwungiel.patches.shared.native.*
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Reads the linked refresh payload and its hooks as ARM64 instruction words. */
internal object RefreshCode {
    const val PAYLOAD = 0x129e3c4
    val payloadEdit = RefreshEdits.edits.single { it.offset == 68 }
    val payload = payloadEdit.bytes
    val addresses = PAYLOAD until PAYLOAD + payload.size step 4

    /** Every hook by the address at the end of its name. */
    val hooks = (RefreshEdits.edits - payloadEdit).associateBy { it.name.substringAfterLast("(0x").dropLast(1).toInt(16) }

    fun hook(pc: Int): NativeEdit = hooks.getValue(pc)

    fun word(pc: Int): Int = payload.word(pc - PAYLOAD)

    /** The payload address that a hook's [index]th instruction calls or branches to. */
    fun entry(pc: Int, index: Int = 0): Int = checkNotNull(branch(hook(pc).bytes.word(index * 4), pc + index * 4))

    /** Unconditional branch targets in [from, until). */
    fun branches(from: Int = PAYLOAD, until: Int = PAYLOAD + payload.size): List<Int> =
        (from until until step 4).mapNotNull { branch(word(it), it) }

    fun code(pc: Int, size: Int): ByteArray = payload.copyOfRange(pc - PAYLOAD, pc - PAYLOAD + size)

    /** Every payload address where [code] occurs. */
    fun find(code: String): List<Int> = hex(code).let { bytes ->
        addresses.filter { it - PAYLOAD + bytes.size <= payload.size && code(it, bytes.size).contentEquals(bytes) }
    }

    /** Target of a B or BL at [pc], or null for any other instruction. */
    fun branch(word: Int, pc: Int): Int? = if (word ushr 26 == 5 || word ushr 26 == 37) pc + ((word shl 6) shr 4) else null
}

internal val NativeEdit.bytes get() = (replacement as NativeReplacement.Bytes).bytes

internal fun ByteArray.word(at: Int): Int = ByteBuffer.wrap(this, at, 4).order(ByteOrder.LITTLE_ENDIAN).int
