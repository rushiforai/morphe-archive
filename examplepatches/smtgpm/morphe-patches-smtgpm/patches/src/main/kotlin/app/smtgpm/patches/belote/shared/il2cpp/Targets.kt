/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.belote.shared.il2cpp

import kotlin.math.abs

/** An instruction replacement at a libil2cpp.so address. */
internal class Edit(val address: Long, val original: Int, val patched: Int)

/**
 * Everything targets.txt describes, resolved for one game build. Failures are kept per target,
 * so a patch only fails for the targets it needs.
 */
internal class Resolution(
    /** id to address (methods, exports, flags, hooks) or offset (fields, consts). */
    val values: Map<String, Long>,
    val kinds: Map<String, String>,
    val caveSize: Long,
    val edits: Map<String, List<Edit>>,
    /** id or edit group to the reason it failed. */
    val errors: Map<String, String>,
) {
    fun require(ids: Collection<String>) {
        val failed = ids.mapNotNull { id -> errors[id]?.let { "$id: $it" } }
        if (failed.isNotEmpty()) {
            throw TargetException("Belote.com targets not found in this game build:\n" + failed.joinToString("\n") +
                "\nSee docs/UPDATING.md in the patches repository.")
        }
    }
}

internal object Targets {
    /** Kinds stored in belote_table, in file order. */
    val TABLE_KINDS = setOf("method", "export", "flag", "field", "const")

    fun lines(): List<Pair<Int, List<String>>> {
        val text = Targets::class.java.getResourceAsStream("/belote/targets.txt")?.bufferedReader()?.readText()
            ?: throw TargetException("targets.txt resource missing from the patches")
        return text.lines().mapIndexedNotNull { i, raw ->
            val line = if (raw.trimStart().startsWith("#")) "" else raw.substringBefore(" #").trim()
            if (line.isEmpty()) null else (i + 1) to line.split(Regex("\\s+"))
        }
    }

    private fun close(a: Float, b: Float) = abs(a - b) <= 1e-6f + 1e-5f * abs(b)

    /** (address, register, value) of every float literal the method at [va] loads. */
    private fun floatLoads(il: Il2Cpp, va: Long): List<Triple<Long, Int, Float>> {
        val pages = HashMap<Int, Long>()
        val out = mutableListOf<Triple<Long, Int, Float>>()
        for ((a, w) in il.code(va)) {
            val page = Arm64.adrp(w, a)
            if (page != null) {
                pages[page.first] = page.second
                continue
            }
            val fmov = Arm64.fmovS(w)
            if (fmov != null) {
                out += Triple(a, fmov.first, fmov.second)
                continue
            }
            val load = Arm64.ldrS(w) ?: continue
            val base = pages[load.second] ?: continue
            val target = base + load.third
            val value = il.elf.float(target) ?: continue
            if (il.elf.isReadOnly(target)) out += Triple(a, load.first, value)
        }
        return out
    }

