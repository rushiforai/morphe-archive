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

class NativeFunctionTest {
    @Test
    fun branchesAndStoresDoNotInvalidateAdrpPages() {
        val function = functionWithWords(
            0xB0000000.toInt(), // adrp x0, 0x2000
            0x34000000, // cbz w0
            0xF90003E0.toInt(), // str x0, [sp]
            0x9100C000.toInt(), // add x0, x0, #48
        )
        assertEquals(listOf("coordinate"), function.referencedStrings(::decodeString))
    }

    @Test
    fun callsInvalidateCallerSavedPagesButKeepCalleeSavedPages() {
        val function = functionWithWords(
            0xB0000000.toInt(), // adrp x0
            0xB0000013.toInt(), // adrp x19
            0x94000000.toInt(), // bl
            0x9100C000.toInt(), // add x0, x0, #48
            0x9100C273.toInt(), // add x19, x19, #48
        )
        assertEquals(listOf("coordinate"), function.referencedStrings(::decodeString))
    }

    @Test
    fun indirectCallsInvalidateLinkRegisterPages() {
        val function = functionWithWords(
            0xB000001E.toInt(), // adrp x30
            0xD63F0020.toInt(), // blr x1
            0x9100C3DE.toInt(), // add x30, x30, #48
        )
        assertEquals(emptyList(), function.referencedStrings(::decodeString))
    }

    @Test
    fun pairLoadsInvalidateBothDestinationPages() {
        val function = functionWithWords(
            0xB0000000.toInt(), // adrp x0
            0xB0000001.toInt(), // adrp x1
            0xA8C107E0.toInt(), // ldp x0, x1, [sp], #16
            0x9100C000.toInt(), // add x0, x0, #48
            0x9100C021.toInt(), // add x1, x1, #48
        )
        assertEquals(emptyList(), function.referencedStrings(::decodeString))
    }

    @Test
    fun loadsAndArithmeticInvalidateDestinationPages() {
        for (word in listOf(
            0xF94003E0.toInt(), // ldr x0, [sp]
            0xD2800000.toInt(), // movz x0, #0
            0xF2800000.toInt(), // movk x0, #0
            0x92800000.toInt(), // movn x0, #0
            0x9AC00800.toInt(), // udiv x0, x0, x0
            0xD1000400.toInt(), // sub x0, x0, #1
        )) {
            val function = functionWithWords(
                0xB0000000.toInt(), // adrp x0
                word,
                0x9100C000.toInt(), // add x0, x0, #48
            )
            assertEquals(emptyList(), function.referencedStrings(::decodeString), "word 0x${word.toUInt().toString(16)}")
        }
    }

    private fun functionWithWords(vararg words: Int) = Arm64Library.parse(testElf().also { bytes ->
        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        buffer.putLong(0x260, words.size * 4L) // .text section size
        buffer.putLong(0x180, words.size * 4L) // function symbol size
        buffer.putLong(0x2E0, 0x40) // .dynstr section size, including the test string
        "coordinate\u0000".encodeToByteArray().copyInto(bytes, 0x190) // VA 0x2030
        words.forEachIndexed { index, word -> buffer.putInt(0x100 + index * 4, word) }
    }, "libtest.so").functions.single { it.entryAddress == 0x1000L }

    private fun decodeString(bytes: ByteArray): String = bytes.takeWhile { it != 0.toByte() }.toByteArray().decodeToString()
}
