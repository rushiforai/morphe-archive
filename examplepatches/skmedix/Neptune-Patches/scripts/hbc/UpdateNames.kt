// Updates patches/src/main/resources/venus/discord.tiny for a new Discord build: every class and member the mapping names
// in the old APK is found again in the new one, so nobody re-identifies R8-renamed code by hand.
//   kotlinc -cp work/tools/morphe.jar scripts/hbc/UpdateNames.kt -d work/updatenames.jar
//   java -Xmx6g -cp work/updatenames.jar:work/tools/morphe.jar UpdateNamesKt <old.apk> <new.apk> <discord.tiny> <versionCode> <release> > new.tiny
// The report goes to stderr. Exits 1 when any class or member is missing or ambiguous; those lines keep the old target
// and are marked "# CHECK" so the result never looks finished when it isn't. A descriptor that names a renamed class the
// mapping doesn't list (an R8 name like Lio/sentry/c4;) is rewritten to the new build's name and reported, because the
// patches that use it must change too.
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.io.File
import kotlin.system.exitProcess

private val CLASS = Regex("L[^;]+;")

class Apk(path: String) {
    val classes = HashMap<String, ClassDef>()
    init {
        val container = DexFileFactory.loadDexContainer(File(path), Opcodes.getDefault())
        for (entry in container.dexEntryNames) for (c in container.getEntry(entry)!!.dexFile.classes) classes[c.type] = c
    }
    /** Methods that read or write each field, keyed "owner->name:type", and that call each method, keyed "owner->name(params)ret". */
    val fieldUsers = HashMap<String, MutableList<Method>>()
    val callers = HashMap<String, MutableList<Method>>()
    /** Direct subclasses and implementations of each class. */
    val children = HashMap<String, MutableList<ClassDef>>()
    init {
        for (c in classes.values) {
            for (parent in listOfNotNull(c.superclass) + c.interfaces) children.getOrPut(parent) { ArrayList() }.add(c)
            for (m in c.methods) for (i in m.implementation?.instructions ?: emptyList()) {
                when (val r = (i as? ReferenceInstruction)?.reference) {
                    is FieldReference -> fieldUsers.getOrPut("${r.definingClass}->${r.name}:${r.type}") { ArrayList() }.add(m)
                    is MethodReference -> callers.getOrPut(key(r.definingClass, r.name, r.parameterTypes.map { it.toString() }, r.returnType)) { ArrayList() }.add(m)
                }
            }
        }
    }
    companion object {
        fun key(owner: String, name: String, params: List<String>, ret: String) = "$owner->$name(${params.joinToString("")})$ret"
        fun key(m: Method) = key(m.definingClass, m.name, m.parameterTypes.map { it.toString() }, m.returnType)
    }
}

/**
 * Everything around a method that names can't change: its own body, the bodies of the methods that override it (an
 * interface method has none of its own) and the methods that call it. Getters and interface methods that look alike on
 * their own differ here.
 */
fun context(apk: Apk, m: Method, n: Normalizer): Pair<Set<String>, Set<String>> {
    val own = HashSet(methodTokens(m, n))
    for (child in apk.children[m.definingClass] ?: emptyList()) for (o in child.methods)
        if (o.name == m.name && o.parameterTypes.map { it.toString() } == m.parameterTypes.map { it.toString() }) methodTokens(o, n).mapTo(own) { "i:$it" }
    val around = HashSet<String>()
    for (c in apk.callers[Apk.key(m)] ?: emptyList()) {
        around.add("c:" + n.type(c.definingClass) + "|" + n.method(c))
        methodTokens(c, n).filterTo(around) { it.startsWith("s:") || it.startsWith("r:") }
    }
    return own to around
}

fun similarity(a: Pair<Set<String>, Set<String>>, b: Pair<Set<String>, Set<String>>): Double =
    if (a.second.isEmpty() && b.second.isEmpty()) jaccard(a.first, b.first) else 0.6 * jaccard(a.first, b.first) + 0.4 * jaccard(a.second, b.second)

/** An R8 name: a short lowercase simple name (c, x1, j0) or a package like y8/ or a10/. */
fun renamed(type: String): Boolean {
    val name = type.trimStart('[').removePrefix("L").removeSuffix(";")
    if (name.length == type.trimStart('[').length) return false
    val parts = name.split('/')
    val simple = parts.last().substringBefore('$')
    return (simple.length <= 3 && simple.first().isLowerCase() && simple.all { it.isLetterOrDigit() }) ||
        parts.dropLast(1).any { p -> p.length <= 3 && p.any(Char::isDigit) }
}

