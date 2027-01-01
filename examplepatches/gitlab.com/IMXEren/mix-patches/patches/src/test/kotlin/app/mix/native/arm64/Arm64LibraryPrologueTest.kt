/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.native.arm64

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.test.Test
import kotlin.test.assertEquals

class Arm64LibraryPrologueTest {
    @Test
    fun negativeWritebackFrameOwnsFollowingSubSp() {
        assertEquals(listOf(0x1000L, 0x1004L), starts(0xA9BF7BFD.toInt()))
    }

    @Test
    fun positiveWritebackFrameDoesNotOwnFollowingSubSp() {
        assertEquals(listOf(0x1000L, 0x1008L), starts(0xA9817BFD.toInt()))
    }

    @Test
    fun thirtyTwoBitWritebackFrameDoesNotOwnFollowingSubSp() {
        assertEquals(listOf(0x1000L, 0x1008L), starts(0x29BF7BFD))
    }

    private fun starts(frameWord: Int): List<Long> {
        val bytes = testElf()
        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        buffer.putInt(0x100, 0xD503201F.toInt())
        buffer.putInt(0x104, frameWord)
        buffer.putInt(0x108, 0xD10043FF.toInt()) // sub sp, sp, #16
        buffer.putInt(0x10C, 0xD503201F.toInt())
        return Arm64Library.parse(bytes, "libtest.so").functions.map { it.entryAddress }
    }
}
