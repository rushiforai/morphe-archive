package app.castlebusters.generator.oldskins

import app.castlebusters.generator.unity.MONO_BEHAVIOUR
import app.castlebusters.generator.unity.SerializedFile
import app.castlebusters.generator.unity.UnityObject
import app.castlebusters.generator.unity.map
import app.castlebusters.generator.unity.pathId
import app.castlebusters.generator.unity.pptr

/*
 * The engineers (builders) and trainers. The engineers' menu prefabs kept the hierarchy, part
 * names and scripts of 1.16.2; only their sprites changed. So their legacy sprites are copied in
 * and each SpriteRenderer is pointed at the legacy part of the same name. The card icons of
 * engineers and trainers are lists inside their controllers, patched in place.
 */

// Props drawn on their own sheet rather than the character's: new sprite -> (legacy texture, legacy sprite).
private val PROP_ALIASES = mapOf("Hammer_New" to ("hammer(1)" to "hammer(1)"))

/** Points the engineers' SpriteRenderers at their 1.16.2 sprites. */
fun portEngineerSprites(src: Side, legacy: SpriteIndex, dst: Side) {
    val copier = SpriteCopier(dst)
    var total = 0
    for (n in 1..4) {
        val rootName = "Engineer_${n}_New_Base"
        val sheet = "Engineer_$n"
        val parts = legacy.byTexture[sheet]
        if (parts.isNullOrEmpty()) {
            println(fmt("%-22s no legacy sheet '%s'", rootName, sheet))
            continue
        }
        val prefab = dst.go.entries.firstOrNull { it.value["m_Name"] == rootName }?.key
        if (prefab == null) {
            println(fmt("%-22s prefab not found", rootName))
            continue
        }
        val sf = dst.obj.getValue(prefab).file
        var swapped = 0
        val skipped = sortedSetOf<String>()
        for (t in dst.subtree(dst.go2tf[prefab], skipInactive = false)) {
            for ((k, type) in dst.comps(dst.gameObjectOf(t))) {
                if (type != "SpriteRenderer") continue
                val renderer = dst.obj.getValue(k)
                val tree = renderer.read()
                val sprite = tree.map("m_Sprite").pathId
                if (sprite == 0L) continue
                val current = dst.obj[Key(k.file, sprite)] ?: continue
                // 1.16.2 has a part named "Left_Arm " with a trailing space, so names are compared trimmed.
                val name = trimmedName(current.read()["m_Name"])
                val part = parts[name] ?: PROP_ALIASES[name]?.let { (sheetName, partName) -> legacy.byTexture[sheetName]?.get(partName) }
                if (part == null) {
                    skipped += name.toString()
                    continue
                }
                tree["m_Sprite"] = pptr(0, copier.copySprite(src, sf, part, legacy.textureOf.getValue(part)))
                renderer.save(tree)
                swapped++
            }
        }
        total += swapped
        val missing = if (skipped.isEmpty()) "" else "  (no legacy part: ${skipped.joinToString(", ")})"
        println(fmt("%-22s <- %-12s  %d sprites swapped%s", rootName, sheet, swapped, missing))
    }
    println(fmt("%d sprites repointed, %d objects added, %.1f MB textures", total, copier.added, copier.textureBytes / 1e6))
}

/** A controller's list of visual data: per entry a name, an icon, then more sprite pointers. */
private class IconList(val key: Key, val obj: UnityObject, val entries: List<Pair<String, Ptr>>, val offsets: List<Int>, val exact: Boolean)

/**
 * Parses the first [script] record: [arrays] PPtr arrays, the list of (name, unlocked, level,
 * unlock arena) data, then the visual data list whose entries hold [fields] fields, and
 * [trailingFloat] when the record ends with one.
 */
