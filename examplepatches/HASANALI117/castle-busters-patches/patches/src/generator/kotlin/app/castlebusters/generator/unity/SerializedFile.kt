package app.castlebusters.generator.unity

/** One entry of a serialized file's type table. Type trees themselves are not kept: builds strip them. */
class SerializedType(
    val classId: Int,
    val isStripped: Boolean,
    val scriptTypeIndex: Int,
    val scriptId: ByteArray?,
    val oldTypeHash: ByteArray,
)

/** A file another serialized file refers to (a PPtr's m_FileID counts from 1 into these). */
class FileIdentifier(val tempEmpty: String, val guid: ByteArray, val type: Int, val path: String)

/**
 * An object in a [SerializedFile]. Reads always see the bytes the file was loaded with:
 * [data], once set, only replaces them when the file is saved.
 */
class UnityObject internal constructor(
    val file: SerializedFile,
    val pathId: Long,
    val typeId: Int,
    private val base: ByteArray,
    private val start: Int,
    val size: Int,
) {
    val classId: Int get() = file.types[typeId].classId
    val typeName: String get() = className(classId)
    var data: ByteArray? = null

    /** The bytes the object was loaded with. */
    fun rawData(): ByteArray = base.copyOfRange(start, start + size)

    internal fun writeContent(w: LeWriter): Int {
        val content = data
        if (content != null) w.bytes(content) else w.bytes(base, start, size)
        return content?.size ?: size
    }

    /** [data] if the object was changed, else the loaded bytes. */
    fun currentData(): ByteArray = data?.takeIf { it.isNotEmpty() } ?: rawData()

    /** The loaded object as a tree; throws unless the type tree reads exactly its bytes. */
    fun read(): MutableMap<String, Any?> {
        check(size > 0 || data == null) { "Object $pathId was added in this pass and cannot be read back yet" }
        val reader = LeReader(base, start, start + size)
        @Suppress("UNCHECKED_CAST")
        val tree = TypeTree.read(file.node(classId), reader) as MutableMap<String, Any?>
        check(reader.pos == start + size) { "Read ${reader.pos - start} of $size bytes of $typeName $pathId" }
        return tree
    }

    /** Replaces the object's data with [tree], written with its class's type tree. */
    fun save(tree: Map<String, Any?>) {
        data = LeWriter().also { TypeTree.write(tree, file.node(classId), it) }.toByteArray()
    }
}

/**
 * A Unity serialized file (format 22, as Unity 2020 and later write them), read and written
 * the way UnityPy does, so a file saved here is byte for byte the one UnityPy would save.
 */
class SerializedFile(val name: String, private val bytes: ByteArray, private val trees: TypeTreeDatabase) {
    val formatVersion: Int
    private val reserved: ByteArray
    private val unknown: Long
    val unityVersion: String
    private val targetPlatform: Int
    private val enableTypeTree: Boolean
    private val typeTable = ArrayList<SerializedType>()
    val types: List<SerializedType> get() = typeTable
    val objects = LinkedHashMap<Long, UnityObject>()
    private val scriptTypes = ArrayList<Pair<Int, Long>>()
    val externals: List<FileIdentifier>
    private val refTypes: List<SerializedType>
    private val userInformation: String
    private val version: Long

    init {
        val r = LeReader(bytes)
        r.beI32() // metadata size, file size: 0 from format 22 on
        r.beI32()
        formatVersion = r.beI32()
        require(formatVersion == 22) { "$name: serialized file format $formatVersion is not supported (only 22)" }
        r.beI32() // data offset, also moved below
        require(r.u8() == 0) { "$name: big endian files are not supported" }
        reserved = r.bytes(3)
        r.beI32() // metadata size
        r.beI64() // file size
        val dataOffset = r.beI64()
        unknown = r.beI64()

        unityVersion = r.cString()
        version = parseUnityVersion(unityVersion)
        targetPlatform = r.i32()
        enableTypeTree = r.u8() != 0
        require(!enableTypeTree) { "$name: files with type trees are not supported" }
        repeat(r.i32()) { typeTable += readType(r, false) }

        repeat(r.i32()) {
            r.align()
            val pathId = r.i64()
            val start = r.i64() + dataOffset
            val size = r.u32()
            val typeId = r.i32()
            objects[pathId] = UnityObject(this, pathId, typeId, bytes, start.toInt(), size.toInt())
        }
        repeat(r.i32()) {
            val index = r.i32()
            r.align()
            scriptTypes += index to r.i64()
        }
        externals = List(r.i32()) { FileIdentifier(r.cString(), r.bytes(16), r.i32(), r.cString()) }
        refTypes = List(r.i32()) { readType(r, true) }
        userInformation = r.cString()
    }

    private fun readType(r: LeReader, isRefType: Boolean): SerializedType {
        val classId = r.i32()
        val isStripped = r.u8() != 0
        val scriptTypeIndex = r.i16()
        val scriptId = if ((isRefType && scriptTypeIndex >= 0) || classId == MONO_BEHAVIOUR) r.bytes(16) else null
        return SerializedType(classId, isStripped, scriptTypeIndex, scriptId, r.bytes(16))
    }

    private fun writeType(w: LeWriter, type: SerializedType) {
        w.i32(type.classId)
        w.u8(if (type.isStripped) 1 else 0)
        w.i16(type.scriptTypeIndex)
        type.scriptId?.let { w.bytes(it) }
        w.bytes(type.oldTypeHash)
    }

