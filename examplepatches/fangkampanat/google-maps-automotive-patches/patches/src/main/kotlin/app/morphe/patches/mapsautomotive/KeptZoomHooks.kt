package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.logging.Logger

// Keeps the zoom set outside guidance until the recenter button, part of the zoom buttons patch (KeptZoom has the why).
// In 26.11.300005.E the camera outside guidance is a state (wrt: mode, zoom, tilt; its builder is wrs) that the
// controller oka holds in oiw.c and hands to the map in q().
// - ojx.d(zoom) takes each zoom the driver makes, with two fingers or the buttons, into the state: remembered there.
// - ojw.c(), as the map starts again, and oka.h(), as its screen is shown, hidden or recentered, put a state without a
//   zoom in. That state goes through a new method of oka first, which gives it the remembered zoom.
// - ftf.a() is the recenter button's tap (it runs oka.h() outside guidance): the zoom is forgotten first.
// - oka.q() tells KeptZoom the state in use, so a zoom Maps drops by itself is not brought back later. The start of
//   guidance (the speed limit source's flag, as in other patches) does the same.
// - A pinch or a drag that moves the map leaves the car: wst.kO() hears of the first finger down and the last one up, and
//   tells ojx.a() and ojx.h(); ojx.a() then calls oka.j(), which Maps also calls for a place of its own. wst.f() runs as
//   the map stops. wst gets two methods that read the middle of the map as kO() does, at the first finger down and there.
//   ojw.c() first hands on the state in use: when the map is still near the car, that state gets the camera that follows
//   the car and the zoom before it does.
// The classes are found by trace names and by what they do with each other. Every count must match.

private const val KEPT_ZOOM = "Lapp/morphe/extension/mapsautomotive/patches/KeptZoom;"
private const val KEEP_ZOOM_METHOD = "morpheKeepZoom"
private const val SEEN_ZOOM_METHOD = "morpheSeenZoom"
private const val RETURN_METHOD = "morpheReturnToCar"
private const val TOUCH_START_METHOD = "morpheTouchStarts"
private const val MAP_STOP_METHOD = "morpheMapStops"
private const val MODE_TRACE = "cameraMode"
private const val ZOOM_TRACE = "zoomOverride"
private const val FOLLOWING_MODE = "FOLLOWING"
private const val FREE_MODE = "FREE_MOVEMENT"
private const val MAP_TRACE = "FreeNavMapController:"
private const val RECENTER_TRACE = "Illegal call to popOverrideMyLocationHandler."
private const val RECENTER_BUTTON_TRACE = "CarRecenterButtonController"
private const val BOXED_FLOAT = "Ljava/lang/Float;"
private const val THING = "Ljava/lang/Object;"
private val keptZoomLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.KeptZoomHooks")

private fun noKeptZoom(message: String): Nothing = throw PatchException("Kept zoom: $message")
private fun Method.keptCode() = implementation?.instructions?.toList() ?: emptyList()
private fun Method.keptTypes() = parameterTypes.map { it.toString() }
private fun Method.isStatic() = AccessFlags.STATIC.isSet(accessFlags)
private fun Method.isAction() = !isStatic() && returnType == "V" && parameterTypes.isEmpty() && name != "<init>"
private fun Instruction.keptField() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.keptCall() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun FieldReference.smali() = "$definingClass->$name:$type"
private fun ClassDef.has(text: String, prefix: Boolean = false) = methods.any { method ->
    method.keptCode().any { instruction ->
        stringReferenceOf(instruction)?.string?.let { if (prefix) it.startsWith(text) else it == text } == true
    }
}

private fun <T> List<T>.one(what: String): T = singleOrNull() ?: noKeptZoom("expected one $what, found ${joinToString().ifEmpty { "none" }}")

