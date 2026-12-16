package app.castlebusters.generator.oldskins

import java.io.File

/*
 * Derives MonoBehaviour field lists from a C# dump made by Il2CppInspectorRedux (il2cpp.cs).
 *
 * Hand-written field lists go stale silently when a game update inserts a field, and then
 * read plausible garbage. Deriving them from each version's own dump turns a layout change
 * into an error instead. What is modelled is Unity's serializer:
 *  - base class fields are written before derived fields
 *  - a field is serialized if it is public, or private/protected with [SerializeField],
 *    never if [NonSerialized], const or static
 *  - UnityEngine.Object references become PPtrs; other serializable classes and structs
 *    are written inline
 * Anything that cannot be mapped throws.
 */

private val PRIMITIVE_KINDS = mapOf(
    "string" to "str", "int" to "int", "uint" to "uint", "float" to "float",
    "bool" to "bool", "Vector2" to "vec2", "UnityEngine.Vector2" to "vec2",
    "Vector3" to "vec3", "UnityEngine.Vector3" to "vec3",
    "AnimationCurve" to "curve", "UnityEngine.AnimationCurve" to "curve",
    // A struct over one private int; Unity writes it as that int.
    "LayerMask" to "int",
    // The anti-cheat Obscured* types store their state in these.
    "char" to "char", "byte" to "u8",
)

// Unity writes these as PPtr whatever they derive from.
private val OBJECT_ROOTS = setOf(
    "UnityEngine.Object", "Object", "MonoBehaviour", "ScriptableObject",
    "Component", "Behaviour", "GameObject", "Texture", "Renderer",
)

private val ARRAY_KINDS = mapOf("ptr" to "ptr[]", "float" to "float[]", "int" to "int[]", "u8" to "u8[]", "char" to "char[]")

private val TYPE_LINE = Regex(
    "(?U)^(?<indent>\\s*)(?:public|private|protected|internal)\\s+" +
        "(?:sealed\\s+|abstract\\s+|static\\s+|readonly\\s+)*" +
        "(?<kind>class|struct|enum|interface)\\s+(?<name>\\w+)(?:<[^>]*>)?" +
        "(?:\\s*:\\s*(?<base>[\\w.<>, ]+?))?\\s*//\\s*TypeDefIndex",
)
private val FIELD_LINE = Regex(
    "(?U)^\\s*(?<vis>public|private|protected|internal)\\s+" +
        "(?<mods>(?:static\\s+|readonly\\s+|const\\s+|volatile\\s+)*)" +
        "(?<type>[\\w.<>\\[\\], ]+?)\\s+(?<name>\\w+)\\s*;\\s*//\\s*(?<off>0x[0-9A-Fa-f]+)\\s*$",
)
private val LIST_TYPE = Regex("^(?:List|IList)<(.+)>$")
private val ARRAY_TYPE = Regex("^(.+)\\[\\]$")
private val BACKING_FIELD = Regex("(?U)^_(\\w+)_k__BackingField$")

/** `_ManaCost_k__BackingField` -> `manaCost`: auto-properties serialize under the compiler's name. */
fun friendly(name: String): String =
    BACKING_FIELD.find(name)?.groupValues?.get(1)?.let { it[0].lowercaseChar() + it.substring(1) } ?: name

/** Types and their fields, indexed out of one il2cpp.cs. */
class Il2CppDump(file: File) {
    private class DumpField(val type: String, val name: String, val vis: String, val mods: String, val attrs: List<String>)
    private class DumpType(val kind: String, val base: String) {
        val fields = ArrayList<DumpField>()
    }

    private val types = HashMap<String, DumpType>()

    init {
        // Types nest, so members are attributed by indentation: a member belongs to the
        // innermost open type indented less than the member itself.
        val stack = ArrayList<Pair<Int, DumpType>>()
        var attrs = ArrayList<String>()
        file.bufferedReader(Charsets.UTF_8).useLines { lines ->
            for (line in lines) {
                val type = TYPE_LINE.find(line)
                if (type != null) {
                    val indent = columns(type.groups["indent"]!!.value)
                    while (stack.isNotEmpty() && stack.last().first >= indent) stack.removeAt(stack.size - 1)
                    val base = (type.groups["base"]?.value ?: "").split(',')[0].trim()
                    // Later declarations of a name are nested or unrelated types; the first one is kept.
                    val cur = types.getOrPut(type.groups["name"]!!.value) { DumpType(type.groups["kind"]!!.value, base) }
                    stack += indent to cur
                    attrs = ArrayList()
                    continue
                }
                val s = line.trim()
                if (s.startsWith("[")) {
                    attrs += s
                    continue
                }
                // A type's own braces sit at its indent and would pop it.
                if (s.isNotEmpty() && s != "{" && s != "}" && !s.startsWith("//")) {
                    val indent = columns(line.substring(0, line.length - line.trimStart().length))
                    while (stack.isNotEmpty() && stack.last().first >= indent) stack.removeAt(stack.size - 1)
                }
                val cur = stack.lastOrNull()?.second
                if (cur == null) {
                    attrs = ArrayList()
                    continue
                }
                FIELD_LINE.find(line)?.let { f ->
                    cur.fields += DumpField(
                        f.groups["type"]!!.value.trim(), f.groups["name"]!!.value,
                        f.groups["vis"]!!.value, f.groups["mods"]!!.value.trim(), attrs,
                    )
                }
                attrs = ArrayList()
            }
        }
    }

