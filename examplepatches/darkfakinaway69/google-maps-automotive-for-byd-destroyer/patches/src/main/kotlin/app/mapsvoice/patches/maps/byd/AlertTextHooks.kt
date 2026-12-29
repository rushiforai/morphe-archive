package app.mapsvoice.patches.maps.byd

import app.mapsvoice.patches.maps.fieldRef
import app.mapsvoice.patches.maps.methodRef
import app.mapsvoice.patches.maps.stringRef
import app.mapsvoice.patches.maps.isMapsCode
import app.mapsvoice.patches.maps.mutable
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.logging.Logger

// The low-battery alert on a route ("Arriving with 6% battery", with "Add charging stop"; owner's photo, 2026-12-21).
// Its texts come from Google's server, so they don't pass through BatteryOnArrivalInfo. The alert's prompt is the one
// class whose constructor loads the "Add charging stop" button text (WAYPOINT_ALERT_PROMPT_FIND_EV_STATIONS); at the end
// of that constructor, every text it stored (CharSequence fields: the title and the line under it) passes through
// HybridBattery.alertText, which changes only a text with a percentage, in Hybrid.
//
// On a hybrid whose fuel doesn't last (owner, 2026-12-28) the same alert is about the fuel: its title and line (the first text it
// stores and the others), what the voice reads (its own method without parameters reading the server's text), its button ("Gas
// stations" instead of "Add charging stop") and what that searches. Which alert it is, is in the server's own message: 5 is out of
// range, 6 low battery on arrival (Google's numbers for them, the same in every version).

private const val CHAR_SEQUENCE = "Ljava/lang/CharSequence;"
private const val BUTTON = "WAYPOINT_ALERT_PROMPT_FIND_EV_STATIONS"
private const val STRING = "Ljava/lang/String;"
private const val CHARGING_STATION = "CAR_SEARCH_CATEGORY_CHARGING_STATION"
private const val FUEL = "GAS_STATIONS"
private const val FUEL_SEARCH = "mapsvoiceFuelSearch"
private val logger = Logger.getLogger("app.mapsvoice.patches.maps.byd.AlertTextHooks")

internal fun passAlertTexts(hybrid: String) {
    val id = resourceId(ResourceType.STRING, BUTTON).toInt()
    val found = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (!isMapsCode(classDef.type)) return@classDefForEach
        val ctor = classDef.methods.filter { it.name == "<init>" }
        if (ctor.any { m -> m.implementation?.instructions?.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == id } == true }) {
            found += classDef
        }
    }
    val classDef = found.singleOrNull() ?: throw PatchException("Expected one prompt loading $BUTTON in its constructor, found ${found.map { it.type }}")
    val method = classDef.methods.filter { it.name == "<init>" }.singleOrNull()
        ?: throw PatchException("${classDef.type} has more than one constructor")
    val instructions = method.implementation!!.instructions.toList()
    // The texts it stores on itself: iput-object into CharSequence fields (its prompt's title and line under it).
    val fields = instructions.filter { it.opcode == Opcode.IPUT_OBJECT }
        .mapNotNull { it.fieldRef() }.filter { it.type == CHAR_SEQUENCE }
        .distinctBy { "${it.definingClass}->${it.name}" }
    if (fields.isEmpty()) throw PatchException("${classDef.type}'s constructor stores no text")
    if (method.implementation!!.registerCount < 1) throw PatchException("${classDef.type}'s constructor has no register")
    val returns = instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
    if (returns.isEmpty()) throw PatchException("${classDef.type}'s constructor has no return")
    // p0 is the last register; iget/iput reach v0-v15 only, so p0 must be one of them, or it is copied to v1 first.
    val registers = method.implementation!!.registerCount
    val parameterRegisters = method.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 } + 1
    val self = registers - parameterRegisters
    if (registers - parameterRegisters < 2) throw PatchException("${classDef.type}'s constructor has too few local registers")
    val (message, kind) = serverMessage(classDef)
    speakFuel(classDef, message.type, hybrid)
    searchFuel(instructions, hybrid)
    val m = mutable(classDef, method)
    val code = buildString {
        // At a return the locals are dead: v1 holds this, v0 the text.
        append("move-object/from16 v1, p0\n")
        append("iget-object v0, v1, $message\n")
        append("iget v0, v0, $kind\n")
        append("invoke-static { v0 }, $hybrid->newAlert(I)V\n")
        fields.forEachIndexed { i, f: FieldReference ->
            append("iget-object v0, v1, $f\n")
            append("invoke-static { v0 }, $hybrid->${if (i == 0) "alertTitle" else "alertLine"}($CHAR_SEQUENCE)$CHAR_SEQUENCE\n")
            append("move-result-object v0\n")
            append("iput-object v0, v1, $f\n")
        }
    }
    returns.reversed().forEach { m.addInstructionsAtControlFlowLabel(it, code) }
    // The button's text, where its id is loaded.
    instructions.withIndex().filter { (it.value as? NarrowLiteralInstruction)?.narrowLiteral == id }.reversed().forEach { (at, i) ->
        val v = (i as OneRegisterInstruction).registerA
        m.addInstructions(at + 1, "invoke-static/range { v$v .. v$v }, $hybrid->alertButton(I)I\nmove-result v$v")
    }
    logger.info("Alert texts: ${classDef.type} (${fields.size} texts, this in v$self)")
}

