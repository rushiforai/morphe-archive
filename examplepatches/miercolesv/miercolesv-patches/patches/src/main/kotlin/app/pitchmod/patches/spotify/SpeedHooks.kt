package app.pitchmod.patches.spotify

import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Finds the vtable slots libpmshim.so hooks in liborbit-jni-spotify.so (arm64), so that the
 * native part follows Spotify updates instead of using fixed offsets:
 *
 *  1. The three time stretchers have a virtual method returning their name
 *     ("TimeStretcherAdvancedSetupImpl", ...): a function starting with ADRP+ADD to it.
 *  2. Among the Advanced stretcher's vtable entries near that method, setSpeedAutomation
 *     references "Setting speed automation with %zu changes" and setPlaybackSpeed references
 *     "setPlaybackSpeed called with speed %f while speed automation is active" (string
 *     references are given to the nearest preceding vtable function).
 *  3. Their distances from the name method apply to the Chipmunk and base stretcher (same
 *     interface); each found function must still look right (reads its double / pointer
 *     argument, or forwards the call to an inner object).
 *
 * Result: six (slot, target) offsets in libpmshim's hook order, or null with a reason.
 */
internal object SpeedHooks {
    private const val R_AARCH64_RELATIVE = 1027L
    private const val SHT_RELA = 4
    private const val SHT_RELR = 19

    class Result(val entries: List<Pair<Long, Long>>?, val message: String)

    private class Load(val vaddr: Long, val offset: Long, val size: Long)

    private class Elf(val data: ByteArray) {
        val b: ByteBuffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
        val loads = ArrayList<Load>()
        var textLo = 0L
        var textHi = 0L
        var textOff = 0L
        val rel = HashMap<Long, Long>()          // slot -> target, relative relocations

        init {
            val phoff = b.getLong(0x20).toInt()
            val phentsize = b.getShort(0x36).toInt()
            val phnum = b.getShort(0x38).toInt()
            for (i in 0 until phnum) {
                val h = phoff + i * phentsize
                if (b.getInt(h) == 1) loads += Load(b.getLong(h + 0x10), b.getLong(h + 8), b.getLong(h + 0x20))
            }
            val shoff = b.getLong(0x28).toInt()
            val shentsize = b.getShort(0x3A).toInt()
            val shnum = b.getShort(0x3C).toInt()
            val shstrndx = b.getShort(0x3E).toInt()
            val strtab = b.getLong(shoff + shstrndx * shentsize + 0x18).toInt()
            for (i in 0 until shnum) {
                val h = shoff + i * shentsize
                val type = b.getInt(h + 4)
                val addr = b.getLong(h + 0x10)
                val off = b.getLong(h + 0x18)
                val size = b.getLong(h + 0x20)
                val name = cstr(strtab + b.getInt(h))
                if (name == ".text") { textLo = addr; textHi = addr + size; textOff = off }
                if (type == SHT_RELA) {
                    var p = off.toInt()
                    while (p + 24 <= off + size) {
                        if (b.getLong(p + 8) and 0xffffffffL == R_AARCH64_RELATIVE) rel[b.getLong(p)] = b.getLong(p + 16)
                        p += 24
                    }
                }
                if (type == SHT_RELR) {                   // packed relative relocations
                    var where = 0L
                    var p = off.toInt()
                    while (p + 8 <= off + size) {
                        val e = b.getLong(p); p += 8
                        if (e and 1L == 0L) {
                            relr(e); where = e + 8
                        } else {
                            var bits = e ushr 1
                            var k = 0
                            while (bits != 0L) { if (bits and 1L != 0L) relr(where + k * 8); bits = bits ushr 1; k++ }
                            where += 63 * 8
                        }
                    }
                }
            }
        }

        private fun relr(slot: Long) { v2o(slot)?.let { rel[slot] = b.getLong(it.toInt()) } }

