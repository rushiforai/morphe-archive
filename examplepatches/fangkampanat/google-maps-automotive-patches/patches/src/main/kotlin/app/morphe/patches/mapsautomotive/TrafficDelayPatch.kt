package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

// "(+N min)" after the travel time in the navigation box on the main screen when traffic makes the rest of the route
// slower than usual (N >= 1), and a trip progress bar; the instrument cluster's map stays as it is. From PR #35 (a BYD
// Seal owner), 26.10.120003.E: navigation box = the status panel's time (xhu.j), the cluster's own copy runs under
// EmbeddedClusterActivity (skipped by its Context).
//
// - Delay: Google's remaining time with traffic (the route's live table) minus Google's normal remaining time (the
//   route's step table; the steps' durations add up to the route's normal time), at the shown navigation state's
//   metersFromStart. The guidance (wvn: current state + all states) reports itself at the end of every constructor;
//   its current state is the one the box shows, so the alternative route's state never leaks in. Field names come
//   from Maps' code: the state's toString labels "metersFromStart"/"route", the route's (D)Duration remaining-time
//   method (live table read first).
// - Navigation box: the method that joins the instrument cluster's "time · distance · eta" text (TextUtils.concat
//   with the nav_time_distance_separator string) stores that text, then the time alone; the time store gets the delay
//   (the holder is passed first, so the cluster copy can be skipped).
// - Trip bar: the route steps' distances and speed limit changes, field names from the step's toString.
// Required: one navigation state, route remaining-time method, guidance class, route step class and navigation box
// time store; else the patch fails.

private const val TRAFFIC_DELAY = "Lapp/morphe/extension/mapsautomotive/patches/TrafficDelay;"
private const val REMAINING_TEXT = "combinedSecondsRemaining"
private const val METERS_FROM_START_TEXT = "metersFromStart"
private const val ROUTE_LABEL = "route"
private const val SEPARATOR = "nav_time_distance_separator"
private val delayLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.TrafficDelayPatch")

@Suppress("unused")
val trafficDelayPatch = bytecodePatch(
    name = "Traffic delay and trip bar",
    description = "While navigating, shows \"(+N min)\" after the travel time when traffic makes the rest of the route " +
        "slower than usual, and a trip progress bar beside the map with the slow stretches. Off by default: a Traffic delay " +
        "and trip bar row in Settings. Tested on a Dolphin and a Seal.",
    default = true,
) {
    compatibleWith(compatibility)
    dependsOn(automotiveMicroGPatch)

    execute {
        requireExtensionMethod(TRAFFIC_DELAY, "onGuidance", listOf("Ljava/lang/Object;"), "V")
        requireExtensionMethod(TRAFFIC_DELAY, "withNavDelaySpanned", listOf("Ljava/lang/CharSequence;"), "Ljava/lang/CharSequence;")
        requireExtensionMethod(TRAFFIC_DELAY, "navOwner", listOf("Ljava/lang/Object;"), "V")
        requireExtensionMethod(TRAFFIC_DELAY, "getSettingsTitle", listOf("Landroid/content/Context;"), "Ljava/lang/String;")
        requireExtensionMethod(TRAFFIC_DELAY, "getSettingsSummary", listOf("Landroid/content/Context;"), "Ljava/lang/String;")
        requireExtensionMethod(TRAFFIC_DELAY, "getSettingsAction", listOf("Landroid/content/Context;", "Landroid/view/View;"), "Ljava/lang/Runnable;")
        IncludedFeatures.settingsRows += TRAFFIC_DELAY
        IncludedFeatures.features += "traffic_delay"

        hookNavigationState()
        // The route steps' speed limits, for the trip progress bar: field names from the step's toString.
        val step = classWithString("speedLimitChanges", "route step")
        setStringResult("stepDistanceField", labelledField(step, "distanceFromPrevStepMeters", Opcode.IGET))
        setStringResult("stepSpeedLimitsField", labelledField(step, "speedLimitChanges"))
        hookNavigationBox()
    }
}

private fun BytecodePatchContext.hookNavigationState() {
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