/**
 * Normalizes types on both sides the same way: a matched class becomes its new-build name, any other renamed class "?",
 * and everything else (java, android, unrenamed Discord classes) stays itself.
 */
class Normalizer(val oldToNew: Map<String, String>, val side: Side) {
    enum class Side { OLD, NEW }
    private val newNames = oldToNew.values.toHashSet()
    fun type(t: String): String {
        val dims = t.takeWhile { it == '[' }
        val base = t.substring(dims.length)
        if (!base.startsWith("L")) return t
        val known = if (side == Side.OLD) oldToNew[base] else base.takeIf { it in newNames }
        return dims + (known ?: if (renamed(base)) "?" else base)
    }
    fun method(m: Method) = "${m.accessFlags and 0x0008}|(${m.parameterTypes.joinToString("") { type(it.toString()) }})${type(m.returnType)}"
    fun field(f: Field) = "${f.accessFlags and 0x0018}|${type(f.type)}"
    fun ref(r: Any): String? = when (r) {
        is MethodReference -> if (renamed(r.definingClass)) null
            else "${r.definingClass}->${r.name}(${r.parameterTypes.joinToString("") { type(it.toString()) }})${type(r.returnType)}"
        is FieldReference -> if (renamed(r.definingClass)) null else "${r.definingClass}->${r.name}:${type(r.type)}"
        else -> null
    }
}

/** What a method looks like regardless of names: its strings, the stable APIs it calls and its opcode mix. */
fun methodTokens(m: Method, n: Normalizer): Set<String> {
    val out = HashSet<String>()
    for (i in m.implementation?.instructions ?: emptyList()) {
        out.add("op:" + i.opcode.name)
        val r = (i as? ReferenceInstruction)?.reference ?: continue
        when (r) {
            is StringReference -> out.add("s:" + r.string)
            else -> {
                n.ref(r)?.let { out.add("r:$it") }
                if (r is MethodReference) out.add("m:" + n.type(r.definingClass) + "->" + r.parameterTypes.size)
                if (r is FieldReference) out.add("f:" + n.type(r.definingClass) + ":" + n.type(r.type))
            }
        }
    }
    return out
}

fun classTokens(c: ClassDef, n: Normalizer): Set<String> {
    val out = HashSet<String>()
    out.add("super:" + n.type(c.superclass ?: "-"))
    for (i in c.interfaces) out.add("iface:" + n.type(i))
    for (m in c.methods) { out.add("ms:" + n.method(m)); methodTokens(m, n).filterTo(out) { !it.startsWith("op:") } }
    for (f in c.fields) out.add("fs:" + n.field(f))
    return out
}

fun <T> jaccard(a: Collection<T>, b: Collection<T>): Double {
    if (a.isEmpty() && b.isEmpty()) return 1.0
    val sa = a.toHashSet()
    val inter = b.count { it in sa }
    return inter.toDouble() / (sa.size + b.size - inter)
}

class Entry(val kind: String, val neptune: String, var descriptor: String, val oldName: String, var newName: String = oldName,
            var check: String? = null)
class ClassEntry(val neptune: String, val old: String, var new: String = old, var check: String? = null) {
    val members = ArrayList<Entry>()
}

