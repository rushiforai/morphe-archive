package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Logger

// "(+N min)" after the travel time in the navigation box on the main screen when traffic makes the rest of the route
// slower than usual (N >= 1), and a trip progress bar; the instrument cluster's map stays as it is. From PR #35 (a BYD
// Seal owner), 26.11.300005.E: navigation box = the status panel's time (wyf.h), the cluster's own copy runs under
// EmbeddedClusterActivity (skipped by its Context).
//
// - Delay: Google's remaining time with traffic (the route's live table) minus Google's normal remaining time (the
//   route's step table; the steps' durations add up to the route's normal time), at the shown navigation state's
//   metersFromStart. The guidance (wln: current state + all states) reports itself at the end of every constructor;
//   its current state is the one the box shows, so the alternative route's state never leaks in. Field names come
//   from Maps' code: the state's toString labels "metersFromStart"/"route", the route's (D)Duration remaining-time
//   method (live table read first).
// - Navigation box: the method that joins the instrument cluster's "time · distance · eta" text (TextUtils.concat
//   with the nav_time_distance_separator string) stores that text, then the time alone; the time store gets the delay
//   (the holder is passed first, so the cluster copy can be skipped).
// - Trip bar: colored from the slow stretches in the route's live traffic message and the waits the extension finds in
//   the route's times (RouteTraffic): the points of both tables, a list in the table class of {distanceFromStartMeters,
//   etaNanos} (the labels of the point's toString), which the table's own (D)J remaining-time method reads. It hides when Maps' speed limit source leaves the route (the write Speed limits
//   counts too; both patches work alone and in either order).
//   The extension draws it in the gap of Maps' trip card or at the edge of the map; nothing is injected for its place.
// - Route line: the same colors. The method that draws the routes copies the message's slow stretches into a list
//   (nds.c); the list passes through the extension first, which adds the waits as stretches of Maps' own class.
// - Notices on the route (cameras, traffic lights, stop signs): the kinds are counted, and Maps' own filter for them
//   reports its answer; nothing changes.
// - Baseline (PR #37): Google's normal time by default; with "lowest" chosen in the Settings row, the route's lowest
//   time, scaled to the normal time still remaining. Nothing is injected for it: only Maps' names are read, from the
//   route builder (the "Single vertex polyline in route builder." string: the trip's summary for one leg, the first
//   leg's for more), and the extension reads the guided route's own summaries (mqf.ae), so routes with stops work too.
// Required: one navigation state, route remaining-time method, table of points, guidance class, route builder, traffic message, route
// line, notice filter, guidance flag and navigation box time store; else the patch fails.

private const val TRAFFIC_DELAY = "Lapp/morphe/extension/mapsautomotive/patches/TrafficDelay;"
private const val REMAINING_TEXT = "combinedSecondsRemaining"
private const val METERS_FROM_START_TEXT = "metersFromStart"
private const val ROUTE_LABEL = "route"
private const val POINT_METERS_LABEL = "distanceFromStartMeters"
private const val POINT_TIME_LABEL = "etaNanos"
private const val SEPARATOR = "nav_time_distance_separator"
private const val SINGLE_VERTEX = "Single vertex polyline in route builder."
private val delayLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.TrafficDelayPatch")

