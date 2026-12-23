package app.tikkamasalla.stremio.introskip

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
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
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val MARKS = "Lapp/tikkamasalla/stremio/introskip/ComposeSeekMarks;"
private const val ANDROID_CANVAS = "Landroid/graphics/Canvas;"
private const val ANY = "Ljava/lang/Object;"

/** Compose's group key of Seekbar.kt's Segment(x, width): the same in TV 1.10.4 to 1.14.1 and phone 2.4.0 / 2.5.0. */
private const val SEGMENT_KEY = 793761161

private class MarksStub(name: String) : Fingerprint(definingClass = MARKS, name = name)

private val Method.code: List<Instruction> get() = implementation?.instructions?.toList().orEmpty()
private val Instruction.call get() = (this as? ReferenceInstruction)?.reference as? MethodReference
private val MethodReference.args get() = parameterTypes.map { it.toString() }

/** The only element that fits; anything else names what this version has differently. */
private fun <T> Iterable<T>.only(what: String, fits: (T) -> Boolean): T =
    filter(fits).let { it.singleOrNull() ?: throw IllegalStateException("${it.size} x $what ${it.take(3)}") }
private val ClassDef.ownFields get() = fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }

/**
 * Skip marks on the bar of the Compose players. The bar is Stremio's composable Seekbar (Seekbar.kt): a track as wide
 * as the bar and, as a separate box centred on the track, the knob, which an offset moves along it. The marks become
 * a drawBehind in front of that offset, so they are drawn from the unmoved knob box, in the bar's own pixels.
 *
 * Every Compose class is found by its shape, and everything is found before anything is changed: a version whose bar
 * or Compose differs throws here and keeps the stock bar. Extension side: ComposeSeekMarks.java.
 */
