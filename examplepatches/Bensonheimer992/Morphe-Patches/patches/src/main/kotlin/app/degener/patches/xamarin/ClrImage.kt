package app.degener.patches.xamarin

import app.morphe.patcher.patch.PatchException
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Reads what the layout patches need from a .NET assembly (ECMA-335): metadata tables, user strings, method bodies
 * and embedded resources. It never changes the layout of the file; changes are byte edits of the same size.
 */
internal class ClrImage(val bytes: ByteArray) {
    private val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
    private val sections: List<IntArray> // virtual address, virtual size, raw data pointer, raw data size
    private val resourcesOffset: Int
    private val stringsOffset: Int
    private val userStringsOffset: Int
    private val userStringsSize: Int
    private val rows = IntArray(64)
    private val tableOffsets = IntArray(64)
    private val rowSizes = IntArray(64)
    private val columns = arrayOfNulls<IntArray>(64) // column sizes per table
    private val stringIndexSize: Int
    private val userStringTokens: Map<String, Int> by lazy(::readUserStrings)

    init {
        val pe = buffer.getInt(0x3C)
        if (buffer.getShort(0).toInt() != 0x5A4D || buffer.getInt(pe) != 0x4550) throw PatchException("Not a PE file")
        val sectionCount = buffer.getShort(pe + 6).toInt()
        val optionalHeader = pe + 24
        val optionalHeaderSize = buffer.getShort(pe + 20).toInt() and 0xFFFF
        val dataDirectories = optionalHeader + if (buffer.getShort(optionalHeader).toInt() == 0x20B) 112 else 96
        sections = (0 until sectionCount).map { i ->
            val at = optionalHeader + optionalHeaderSize + i * 40
            intArrayOf(buffer.getInt(at + 12), buffer.getInt(at + 8), buffer.getInt(at + 20), buffer.getInt(at + 16))
        }
        val cliHeader = offsetOf(buffer.getInt(dataDirectories + 14 * 8))
        val metadata = offsetOf(buffer.getInt(cliHeader + 8))
        resourcesOffset = offsetOf(buffer.getInt(cliHeader + 24))

        if (buffer.getInt(metadata) != 0x424A5342) throw PatchException("No CLI metadata") // "BSJB"
        var at = metadata + 16 + buffer.getInt(metadata + 12)
        val streamCount = buffer.getShort(at + 2).toInt()
        at += 4
        val streams = HashMap<String, IntArray>()
        repeat(streamCount) {
            var end = at + 8
            while (bytes[end] != 0.toByte()) end++
            streams[String(bytes, at + 8, end - at - 8, Charsets.US_ASCII)] =
                intArrayOf(metadata + buffer.getInt(at), buffer.getInt(at + 4))
            at = metadata + ((end - metadata + 4) and 3.inv()) // Names are padded to 4 bytes.
        }
        val tables = streams["#~"] ?: throw PatchException("No compressed metadata tables")
        stringsOffset = streams.getValue("#Strings")[0]
        userStringsOffset = streams.getValue("#US")[0]
        userStringsSize = streams.getValue("#US")[1]

        val heapSizes = bytes[tables[0] + 6].toInt()
        if (heapSizes and 0x40 != 0) throw PatchException("Unsupported metadata tables with extra data")
        val valid = buffer.getLong(tables[0] + 8)
        at = tables[0] + 24
        for (table in 0 until 64) {
            if (valid ushr table and 1L != 0L) {
                rows[table] = buffer.getInt(at)
                at += 4
            }
        }
        if (rows[METHOD_PTR] != 0 || rows[FIELD_PTR] != 0) throw PatchException("Unsupported uncompressed metadata")

        stringIndexSize = if (heapSizes and 1 != 0) 4 else 2
        val guid = if (heapSizes and 2 != 0) 4 else 2
        val blob = if (heapSizes and 4 != 0) 4 else 2
        fun index(table: Int) = if (rows[table] < 0x10000) 2 else 4
        fun coded(vararg tables: Int): Int {
            val bits = 32 - Integer.numberOfLeadingZeros(tables.size - 1)
            return if (tables.all { it < 0 || rows[it] < 1 shl (16 - bits) }) 2 else 4
        }
        val s = stringIndexSize
        val typeDefOrRef = coded(TYPE_DEF, TYPE_REF, TYPE_SPEC)
        val hasCustomAttribute = coded(
            METHOD_DEF, FIELD, TYPE_REF, TYPE_DEF, 0x08, 0x09, MEMBER_REF, 0x00, 0x0E, 0x17, 0x14, 0x11, 0x1A,
            TYPE_SPEC, 0x20, 0x23, 0x26, 0x27, MANIFEST_RESOURCE, 0x2A, 0x2C, 0x2B
        )
        val implementation = coded(0x26, 0x23, 0x27)
        val methodDefOrRef = coded(METHOD_DEF, MEMBER_REF)
        val schema = mapOf(
            0x00 to intArrayOf(2, s, guid, guid, guid),
            TYPE_REF to intArrayOf(coded(0x00, 0x1A, 0x23, TYPE_REF), s, s),
            TYPE_DEF to intArrayOf(4, s, s, typeDefOrRef, index(FIELD), index(METHOD_DEF)),
            FIELD to intArrayOf(2, s, blob),
            METHOD_DEF to intArrayOf(4, 2, 2, s, blob, index(0x08)),
            0x08 to intArrayOf(2, 2, s),
            0x09 to intArrayOf(index(TYPE_DEF), typeDefOrRef),
            MEMBER_REF to intArrayOf(coded(TYPE_DEF, TYPE_REF, 0x1A, METHOD_DEF, TYPE_SPEC), s, blob),
            0x0B to intArrayOf(2, coded(FIELD, 0x08, 0x17), blob),
            0x0C to intArrayOf(hasCustomAttribute, coded(-1, -1, METHOD_DEF, MEMBER_REF, -1), blob),
            0x0D to intArrayOf(coded(FIELD, 0x08), blob),
            0x0E to intArrayOf(2, coded(TYPE_DEF, METHOD_DEF, 0x20), blob),
            0x0F to intArrayOf(2, 4, index(TYPE_DEF)),
            0x10 to intArrayOf(4, index(FIELD)),
            0x11 to intArrayOf(blob),
            0x12 to intArrayOf(index(TYPE_DEF), index(0x14)),
            0x13 to intArrayOf(index(0x14)),
            0x14 to intArrayOf(2, s, typeDefOrRef),
            0x15 to intArrayOf(index(TYPE_DEF), index(0x17)),
            0x16 to intArrayOf(index(0x17)),
            0x17 to intArrayOf(2, s, blob),
            0x18 to intArrayOf(2, index(METHOD_DEF), coded(0x14, 0x17)),
            0x19 to intArrayOf(index(TYPE_DEF), methodDefOrRef, methodDefOrRef),
            0x1A to intArrayOf(s),
            TYPE_SPEC to intArrayOf(blob),
            0x1C to intArrayOf(2, coded(FIELD, METHOD_DEF), s, index(0x1A)),
            0x1D to intArrayOf(4, index(FIELD)),
            0x1E to intArrayOf(4, 4),
            0x1F to intArrayOf(4),
            0x20 to intArrayOf(4, 2, 2, 2, 2, 4, blob, s, s),
            0x21 to intArrayOf(4),
            0x22 to intArrayOf(4, 4, 4),
            0x23 to intArrayOf(2, 2, 2, 2, 4, blob, s, s, blob),
            0x24 to intArrayOf(4, index(0x23)),
            0x25 to intArrayOf(4, 4, 4, index(0x23)),
            0x26 to intArrayOf(4, s, blob),
            0x27 to intArrayOf(4, 4, s, s, implementation),
            MANIFEST_RESOURCE to intArrayOf(4, 4, s, implementation),
            0x29 to intArrayOf(index(TYPE_DEF), index(TYPE_DEF)),
            0x2A to intArrayOf(2, 2, coded(TYPE_DEF, METHOD_DEF), s),
            0x2B to intArrayOf(methodDefOrRef, blob),
            0x2C to intArrayOf(index(0x2A), typeDefOrRef),
        )
        for (table in 0 until 64) {
            if (rows[table] == 0) continue
            val sizes = schema[table] ?: throw PatchException("Unsupported metadata table $table")
            columns[table] = sizes
            rowSizes[table] = sizes.sum()
            tableOffsets[table] = at
            at += rows[table] * rowSizes[table]
        }
    }