fun main(args: Array<String>) {
    if (args.size != 5) { System.err.println("usage: UpdateNamesKt <old.apk> <new.apk> <discord.tiny> <versionCode> <release>"); exitProcess(2) }
    val old = Apk(args[0]); val new = Apk(args[1])
    val lines = File(args[2]).readLines()
    require(lines.first() == "tiny\t2\t0\tvenus\tdiscord") { "not a venus → discord Tiny v2 file" }
    val entries = ArrayList<ClassEntry>()
    for (line in lines.drop(1)) {
        if (line.isBlank() || line.startsWith("\t\t") || (line.startsWith("\t") && entries.isEmpty())) continue
        val f = line.trimStart('\t').split('\t')
        if (!line.startsWith("\t") && f[0] == "c") entries.add(ClassEntry("L${f[1]};", "L${f[2]};"))
        else if (f[0] == "m" || f[0] == "f") entries.last().members.add(Entry(f[0], f[2], f[1], f[3]))
    }
    val neptuneToOld = entries.associate { it.neptune to it.old }
    fun oldDescriptor(d: String) = CLASS.replace(d) { neptuneToOld[it.value] ?: it.value }

    // Classes, in rounds: each round's sure matches sharpen the next round's normalized shapes.
    val matched = HashMap<String, String>()
    for (e in entries) if (!renamed(e.old) && e.old in new.classes) matched[e.old] = e.old
    val missing = entries.filter { it.old !in old.classes }
    for (e in missing) e.check = "not in the old APK"
    repeat(4) { round ->
        val on = Normalizer(matched, Normalizer.Side.OLD); val nn = Normalizer(matched, Normalizer.Side.NEW)
        val taken = matched.values.toHashSet()
        val pending = entries.filter { it.old !in matched && it.old in old.classes }
        if (pending.isEmpty()) return@repeat
        val newTokens = new.classes.values.filter { it.type !in taken && renamed(it.type) }.associate { it.type to classTokens(it, nn) }
        val index = HashMap<String, MutableList<String>>()
        for ((t, toks) in newTokens) for (k in toks) index.getOrPut(k) { ArrayList() }.add(t)
        for (e in pending) {
            val oc = old.classes[e.old]!!
            val ot = classTokens(oc, on)
            // Rare tokens pick the candidates; common ones (super:Ljava/lang/Object;) would pull in every class.
            val candidates = ot.mapNotNull { index[it]?.takeIf { l -> l.size < 400 } }.flatten().toHashSet()
            // R8 often hands a class the same name again; that only breaks near-ties.
            if (e.old in newTokens) candidates.add(e.old)
            val scored = candidates.map { t ->
                val nc = new.classes[t]!!
                val counts = 1.0 - (kotlin.math.abs(oc.methods.count() - nc.methods.count()) + kotlin.math.abs(oc.fields.count() - nc.fields.count())).toDouble() /
                    (oc.methods.count() + nc.methods.count() + oc.fields.count() + nc.fields.count()).coerceAtLeast(1)
                t to (0.85 * jaccard(ot, newTokens[t]!!) + 0.15 * counts + if (t == e.old) 0.06 else 0.0)
            }.sortedByDescending { it.second }
            val best = scored.firstOrNull()
            val second = scored.getOrNull(1)?.second ?: 0.0
            // A class that changed a lot can still stand far ahead of every other candidate.
            val sure = best != null && (best.second >= 0.55 && best.second - second >= (if (round < 3) 0.12 else 0.05) ||
                round == 3 && best.second >= 0.4 && best.second - second >= 0.15)
            if (sure) { matched[e.old] = best.first; e.new = best.first; e.check = null }
            else e.check = "class: " + scored.take(3).joinToString { "%s %.2f".format(it.first, it.second) }.ifEmpty { "no candidates" }
        }
    }
    for (e in entries) if (e.old in matched) e.new = matched[e.old]!!

    // R8 merges static methods of unrelated classes into one bucket class (Surrogates.toAssetUrl landed in a class of
    // Sentry and React helpers), so a class made only of static methods is wherever its methods went.
    run {
        val on = Normalizer(matched, Normalizer.Side.OLD); val nn = Normalizer(matched, Normalizer.Side.NEW)
        val byString = HashMap<String, MutableList<Method>>()
        for (c in new.classes.values) for (m in c.methods) for (t in methodTokens(m, nn)) if (t.startsWith("s:") || t.startsWith("r:"))
            byString.getOrPut(t) { ArrayList() }.add(m)
        for (e in entries.filter { it.check != null && it.old in old.classes && it.members.isNotEmpty() && it.members.all { m -> m.kind == "m" } }) {
            val oc = old.classes[e.old]!!
            val homes = e.members.map { m ->
                val om = oc.methods.firstOrNull { it.name == m.oldName && "(${it.parameterTypes.joinToString("")})${it.returnType}" == oldDescriptor(m.descriptor) }
                if (om == null || om.accessFlags and 0x0008 == 0) return@map null
                val ot = context(old, om, on)
                val pool = ot.first.filter { (it.startsWith("s:") || it.startsWith("r:")) && (byString[it]?.size ?: 999) < 50 }
                    .flatMap { byString[it]!! }.toSet().filter { nn.method(it) == on.method(om) }
                val scored = pool.map { it to similarity(ot, context(new, it, nn)) }.sortedByDescending { it.second }
                scored.firstOrNull()?.takeIf { it.second >= 0.6 && (scored.size == 1 || it.second - scored[1].second >= 0.1) }?.first
            }
            val home = homes.firstOrNull()?.definingClass
            if (home != null && homes.all { it?.definingClass == home }) {
                e.new = home; e.check = null
                e.members.zip(homes).forEach { (m, nm) -> m.newName = nm!!.name }
            }
        }
    }

    // Members of each matched class.
    val on = Normalizer(matched, Normalizer.Side.OLD); val nn = Normalizer(matched, Normalizer.Side.NEW)
    val retyped = LinkedHashMap<String, String>()
    val byName = ArrayList<String>()
    for (e in entries) {
        val oc = old.classes[e.old] ?: continue
        val nc = new.classes[e.new]?.takeIf { e.check == null } ?: run { e.members.forEach { it.check = "class not matched" }; continue }
        for (m in e.members) {
            if (m.newName != m.oldName && e.new !in matched.values) continue
            val od = oldDescriptor(m.descriptor)
            if (m.kind == "m") {
                val om = oc.methods.firstOrNull { it.name == m.oldName && "(${it.parameterTypes.joinToString("")})${it.returnType}" == od }
                    ?: run { m.check = "method not in the old APK"; null } ?: continue
                val shape = on.method(om)
                val ot = context(old, om, on)
                var pool = nc.methods.filter { nn.method(it) == shape }
                // R8 reorders parameters between builds: the same types in another order is the same method.
                val reordered = pool.isEmpty()
                if (reordered) pool = nc.methods.filter { sameTypesReordered(on, om, nn, it) }
                val scored = pool.map { it to similarity(ot, context(new, it, nn)) }.sortedByDescending { it.second }
                val best = scored.firstOrNull()
                if (best == null) { m.check = "no method with shape $shape"; continue }
                var pick = best.first
                if (scored.size > 1 && best.second - scored[1].second < 0.08) {
                    // Members R8 merged into one class keep their slot names between builds; among look-alikes the
                    // unchanged name is the likely one, and the report says it was picked that way.
                    val tied = scored.takeWhile { best.second - it.second < 0.08 }.map { it.first }
                    pick = tied.firstOrNull { it.name == m.oldName } ?: run {
                        m.check = "methods: " + scored.take(3).joinToString { "%s %.2f".format(it.first.name, it.second) }; null
                    } ?: continue
                    byName.add("${e.neptune}->${m.neptune}: kept ${pick.name} among ${tied.joinToString { it.name }}")
                }
                m.newName = pick.name
                val nd = "(${pick.parameterTypes.joinToString("")})${pick.returnType}"
                retype(m, od, nd, !reordered, entries, retyped)
            } else {
                val of = oc.fields.firstOrNull { it.name == m.oldName && it.type == od } ?: run { m.check = "field not in the old APK"; null } ?: continue
                val shape = on.field(of)
                val users = { apk: Apk, owner: String, f: Field, n: Normalizer ->
                    (apk.fieldUsers["$owner->${f.name}:${f.type}"] ?: emptyList()).flatMap { u ->
                        val (own, around) = context(apk, u, n)
                        own + around.map { "a:$it" } + ("u:" + n.method(u))
                    }.toSet()
                }
                val ot = users(old, e.old, of, on)
                val scored = nc.fields.filter { nn.field(it) == shape }.map { it to jaccard(ot, users(new, e.new, it, nn)) }.sortedByDescending { it.second }
                val best = scored.firstOrNull()
                if (best == null) { m.check = "no field with shape $shape"; continue }
                var pick = best.first
                if (scored.size > 1 && best.second - scored[1].second < 0.08) {
                    // Members R8 merged into one class keep their slot names between builds; among look-alikes the
                    // unchanged name is the likely one, and the report says it was picked that way.
                    val tied = scored.takeWhile { best.second - it.second < 0.08 }.map { it.first }
                    pick = tied.firstOrNull { it.name == m.oldName } ?: run {
                        m.check = "fields: " + scored.take(3).joinToString { "%s %.2f".format(it.first.name, it.second) }; null
                    } ?: continue
                    byName.add("${e.neptune}->${m.neptune}: kept ${pick.name} among ${tied.joinToString { it.name }}")
                }
                m.newName = pick.name
                retype(m, od, pick.type, true, entries, retyped)
            }
        }
    }

    val out = StringBuilder("tiny\t2\t0\tvenus\tdiscord\n\tdiscord_version\t${args[3]}\n\tdiscord_release\t${args[4]}\n")
    var problems = 0
    fun bare(t: String) = t.removePrefix("L").removeSuffix(";")
    for (e in entries) {
        out.append("c\t${bare(e.neptune)}\t${bare(e.new)}").append(e.check?.let { problems++; "\t# CHECK $it" } ?: "").append('\n')
        for (m in e.members) out.append("\t${m.kind}\t${m.descriptor}\t${m.neptune}\t${m.newName}")
            .append(m.check?.let { problems++; "\t# CHECK $it" } ?: "").append('\n')
    }
    print(out)
    val moved = entries.count { it.check == null && it.new != it.old }
    System.err.println("classes: ${entries.size}, ${moved} renamed, ${entries.count { it.check != null }} to check")
    System.err.println("members: ${entries.sumOf { it.members.size }}, ${entries.sumOf { e -> e.members.count { it.check != null } }} to check")
    for (line in byName) System.err.println("near-tie, check it: $line")
    for ((from, to) in retyped) System.err.println("descriptor changed (update the patches that use it): $from -> $to")
    for (e in entries) {
        e.check?.let { System.err.println("CHECK ${e.neptune}: $it") }
        for (m in e.members) m.check?.let { System.err.println("CHECK ${e.neptune}->${m.neptune}${m.descriptor}: $it") }
    }
    exitProcess(if (problems == 0) 0 else 1)
}