@Suppress("unused")
val trafficDelayPatch = bytecodePatch(
    name = "Traffic delay and trip bar",
    description = "While navigating, shows \"(+N min)\" after the travel time when traffic adds to it, and a trip progress bar in " +
        "the trip box or beside the map. Slow stretches and long waits are orange or red on the bar and on the route " +
        "line. Off by default: turn each part on in the Traffic delay and trip bar row in Settings. Tested on a Dolphin and a Seal.",
    default = true,
) {
    compatibleWith(compatibility)
    dependsOn(automotiveMicroGPatch)

    execute {
        requireExtensionMethod(TRAFFIC_DELAY, "onGuidance", listOf("Ljava/lang/Object;"), "V")
        requireExtensionMethod(TRAFFIC_DELAY, "guidance", listOf("Z"), "V")
        requireExtensionMethod(TRAFFIC_DELAY, "lineStretches", listOf("Ljava/lang/Object;", "Ljava/util/Collection;"), "Ljava/util/Collection;")
        requireExtensionMethod(TRAFFIC_DELAY, "noticeCheck", listOf("Ljava/lang/Object;"), "V")
        requireExtensionMethod(TRAFFIC_DELAY, "noticeChecked", listOf("Z"), "V")
        requireExtensionMethod(TRAFFIC_DELAY, "withNavDelaySpanned", listOf("Ljava/lang/CharSequence;"), "Ljava/lang/CharSequence;")
        requireExtensionMethod(TRAFFIC_DELAY, "navOwner", listOf("Ljava/lang/Object;"), "V")
        requireExtensionMethod(TRAFFIC_DELAY, "getSettingsTitle", listOf("Landroid/content/Context;"), "Ljava/lang/String;")
        requireExtensionMethod(TRAFFIC_DELAY, "getSettingsSummary", listOf("Landroid/content/Context;"), "Ljava/lang/String;")
        requireExtensionMethod(TRAFFIC_DELAY, "getSettingsAction", listOf("Landroid/content/Context;", "Landroid/view/View;"), "Ljava/lang/Runnable;")
        IncludedFeatures.settingsRows += TRAFFIC_DELAY
        IncludedFeatures.features += "traffic_delay"

        val route = hookNavigationState()
        setStringResult("routeSummaryNames", routeSummaryNames(route))
        val notices = noticeFilter(route)
        val slow = slowStretches(route)
        setStringResult("trafficNames", "${slow.names} ${notices.names} ${slow.makerNames}")
        hookRouteLine(slow)
        countHiddenNotices(notices.filter)
        hookGuidanceFlag(speedLimitSourceType(), "$TRAFFIC_DELAY->guidance(Z)V")
        hookNavigationBox()
    }
}

/**
 * Maps' names for TrafficDelay.tablePointNames: the table's field that its one (D)J method reads before it casts entries
 * of a list to the point class, then the point's meters and nanoseconds.
 */
private fun BytecodePatchContext.tablePointNames(tableType: String): String {
    val table = classDefByOrNull(tableType) ?: throw PatchException("No table class $tableType")
    val point = classWithString(POINT_TIME_LABEL, "table point")
    val readers = table.methods.filter { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) && m.parameterTypes.map { it.toString() } == listOf("D") && m.returnType == "J" &&
            m.implementation?.instructions?.any {
                it.opcode == Opcode.CHECK_CAST && ((it as ReferenceInstruction).reference as TypeReference).type == point.type
            } == true
    }
    val reader = readers.singleOrNull() ?: throw PatchException("Expected one point reader in $tableType, found ${readers.map { it.name }}")
    val lists = reader.implementation!!.instructions.filter { it.opcode == Opcode.IGET_OBJECT }
        .map { (it as ReferenceInstruction).reference as FieldReference }.filter { it.definingClass == tableType }.map { it.name }.distinct()
    val list = lists.singleOrNull() ?: throw PatchException("Expected one list of points in $tableType, found $lists")
    val names = "$list ${labelledField(point, POINT_METERS_LABEL, Opcode.IGET)} ${labelledField(point, POINT_TIME_LABEL, Opcode.IGET_WIDE)}"
    delayLogger.info("Traffic delay: points of $tableType are ${point.type}, names $names")
    return names
}