    fun offsetOf(rva: Int): Int {
        val section = sections.firstOrNull { rva >= it[0] && rva < it[0] + maxOf(it[1], it[3]) }
            ?: throw PatchException("RVA $rva is in no section")
        return rva - section[0] + section[2]
    }

    private fun cell(table: Int, row: Int, column: Int): Int {
        require(row in 1..rows[table]) { "Row $row of table $table does not exist" }
        val sizes = columns[table]!!
        var at = tableOffsets[table] + (row - 1) * rowSizes[table]
        for (i in 0 until column) at += sizes[i]
        return when (sizes[column]) {
            2 -> buffer.getShort(at).toInt() and 0xFFFF
            else -> buffer.getInt(at)
        }
    }

    private fun string(index: Int): String {
        var end = stringsOffset + index
        while (bytes[end] != 0.toByte()) end++
        return String(bytes, stringsOffset + index, end - stringsOffset - index, Charsets.UTF_8)
    }

    private fun typeName(table: Int, row: Int): String {
        val namespace = string(cell(table, row, 2))
        val name = string(cell(table, row, 1))
        return if (namespace.isEmpty()) name else "$namespace.$name"
    }

    /** The name of what a metadata token refers to, as `Namespace.Type` or `Namespace.Type::Member`. */
    fun nameOf(token: Int): String {
        val row = token and 0xFFFFFF
        return when (token ushr 24) {
            TYPE_REF, TYPE_DEF -> typeName(token ushr 24, row)
            MEMBER_REF -> {
                val parent = cell(MEMBER_REF, row, 0)
                val owner = when (parent and 7) {
                    0 -> typeName(TYPE_DEF, parent ushr 3)
                    1 -> typeName(TYPE_REF, parent ushr 3)
                    else -> "?"
                }
                "$owner::${string(cell(MEMBER_REF, row, 1))}"
            }
            FIELD -> "${typeName(TYPE_DEF, owningType(row, 4))}::${string(cell(FIELD, row, 1))}"
            METHOD_DEF -> "${typeName(TYPE_DEF, owningType(row, 5))}::${string(cell(METHOD_DEF, row, 3))}"
            else -> "?"
        }
    }