/** The prompt's field with the server's message, and the message's number for the kind of alert: the one the alert controller asks first. */
private fun serverMessage(prompt: ClassDef): Pair<Reference, FieldReference> {
    val controller = mapsClassNaming("WaypointAlertController.onNavigationUiStateChanged")
    val question = controller.methods.filter {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "Z" && it.parameterTypes.size == 1
    }.singleOrNull() ?: throw PatchException("Expected one question about an alert in ${controller.type}")
    val message = question.parameterTypes.first().toString()
    val kind = question.code().firstNotNullOfOrNull { i -> i.fieldRef()?.takeIf { i.opcode == Opcode.IGET && it.definingClass == message && it.type == "I" } }
        ?: throw PatchException("$question reads no kind of alert")
    val field = prompt.fields.filter { it.type == message }.singleOrNull() ?: throw PatchException("Expected one $message in ${prompt.type}")
    return Reference("${prompt.type}->${field.name}:$message", message) to kind
}

private class Reference(private val reference: String, val type: String) {
    override fun toString() = reference
}

/** What the voice reads: the prompt's one method without parameters that returns something made from the server's text. */
private fun speakFuel(prompt: ClassDef, message: String, hybrid: String) {
    fun reads(m: Method) = m.code().withIndex().filter { (_, i) ->
        i.opcode == Opcode.IGET_OBJECT && i.fieldRef()?.let { it.definingClass == message && it.type == STRING } == true
    }
    val says = prompt.methods.filter { it.name != "<init>" && it.parameterTypes.isEmpty() && it.returnType.startsWith("L") && reads(it).isNotEmpty() }
        .singleOrNull() ?: throw PatchException("Expected one spoken text in ${prompt.type}")
    val (at, read) = reads(says).singleOrNull() ?: throw PatchException("$says reads more than one text")
    val v = (read as OneRegisterInstruction).registerA
    mutable(prompt, says).addInstructions(
        at + 1,
        "invoke-static/range { v$v .. v$v }, $hybrid->alertSpoken($STRING)$STRING\nmove-result-object v$v",
    )
}

/**
 * The button's search. Its listener (created in the prompt's constructor) asks Maps for "a search for charging stations" (the one method loading
 * those words that makes a search from a number and a log tag), sets nothing more and starts it: in between, a method added to the listener makes it
 * a search for fuel, with the same three things (words, title, kind of place).
 */
