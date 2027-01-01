/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.native.arm64

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class Arm64AsmPatternTest {
    @Test
    fun assemblesCertificateCallbackReturnAndVersionBranch() {
        assertContentEquals(byteArrayOf(0xc0.toByte(), 0x82.toByte(), 0x00, 0x91.toByte(),
            0xc0.toByte(), 0x03, 0x5f, 0xd6.toByte()),
            asmPattern("add x0, x22, #0x20\nret x30").bytes())
        assertContentEquals(byteArrayOf(0xf2.toByte(), 0x00, 0x00, 0x14),
            asmPattern("b 0x13c8").bytes(0x1000))
        assertContentEquals(byteArrayOf(0xfe.toByte(), 0xff.toByte(), 0xff.toByte(), 0x17),
            asmPattern("b 0xff8").bytes(0x1000))
        assertFailsWith<IllegalArgumentException> { asmPattern("b 0x1001").bytes(0x1000) }
        assertFailsWith<IllegalArgumentException> { asmPattern("b 0x8001000").bytes(0x1000) }
    }

    @Test
    fun matchesOperandsAndBoundedGaps() {
        val words = intArrayOf(
            0xa9bf79fd.toInt(), 0xaa0f03fd.toInt(), 0xd10081ef.toInt(),
            0xf94017a0.toInt(), 0xb8417001.toInt(), 0x8b1c8021.toInt(), 0x54000f49,
        )
        val instructions = words.mapIndexed { index, word -> Arm64Decoder.decode(word, index * 4L) }
        val pattern = asmPattern("""
            stp x29, x30, [x15, #-0x10]!
            mov x?, x15
            sub x15, x15, #0x20
            ldr x0, [x29, #0x28]
            ldur w1, [x0, #?]
            add x1, x1, x28, lsl #32
            b.ls ?
        """)
        assertTrue(pattern.matches(instructions))
        assertFalse(pattern.matches(instructions.dropLast(1)))
        assertFalse(asmPattern("stp x29, x30, [x15, #0x10]!").matches(instructions))
        assertFalse(asmPattern("mov x?, x15").matches(instructions))
        assertTrue(asmPattern("""
            stp x29, x30, [x15, #-0x10]!
            . @*
            b.ls ?
        """).matches(instructions))
        assertFalse(asmPattern("""
            stp x29, x30, [x15, #-0x10]!
            .
            b.ls ?
        """).matches(instructions))
    }
    private fun sample(vararg words: Int) = words.mapIndexed { index, word ->
        Arm64Decoder.decode(word, index * 4L)
    }

    @Test
    fun repeatsInstructionsWithRegexQuantifiers() {
        val ret = 0xd65f03c0.toInt()
        val nop = 0xd503201f.toInt()
        val instructions = sample(nop, nop, ret)
        assertTrue(asmPattern(".\nret").matches(sample(nop, ret)))
        assertFalse(asmPattern(".\nret").matches(instructions))
        assertTrue(asmPattern("nop @?\nret").matches(sample(ret)))
        assertTrue(asmPattern("nop @?\nret").matches(sample(nop, ret)))
        assertFalse(asmPattern("nop @?\nret").matches(instructions))
        assertTrue(asmPattern("nop @*\nret").matches(sample(ret)))
        assertTrue(asmPattern("nop @*\nret").matches(instructions))
        assertFalse(asmPattern("nop @*\nret").matches(sample(nop, nop, nop)))
        assertTrue(asmPattern("nop @+\nret").matches(instructions))
        assertFalse(asmPattern("nop @+\nret").matches(sample(ret)))
        assertTrue(asmPattern("nop @{2}\nret").matches(instructions))
        assertFalse(asmPattern("nop @{3}\nret").matches(instructions))
        assertTrue(asmPattern("nop @{1,2}\nret").matches(instructions))
        assertFalse(asmPattern("nop @{0,1}\nret").matches(instructions))
        assertTrue(asmPattern("nop @{2,}\nret").matches(instructions))
        assertFalse(asmPattern("nop @{3,}\nret").matches(instructions))
        assertTrue(asmPattern("nop\n. @*\nret").matches(instructions))
        assertFailsWith<IllegalArgumentException> { asmPattern("nop @{3,2}") }
        assertFailsWith<IllegalArgumentException> { asmPattern("...") }
        assertFailsWith<IllegalArgumentException> { asmPattern("*") }
    }

    @Test
    fun matchesMnemonicOnlyAndOptionalTrailingOperands() {
        val ret = sample(0xd65f03c0.toInt())
        val retX0 = sample(0xd65f0000.toInt())
        val movn = sample(0x928028f1.toInt())
        assertTrue(asmPattern("ret").matches(ret))
        assertTrue(asmPattern("ret").matches(retX0))
        assertTrue(asmPattern("movn").matches(movn))
        assertFalse(asmPattern("mov").matches(movn))
        assertTrue(asmPattern("ret (x30)?").matches(ret))
        assertTrue(asmPattern("nop (x0)?").matches(sample(0xd503201f.toInt())))
        assertTrue(asmPattern("ret x30, (x0)?").matches(ret))
        assertFalse(asmPattern("ret (x30)?").matches(retX0))
        assertTrue(asmPattern("ret (x0)?").matches(retX0))
        assertTrue(asmPattern("movn x17, (#0x147)?").matches(movn))
        assertFalse(asmPattern("movn x16, (#0x147)?").matches(movn))
        assertTrue(asmPattern("ret ?").matches(retX0))
        assertTrue(asmPattern("ret ? @?").matches(sample(0xd503201f.toInt())))
        assertTrue(asmPattern("ret ? @?").matches(retX0))
        assertFalse(asmPattern("ret ?").matches(sample(0xd503201f.toInt())))
        assertFailsWith<IllegalArgumentException> { asmPattern("ret (x30)?").bytes() }
    }

}