    /** The TypeDef row whose field (column 4) or method (column 5) list holds [member]. */
    private fun owningType(member: Int, listColumn: Int): Int {
        var owner = 0
        for (type in 1..rows[TYPE_DEF]) {
            if (cell(TYPE_DEF, type, listColumn) <= member) owner = type else break
        }
        return owner
    }

    /** The token of user string [value], which `ldstr` loads. */
    fun userStringToken(value: String): Int =
        userStringTokens[value] ?: throw PatchException("The assembly has no string \"$value\"")

    /** The user string `ldstr` [token] loads. */
    fun userString(token: Int): String {
        val (start, length, header) = userStringAt(token and 0xFFFFFF)
        return String(bytes, start + header, maxOf(length - 1, 0), Charsets.UTF_16LE)
    }

    // A blob: compressed length, UTF-16 characters and a final byte that flags special characters.
    private fun userStringAt(index: Int): Triple<Int, Int, Int> {
        if (index !in 1 until userStringsSize) throw PatchException("User string $index does not exist")
        val start = userStringsOffset + index
        val first = bytes[start].toInt() and 0xFF
        return when {
            first and 0x80 == 0 -> Triple(start, first, 1)
            first and 0xC0 == 0x80 -> Triple(start, (first and 0x3F) shl 8 or (bytes[start + 1].toInt() and 0xFF), 2)
            else -> Triple(
                start,
                (first and 0x1F) shl 24 or (bytes[start + 1].toInt() and 0xFF shl 16) or
                    (bytes[start + 2].toInt() and 0xFF shl 8) or (bytes[start + 3].toInt() and 0xFF),
                4
            )
        }
    }

    private fun readUserStrings(): Map<String, Int> {
        val tokens = HashMap<String, Int>()
        var index = 1
        while (index < userStringsSize) {
            val (start, length, header) = userStringAt(index)
            if (length > 0) {
                tokens.putIfAbsent(String(bytes, start + header, length - 1, Charsets.UTF_16LE), 0x70000000 or index)
            }
            index += header + length
        }
        return tokens
    }

    /** The IL of method [typeName]`::`[methodName], which must exist exactly once. */
    fun method(typeName: String, methodName: String): Method {
        val type = (1..rows[TYPE_DEF]).singleOrNull { typeName(TYPE_DEF, it) == typeName }
            ?: throw PatchException("Type $typeName not found")
        val first = cell(TYPE_DEF, type, 5)
        val end = if (type < rows[TYPE_DEF]) cell(TYPE_DEF, type + 1, 5) else rows[METHOD_DEF] + 1
        val method = (first until end).singleOrNull { string(cell(METHOD_DEF, it, 3)) == methodName }
            ?: throw PatchException("Method $typeName::$methodName not found")
        return Method(this, "$typeName::$methodName", offsetOf(cell(METHOD_DEF, method, 0)))
    }

