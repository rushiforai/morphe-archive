/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.belote.shared.il2cpp

/** The few ARM64 encodings the targets need (same as tools/belote_targets.py). */
internal object Arm64 {
    private fun signExtend(v: Long, bits: Int): Long = (v shl (64 - bits)) shr (64 - bits)

    /** ADRP: (register, page address) */
    fun adrp(w: Int, pc: Long): Pair<Int, Long>? {
        if (w and 0x9f000000.toInt() != 0x90000000.toInt()) return null
        val imm = signExtend(((w.toLong() shr 5) and 0x7ffff) shl 2 or ((w.toLong() shr 29) and 3), 21)
        return (w and 31) to (pc and 0xfffL.inv()) + (imm shl 12)
    }

    /** LDR St, [Xn, #imm]: (t, n, offset) */
    fun ldrS(w: Int): Triple<Int, Int, Int>? =
        if (w and 0xffc00000.toInt() != 0xbd400000.toInt()) null
        else Triple(w and 31, (w shr 5) and 31, ((w shr 10) and 0xfff) * 4)

    /** LDR Xt, [Xn, #imm]: offset */
    fun ldrXOffset(w: Int): Int? =
        if (w and 0xffc00000.toInt() != 0xf9400000.toInt()) null else ((w shr 10) and 0xfff) * 8

    /** LDRB Wt, [Xn, #imm]: (n, offset) */
    fun ldrb(w: Int): Pair<Int, Int>? =
        if (w and 0xffc00000.toInt() != 0x39400000) null else ((w shr 5) and 31) to ((w shr 10) and 0xfff)

    private fun fmovValue(imm8: Int): Float {
        val a = imm8 shr 7
        val b = (imm8 shr 6) and 1
        val cdefgh = imm8 and 0x3f
        return Float.fromBits((a shl 31) or ((if (b == 1) 0x1f else 0x20) shl 25) or (cdefgh shl 19))
    }

    /** FMOV St, #imm: (t, value) */
    fun fmovS(w: Int): Pair<Int, Float>? =
        if (w and 0xffe01fe0.toInt() != 0x1e201000) null else (w and 31) to fmovValue((w shr 13) and 0xff)

    fun encodeFmovS(reg: Int, value: Float): Int {
        if (value == 0f) return 0x1e2703e0 or reg // fmov sN, wzr
        for (imm8 in 0 until 256) if (fmovValue(imm8) == value) return 0x1e201000 or (imm8 shl 13) or reg
        throw TargetException("$value cannot be encoded as fmov immediate")
    }

    /** BL target, or null. */
    fun blTarget(w: Int, pc: Long): Long? =
        if (w and 0xfc000000.toInt() != 0x94000000.toInt()) null else pc + signExtend((w and 0x3ffffff).toLong(), 26) * 4

    /** CBZ/CBNZ/TBZ/TBNZ target, or null. */
    fun conditionalTarget(w: Int, pc: Long): Long? = when (w and 0x7e000000) {
        0x34000000 -> pc + signExtend(((w shr 5) and 0x7ffff).toLong(), 19) * 4
        0x36000000 -> pc + signExtend(((w shr 5) and 0x3fff).toLong(), 14) * 4
        else -> null
    }

    fun encodeB(pc: Long, target: Long): Int {
        val offset = (target - pc) / 4
        if (offset !in -(1L shl 25) until (1L shl 25)) throw TargetException("branch out of range")
        return 0x14000000 or (offset.toInt() and 0x3ffffff)
    }

    /** True for instructions that cannot run from a trampoline unchanged. */
    fun isPcRelative(w: Int): Boolean =
        w and 0x1f000000 == 0x10000000 ||             // adr/adrp
            w and 0x7c000000 == 0x14000000 ||         // b/bl
            w and 0x7e000000 == 0x34000000 ||         // cbz/cbnz
            w and 0x7e000000 == 0x36000000 ||         // tbz/tbnz
            w and 0xff000010.toInt() == 0x54000000 || // b.cond
            w and 0x3b000000 == 0x18000000            // ldr literal
}
