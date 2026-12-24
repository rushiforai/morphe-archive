package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Logger

// The battery on arrival after the app starts again during guidance, part of the BYD battery patch. During guidance Maps
// asks Google for the route's update about once a minute, with the battery now and the metres driven on the route; the
// answer holds the battery on arrival. A route taken up again after a restart is asked about before Maps has found the car
// on it: without the metres driven, so the answer takes the energy of the whole route off the battery (38% became 11% until the next
// update). The request goes through RouteUpdate first, which holds it until Maps has the place. Maps' request method
// already returns without a request while another is on its way. A held question is made due, so Maps asks again at the next
// location. A question with options (a road closure the driver reports) goes out once only and is never held.
//   120003.E: wpy.o(location, options) asks, wpy.p(location) asks when one is due (the clock - u >= t; o sets u as it
//   asks), wpx takes the answer, wjl is the guidance state (a() = metres on the route, -1 without a place).
// Required: a missing anchor, an ambiguity or an unknown layout fails the patch.

private const val ROUTE_UPDATE_CLASS = "Lapp/morphe/extension/mapsautomotive/patches/RouteUpdate;"
private const val UPDATE_ANSWER_TEXT = "Cannot process trip update because location is null"
private const val METERS_LABEL = "metersFromStart"
// Far below any clock: the next question is due, whatever the interval, and the subtraction does not overflow.
private const val LONG_AGO = "-0x4000000000000000L"
private val routeUpdateLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.RouteUpdateHooks")

private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun Instruction.method() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.field() = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun Method.code() = implementation?.instructions?.toList().orEmpty()