fun BytecodePatchContext.hookComposeSeekBar() {
    val all = mutableListOf<ClassDef>()
    classDefForEach { all += it }

    // Segment(x, width, composer, changed) draws one of Stremio's own ranges: offset, size, clip, colour, Box.
    val segment = all.flatMap { it.methods }.only("Segment") { m ->
        m.parameterTypes.size == 4 && m.code.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == SEGMENT_KEY }
    }
    val composer = segment.parameterTypes[2].toString()
    val box = segment.code.filter { it.opcode == Opcode.INVOKE_STATIC }.mapNotNull { it.call }
        .only("Box") { it.returnType == "V" && it.args.size == 3 && it.args[1] == composer && it.args[2] == "I" }
    val modifier = box.args[0]
    val offset = segment.code.mapNotNull { it.call }.first { it.returnType == modifier }
    val function = offset.args.last()
    val invoke = classDefBy(function).methods.only("invoke") {
        AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.returnType == ANY && it.parameterTypes.map { p -> p.toString() } == listOf(ANY)
    }
    val then = classDefBy(modifier).methods.only("then") {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == modifier && it.parameterTypes.map { p -> p.toString() } == listOf(modifier)
    }

    // The body of the bar is the only method that draws both of Stremio's ranges.
    val bodyClass = all.only("body of the bar") { c -> c.methods.any { m -> m.code.count { it.call == segment } == 2 } }
    val body = bodyClass.methods.single { m -> m.code.count { it.call == segment } == 2 }
    val bar = body.code
    val boxes = bar.indices.filter { bar[it].call == box }
    val knob = boxes.last()
    check((boxes[boxes.size - 2]..knob).any { bar[it].call == offset }) { "the last box of the bar is not the moving knob" }
    val knobRegister = (bar[knob] as FiveRegisterInstruction).registerC
    val knobModifier = (knob - 1 downTo knob - 3).first { bar[it].opcode == Opcode.MOVE_RESULT_OBJECT }
    check((bar[knobModifier] as OneRegisterInstruction).registerA == knobRegister) { "the modifier of the knob moved" }
    // val maxWidth = constraints.maxWidth.toFloat(), and further on (KNOB_SIZE / 2).toPx()
    val width = bar.indexOfFirst { it.opcode == Opcode.INT_TO_FLOAT }
    check(bar[width - 1].opcode == Opcode.MOVE_RESULT && bar[width - 2].call?.args == listOf("J")) { "the width of the bar moved" }
    val toPx = (width until knob).only("knob size in px") {
        bar[it].opcode == Opcode.INVOKE_INTERFACE && bar[it].call!!.let { c -> c.returnType == "F" && c.args == listOf("F") }
    }
    check(bar[toPx + 1].opcode == Opcode.MOVE_RESULT && toPx + 1 < knobModifier) { "the size of the knob moved" }

    // drawBehind: a node that calls its function with the draw scope and then draws the content, and the element that makes it.
    fun Method.drawsBehind() = code.size == 4 && code[0].opcode == Opcode.IGET_OBJECT && code[1].call.let { it?.definingClass == function && it.name == invoke.name } &&
        code[2].call.let { it?.definingClass == parameterTypes.singleOrNull()?.toString() && it?.args?.isEmpty() == true } && code[3].opcode == Opcode.RETURN_VOID
    val nodes = all.filter { c -> c.methods.any { it.drawsBehind() } }.associate { c -> c.type to c.methods.first { it.drawsBehind() }.parameterTypes.single().toString() }
    fun ClassDef.nodeMade() = methods.flatMap { it.code }.filter { it.opcode == Opcode.NEW_INSTANCE }
        .map { ((it as ReferenceInstruction).reference as TypeReference).type }.firstOrNull { it in nodes }
    val element = all.only("drawBehind") { c ->
        c.ownFields.singleOrNull()?.type == function && c.nodeMade() != null &&
            c.methods.any { it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } == listOf(function) }
    }
    val scope = nodes[element.nodeMade()]!!

    // From the draw scope to the Android canvas: scope, its CanvasDrawScope, that one's DrawParams, Compose's canvas, Android's.
    val canvases = all.filter { c -> c.superclass == ANY && c.ownFields.count { it.type == ANDROID_CANVAS } == 1 && c.interfaces.size == 1 }
    val params = all.only("DrawParams") { c ->
        val types = c.ownFields.map { it.type }
        types.size == 4 && "J" in types && types.any { t -> canvases.any { it.interfaces.single() == t } } && types.any { classDefByOrNull(it)?.superclass == "Ljava/lang/Enum;" }
    }
    val canvasInParams = params.ownFields.single { f -> canvases.any { it.interfaces.single() == f.type } }
    val direction = params.ownFields.single { classDefByOrNull(it.type)?.superclass == "Ljava/lang/Enum;" }
    val canvas = canvases.single { it.interfaces.single() == canvasInParams.type }
    val nativeCanvas = canvas.ownFields.single { it.type == ANDROID_CANVAS }
    val paramsInDraw = all.flatMap { it.ownFields }.only("DrawParams field") { it.type == params.type }
    val drawInScope = all.filter { it.type == scope || scope in it.interfaces }.flatMap { it.ownFields }.only("CanvasDrawScope field") { it.type == paramsInDraw.definingClass }

    // Found: open what the mod's own class has to reach.
    fun open(type: String) = mutableClassDefBy(type).apply { setAccessFlags(accessFlags or AccessFlags.PUBLIC.value) }
    listOf(function, modifier, element.type, canvas.type, params.type, paramsInDraw.definingClass, drawInScope.definingClass).forEach { open(it) }
    element.type.let { type -> mutableClassDefBy(type).methods.filter { it.name == "<init>" }.forEach { it.setAccessFlags(opened(it.accessFlags)) } }
    listOf(drawInScope, paramsInDraw, canvasInParams, direction, nativeCanvas).forEach { f ->
        mutableClassDefBy(f.definingClass).fields.single { it.name == f.name && it.type == f.type }.let { it.setAccessFlags(opened(it.accessFlags)) }
    }

    // Both get a register of their own (v0): the stub that chain replaces has none to spare.
    val marks = mutableClassDefBy(MARKS)
    fun write(name: String, flags: Int, parameters: List<String>, smali: String) {
        marks.methods.removeAll { it.name == name }
        marks.methods.add(
            ImmutableMethod(
                MARKS, name, parameters.map { ImmutableMethodParameter(it, null, null) }, ANY, flags, null, null, MutableMethodImplementation(3),
            ).toMutable().apply { addInstructions(0, smali.trimIndent()) },
        )
    }
    marks.interfaces.add(function)
    write(
        invoke.name, AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, listOf(ANY),
        """
            invoke-virtual {p0, p1}, $MARKS->draw($ANY)V
            const/4 v0, 0x0
            return-object v0
        """,
    )
    write(
        "chain", AccessFlags.STATIC.value, listOf(MARKS, ANY),
        """
            new-instance v0, ${element.type}
            invoke-direct {v0, p0}, ${element.type}-><init>($function)V
            check-cast p1, $modifier
            invoke-interface {v0, p1}, $modifier->${then.name}($modifier)$modifier
            move-result-object v0
            return-object v0
        """,
    )
    fun FieldReference.read() = "iget-object p0, p0, $definingClass->$name:$type\n"
    val toParams = "check-cast p0, ${drawInScope.definingClass}\n" + drawInScope.read() + paramsInDraw.read()
    MarksStub("canvas").method.addInstructions(
        0, toParams + canvasInParams.read() + "check-cast p0, ${canvas.type}\n" + nativeCanvas.read() + "return-object p0",
    )
    MarksStub("direction").method.addInstructions(0, toParams + direction.read() + "return-object p0")

    // The bar itself, from the end to the start so that no index moves.
    val target = mutableClassDefBy(bodyClass).methods.single { it.name == body.name && it.parameterTypes == body.parameterTypes && it.returnType == body.returnType }
    target.addInstructions(
        knobModifier + 1,
        """
            invoke-static/range {v$knobRegister .. v$knobRegister}, $MARKS->underKnob($ANY)$ANY
            move-result-object v$knobRegister
            check-cast v$knobRegister, $modifier
        """.trimIndent(),
    )
    fun report(index: Int, name: String) = (bar[index] as OneRegisterInstruction).registerA.let {
        target.addInstructions(index + 1, "invoke-static/range {v$it .. v$it}, $MARKS->$name(F)V")
    }
    report(toPx + 1, "knobHalf")
    report(width, "barWidth")
}

private fun opened(flags: Int) = flags and (AccessFlags.PRIVATE.value or AccessFlags.PROTECTED.value).inv() or AccessFlags.PUBLIC.value