private fun iconList(side: Side, script: String, arrays: Int, fields: Int, trailingFloat: Boolean): IconList? {
    for ((k, o) in side.obj) {
        if (o.classId != MONO_BEHAVIOUR || side.mono[k] != script) continue
        val raw = o.currentData()
        val r = MbReader(raw, mbHeader(raw).end)
        repeat(arrays) { r.array(r::ptr) }
        r.array {
            r.string()
            r.boolean()
            r.i32()
            r.i32()
        }
        val entries = ArrayList<Pair<String, Ptr>>()
        val offsets = ArrayList<Int>()
        repeat(r.i32()) {
            val name = r.string()
            offsets += r.p
            entries += name to r.ptr()
            repeat(fields - 2) { r.ptr() }
        }
        r.align()
        if (trailingFloat) r.f32()
        return IconList(k, o, entries, offsets, r.p == raw.size)
    }
    return null
}

/** Points each target entry's icon at a copy of the legacy icon of the same name. */
private fun portIcons(src: Side, legacy: SpriteIndex, dst: Side, from: IconList, to: IconList, sf: SerializedFile, fileId: Int): Int {
    val legacyIcons = from.entries.toMap()
    val copier = SpriteCopier(dst)
    val raw = to.obj.currentData().copyOf()
    var done = 0
    for ((entry, at) in to.entries.zip(to.offsets)) {
        val sprite = legacyIcons[entry.first]?.let { src.resolve(from.key.file, it) }
        if (sprite == null || sprite !in legacy.textureOf) {
            println(fmt("   %-12s no legacy icon to port", entry.first))
            continue
        }
        val id = copier.copySprite(src, sf, sprite, legacy.textureOf.getValue(sprite))
        raw.putPtr(at, fileId, id)
        done++
        println(fmt("   %-12s icon -> (%d, %d)", entry.first, fileId, id))
    }
    to.obj.data = raw
    return done
}

/** Gives the trainers their 1.16.2 icons. [fields]: fields of the target's TrainerVisualData. */
fun portTrainerIcons(src: Side, legacy: SpriteIndex, dst: Side, fields: Int) {
    val from = iconList(src, "TrainersController", 1, LegacySpecs.TRAINER_VISUAL_FIELDS, false)
        ?: error("1.16.2 TrainersController not found")
    val to = iconList(dst, "TrainersController", 1, fields, false)
    check(to != null && to.exact) { "The target's TrainersController did not parse byte-exact" }
    // The icons are in a sibling serialized file the controller refers to by file id: copies go
    // into that file and keep that id.
    val probe = spriteIndex(dst).byTexture["Trainer_1"]?.values?.firstOrNull()
        ?: error("Cannot locate the trainer sprite file in the target")
    val fileId = to.entries[0].second.fileId.takeIf { it != 0 } ?: 2
    val done = portIcons(src, legacy, dst, from, to, probe.file, fileId)
    println("patched $done trainer icons; record still byte-exact: ${iconList(dst, "TrainersController", 1, fields, false)?.exact}")
}

/** Gives the engineers their 1.16.2 card icons. [fields]: fields of the target's EngineerVisualData. */
fun portEngineerIcons(src: Side, legacy: SpriteIndex, dst: Side, fields: Int) {
    // 1.16.2 has _newEngineerPrefabs after _engineerPrefabs.
    val from = iconList(src, "EngineersController", 2, LegacySpecs.ENGINEER_VISUAL_FIELDS, true)
        ?: error("1.16.2 EngineersController not found")
    val to = iconList(dst, "EngineersController", 1, fields, true)
    check(to != null && to.exact) { "The target's EngineersController did not parse byte-exact" }
    // The icons are beside the other UI sprites, in the file the current icons point into.
    val probe = dst.resolve(to.key.file, to.entries[0].second) ?: error("Cannot resolve an existing engineer icon in the target")
    val done = portIcons(src, legacy, dst, from, to, probe.file, to.entries[0].second.fileId)
    println("patched $done engineer icons; record still byte-exact: ${iconList(dst, "EngineersController", 1, fields, true)?.exact}")
}
