package dev.rea.morphe.patches.desktop

import java.nio.ByteBuffer
import java.nio.ByteOrder.LITTLE_ENDIAN

internal data class ManifestMetadata(val packageName: String, val versionName: String, val versionCode: Int)
internal data class XmlName(val namespace: String?, val local: String)
internal data class XmlValue(val type: Int, val data: Int, val text: String?, val resourceId: Int)
internal data class XmlNode(
    val name: XmlName, val attributes: Map<XmlName, XmlValue>, val depth: Int, val text: List<String>,
)
internal data class ManifestInspection(
    val metadata: ManifestMetadata, val nodes: List<XmlNode>, val strings: List<String>,
)

internal enum class FrameworkAttribute(local: String, val id: Int) {
    NAME("name", 0x01010003),
    LABEL("label", 0x01010001),
    MIN_SDK("minSdkVersion", 0x0101020c),
    TARGET_SDK("targetSdkVersion", 0x01010270),
    VERSION_CODE("versionCode", 0x0101021b),
    VERSION_NAME("versionName", 0x0101021c),
    COMPILE_SDK("compileSdkVersion", 0x01010572),
    COMPILE_SDK_CODENAME("compileSdkVersionCodename", 0x01010573);

    val xmlName = XmlName(BinaryManifest.ANDROID_NS, local)
}

internal object BinaryManifest {
    const val MAX_BYTES = 2L * 1024 * 1024
    private const val XML = 0x0003
    private const val STRING_POOL = 0x0001
    private const val RESOURCE_MAP = 0x0180
    private const val START_NAMESPACE = 0x0100
    private const val END_NAMESPACE = 0x0101
    private const val START_ELEMENT = 0x0102
    private const val END_ELEMENT = 0x0103
    private const val CDATA = 0x0104
    private const val NO_INDEX = -1
    private const val STRING = 0x03
    private const val INT_DEC = 0x10
    private const val INT_HEX = 0x11
    const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
    private const val MAX_DEPTH = 128
    private const val MAX_ATTRIBUTES = 1024
    private const val MAX_STRING_COUNT = 65_536
    private const val MAX_DECODED_STRING_BYTES = 2L * MAX_BYTES

    fun read(bytes: ByteArray): ManifestMetadata = parse(bytes, inspect = false).metadata
    fun inspect(bytes: ByteArray): ManifestInspection = parse(bytes, inspect = true)