internal fun BytecodePatchContext.keepZoom() {
    requireExtensionMethod(KEPT_ZOOM, "set", listOf("F"), "V")
    requireExtensionMethod(KEPT_ZOOM, "forget", emptyList(), "V")
    requireExtensionMethod(KEPT_ZOOM, "guidance", listOf("Z"), "V")
    requireExtensionMethod(KEPT_ZOOM, "touchStarts", listOf(THING, "F"), "V")
    requireExtensionMethod(KEPT_ZOOM, "touchEnds", emptyList(), "V")
    requireExtensionMethod(KEPT_ZOOM, "touchDone", emptyList(), "V")
    requireExtensionMethod(KEPT_ZOOM, "leaves", emptyList(), "V")
    requireExtensionMethod(KEPT_ZOOM, "place", emptyList(), THING)
    requireExtensionMethod(KEPT_ZOOM, "stops", listOf("F", "F"), "V")
    requireExtensionMethod(KEPT_ZOOM, "returns", listOf(THING), BOXED_FLOAT)
    requireExtensionMethod(KEPT_ZOOM, "following", emptyList(), THING)
    requireExtensionMethod(KEPT_ZOOM, "kept", listOf(THING, THING, THING), BOXED_FLOAT)
    requireExtensionMethod(KEPT_ZOOM, "seen", listOf(THING, THING, BOXED_FLOAT), "V")

    val states = mutableListOf<ClassDef>()
    val maps = mutableListOf<ClassDef>()
    val handlers = mutableListOf<ClassDef>()
    val buttons = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        if (classDef.has(ZOOM_TRACE)) states += classDef
        if (classDef.has(MAP_TRACE)) maps += classDef
        if (classDef.has(RECENTER_TRACE, prefix = true)) handlers += classDef
        if (classDef.has(RECENTER_BUTTON_TRACE)) buttons += classDef
    }

    // The camera state: its mode and zoom are the values after their names in its text. The builder copies it.
    val state = states.one("camera state")
    val mode = named(state, MODE_TRACE)
    val zoom = named(state, ZOOM_TRACE)
    if (zoom.type != BOXED_FLOAT) noKeptZoom("${zoom.smali()} is no zoom")
    val modes = classDefByOrNull(mode.type)
    if (modes?.superclass != "Ljava/lang/Enum;" || !modes.has(FOLLOWING_MODE) || !modes.has(FREE_MODE)) noKeptZoom("${mode.type} is not the camera mode")
    val toBuilder = state.methods.filter { method ->
        !method.isStatic() && method.parameterTypes.isEmpty() && classDefByOrNull(method.returnType)?.methods?.any {
            it.name == "<init>" && it.keptTypes() == listOf(state.type)
        } == true
    }.one("builder of ${state.type}")
    val builder = classDefByOrNull(toBuilder.returnType)!!
    val copy = builder.methods.single { it.name == "<init>" && it.keptTypes() == listOf(state.type) }.keptCode()
    fun copied(field: FieldReference) = copy.indices.filter { copy[it].opcode == Opcode.IGET_OBJECT && copy[it].keptField()?.smali() == field.smali() }
        .map { index -> copy.getOrNull(index + 1)?.takeIf { it.opcode == Opcode.IPUT_OBJECT }?.keptField()?.takeIf { it.definingClass == builder.type && it.type == field.type } }
        .one("copy of ${field.smali()}") ?: noKeptZoom("${builder.type} does not copy ${field.smali()}")
    val builderZoom = copied(zoom)
    val builderMode = copied(mode)
    val build = builder.methods.filter { !it.isStatic() && it.parameterTypes.isEmpty() && it.returnType == state.type }.one("build method in ${builder.type}")
    val clear = builder.methods.filter { method ->
        val code = method.keptCode()
        method.isAction() && code.map { it.opcode } == listOf(Opcode.CONST_4, Opcode.IPUT_OBJECT, Opcode.RETURN_VOID) &&
            code[1].keptField()?.smali() == builderZoom.smali()
    }.one("method of ${builder.type} that clears the zoom")

    // The controller: the class the map's controller holds that can go back to a state it keeps without a zoom.
    val map = maps.one("map controller")
    data class Reset(val method: Method, val index: Int, val target: FieldReference)
    val reset = map.fields.map { it.type }.distinct().mapNotNull { classDefByOrNull(it) }.flatMap { held ->
        held.methods.filter { it.isAction() }.flatMap { method ->
            val code = method.keptCode()
            code.indices.filter { index ->
                val read = code[index].takeIf { it.opcode == Opcode.IGET_OBJECT }?.keptField()
                val write = code.getOrNull(index + 1)?.takeIf { it.opcode == Opcode.IPUT_OBJECT }
                read?.type == state.type && read.definingClass == held.type && write?.keptField()?.type == state.type &&
                    (write as TwoRegisterInstruction).registerA == (code[index] as TwoRegisterInstruction).registerA
            }.map { Reset(method, it + 1, code[it + 1].keptField()!!) }
        }
    }.one("return to the car")
    val controller = reset.method.definingClass
    val resetCode = reset.method.keptCode()
    val push = resetCode.drop(reset.index + 1).firstOrNull()?.takeIf { it.opcode == Opcode.INVOKE_VIRTUAL }?.keptCall()
        ?.takeIf { it.definingClass == controller && it.parameterTypes.isEmpty() && it.returnType == "Z" }
        ?: noKeptZoom("${reset.method} does not hand its state on")
    // The controller's field with the object that holds the state in use.
    val holder = resetCode.mapNotNull { instruction ->
        instruction.takeIf { it.opcode == Opcode.IGET_OBJECT }?.keptField()?.takeIf { it.type == reset.target.definingClass }
    }.distinctBy { it.smali() }.one("holder of ${reset.target.smali()} in $controller")

    // The start of the map, and the listener for the driver's zoom.
    val starts = mutableListOf<Method>()
    val listeners = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type == controller || classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        val held = classDef.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }.map { it.type }
        if (controller in held) {
            starts += classDef.methods.filter { method ->
                method.isAction() && method.keptCode().any { it.keptCall()?.let { call -> call.definingClass == builder.type && call.name == clear.name && call.parameterTypes.isEmpty() } == true }
            }
        }
        if (map.type in held) {
            listeners += classDef.methods.filter { method ->
                !method.isStatic() && method.returnType == "V" && method.keptTypes() == listOf("F") &&
                    method.keptCode().any { it.opcode == Opcode.IPUT_OBJECT && it.keptField()?.smali() == builderZoom.smali() }
            }
        }
    }
    val start = starts.one("start of the map")
    val startCode = start.keptCode()
    val startIndex = startCode.indices.filter {
        startCode[it].opcode == Opcode.IPUT_OBJECT && startCode[it].keptField()?.smali() == reset.target.smali()
    }.one("state put in by $start")
    // The controller's register there: the one that takes the state a moment before.
    val startSet = startCode[startIndex - 1].takeIf { it.opcode == Opcode.INVOKE_VIRTUAL }
        ?.takeIf { it.keptCall()?.definingClass == controller && it.keptCall()!!.parameterTypes.map { type -> type.toString() } == listOf(state.type) }
        as? FiveRegisterInstruction
        ?: noKeptZoom("unexpected code before the state in $start")
    val startState = (startCode[startIndex] as OneRegisterInstruction).registerA
    if (startSet.registerD != startState) noKeptZoom("$start puts in another state")
    // Before that it hands on the state in use.
    val handOn = startCode.indices.filter {
        startCode[it].opcode == Opcode.INVOKE_VIRTUAL && startCode[it].keptCall()?.let { call ->
            call.definingClass == controller && call.name == push.name && call.parameterTypes.isEmpty() && call.returnType == "Z"
        } == true
    }.one("hand-over in $start")
    val handOnSelf = (startCode[handOn] as FiveRegisterInstruction).registerC
    if (handOn > startIndex || handOnSelf != startSet.registerC) noKeptZoom("$start hands its state on elsewhere")
    if (handOn in jumpTargets(start, startCode)) noKeptZoom("a jump leads to the hand-over in $start")
    val listener = listeners.one("listener for the driver's zoom")

    // The same listener hears of touches, through an interface that one method calls: the end, then done, which also follows
    // each start.
    val touchClass = classDefByOrNull(listener.definingClass)!!
    val touches = touchClass.interfaces.one("interface of ${touchClass.type}")
    val ends = touchClass.methods.filter { !it.isStatic() && it.returnType == "V" && it.keptTypes() == listOf("Z") }.one("end of a touch in ${touchClass.type}")
    fun MethodReference.isTouch(name: String?, types: List<String>) = definingClass == touches && (name == null || this.name == name) &&
        returnType == "V" && parameterTypes.map { it.toString() } == types
    val callers = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        callers += classDef.methods.filter { method -> method.keptCode().any { it.keptCall()?.isTouch(ends.name, listOf("Z")) == true } }
    }
    val touchMethod = callers.one("caller of ${touches}->${ends.name}(Z)V")
    val touch = touchMethod.keptCode()
    val doneCall = touch.indices.filter { touch[it].keptCall()?.isTouch(null, emptyList()) == true }.one("end of the touch code")
    if (doneCall < touch.indexOfFirst { it.keptCall()?.isTouch(ends.name, listOf("Z")) == true }) noKeptZoom("the touch code ends before the touch")
    val done = touchClass.methods.filter { it.isAction() && it.name == touch[doneCall].keptCall()!!.name }.one("end of the touch code in ${touchClass.type}")
    val leave = ends.keptCode().mapNotNull { it.keptCall() }.filter { it.definingClass == controller && it.parameterTypes.isEmpty() && it.returnType == "V" }
        .distinctBy { it.name }.one("way to leave the car in $ends")
    val leaving = classDefByOrNull(controller)!!.methods.single { it.isAction() && it.name == leave.name }
    if (leaving.keptCode().none { it.opcode == Opcode.SGET_OBJECT && it.keptField()?.type == mode.type }) noKeptZoom("$leaving sets no camera mode")
    val camera = cameraReader(touchMethod, touch)
    // The class of that method has two methods for the start and the end of the map, with the same type; only the start makes objects.
    val touchCaller = classDefByOrNull(touchMethod.definingClass)!!
    val stop = touchCaller.methods.filter { !it.isStatic() && it.returnType == "V" && it.name != "<init>" && it.parameterTypes.size == 1 }
        .groupBy { it.keptTypes() }.values.filter { it.size == 2 }.one("start and end in ${touchCaller.type}")
        .filter { method -> method.keptCode().none { it.opcode == Opcode.NEW_INSTANCE } }.one("end of the map in ${touchCaller.type}")

    // The recenter button gets the handler whose own method runs the handler on top.
    val handler = handlers.one("recenter handler")
    val tap = handler.methods.filter { method ->
        method.isAction() && method.keptCode().any { instruction ->
            instruction.opcode == Opcode.INVOKE_INTERFACE && instruction.keptCall()?.let {
                it.definingClass in handler.interfaces && it.name == method.name && it.parameterTypes.isEmpty() && it.returnType == "V"
            } == true
        }
    }.one("recenter tap in ${handler.type}")
    val button = buttons.one("recenter button")
    if (button.methods.none { method -> method.name == "<init>" && method.keptTypes().any { it in handler.interfaces } }) {
        noKeptZoom("${button.type} does not take ${handler.interfaces}")
    }

    val resetState = (resetCode[reset.index] as OneRegisterInstruction).registerA
    val self = reset.method.implementation!!.registerCount - 1
    if (resetCode.any { it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == self }) noKeptZoom("${reset.method} reuses its own register")
    if (reset.index in jumpTargets(reset.method, resetCode)) noKeptZoom("a jump leads to the state in ${reset.method}")
    if (startIndex in jumpTargets(start, startCode)) noKeptZoom("a jump leads to the state in $start")
    if (listOf(resetState, self, startState, startSet.registerC).any { it > 15 }) noKeptZoom("registers above 15")

    val keep = "$controller->$KEEP_ZOOM_METHOD(${state.type})${state.type}"
    // From the last place to the first, so that the indices stay right.
    mutableMethodOf(start).addInstructions(
        startIndex,
        """
            invoke-virtual { v${startSet.registerC}, v$startState }, $keep
            move-result-object v$startState
        """.trimIndent(),
    )
    mutableMethodOf(start).addInstruction(handOn, "invoke-virtual/range { v$handOnSelf .. v$handOnSelf }, $controller->$RETURN_METHOD()V")
    mutableMethodOf(reset.method).addInstructions(
        reset.index,
        """
            invoke-virtual { v$self, v$resetState }, $keep
            move-result-object v$resetState
        """.trimIndent(),
    )
    val pushed = classDefByOrNull(controller)!!.methods.single { it.name == push.name && it.parameterTypes.isEmpty() && it.returnType == "Z" }
    mutableMethodOf(pushed).addInstruction(0, "invoke-virtual/range { p0 .. p0 }, $controller->$SEEN_ZOOM_METHOD()V")
    mutableMethodOf(listener).addInstruction(0, "invoke-static/range { p1 .. p1 }, $KEPT_ZOOM->set(F)V")
    mutableMethodOf(leaving).addInstruction(0, "invoke-static { }, $KEPT_ZOOM->leaves()V")
    mutableMethodOf(touchMethod).addInstruction(camera.touchStart, "invoke-virtual/range { p0 .. p0 }, ${touchCaller.type}->$TOUCH_START_METHOD()V")
    mutableMethodOf(stop).addInstruction(0, "invoke-virtual/range { p0 .. p0 }, ${touchCaller.type}->$MAP_STOP_METHOD()V")
    mutableMethodOf(ends).addInstruction(0, "invoke-static { }, $KEPT_ZOOM->touchEnds()V")
    mutableMethodOf(done).addInstruction(0, "invoke-static { }, $KEPT_ZOOM->touchDone()V")
    mutableMethodOf(tap).addInstruction(0, "invoke-static { }, $KEPT_ZOOM->forget()V")
    hookGuidanceFlag(speedLimitSourceType(), "$KEPT_ZOOM->guidance(Z)V")

    val added = mutableClassDefBy(controller).methods
    added.add(
        keptMethod(
            controller, KEEP_ZOOM_METHOD, listOf(state.type), state.type, 4,
            """
                iget-object v0, p0, ${holder.smali()}
                iget-object v0, v0, ${reset.target.smali()}
                if-eqz v0, :none
                iget-object v0, v0, ${mode.smali()}
                :none
                iget-object v1, p1, ${mode.smali()}
                invoke-static { p0, v0, v1 }, $KEPT_ZOOM->kept($THING$THING$THING)$BOXED_FLOAT
                move-result-object v0
                if-eqz v0, :same
                invoke-virtual { p1 }, ${state.type}->${toBuilder.name}()${builder.type}
                move-result-object v1
                iput-object v0, v1, ${builderZoom.smali()}
                invoke-virtual { v1 }, ${builder.type}->${build.name}()${state.type}
                move-result-object p1
                :same
                return-object p1
            """,
        ),
    )
    added.add(
        keptMethod(
            controller, SEEN_ZOOM_METHOD, emptyList(), "V", 3,
            """
                iget-object v0, p0, ${holder.smali()}
                iget-object v0, v0, ${reset.target.smali()}
                if-eqz v0, :none
                iget-object v1, v0, ${mode.smali()}
                iget-object v0, v0, ${zoom.smali()}
                invoke-static { p0, v1, v0 }, $KEPT_ZOOM->seen($THING$THING$BOXED_FLOAT)V
                :none
                return-void
            """,
        ),
    )
    added.add(
        keptMethod(
            controller, RETURN_METHOD, emptyList(), "V", 4,
            """
                iget-object v0, p0, ${holder.smali()}
                iget-object v1, v0, ${reset.target.smali()}
                if-eqz v1, :none
                iget-object v2, v1, ${mode.smali()}
                invoke-static { v2 }, $KEPT_ZOOM->returns($THING)$BOXED_FLOAT
                move-result-object v2
                if-eqz v2, :none
                invoke-virtual { v1 }, ${state.type}->${toBuilder.name}()${builder.type}
                move-result-object v1
                iput-object v2, v1, ${builderZoom.smali()}
                invoke-static { }, $KEPT_ZOOM->following()$THING
                move-result-object v2
                check-cast v2, ${mode.type}
                iput-object v2, v1, ${builderMode.smali()}
                invoke-virtual { v1 }, ${builder.type}->${build.name}()${state.type}
                move-result-object v1
                iput-object v1, v0, ${reset.target.smali()}
                :none
                return-void
            """,
        ),
    )
    mutableClassDefBy(touchCaller.type).methods.apply {
        add(
            keptMethod(
                touchCaller.type, TOUCH_START_METHOD, emptyList(), "V", 5,
                """
                    ${camera.read}
                    invoke-static { v1, v2 }, $KEPT_ZOOM->touchStarts(${THING}F)V
                    return-void
                """,
            ),
        )
        add(
            keptMethod(
                touchCaller.type, MAP_STOP_METHOD, emptyList(), "V", 6,
                """
                    invoke-static { }, $KEPT_ZOOM->place()$THING
                    move-result-object v4
                    if-eqz v4, :none
                    ${camera.read}
                    check-cast v4, ${camera.point}
                    invoke-virtual { v4, v1 }, ${camera.distance}
                    move-result v3
                    invoke-static { v3, v2 }, $KEPT_ZOOM->stops(FF)V
                    :none
                    return-void
                """,
            ),
        )
    }
    keptZoomLogger.info("Kept zoom: state ${state.type}, controller $controller, start $start, back to the car ${reset.method}, zoom $listener, touch $touchMethod, $ends and $done, leaves with $leaving, end $stop, recenter $tap")
}