/** Hooks the guidance's constructors and returns Maps' route class. */
private fun BytecodePatchContext.hookNavigationState(): ClassDef {
    val navState = classWithString(REMAINING_TEXT, "navigation state")
    val meters = labelledField(navState, METERS_FROM_START_TEXT, Opcode.IGET_WIDE)
    val routeField = labelledField(navState, ROUTE_LABEL, Opcode.IGET_OBJECT)
    val routeType = navState.fields.single { it.name == routeField }.type
    val route = classDefByOrNull(routeType) ?: throw PatchException("No route class $routeType")

    // The route's remaining-time method: (D) -> Duration, reading two fields of one table type: the live
    // table first (used when present), then the step table.
    val tables = route.methods.mapNotNull { m ->
        if (m.parameterTypes.map { it.toString() } != listOf("D") || !m.returnType.endsWith("/Duration;")) return@mapNotNull null
        val reads = m.implementation?.instructions?.filter { it.opcode == Opcode.IGET_OBJECT }
            ?.map { (it as ReferenceInstruction).reference as FieldReference }
            ?.filter { it.definingClass == route.type }?.distinctBy { it.name } ?: return@mapNotNull null
        if (reads.size == 2 && reads[0].type == reads[1].type) reads.map { it.name } else null
    }.distinct()
    val (live, normal) = tables.singleOrNull() ?: throw PatchException("Expected one remaining-time method in ${route.type}, found $tables")
    setStringResult("liveTableField", live)
    setStringResult("normalTableField", normal)
    setStringResult("metersFromStartField", meters)
    setStringResult("tablePointNames", tablePointNames(route.fields.first { it.name == live }.type))

    // The guidance: the one class with a no-argument method returning a navigation state and one returning
    // an array of them (the current state and all states). Every constructor reports it at its end.
    val guidance = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        val single = classDef.methods.any { it.parameterTypes.isEmpty() && it.returnType == navState.type }
        val array = classDef.methods.any { it.parameterTypes.isEmpty() && it.returnType == "[" + navState.type }
        if (single && array) guidance += classDef
    }
    val holder = guidance.singleOrNull() ?: throw PatchException("Expected one guidance class, found ${guidance.joinToString { it.type }}")
    val constructors = holder.methods.filter { it.name == "<init>" }
    if (constructors.isEmpty()) throw PatchException("No constructor in ${holder.type}")
    constructors.forEach { constructor ->
        val returns = constructor.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
        if (returns.isEmpty()) throw PatchException("No return in a constructor of ${holder.type}")
        val mutable = mutableMethodOf(constructor)
        returns.sortedDescending().forEach { index ->
            mutable.addInstructions(index, "invoke-static/range { p0 .. p0 }, $TRAFFIC_DELAY->onGuidance(Ljava/lang/Object;)V")
        }
    }
    delayLogger.info("Traffic delay: guidance ${holder.type} (${constructors.size} constructor(s)), state ${navState.type}.$meters, " +
        "route ${route.type} live table $live, normal table $normal")
    return route
}

private fun BytecodePatchContext.setStringResult(method: String, value: String) {
    val m = classDefByOrNull(TRAFFIC_DELAY)?.methods?.singleOrNull { it.name == method }
        ?: throw PatchException("Missing $TRAFFIC_DELAY.$method")
    mutableMethodOf(m).addInstructions(0, "const-string v0, \"$value\"\nreturn-object v0")
}

private fun BytecodePatchContext.hookNavigationBox() {
    val separator = resourceId(ResourceType.STRING, SEPARATOR)
    var patched = 0
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            if (code.none { (it as? WideLiteralInstruction)?.wideLiteral == separator }) return@forEach
            val concat = code.indexOfFirst { methodOf(it)?.let { m -> m.definingClass == "Landroid/text/TextUtils;" && m.name == "concat" } == true }
            if (concat < 0) return@forEach
            val stores = (concat until code.size).filter { i ->
                code[i].opcode == Opcode.IPUT_OBJECT &&
                    ((code[i] as ReferenceInstruction).reference as FieldReference).let { it.definingClass == classDef.type && it.type == "Ljava/lang/CharSequence;" }
            }.take(2)
            if (stores.size < 2 || stores[1] != stores[0] + 1) return@forEach
            val timeStore = stores[1]
            val r = (code[timeStore] as TwoRegisterInstruction).registerA
            mutableMethodOf(method).addInstructions(
                timeStore,
                """
                    invoke-static/range { p0 .. p0 }, $TRAFFIC_DELAY->navOwner(Ljava/lang/Object;)V
                    invoke-static/range { v$r .. v$r }, $TRAFFIC_DELAY->withNavDelaySpanned(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
                    move-result-object v$r
                """,
            )
            patched++
            delayLogger.info("Traffic delay: navigation box ${method.definingClass}->${method.name} at $timeStore (v$r)")
        }
    }
    if (patched != 1) throw PatchException("Expected one navigation box time store, patched $patched")
}

private fun BytecodePatchContext.classWithString(text: String, what: String): ClassDef {
    val found = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        if (classDef.methods.any { m -> m.implementation?.instructions?.any { stringOf(it) == text } == true }) found += classDef
    }
    return found.singleOrNull() ?: throw PatchException("Expected one $what class, found ${found.joinToString { it.type }}")
}

