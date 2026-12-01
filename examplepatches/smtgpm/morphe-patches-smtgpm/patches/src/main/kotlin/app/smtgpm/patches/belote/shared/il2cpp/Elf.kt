/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.belote.shared.il2cpp

import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Minimal 64-bit little-endian ELF reader for libil2cpp.so (same logic as tools/belote_targets.py). */
internal class Elf(val bytes: ByteArray) {
    private val buf: ByteBuffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)

    /** (vaddr, offset, filesz, flags) of every PT_LOAD segment. */
    val loads: List<LongArray>

    /** R_AARCH64_RELATIVE relocations, sorted by offset. */
    private val relOffsets: LongArray
    private val relAddends: LongArray

    val dynsym: Map<String, Long>

    init {
        if (bytes.size < 64 || bytes[0] != 0x7f.toByte() || bytes[1] != 'E'.code.toByte() || bytes[4] != 2.toByte()) {
            throw TargetException("libil2cpp.so is not a 64-bit ELF")
        }
        val phoff = buf.getLong(0x20).toInt()
        val phentsize = buf.getShort(0x36).toInt() and 0xffff
        val phnum = buf.getShort(0x38).toInt() and 0xffff
        val segments = mutableListOf<LongArray>()
        val dyn = HashMap<Long, Long>()
        for (i in 0 until phnum) {
            val p = phoff + i * phentsize
            val type = buf.getInt(p)
            val flags = buf.getInt(p + 4).toLong()
            val offset = buf.getLong(p + 8)
            val vaddr = buf.getLong(p + 16)
            val filesz = buf.getLong(p + 32)
            when (type) {
                1 -> segments += longArrayOf(vaddr, offset, filesz, flags)
                2 -> {
                    var j = offset.toInt()
                    while (j + 16 <= offset + filesz) {
                        val tag = buf.getLong(j)
                        if (tag == 0L) break
                        dyn[tag] = buf.getLong(j + 8)
                        j += 16
                    }
                }
            }
        }
        loads = segments

        val rela = v2o(dyn[7] ?: throw TargetException("no RELA table"))
        val relaSize = (dyn[8] ?: 0L).toInt()
        val offs = LongArray(relaSize / 24)
        val adds = LongArray(relaSize / 24)
        var n = 0
        var sorted = true
        for (j in 0 until relaSize / 24) {
            val e = rela + j * 24
            if ((buf.getLong(e + 8) and 0xffffffffL) == 1027L) { // R_AARCH64_RELATIVE
                offs[n] = buf.getLong(e)
                adds[n] = buf.getLong(e + 16)
                if (n > 0 && offs[n] < offs[n - 1]) sorted = false
                n++
            }
        }
        if (sorted) {
            relOffsets = offs.copyOf(n)
            relAddends = adds.copyOf(n)
        } else {
            val order = (0 until n).sortedBy { offs[it] }
            relOffsets = LongArray(n) { offs[order[it]] }
            relAddends = LongArray(n) { adds[order[it]] }
        }

        val symtab = v2o(dyn[6] ?: 0L)
        val strtab = v2o(dyn[5] ?: 0L)
        val strsz = (dyn[10] ?: 0L).toInt()
        val symbols = HashMap<String, Long>()
        var s = symtab
        while (s + 24 <= strtab && s + 24 <= bytes.size) {
            val name = buf.getInt(s)
            if (name < 0 || name >= strsz) break
            val value = buf.getLong(s + 8)
            if (value != 0L) symbols[cString(strtab + name)] = value
            s += 24
        }
        dynsym = symbols
    }

    /** Virtual address range of the executable segment. */
    val text: LongRange = loads.first { it[3] and 1L != 0L }.let { it[0] until it[0] + it[2] }

    fun v2o(va: Long): Int {
        for (s in loads) if (va >= s[0] && va < s[0] + s[2]) return (va - s[0] + s[1]).toInt()
        throw TargetException("address 0x${va.toString(16)} is not in the file")
    }

    fun o2v(offset: Int): Long? {
        for (s in loads) if (offset >= s[1] && offset < s[1] + s[2]) return offset - s[1] + s[0]
        return null
    }

    fun isReadOnly(va: Long) = loads.any { va >= it[0] && va < it[0] + it[2] && it[3] and 2L == 0L }

    fun relocation(va: Long): Long? {
        val i = relOffsets.binarySearch(va)
        return if (i >= 0) relAddends[i] else null
    }

    /** Offsets of the RELATIVE relocations whose addend is [addend]. */
    fun relocationsTo(addend: Long): List<Long> = buildList {
        for (i in relAddends.indices) if (relAddends[i] == addend) add(relOffsets[i])
    }

    fun q(va: Long): Long = buf.getLong(v2o(va))

    /** A pointer as the loader sees it: the relocation addend if there is one. */
    fun ptr(va: Long): Long = relocation(va) ?: runCatching { q(va) }.getOrDefault(0L)

    fun word(va: Long): Int = buf.getInt(v2o(va))

    fun int32(va: Long): Int = buf.getInt(v2o(va))

    fun float(va: Long): Float? = runCatching { buf.getFloat(v2o(va)) }.getOrNull()

    fun find(needle: ByteArray, from: Int = 0): Int {
        val first = needle[0]
        val last = bytes.size - needle.size
        var i = from
        while (i <= last) {
            if (bytes[i] == first) {
                var j = 1
                while (j < needle.size && bytes[i + j] == needle[j]) j++
                if (j == needle.size) return i
            }
            i++
        }
        return -1
    }

    private fun cString(offset: Int): String {
        var end = offset
        while (end < bytes.size && bytes[end] != 0.toByte()) end++
        return String(bytes, offset, end - offset, Charsets.UTF_8)
    }
}
