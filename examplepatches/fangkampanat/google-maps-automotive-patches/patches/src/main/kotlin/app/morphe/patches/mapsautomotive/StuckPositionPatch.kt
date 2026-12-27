package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.logging.Logger

// Stuck position fix (StuckPosition has the why and the rules). Maps' location pipeline is the class with the location
// state method that Tunnel arrow finds (ntd in 26.11.300005.E); all of its methods below run on Maps' location thread:
// - i(Location): every position Android gives it. Starts with StuckPosition.fix.
// - d(builder): every position it gives out ("first_snapped_location"). Starts with StuckPosition.arrow and the builder's
//   latitude and longitude, the two double fields that the builder's (DD)V setter writes and that Maps fills from
//   Location.getLatitude() and getLongitude().
// - l(): the location check at the end of every pass, after d(). Starts with StuckPosition.check(pipeline).
// - m(): starts the position engine ("road_state_retrieved", "integrator_activated"): gives it the last position Maps
//   accepted, sends the route if a flag asks for it, and as its last call gives the engine the saved road position.
//   StuckPosition.keepFirst sees that last position right after m() reads it; false makes it null, which m() skips.
//   StuckPosition.skipSaved goes right before the last call; true goes on to the return after it.
// StuckPosition.restart gets a body made of Maps' own calls: with the pipeline not stopped, guidance or driving mode on and
// the engine running for one of them, delete the engine (as Maps does 15 s after guidance ends), set its mode back to off,
// ask for the route again and call m(), which then creates a new engine. StuckPosition.engineOff only sets that mode.
// Every member is found by its shape and must be the only match; no jump may lead to an inserted call.

private const val STUCK_POSITION = "Lapp/morphe/extension/mapsautomotive/patches/StuckPosition;"
private const val PIPELINE_OBJECT = "Ljava/lang/Object;"
private const val ANDROID_LOCATION = "Landroid/location/Location;"
private val stuckLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.StuckPositionPatch")

@Suppress("unused")
val stuckPositionPatch = bytecodePatch(
    name = "Stuck position fix",
    description = "Keeps Maps from starting at an old place: with a good GPS fix it leaves out the position it saved when the car " +
        "last stopped. If the arrow still stays more than 200 m from GPS while the car is parked, Maps works out its position again.",
    default = true,
) {
    compatibleWith(compatibility)
    dependsOn(automotiveMicroGPatch)

    execute {
        requireExtensionMethod(STUCK_POSITION, "fix", listOf(ANDROID_LOCATION), "V")
        requireExtensionMethod(STUCK_POSITION, "arrow", listOf("D", "D"), "V")
        requireExtensionMethod(STUCK_POSITION, "keepFirst", listOf("D", "D"), "Z")
        requireExtensionMethod(STUCK_POSITION, "skipSaved", listOf(), "Z")
        requireExtensionMethod(STUCK_POSITION, "check", listOf(PIPELINE_OBJECT), "V")
        requireExtensionMethod(STUCK_POSITION, "restart", listOf(PIPELINE_OBJECT), "Z")
        requireExtensionMethod(STUCK_POSITION, "engineOff", listOf(PIPELINE_OBJECT), "V")
        val state = locationStateClass()
        val update = locationStateUpdate(state.type)
        val check = locationStateCheck(state, update)
        val pipeline = classDefBy(update.definingClass)
        val engine = positionEngine(pipeline)
        hookFixes(pipeline)
        val builder = hookArrow(pipeline)
        // The later place first: the indices found in Maps' own code still hold for the earlier one.
        hookSavedPosition(engine)
        hookLastPosition(engine, builder)
        addRestart(engine)
        mutableMethodOf(check).addInstructions(0, "invoke-static/range { p0 .. p0 }, $STUCK_POSITION->check($PIPELINE_OBJECT)V")
        IncludedFeatures.features += "stuck_position"
        stuckLogger.info("Stuck position: pipeline ${pipeline.type}, check ${check.name}, start ${engine.start.name}, engine ${engine.holder.type}")
    }
}

private fun Method.key() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
private fun Method.parameters() = parameterTypes.map { it.toString() }
private fun Method.code() = implementation?.instructions?.toList() ?: emptyList()
private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Instruction.field() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.called() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun FieldReference.key() = "$definingClass->$name:$type"
private fun Int.isPublic() = AccessFlags.PUBLIC.isSet(this)
private fun stuck(message: String): Nothing = throw PatchException("Stuck position: $message")