        fun cstr(at: Int): String { var e = at; while (data[e] != 0.toByte()) e++; return String(data, at, e - at) }
        fun v2o(v: Long): Long? = loads.firstOrNull { v >= it.vaddr && v < it.vaddr + it.size }?.let { v - it.vaddr + it.offset }
        fun o2v(o: Long): Long? = loads.firstOrNull { o >= it.offset && o < it.offset + it.size }?.let { o - it.offset + it.vaddr }
        fun inText(v: Long?) = v != null && v >= textLo && v < textHi
        fun word(v: Long, i: Int = 0) = b.getInt((v2o(v)!! + 4L * i).toInt())

        /** Addresses of every occurrence of [s] (strings may share prefixes and suffixes). */
        fun stringAddrs(s: String): Set<Long> {
            val needle = s.toByteArray()
            val out = HashSet<Long>()
            var i = indexOf(needle, 0)
            while (i >= 0) { o2v(i.toLong())?.let(out::add); i = indexOf(needle, i + 1) }
            return out
        }

        private fun indexOf(n: ByteArray, from: Int): Int {
            outer@ for (i in from..data.size - n.size) {
                if (data[i] != n[0]) continue
                for (k in 1 until n.size) if (data[i + k] != n[k]) continue@outer
                return i
            }
            return -1
        }
    }

    /** ADRP xd + ADD xd, xd, #lo12 (within 8 instructions) at [pc]: the address, else null. */
    private fun Elf.adrpAdd(pc: Long, words: (Long, Int) -> Int): Long? {
        val w = words(pc, 0)
        if (w and 0x9F000000.toInt() != 0x90000000.toInt()) return null
        val rd = w and 31
        var imm = (((w ushr 5) and 0x7FFFF) shl 2) or ((w ushr 29) and 3)
        if (imm and (1 shl 20) != 0) imm -= 1 shl 21
        val page = (pc and 0xFFFL.inv()) + (imm.toLong() shl 12)
        for (k in 1..8) {
            val w2 = words(pc, k)
            if (w2 and 0xFFC00000.toInt() == 0x91000000.toInt() && (w2 ushr 5) and 31 == rd)
                return page + ((w2 ushr 10) and 0xFFF)
        }
        return null
    }

    private fun Elf.isStub(f: Long): Boolean {      // ldr x0, [x0, #imm]; then br / b
        if (word(f) and 0xFFC003FF.toInt() != 0xF9400000.toInt()) return false
        return (1..3).any { val w = word(f, it); w and 0xFFFFFC1F.toInt() == 0xD61F0000.toInt() || w and 0xFC000000.toInt() == 0x14000000 }
    }

    private fun Elf.usesD0(f: Long, n: Int) = (0 until n).any {   // fmov dN, d0 / fcvt sN, d0
        val w = word(f, it) and 0xFFFFFFE0.toInt(); w == 0x1E604000 || w == 0x1E624000
    }

    private fun Elf.movX1(f: Long, n: Int) = (0 until n).any { word(f, it) and 0xFFFFFFE0.toInt() == 0xAA0103E0.toInt() }

    private fun Elf.looksLikeSpeed(f: Long) = isStub(f) || usesD0(f, 16)
    private fun Elf.looksLikeAutomation(f: Long) = isStub(f) || (movX1(f, 12) && !usesD0(f, 8))

