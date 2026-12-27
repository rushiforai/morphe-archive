package io.github.slyakotdev.patches.logicgames.pro

// A small ECMA-335 reader and IL assembler for the LogicGames family. The seven apps
// share one code base, but every build has different offsets and metadata tokens.
// Edits written against member names and instruction patterns therefore apply to all
// of them, and fail loudly when the code around a site is not what was reviewed.

/** One decoded instruction. [arg] is an Int, Number, member name or absolute IL target. */
internal class IlInstruction(val il: Int, val size: Int, val op: String, val arg: Any?, val token: Int = 0)

private enum class Operand { NONE, I1, U1, I4, I8, R4, R8, BR1, BR4, TOKEN, SWITCH }

private class IlOpcode(val op: String, val operand: Operand, val constant: Int? = null)

private val BRANCHES =
    listOf("br", "brfalse", "brtrue", "beq", "bge", "bgt", "ble", "blt", "bne.un", "bge.un", "bgt.un", "ble.un", "blt.un")

private val OPCODES: Map<Int, IlOpcode> = buildMap {
    fun none(code: Int, vararg names: String) =
        names.forEachIndexed { i, name -> put(code + i, IlOpcode(name, Operand.NONE)) }
    fun tokens(code: Int, vararg names: String) =
        names.forEachIndexed { i, name -> put(code + i, IlOpcode(name, Operand.TOKEN)) }

    none(0x00, "nop", "break")
    for (i in 0..3) {
        put(0x02 + i, IlOpcode("ldarg", Operand.NONE, i))
        put(0x06 + i, IlOpcode("ldloc", Operand.NONE, i))
        put(0x0A + i, IlOpcode("stloc", Operand.NONE, i))
    }
    listOf("ldarg", "ldarga", "starg", "ldloc", "ldloca", "stloc")
        .forEachIndexed { i, name -> put(0x0E + i, IlOpcode(name, Operand.U1)) }
    none(0x14, "ldnull")
    for (i in -1..8) put(0x16 + i, IlOpcode("ldc", Operand.NONE, i))
    put(0x1F, IlOpcode("ldc", Operand.I1))
    put(0x20, IlOpcode("ldc", Operand.I4))
    put(0x21, IlOpcode("ldc.i8", Operand.I8))
    put(0x22, IlOpcode("ldc.r4", Operand.R4))
    put(0x23, IlOpcode("ldc.r8", Operand.R8))
    none(0x25, "dup", "pop")
    tokens(0x27, "jmp", "call", "calli")
    none(0x2A, "ret")
    BRANCHES.forEachIndexed { i, name ->
        put(0x2B + i, IlOpcode(name, Operand.BR1))
        put(0x38 + i, IlOpcode(name, Operand.BR4))
    }
    put(0x45, IlOpcode("switch", Operand.SWITCH))
    none(
        0x46, "ldind.i1", "ldind.u1", "ldind.i2", "ldind.u2", "ldind.i4", "ldind.u4", "ldind.i8", "ldind.i",
        "ldind.r4", "ldind.r8", "ldind.ref", "stind.ref", "stind.i1", "stind.i2", "stind.i4", "stind.i8",
        "stind.r4", "stind.r8", "add", "sub", "mul", "div", "div.un", "rem", "rem.un", "and", "or", "xor",
        "shl", "shr", "shr.un", "neg", "not", "conv.i1", "conv.i2", "conv.i4", "conv.i8", "conv.r4",
        "conv.r8", "conv.u4", "conv.u8",
    )
    tokens(0x6F, "callvirt", "cpobj", "ldobj", "ldstr", "newobj", "castclass", "isinst")
    none(0x76, "conv.r.un")
    tokens(0x79, "unbox")
    none(0x7A, "throw")
    tokens(0x7B, "ldfld", "ldflda", "stfld", "ldsfld", "ldsflda", "stsfld", "stobj")
    none(
        0x82, "conv.ovf.i1.un", "conv.ovf.i2.un", "conv.ovf.i4.un", "conv.ovf.i8.un", "conv.ovf.u1.un",
        "conv.ovf.u2.un", "conv.ovf.u4.un", "conv.ovf.u8.un", "conv.ovf.i.un", "conv.ovf.u.un",
    )
    tokens(0x8C, "box", "newarr")
    none(0x8E, "ldlen")
    tokens(0x8F, "ldelema")
    none(
        0x90, "ldelem.i1", "ldelem.u1", "ldelem.i2", "ldelem.u2", "ldelem.i4", "ldelem.u4", "ldelem.i8",
        "ldelem.i", "ldelem.r4", "ldelem.r8", "ldelem.ref", "stelem.i", "stelem.i1", "stelem.i2",
        "stelem.i4", "stelem.i8", "stelem.r4", "stelem.r8", "stelem.ref",
    )
    tokens(0xA3, "ldelem", "stelem", "unbox.any")
    none(0xB3, "conv.ovf.i1", "conv.ovf.u1", "conv.ovf.i2", "conv.ovf.u2", "conv.ovf.i4", "conv.ovf.u4", "conv.ovf.i8", "conv.ovf.u8")
    tokens(0xD0, "ldtoken")
    none(
        0xD1, "conv.u2", "conv.u1", "conv.i", "conv.ovf.i", "conv.ovf.u", "add.ovf", "add.ovf.un", "mul.ovf",
        "mul.ovf.un", "sub.ovf", "sub.ovf.un", "endfinally",
    )
    put(0xDD, IlOpcode("leave", Operand.BR4))
    put(0xDE, IlOpcode("leave", Operand.BR1))
    none(0xFE01, "ceq", "cgt", "cgt.un", "clt", "clt.un")
    tokens(0xFE06, "ldftn", "ldvirtftn")
    none(0xFE13, "volatile.")
    tokens(0xFE15, "initobj", "constrained.")
    none(0xFE1A, "rethrow")
    tokens(0xFE1C, "sizeof")
}

