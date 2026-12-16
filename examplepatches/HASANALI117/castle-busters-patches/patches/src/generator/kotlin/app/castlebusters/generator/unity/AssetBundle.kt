package app.castlebusters.generator.unity

import app.castlebusters.patches.oldskins.bundle.BundleHeader
import app.castlebusters.patches.oldskins.bundle.BundleNode
import app.castlebusters.patches.oldskins.bundle.UnityFsBundle
import app.castlebusters.patches.oldskins.bundle.UnityFsWriter
import java.io.File
import java.io.FileNotFoundException

/** A file stored in a bundle: its path, its node flags and its bytes. */
class BundleEntry(val path: String, val flags: Int, val bytes: ByteArray)

/** A UnityFS bundle held in memory: its serialized files parsed, its other files (.resS) as bytes. */
class AssetBundle(val header: BundleHeader, val entries: List<BundleEntry>, private val trees: TypeTreeDatabase) {
    /** The serialized files, in bundle order; null for the other entries. */
    private val parsed = entries.map { if (it.flags and SERIALIZED_FILE != 0) SerializedFile(it.path, it.bytes, trees) else null }

    val files: List<SerializedFile> = parsed.filterNotNull()

    /** Every object, file by file in bundle order, each file's objects in table order. */
    val objects: List<UnityObject> get() = files.flatMap { it.objects.values }

    /** Bytes [offset, offset + size) of the bundle file a texture streams from, found as UnityPy finds it. */
    fun resourceData(path: String, offset: Long, size: Long): ByteArray {
        val base = baseName(path)
        val stem = base.substringBeforeLast('.')
        for (name in listOf(base, "$stem.resource", "$stem.assets.resS", "$stem.resS")) {
            val entry = entries.lastOrNull { baseName(it.path).equals(name, ignoreCase = true) } ?: continue
            return entry.bytes.copyOfRange(Math.toIntExact(offset), Math.toIntExact(offset + size))
        }
        throw FileNotFoundException("Resource file $base not found")
    }

    /** Each file as UnityPy's BundleFile.save writes it: serialized files saved again, the others unchanged. */
    fun save(): List<BundleEntry> = entries.zip(parsed) { e, file -> BundleEntry(e.path, e.flags, file?.save() ?: e.bytes) }

    /** The bundle saved and loaded again. */
    fun reloaded() = AssetBundle(header, save(), trees)

    /** Writes the bundle with LZ4 blocks. */
    fun write(file: File) {
        val saved = save()
        var offset = 0L
        val nodes = saved.map { BundleNode(offset, it.bytes.size.toLong(), it.flags, it.path).also { _ -> offset += it.bytes.size } }
        UnityFsWriter(file, header, nodes).use { writer -> saved.forEach { writer.write(it.bytes, 0, it.bytes.size) } }
    }

    companion object {
        private const val SERIALIZED_FILE = 4

        private fun baseName(path: String) = path.substringAfterLast('/').substringAfterLast('\\')

        fun load(file: File, trees: TypeTreeDatabase): AssetBundle = UnityFsBundle(file).use { bundle ->
            AssetBundle(bundle.header, bundle.nodes.map { node ->
                val bytes = ByteArray(Math.toIntExact(node.size))
                bundle.read(node.offset, bytes, 0, bytes.size)
                BundleEntry(node.path, node.flags, bytes)
            }, trees)
        }
    }
}
