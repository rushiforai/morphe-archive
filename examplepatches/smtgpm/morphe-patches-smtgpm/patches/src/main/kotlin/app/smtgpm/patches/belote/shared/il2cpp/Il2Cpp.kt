/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.belote.shared.il2cpp

/**
 * Resolves classes, methods and fields by name in an IL2CPP build
 * (same logic as tools/belote_targets.py).
 */
internal class Il2Cpp(libBytes: ByteArray, metaBytes: ByteArray) {
    val elf = Elf(libBytes)
    val meta = Metadata(metaBytes)

    /** Image name to (method pointer count, methodPointers address) of its CodeGenModule. */
    private val modules = HashMap<String, Pair<Long, Long>>()
    private val fieldOffsetTable: Long
    private val methodStarts: LongArray

    init {
        // One pass over the library: every image name ends in ".dll\0"; read it back to the previous NUL.
        val wanted = meta.imageNames.toHashSet()
        val nameAt = HashMap<String, Int>()
        val dll = ".dll\u0000".toByteArray()
        var p = elf.find(dll)
        while (p >= 0) {
            var start = p
            while (start > 0 && elf.bytes[start - 1] != 0.toByte() && p - start < 256) start--
            val name = String(elf.bytes, start, p + 4 - start, Charsets.UTF_8)
            if (name in wanted && name !in nameAt && start > 0 && elf.bytes[start - 1] == 0.toByte()) nameAt[name] = start
            p = elf.find(dll, p + 1)
        }
        for ((image, pos) in nameAt) {
            val nameVa = elf.o2v(pos) ?: continue
            for (o in elf.relocationsTo(nameVa)) {
                val count = runCatching { elf.q(o + 8) }.getOrDefault(0L)
                val array = elf.relocation(o + 16)
                if (count in 1 until 300_000 && array != null) {
                    modules[image] = count to array
                    break
                }
            }
        }
        fieldOffsetTable = findFieldOffsets()
        val starts = HashSet<Long>()
        for ((count, array) in modules.values) {
            for (i in 0 until count) elf.ptr(array + 8 * i).let { if (it != 0L) starts += it }
        }
        methodStarts = starts.toLongArray().also { it.sort() }
    }

    private fun findFieldOffsets(): Long {
        // MetadataRegistration: fieldOffsetsCount, fieldOffsets, typeDefinitionsSizesCount, ... with
        // both counts equal to the number of types.
        val count = meta.types.size.toLong()
        val pattern = ByteArray(8) { (count shr (8 * it)).toByte() }
        var i = elf.find(pattern)
        while (i >= 0) {
            if (i % 8 == 0 && i + 24 <= elf.bytes.size &&
                (0 until 8).all { elf.bytes[i + 16 + it] == pattern[it] }
            ) {
                val va = elf.o2v(i)
                val table = va?.let { elf.relocation(it + 8) }
                if (table != null) return table
            }
            i = elf.find(pattern, i + 1)
        }
        throw TargetException("IL2CPP metadata registration (field offsets) not found")
    }

    fun type(pattern: String): Metadata.Type {
        val regex = glob(pattern)
        val hits = meta.types.filter { regex.matches(it.fullName) }
        if (hits.size != 1) {
            throw TargetException("class $pattern: ${hits.size} matches" +
                if (hits.isEmpty()) "" else " (${hits.take(4).joinToString { it.fullName }})")
        }
        return hits[0]
    }

    fun method(className: String, name: String, argc: Int, overload: Int? = null): Long {
        val t = type(className)
        val regex = glob(name)
        var hits = meta.methods(t).filter { regex.matches(it.name) && it.argc == argc }
        if (overload != null) {
            if (overload > hits.size) throw TargetException("$className::$name($argc) overload #$overload: only ${hits.size}")
            hits = listOf(hits[overload - 1])
        }
        if (hits.size != 1) throw TargetException("$className::$name($argc): ${hits.size} matches")
        val image = meta.imageOf(t)
        val (count, array) = modules[image] ?: throw TargetException("$className: code module $image not found")
        val rid = hits[0].token and 0xffffff
        val va = if (rid <= count) elf.ptr(array + 8L * (rid - 1)) else 0L
        if (va == 0L) throw TargetException("$className::$name($argc): no compiled code")
        return va
    }

    fun methodEnd(va: Long): Long {
        var i = methodStarts.binarySearch(va)
        i = if (i >= 0) i + 1 else -i - 1
        return if (i < methodStarts.size) methodStarts[i] else va + 0x4000
    }

    fun field(className: String, name: String): Int {
        val t = type(className)
        val index = meta.fields(t).indexOf(name)
        if (index < 0) throw TargetException("$className.$name: field not found")
        val offsets = elf.ptr(fieldOffsetTable + 8L * t.index)
        val offset = elf.int32(offsets + 4L * index)
        if (offset <= 0) throw TargetException("$className.$name: no instance offset (static or generic?)")
        return offset
    }

    fun export(name: String): Long = elf.dynsym[name] ?: throw TargetException("export $name not found")

    /** (address, instruction) of every instruction of the method at [va]. */
    fun code(va: Long): List<Pair<Long, Int>> {
        val end = methodEnd(va)
        return (va until end step 4).map { it to elf.word(it) }
    }

    private fun glob(pattern: String) =
        Regex(pattern.split("*").joinToString(".*") { Regex.escape(it) })
}