/**
 * How a method reads the middle of the map. [read] puts it in v1, a [point], and Maps' units in a dp there in v2; it uses v0
 * to v3. [distance] is the call for the units between two points. [touchStart] is the place in the method where the first
 * finger is down.
 */
private class CameraReader(val read: String, val point: String, val distance: String, val touchStart: Int)

/**
 * From [method], which keeps the middle of the map at the first finger down and works out how far it is from there at the
 * last one up: middle = make(manager.camera().place), dp = distance / unitsInAPixel(manager.view()) / view.density().
 */
private fun cameraReader(method: Method, code: List<Instruction>): CameraReader {
    fun calls(opcode: Opcode) = code.filter { it.opcode == opcode }.map { it.keptCall()!! }.distinctBy { it.toString() }
    fun MethodReference.types() = parameterTypes.map { it.toString() }
    val distance = calls(Opcode.INVOKE_VIRTUAL).filter { it.returnType == "F" && it.types() == listOf(it.definingClass) }.one("distance in $method")
    val point = distance.definingClass
    val make = calls(Opcode.INVOKE_STATIC).filter { it.returnType == point && it.parameterTypes.size == 1 }.one("place in $method")
    val place = code.filter { it.opcode == Opcode.IGET_OBJECT }.mapNotNull { it.keptField() }.filter { it.type == make.types().single() }
        .distinctBy { it.smali() }.one("middle of the map in $method")
    val camera = calls(Opcode.INVOKE_INTERFACE).filter { it.returnType == place.definingClass && it.parameterTypes.isEmpty() }.one("camera in $method")
    val manager = code.filter { it.opcode == Opcode.IGET_OBJECT }.mapNotNull { it.keptField() }
        .filter { it.type == camera.definingClass && it.definingClass == method.definingClass }.distinctBy { it.smali() }.one("camera's owner in $method")
    val units = calls(Opcode.INVOKE_STATIC).filter { it.returnType == "F" && it.types().singleOrNull()?.startsWith("L") == true }.one("size of a pixel in $method")
    val view = calls(Opcode.INVOKE_INTERFACE).filter { it.returnType == units.types().single() && it.definingClass == camera.definingClass && it.parameterTypes.isEmpty() }
        .one("view in $method")
    val density = calls(Opcode.INVOKE_INTERFACE).filter { it.returnType == "F" && it.definingClass == view.returnType && it.parameterTypes.isEmpty() }
        .one("density in $method")
    // Both divide the distance, which is then compared with 40 dp.
    code.indices.filter { index ->
        (code[index] as? NarrowLiteralInstruction)?.narrowLiteral == 40f.toRawBits() && index > 1 &&
            code[index - 1].opcode == Opcode.DIV_FLOAT_2ADDR && code[index - 2].opcode == Opcode.DIV_FLOAT_2ADDR &&
            (code[index - 1] as TwoRegisterInstruction).registerA == (code[index - 2] as TwoRegisterInstruction).registerA
    }.one("distance in dp in $method")
    val touchStart = code.indices.filter { index ->
        code[index].opcode == Opcode.INVOKE_STATIC && code[index].keptCall()?.toString() == make.toString() &&
            code.getOrNull(index + 2)?.takeIf { it.opcode == Opcode.IPUT_OBJECT }?.keptField()?.definingClass == method.definingClass
    }.one("first finger down in $method")
    if (touchStart in jumpTargets(method, code)) noKeptZoom("a jump leads to the first finger down in $method")
    return CameraReader(
        """
            iget-object v0, p0, ${manager.smali()}
            invoke-interface { v0 }, $camera
            move-result-object v1
            iget-object v1, v1, ${place.smali()}
            invoke-static { v1 }, $make
            move-result-object v1
            invoke-interface { v0 }, $view
            move-result-object v2
            invoke-interface { v2 }, $density
            move-result v3
            invoke-static { v2 }, $units
            move-result v2
            mul-float/2addr v2, v3
        """.trimIndent(),
        point, distance.toString(), touchStart,
    )
}

/** The field of [state] whose value follows the name [text] in the state's text. */
private fun named(state: ClassDef, text: String): FieldReference = state.methods.flatMap { method ->
    val code = method.keptCode()
    code.indices.filter { stringReferenceOf(code[it])?.string == text }.map { index ->
        code.getOrNull(index + 1)?.takeIf { it.opcode == Opcode.IGET_OBJECT }?.keptField()?.takeIf { it.definingClass == state.type }
    }
}.one("value of $text in ${state.type}") ?: noKeptZoom("no value after $text in ${state.type}")

private fun keptMethod(type: String, name: String, parameters: List<String>, returns: String, registers: Int, code: String): MutableMethod =
    ImmutableMethod(
        type, name, parameters.map { ImmutableMethodParameter(it, null, null) }, returns,
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null, MutableMethodImplementation(registers),
    ).toMutable().apply { addInstructionsWithLabels(0, code.trimIndent()) }