internal fun BytecodePatchContext.holdFirstRouteUpdate() {
    requireExtensionMethod(ROUTE_UPDATE_CLASS, "hold", listOf("Ljava/lang/Object;", "D"), "Z")

    // The class that takes the answer, and the one method that makes it: the request.
    val answers = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
        if (classDef.methods.any { method -> method.code().any { it.string() == UPDATE_ANSWER_TEXT } }) answers += classDef.type
    }
    val answer = answers.singleOrNull()
        ?: throw PatchException("Expected one class that takes a route update, found ${answers.joinToString()}")
    val requests = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type == answer || classDef.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
        requests += classDef.methods.filter { method ->
            method.code().any {
                it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as? TypeReference)?.type == answer
            }
        }
    }
    val request = requests.singleOrNull()
        ?: throw PatchException("Expected one route update request, found ${requests.joinToString()}")
    val code = request.code()
    if (request.returnType != "V" || AccessFlags.STATIC.isSet(request.accessFlags) || request.parameterTypes.size != 2 ||
        request.parameterTypes.any { !it.toString().startsWith("L") }
    ) {
        throw PatchException("Unexpected route update request $request")
    }

    // It starts with the guidance state and leaves without one: "state = state(); if (location == null || state == null) return".
    val state = code[0].method()
    val stateRegister = (code.getOrNull(1) as? OneRegisterInstruction)?.registerA
    if (code[0].opcode != Opcode.INVOKE_VIRTUAL || state == null || state.definingClass != request.definingClass ||
        state.parameterTypes.isNotEmpty() || code[1].opcode != Opcode.MOVE_RESULT_OBJECT
    ) {
        throw PatchException("$request does not start with the guidance state")
    }
    val check = code.indices.take(6).singleOrNull {
        code[it].opcode == Opcode.IF_EQZ && (code[it] as OneRegisterInstruction).registerA == stateRegister
    } ?: throw PatchException("$request does not check the guidance state at its start")
    if ((2 until check).any { code[it].opcode != Opcode.IF_EQZ }) throw PatchException("Unexpected start of $request")
    val hook = check + 1

    // The state: its text labels the metres, and the request's one double from it is made of them.
    val stateClass = classDefByOrNull(state.returnType)
        ?: throw PatchException("Missing guidance state ${state.returnType}")
    val text = stateClass.methods.singleOrNull { it.name == "toString" && it.parameterTypes.isEmpty() }?.code().orEmpty()
    val label = text.indices.singleOrNull { text[it].string() == METERS_LABEL }
        ?: throw PatchException("${stateClass.type} does not name $METERS_LABEL")
    val metersField = text.getOrNull(label - 1)?.takeIf { it.opcode == Opcode.IGET_WIDE }?.field()?.name
        ?: throw PatchException("$METERS_LABEL of ${stateClass.type} is not a field")
    val meters = code.filter { it.opcode == Opcode.INVOKE_VIRTUAL }.mapNotNull { it.method() }.filter {
        it.definingClass == stateClass.type && it.returnType == "D" && it.parameterTypes.isEmpty()
    }.distinctBy { it.name }.singleOrNull() ?: throw PatchException("$request does not send one distance of ${stateClass.type}")
    val metersCode = stateClass.methods.single { it.name == meters.name && it.parameterTypes.isEmpty() && it.returnType == "D" }.code()
    if (metersCode.none { it.opcode == Opcode.IGET_WIDE && it.field()?.name == metersField }) {
        throw PatchException("$meters does not read $METERS_LABEL")
    }

    // The route: what the answer's constructor gets with the asking object, read from the state.
    val parameters = classDefByOrNull(answer)!!.methods.single { it.name == "<init>" }.parameterTypes.map { it.toString() }
    val route = code.filter { it.opcode == Opcode.IGET_OBJECT && (it as TwoRegisterInstruction).registerB == stateRegister }
        .mapNotNull { it.field() }.filter { it.definingClass == stateClass.type && it.type in parameters }.distinctBy { it.name }
        .singleOrNull() ?: throw PatchException("$request does not read one route of ${stateClass.type} for $answer")

    // When it asked last: the one time the request stores on its object, read by the method that asks when one is due.
    val asked = code.filter { it.opcode == Opcode.IPUT_WIDE }.mapNotNull { it.field() }
        .filter { it.definingClass == request.definingClass && it.type == "J" }.distinctBy { it.name }.singleOrNull()
        ?: throw PatchException("$request does not store one time")
    val location = request.parameterTypes.first().toString()
    val due = classDefByOrNull(request.definingClass)!!.methods.filter { method ->
        method.parameterTypes.map { it.toString() } == listOf(location) && method.code().any { instruction ->
            instruction.method()?.let { it.definingClass == request.definingClass && it.name == request.name } == true
        }
    }
    val dueCode = due.singleOrNull()?.code()
        ?: throw PatchException("Expected one method asking when a route update is due, found ${due.joinToString()}")
    val read = dueCode.indices.singleOrNull { dueCode[it].opcode == Opcode.IGET_WIDE && dueCode[it].field()?.name == asked.name }
    if (read == null || dueCode.getOrNull(read + 1)?.opcode != Opcode.SUB_LONG_2ADDR ||
        (dueCode[read + 1] as TwoRegisterInstruction).registerB != (dueCode[read] as OneRegisterInstruction).registerA
    ) {
        throw PatchException("${due.single()} does not count from ${asked.name}")
    }

    // Three locals not written yet are free here: nothing before the hook sets them, and nothing branches back to it.
    // The parameters come last: this, the location (checked above for null) and the options.
    val locals = request.implementation!!.registerCount - 3
    if (locals > 15 || (code[check - 1] as OneRegisterInstruction).registerA != locals + 1) {
        throw PatchException("Unexpected registers in $request")
    }
    val free = (0 until minOf(locals, 16)).filter { it != stateRegister }
    val wide = free.lastOrNull { it - 1 in free }?.minus(1) ?: throw PatchException("No free register pair in $request")
    val single = free.firstOrNull { it != wide && it != wide + 1 } ?: throw PatchException("No free register in $request")
    if (stateRegister!! > 15) throw PatchException("The guidance state of $request is in v$stateRegister")

    val mutable = mutableMethodOf(request)
    mutable.addInstructionsWithLabels(
        hook,
        """
            if-nez v${locals + 2}, :morphe_ask
            iget-object v$single, v$stateRegister, ${route.definingClass}->${route.name}:${route.type}
            invoke-virtual { v$stateRegister }, ${meters.definingClass}->${meters.name}()D
            move-result-wide v$wide
            invoke-static { v$single, v$wide, v${wide + 1} }, $ROUTE_UPDATE_CLASS->hold(Ljava/lang/Object;D)Z
            move-result v$single
            if-eqz v$single, :morphe_ask
            const-wide/high16 v$wide, $LONG_AGO
            iput-wide v$wide, v$locals, ${asked.definingClass}->${asked.name}:J
            return-void
        """.trimIndent(),
        ExternalLabel("morphe_ask", mutable.implementation!!.instructions[hook]),
    )
    routeUpdateLogger.info(
        "Route update: $request at $hook, route ${route.name}:${route.type}, metres ${meters.name}()D of ${stateClass.type}, answer $answer, asked last ${asked.name}",
    )
}