private fun ClassDef.oneMethod(what: String, matches: (Method) -> Boolean): Method {
    val found = methods.filter(matches)
    return found.singleOrNull() ?: stuck("expected one $what in $type, found ${found.joinToString { it.name }}")
}

// A field or method the generated code uses from another class: public and not static, in a public class.
private fun ClassDef.requirePublicField(field: FieldReference): String {
    val definition = fields.singleOrNull { it.name == field.name && it.type == field.type }
    if (definition == null || !definition.accessFlags.isPublic() || AccessFlags.STATIC.isSet(definition.accessFlags) || !accessFlags.isPublic()) {
        stuck("${field.key()} is not a public instance field")
    }
    return field.key()
}

private fun ClassDef.requirePublicMethod(method: Method): String {
    if (!method.accessFlags.isPublic() || AccessFlags.STATIC.isSet(method.accessFlags) || !accessFlags.isPublic()) {
        stuck("${method.key()} is not a public instance method")
    }
    return method.key()
}

/** The pipeline's engine start and what a restart needs of it: keys of public members. */
private class PositionEngine(
    val pipeline: ClassDef, val holder: ClassDef, val start: Method, val restore: Int,
    val holderField: String, val stoppedFlag: String, val activeFlag: String, val routeFlag: String,
    val modeSnaps: String, val running: String, val delete: String, val mode: String,
)

