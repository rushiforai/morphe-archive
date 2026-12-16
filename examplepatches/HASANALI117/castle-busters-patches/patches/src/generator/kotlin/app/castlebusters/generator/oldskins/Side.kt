package app.castlebusters.generator.oldskins

import app.castlebusters.generator.unity.AssetBundle
import app.castlebusters.generator.unity.GAME_OBJECT
import app.castlebusters.generator.unity.MONO_BEHAVIOUR
import app.castlebusters.generator.unity.MONO_SCRIPT
import app.castlebusters.generator.unity.RawString
import app.castlebusters.generator.unity.SerializedFile
import app.castlebusters.generator.unity.TRANSFORM
import app.castlebusters.generator.unity.UnityObject
import app.castlebusters.generator.unity.list
import app.castlebusters.generator.unity.map
import app.castlebusters.generator.unity.pathId

/** An object's address: path ids are unique only within one serialized file. */
data class Key(val file: SerializedFile, val pathId: Long)

/** A parsed UnitData record and where it lives. */
class UnitRecord(val record: MbRecord, val key: Key) {
    val cardId get() = record["cardID"] as String
    fun ptr(field: String) = record.ptr(field)
}

/** Field lists of 1.16.2, the version the old designs come from. It never changes, so they are fixed here. */
object LegacySpecs {
    private fun fields(vararg pairs: Pair<String, String>) = pairs.map { (name, kind) -> Field(name, Kind.Simple(kind)) }

    val unitData = fields(
        "_id" to "str", "cardID" to "str", "unitName" to "str", "unitName_LOC" to "str",
        "unitDescription" to "str", "unitDescription_LOC" to "str",
        "_unitIcon" to "ptr", "_newUnitIcon" to "ptr", "_questIcon" to "ptr", "_newQuestIcon" to "ptr",
        "_wholeBodyWhiteOutline" to "ptr", "_newWholeBodyWhiteOutline" to "ptr",
        "isUnlockedInLoginStreak" to "bool", "arenaFromWhereBotCanSelectUnit" to "int", "isSoftPremium" to "bool",
        "health" to "float", "manaCost" to "int", "coverage" to "int", "unitCategory" to "int", "isUtilityUnit" to "bool",
        "_unitPrefab" to "ptr", "_newUnitPrefab" to "ptr", "projectileData" to "ptr",
    )

    // TrainerVisualData and EngineerVisualData: a name, the old icon, the redesigned icon.
    const val TRAINER_VISUAL_FIELDS = 3
    const val ENGINEER_VISUAL_FIELDS = 3
}

/** MonoScript path id -> class name, from a build's data.unity3d. */
fun monoScripts(data: AssetBundle): Map<Long, String> = LinkedHashMap<Long, String>().apply {
    for (o in data.objects) if (o.classId == MONO_SCRIPT) put(o.pathId, o.read()["m_ClassName"].toString())
}

/** One loaded datapack plus the lookups the transfer needs. */
class Side(val bundle: AssetBundle, scripts: Map<Long, String>, unitSpec: List<Field>) {
    val obj = LinkedHashMap<Key, UnityObject>()
    val tf = LinkedHashMap<Key, Map<String, Any?>>()
    val go = LinkedHashMap<Key, Map<String, Any?>>()
    val mono = LinkedHashMap<Key, String?>()
    private val units = ArrayList<UnitRecord>()
    val go2tf: Map<Key, Key>
    val byCard: Map<String, UnitRecord>

