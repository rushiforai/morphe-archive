/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.balatro.misc.an1

import app.morphe.patcher.patch.PatchException

/**
 * Reads the string table of the AN1 string library (`libaaaaaaaa.so`, `Java_a1_b2_c3_kgsuylfb`).
 *
 * The library holds every string the repack took out of the Java code. `.rodata` (file offset =
 * address) starts with an empty string (returned for unknown ids), then the CBC IV, the AES-128
 * key and the records `u32 id, u32 length, ciphertext` up to the AES S-box. The cipher is AES-128
 * with the state loaded row by row instead of column by column (the key schedule is the usual
 * one), so a stock AES decrypts garbage: this is a port of the library's own routine.
 * Records with an id above 0xfff, or a length of 0 or not a multiple of 16, are filler.
 * PKCS#7 padding. A later record with the same id wins.
 */
internal object An1Strings {
    private const val IV = 0x641
    private const val KEY = 0x651
    private const val RECORDS = 0x665
    private const val SBOX = 0xf78d
    private const val RCON = 0xf88d
    private const val INV_SBOX = 0xf897
    private const val MAX_ID = 0xfff

    fun decrypt(so: ByteArray): Map<Int, String> {
        fun u8(o: Int) = so[o].toInt() and 0xff
        if (so.size < INV_SBOX + 256 || u8(SBOX) != 0x63 || u8(SBOX + 1) != 0x7c ||
            u8(INV_SBOX) != 0x52 || u8(INV_SBOX + 1) != 0x09
        ) {
            throw PatchException("Unknown AN1 string library layout")
        }
        val sbox = IntArray(256) { u8(SBOX + it) }
        val inv = IntArray(256) { u8(INV_SBOX + it) }

        val w = IntArray(176)
        for (k in 0 until 16) w[k] = u8(KEY + k)
        for (i in 0 until 40) {
            var t = IntArray(4) { w[4 * (i + 3) + it] }
            if ((i + 4) % 4 == 0) {
                t = intArrayOf(sbox[t[1]] xor u8(RCON + (i + 4) / 4 - 1), sbox[t[2]], sbox[t[3]], sbox[t[0]])
            }
            for (k in 0 until 4) w[4 * (i + 4) + k] = w[4 * i + k] xor t[k]
        }
        fun addKey(s: IntArray, round: Int) {
            for (k in 0 until 16) s[k] = s[k] xor w[16 * round + k]
        }

        val iv = IntArray(16) { u8(IV + it) }
        val out = HashMap<Int, String>()
        var p = RECORDS
        while (p + 8 <= SBOX) {
            val id = le32(so, p)
            val length = le32(so, p + 4)
            if (length < 0 || p + 8L + length > SBOX) break
            val data = p + 8
            p += 8 + length
            if (id !in 0..MAX_ID || length == 0 || length % 16 != 0) continue

            val plain = ByteArray(length)
            var previous = iv
            for (b in 0 until length step 16) {
                val block = IntArray(16) { u8(data + b + it) }
                val s = IntArray(16) { block[4 * (it % 4) + it / 4] }
                addKey(s, 10)
                for (round in 9 downTo 1) {
                    invShiftRows(s)
                    for (k in 0 until 16) s[k] = inv[s[k]]
                    addKey(s, round)
                    invMixColumns(s)
                }
                invShiftRows(s)
                for (k in 0 until 16) s[k] = inv[s[k]]
                addKey(s, 0)
                for (k in 0 until 16) {
                    val o = 4 * (k % 4) + k / 4
                    plain[b + o] = (s[k] xor previous[o]).toByte()
                }
                previous = block
            }
            val pad = plain[length - 1].toInt() and 0xff
            val size = if (pad in 1..16) length - pad else length
            out[id] = String(plain, 0, size, Charsets.UTF_8)
        }
        return out
    }

    private fun le32(b: ByteArray, o: Int) = (b[o].toInt() and 0xff) or ((b[o + 1].toInt() and 0xff) shl 8) or
        ((b[o + 2].toInt() and 0xff) shl 16) or ((b[o + 3].toInt() and 0xff) shl 24)

    /** The library's byte moves, in its order. */
    private fun invShiftRows(s: IntArray) {
        val a13 = s[13]; val a1 = s[1]; val a5 = s[5]; val a15 = s[15]
        val a9 = s[9]; val a10 = s[10]; val a14 = s[14]; val a2 = s[2]; val a6 = s[6]
        val a7 = s[7]; val a11 = s[11]; val a3 = s[3]
        s[1] = a13; s[5] = a1; s[9] = a5; s[13] = a9
        s[2] = a10; s[6] = a14; s[10] = a2; s[14] = a6
        s[3] = a7; s[7] = a11; s[11] = a15; s[15] = a3
    }

    private fun mul(a: Int, b: Int): Int {
        var x = a; var y = b; var p = 0
        repeat(8) {
            if (x and 1 != 0) p = p xor y
            y = if (y and 0x80 != 0) ((y shl 1) xor 0x1b) and 0xff else y shl 1
            x = x shr 1
        }
        return p
    }

    private fun invMixColumns(s: IntArray) {
        for (c in 0 until 4) {
            val (a0, a1, a2, a3) = IntArray(4) { s[4 * c + it] }
            s[4 * c] = mul(a0, 14) xor mul(a1, 11) xor mul(a2, 13) xor mul(a3, 9)
            s[4 * c + 1] = mul(a0, 9) xor mul(a1, 14) xor mul(a2, 11) xor mul(a3, 13)
            s[4 * c + 2] = mul(a0, 13) xor mul(a1, 9) xor mul(a2, 14) xor mul(a3, 11)
            s[4 * c + 3] = mul(a0, 11) xor mul(a1, 13) xor mul(a2, 9) xor mul(a3, 14)
        }
    }
}