private val SHORT_BRANCH = OPCODES.filterValues { it.operand == Operand.BR1 }.entries.associate { it.value.op to it.key }
private val LONG_BRANCH = OPCODES.filterValues { it.operand == Operand.BR4 }.entries.associate { it.value.op to it.key }
private val TOKEN_OP = OPCODES.filterValues { it.operand == Operand.TOKEN }.entries.associate { it.value.op to it.key }
private val PLAIN_OP = OPCODES.filterValues { it.operand == Operand.NONE && it.constant == null }.entries.associate { it.value.op to it.key }

/**
 * Edits [dll] in place. Members are named `Type::member` (nested types `Outer/Inner`), with
 * an optional `~hex` suffix that selects the overload whose signature blob contains that text.
 */
internal class ManagedDll(val dll: ByteArray) {
    private val streams = HashMap<String, Int>()
    private val tables = HashMap<Int, Table>()
    private val names = HashMap<Int, String>()
    private val tokens = HashMap<String, MutableList<Int>>()
    private val signatures = HashMap<Int, String>()
    private val sections: List<IntArray>
    private val signatureColumnWide: Boolean

    private class Table(val offset: Int, val columns: IntArray, val rows: Int) {
        val rowSize = columns.sum()
    }

    init {
        val pe = dll.u32le(0x3C)
        val sectionTable = pe + 24 + dll.u16le(pe + 20)
        sections = List(dll.u16le(pe + 6)) {
            val p = sectionTable + it * 40
            intArrayOf(dll.u32le(p + 12), dll.u32le(p + 16), dll.u32le(p + 20))
        }
        val cliHeader = fileOffset(dll.u32le(pe + 24 + 96 + 14 * 8))
        val root = fileOffset(dll.u32le(cliHeader + 8))
        check(dll.u32le(root) == 0x424A5342) { "No CLI metadata in the app's DLL" }
        var p = root + 16 + dll.u32le(root + 12)
        repeat(dll.u16le(p + 2).also { p += 4 }) {
            val name = cString(p + 8)
            streams[name] = root + dll.u32le(p)
            p += 8 + (name.length + 4) / 4 * 4
        }

        p = streams.getValue("#~")
        val heaps = dll[p + 6].toInt()
        val present = dll.u32le(p + 8).toLong() and 0xFFFFFFFFL or (dll.u32le(p + 12).toLong() shl 32)
        p += 24
        val rows = IntArray(64)
        for (i in 0..63) if (present ushr i and 1L == 1L) { rows[i] = dll.u32le(p); p += 4 }

        val str = if (heaps and 1 != 0) 4 else 2
        val guid = if (heaps and 2 != 0) 4 else 2
        val blob = if (heaps and 4 != 0) 4 else 2
        signatureColumnWide = blob == 4
        fun index(table: Int) = if (rows[table] > 0xFFFF) 4 else 2
        fun coded(bits: Int, vararg targets: Int) = if (targets.maxOf { rows[it] } >= 1 shl (16 - bits)) 4 else 2
        val typeDefOrRef = coded(2, 2, 1, 0x1B)
        val memberParent = coded(3, 2, 1, 0x1A, 6, 0x1B)
        val layouts = mapOf(
            0x00 to intArrayOf(2, str, guid, guid, guid),
            0x01 to intArrayOf(coded(2, 0, 0x1A, 0x23, 1), str, str),
            0x02 to intArrayOf(4, str, str, typeDefOrRef, index(4), index(6)),
            0x04 to intArrayOf(2, str, blob),
            0x06 to intArrayOf(4, 2, 2, str, blob, index(8)),
            0x08 to intArrayOf(2, 2, str),
            0x09 to intArrayOf(index(2), typeDefOrRef),
            0x0A to intArrayOf(memberParent, str, blob),
            0x0B to intArrayOf(2, coded(2, 4, 8, 0x17), blob),
            0x0C to intArrayOf(
                coded(5, 6, 4, 1, 2, 8, 9, 10, 0, 0xE, 0x17, 0x14, 0x11, 0x1A, 0x1B, 0x20, 0x23, 0x26, 0x27, 0x28, 0x2A, 0x2B, 0x2C),
                coded(3, 6, 10), blob,
            ),
            0x0D to intArrayOf(coded(1, 4, 8), blob),
            0x0E to intArrayOf(2, coded(2, 2, 6, 0x20), blob),
            0x0F to intArrayOf(2, 4, index(2)),
            0x10 to intArrayOf(4, index(4)),
            0x11 to intArrayOf(blob),
            0x12 to intArrayOf(index(2), index(0x14)),
            0x14 to intArrayOf(2, str, typeDefOrRef),
            0x15 to intArrayOf(index(2), index(0x17)),
            0x17 to intArrayOf(2, str, blob),
            0x18 to intArrayOf(2, index(6), coded(1, 0x14, 0x17)),
            0x19 to intArrayOf(index(2), coded(1, 6, 10), coded(1, 6, 10)),
            0x1A to intArrayOf(str),
            0x1B to intArrayOf(blob),
            0x1C to intArrayOf(2, coded(1, 4, 6), str, index(0x1A)),
            0x1D to intArrayOf(4, index(4)),
            0x20 to intArrayOf(4, 2, 2, 2, 2, 4, blob, str, str),
            0x23 to intArrayOf(2, 2, 2, 2, 4, blob, str, str, blob),
            0x26 to intArrayOf(4, str, blob),
            0x27 to intArrayOf(4, 4, str, str, coded(2, 0x26, 0x23, 0x27)),
            0x28 to intArrayOf(4, 4, str, coded(2, 0x26, 0x23, 0x27)),
            0x29 to intArrayOf(index(2), index(2)),
            0x2A to intArrayOf(2, 2, coded(1, 2, 6), str),
            0x2B to intArrayOf(coded(1, 6, 10), blob),
        )
        for (i in 0..0x2B) if (rows[i] > 0) {
            val table = Table(p, layouts[i] ?: error("Unsupported metadata table 0x${i.toString(16)}"), rows[i])
            tables[i] = table
            p += table.rowSize * table.rows
        }
        nameMembers()
        names.forEach { (token, name) -> tokens.getOrPut(name) { mutableListOf() } += token }
    }

