package app.paprika.patches.shared

/**
 * Minimal ECMA-335 reader: enough of the PE/CLI metadata to find a method by its
 * declaring type and name, and to rewrite that method's IL body in place.
 *
 * Only the tables that precede `MethodDef` are decoded (Module .. MemberRef), which is
 * what locating a method requires. Everything here is bounds checked: an unexpected
 * layout throws instead of producing a patched file with the wrong bytes.
 */
internal class ManagedAssembly(private val data: ByteArray) {

    private val stringHeapOffset: Int
    private val blobHeapOffset: Int
    private val stringIndexSize: Int
    private val blobIndexSize: Int
    private val guidIndexSize: Int
    private val rows = IntArray(64)
    private val tableOffsets = IntArray(64)
    private val tableRowSizes = IntArray(64)
    private val sections = ArrayList<Section>()

    val moduleName: String

    private class Section(val virtualAddress: Int, val virtualSize: Int, val rawOffset: Int, val rawSize: Int)

    init {
        val pe = Bytes.u32(data, 0x3C)
        require(Bytes.u32(data, pe) == 0x00004550) { "Not a PE image" }
        val coff = pe + 4
        val sectionCount = Bytes.u16(data, coff + 2)
        val optionalSize = Bytes.u16(data, coff + 16)
        val optional = coff + 20
        val magic = Bytes.u16(data, optional)
        val pe32Plus = magic == 0x20B
        val dataDirectories = optional + if (pe32Plus) 112 else 96
        val sectionTable = optional + optionalSize

        for (i in 0 until sectionCount) {
            val base = sectionTable + i * 40
            sections += Section(
                virtualAddress = Bytes.u32(data, base + 12),
                virtualSize = Bytes.u32(data, base + 8),
                rawOffset = Bytes.u32(data, base + 20),
                rawSize = Bytes.u32(data, base + 16),
            )
        }

        val cliRva = Bytes.u32(data, dataDirectories + 14 * 8)
        val cliHeader = rvaToOffset(cliRva)
        val metadataRva = Bytes.u32(data, cliHeader + 8)
        val metadata = rvaToOffset(metadataRva)
        require(Bytes.u32(data, metadata) == 0x424A5342) { "Not a CLI metadata root" }

        val versionLength = Bytes.u32(data, metadata + 12)
        val streamCountOffset = metadata + 16 + align4(versionLength) + 2
        val streamCount = Bytes.u16(data, streamCountOffset)

        var streamHeader = streamCountOffset + 2
        var tablesStream = -1
        var stringHeap = -1
        var blobHeap = -1

        repeat(streamCount) {
            val offset = Bytes.u32(data, streamHeader)
            val nameEnd = nameEnd(streamHeader + 8)
            val name = Bytes.ascii(data, streamHeader + 8, nameEnd)
            when (name) {
                "#~", "#-" -> tablesStream = metadata + offset
                "#Strings" -> stringHeap = metadata + offset
                "#Blob" -> blobHeap = metadata + offset
            }
            // Stream headers are packed on a 4 byte boundary, counted from the metadata root.
            streamHeader = metadata + align4(nameEnd + 1 - metadata)
        }

        require(tablesStream >= 0 && stringHeap >= 0 && blobHeap >= 0) { "Missing metadata stream" }
        stringHeapOffset = stringHeap
        blobHeapOffset = blobHeap

        val heapSizes = data[tablesStream + 6].toInt() and 0xFF
        stringIndexSize = if (heapSizes and 0x01 != 0) 4 else 2
        guidIndexSize = if (heapSizes and 0x02 != 0) 4 else 2
        blobIndexSize = if (heapSizes and 0x04 != 0) 4 else 2

        val valid = Bytes.u64(data, tablesStream + 8)
        var cursor = tablesStream + 24
        for (table in 0 until 64) {
            if (valid and (1L shl table) != 0L) {
                rows[table] = Bytes.u32(data, cursor)
                cursor += 4
            }
        }
        if (heapSizes and 0x40 != 0) cursor += 4

        var offset = cursor
        for (table in 0..10) {
            tableOffsets[table] = offset
            tableRowSizes[table] = rowSize(table)
            offset += tableRowSizes[table] * rows[table]
        }

        moduleName = if (rows[0] > 0) {
            val nameIndex = readIndex(tableOffsets[0] + 2, stringIndexSize)
            readString(nameIndex)
        } else {
            ""
        }
    }

    private fun align4(value: Int): Int = (value + 3) and 3.inv()

    private fun nameEnd(start: Int): Int {
        var i = start
        while (i < data.size && data[i] != 0.toByte()) i++
        return i
    }

    private fun rvaToOffset(rva: Int): Int {
        for (section in sections) {
            val size = maxOf(section.virtualSize, section.rawSize)
            if (rva >= section.virtualAddress && rva < section.virtualAddress + size) {
                return section.rawOffset + (rva - section.virtualAddress)
            }
        }
        throw IllegalStateException("RVA 0x${rva.toString(16)} is outside every section")
    }

    private fun readIndex(offset: Int, size: Int): Int =
        if (size == 2) Bytes.u16(data, offset) else Bytes.u32(data, offset)

    private fun readString(index: Int): String {
        val start = stringHeapOffset + index
        return Bytes.ascii(data, start, nameEnd(start))
    }

    // --- table schemas (Module .. MemberRef) -------------------------------------------------