private fun searchFuel(prompt: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>, hybrid: String) {
    val id = resourceId(ResourceType.STRING, CHARGING_STATION).toInt()
    val searches = mutableListOf<Method>()
    classDefForEach { c ->
        if (!isMapsCode(c.type)) return@classDefForEach
        c.methods.filter { m ->
            m.parameterTypes.size == 2 && m.parameterTypes[0].toString() == "Ljava/lang/Integer;" && m.returnType.startsWith("L") &&
                m.code().any { (it as? NarrowLiteralInstruction)?.narrowLiteral == id }
        }.forEach { searches += it }
    }
    val search = searches.singleOrNull() ?: throw PatchException("Expected one search for $CHARGING_STATION, found $searches")
    val made = search.returnType
    // Of the lists of places Maps has, the one whose field the search sets.
    val set = search.code().filter { it.opcode == Opcode.IPUT_OBJECT }.mapNotNull { it.fieldRef() }.filter { it.definingClass == made }.map { it.type }.toSet()
    val lists = mutableListOf<ClassDef>()
    classDefForEach { c ->
        if (c.type in set && c.superclass == "Ljava/lang/Enum;" && c.methods.any { m -> m.name == "<clinit>" && m.code().any { it.stringRef() == FUEL } }) lists += c
    }
    val kinds = lists.singleOrNull() ?: throw PatchException("Expected one list of places in $made, found ${lists.map { it.type }}")
    val clinit = kinds.methods.single { it.name == "<clinit>" }.code()
    val fuel = clinit.drop(clinit.indexOfFirst { it.stringRef() == FUEL }).firstNotNullOfOrNull { i ->
        i.fieldRef()?.takeIf { i.opcode == Opcode.SPUT_OBJECT && it.type == kinds.type }
    } ?: throw PatchException("No $FUEL in ${kinds.type}")
    val code = search.code()
    fun set(type: String) = code.filter { it.opcode == Opcode.IPUT_OBJECT }.mapNotNull { it.fieldRef() }
        .filter { it.definingClass == made && it.type == type }.distinctBy { it.name }.singleOrNull()
        ?: throw PatchException("$search does not set one $type")
    val words = set(STRING)
    val kind = set(kinds.type)
    val title: MethodReference = code.mapNotNull { it.methodRef() }.filter {
        it.definingClass == made && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(STRING)
    }.distinctBy { it.name }.singleOrNull() ?: throw PatchException("$search does not set one title")

    val listeners = prompt.filter { it.opcode == Opcode.NEW_INSTANCE }.mapNotNull { ((it as ReferenceInstruction).reference as? TypeReference)?.type }.toSet()
    fun asks(m: Method) = m.code().withIndex().filter { (_, i) ->
        i.methodRef()?.let { it.definingClass == search.definingClass && it.name == search.name && it.returnType == made && it.parameterTypes.size == 2 } == true
    }.map { it.index }
    val found = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { c -> if (c.type in listeners) c.methods.filter { asks(it).isNotEmpty() }.forEach { found += c to it } }
    val (listener, click) = found.singleOrNull() ?: throw PatchException("Expected one listener starting $search, found ${found.map { it.second }}")
    mutableClassDefBy(listener.type).methods.add(
        ImmutableMethod(
            listener.type, FUEL_SEARCH, listOf(ImmutableMethodParameter(made, null, null)), "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, MutableMethodImplementation(2),
        ).toMutable().apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $hybrid->fuelSearch()$STRING
                    move-result-object v0
                    if-eqz v0, :charging
                    iput-object v0, p0, $words
                    invoke-virtual { p0, v0 }, $title
                    sget-object v0, $fuel
                    iput-object v0, p0, $kind
                    :charging
                    return-void
                """,
            )
        },
    )
    val body = mutable(listener, click)
    val clickCode = click.code()
    asks(click).reversed().forEach { at ->
        val result = clickCode[at + 1]
        if (result.opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("$click drops its search")
        val v = (result as OneRegisterInstruction).registerA
        body.addInstructions(at + 2, "invoke-static/range { v$v .. v$v }, ${listener.type}->$FUEL_SEARCH($made)V")
    }
    logger.info("Fuel search: ${listener.type}->${click.name} (${asks(click).size}), words ${words.name}, kind ${fuel.name}")
}