// The field a toString reads next to its label (const-string label; iget this.field), with the given iget opcode.
private fun labelledField(classDef: ClassDef, label: String, opcode: Opcode = Opcode.IGET_OBJECT): String {
    classDef.methods.forEach { method ->
        val code = method.implementation?.instructions?.toList() ?: return@forEach
        val at = code.indexOfFirst { stringOf(it) == label }
        if (at < 0) return@forEach
        // Only between the previous and the next call: the label's own value (an object is read after the
        // label, a double before it), never a neighbour's.
        val isCall = { i: Int -> code[i].opcode.name.startsWith("invoke") }
        val from = (at - 1 downTo 0).firstOrNull(isCall)?.plus(1) ?: 0
        val to = (at + 1 until code.size).firstOrNull(isCall)?.minus(1) ?: (code.size - 1)
        for (i in from..to) {
            val ref = (code[i] as? ReferenceInstruction)?.reference as? FieldReference ?: continue
            if (code[i].opcode == opcode && ref.definingClass == classDef.type) return ref.name
        }
    }
    throw PatchException("No field next to \"$label\" in ${classDef.type}")
}

private fun stringOf(ins: Instruction): String? = ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun methodOf(ins: Instruction): MethodReference? = (ins as? ReferenceInstruction)?.reference as? MethodReference

// Maps' names for TrafficDelay.routeSummaryNames, in its order. The route builder, after its string (26.11.300005.E):
//   legs.g() > 1 ? legs.h(0).c() : legs.k(), then the summary's normal time (converted to a Duration) and its traffic
//   block, whose first Duration is the time with traffic (read there) and whose second is the lowest. The lowest is known
//   by its place only, so a block with another number of Durations than 5 fails: inspect that Maps version first.
private fun BytecodePatchContext.routeSummaryNames(route: ClassDef): String {
    val builders = mutableListOf<List<Instruction>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            val at = code.indexOfFirst { stringOf(it) == SINGLE_VERTEX }
            if (at >= 0) builders += code.drop(at + 1)
        }
    }
    val code = builders.singleOrNull() ?: throw PatchException("Traffic delay: expected one route builder, found ${builders.size}")
    fun fail(what: String): Nothing = throw PatchException("Traffic delay: no $what in the route builder")
    // The first call from [from] on that fits.
    fun call(from: Int, what: String, fits: (MethodReference) -> Boolean): Pair<Int, MethodReference> {
        for (i in from until code.size) methodOf(code[i])?.takeIf(fits)?.let { return i to it }
        fail(what)
    }
    fun MethodReference.parameters() = parameterTypes.map { it.toString() }

    val (countAt, count) = call(0, "leg count") { it.returnType == "I" && it.parameterTypes.isEmpty() }
    val legs = count.definingClass
    val legsField = route.fields.singleOrNull { it.type == legs }?.name ?: throw PatchException("Traffic delay: no single $legs field in ${route.type}")
    val (legAt, leg) = call(countAt + 1, "leg") { it.definingClass == legs && it.parameters() == listOf("I") }
    val (legSummaryAt, legSummary) = call(legAt + 1, "leg summary") { it.definingClass == leg.returnType && it.parameterTypes.isEmpty() }
    val summary = legSummary.returnType
    val (tripSummaryAt, tripSummary) = call(legSummaryAt + 1, "trip summary") {
        it.definingClass == legs && it.parameterTypes.isEmpty() && it.returnType == summary
    }

    fun read(from: Int, what: String, fits: (FieldReference) -> Boolean): Pair<Int, FieldReference> {
        for (i in from until code.size) {
            if (code[i].opcode != Opcode.IGET_OBJECT) continue
            ((code[i] as ReferenceInstruction).reference as FieldReference).takeIf(fits)?.let { return i to it }
        }
        fail(what)
    }
    val (normalAt, normal) = read(tripSummaryAt + 1, "normal time") { it.definingClass == summary }
    val (blockAt, block) = read(normalAt + 1, "traffic block") { it.definingClass == summary }
    val (converterAt, converter) = call(normalAt + 1, "Duration converter") {
        it.returnType.endsWith("/time/Duration;") && it.parameters() == listOf(normal.type)
    }
    if (converterAt > blockAt) fail("Duration converter between the normal time and the traffic block")
    val (_, withTraffic) = read(blockAt + 1, "time with traffic") { it.definingClass == block.type && it.type == normal.type }
    val durations = (classDefByOrNull(block.type) ?: throw PatchException("Traffic delay: no class ${block.type}")).fields
        .filter { it.type == normal.type && !AccessFlags.STATIC.isSet(it.accessFlags) }.map { it.name }
    if (durations.size != 5 || withTraffic.name != durations[0]) {
        throw PatchException("Traffic delay: traffic block ${block.type} durations $durations, read ${withTraffic.name}")
    }
    val names = listOf(
        legsField, tripSummary.name, count.name, leg.name, legSummary.name, normal.name, block.name, durations[1],
        converter.definingClass.removePrefix("L").removeSuffix(";").replace('/', '.') + "#" + converter.name,
    ).joinToString(" ")
    delayLogger.info("Traffic delay: route summary $names (legs $legs, leg ${leg.returnType}, summary $summary, block ${block.type})")
    return names
}