    private fun parse(bytes: ByteArray, inspect: Boolean): ManifestInspection {
        require(bytes.size.toLong() in 8..MAX_BYTES)
        val xml = ByteBuffer.wrap(bytes).order(LITTLE_ENDIAN)
        require(xml.u16(0) == XML && xml.u16(2) == 8 && xml.getInt(4) == bytes.size)
        var cursor = 8
        val pool = xml.chunk(cursor)
        require(pool.type == STRING_POOL)
        val strings = readStrings(xml, cursor, pool)
        cursor = pool.end
        var ids = IntArray(0)
        if (cursor < xml.limit() && xml.chunk(cursor).type == RESOURCE_MAP) {
            val map = xml.chunk(cursor)
            require(map.header == 8 && (map.end - cursor - 8) / 4 <= strings.size)
            ids = IntArray((map.end - cursor - 8) / 4) { xml.getInt(cursor + 8 + it * 4) }
            cursor = map.end
        }

        fun text(index: Int): String = strings[index.also { require(it in strings.indices) }]
        fun optionalText(index: Int): String? = if (index == NO_INDEX) null else text(index)

        data class Namespace(val prefix: String?, val uri: String, val depth: Int)
        val elements = ArrayDeque<XmlName>()
        val namespaces = ArrayDeque<Namespace>()
        val nodes = ArrayList<XmlNode>()
        val content = ArrayDeque<MutableList<String>>()
        var metadata: ManifestMetadata? = null
        fun name(offset: Int): XmlName {
            val ns = optionalText(xml.getInt(offset))
            require(ns == null || namespaces.any { it.uri == ns })
            return XmlName(ns, text(xml.getInt(offset + 4)).also { require(it.isNotEmpty()) })
        }
        fun valueType(offset: Int): Int {
            require(xml.u16(offset) == 8 && xml.get(offset + 2) == 0.toByte())
            val type = xml.get(offset + 3).toInt() and 0xff
            require(type in 0..8 || type in 0x10..0x1f)
            if (type == STRING) text(xml.getInt(offset + 4))
            return type
        }
        while (cursor < xml.limit()) {
            val node = xml.chunk(cursor)
            require(node.header == 16)
            optionalText(xml.getInt(cursor + 12))
            val ext = cursor + node.header
            when (node.type) {
                START_NAMESPACE, END_NAMESPACE -> {
                    require(node.end - ext == 8)
                    val namespace = Namespace(optionalText(xml.getInt(ext)), text(xml.getInt(ext + 4)), elements.size)
                    if (node.type == START_NAMESPACE) {
                        require((metadata == null || elements.isNotEmpty()) && namespaces.size < MAX_DEPTH &&
                            namespace.uri.isNotEmpty() &&
                            namespaces.none { it.depth == namespace.depth && it.prefix == namespace.prefix })
                        namespaces.addLast(namespace)
                    } else {
                        require(namespaces.removeLastOrNull() == namespace)
                    }
                }
                START_ELEMENT -> {
                    require(node.end - ext >= 20 && elements.size < MAX_DEPTH)
                    val element = name(ext)
                    val attributeOffset = xml.u16(ext + 8)
                    val attributeSize = xml.u16(ext + 10)
                    val count = xml.u16(ext + 12)
                    require(attributeOffset == 20 && attributeSize == 20 && count <= MAX_ATTRIBUTES &&
                        node.end - ext == attributeOffset + attributeSize * count &&
                        (14..18 step 2).all { xml.u16(ext + it) <= count })
                    val root = elements.isEmpty()
                    if (root) require(metadata == null && element == XmlName(null, "manifest"))
                    val attributes = HashSet<XmlName>()
                    val inspected = if (inspect) LinkedHashMap<XmlName, XmlValue>() else null
                    var pkg: String? = null
                    var version: String? = null
                    var code: Int? = null
                    repeat(count) { i ->
                        val attr = ext + attributeOffset + i * attributeSize
                        val attrName = name(attr)
                        require(attributes.add(attrName))
                        val id = ids.getOrElse(xml.getInt(attr + 4)) { 0 }
                        val raw = optionalText(xml.getInt(attr + 8))
                        val type = valueType(attr + 12)
                        val data = xml.getInt(attr + 16)
                        if (inspected != null) {
                            if (type == STRING) require(raw == null || raw == text(data))
                            inspected[attrName] = XmlValue(type, if (type == STRING) 0 else data,
                                if (type == STRING) text(data) else raw, id)
                        }
                        if (root) {
                            when {
                                attrName == XmlName(null, "package") -> {
                                    require(id == 0 && type == STRING)
                                    pkg = text(data).also { require(raw == null || raw == it) }
                                }
                                attrName == FrameworkAttribute.VERSION_NAME.xmlName ||
                                    id == FrameworkAttribute.VERSION_NAME.id -> {
                                    require(attrName == FrameworkAttribute.VERSION_NAME.xmlName &&
                                        id == FrameworkAttribute.VERSION_NAME.id &&
                                        type == STRING)
                                    version = text(data).also { require(raw == null || raw == it) }
                                }
                                attrName == FrameworkAttribute.VERSION_CODE.xmlName ||
                                    id == FrameworkAttribute.VERSION_CODE.id -> {
                                    require(attrName == FrameworkAttribute.VERSION_CODE.xmlName &&
                                        id == FrameworkAttribute.VERSION_CODE.id &&
                                        type in INT_DEC..INT_HEX && data >= 0)
                                    require(raw == null ||
                                        (if (raw.startsWith("0x", ignoreCase = true)) raw.drop(2).toIntOrNull(16)
                                        else raw.toIntOrNull()) == data)
                                    code = data
                                }
                            }
                        }
                    }
                    if (root) {
                        metadata = ManifestMetadata(
                            requireNotNull(pkg).also { require(it.isNotBlank()) },
                            requireNotNull(version).also { require(it.isNotBlank()) },
                            requireNotNull(code),
                        )
                    }
                    if (inspected != null) {
                        val textNodes = ArrayList<String>()
                        nodes.add(XmlNode(element, inspected, elements.size, textNodes))
                        content.addLast(textNodes)
                    }
                    elements.addLast(element)
                }
                END_ELEMENT -> {
                    require(node.end - ext == 8 && namespaces.none { it.depth == elements.size })
                    require(elements.removeLastOrNull() == name(ext))
                    if (inspect) content.removeLast()
                }
                CDATA -> {
                    require(node.end - ext == 12 && elements.isNotEmpty())
                    val value = text(xml.getInt(ext))
                    if (inspect) content.last().add(value)
                    valueType(ext + 4)
                }
                else -> throw IllegalArgumentException("Invalid binary XML node")
            }
            cursor = node.end
        }
        require(elements.isEmpty() && namespaces.isEmpty())
        return ManifestInspection(requireNotNull(metadata), nodes, if (inspect) strings else emptyList())
    }