    /** Width of leading whitespace with tabs expanded to 4 columns. */
    private fun columns(lead: String): Int {
        var col = 0
        for (c in lead) col = if (c == '\t') (col / 4 + 1) * 4 else col + 1
        return col
    }

    private fun isObjectRef(typeName: String): Boolean {
        var t = typeName.substringAfterLast('.')
        if (typeName in OBJECT_ROOTS || t in OBJECT_ROOTS) return true
        val seen = HashSet<String>()
        while (t.isNotEmpty() && seen.add(t)) {
            val info = types[t] ?: return false
            if (info.base.isEmpty()) return false
            val short = info.base.substringBefore('<').substringAfterLast('.')
            if (short in OBJECT_ROOTS || info.base in OBJECT_ROOTS) return true
            t = short
        }
        return false
    }

    /** Base first, in declaration order, only what Unity writes. */
    private fun serializedFields(cls: String): List<DumpField> {
        val info = types[cls] ?: throw NoSuchElementException("Type $cls is not in the dump")
        val out = ArrayList<DumpField>()
        val base = info.base.substringBefore('<').substringAfterLast('.')
        if (base.isNotEmpty() && base in types && base !in OBJECT_ROOTS) out += serializedFields(base)
        for (f in info.fields) {
            if ("static" in f.mods || "const" in f.mods) continue
            if (f.attrs.any { it.startsWith("[NonSerialized") }) continue
            if (f.vis == "public" || f.attrs.any { it.startsWith("[SerializeField") }) out += f
        }
        return out
    }

    /** One entry per stored value: more than one when a struct is written inline. */
    private fun kindOf(fieldType: String, path: List<String> = emptyList()): List<Pair<String, Kind>> {
        val t = fieldType.trim()
        PRIMITIVE_KINDS[t]?.let { return listOf("" to Kind.Simple(it)) }
        val short = t.substringAfterLast('.')
        PRIMITIVE_KINDS[short]?.let { return listOf("" to Kind.Simple(it)) }
        val element = (LIST_TYPE.matchEntire(t) ?: ARRAY_TYPE.matchEntire(t))?.groupValues?.get(1)
        if (element != null) {
            val inner = kindOf(element, path)
            val single = (inner.singleOrNull()?.second as? Kind.Simple)?.name
            single?.let(ARRAY_KINDS::get)?.let { return listOf("" to Kind.Simple(it)) }
            // A list of inlined structs.
            return listOf("" to Kind.Structs(inner.map { (n, k) -> Field(n.trimStart('_'), k) }))
        }
        val info = types[short]
        if (info?.kind == "enum") return listOf("" to Kind.Simple("int"))
        if (isObjectRef(t)) return listOf("" to Kind.Simple("ptr"))
        if (info != null && (info.kind == "class" || info.kind == "struct")) {
            if (short in path) throw IllegalStateException("Recursive serializable type $short")
            val out = serializedFields(short).flatMap { f ->
                kindOf(f.type, path + short).map { (suffix, kind) -> "_${f.name}$suffix" to kind }
            }
            if (out.isEmpty()) throw IllegalStateException("Serializable type $short has no readable fields")
            return out
        }
        throw IllegalStateException("Cannot map field type $fieldType")
    }

    /** The field list of [cls], ending just after [stopAfter] if given. */
    fun spec(cls: String, stopAfter: String? = null): List<Field> {
        val out = ArrayList<Field>()
        for (f in serializedFields(cls)) {
            for ((suffix, kind) in kindOf(f.type)) out += Field(friendly(f.name) + suffix, kind)
            if (stopAfter != null && (f.name == stopAfter || f.name == friendly(stopAfter))) break
        }
        return out
    }
}