/** "(params)ret" or a bare field type, split into its types. */
fun types(descriptor: String): List<String> {
    val out = ArrayList<String>()
    var i = 0
    while (i < descriptor.length) {
        val c = descriptor[i]
        if (c == '(' || c == ')') { i++; continue }
        val start = i
        while (descriptor[i] == '[') i++
        i = if (descriptor[i] == 'L') descriptor.indexOf(';', i) + 1 else i + 1
        out.add(descriptor.substring(start, i))
    }
    return out
}

fun sameTypesReordered(on: Normalizer, om: Method, nn: Normalizer, nm: Method): Boolean =
    (om.accessFlags and 0x0008) == (nm.accessFlags and 0x0008) && on.type(om.returnType) == nn.type(nm.returnType) &&
        om.parameterTypes.size > 1 && om.parameterTypes.map { on.type(it.toString()) }.sorted() == nm.parameterTypes.map { nn.type(it.toString()) }.sorted()

/**
 * The mapping descriptor of a member in the new build. A class the mapping lists keeps its mapping name, even when its own
 * match failed; any other renamed class is written with its new-build name, which the patches must then use too.
 */
fun retype(m: Entry, oldDescriptor: String, newDescriptor: String, aligned: Boolean, entries: List<ClassEntry>,
           retyped: MutableMap<String, String>) {
    val oldToNeptune = entries.associate { it.old to it.neptune }
    val newToNeptune = entries.filter { it.check == null }.associate { it.new to it.neptune }
    val ot = types(oldDescriptor); val nt = types(newDescriptor)
    fun neptuneOf(i: Int): String {
        val base = nt[i].trimStart('[')
        val dims = nt[i].substring(0, nt[i].length - base.length)
        val fromOld = if (aligned) oldToNeptune[ot[i].trimStart('[')] else null
        return dims + (fromOld ?: newToNeptune[base] ?: base)
    }
    val neptune = if (newDescriptor.startsWith("(")) {
        "(" + (0 until nt.size - 1).joinToString("") { neptuneOf(it) } + ")" + neptuneOf(nt.size - 1)
    } else neptuneOf(0)
    if (neptune != m.descriptor) {
        val moved = aligned && ot.indices.any { renamed(ot[it]) && ot[it].trimStart('[') !in oldToNeptune && ot[it] != nt[it] }
        retyped["${m.neptune}${m.descriptor}"] = neptune + when {
            !aligned -> " (parameters reordered)"
            moved -> " (an unlisted R8 class moved)"
            else -> ""
        }
        m.descriptor = neptune
    }
}
