package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element
import java.util.logging.Logger

// Smooth arrow. Maps' navigation arrow renderer (oag in 26.11.300005.E, method k(nqy)Z) starts a new 1-second cubic
// curve (tzy) when a location arrives, at the arrival time, aimed at the fix plus 1 s of travel. Locations arrive
// 0.3-4 s after their own timestamp, so the target can be behind the drawn arrow and the curve bends backwards.
// The patch passes the curve's end value through SmoothArrow:
// - on the route (the smooth path: no jump, a previous route): the along-route distance end of
//   r.g(projectedDrawn, drawnVelocity, fixDistance + speed, speed) goes through SmoothArrow.routeEnd
//   (fix age compensation, no backwards end while moving);
// - off the route: the latitude and longitude ends of u.f(t, position + travel, travel) and v.f(...) go through
//   SmoothArrow.freeEnd (fix age compensation).
// Maps' first/jumped path (r.g(fixDistance, speed, fixDistance + speed, speed)) is left alone.
// Found by structure: the one method (boolean, one parameter) of a class that implements it from an interface,
// with "Tried to update polyline down-track animation with invalid values.", AnimationUtils.currentAnimationTimeMillis
// and two or more g(DDDD)V calls on the curve class. Each hook point must match its exact instruction shape once
// (route) or twice (latitude, longitude), and every register the patch writes must be dead there and at the exception
// handlers the inserted code could throw to (checked by a flow analysis of the method); otherwise the patch fails.
// The fix timestamp is the location's elapsed-realtime Duration (the field its toString prints as
// "elapsedrealtime"); the world units per meter is the double field the renderer state gets from the same register
// that scales the speed (speed * units per meter) before the route branch.

private const val SMOOTH_ARROW = "Lapp/morphe/extension/mapsautomotive/patches/SmoothArrow;"
private const val SMOOTH_ARROW_RECEIVER = "app.morphe.extension.mapsautomotive.patches.SmoothArrow\$ShellReceiver"
private const val SMOOTH_ARROW_ACTION = "app.morphe.mapsautomotive.SMOOTH_ARROW"
private const val INVALID_VALUES = "Tried to update polyline down-track animation with invalid values."
private const val ANIMATION_TIME = "Landroid/view/animation/AnimationUtils;->currentAnimationTimeMillis()J"
private val smoothLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.SmoothArrowPatch")

private val smoothArrowManifestPatch = resourcePatch {
    dependsOn(manifestPatch)
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            val receivers = document.getElementsByTagName("receiver")
            for (i in 0 until receivers.length) {
                if ((receivers.item(i) as Element).getAttribute("android:name") == SMOOTH_ARROW_RECEIVER) return@use
            }
            application.appendChild(
                document.createElement("receiver").apply {
                    setAttribute("android:name", SMOOTH_ARROW_RECEIVER)
                    setAttribute("android:exported", "true")
                    setAttribute("android:permission", "android.permission.DUMP")
                    appendChild(
                        document.createElement("intent-filter").apply {
                            appendChild(document.createElement("action").apply { setAttribute("android:name", SMOOTH_ARROW_ACTION) })
                        },
                    )
                },
            )
        }
    }
}

@Suppress("unused")
val smoothArrowPatch = bytecodePatch(
    name = "Smooth arrow",
    description = "Stops the arrow from jumping back while driving or stopping: it aims at where the car is now, not " +
        "where a late position put it. A switch in the Position and arrow row in Settings.",
    default = true,
) {
    compatibleWith(compatibility)
    dependsOn(automotiveMicroGPatch, smoothArrowManifestPatch)

    execute {
        requireExtensionMethod(SMOOTH_ARROW, "routeEnd", listOf("D", "Ljava/lang/Object;", "D", "D", "D", "D"), "D")
        requireExtensionMethod(SMOOTH_ARROW, "freeEnd", listOf("D", "D", "Ljava/lang/Object;"), "D")
        requireExtensionMethod(SMOOTH_ARROW, "routeEndVelocity", listOf("D"), "D")
        requireExtensionMethod(SMOOTH_ARROW, "freeVelocity", listOf("D"), "D")
        hookArrowCurves()
        IncludedFeatures.features += "smooth_arrow"
        addPositionArrowRow()
    }
}