    fun node(classId: Int): TypeTreeNode = trees.node(classId, version)

    /**
     * Adds an object typed like [template], with [tree] as its data. The template's type index is
     * used as is, as UnityPy-based tools do, so the template must index this file's type table alike.
     */
    fun add(pathId: Long, template: UnityObject, tree: Map<String, Any?>): UnityObject {
        require(types.getOrNull(template.typeId)?.classId == template.classId) {
            "$name and ${template.file.name} index their types differently"
        }
        val obj = UnityObject(this, pathId, template.typeId, EMPTY, 0, 0)
        objects[pathId] = obj
        obj.save(tree)
        return obj
    }

    /**
     * The type of MonoBehaviours that run the script at ([scriptFileId], [scriptPathId]), a PPtr
     * from this file, with the hashes of the script's layout; added if the file has none yet.
     */
    fun scriptType(scriptFileId: Int, scriptPathId: Long, scriptId: ByteArray, oldTypeHash: ByteArray): Int {
        var script = scriptTypes.indexOf(scriptFileId to scriptPathId)
        if (script < 0) {
            script = scriptTypes.size
            scriptTypes += scriptFileId to scriptPathId
        }
        val existing = typeTable.indexOfFirst { it.classId == MONO_BEHAVIOUR && it.scriptTypeIndex == script }
        if (existing >= 0) return existing
        typeTable += SerializedType(MONO_BEHAVIOUR, false, script, scriptId, oldTypeHash)
        return typeTable.size - 1
    }

    /** Adds an object of type [typeId] holding [data] as it is. */
    fun addRaw(pathId: Long, typeId: Int, data: ByteArray): UnityObject {
        require(pathId !in objects) { "$name already has an object $pathId" }
        val obj = UnityObject(this, pathId, typeId, EMPTY, 0, 0)
        obj.data = data
        objects[pathId] = obj
        return obj
    }

    /** Writes the file as UnityPy's SerializedFile.save does. */
    fun save(): ByteArray {
        val meta = LeWriter()
        val data = LeWriter(bytes.size)
        meta.cString(unityVersion)
        meta.i32(targetPlatform)
        meta.u8(if (enableTypeTree) 1 else 0)
        meta.i32(types.size)
        types.forEach { writeType(meta, it) }

        meta.i32(objects.size)
        for (obj in objects.values.sortedBy { it.pathId }) {
            meta.align()
            meta.i64(obj.pathId)
            meta.i64(data.size.toLong())
            meta.i32(obj.data?.size ?: obj.size)
            obj.writeContent(data)
            meta.i32(obj.typeId)
            data.align(8)
        }
        meta.i32(scriptTypes.size)
        for ((index, id) in scriptTypes) {
            meta.i32(index)
            meta.align()
            meta.i64(id)
        }
        meta.i32(externals.size)
        for (e in externals) {
            meta.cString(e.tempEmpty)
            meta.bytes(e.guid)
            meta.i32(e.type)
            meta.cString(e.path)
        }
        meta.i32(refTypes.size)
        refTypes.forEach { writeType(meta, it) }
        meta.cString(userInformation)

        val headerSize = 16 + 4 + 28
        var dataOffset = (headerSize + meta.size).toLong()
        dataOffset += (16 - dataOffset % 16) % 16
        val out = LeWriter((dataOffset + data.size).toInt())
        out.beI32(0)
        out.beI32(0)
        out.beI32(formatVersion)
        out.beI32(0)
        out.u8(0)
        out.bytes(reserved)
        out.beI32(meta.size)
        out.beI64(dataOffset + data.size)
        out.beI64(dataOffset)
        out.beI64(unknown)
        out.bytes(meta.toByteArray())
        out.align(16)
        out.bytes(data.toByteArray())
        return out.toByteArray()
    }

    companion object {
        private val EMPTY = ByteArray(0)
    }
}

const val GAME_OBJECT = 1
const val TRANSFORM = 4
const val MATERIAL = 21
const val TEXTURE_2D = 28
const val ANIMATION_CLIP = 74
const val LINE_RENDERER = 120
const val ANIMATOR_CONTROLLER = 91
const val ANIMATOR = 95
const val ANIMATION = 111
const val MONO_BEHAVIOUR = 114
const val MONO_SCRIPT = 115
const val PARTICLE_SYSTEM = 198
const val SORTING_GROUP = 210
const val SPRITE_RENDERER = 212
const val SPRITE = 213
const val ANIMATOR_OVERRIDE_CONTROLLER = 221

private val CLASS_NAMES = mapOf(
    GAME_OBJECT to "GameObject",
    TRANSFORM to "Transform",
    MATERIAL to "Material",
    TEXTURE_2D to "Texture2D",
    ANIMATION_CLIP to "AnimationClip",
    LINE_RENDERER to "LineRenderer",
    ANIMATOR_CONTROLLER to "AnimatorController",
    ANIMATOR to "Animator",
    ANIMATION to "Animation",
    MONO_BEHAVIOUR to "MonoBehaviour",
    MONO_SCRIPT to "MonoScript",
    PARTICLE_SYSTEM to "ParticleSystem",
    SORTING_GROUP to "SortingGroup",
    SPRITE_RENDERER to "SpriteRenderer",
    SPRITE to "Sprite",
    ANIMATOR_OVERRIDE_CONTROLLER to "AnimatorOverrideController",
)

/** The class name of the classes this tool works with; other classes get a placeholder. */
fun className(classId: Int): String = CLASS_NAMES[classId] ?: "Class$classId"