    private fun fileOffset(rva: Int): Int {
        val section = sections.first { rva >= it[0] && rva < it[0] + it[1] }
        return rva - section[0] + section[2]
    }

    private fun cString(offset: Int): String {
        var end = offset
        while (dll[end].toInt() != 0) end++
        return String(dll, offset, end - offset, Charsets.UTF_8)
    }

    private fun columnOffset(table: Int, row: Int, column: Int): Int {
        val t = tables.getValue(table)
        check(row in 1..t.rows) { "Bad metadata row" }
        return t.offset + (row - 1) * t.rowSize + t.columns.take(column).sum()
    }

    private fun column(table: Int, row: Int, column: Int): Int {
        val offset = columnOffset(table, row, column)
        return if (tables.getValue(table).columns[column] == 4) dll.u32le(offset) else dll.u16le(offset)
    }

    private fun rows(table: Int) = 1..(tables[table]?.rows ?: 0)
    private fun string(index: Int) = cString(streams.getValue("#Strings") + index)

    /** Value and following offset of an ECMA compressed unsigned integer. */
    private fun compressed(offset: Int): Pair<Int, Int> {
        val b = dll[offset].toInt() and 0xFF
        fun at(i: Int) = dll[offset + i].toInt() and 0xFF
        return when {
            b and 0x80 == 0 -> b to offset + 1
            b and 0x40 == 0 -> ((b and 0x3F shl 8) or at(1)) to offset + 2
            else -> ((b and 0x1F shl 24) or (at(1) shl 16) or (at(2) shl 8) or at(3)) to offset + 4
        }
    }

