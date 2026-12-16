package app.castlebusters.generator.unity

import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction

/** One field of a class layout. */
class TypeTreeNode(val type: String, val name: String, val metaFlag: Int, val children: List<TypeTreeNode>) {
    val aligned get() = metaFlag and ALIGN_BYTES != 0

    companion object {
        private const val ALIGN_BYTES = 0x4000
    }
}

/** A string whose bytes are not valid UTF-8, kept as is so it is written back unchanged. */
class RawString(val bytes: ByteArray) {
    override fun equals(other: Any?) = other is RawString && bytes.contentEquals(other.bytes)
    override fun hashCode() = bytes.contentHashCode()
    override fun toString() = String(bytes, Charsets.ISO_8859_1)
}

/**
 * Reads and writes object data through a [TypeTreeNode], as UnityPy's TypeTreeHelper does.
 *
 * Values are plain Kotlin data: a class is a `LinkedHashMap` keyed by field name, an array a
 * `MutableList`, a pair a [Pair], a string a [String] (or [RawString]), TypelessData a
 * [ByteArray], and numbers keep their exact bits, so a value read and written back is unchanged.
 */
object TypeTree {
    private val PRIMITIVES = setOf(
        "SInt8", "UInt8", "char", "short", "SInt16", "unsigned short", "UInt16", "int", "SInt32",
        "unsigned int", "UInt32", "Type*", "long long", "SInt64", "unsigned long long", "UInt64",
        "FileSize", "float", "double", "bool", "string", "TypelessData",
    )

    fun read(node: TypeTreeNode, r: LeReader): Any? {
        var align = node.aligned
        val value: Any? = when {
            node.type in PRIMITIVES -> readPrimitive(node.type, r)
            node.type == "pair" -> Pair(read(node.children[0], r), read(node.children[1], r))
            node.type == "ReferencedObject" || node.type == "ManagedReferencesRegistry" ->
                throw UnsupportedOperationException("${node.type} fields are not supported")
            node.children.isNotEmpty() && node.children[0].type == "Array" -> {
                val array = node.children[0]
                if (array.aligned) align = true
                val size = r.i32()
                if (size < 0) throw IllegalStateException("Negative length read from type tree")
                val element = array.children[1]
                // UnityPy reads aligned element types as one run, aligning once at the end.
                if (element.aligned) readArray(element, r, size) else MutableList(size) { read(element, r) }
            }
            else -> LinkedHashMap<String, Any?>().also { map ->
                for (child in node.children) {
                    if (child.type == "ManagedReferencesRegistry") throw UnsupportedOperationException("Managed references are not supported")
                    map[child.name] = read(child, r)
                }
            }
        }
        if (align) r.align()
        return value
    }

    private fun readArray(node: TypeTreeNode, r: LeReader, size: Int): Any? {
        var align = node.aligned
        val value: Any? = when {
            node.type in PRIMITIVES && node.type != "TypelessData" -> MutableList(size) { readPrimitive(node.type, r) }
            node.type == "pair" -> {
                val (key, value) = node.children
                MutableList(size) {
                    val k = if (key.type in PRIMITIVES) readPrimitive(key.type, r) else read(key, r)
                    Pair(k, if (value.type in PRIMITIVES) readPrimitive(value.type, r) else read(value, r))
                }
            }
            node.children.isNotEmpty() && node.children[0].type == "Array" -> {
                val array = node.children[0]
                if (array.aligned) align = true
                val element = array.children[1]
                MutableList(size) {
                    val n = r.i32()
                    if (element.aligned) readArray(element, r, n) else MutableList(n) { read(element, r) }
                }
            }
            node.type == "TypelessData" || node.type == "ReferencedObject" ->
                throw UnsupportedOperationException("Arrays of ${node.type} are not supported")
            else -> MutableList(size) {
                LinkedHashMap<String, Any?>().also { map -> for (child in node.children) map[child.name] = read(child, r) }
            }
        }
        if (align) r.align()
        return value
    }

    private fun readPrimitive(type: String, r: LeReader): Any? = when (type) {
        "SInt8" -> r.i8()
        "UInt8", "char" -> r.u8()
        "short", "SInt16" -> r.i16()
        "unsigned short", "UInt16" -> r.u16()
        "int", "SInt32" -> r.i32()
        "unsigned int", "UInt32", "Type*" -> r.u32()
        "long long", "SInt64", "unsigned long long", "UInt64", "FileSize" -> r.i64()
        "float" -> Float.fromBits(r.i32())
        "double" -> Double.fromBits(r.i64())
        "bool" -> r.u8() != 0
        "string" -> readString(r)
        "TypelessData" -> {
            val n = r.i32()
            if (n < 0) throw IllegalStateException("Negative length read from type tree")
            r.bytes(n)
        }
        else -> throw IllegalArgumentException(type)
    }