    fun find(orbit: ByteArray): Result {
        val elf = try { Elf(orbit) } catch (e: Exception) { return Result(null, "liborbit not readable: $e") }
        if (elf.textHi == 0L) return Result(null, "no .text section")
        if (elf.rel.isEmpty()) return Result(null, "no relative relocations (unsupported relocation format)")

        val bySlotTarget = HashMap<Long, MutableList<Long>>()
        for ((slot, target) in elf.rel) if (elf.inText(target)) bySlotTarget.getOrPut(target) { ArrayList() } += slot
        val words: (Long, Int) -> Int = { pc, i -> elf.word(pc, i) }

        // 1. name() method of each stretcher -> its vtable slot
        val names = listOf("TimeStretcherAdvancedSetupImpl", "TimeStretcherChipmunkSetupImpl", "TimeStretcherSetupImpl")
        val anchors = names.map { name ->
            val addrs = elf.stringAddrs(name + "\u0000")
            val slots = bySlotTarget.keys.filter { f -> elf.adrpAdd(f, words) in addrs }.flatMap { bySlotTarget[it]!! }
            if (slots.size != 1) return Result(null, "vtable of $name: ${slots.size} candidates")
            slots.single()
        }

        // 2. Advanced stretcher: functions in its vtable window that reference the log strings
        val adv = anchors[0]
        val window = (-0x200L until 0x400L step 8).mapNotNull { off -> elf.rel[adv + off]?.takeIf(elf::inText)?.let { off to it } }
        val fns = window.map { it.second }.toSortedSet().toLongArray()
        val keys = mapOf(
            "Setting speed automation with %zu changes" to "automation",
            "setPlaybackSpeed called with speed %f while speed automation is active" to "speed",
        )
        val wanted = HashMap<Long, String>()
        for ((s, k) in keys) for (a in elf.stringAddrs(s)) wanted[a] = k
        val owned = HashMap<Long, MutableSet<String>>()
        val n = ((elf.textHi - elf.textLo) / 4).toInt()
        for (i in 0 until n - 9) {
            val pc = elf.textLo + 4L * i
            val target = elf.adrpAdd(pc, words) ?: continue
            val key = wanted[target] ?: continue
            var j = java.util.Arrays.binarySearch(fns, pc)
            if (j < 0) j = -j - 2
            if (j >= 0 && pc - fns[j] < 0x1000) owned.getOrPut(fns[j]) { HashSet() } += key
        }
        val autoFn = owned.filterValues { "automation" in it }.keys
        val speedFn = owned.filterValues { "speed" in it && "automation" !in it }.keys
        if (autoFn.size != 1 || speedFn.size != 1)
            return Result(null, "Advanced stretcher: ${autoFn.size} setSpeedAutomation, ${speedFn.size} setPlaybackSpeed candidates")
        val autoOff = window.filter { it.second == autoFn.single() }.map { it.first }.singleOrNull()
            ?: return Result(null, "setSpeedAutomation in several slots")
        val speedOff = window.filter { it.second == speedFn.single() }.map { it.first }.singleOrNull()
            ?: return Result(null, "setPlaybackSpeed in several slots")

        // 3. same layout in the other two stretchers, checked
        val speed = ArrayList<Pair<Long, Long>>()
        val auto = ArrayList<Pair<Long, Long>>()
        for ((k, anchor) in anchors.withIndex()) {
            val s = anchor + speedOff
            val a = anchor + autoOff
            val st = elf.rel[s]
            val at = elf.rel[a]
            if (!elf.inText(st) || !elf.inText(at) || st == at || !elf.looksLikeSpeed(st!!) || !elf.looksLikeAutomation(at!!))
                return Result(null, "${names[k]}: slots at +${speedOff.toString(16)} / +${autoOff.toString(16)} do not match")
            speed += s to st
            auto += a to at
        }
        return Result(speed + auto, "speed hooks found: setPlaybackSpeed +0x${speedOff.toString(16)}, setSpeedAutomation +0x${autoOff.toString(16)} from name()")
    }

    /** Writes [entries] (or zeros: hooks off) into libpmshim.so's "PMHOOKS1" table. */
    fun writeTable(shim: ByteArray, entries: List<Pair<Long, Long>>?): ByteArray {
        val marker = "PMHOOKS1".toByteArray()
        val at = (0..shim.size - marker.size).firstOrNull { i -> marker.indices.all { shim[i + it] == marker[it] } }
            ?: throw IllegalStateException("PMHOOKS1 table not found in libpmshim.so")
        val out = shim.copyOf()
        val b = ByteBuffer.wrap(out).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until 6) {
            val (slot, target) = entries?.get(i) ?: (0L to 0L)
            b.putLong(at + 8 + i * 16, slot)
            b.putLong(at + 16 + i * 16, target)
        }
        return out
    }
}