    private fun blob(index: Int): String {
        val (length, start) = compressed(streams.getValue("#Blob") + index)
        return (start until start + length).joinToString("") { "%02x".format(dll[it]) }
    }

    private fun nameMembers() {
        for (i in rows(1)) names[0x01000000 or i] = string(column(1, i, 1))
        for (i in rows(2)) names[0x02000000 or i] = string(column(2, i, 1))
        for (i in rows(0x29)) {
            val inner = 0x02000000 or column(0x29, i, 0)
            names[inner] = names[0x02000000 or column(0x29, i, 1)] + "/" + names[inner]
        }
        for (i in rows(0x1B)) names[0x1B000000 or i] = "<spec$i>"
        val types = tables.getValue(2).rows
        for (i in rows(2)) {
            val type = names[0x02000000 or i]
            val fieldEnd = if (i < types) column(2, i + 1, 4) else rows(4).last + 1
            val methodEnd = if (i < types) column(2, i + 1, 5) else rows(6).last + 1
            for (f in column(2, i, 4) until fieldEnd) names[0x04000000 or f] = type + "::" + string(column(4, f, 1))
            for (m in column(2, i, 5) until methodEnd) {
                names[0x06000000 or m] = type + "::" + string(column(6, m, 3))
                signatures[0x06000000 or m] = blob(column(6, m, 4))
            }
        }
        val parents = intArrayOf(2, 1, 0x1A, 6, 0x1B)
        for (i in rows(10)) {
            val parent = column(10, i, 0)
            val owner = names[parents[parent and 7] shl 24 or (parent ushr 3)] ?: "?"
            names[0x0A000000 or i] = owner + "::" + string(column(10, i, 1))
            signatures[0x0A000000 or i] = blob(column(10, i, 2))
        }
        for (i in rows(0x2B)) {
            val method = column(0x2B, i, 0)
            names[0x2B000000 or i] = names[(if (method and 1 == 1) 10 else 6) shl 24 or (method ushr 1)] + "<>"
        }
    }

    private fun userString(token: Int): String {
        val (length, start) = compressed(streams.getValue("#US") + (token and 0xFFFFFF))
        return String(dll, start, maxOf(length - 1, 0), Charsets.UTF_16LE)
    }

    private fun userStringToken(value: String) = findUserString(value) ?: error("The app has no string '$value'")

    private fun findUserString(value: String): Int? {
        val heap = streams.getValue("#US")
        var offset = heap + 1
        val end = streams.values.filter { it > heap }.minOrNull() ?: dll.size
        while (offset < end) {
            val (length, start) = compressed(offset)
            if (length == value.length * 2 + 1 && userString(offset - heap) == value) return 0x70000000 or (offset - heap)
            offset = start + length
        }
        return null
    }

    /** Replace a user string everywhere it is loaded. It cannot grow. */
    fun replaceString(old: String, new: String) =
        overwriteHeapString(dll, streams.getValue("#US") + (userStringToken(old) and 0xFFFFFF), old, new)

    private fun find(member: String, context: Collection<Int> = emptyList()): List<Int> {
        val name = member.substringBefore('~')
        val overload = member.substringAfter('~', "")
        val all = tokens[name].orEmpty().filter { overload in signatures[it].orEmpty() }
        return all.filter { it in context }.distinct().takeIf { it.size == 1 } ?: all
    }