private fun BytecodePatchContext.hookArrowCurves() {
    val method = arrowUpdateMethod()
    val code = method.implementation!!.instructions.toList()
    val flow = Flow(method)
    val locationType = method.parameterTypes.single().toString()
    val location = classDefByOrNull(locationType) ?: throw PatchException("Smooth arrow: no class $locationType")
    val elapsed = elapsedField(location)
    // p1: the location. Must keep its value through the method.
    val locationRegister = method.implementation!!.registerCount - 1
    if (code.indices.any { locationRegister in flow.writes(it) }) {
        throw PatchException("Smooth arrow: $method writes its location parameter")
    }

    val curveCalls = code.indices.filter { i ->
        val ref = code[i].methodRef() ?: return@filter false
        code[i].opcode == Opcode.INVOKE_VIRTUAL_RANGE && ref.name == "g" && ref.returnType == "V" &&
            ref.parameterTypes.map { it.toString() } == listOf("D", "D", "D", "D")
    }
    val curveClasses = curveCalls.map { code[it].methodRef()!!.definingClass }.distinct()
    val curveType = curveClasses.singleOrNull()
        ?: throw PatchException("Smooth arrow: expected range g(DDDD)V calls on one class in $method, found on $curveClasses")

    val route = routeHook(method, code, flow, curveCalls, locationRegister, elapsed)
    val free = freeHooks(code, flow, curveType, locationRegister, elapsed)

    // Insert from the end so the indices found above stay valid.
    val mutable = mutableMethodOf(method)
    (free + route).sortedByDescending { it.first }.forEach { (index, smali) -> mutable.addInstructions(index, smali) }
    smoothLogger.info(
        "Smooth arrow: ${method.definingClass}->${method.name}, route hooks at ${route.joinToString { it.first.toString() }}, " +
            "off-route hooks at ${free.joinToString { it.first.toString() }}; fix time ${elapsed.name}",
    )
}

/** The renderer's location update: see the header. */
private fun BytecodePatchContext.arrowUpdateMethod(): Method {
    val found = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/") || classDef.interfaces.isEmpty()) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.returnType != "Z" || method.parameterTypes.size != 1 || !method.parameterTypes[0].startsWith("L")) return@forEach
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            val strings = code.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
            if (INVALID_VALUES !in strings) return@forEach
            val methods = code.mapNotNull { it.methodRef() }
            if (methods.none { it.toKey() == ANIMATION_TIME }) return@forEach
            val curveCalls = methods.count { it.name == "g" && it.returnType == "V" && it.parameterTypes.map { p -> p.toString() } == listOf("D", "D", "D", "D") }
            if (curveCalls < 2) return@forEach
            val declared = classDef.interfaces.any { type ->
                classDefByOrNull(type)?.methods?.any {
                    it.name == method.name && it.parameterTypes.map { p -> p.toString() } == method.parameterTypes.map { p -> p.toString() }
                } == true
            }
            if (declared && !AccessFlags.STATIC.isSet(method.accessFlags)) found += method
        }
    }
    return found.singleOrNull()
        ?: throw PatchException("Smooth arrow: expected one arrow location update, found ${found.joinToString { "${it.definingClass}->${it.name}" }}")
}