    fun resolve(il: Il2Cpp): Resolution {
        val values = LinkedHashMap<String, Long>()
        val kinds = HashMap<String, String>()
        val edits = LinkedHashMap<String, MutableList<Edit>>()
        val errors = LinkedHashMap<String, String>()
        var caveSize = 0L

        for ((lineNumber, f) in lines()) {
            val kind = f[0]
            val key = f[1]
            try {
                fun method(at: Int, overloadAt: Int? = null) =
                    il.method(f[at], f[at + 1], f[at + 2].toInt(), overloadAt?.let { f.getOrNull(it)?.toInt() })
                fun edit(address: Long, patched: Int) {
                    edits.getOrPut(key) { mutableListOf() } += Edit(address, il.elf.word(address), patched)
                }
                when (kind) {
                    "method" -> values[key] = method(2, 5)
                    "export" -> values[key] = il.export(f[2])
                    "flag" -> {
                        val pages = HashMap<Int, Long>()
                        var flag: Long? = null
                        for ((a, w) in il.code(method(2)).take(24)) {
                            Arm64.adrp(w, a)?.let { pages[it.first] = it.second }
                            val b = Arm64.ldrb(w)
                            if (b != null && b.first in pages) { flag = pages.getValue(b.first) + b.second; break }
                        }
                        values[key] = flag ?: throw TargetException("${f[2]}::${f[3]}: lazy-init flag not found")
                    }
                    "field" -> values[key] = il.field(f[2], f[3]).toLong()
                    "const" -> {
                        val value = f[2].removePrefix("0x").toLong(16)
                        val va = method(3)
                        if (il.code(va).none { Arm64.ldrXOffset(it.second)?.toLong() == value }) {
                            throw TargetException("${f[3]}::${f[4]} no longer reads offset ${f[2]}")
                        }
                        values[key] = value
                    }
                    "hook" -> {
                        val va = method(2, 5)
                        val first = il.elf.word(va)
                        if (Arm64.isPcRelative(first)) {
                            throw TargetException("first instruction 0x${first.toUInt().toString(16)} is PC-relative")
                        }
                        values[key] = va
                    }
                    "cave" -> {
                        val va = method(2)
                        values[key] = va
                        caveSize = il.methodEnd(va) - va
                    }
                    "entry" -> {
                        val va = method(2)
                        f.drop(5).forEachIndexed { i, word -> edit(va + 4 * i, word.removePrefix("0x").toLong(16).toInt()) }
                    }
                    "float" -> {
                        val va = method(2)
                        val reg = f[5].toInt()
                        val old = f[6].toFloat()
                        val new = f[7].toFloat()
                        val count = f[9].toInt()
                        val hits = floatLoads(il, va).filter { it.second == reg && close(it.third, old) }
                        if (hits.size != count) throw TargetException("${f[2]}: ${hits.size} loads of $old into s$reg, expected $count")
                        val chosen = if (f[8] == "all") hits else listOf(hits[f[8].toInt() - 1])
                        chosen.forEach { edit(it.first, Arm64.encodeFmovS(reg, new)) }
                    }
                    "movzf" -> {
                        val va = method(2)
                        val old = f[5].toFloat().toRawBits()
                        val new = f[6].toFloat().toRawBits()
                        if (old and 0xffff != 0 || new and 0xffff != 0) throw TargetException("movzf needs floats with a zero low half")
                        val hits = il.code(va).filter { (_, w) ->
                            w and 0xffe00000.toInt() == 0x52a00000 && (w shr 5) and 0xffff == old ushr 16
                        }
                        if (hits.size != 1) throw TargetException("${f[2]}::${f[3]}: ${hits.size} movz of ${f[5]}")
                        val (a, w) = hits[0]
                        edit(a, (w and (0xffff shl 5).inv()) or ((new ushr 16) shl 5))
                    }
                    "takebranch" -> {
                        val va = method(2)
                        val callee = il.method(f[5], f[6], f[7].toInt())
                        val code = il.code(va)
                        val calls = code.indices.filter { Arm64.blTarget(code[it].second, code[it].first) == callee }
                        if (calls.size != 1) throw TargetException("${f[2]}::${f[3]}: ${calls.size} calls to ${f[6]}")
                        val (a, w) = code[calls[0] + 1]
                        val target = Arm64.conditionalTarget(w, a)
                            ?: throw TargetException("${f[2]}::${f[3]}: no conditional branch after ${f[6]}")
                        edit(a, Arm64.encodeB(a, target))
                    }
                    else -> throw TargetException("unknown kind $kind")
                }
                kinds[key] = kind
            } catch (e: TargetException) {
                errors.putIfAbsent(key, "line $lineNumber: ${e.message}")
            } catch (e: RuntimeException) {
                errors.putIfAbsent(key, "line $lineNumber: ${e.javaClass.simpleName}: ${e.message}")
            }
        }
        return Resolution(values, kinds, caveSize, edits, errors)
    }
}