private fun fieldOf(ins: Instruction): FieldReference? = (ins as? ReferenceInstruction)?.reference as? FieldReference
private fun FieldReference.isOf(other: FieldReference) = definingClass == other.definingClass && name == other.name && type == other.type
private fun instanceFields(classDef: ClassDef) = classDef.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
private fun javaName(type: String) = type.removePrefix("L").removeSuffix(";").replace('/', '.')

// The static method of an enum that turns a number into its constant, when [classDef] is an enum naming all [constants].
private fun enumGetter(classDef: ClassDef, constants: List<String>): Method? {
    if (classDef.superclass != "Ljava/lang/Enum;") return null
    val names = classDef.methods.flatMap { m -> m.implementation?.instructions?.mapNotNull { stringOf(it) } ?: emptyList() }
    if (!names.containsAll(constants)) return null
    return classDef.methods.singleOrNull {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == classDef.type && it.parameterTypes.map { p -> p.toString() } == listOf("I")
    }
}

private class SlowStretches(val message: FieldReference, val list: FieldReference, val names: String, val makerNames: String)

// Maps' names 0-6, 10 and 11 for TrafficDelay.trafficNames. The slow stretches the route line is colored with (26.11.300005.E):
//   route.p (the live traffic message).i (holder).b (list) of stretches {b presence, c style, d start, e length}.
//   The style is the field read right before the style enum's number-to-constant method, everywhere. The message's own
//   schema array lists the field names in field order; the drawing code adds start and length in a row.
private fun BytecodePatchContext.slowStretches(route: ClassDef): SlowStretches {
    fun fail(what: String): Nothing = throw PatchException("Trip bar: $what")
    val getters = mutableListOf<Method>()
    classDefForEach { classDef -> enumGetter(classDef, listOf("SLOWER_TRAFFIC", "TRAFFIC_JAM"))?.let { getters += it } }
    val getter = getters.singleOrNull() ?: fail("expected one traffic style enum, found ${getters.map { it.definingClass }}")

    val styles = mutableListOf<FieldReference>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            code.forEachIndexed { i, ins ->
                val call = methodOf(ins) ?: return@forEachIndexed
                if (i == 0 || call.definingClass != getter.definingClass || call.name != getter.name || call.returnType != getter.returnType) return@forEachIndexed
                val read = fieldOf(code[i - 1])?.takeIf { code[i - 1].opcode == Opcode.IGET } ?: return@forEachIndexed
                if (styles.none { it.isOf(read) }) styles += read
            }
        }
    }
    val style = styles.singleOrNull() ?: fail("expected one traffic style field, found $styles")
    val stretch = classDefByOrNull(style.definingClass) ?: fail("no class ${style.definingClass}")
    val ints = instanceFields(stretch).filter { it.type == "I" }.map { it.name }
    val schema = stretch.methods.firstNotNullOfOrNull { messageInfo(it) } ?: fail("no schema array in ${stretch.type}")
    val order = schema.second.filterIsInstance<String>().filter { it in ints }
    if (order.size != 4 || order.toSet() != ints.toSet() || instanceFields(stretch).size != 4 || order[1] != style.name) {
        fail("unexpected fields in ${stretch.type}: $order of $ints, style ${style.name}")
    }
    val (start, length) = order[2] to order[3]
    // The extension makes stretches of its own: a constructor, and bits 2 and 4 of the presence field for start and length
    // where Maps sets them (so 1 for the style, the field before them).
    if (stretch.methods.none { it.name == "<init>" && it.parameterTypes.isEmpty() }) fail("no empty constructor in ${stretch.type}")
    val bits = mutableSetOf<Pair<String, Int>>()

    var sums = 0
    val holders = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        var holds = false
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            code.forEachIndexed { i, ins ->
                if (ins.opcode == Opcode.CONST_CLASS && classDef.type != stretch.type &&
                    ((ins as ReferenceInstruction).reference as TypeReference).type == stretch.type
                ) holds = true
                if (ins.opcode == Opcode.IPUT && i >= 2 && code[i - 1].opcode == Opcode.IPUT && code[i - 2].opcode == Opcode.OR_INT_LIT8) {
                    val value = fieldOf(ins)
                    val presence = fieldOf(code[i - 1])
                    if (value?.definingClass == stretch.type && presence?.definingClass == stretch.type && presence.name == order[0]) {
                        bits += value.name to (code[i - 2] as NarrowLiteralInstruction).narrowLiteral
                    }
                }
                if (ins.opcode != Opcode.ADD_INT_2ADDR || i < 2) return@forEachIndexed
                val first = fieldOf(code[i - 2])
                val second = fieldOf(code[i - 1])
                if (first?.definingClass == stretch.type && first.name == start && second?.definingClass == stretch.type && second.name == length) sums++
            }
        }
        if (holds) holders += classDef
    }
    if (sums == 0) fail("nothing adds ${stretch.type}.$start and .$length")
    if (bits != setOf(start to 2, length to 4)) fail("unexpected presence bits in ${stretch.type}: $bits")
    val holder = holders.singleOrNull() ?: fail("expected one holder of ${stretch.type}, found ${holders.map { it.type }}")
    val list = instanceFields(holder).singleOrNull() ?: fail("expected one field in ${holder.type}")
    val messages = instanceFields(route).mapNotNull { field ->
        val inner = classDefByOrNull(field.type)?.let { instanceFields(it) }?.filter { it.type == holder.type }.orEmpty()
        if (inner.isEmpty()) null else field.name to (inner.singleOrNull()?.name ?: fail("more than one ${holder.type} in ${field.type}"))
    }
    val (message, holderField) = messages.singleOrNull() ?: fail("expected one traffic message in ${route.type}, found $messages")
    val names = listOf(message, holderField, list.name, style.name, start, length, javaName(getter.definingClass) + "#" + getter.name).joinToString(" ")
    delayLogger.info("Trip bar: slow stretches ${stretch.type} in ${holder.type}, names $names ($sums reads of start + length)")
    return SlowStretches(instanceFields(route).single { it.name == message }, list, names, "${javaName(stretch.type)} ${order[0]}")
}