private fun BytecodePatchContext.positionEngine(pipeline: ClassDef): PositionEngine {
    val start = pipeline.oneMethod("position engine start") { method ->
        val strings = method.code().mapNotNull { it.string() }
        method.returnType == "V" && method.parameterTypes.isEmpty() && "road_state_retrieved" in strings && "integrator_activated" in strings
    }
    val code = start.code()
    // The saved road position: its type is the one class constant of the start, and the last call takes (time, position).
    val saved = code.filter { it.opcode == Opcode.CONST_CLASS }.map { (it as ReferenceInstruction).reference.toString() }.singleOrNull()
        ?: stuck("expected one class constant in ${start.key()}")
    val restores = code.indices.filter { code[it].called()?.let { call -> call.parameterTypes.map { p -> p.toString() } == listOf("J", saved) } == true }
    val restore = restores.singleOrNull() ?: stuck("expected one call with (J$saved) in ${start.key()}, found $restores")
    if (restore != code.size - 2 || code.last().opcode != Opcode.RETURN_VOID || code[restore].opcode != Opcode.INVOKE_VIRTUAL) {
        stuck("the saved position is not the last call of ${start.key()}")
    }
    val holder = classDefBy(code[restore].called()!!.definingClass)
    val holderField = code.mapNotNull { if (it.opcode == Opcode.IGET_OBJECT) it.field() else null }
        .filter { it.definingClass == pipeline.type && it.type == holder.type }.distinctBy { it.key() }.singleOrNull()
        ?: stuck("expected one ${holder.type} field in ${start.key()}")

    // The start's first two flags: stopped (true returns at once), then active (false leads to the engine's shutdown).
    val flags = code.indices.filter { code[it].opcode == Opcode.IGET_BOOLEAN && code[it].field()!!.definingClass == pipeline.type }
    if (flags.size < 2) stuck("expected two flags at the start of ${start.key()}")
    val targets = branches(start, code)
    fun branchOf(read: Int): Int {
        val register = (code[read] as TwoRegisterInstruction).registerA
        val test = (read + 1 until code.size).first { code[it].opcode == Opcode.IF_NEZ || code[it].opcode == Opcode.IF_EQZ }
        if (code[test].opcode != Opcode.IF_NEZ || (code[test] as OneRegisterInstruction).registerA != register) {
            stuck("the flag at $read in ${start.key()} is not tested with if-nez")
        }
        return targets.getValue(test)
    }
    if (branchOf(flags[0]) != code.size - 1) stuck("the first flag of ${start.key()} does not lead to its return")
    val activeAt = branchOf(flags[1])
    // From the active flag's jump on, the start reads the time and activates the engine; the part it jumps over shuts it down.
    if (code.indexOfFirst { it.string() == "road_state_retrieved" } < activeAt) stuck("the second flag of ${start.key()} does not lead to the engine's start")

    // The route: (time, route) goes to the engine right after its flag is cleared, and only when that flag was set.
    val route = (1 until restore).filter {
        code[it].called()?.definingClass == holder.type && code[it].called()!!.parameterTypes.firstOrNull()?.toString() == "J" &&
            code[it - 1].opcode == Opcode.IPUT_BOOLEAN && code[it - 1].field()!!.definingClass == pipeline.type
    }.singleOrNull() ?: stuck("expected one route call after its flag in ${start.key()}")
    val routeFlag = code[route - 1].field()!!
    if (code.count { it.opcode == Opcode.IGET_BOOLEAN && it.field()!!.key() == routeFlag.key() } != 1) stuck("${routeFlag.key()} is not read once in ${start.key()}")

    // Whether the engine runs: the holder's ()Z method the start asks; it compares the holder's mode with 1 (off).
    val running = code.mapNotNull { it.called() }
        .filter { it.definingClass == holder.type && it.returnType == "Z" && it.parameterTypes.isEmpty() }.map { it.name }.distinct().singleOrNull()
        ?.let { name -> holder.oneMethod("$name()Z") { it.name == name && it.returnType == "Z" && it.parameterTypes.isEmpty() } }
        ?: stuck("expected one question to ${holder.type} in ${start.key()}")
    val asks = running.code()
    if (asks.map { it.opcode } != listOf(Opcode.IGET, Opcode.CONST_4, Opcode.IF_NE, Opcode.CONST_4, Opcode.RETURN) ||
        (asks[1] as NarrowLiteralInstruction).narrowLiteral != 1 || (asks[3] as NarrowLiteralInstruction).narrowLiteral != 0 ||
        (asks[1] as OneRegisterInstruction).registerA != (asks[4] as OneRegisterInstruction).registerA ||
        branches(running, asks).getValue(2) != 4
    ) {
        stuck("unexpected code in ${running.key()}")
    }
    val mode = asks[0].field()!!

    // The engine itself: the holder's one field of the interface it implements. One ()V method sets it to null.
    val engineInterface = holder.interfaces.singleOrNull() ?: stuck("${holder.type} implements ${holder.interfaces}")
    val engineField = holder.instanceFields.filter { it.type == engineInterface }.singleOrNull()
        ?: stuck("expected one $engineInterface field in ${holder.type}")
    val delete = holder.oneMethod("engine deletion") { method ->
        val body = method.code()
        method.name != "<init>" && method.returnType == "V" && method.parameterTypes.isEmpty() &&
            body.any { it.opcode == Opcode.IPUT_OBJECT && it.field()!!.name == engineField.name && it.field()!!.type == engineInterface } &&
            body.any { it.opcode == Opcode.INVOKE_INTERFACE && it.called()!!.definingClass == engineInterface && it.called()!!.returnType == "V" }
    }

    // Whether the pipeline is in a mode with the road engine: its ()Z method that asks the holder's static method.
    val modeSnaps = pipeline.oneMethod("mode question") { method ->
        val body = method.code()
        method.returnType == "Z" && method.parameterTypes.isEmpty() && body.map { it.opcode } ==
            listOf(Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.RETURN) && body[1].called()!!.definingClass == holder.type
    }
    return PositionEngine(
        pipeline, holder, start, restore,
        holderField = pipeline.requirePublicField(holderField),
        stoppedFlag = pipeline.requirePublicField(code[flags[0]].field()!!),
        activeFlag = pipeline.requirePublicField(code[flags[1]].field()!!),
        routeFlag = pipeline.requirePublicField(routeFlag),
        modeSnaps = pipeline.requirePublicMethod(modeSnaps),
        running = holder.requirePublicMethod(running),
        delete = holder.requirePublicMethod(delete),
        mode = holder.requirePublicField(mode),
    ).also { pipeline.requirePublicMethod(start) }
}

// The index each branch of [code] leads to, by the branch's own index.
private fun branches(method: Method, code: List<Instruction>): Map<Int, Int> {
    val addresses = IntArray(code.size)
    var address = 0
    code.forEachIndexed { i, instruction -> addresses[i] = address; address += instruction.codeUnits }
    val indexAt = code.indices.associateBy { addresses[it] }
    return code.indices.mapNotNull { i ->
        val branch = code[i] as? OffsetInstruction ?: return@mapNotNull null
        i to (indexAt[addresses[i] + branch.codeOffset] ?: stuck("invalid branch at $i in ${method.key()}"))
    }.toMap()
}

private fun requireStraightStart(method: Method) {
    if (AccessFlags.STATIC.isSet(method.accessFlags)) stuck("${method.key()} is static")
    if (0 in jumpTargets(method, method.code())) stuck("a jump leads to the start of ${method.key()}")
}