/** The location's elapsed-realtime Duration: the Duration field its toString reads next to "elapsedrealtime". */
private fun elapsedField(location: ClassDef): FieldReference {
    val toString = location.methods.firstOrNull { it.name == "toString" && it.parameterTypes.isEmpty() }
        ?: throw PatchException("Smooth arrow: ${location.type} has no toString")
    val code = toString.implementation!!.instructions.toList()
    val label = code.indices.filter { ((code[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == "elapsedrealtime" }
        .singleOrNull() ?: throw PatchException("Smooth arrow: no single \"elapsedrealtime\" in ${location.type}.toString")
    val fields = (maxOf(0, label - 3)..minOf(code.size - 1, label + 3)).mapNotNull { i ->
        if (code[i].opcode != Opcode.IGET_OBJECT) return@mapNotNull null
        val field = (code[i] as ReferenceInstruction).reference as FieldReference
        field.takeIf { it.definingClass == location.type && it.type.endsWith("/time/Duration;") }
    }.distinct()
    return fields.singleOrNull() ?: throw PatchException("Smooth arrow: expected one Duration next to \"elapsedrealtime\", found $fields")
}

/**
 * The smooth route path: add-double end, fix, speed; move-object/from16 curve, x; move-wide/from16 endVelocity, speed;
 * invoke-virtual/range {curve .. curve+8} g(start, velocity, end, endVelocity), after a projection of the drawn position
 * (new-instance and a (D, object, D)D call). Inserts after the add: endVelocity = speed, the fix's Duration in curve,
 * units per meter in curve-2, then routeEnd over curve-2 .. curve+8 into end; before the call: the end velocity.
 */
private fun BytecodePatchContext.routeHook(
    method: Method, code: List<Instruction>, flow: Flow, curveCalls: List<Int>, locationRegister: Int, elapsed: FieldReference,
): List<Pair<Int, String>> {
    val matches = curveCalls.filter { call ->
        if (call < 3) return@filter false
        val add = code[call - 3] as? ThreeRegisterInstruction ?: return@filter false
        val moveCurve = code[call - 2]
        val moveVelocity = code[call - 1]
        val invoke = code[call] as RegisterRangeInstruction
        val curve = invoke.startRegister
        add.opcode == Opcode.ADD_DOUBLE && invoke.registerCount == 9 &&
            moveVelocity.opcode == Opcode.MOVE_WIDE_FROM16 && moveCurve.opcode == Opcode.MOVE_OBJECT_FROM16 &&
            add.registerA == curve + 5 && (moveVelocity as TwoRegisterInstruction).registerA == curve + 7 &&
            moveVelocity.registerB == add.registerC && (moveCurve as TwoRegisterInstruction).registerA == curve &&
            (maxOf(0, call - 40) until call - 3).any { code[it].opcode == Opcode.NEW_INSTANCE } &&
            (maxOf(0, call - 40) until call - 3).any { i ->
                code[i].methodRef()?.let { r -> r.returnType == "D" && r.parameterTypes.size == 3 && r.parameterTypes[0] == "D" && r.parameterTypes[2] == "D" && r.parameterTypes[1].startsWith("L") } == true
            }
    }
    val call = matches.singleOrNull()
        ?: throw PatchException("Smooth arrow: expected one smooth route curve end in $method, found at $matches")
    val add = code[call - 3] as ThreeRegisterInstruction
    val curve = (code[call] as RegisterRangeInstruction).startRegister
    val curveSource = (code[call - 2] as TwoRegisterInstruction).registerB
    val speed = add.registerC

    // The renderer state: the object the curve was read from (iget-object curveSource, state, field).
    val curveRead = (call - 4 downTo maxOf(0, call - 60)).firstOrNull { curveSource in flow.writes(it) }
        ?: throw PatchException("Smooth arrow: no read of the route curve before $call")
    val curveReadInstruction = code[curveRead]
    if (curveReadInstruction.opcode != Opcode.IGET_OBJECT) throw PatchException("Smooth arrow: route curve not read from a field ($curveRead)")
    val state = (curveReadInstruction as TwoRegisterInstruction).registerB
    val stateType = ((curveReadInstruction as ReferenceInstruction).reference as FieldReference).definingClass
    if (state > 15) throw PatchException("Smooth arrow: renderer state in v$state, not a 4-bit register")

    // Units per meter: the speed register's last writer before the add is speed = metres per second * factor; of the two,
    // the factor is the one stored in a double field of the renderer state before the add.
    val scale = (call - 4 downTo 0).firstOrNull { speed in flow.writes(it) }
        ?: throw PatchException("Smooth arrow: no write of the speed v$speed")
    val scaleInstruction = code[scale]
    if (scaleInstruction.opcode != Opcode.MUL_DOUBLE || (scaleInstruction as ThreeRegisterInstruction).registerA != speed) {
        throw PatchException("Smooth arrow: speed v$speed not scaled by mul-double ($scale: ${scaleInstruction.opcode})")
    }
    val factors = listOf(scaleInstruction.registerB, scaleInstruction.registerC)
    val stores = (scale + 1 until call - 3).filter { i ->
        code[i].opcode == Opcode.IPUT_WIDE && (code[i] as TwoRegisterInstruction).registerA in factors &&
            (code[i] as TwoRegisterInstruction).registerB == state &&
            ((code[i] as ReferenceInstruction).reference as FieldReference).let { it.type == "D" && it.definingClass == stateType }
    }
    val store = stores.singleOrNull() ?: throw PatchException("Smooth arrow: expected one store of the speed factor, found at $stores")
    val factor = (code[store] as TwoRegisterInstruction).registerA
    val unitsPerMeter = (code[store] as ReferenceInstruction).reference as FieldReference
    if ((scale + 1 until store).any { factor in flow.writes(it) || factor + 1 in flow.writes(it) }) {
        throw PatchException("Smooth arrow: speed factor v$factor changes before its store")
    }
    if ((store + 1 until call - 3).any { i ->
            state in flow.writes(i) ||
                (code[i].opcode == Opcode.IPUT_WIDE && (code[i] as ReferenceInstruction).reference == unitsPerMeter)
        }
    ) {
        throw PatchException("Smooth arrow: renderer state or units per meter changes before the route curve")
    }

    val at = call - 2
    if (at in flow.targets) throw PatchException("Smooth arrow: the route hook point $at is a branch target")
    // The hook writes curve-2 .. curve+8 (curve+1 .. curve+6 only by its result) and a free pair; it reads the speed,
    // the location and the renderer state, which must stay outside all of them.
    val curveRegisters = (curve - 2)..(curve + 8)
    if (state in curveRegisters || locationRegister in curveRegisters) {
        throw PatchException("Smooth arrow: renderer state v$state or location v$locationRegister among the route curve's registers")
    }
    val low = flow.deadLowPair(at, curveRegisters.toSet() + setOf(state, locationRegister, speed, speed + 1))
        ?: throw PatchException("Smooth arrow: no dead 4-bit register pair at $at")
    val written = listOf(curve - 2, curve - 1, curve, curve + 7, curve + 8, low, low + 1)
    flow.requireDead(at, written, "route end")
    flow.requireDeadAtHandlers(at, written, "route end")
    val smali = """
        move-wide/from16 v${curve + 7}, v$speed
        move-object/from16 v$low, v$locationRegister
        iget-object v$low, v$low, ${elapsed.toKey()}
        move-object/from16 v$curve, v$low
        iget-wide v$low, v$state, ${unitsPerMeter.toKey()}
        move-wide/from16 v${curve - 2}, v$low
        invoke-static/range { v${curve - 2} .. v${curve + 8} }, $SMOOTH_ARROW->routeEnd(DLjava/lang/Object;DDDD)D
        move-result-wide v${curve + 5}
    """.trimIndent()
    // After Maps' own endVelocity = speed (call - 1): the end velocity from the car speed, when routeEnd used it.
    if (call in flow.targets) throw PatchException("Smooth arrow: the route curve call $call is a branch target")
    // Its call can throw with the route end's registers still written: the same rule at its handlers.
    flow.requireDeadAtHandlers(call, written, "route end velocity")
    val velocitySmali = """
        invoke-static/range { v${curve + 7} .. v${curve + 8} }, $SMOOTH_ARROW->routeEndVelocity(D)D
        move-result-wide v${curve + 7}
    """.trimIndent()
    return listOf(at to smali, call to velocitySmali)
}

/**
 * The off-route latitude and longitude ends: add-double target, position, travel, then only moves, then
 * invoke-virtual/range {curve .. curve+6} f(time, target, velocity) on the curve class with target = curve+3 and the
 * velocity (curve+5) = travel. Inserts after the add: velocity = travel, the fix's Duration in curve+7, then
 * freeEnd over curve+3 .. curve+7 into target.
 */
private fun freeHooks(
    code: List<Instruction>, flow: Flow, curveType: String, locationRegister: Int, elapsed: FieldReference,
): List<Pair<Int, String>> {
    val hooks = mutableListOf<Pair<Int, String>>()
    val methods = mutableSetOf<String>()
    code.indices.forEach { call ->
        val ref = code[call].methodRef() ?: return@forEach
        if (code[call].opcode != Opcode.INVOKE_VIRTUAL_RANGE || ref.definingClass != curveType || ref.returnType != "V" ||
            ref.parameterTypes.map { it.toString() } != listOf("D", "D", "D")
        ) return@forEach
        val invoke = code[call] as RegisterRangeInstruction
        if (invoke.registerCount != 7) return@forEach
        val curve = invoke.startRegister
        val target = curve + 3
        val velocity = curve + 5
        val add = (call - 1 downTo maxOf(0, call - 4)).firstOrNull { code[it].opcode == Opcode.ADD_DOUBLE } ?: return@forEach
        val addInstruction = code[add] as ThreeRegisterInstruction
        if (addInstruction.registerA != target) return@forEach
        val between = (add + 1 until call)
        if (between.any { code[it].opcode != Opcode.MOVE_WIDE_FROM16 && code[it].opcode != Opcode.MOVE_OBJECT_FROM16 }) return@forEach
        if (between.any { i -> flow.writes(i).any { it == target || it == target + 1 } }) return@forEach
        val travel = addInstruction.registerC
        val moved = travel != velocity
        if (moved) {
            if (between.none { (code[it] as TwoRegisterInstruction).let { m -> code[it].opcode == Opcode.MOVE_WIDE_FROM16 && m.registerA == velocity && m.registerB == travel } }) return@forEach
        } else if (between.any { i -> flow.writes(i).any { it == velocity || it == velocity + 1 } }) return@forEach
        // The add must be right after a bearing sin or cos (within the few instructions that build the travel).
        if ((maxOf(0, add - 24) until add).none { code[it].methodRef()?.let { r -> r.definingClass == "Ljava/lang/Math;" && (r.name == "sin" || r.name == "cos") } == true }) return@forEach

        val at = add + 1
        if (at in flow.targets) throw PatchException("Smooth arrow: the off-route hook point $at is a branch target")
        if (locationRegister in curve..(curve + 7)) {
            throw PatchException("Smooth arrow: location v$locationRegister among the off-route curve's registers")
        }
        val dead = mutableListOf(curve + 7)
        if (moved) dead += listOf(velocity, velocity + 1)
        val low = flow.deadLowRegister(at, (curve..(curve + 7)).toSet() + setOf(travel, travel + 1, locationRegister))
            ?: throw PatchException("Smooth arrow: no dead 4-bit register at $at")
        flow.requireDead(at, dead + low, "off-route end")
        flow.requireDeadAtHandlers(at, dead + low, "off-route end")
        if (call in flow.targets) throw PatchException("Smooth arrow: the off-route curve call $call is a branch target")
        flow.requireDeadAtHandlers(call, dead + low, "off-route end velocity")
        methods += ref.toKey()
        hooks += call to """
            invoke-static/range { v$velocity .. v${velocity + 1} }, $SMOOTH_ARROW->freeVelocity(D)D
            move-result-wide v$velocity
        """.trimIndent()
        hooks += at to buildString {
            if (moved) appendLine("move-wide/from16 v$velocity, v$travel")
            appendLine("move-object/from16 v$low, v$locationRegister")
            appendLine("iget-object v$low, v$low, ${elapsed.toKey()}")
            appendLine("move-object/from16 v${curve + 7}, v$low")
            appendLine("invoke-static/range { v$target .. v${curve + 7} }, $SMOOTH_ARROW->freeEnd(DDLjava/lang/Object;)D")
            append("move-result-wide v$target")
        }
    }
    if (hooks.size != 4 || methods.size != 1) {
        throw PatchException("Smooth arrow: expected the latitude and longitude ends off the route, found at ${hooks.map { it.first }}")
    }
    return hooks
}

private fun Instruction.methodRef(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun MethodReference.toKey() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun FieldReference.toKey() = "$definingClass->$name:$type"

/**
 * The method's control flow and which registers each instruction reads and writes, for the dead-register checks.
 * Reads are over-approximated: any operand of an opcode with a wide name (wide, long, double) counts as a pair.
 */
private class Flow(method: Method) {
    private val code = method.implementation!!.instructions.toList()
    private val addresses = IntArray(code.size)
    private val indexAt = HashMap<Int, Int>()
    private val tries = method.implementation!!.tryBlocks
    private val successors: List<List<Int>>
    /** The exception handlers each instruction can throw to. */
    private val handlers: List<List<Int>>
    val targets: Set<Int>

    init {
        var address = 0
        code.forEachIndexed { i, instruction ->
            addresses[i] = address
            indexAt[address] = i
            address += instruction.codeUnits
        }
        handlers = code.indices.map { i ->
            val instruction = code[i]
            if (instruction is SwitchPayload || instruction.opcode == Opcode.ARRAY_PAYLOAD || !instruction.opcode.canThrow()) {
                return@map emptyList()
            }
            tries.filter { addresses[i] >= it.startCodeAddress && addresses[i] < it.startCodeAddress + it.codeUnitCount }
                .flatMap { block -> block.exceptionHandlers.map { index(it.handlerCodeAddress) } }
                .distinct()
        }
        val targetSet = mutableSetOf<Int>()
        successors = code.indices.map { i ->
            val instruction = code[i]
            val next = mutableListOf<Int>()
            if (instruction is SwitchPayload || instruction.opcode == Opcode.ARRAY_PAYLOAD) return@map next
            if (instruction.opcode.canContinue()) next += i + 1
            val jumps = mutableListOf<Int>()
            if (instruction is OffsetInstruction && instruction.opcode != Opcode.FILL_ARRAY_DATA) {
                val target = index(addresses[i] + instruction.codeOffset)
                if (instruction.opcode == Opcode.PACKED_SWITCH || instruction.opcode == Opcode.SPARSE_SWITCH) {
                    (code[target] as SwitchPayload).switchElements.forEach { jumps += index(addresses[i] + it.offset) }
                } else {
                    jumps += target
                }
            }
            jumps += handlers[i]
            targetSet += jumps
            next + jumps
        }
        targets = targetSet
    }

    private fun index(address: Int) = indexAt[address] ?: throw PatchException("Smooth arrow: no instruction at code address $address")

    /**
     * The handlers code inserted before instruction [i] would throw to: those of the try blocks that start before it
     * and end at or after it (a block's end label stays on the instruction, so inserted code falls inside a block that
     * ends there; a block that starts at [i] keeps its start label there and does not cover the inserted code).
     */
    private fun insertedHandlers(i: Int): List<Int> =
        tries.filter { it.startCodeAddress < addresses[i] && addresses[i] <= it.startCodeAddress + it.codeUnitCount }
            .flatMap { block -> block.exceptionHandlers.map { index(it.handlerCodeAddress) } }
            .distinct()

    /** The registers code inserted at [at] writes before it can throw must be dead at the handlers it would throw to. */
    fun requireDeadAtHandlers(at: Int, registers: List<Int>, what: String) {
        insertedHandlers(at).forEach { handler ->
            val live = registers.distinct().filterNot { isDead(handler, it) }
            if (live.isNotEmpty()) {
                throw PatchException("Smooth arrow: $what: registers ${live.joinToString { "v$it" }} are live at the handler $handler of $at")
            }
        }
    }

    fun writes(i: Int): Set<Int> {
        val instruction = code[i]
        val opcode = instruction.opcode
        if (!opcode.setsRegister() || instruction !is OneRegisterInstruction) return emptySet()
        val a = instruction.registerA
        return if (opcode.setsWideRegister()) setOf(a, a + 1) else setOf(a)
    }

    fun reads(i: Int): Set<Int> {
        val instruction = code[i]
        val opcode = instruction.opcode
        val registers = mutableSetOf<Int>()
        when (instruction) {
            is FiveRegisterInstruction -> listOf(
                instruction.registerC, instruction.registerD, instruction.registerE, instruction.registerF, instruction.registerG,
            ).take(instruction.registerCount).forEach { registers += it }
            is RegisterRangeInstruction -> (instruction.startRegister until instruction.startRegister + instruction.registerCount).forEach { registers += it }
            else -> {
                // Opcode.name is dexlib2's smali name ("add-double/2addr"); lowercased in case it is the enum name.
                val name = opcode.name.lowercase()
                val operands = mutableListOf<Int>()
                // check-cast and 2addr operations read the register they write.
                if (instruction is OneRegisterInstruction &&
                    (!opcode.setsRegister() || name.endsWith("/2addr") || name.endsWith("_2addr") || opcode == Opcode.CHECK_CAST)
                ) operands += instruction.registerA
                if (instruction is TwoRegisterInstruction) operands += instruction.registerB
                if (instruction is ThreeRegisterInstruction) operands += instruction.registerC
                val wide = listOf("wide", "long", "double").any { it in name }
                operands.forEach { registers += it; if (wide) registers += it + 1 }
            }
        }
        return registers
    }

    /**
     * Whether [register] is written before it is read on every path from instruction [start]. A write that throws
     * leaves the old value for its handlers, so their paths count too.
     */
    fun isDead(start: Int, register: Int): Boolean {
        val seen = BooleanArray(code.size)
        val pending = ArrayDeque<Int>().apply { add(start) }
        while (pending.isNotEmpty()) {
            val i = pending.removeLast()
            if (i >= code.size || seen[i]) continue
            seen[i] = true
            if (register in reads(i)) return false
            pending += if (register in writes(i)) handlers[i] else successors[i]
        }
        return true
    }

    fun requireDead(start: Int, registers: List<Int>, what: String) {
        val live = registers.distinct().filterNot { isDead(start, it) }
        if (live.isNotEmpty()) throw PatchException("Smooth arrow: $what: registers ${live.joinToString { "v$it" }} are live at $start")
    }

    fun deadLowPair(start: Int, avoid: Set<Int>): Int? =
        (0 until 15).firstOrNull { it !in avoid && it + 1 !in avoid && isDead(start, it) && isDead(start, it + 1) }

    fun deadLowRegister(start: Int, avoid: Set<Int>): Int? =
        (0 until 16).firstOrNull { it !in avoid && isDead(start, it) }
}