    /** As UnityPy: a length outside the data reads as an empty string, without alignment. */
    private fun readString(r: LeReader): Any {
        val length = r.i32()
        if (length <= 0 || length > r.end - r.pos) return ""
        val bytes = r.bytes(length)
        r.align()
        return try {
            Charsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(bytes))
                .toString()
        } catch (_: CharacterCodingException) {
            RawString(bytes)
        }
    }

    fun write(value: Any?, node: TypeTreeNode, w: LeWriter) {
        var align = node.aligned
        when {
            node.type in PRIMITIVES -> writePrimitive(node.type, value, w)
            node.type == "pair" -> {
                val pair = value as Pair<*, *>
                write(pair.first, node.children[0], w)
                write(pair.second, node.children[1], w)
            }
            node.type == "ReferencedObject" || node.type == "ManagedReferencesRegistry" ->
                throw UnsupportedOperationException("${node.type} fields are not supported")
            node.children.isNotEmpty() && node.children[0].type == "Array" -> {
                val array = node.children[0]
                if (array.aligned) align = true
                val list = value as List<*>
                w.i32(list.size)
                for (element in list) write(element, array.children[1], w)
            }
            else -> {
                val map = value as Map<*, *>
                for (child in node.children) {
                    if (!map.containsKey(child.name)) throw NoSuchElementException("Missing field ${child.name} of ${node.type}")
                    write(map[child.name], child, w)
                }
            }
        }
        if (align) w.align()
    }

    private fun writePrimitive(type: String, value: Any?, w: LeWriter) {
        when (type) {
            "SInt8", "UInt8", "char" -> w.u8(number(value).toInt())
            "short", "SInt16", "unsigned short", "UInt16" -> w.i16(number(value).toInt())
            "int", "SInt32", "unsigned int", "UInt32", "Type*" -> w.i32(number(value).toLong().toInt())
            "long long", "SInt64", "unsigned long long", "UInt64", "FileSize" -> w.i64(number(value).toLong())
            "float" -> w.i32(if (value is Float) value.toRawBits() else number(value).toFloat().toRawBits())
            "double" -> w.i64(if (value is Double) value.toRawBits() else number(value).toDouble().toRawBits())
            "bool" -> w.u8(if (value is Boolean) (if (value) 1 else 0) else (if (number(value).toLong() != 0L) 1 else 0))
            "string" -> {
                val bytes = when (value) {
                    is String -> value.toByteArray(Charsets.UTF_8)
                    is RawString -> value.bytes
                    else -> throw IllegalArgumentException("Not a string: $value")
                }
                w.i32(bytes.size)
                w.bytes(bytes)
                w.align()
            }
            "TypelessData" -> {
                val bytes = value as ByteArray
                w.i32(bytes.size)
                w.bytes(bytes)
            }
        }
    }

    private fun number(value: Any?): Number = when (value) {
        is Number -> value
        is Boolean -> if (value) 1 else 0
        else -> throw IllegalArgumentException("Not a number: $value")
    }
}

/** A PPtr value: a map with m_FileID and m_PathID. */
typealias PPtrMap = MutableMap<String, Any?>

fun pptr(fileId: Int, pathId: Long): PPtrMap = linkedMapOf("m_FileID" to fileId, "m_PathID" to pathId)

/** Calls [fn] on every PPtr in [node], except those inside pairs. */
fun walkPptrs(node: Any?, fn: (PPtrMap) -> Unit) {
    when (node) {
        is MutableMap<*, *> -> {
            @Suppress("UNCHECKED_CAST")
            if (node.containsKey("m_FileID") && node.containsKey("m_PathID")) return fn(node as PPtrMap)
            for (v in node.values) walkPptrs(v, fn)
        }
        is List<*> -> for (v in node) walkPptrs(v, fn)
    }
}

/** Tree access that reads a missing or differently typed field as empty. */
@Suppress("UNCHECKED_CAST")
fun Map<String, Any?>.map(key: String): MutableMap<String, Any?> = (this[key] as? MutableMap<String, Any?>) ?: linkedMapOf()

@Suppress("UNCHECKED_CAST")
fun Map<String, Any?>.list(key: String): MutableList<Any?> = (this[key] as? MutableList<Any?>) ?: mutableListOf()

fun Map<String, Any?>.long(key: String): Long = (this[key] as? Number)?.toLong() ?: 0L

val Map<String, Any?>.pathId: Long get() = long("m_PathID")