// Maps' route line: the one method that reads the route's traffic message and copies its slow stretches with a static
// (Collection) -> list call right after reading them (26.11.300005.E: nds.c, for each route on the map with live traffic
// for driving, alternatives too). The copied list first goes through TrafficDelay.lineStretches with the route.
private fun BytecodePatchContext.hookRouteLine(slow: SlowStretches) {
    class Site(val method: Method, val copy: Int, val route: Int, val list: Int)
    fun fail(what: String): Nothing = throw PatchException("Route line: $what")
    val sites = mutableListOf<Site>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            for (i in 1 until code.size) {
                if (code[i - 1].opcode != Opcode.IGET_OBJECT || fieldOf(code[i - 1])?.isOf(slow.list) != true) continue
                val copy = methodOf(code[i]) ?: continue
                if (code[i].opcode != Opcode.INVOKE_STATIC || copy.parameterTypes.map { it.toString() } != listOf("Ljava/util/Collection;")) continue
                val read = (i - 2 downTo 0).firstOrNull { code[it].opcode == Opcode.IGET_OBJECT && fieldOf(code[it])?.isOf(slow.message) == true } ?: continue
                val routeRegister = (code[read] as TwoRegisterInstruction).registerB
                val listRegister = (code[i - 1] as TwoRegisterInstruction).registerA
                // The route must still be in its register at the copy: nothing in between may write it.
                if ((read until i).any { at -> code[at].opcode.setsRegister() && (code[at] as? OneRegisterInstruction)?.registerA in
                        routeRegister - (if (code[at].opcode.setsWideRegister()) 1 else 0)..routeRegister }) fail("the route's register is written in $method")
                if (i in jumpTargets(method, code)) fail("a jump reaches the copy in $method")
                sites += Site(method, i, routeRegister, listRegister)
            }
        }
    }
    val site = sites.singleOrNull() ?: fail("expected one copy of the slow stretches, found ${sites.map { it.method }}")
    if (site.route > 15 || site.list > 15) fail("registers v${site.route} and v${site.list} in ${site.method}")
    mutableMethodOf(site.method).addInstructions(
        site.copy,
        """
            invoke-static { v${site.route}, v${site.list} }, $TRAFFIC_DELAY->lineStretches(Ljava/lang/Object;Ljava/util/Collection;)Ljava/util/Collection;
            move-result-object v${site.list}
        """,
    )
    delayLogger.info("Route line: slow stretches copied in ${site.method.definingClass}->${site.method.name} at ${site.copy} (route v${site.route}, list v${site.list})")
}