private fun BytecodePatchContext.hookFixes(pipeline: ClassDef) {
    val fixes = pipeline.oneMethod("($ANDROID_LOCATION)V method") { it.returnType == "V" && it.parameters() == listOf(ANDROID_LOCATION) }
    requireStraightStart(fixes)
    mutableMethodOf(fixes).addInstructions(0, "invoke-static/range { p1 .. p1 }, $STUCK_POSITION->fix($ANDROID_LOCATION)V")
}

/** Maps' position builder and its latitude and longitude fields. */
private class PositionBuilder(val type: String, val latitude: String, val longitude: String)

private fun BytecodePatchContext.hookArrow(pipeline: ClassDef): PositionBuilder {
    val out = pipeline.oneMethod("method with \"first_snapped_location\"") { method -> method.code().any { it.string() == "first_snapped_location" } }
    val builderType = out.parameters().singleOrNull()
    if (builderType == null || out.returnType != "V") stuck("${out.key()} does not take one position")
    requireStraightStart(out)
    val builder = classDefBy(builderType)

    // Maps' conversion of an Android location: a static (Location)builder method that passes the latitude and then the
    // longitude to the builder's setter.
    val setters = mutableSetOf<String>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.returnType != builderType || method.parameters() != listOf(ANDROID_LOCATION)) return@forEach
            val code = method.code()
            val latitude = code.indices.singleOrNull { memberKey(code[it]) == "$ANDROID_LOCATION->getLatitude()D" } ?: return@forEach
            if (latitude + 4 >= code.size || memberKey(code[latitude + 2]) != "$ANDROID_LOCATION->getLongitude()D") return@forEach
            val call = code[latitude + 4] as? FiveRegisterInstruction ?: return@forEach
            val target = code[latitude + 4].called() ?: return@forEach
            val lat = (code[latitude + 1] as? OneRegisterInstruction)?.registerA
            val lng = (code[latitude + 3] as? OneRegisterInstruction)?.registerA
            if (target.definingClass == builderType && target.parameterTypes.map { it.toString() } == listOf("D", "D") &&
                call.registerCount == 5 && call.registerD == lat && call.registerF == lng
            ) {
                setters += target.name
            }
        }
    }
    val setterName = setters.singleOrNull() ?: stuck("expected one latitude and longitude setter of $builderType, found $setters")
    val setter = builder.oneMethod("$setterName(DD)V") { it.name == setterName && it.returnType == "V" && it.parameters() == listOf("D", "D") }
    val writes = setter.code()
    val first = setter.implementation!!.registerCount - 4
    if (writes.map { it.opcode } != listOf(Opcode.IPUT_WIDE, Opcode.IPUT_WIDE, Opcode.RETURN_VOID) ||
        (writes[0] as TwoRegisterInstruction).registerA != first || (writes[1] as TwoRegisterInstruction).registerA != first + 2
    ) {
        stuck("unexpected code in ${setter.key()}")
    }
    val latitude = builder.requirePublicField(writes[0].field()!!)
    val longitude = builder.requirePublicField(writes[1].field()!!)
    // At the start every local register is free; iget-wide reaches registers up to 15.
    val registers = out.implementation!!.registerCount
    if (registers - 2 < 4 || registers > 16) stuck("${out.key()} has $registers registers")
    mutableMethodOf(out).addInstructions(
        0,
        """
            iget-wide v0, p1, $latitude
            iget-wide v2, p1, $longitude
            invoke-static { v0, v1, v2, v3 }, $STUCK_POSITION->arrow(DD)V
        """,
    )
    stuckLogger.info("Stuck position: arrow at ${out.key()}, latitude $latitude, longitude $longitude")
    return PositionBuilder(builderType, latitude, longitude)
}

