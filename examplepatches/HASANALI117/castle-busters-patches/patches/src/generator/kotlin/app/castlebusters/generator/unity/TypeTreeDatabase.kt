package app.castlebusters.generator.unity

import org.tukaani.xz.LZMAInputStream
import java.io.ByteArrayInputStream

/**
 * Unity's class layouts by engine version, read from a TPK type tree package
 * (AssetRipper's format, the `lzma.tpk` UnityPy ships). Builds strip type trees from their
 * files, so this is where the layout of each engine class comes from.
 */
class TypeTreeDatabase(tpk: ByteArray) {
    private class ClassVersion(val version: Long, val releaseRoot: Int?)
    private class Node(val type: Int, val name: Int, val metaFlag: Int, val children: IntArray)

    private val classes = HashMap<Int, List<ClassVersion?>>()
    private val classVersions = HashMap<Int, List<Long>>()
    private val nodes: List<Node>
    private val strings: List<String>

    /** The newest Unity version the package has layouts for. */
    val newestVersion: Long
    private val cache = HashMap<Pair<Int, Long>, TypeTreeNode>()

    init {
        val header = LeReader(tpk)
        require(header.i32() == 0x2A4B5054) { "Not a TPK file" }
        val tpkVersion = header.u8()
        val compression = header.u8()
        val dataType = header.u8()
        header.u8()
        header.i32()
        val compressedSize = header.i32()
        val uncompressedSize = header.i32()
        require(tpkVersion in 1..2) { "Unsupported TPK version $tpkVersion" }
        require(compression == LZMA && dataType == TYPE_TREE_INFORMATION) { "Expected an LZMA type tree TPK" }

        val packed = header.bytes(compressedSize)
        val props = packed[0]
        val dictionarySize = LeReader(packed, 1).i32()
        val blob = ByteArray(uncompressedSize)
        LZMAInputStream(ByteArrayInputStream(packed, 5, packed.size - 5), uncompressedSize.toLong(), props, dictionarySize)
            .use { input -> var n = 0; while (n < blob.size) n += input.read(blob, n, blob.size - n).also { require(it > 0) } }

        val r = LeReader(blob)
        r.i64() // creation time
        newestVersion = List(r.i32()) { r.i64() }.max()
        repeat(r.i32()) {
            val id = r.i32()
            val versions = ArrayList<Long>()
            val entries = ArrayList<ClassVersion?>()
            repeat(r.i32()) {
                val version = r.i64()
                versions += version
                entries += if (r.u8() != 0) {
                    r.u16() // name
                    r.u16() // base
                    val flags = r.u8()
                    if (flags and HAS_EDITOR_ROOT != 0) r.u16()
                    ClassVersion(version, if (flags and HAS_RELEASE_ROOT != 0) r.u16() else null)
                } else null
            }
            classes[id] = entries
            classVersions[id] = versions
        }
        // Common strings, only used by files that keep their type trees.
        if (tpkVersion == 1) {
            repeat(r.i32()) { r.i64(); r.u8() }
            repeat(r.i32()) { r.u16() }
        } else {
            repeat(r.i32()) { r.i64(); repeat(r.i32() * 2) { r.u16() } }
        }
        nodes = List(r.i32()) {
            val type = r.u16()
            val name = r.u16()
            r.i32() // byte size
            r.i16() // version
            r.u8() // type flags
            val metaFlag = r.i32()
            Node(type, name, metaFlag, IntArray(r.u16()) { r.u16() })
        }
        strings = List(r.i32()) {
            var length = 0
            var shift = 0
            while (true) {
                val b = r.u8()
                length = length or ((b and 0x7F) shl shift)
                shift += 7
                if (b and 0x80 == 0) break
            }
            String(r.bytes(length), Charsets.UTF_8)
        }
    }

    /** The release layout of [classId] in the newest entry at or before [version]. */
    fun node(classId: Int, version: Long): TypeTreeNode = cache.getOrPut(classId to version) {
        val versions = classVersions[classId] ?: throw IllegalArgumentException("No layout for class $classId")
        var found: ClassVersion? = null
        for ((i, v) in versions.withIndex()) {
            if (version >= v) found = classes.getValue(classId)[i] else break
        }
        val root = found?.releaseRoot ?: throw IllegalArgumentException("No layout for class $classId in this Unity version")
        build(root)
    }

    private fun build(index: Int): TypeTreeNode {
        val n = nodes[index]
        return TypeTreeNode(strings[n.type], strings[n.name], n.metaFlag, n.children.map(::build))
    }

    companion object {
        private const val LZMA = 2
        private const val TYPE_TREE_INFORMATION = 0
        private const val HAS_EDITOR_ROOT = 64
        private const val HAS_RELEASE_ROOT = 128

        /** The type tree package bundled with this tool. */
        fun bundled(): TypeTreeDatabase = TypeTreeDatabase(
            TypeTreeDatabase::class.java.getResourceAsStream("lzma.tpk")!!.use { it.readBytes() }
        )
    }
}

private val VERSION = Regex("^(\\d+)\\.(\\d+)\\.(\\d+)(.+?)?(\\d+)?(.*)$", RegexOption.DOT_MATCHES_ALL)
private val VERSION_TYPES = mapOf("a" to 0, "b" to 1, "c" to 2, "f" to 3, "p" to 4, "x" to 5)

/** `6000.0.72f1` as one comparable number, packed as UnityPy and the TPK format pack it. */
fun parseUnityVersion(version: String): Long {
    val m = VERSION.matchEntire(version) ?: throw IllegalArgumentException("Invalid Unity version $version")
    val (major, minor, build, type, number) = m.destructured
    val typeId = if (type.isEmpty()) 3 else VERSION_TYPES[type] ?: 255
    return (major.toLong() shl 48) or (minor.toLong() shl 32) or (build.toLong() shl 16) or
        (typeId.toLong() shl 8) or (number.ifEmpty { "0" }.toLong())
}