private class NoticeFilter(val filter: Method, val names: String)

// Maps' filter for the notices drawn on a route: the one method (notice, Integer, route, boolean) -> boolean with code
// (its interface declares it too), true to hide. It starts with the notice's kind, turned into its constant. Names 7-9 for TrafficDelay.trafficNames.
private fun BytecodePatchContext.noticeFilter(route: ClassDef): NoticeFilter {
    val filters = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        classDef.methods.forEach { method ->
            val types = method.parameterTypes.map { it.toString() }
            if (method.implementation != null && method.returnType == "Z" && types.size == 4 && types[1] == "Ljava/lang/Integer;" && types[2] == route.type && types[3] == "Z") filters += method
        }
    }
    val filter = filters.singleOrNull() ?: throw PatchException("Trip bar: expected one notice filter, found $filters")
    val notice = filter.parameterTypes[0].toString()
    val code = filter.implementation!!.instructions.toList()
    val kind = fieldOf(code[0])
    val call = methodOf(code[1])
    val getter = call?.let { classDefByOrNull(it.definingClass) }?.let { enumGetter(it, listOf("INCIDENT_TRAFFIC_LIGHT", "INCIDENT_SPEED_CAMERA_ZONE")) }
    if (AccessFlags.STATIC.isSet(filter.accessFlags) || code[0].opcode != Opcode.IGET || kind?.definingClass != notice || getter == null || getter.name != call.name) {
        throw PatchException("Trip bar: unexpected start of the notice filter $filter")
    }
    val names = "${javaName(notice)} ${kind.name} ${javaName(getter.definingClass)}#${getter.name}"
    delayLogger.info("Trip bar: notice filter $filter, names $names")
    return NoticeFilter(filter, names)
}

// The filter's notice (p1) at its start and its answer at every return go to TrafficDelay; the answer stays as it is.
private fun BytecodePatchContext.countHiddenNotices(filter: Method) {
    val code = filter.implementation!!.instructions.toList()
    val returns = code.indices.filter { code[it].opcode == Opcode.RETURN }
    if (returns.isEmpty() || 0 in jumpTargets(filter, code)) throw PatchException("Trip bar: unexpected code in the notice filter $filter")
    val method = mutableMethodOf(filter)
    returns.sortedDescending().forEach { index ->
        val register = (code[index] as OneRegisterInstruction).registerA
        // In place of the return, so jumps to it pass here too.
        method.replaceInstruction(index, "invoke-static/range { v$register .. v$register }, $TRAFFIC_DELAY->noticeChecked(Z)V")
        method.addInstructions(index + 1, "return v$register")
    }
    method.addInstructions(0, "invoke-static/range { p1 .. p1 }, $TRAFFIC_DELAY->noticeCheck(Ljava/lang/Object;)V")
}
