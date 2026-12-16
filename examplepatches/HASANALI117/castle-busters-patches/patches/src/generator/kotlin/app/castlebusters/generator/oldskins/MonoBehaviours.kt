package app.castlebusters.generator.oldskins

/*
 * Reads serialized fields out of MonoBehaviours. IL2CPP builds strip type trees, but Unity's
 * serializer is deterministic: fields are written in declaration order with 4-byte alignment,
 * so given the field list (see FieldSpecs) a record can be parsed directly.
 *
 * A record starts with m_GameObject PPtr(12) + m_Enabled(1) + align(3) + m_Script PPtr(12)
 * + m_Name (string), then the script's own fields.
 */

/** A PPtr as stored in a MonoBehaviour: a file index (0 is this file) and a path id. */
data class Ptr(val fileId: Int, val pathId: Long)

/** How one field is stored: a simple kind, or a list of inlined structs. */
sealed interface Kind {
    data class Simple(val name: String) : Kind
    data class Structs(val fields: List<Field>) : Kind
}

data class Field(val name: String, val kind: Kind)

class MbReader(private val b: ByteArray, var p: Int = 0) {
    /** Where each PPtr read so far starts. */
    val ptrAt = ArrayList<Int>()

    private fun need(n: Int) {
        if (p + n > b.size) throw IndexOutOfBoundsException("Read of $n bytes at $p past ${b.size}")
    }

    fun align() {
        p = (p + 3) and 3.inv()
    }

    fun i32(): Int {
        need(4)
        val v = (b[p].toInt() and 0xFF) or ((b[p + 1].toInt() and 0xFF) shl 8) or
            ((b[p + 2].toInt() and 0xFF) shl 16) or (b[p + 3].toInt() shl 24)
        p += 4
        return v
    }

    fun u32(): Long = i32().toLong() and 0xFFFFFFFFL

    fun i64(): Long {
        val lo = i32().toLong() and 0xFFFFFFFFL
        return (i32().toLong() shl 32) or lo
    }

    fun f32(): Float = Float.fromBits(i32())

    fun u8(): Int {
        need(1)
        return b[p++].toInt() and 0xFF
    }

    fun u16(): Int {
        need(2)
        val v = (b[p].toInt() and 0xFF) or ((b[p + 1].toInt() and 0xFF) shl 8)
        p += 2
        return v
    }

    fun boolean(): Boolean = (u8() != 0).also { align() }

    fun string(): String {
        val n = i32()
        if (n < 0 || p + n > b.size) throw IllegalStateException("Bad string length $n at ${p - 4}")
        return String(b, p, n, Charsets.UTF_8).also { p += n; align() }
    }

    fun ptr(): Ptr {
        ptrAt += p
        return Ptr(i32(), i64())
    }

    /** An AnimationCurve: its keyframes (time, value, slopes, weights: 28 bytes each), then three ints. */
    private fun curve(): Int {
        val keys = i32()
        if (keys < 0 || keys > 100_000) throw IllegalStateException("Bad keyframe count $keys at ${p - 4}")
        need(28 * keys + 12)
        p += 28 * keys + 12
        return keys
    }

    /** A count, then elements; Unity writes byte[] and char[] this way too. */
    fun <T> array(element: () -> T): List<T> {
        val n = i32()
        if (n < 0 || n > 1_000_000) throw IllegalStateException("Bad array count $n at ${p - 4}")
        return List(n) { element() }.also { align() }
    }

    fun read(kind: Kind): Any? = when (kind) {
        is Kind.Structs -> array { kind.fields.associate { it.name to read(it.kind) } }
        is Kind.Simple -> when (kind.name) {
            "str" -> string()
            "int" -> i32()
            "uint" -> u32()
            "float" -> f32()
            "bool" -> boolean()
            "ptr" -> ptr()
            "vec2" -> f32() to f32()
            "vec3" -> Triple(f32(), f32(), f32())
            "curve" -> curve()
            "ptr[]" -> array(::ptr)
            "float[]" -> array(::f32)
            "int[]" -> array(::i32)
            // Sub-word scalars are padded back to 4 bytes, like bool.
            "u8" -> u8().also { align() }
            "char" -> u16().also { align() }
            "u8[]" -> array(::u8)
            "char[]" -> array(::u16)
            else -> throw IllegalArgumentException("Unknown field kind ${kind.name}")
        }
    }
}

class MbHeader(val gameObject: Ptr, val enabled: Boolean, val script: Ptr, val name: String, val end: Int)

fun mbHeader(raw: ByteArray): MbHeader {
    val r = MbReader(raw)
    val gameObject = r.ptr()
    val enabled = r.u8() != 0
    r.align()
    return MbHeader(gameObject, enabled, r.ptr(), r.string(), r.p)
}

/** Parsed fields, where each one and each PPtr starts, for patching in place, and where they end. */
class MbRecord(val values: Map<String, Any?>, val at: Map<String, Int>, val ptrAt: List<Int>, val end: Int) {
    operator fun get(field: String) = values[field]
    fun ptr(field: String) = values[field] as? Ptr
}

/** Parses [spec] out of a MonoBehaviour record; throws on overrun, so a wrong spec fails loudly. */
fun mbParse(raw: ByteArray, spec: List<Field>, start: Int = mbHeader(raw).end): MbRecord {
    val r = MbReader(raw, start)
    val values = LinkedHashMap<String, Any?>()
    val at = HashMap<String, Int>()
    for (field in spec) {
        at[field.name] = r.p
        values[field.name] = r.read(field.kind)
    }
    return MbRecord(values, at, r.ptrAt, r.p)
}

/** Writes `<iq` (file id, path id) at [at], as struct.pack_into does. */
fun ByteArray.putPtr(at: Int, fileId: Int, pathId: Long) {
    for (i in 0 until 4) this[at + i] = (fileId shr (8 * i)).toByte()
    for (i in 0 until 8) this[at + 4 + i] = (pathId shr (8 * i)).toByte()
}