    private data class Chunk(val type: Int, val header: Int, val end: Int)

    private fun ByteBuffer.chunk(start: Int): Chunk {
        require(start <= limit() - 8)
        val header = u16(start + 2)
        val size = getInt(start + 4)
        require(header >= 8 && size in header..(limit() - start) && size % 4 == 0)
        return Chunk(u16(start), header, start + size)
    }

    private fun readStrings(xml: ByteBuffer, start: Int, pool: Chunk): List<String> {
        require(pool.header == 28)
        val count = xml.getInt(start + 8)
        val flags = xml.getInt(start + 16)
        val dataOffset = xml.getInt(start + 20)
        val table = start + pool.header
        require(count in 1..MAX_STRING_COUNT && count <= (pool.end - table) / 4 &&
            dataOffset in (pool.header + count * 4)..(pool.end - start))
        // A producer can mark an empty style section at the end of the pool.
        val styleOffset = xml.getInt(start + 24)
        require(xml.getInt(start + 12) == 0 && (styleOffset == 0 || styleOffset == pool.end - start) &&
            flags and 0x101.inv() == 0)
        val utf8 = flags and 0x100 != 0
        val decoder = (if (utf8) Charsets.UTF_8 else Charsets.UTF_16LE).newDecoder()
        val cache = HashMap<Int, String>()
        val dataStart = start + dataOffset
        var decodedBytes = 0L
        return List(count) { i ->
            val offset = xml.getInt(table + i * 4)
            require(offset in 0 until (pool.end - dataStart))
            val value = cache.getOrPut(offset) {
                var pos = dataStart + offset
                fun length8(): Int {
                    require(pos < pool.end)
                    val first = xml.get(pos++).toInt() and 0xff
                    if (first < 128) return first
                    require(pos < pool.end)
                    return ((first and 127) shl 8) or (xml.get(pos++).toInt() and 0xff)
                }
                val chars = if (utf8) length8() else {
                    require(pos <= pool.end - 2)
                    val first = xml.u16(pos)
                    pos += 2
                    if (first < 0x8000) first else {
                        require(pos <= pool.end - 2)
                        val second = xml.u16(pos)
                        pos += 2
                        ((first and 0x7fff) shl 16) or second
                    }
                }
                val width = if (utf8) 1 else 2
                val byteCount = if (utf8) length8() else {
                    require(chars <= (pool.end - pos) / 2)
                    chars * 2
                }
                require(byteCount <= pool.end - pos - width &&
                    (0 until width).all { xml.get(pos + byteCount + it) == 0.toByte() })
                decoder.decode(xml.duplicate().position(pos).limit(pos + byteCount)).toString().also {
                    require(it.length == chars && '\u0000' !in it)
                }
            }
            // apksig caches by index, not by offset, and may decode every alias separately.
            decodedBytes += value.length.toLong() * Char.SIZE_BYTES
            require(decodedBytes <= MAX_DECODED_STRING_BYTES)
            value
        }
    }
}