// The last position Maps accepted: the pipeline's field that the start reads right after "integrator_activated" and skips
// when null. Its class copies the builder, which gives its latitude and longitude fields.
private fun BytecodePatchContext.hookLastPosition(engine: PositionEngine, builder: PositionBuilder) {
    val start = engine.start
    val code = start.code()
    val activated = code.indexOfFirst { it.string() == "integrator_activated" }
    val read = (activated + 1 until engine.restore).firstOrNull { code[it].opcode == Opcode.IGET_OBJECT && code[it].field()!!.definingClass == engine.pipeline.type }
        ?: stuck("no last position after \"integrator_activated\" in ${start.key()}")
    val register = (code[read] as TwoRegisterInstruction).registerA
    val test = code[read + 1]
    if (test.opcode != Opcode.IF_EQZ || (test as OneRegisterInstruction).registerA != register || read + 1 in jumpTargets(start, code)) {
        stuck("the last position at $read in ${start.key()} is not tested for null right after its read")
    }
    val position = classDefBy(code[read].field()!!.type)
    val copy = position.oneMethod("copy of ${builder.type}") { it.name == "<init>" && it.parameters() == listOf(builder.type) }.code()
    fun copied(field: String): String {
        val from = copy.indices.singleOrNull { copy[it].opcode == Opcode.IGET_WIDE && copy[it].field()!!.key() == field }
            ?: stuck("$field is not copied once to ${position.type}")
        val to = copy[from + 1]
        if (to.opcode != Opcode.IPUT_WIDE || to.field()!!.definingClass != position.type ||
            (to as TwoRegisterInstruction).registerA != (copy[from] as TwoRegisterInstruction).registerA
        ) {
            stuck("$field is not copied straight to ${position.type}")
        }
        return position.requirePublicField(to.field()!!)
    }
    addToExtension(
        "keepLast", "Z", 5,
        """
            if-eqz p0, :none
            check-cast p0, ${position.type}
            iget-wide v0, p0, ${copied(builder.latitude)}
            iget-wide v2, p0, ${copied(builder.longitude)}
            invoke-static { v0, v1, v2, v3 }, $STUCK_POSITION->keepFirst(DD)Z
            move-result v0
            return v0
            :none
            const-wide/high16 v0, 0x7ff8000000000000L
            invoke-static { v0, v1, v0, v1 }, $STUCK_POSITION->keepFirst(DD)Z
            move-result v0
            return v0
        """,
    )
    // Where the position is null the start skips to the route, so the register its non-null path writes first is free.
    val answer = (code[read + 2] as? TwoRegisterInstruction)?.takeIf { code[read + 2].opcode == Opcode.IGET_OBJECT && it.registerB == register }?.registerA
    val after = branches(start, code).getValue(read + 1)
    if (answer == null || answer == register || !unusedFrom(code, after, answer)) stuck("no free register at the last position in ${start.key()}")
    val mutable = mutableMethodOf(start)
    mutable.addInstructionsWithLabels(
        read + 1,
        """
            invoke-static/range { v$register .. v$register }, $STUCK_POSITION->keepLast($PIPELINE_OBJECT)Z
            move-result v$answer
            if-nez v$answer, :keep
            const/4 v$register, 0x0
        """,
        ExternalLabel("keep", mutable.implementation!!.instructions[read + 1]),
    )
    stuckLogger.info("Stuck position: last position ${code[read].field()!!.key()} at $read, saved position at ${engine.restore}")
}

// Whether no instruction from [from] to the end reads [register] before the code writes it. Only for code without a jump
// back; a write counts from its own place on, and one behind a jump over it does not end the search.
private fun unusedFrom(code: List<Instruction>, from: Int, register: Int): Boolean {
    for (i in from until code.size) {
        val instruction = code[i]
        val calls = instruction as? FiveRegisterInstruction
        val reads = when {
            calls != null -> register in listOf(calls.registerC, calls.registerD, calls.registerE, calls.registerF, calls.registerG).take(calls.registerCount)
            instruction.opcode == Opcode.IGET_OBJECT || instruction.opcode == Opcode.IGET_BOOLEAN -> (instruction as TwoRegisterInstruction).registerB == register
            instruction.opcode == Opcode.IPUT_BOOLEAN || instruction.opcode == Opcode.IPUT_OBJECT ->
                (instruction as TwoRegisterInstruction).let { it.registerA == register || it.registerB == register }
            instruction.opcode == Opcode.IF_EQZ || instruction.opcode == Opcode.IF_NEZ -> (instruction as OneRegisterInstruction).registerA == register
            instruction.opcode == Opcode.MOVE_RESULT || instruction.opcode == Opcode.MOVE_RESULT_OBJECT || instruction.opcode == Opcode.RETURN_VOID -> false
            instruction.opcode == Opcode.MOVE_RESULT_WIDE -> {
                val low = (instruction as OneRegisterInstruction).registerA
                if (register == low || register == low + 1) return true
                false
            }
            else -> return false
        }
        if (reads) return false
    }
    return true
}