    private interface Column {
        fun size(): Int
    }

    private inner class Fixed(val bytes: Int) : Column {
        override fun size() = bytes
    }

    private inner class TableRef(val table: Int) : Column {
        override fun size() = if (rows[table] < 0x10000) 2 else 4
    }

    private inner class Coded(val tables: IntArray, val tagBits: Int) : Column {
        override fun size(): Int {
            var max = 0
            for (table in tables) if (rows[table] > max) max = rows[table]
            return if (max < (1 shl (16 - tagBits))) 2 else 4
        }
    }

    private fun rowSize(table: Int): Int {
        var size = 0
        for (column in schema(table)) size += column.size()
        return size
    }

    private fun schema(table: Int): List<Column> {
        val resolutionScope = Coded(intArrayOf(0, 26, 35, 1), 2)
        val typeDefOrRef = Coded(intArrayOf(2, 1, 27), 2)
        val memberRefParent = Coded(intArrayOf(2, 1, 26, 6, 27), 3)
        return when (table) {
            0 -> listOf(Fixed(2), Fixed(stringIndexSize), Fixed(guidIndexSize), Fixed(guidIndexSize), Fixed(guidIndexSize))
            1 -> listOf(resolutionScope, Fixed(stringIndexSize), Fixed(stringIndexSize))
            2 -> listOf(Fixed(4), Fixed(stringIndexSize), Fixed(stringIndexSize), typeDefOrRef, TableRef(4), TableRef(6))
            3 -> listOf(TableRef(4))
            4 -> listOf(Fixed(2), Fixed(stringIndexSize), Fixed(blobIndexSize))
            5 -> listOf(TableRef(6))
            6 -> listOf(Fixed(4), Fixed(2), Fixed(2), Fixed(stringIndexSize), Fixed(blobIndexSize), TableRef(8))
            7 -> listOf(TableRef(8))
            8 -> listOf(Fixed(2), Fixed(2), Fixed(stringIndexSize))
            9 -> listOf(TableRef(2), typeDefOrRef)
            10 -> listOf(memberRefParent, Fixed(stringIndexSize), Fixed(blobIndexSize))
            else -> throw IllegalArgumentException("Table $table is outside the decoded range")
        }
    }

    // --- lookups -----------------------------------------------------------------------------

    class Method(val name: String, val rva: Int, val attributes: Int)

    private class TypeRow(val name: String, val namespace: String, val methodList: Int, val nextMethodList: Int)

    private fun typeRow(index: Int): TypeRow {
        val rowSize = tableRowSizes[2]
        var cursor = tableOffsets[2] + index * rowSize
        cursor += 4
        val name = readString(readIndex(cursor, stringIndexSize))
        cursor += stringIndexSize
        val namespace = readString(readIndex(cursor, stringIndexSize))
        cursor += stringIndexSize
        cursor += schema(2)[3].size()
        cursor += schema(2)[4].size()
        val methodList = readIndex(cursor, schema(2)[5].size())
        val next = if (index + 1 < rows[2]) {
            val nextCursor = tableOffsets[2] + (index + 1) * rowSize + 4 + 2 * stringIndexSize +
                schema(2)[3].size() + schema(2)[4].size()
            readIndex(nextCursor, schema(2)[5].size())
        } else {
            rows[6] + 1
        }
        return TypeRow(name, namespace, methodList, next)
    }

    /** Method definitions declared by [typeName] in [namespace]. */
    fun methodsOf(typeName: String, namespace: String): List<Method> {
        val result = ArrayList<Method>()
        val rowSize = tableRowSizes[6]
        for (typeIndex in 0 until rows[2]) {
            val type = typeRow(typeIndex)
            if (type.name != typeName || type.namespace != namespace) continue
            for (method in type.methodList until type.nextMethodList) {
                val index = method - 1
                if (index < 0 || index >= rows[6]) continue
                val base = tableOffsets[6] + index * rowSize
                val rva = Bytes.u32(data, base)
                val attributes = Bytes.u16(data, base + 6)
                val name = readString(readIndex(base + 8, stringIndexSize))
                result += Method(name, rva, attributes)
            }
            return result
        }
        return result
    }

    class Body(val headerStart: Int, val codeStart: Int, val codeSize: Int)

    fun bodyOf(rva: Int): Body {
        require(rva != 0) { "Method has no body" }
        val start = rvaToOffset(rva)
        val first = data[start].toInt() and 0xFF
        return if (first and 0x03 == 0x02) {
            val codeSize = first ushr 2
            Body(start, start + 1, codeSize)
        } else {
            val flags = Bytes.u16(data, start)
            val headerWords = flags ushr 12
            require(flags and 0x03 == 0x03) { "Unsupported method body header" }
            Body(start, start + headerWords * 4, Bytes.u32(data, start + 4))
        }
    }

    /** Writes a corlib-free tiny body at the method's body start and blanks the old code. */
    fun replaceBody(method: Method, code: ByteArray) {
        require(code.size in 1..63) { "Tiny method body must hold 1..63 bytes" }
        val body = bodyOf(method.rva)
        val header = (code.size shl 2) or 0x02
        val end = body.codeStart + body.codeSize
        for (i in body.headerStart until end) data[i] = 0
        data[body.headerStart] = header.toByte()
        System.arraycopy(code, 0, data, body.headerStart + 1, code.size)
    }
}