    /** The file offset and length of embedded resource [name]. */
    fun resource(name: String): Pair<Int, Int> {
        val row = (1..rows[MANIFEST_RESOURCE]).singleOrNull {
            string(cell(MANIFEST_RESOURCE, it, 2)) == name && cell(MANIFEST_RESOURCE, it, 3) == 0
        } ?: throw PatchException("Resource $name not found")
        val at = resourcesOffset + cell(MANIFEST_RESOURCE, row, 0)
        return at + 4 to buffer.getInt(at)
    }

    /** The name of the assembly, from its Assembly table. */
    val assemblyName: String get() = string(cell(0x20, 1, 7))

    class Instruction(val offset: Int, val opcode: Int, val operand: Long, val size: Int)

    class Method(val image: ClrImage, val name: String, headerOffset: Int) {
        val instructions: List<Instruction>

        init {
            val bytes = image.bytes
            val first = bytes[headerOffset].toInt() and 0xFF
            val (codeOffset, codeSize) = if (first and 3 == 2) {
                headerOffset + 1 to (first ushr 2)
            } else {
                headerOffset + (image.buffer.getShort(headerOffset).toInt() ushr 12 and 0xF) * 4 to
                    image.buffer.getInt(headerOffset + 4)
            }
            val list = ArrayList<Instruction>()
            var at = codeOffset
            while (at < codeOffset + codeSize) {
                var opcode = bytes[at].toInt() and 0xFF
                var operandAt = at + 1
                if (opcode == 0xFE) {
                    opcode = 0xFE00 or (bytes[at + 1].toInt() and 0xFF)
                    operandAt++
                }
                val operandSize = operandSize(opcode, bytes, operandAt)
                val operand = when (operandSize) {
                    1 -> (bytes[operandAt].toInt() and 0xFF).toLong()
                    2 -> (image.buffer.getShort(operandAt).toInt() and 0xFFFF).toLong()
                    4 -> image.buffer.getInt(operandAt).toLong()
                    8 -> image.buffer.getLong(operandAt)
                    else -> 0L
                }
                list += Instruction(at, opcode, operand, operandAt - at + operandSize)
                at = operandAt + operandSize
            }
            instructions = list
        }

        /** Where the instructions match [pattern], one predicate per instruction. */
        fun find(vararg pattern: (Instruction) -> Boolean): List<Int> =
            (0..instructions.size - pattern.size).filter { start ->
                pattern.indices.all { pattern[it](instructions[start + it]) }
            }

        /** Like [find], but there must be exactly one match. */
        fun single(what: String, vararg pattern: (Instruction) -> Boolean): Int =
            find(*pattern).singleOrNull() ?: throw PatchException(
                "$what: expected one match in $name, found ${find(*pattern).size}"
            )

        fun nameOf(instruction: Instruction) = image.nameOf(instruction.operand.toInt())

        fun stringOf(instruction: Instruction) = image.userString(instruction.operand.toInt())
    }

    companion object {
        const val TYPE_REF = 0x01
        const val TYPE_DEF = 0x02
        private const val FIELD_PTR = 0x03
        const val FIELD = 0x04
        private const val METHOD_PTR = 0x05
        const val METHOD_DEF = 0x06
        const val MEMBER_REF = 0x0A
        private const val TYPE_SPEC = 0x1B
        private const val MANIFEST_RESOURCE = 0x28

        private fun operandSize(opcode: Int, bytes: ByteArray, at: Int): Int = when (opcode) {
            in 0x0E..0x13, 0x1F, in 0x2B..0x37, 0xDE, 0xFE12, 0xFE19 -> 1
            in 0xFE09..0xFE0E -> 2
            0x20, 0x22, in 0x27..0x29, in 0x38..0x44, in 0x6F..0x75, 0x79, in 0x7B..0x81, 0x8C, 0x8D, 0x8F,
            0xA3, 0xA4, 0xA5, 0xC2, 0xC6, 0xD0, 0xDD, 0xFE06, 0xFE07, 0xFE15, 0xFE16, 0xFE1C -> 4
            0x21, 0x23 -> 8
            0x45 -> 4 + 4 * ByteBuffer.wrap(bytes, at, 4).order(ByteOrder.LITTLE_ENDIAN).int
            else -> 0
        }
    }
}