// Right before the last call of the engine's start: true from skipSaved goes to the return after that call.
private fun BytecodePatchContext.hookSavedPosition(engine: PositionEngine) {
    val start = engine.start
    val code = start.code()
    if (engine.restore in jumpTargets(start, code)) stuck("a jump leads to the saved position's call in ${start.key()}")
    val call = code[engine.restore] as? FiveRegisterInstruction ?: stuck("unexpected saved position call in ${start.key()}")
    val used = listOf(call.registerC, call.registerD, call.registerE, call.registerF).toSet()
    if (call.registerCount != 4) stuck("unexpected saved position call in ${start.key()}")
    // Only the return follows the call, so any register the call does not use is free.
    val answer = (0 until start.implementation!!.registerCount - 1).first { it !in used }
    if (answer > 15) stuck("no free register in ${start.key()}")
    val mutable = mutableMethodOf(start)
    mutable.addInstructionsWithLabels(
        engine.restore,
        """
            invoke-static { }, $STUCK_POSITION->skipSaved()Z
            move-result v$answer
            if-nez v$answer, :skip
        """,
        ExternalLabel("skip", mutable.implementation!!.instructions.last()),
    )
}

// Adds a public static (Object) method made of Maps' own calls to the extension class.
private fun BytecodePatchContext.addToExtension(name: String, returnType: String, registers: Int, smali: String) {
    val extension = mutableClassDefBy(STUCK_POSITION)
    if (extension.methods.any { it.name == name }) stuck("$STUCK_POSITION already has $name")
    extension.methods.add(
        ImmutableMethod(
            STUCK_POSITION,
            name,
            listOf(ImmutableMethodParameter(PIPELINE_OBJECT, null, null)),
            returnType,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(registers),
        ).toMutable().apply { addInstructionsWithLabels(0, smali.trimIndent()) },
    )
}

// The empty stub [name] of the extension class, checked to hold only [opcodes].
private fun BytecodePatchContext.stub(name: String, returnType: String, opcodes: List<Opcode>) =
    mutableClassDefBy(STUCK_POSITION).methods.single { it.name == name && it.returnType == returnType && it.parameters() == listOf(PIPELINE_OBJECT) }
        .also { stub ->
            val code = stub.implementation!!.instructions.map { it.opcode }
            if (code != opcodes) stuck("$name is not the empty stub ($code)")
        }

// StuckPosition.restart and engineOff go on to restartMaps and engineOffMaps, which hold Maps' own calls.
private fun BytecodePatchContext.addRestart(engine: PositionEngine) {
    addToExtension(
        "restartMaps", "Z", 3,
        """
            check-cast p0, ${engine.pipeline.type}
            iget-boolean v0, p0, ${engine.stoppedFlag}
            if-nez v0, :no
            iget-boolean v0, p0, ${engine.activeFlag}
            if-eqz v0, :no
            invoke-virtual { p0 }, ${engine.modeSnaps}
            move-result v0
            if-eqz v0, :no
            iget-object v0, p0, ${engine.holderField}
            invoke-virtual { v0 }, ${engine.running}
            move-result v1
            if-eqz v1, :no
            invoke-virtual { v0 }, ${engine.delete}
            const/4 v1, 0x1
            iput v1, v0, ${engine.mode}
            iput-boolean v1, p0, ${engine.routeFlag}
            invoke-virtual { p0 }, ${engine.start.key()}
            const/4 v0, 0x1
            return v0
            :no
            const/4 v0, 0x0
            return v0
        """,
    )
    addToExtension(
        "engineOffMaps", "V", 3,
        """
            check-cast p0, ${engine.pipeline.type}
            iget-object v0, p0, ${engine.holderField}
            const/4 v1, 0x1
            iput v1, v0, ${engine.mode}
            return-void
        """,
    )
    val restart = stub("restart", "Z", listOf(Opcode.CONST_4, Opcode.RETURN))
    restart.removeInstructions(0, 2)
    restart.addInstructions(
        0,
        """
            invoke-static { p0 }, $STUCK_POSITION->restartMaps($PIPELINE_OBJECT)Z
            move-result p0
            return p0
        """.trimIndent(),
    )
    stub("engineOff", "V", listOf(Opcode.RETURN_VOID))
        .addInstructions(0, "invoke-static { p0 }, $STUCK_POSITION->engineOffMaps($PIPELINE_OBJECT)V")
}