    private fun resolve(member: String, context: Collection<Int>): Int =
        find(member, context).singleOrNull() ?: error("Cannot resolve $member (${find(member, context).size} matches)")

    fun has(member: String) = find(member).isNotEmpty()

    fun hasString(value: String) = findUserString(value) != null

    fun methods(name: String): List<Method> =
        find(name).filter { it ushr 24 == 6 && column(6, it and 0xFFFFFF, 0) != 0 }.map(::Method)

    fun method(name: String): Method =
        methods(name).singleOrNull() ?: error("Expected one method $name, found ${methods(name).size}")

    /** The single method out of [candidates] that refers to [member]. */
    fun methodUsing(member: String, vararg candidates: String): Method =
        candidates.flatMap(::methods).single { method -> method.instructions().any { it.arg == member } }

    inner class Method(val token: Int) {
        val name = names.getValue(token)
        private val row = token and 0xFFFFFF
        private val header = fileOffset(column(6, row, 0))
        private val fat = dll[header].toInt() and 3 == 3
        private val code = header + if (fat) 12 else 1
        private val size get() = if (fat) dll.u32le(header + 4) else (dll[header].toInt() and 0xFF) ushr 2

        private var signature: Int
            get() = column(6, row, 4)
            set(value) {
                val offset = columnOffset(6, row, 4)
                if (signatureColumnWide) dll.putU32le(offset, value) else {
                    dll[offset] = value.toByte()
                    dll[offset + 1] = (value ushr 8).toByte()
                }
            }

        /** The signature blob as hex. */
        val signatureText get() = blob(signature)

        fun uses(member: String) = instructions().any { it.arg == member }

        /** The one member ending in [suffix] that this method uses, for members of generic types. */
        fun calls(suffix: String) = instructions().mapNotNull { it.arg as? String }.filter { it.endsWith(suffix) }.distinct().single()

        fun instructions(): List<IlInstruction> {
            val out = mutableListOf<IlInstruction>()
            var p = code
            val end = code + size
            while (p < end) {
                val start = p
                var opcode = dll[p++].toInt() and 0xFF
                if (opcode == 0xFE) opcode = 0xFE00 or (dll[p++].toInt() and 0xFF)
                val info = OPCODES[opcode] ?: error("Unknown opcode 0x${opcode.toString(16)} in $name")
                var token = 0
                val arg: Any? = when (info.operand) {
                    Operand.NONE -> info.constant
                    Operand.I1 -> dll[p++].toInt()
                    Operand.U1 -> dll[p++].toInt() and 0xFF
                    Operand.I4 -> dll.u32le(p).also { p += 4 }
                    Operand.R4 -> Float.fromBits(dll.u32le(p)).toDouble().also { p += 4 }
                    Operand.I8, Operand.R8 -> {
                        val bits = dll.u32le(p).toLong() and 0xFFFFFFFFL or (dll.u32le(p + 4).toLong() shl 32)
                        p += 8
                        if (info.operand == Operand.R8) Double.fromBits(bits) else bits
                    }
                    Operand.BR1 -> dll[p++].toInt() + (p - code)
                    Operand.BR4 -> dll.u32le(p).let { p += 4; it + (p - code) }
                    Operand.TOKEN -> {
                        token = dll.u32le(p)
                        p += 4
                        if (token ushr 24 == 0x70) "'" + userString(token) + "'" else names[token]
                    }
                    Operand.SWITCH -> {
                        val count = dll.u32le(p)
                        p += 4 + 4 * count
                        List(count) { dll.u32le(p - 4 * (count - it)) + (p - code) }
                    }
                }
                out += IlInstruction(start - code, p - start, info.op, arg, token)
            }
            check(p == end) { "Truncated IL in $name" }
            return out
        }

        private fun matches(actual: IlInstruction, pattern: String): Boolean {
            val (op, arg) = split(pattern)
            if (op != actual.op) return false
            return when {
                arg == null -> actual.arg == null || actual.op in SHORT_BRANCH
                arg == "*" -> true
                arg.startsWith("'") -> actual.arg == arg
                actual.arg is String -> actual.arg == arg.substringBefore('~') && (!arg.contains('~') || actual.token in find(arg))
                actual.arg is Number -> actual.arg.toDouble() == arg.toDouble()
                else -> false
            }
        }

        /** Offsets inside the code where exception clauses start or end. */
        private fun clauseBoundaries(): Set<Int> {
            if (!fat || dll[header].toInt() and 8 == 0) return emptySet()
            val out = mutableSetOf<Int>()
            var p = (code + size + 3) / 4 * 4
            while (true) {
                val kind = dll[p].toInt() and 0xFF
                val wide = kind and 0x40 != 0
                val length = if (wide) dll.u32le(p) ushr 8 else dll[p + 1].toInt() and 0xFF
                for (clause in 0 until (length - 4) / (if (wide) 24 else 12)) {
                    val c = p + 4 + clause * (if (wide) 24 else 12)
                    val (t, tl) = if (wide) dll.u32le(c + 4) to dll.u32le(c + 8) else dll.u16le(c + 2) to (dll[c + 4].toInt() and 0xFF)
                    val (h, hl) = if (wide) dll.u32le(c + 12) to dll.u32le(c + 16) else dll.u16le(c + 5) to (dll[c + 7].toInt() and 0xFF)
                    out += listOf(t, t + tl, h, h + hl)
                }
                if (kind and 0x80 == 0) return out
                p += (length + 3) / 4 * 4
            }
        }

        /**
         * Replace the [count] places that match [pattern] (`*` accepts any operand; branch targets are
         * not compared). The rest of each site is padded with NOPs. In [replacement], `$2` or `$2-5`
         * copies matched instructions, `=2` is the target of the matched branch, `@end` is the first
         * instruction after the site, `@start` that of the method, and `name:` defines the label `@name`.
         */
        fun replace(pattern: String, replacement: String, count: Int = 1): Method {
            val expected = lines(pattern)
            val all = instructions()
            val sites = (0..all.size - expected.size).filter { start ->
                expected.indices.all { matches(all[start + it], expected[it]) }
            }
            check(sites.size == count) { "Expected $count matches in $name, found ${sites.size}: ${expected.first()} ..." }
            sites.forEach { start ->
                val site = all.subList(start, start + expected.size)
                val from = site.first().il
                val to = site.last().let { it.il + it.size }
                val inside = clauseBoundaries() + (all - site.toSet()).flatMap { targets(it) }
                check(inside.none { it > from && it < to }) { "A branch or exception clause enters the edited code in $name" }
                val bytes = assemble(replacement, from, to, site, all.map { it.token })
                check(bytes.size <= to - from) { "Replacement is ${bytes.size - (to - from)} bytes too long in $name" }
                dll.fill(0, code + from, code + to)
                bytes.copyInto(dll, code + from)
            }
            return this
        }

        /** Like [replace] for builds where the site can be absent. */
        fun replaceAll(pattern: String, replacement: String): Method {
            val expected = lines(pattern)
            val all = instructions()
            val count = (0..all.size - expected.size).count { start ->
                expected.indices.all { matches(all[start + it], expected[it]) }
            }
            return if (count == 0) this else replace(pattern, replacement, count)
        }

        /**
         * Replace the whole body. An unused method can take the signature of [signatureOf] and the
         * local variables of [localsOf], as new members cannot be added without growing the DLL.
         */
        fun rewrite(source: String, signatureOf: Method? = null, localsOf: Method? = null) {
            check(clauseBoundaries().isEmpty()) { "$name has exception clauses" }
            val available = size
            val bytes = assemble(source, 0, available, emptyList(), instructions().map { it.token })
            check(bytes.size <= available) { "New body is ${bytes.size - available} bytes too long for $name" }
            dll.fill(0, code, code + available)
            bytes.copyInto(dll, code)
            if (fat) {
                dll.putU32le(header + 4, bytes.size)
                if (dll.u16le(header + 2) < 8) dll[header + 2] = 8
                if (localsOf != null) dll.putU32le(header + 8, dll.u32le(localsOf.header + 8))
            } else {
                check(localsOf == null) { "$name cannot have local variables" }
                dll[header] = (bytes.size shl 2 or 2).toByte()
            }
            if (signatureOf != null) signature = signatureOf.signature
        }

        private fun targets(i: IlInstruction): List<Int> = when {
            i.op == "switch" -> (i.arg as List<*>).map { it as Int }
            i.op in SHORT_BRANCH -> listOf(i.arg as Int)
            else -> emptyList()
        }

        private fun assemble(source: String, from: Int, to: Int, site: List<IlInstruction>, context: List<Int>): ByteArray {
            class Item(val branch: String?, val target: String?, val bytes: ByteArray, var long: Boolean = false) {
                val size get() = if (branch == null) bytes.size else if (long) 5 else 2
            }
            val items = mutableListOf<Item>()
            val labels = HashMap<String, Int>()
            lines(source).forEach { line ->
                val (op, arg) = split(line)
                when {
                    line.endsWith(":") -> labels["@" + line.dropLast(1)] = items.size
                    line.startsWith("$") -> {
                        val first = line.drop(1).substringBefore('-').toInt()
                        val last = line.drop(1).substringAfter('-').toInt()
                        for (i in first..last) {
                            check(targets(site[i]).isEmpty()) { "Cannot copy a branch" }
                            val start = code + site[i].il
                            items += Item(null, null, dll.copyOfRange(start, start + site[i].size))
                        }
                    }
                    op in SHORT_BRANCH -> items += Item(op, arg, ByteArray(0))
                    else -> items += Item(null, null, encode(op, arg, context))
                }
            }
            fun position(index: Int) = from + items.take(index).sumOf { it.size }
            fun target(name: String): Int = when {
                name == "@start" -> 0
                name == "@end" -> to
                name.startsWith("=") -> targets(site[name.drop(1).toInt()]).single()
                else -> position(labels[name] ?: error("Unknown label $name"))
            }
            do {
                var grew = false
                items.forEachIndexed { i, item ->
                    if (item.branch != null && !item.long && target(item.target!!) - position(i + 1) !in -128..127) {
                        item.long = true
                        grew = true
                    }
                }
            } while (grew)
            return items.flatMapIndexed { i, item ->
                if (item.branch == null) item.bytes.asList() else {
                    val delta = target(item.target!!) - position(i + 1)
                    if (item.long) listOf(LONG_BRANCH.getValue(item.branch).toByte()) + int(delta).asList()
                    else listOf(SHORT_BRANCH.getValue(item.branch).toByte(), delta.toByte())
                }
            }.toByteArray()
        }

        private fun encode(op: String, arg: String?, context: List<Int>): ByteArray = when (op) {
            "ldarg", "ldloc", "stloc" -> {
                val value = arg!!.toInt()
                val short = mapOf("ldarg" to 0x02, "ldloc" to 0x06, "stloc" to 0x0A).getValue(op)
                val wide = mapOf("ldarg" to 0x0E, "ldloc" to 0x11, "stloc" to 0x13).getValue(op)
                if (value < 4) byteArrayOf((short + value).toByte()) else byteArrayOf(wide.toByte(), value.toByte())
            }
            "ldc" -> when (val value = arg!!.toInt()) {
                in -1..8 -> byteArrayOf((0x16 + value).toByte())
                in -128..127 -> byteArrayOf(0x1F, value.toByte())
                else -> byteArrayOf(0x20) + int(value)
            }
            "ldc.r4" -> byteArrayOf(0x22) + int(arg!!.toFloat().toRawBits())
            "ldstr" -> byteArrayOf(0x72) + int(userStringToken(arg!!.removeSurrounding("'")))
            in TOKEN_OP -> opcode(TOKEN_OP.getValue(op)) + int(resolve(arg ?: error("$op needs a member"), context))
            in PLAIN_OP -> opcode(PLAIN_OP.getValue(op))
            else -> error("Cannot assemble $op")
        }
    }

    private fun opcode(code: Int) = if (code > 0xFF) byteArrayOf(0xFE.toByte(), code.toByte()) else byteArrayOf(code.toByte())
    private fun int(value: Int) = ByteArray(4) { (value ushr (it * 8)).toByte() }
    // Semicolons inside a quoted string do not separate instructions.
    private fun lines(source: String) =
        source.replace(LABEL, "$1\n").split(SEPARATOR).map { it.trim() }.filter { it.isNotEmpty() }
    private fun split(line: String): Pair<String, String?> =
        line.substringBefore(' ') to line.substringAfter(' ', "").trim().ifEmpty { null }
}

private val LABEL = Regex("(?m)(^\\s*[a-z]+:)(?=\\s)")
private val SEPARATOR = Regex("[\\n;](?=(?:[^']*'[^']*')*[^']*$)")