    init {
        for (o in bundle.objects) {
            val k = Key(o.file, o.pathId)
            obj[k] = o
            try {
                when (o.classId) {
                    TRANSFORM -> tf[k] = o.read()
                    GAME_OBJECT -> go[k] = o.read()
                    MONO_BEHAVIOUR -> {
                        val raw = o.rawData()
                        if (raw.size >= 28) {
                            val header = mbHeader(raw)
                            val cls = scripts[header.script.pathId]
                            mono[k] = cls
                            if (cls == "UnitData") units += UnitRecord(mbParse(raw, unitSpec, header.end), k)
                        }
                    }
                }
            } catch (_: Exception) {
                // Objects that do not parse are left out.
            }
        }
        go2tf = LinkedHashMap<Key, Key>().apply {
            for ((k, t) in tf) put(Key(k.file, t.map("m_GameObject").pathId), k)
        }
        byCard = LinkedHashMap<String, UnitRecord>().apply {
            for (u in units) if (u.record.values.containsKey("_unitPrefab")) put(u.cardId, u)
        }
    }

    /** The prefab GameObject of a UnitData, in the UnitData's own file. */
    fun unitPrefabKey(u: UnitRecord) = Key(u.key.file, u.ptr("_unitPrefab")!!.pathId)

    fun name(key: Key): String = go[key]?.get("m_Name")?.toString() ?: ""

    /** (key, class name) of each component of a GameObject. */
    fun comps(gkey: Key): List<Pair<Key, String>> {
        val g = go[gkey] ?: return emptyList()
        return g.list("m_Component").mapNotNull { c ->
            val pathId = ((c as? Map<*, *>)?.get("component") as? Map<*, *>)?.get("m_PathID") as? Long ?: return@mapNotNull null
            val k = Key(gkey.file, pathId)
            obj[k]?.let { k to it.typeName }
        }
    }

    fun gameObjectOf(tkey: Key) = Key(tkey.file, tf.getValue(tkey).map("m_GameObject").pathId)

    fun children(tkey: Key): List<Key> =
        tf[tkey]?.list("m_Children")?.map { Key(tkey.file, (it as Map<*, *>)["m_PathID"] as Long) } ?: emptyList()

    /** Transform keys under [tkey], pruning deactivated branches unless [skipInactive] is false. */
    fun subtree(tkey: Key?, skipInactive: Boolean = true, depth: Int = 0, out: MutableList<Key> = ArrayList()): List<Key> {
        if (depth > 20 || tkey == null || tkey !in tf) return out
        val g = go[gameObjectOf(tkey)]
        if (skipInactive && g != null && g["m_IsActive"] == false) return out
        out += tkey
        for (child in children(tkey)) subtree(child, skipInactive, depth + 1, out)
        return out
    }

    /** Transform key of the node carrying LegacyUnitVisual. */
    fun legacyVisualRoot(prefab: Key): Key? {
        val root = go2tf[prefab] ?: return null
        for (tkey in subtree(root, skipInactive = false)) {
            for ((cp, type) in comps(gameObjectOf(tkey))) {
                if (type == "MonoBehaviour" && mono[cp] == "LegacyUnitVisual") return tkey
            }
        }
        return null
    }

    /** The file that [ptr], held by an object in [holder], points into. */
    fun resolve(holder: SerializedFile, ptr: Ptr?): Key? {
        if (ptr == null || ptr.pathId == 0L) return null
        if (ptr.fileId == 0) return Key(holder, ptr.pathId)
        val external = holder.externals.getOrNull(ptr.fileId - 1) ?: return null
        val want = external.path.substringAfterLast('/')
        val file = bundle.files.firstOrNull { it.objects.isNotEmpty() && it.name.substringAfterLast('/') == want } ?: return null
        return Key(file, ptr.pathId)
    }
}

/** A name read from the data without surrounding whitespace; a missing name is empty. */
fun trimmedName(value: Any?): Any = when (value) {
    null -> ""
    is RawString -> {
        val b = value.bytes
        var start = 0
        var end = b.size
        fun space(i: Int) = b[i].toInt().let { it == 0x20 || it in 0x09..0x0D || it in 0x1C..0x1F }
        while (start < end && space(start)) start++
        while (end > start && space(end - 1)) end--
        RawString(b.copyOfRange(start, end))
    }
    else -> value.toString().trim { it.isWhitespace() || it == '\u0085' }
}
