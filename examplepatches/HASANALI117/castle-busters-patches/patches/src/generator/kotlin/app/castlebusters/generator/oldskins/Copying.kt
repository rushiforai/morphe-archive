package app.castlebusters.generator.oldskins

import app.castlebusters.generator.unity.PPtrMap
import app.castlebusters.generator.unity.SPRITE
import app.castlebusters.generator.unity.SerializedFile
import app.castlebusters.generator.unity.TEXTURE_2D
import app.castlebusters.generator.unity.UnityObject
import app.castlebusters.generator.unity.long
import app.castlebusters.generator.unity.map
import app.castlebusters.generator.unity.pathId
import app.castlebusters.generator.unity.pptr
import app.castlebusters.generator.unity.walkPptrs
import java.util.Locale
import java.util.zip.CRC32

internal fun fmt(pattern: String, vararg args: Any?): String = String.format(Locale.ROOT, pattern, *args)

/** Animator.StringToHash. */
internal fun stringToHash(value: String): Long = CRC32().apply { update(value.toByteArray(Charsets.UTF_8)) }.value

@Suppress("UNCHECKED_CAST")
internal fun <T> deepCopy(value: T): T = when (value) {
    is Map<*, *> -> LinkedHashMap<Any?, Any?>().also { m -> for ((k, v) in value) m[k] = deepCopy(v) } as T
    is List<*> -> value.mapTo(ArrayList()) { deepCopy(it) } as T
    is ByteArray -> value.copyOf() as T
    else -> value
}

/**
 * Adds objects to the target datapack, each typed like the first object of its class in the same
 * file, or else in the datapack.
 */
open class Inserter(dst: Side) {
    private val templates = HashMap<Any, UnityObject>().apply {
        for (o in dst.bundle.objects) {
            putIfAbsent(o.file to o.typeName, o)
            putIfAbsent(o.typeName, o)
        }
    }
    var added = 0
        private set
    var textureBytes = 0L
        private set

    fun insert(sf: SerializedFile, pathId: Long, typeName: String, tree: Map<String, Any?>) {
        sf.add(pathId, templates[sf to typeName] ?: templates.getValue(typeName), tree)
        added++
    }

    /** Adds an object of type [typeId] holding [data] as it is, for objects without a layout (MonoBehaviours). */
    fun insertRaw(sf: SerializedFile, pathId: Long, typeId: Int, data: ByteArray) {
        sf.addRaw(pathId, typeId, data)
        added++
    }

    /** Moves a texture's streamed pixels into the texture itself, so the copy needs no stream file. */
    fun inlineStream(src: Side, texture: MutableMap<String, Any?>) {
        val stream = texture.map("m_StreamData")
        if (stream.long("size") == 0L) return
        val pixels = src.bundle.resourceData(stream["path"].toString(), stream.long("offset"), stream.long("size"))
        texture["image data"] = pixels
        texture["m_StreamData"] = linkedMapOf<String, Any?>("offset" to 0L, "size" to 0L, "path" to "")
        textureBytes += pixels.size
    }
}

fun clearPptr(p: PPtrMap) {
    p["m_FileID"] = 0
    p["m_PathID"] = 0L
}

/** Copies legacy sprites with their textures, each once, under path ids not in use yet. */
class SpriteCopier(dst: Side) : Inserter(dst) {
    private val nextId = HashMap<SerializedFile, Long>()
    private val copied = HashMap<Key, Long>()

    private fun alloc(sf: SerializedFile): Long {
        var id = (nextId[sf] ?: sf.objects.keys.max()) + 1
        while (id in sf.objects) id++
        nextId[sf] = id
        return id
    }

    /** The new path id of [sprite], copied with [texture] into [sf]. */
    fun copySprite(src: Side, sf: SerializedFile, sprite: Key, texture: Key): Long {
        copied[sprite]?.let { return it }
        if (texture !in copied) {
            val tt = src.obj.getValue(texture).read()
            inlineStream(src, tt)
            val id = alloc(sf)
            copied[texture] = id
            walkPptrs(tt, ::clearPptr)
            insert(sf, id, "Texture2D", tt)
        }
        val st = src.obj.getValue(sprite).read()
        st["m_AtlasTags"] = mutableListOf<Any?>()
        st["m_SpriteAtlas"] = pptr(0, 0L)
        walkPptrs(st, ::clearPptr)
        st.map("m_RD")["texture"] = pptr(0, copied.getValue(texture))
        val id = alloc(sf)
        copied[sprite] = id
        insert(sf, id, "Sprite", st)
        return id
    }
}

/** Sprites by texture name, then by sprite name without surrounding whitespace; and each sprite's texture. */
class SpriteIndex(val byTexture: Map<Any?, Map<Any, Key>>, val textureOf: Map<Key, Key>)

fun spriteIndex(side: Side): SpriteIndex {
    val textureName = HashMap<Key, Any?>()
    for ((k, o) in side.obj) {
        if (o.classId != TEXTURE_2D) continue
        try {
            val tree = o.read()
            if ("m_Name" in tree) textureName[k] = tree["m_Name"]
        } catch (_: Exception) {
        }
    }
    val byTexture = LinkedHashMap<Any?, LinkedHashMap<Any, Key>>()
    val textureOf = LinkedHashMap<Key, Key>()
    for ((k, o) in side.obj) {
        if (o.classId != SPRITE) continue
        val tree = try { o.read() } catch (_: Exception) { continue }
        val texture = Key(k.file, tree.map("m_RD").map("texture").pathId)
        if (texture.pathId == 0L || texture !in textureName) continue
        byTexture.getOrPut(textureName[texture]) { LinkedHashMap() }[trimmedName(tree["m_Name"])] = k
        textureOf[k] = texture
    }
    return SpriteIndex(byTexture, textureOf)
}

/** Overwrites one field of a MonoBehaviour in its current data, through [write]. */
fun patchMono(side: Side, key: Key, spec: List<Field>, field: String, write: (ByteArray, Int) -> Unit) {
    val o = side.obj.getValue(key)
    val raw = o.currentData().copyOf()
    write(raw, mbParse(raw, spec).at.getValue(field))
    o.data = raw
}
