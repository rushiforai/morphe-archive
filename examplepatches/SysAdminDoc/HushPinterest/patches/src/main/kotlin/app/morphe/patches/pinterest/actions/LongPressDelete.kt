/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.actions

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patches.pinterest.misc.extension.isAppClass
import app.morphe.patches.pinterest.misc.extension.patchLog
import app.morphe.patches.pinterest.misc.extension.writeStub
import app.morphe.patches.pinterest.misc.settings.EXTENSION_ROOT
import app.morphe.patches.pinterest.ui.calls
import app.morphe.patches.pinterest.ui.fields
import app.morphe.patches.pinterest.ui.instructions
import app.morphe.patches.pinterest.ui.one
import app.morphe.patches.pinterest.ui.parameters
import app.morphe.util.ControlFlow
import app.morphe.util.argumentRegister
import app.morphe.util.readsRegister
import app.morphe.util.superclassChain
import app.morphe.util.writesRegister
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.Reference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/** Long-press delete's button in the round menu and in the newer list, built like View's with Pinterest's trash can. */
internal val DELETE_STUBS = listOf("deleteItem", "composeDeleteIconAndLabel")
internal const val DELETE_ICON = "TRASH_CAN"

/** Its two others: Pinterest's own check that a pin is yours, and the alert its edit screen asks with. */
internal const val OWN_PIN_STUB = "ownPin"
internal const val CONFIRM_DELETE_STUB = "confirmDelete"

/** The alert's title strings, for a pin and for an idea pin. */
internal const val DELETE_TITLE = "delete_pin_confirm_title"
internal const val DELETE_IDEA_TITLE = "delete_idea_pin_confirm_title"

/** The board permission Pinterest's edit check reads, and what the alert's delete logs as its button. */
private const val EDIT_PINS = "EDIT_PINS"
private const val DELETE_BUTTON = "PIN_DELETE_BUTTON"

private const val DELETE = "Long-press download: delete"
private const val CONTEXT = "Landroid/content/Context;"
private const val VIEW_CLICK = "Landroid/view/View\$OnClickListener;"
private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"

/** One value the alert's model is built with: a string of Pinterest's by its resource field, or a fixed number. */
internal sealed interface AlertValue {
    data class Text(val id: String) : AlertValue
    data class Fixed(val value: Int) : AlertValue
}

/** The case number each callback of an alert is made with, which picks its branch in a class Pinterest's compiler shares. */
internal data class AlertKeys(val confirm: Int, val cancel: Int)

/**
 * Where one thing the delete needs comes from in Pinterest's component, the object it fills its
 * screens from. Either [provider] holds it and [getter] answers it, or [getter] is the component's own.
 */
internal class ComponentPart(val provider: FieldReference?, val getter: MethodReference, val onInterface: Boolean, val type: String)

/**
 * Pinterest's own delete of a pin, as its edit screen runs it.
 *
 * @property ownPin Pinterest's check that the signed-in account is the one who pinned a pin
 * @property ideaPin its check for an idea pin, which only changes the alert's words
 * @property context the app context, and [entry] with [entryPoint] what turns it into [component]
 * @property handler the constructor of the click that deletes, and [parts] what each parameter gets, null for the pin
 * @property bus which of [parts] is the event bus the alert is posted on
 * @property model the constructor of the alert's words, [pinAlert] and [ideaAlert] what each parameter gets
 * @property alert the alert's constructor, and [dialog] the view in it that keeps the two buttons' callbacks
 * @property confirm the confirm callback's constructor, kept in [confirmField]. It runs [handler].
 * @property cancel the cancel callback's constructor, kept in [cancelField]
 * @property pinKeys the cases the two callbacks are made with, and [ideaKeys] an idea pin's
 * @property show posts the alert on the bus
 */
internal class LongPressDelete(
    val pin: String,
    val ownPin: MethodReference,
    val ideaPin: MethodReference,
    val context: MethodReference,
    val entry: MethodReference,
    val entryPoint: String,
    val component: String,
    val handler: MethodReference,
    val parts: List<ComponentPart?>,
    val bus: Int,
    val text: MethodReference,
    val model: MethodReference,
    val pinAlert: List<AlertValue>,
    val ideaAlert: List<AlertValue>,
    val alert: MethodReference,
    val dialog: FieldReference,
    val confirm: MethodReference,
    val confirmField: FieldReference,
    val cancel: MethodReference,
    val cancelField: FieldReference,
    val pinKeys: AlertKeys,
    val ideaKeys: AlertKeys,
    val show: MethodReference,
)

private fun Instruction.target(): Reference? = (this as? ReferenceInstruction)?.reference
private fun Instruction.called() = target() as? MethodReference
private fun Instruction.fieldNamed() = target() as? FieldReference
private fun Instruction.typeNamed() = (target() as? TypeReference)?.type
private fun Instruction.constantLoaded() = when (opcode) {
    Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16 -> (this as NarrowLiteralInstruction).narrowLiteral
    else -> null
}
private fun Instruction.isStaticCall() = opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE
private fun refuse(what: String): Nothing = throw PatchException("$DELETE: $what")
private fun <T> List<T>.exactly(what: String): T = one("$DELETE: $what")

private fun MethodReference.definition(): Method? = classDefByOrNull(definingClass)?.methods?.singleOrNull {
    it.name == name && it.returnType == returnType && it.parameters() == parameters()
}

/** Which instructions can have written what a register holds when another one runs, on any path to it. */
private class WrittenBy(val method: Method) {
    val body = method.instructions()
    private val flow = ControlFlow.of(method)
    private val before = Array(body.size) { mutableListOf<Int>() }
    private val thrown = Array(body.size) { mutableListOf<Int>() }

    init {
        for (at in body.indices) {
            flow.normal[at].forEach { before[it] += at }
            flow.exceptional[at].forEach { thrown[it] += at }
        }
    }

    /** Every writer of [register] that [at] can see, with [ENTRY] for the value the method started with. */
    fun writers(at: Int, register: Int): Set<Int> {
        val found = sortedSetOf<Int>()
        val seen = mutableSetOf(at)
        val pending = ArrayDeque(listOf(at))
        while (pending.isNotEmpty()) {
            val here = pending.removeFirst()
            if (here == 0) found += ENTRY
            for (from in before[here]) {
                if (writesRegister(body[from], register)) found += from else if (seen.add(from)) pending += from
            }
            // An instruction that throws never wrote its register, so a handler sees what was there before.
            for (from in thrown[here]) if (seen.add(from)) pending += from
        }
        return found
    }

    /** The one instruction whose value [at] reads in [register]. */
    fun writer(at: Int, register: Int?, what: String): Int =
        writers(at, register ?: refuse("$what isn't passed")).toList().exactly(what).also { if (it == ENTRY) refuse("$what is a parameter") }

    /** The call a move-result at [at] took its value from. */
    fun callFor(at: Int, what: String): Int {
        if (body[at].opcode != Opcode.MOVE_RESULT_OBJECT || at == 0 || body[at - 1].called() == null) refuse("$what isn't a call's answer")
        return at - 1
    }

    /** The instructions reading the value written at [at]. */
    fun readers(at: Int): List<Int> {
        val register = (body[at] as OneRegisterInstruction).registerA
        return body.indices.filter { reader -> reader != at && readsRegister(body[reader], register) && at in writers(reader, register) }
    }

    /** Whether the instruction at [goal] can run after the one at [start]. */
    fun reaches(start: Int, goal: Int): Boolean {
        val seen = mutableSetOf(start)
        val pending = ArrayDeque(listOf(start))
        while (pending.isNotEmpty()) {
            val here = pending.removeFirst()
            if (here == goal) return true
            flow.normal[here].forEach { if (seen.add(it)) pending += it }
        }
        return false
    }

    /** Where a zero test at [at] goes when its register is zero, and when it isn't. */
    fun branches(at: Int): Pair<Int, Int> {
        val branch = flow.normal[at].filter { it != at + 1 }.exactly("the idea pin branch")
        return when (body[at].opcode) {
            Opcode.IF_EQZ -> branch to at + 1
            Opcode.IF_NEZ -> at + 1 to branch
            else -> refuse("the idea pin check isn't tested for zero")
        }
    }

    companion object {
        const val ENTRY = -1
    }
}

/** The app's members the stubs name are only reachable from the extension while they and their classes are public. */
private fun requirePublic(type: String) {
    if (isAppClass(type) && classDefByOrNull(type)?.let { AccessFlags.PUBLIC.isSet(it.accessFlags) } != true) refuse("$type isn't public")
}

private fun requirePublic(field: FieldReference, static: Boolean) {
    requirePublic(field.definingClass)
    val declared = classDefByOrNull(field.definingClass)?.fields?.singleOrNull { it.name == field.name && it.type == field.type }
    if (declared == null || !AccessFlags.PUBLIC.isSet(declared.accessFlags) || AccessFlags.STATIC.isSet(declared.accessFlags) != static) {
        refuse("$field isn't a public field")
    }
}

private fun requirePublic(method: MethodReference, static: Boolean) {
    requirePublic(method.definingClass)
    val declared = method.definition()
    if (declared == null || !AccessFlags.PUBLIC.isSet(declared.accessFlags) || AccessFlags.STATIC.isSet(declared.accessFlags) != static) {
        refuse("$method isn't a public method")
    }
}

/**
 * One alert the edit screen's Delete builds, read back from its title string. Both of its alerts end in
 * the same post, and [shape] is what they have to share: everything but the title, the message and the
 * two callbacks' cases.
 */
private class DeleteAlert(
    val text: MethodReference,
    val model: MethodReference,
    val values: List<AlertValue>,
    val alert: MethodReference,
    val dialog: FieldReference,
    val confirm: MethodReference,
    val confirmField: FieldReference,
    val cancel: MethodReference,
    val cancelField: FieldReference,
    val keys: AlertKeys,
    val handler: MethodReference,
    val handlerAt: Int,
    val showAt: Int,
) {
    fun shape() = listOf(text, model, alert, dialog, confirm, confirmField, cancel, cancelField, handler, showAt).map { "$it" } +
        values.drop(2).map { "$it" }
}

private fun deleteAlert(code: WrittenBy, titleAt: Int): DeleteAlert {
    val body = code.body
    val textAt = code.readers(titleAt).exactly("the alert title's text")
    val text = body[textAt].called()
    if (text == null || !body[textAt].isStaticCall() || text.parameters() != listOf("[Ljava/lang/String;", "I") || !isAppClass(text.returnType)) {
        refuse("the alert's title isn't made into a text")
    }
    val buildAt = code.readers(textAt + 1).exactly("the alert's words")
    val model = body[buildAt].called()?.takeIf { it.name == "<init>" } ?: refuse("the alert's words have no constructor")
    val values: List<AlertValue> = model.parameters().mapIndexed { index, type ->
        val what = "the alert words' value $index"
        val at = code.writer(buildAt, body[buildAt].argumentRegister(index + 1), what)
        val fixed = body[at].constantLoaded()
        if (fixed != null) {
            if (type == "J" || type == "D" || type == "F") refuse("$what is a $type")
            return@mapIndexed AlertValue.Fixed(fixed)
        }
        val made = code.callFor(at, what)
        if ("${body[made].called()}" != "$text") refuse("$what isn't a text")
        // Each text gets an empty array: none of these strings takes a word of its own.
        val arrayAt = code.writer(made, body[made].argumentRegister(0), what)
        if (body[arrayAt].opcode != Opcode.NEW_ARRAY ||
            body[code.writer(arrayAt, (body[arrayAt] as TwoRegisterInstruction).registerB, what)].constantLoaded() != 0) refuse("$what fills in words")
        val id = body[code.writer(made, body[made].argumentRegister(1), what)]
        if (id.opcode != Opcode.SGET) refuse("$what isn't a string of Pinterest's")
        AlertValue.Text("${id.fieldNamed()}".also { requirePublic(id.fieldNamed()!!, static = true) })
    }
    val texts = values.filterIsInstance<AlertValue.Text>()
    if (texts.size != 4 || values.take(2) != texts.take(2)) refuse("the alert's words aren't a title, a message and two buttons")

    // The alert, the view in it that keeps its two callbacks, and the call that posts it.
    val modelMade = code.writer(buildAt, body[buildAt].argumentRegister(0), "the alert's words")
    val alertAt = (code.readers(modelMade) - buildAt).exactly("the alert's constructor")
    val alert = body[alertAt].called() ?: refuse("the alert's words go to no call")
    if (alert.name != "<init>" || alert.parameters() != listOf(CONTEXT, model.definingClass)) refuse("the alert is built another way")
    val uses = code.readers(code.writer(alertAt, body[alertAt].argumentRegister(0), "the alert")) - alertAt
    val dialogAt = uses.filter { body[it].opcode == Opcode.IGET_OBJECT }.exactly("the alert's view")
    val showAt = uses.filter { body[it].isStaticCall() }.exactly("the alert's post")
    val callbacks = code.readers(dialogAt).filter { body[it].opcode == Opcode.IPUT_OBJECT && body[it].fieldNamed()?.type == FUNCTION1 }.map { at ->
        val made = code.writer(at, (body[at] as TwoRegisterInstruction).registerA, "a callback of the alert")
        body[at].fieldNamed()!! to code.readers(made).filter { body[it].called()?.name == "<init>" }.exactly("a callback's constructor")
    }
    val (confirmField, confirmAt) = callbacks.filter { body[it.second].called()!!.parameterTypes.size == 3 }.exactly("the alert's confirm")
    val (cancelField, cancelAt) = callbacks.filter { body[it.second].called()!!.parameterTypes.size == 2 }.exactly("the alert's cancel")
    val confirm = body[confirmAt].called()!!
    val cancel = body[cancelAt].called()!!
    val handlerType = confirm.parameters()[1]
    if (confirm.parameters() != listOf(alert.definingClass, handlerType, "B") || cancel.parameters() != listOf(alert.definingClass, "B")) {
        refuse("the alert's callbacks are built another way")
    }
    fun key(at: Int, argument: Int) = body[code.writer(at, body[at].argumentRegister(argument), "a callback's case")].constantLoaded()
        ?: refuse("a callback's case isn't a number")

    // The confirm runs the delete, and the delete is the one Pinterest logs as its Delete button.
    val runs = classDefByOrNull(confirm.definingClass)?.methods?.any { method ->
        method.name == "invoke" && method.calls().any { it.definingClass == handlerType && it.name == "onClick" }
    }
    val deletes = classDefByOrNull(handlerType)?.methods?.any { method -> method.name == "onClick" && method.fields().any { it.name == DELETE_BUTTON } }
    if (runs != true || deletes != true) refuse("the alert's confirm no longer runs Pinterest's delete")
    val handlerMade = code.writer(confirmAt, body[confirmAt].argumentRegister(2), "the delete")
    val handlerAt = code.readers(handlerMade).filter { body[it].called()?.name == "<init>" && body[it].called()?.definingClass == handlerType }
        .exactly("the delete's constructor")
    return DeleteAlert(text, model, values, alert, body[dialogAt].fieldNamed()!!, confirm, confirmField, cancel, cancelField,
        AlertKeys(key(confirmAt, 3), key(cancelAt, 2)), body[handlerAt].called()!!, handlerAt, showAt)
}

/**
 * Pinterest's delete of a pin, found by shape from the one click that reads the alert's title and builds
 * the alert itself: the Delete row of the pin's edit screen. A second edit screen (14.47.0) reads the same
 * words but hands them to its own presenter, which only works inside that screen. Everything is read from
 * the click by what reaches each call, so nothing here is guessed. The screen is handed its parts when
 * it's made, and [componentParts] reads which part of Pinterest's component each one was.
 *
 * @throws PatchException when any of it is missing, ambiguous or not public
 */
internal fun longPressDelete(menu: LongPressMenu): LongPressDelete {
    val pin = menu.pin
    fun Method.reads(name: String) = fields().any { it.name == name && it.type == "I" }
    val clicks = mutableListOf<Method>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT) || VIEW_CLICK !in owner.interfaces) return@classDefForEach
        clicks += owner.methods.filter { method ->
            method.name == "onClick" && method.reads(DELETE_TITLE) &&
                method.instructions().any { it.opcode == Opcode.IPUT_OBJECT && it.fieldNamed()?.type == FUNCTION1 }
        }
    }
    val click = clicks.exactly("the edit screen's Delete")
    val code = WrittenBy(click)
    val body = code.body
    fun titleAt(name: String) = body.indices.filter { body[it].opcode == Opcode.SGET && body[it].fieldNamed()?.name == name }.exactly(name)
    val pinAt = titleAt(DELETE_TITLE)
    val ideaAt = titleAt(DELETE_IDEA_TITLE)
    val asked = deleteAlert(code, pinAt)
    val askedIdea = deleteAlert(code, ideaAt)
    if (asked.shape() != askedIdea.shape()) refuse("the two alerts differ in more than their title and message")
    val shown = body[asked.showAt].called()!!
    if (shown.returnType != "V" || shown.parameters().size != 2 || shown.parameters()[0] != asked.alert.definingClass) {
        refuse("the alert is shown another way")
    }

    // Each thing the delete is handed is a field of the edit screen, read there or through its getter.
    var screen: String? = null
    fun screenField(at: Int, argument: Int, type: String): FieldReference {
        val what = "the delete's $type"
        val from = code.writer(at, body[at].argumentRegister(argument), what)
        val field = if (body[from].opcode == Opcode.IGET_OBJECT) body[from].fieldNamed()!! else {
            val getter = body[code.callFor(from, what)].called()!!
            getter.definition()?.takeIf { it.parameterTypes.isEmpty() }?.instructions()?.filter { it.opcode == Opcode.IGET_OBJECT }
                ?.mapNotNull { it.fieldNamed() }.orEmpty().exactly("$what getter")
        }
        if (field.type != type || screen != null && screen != field.definingClass) refuse("$what isn't the edit screen's")
        screen = field.definingClass
        return field
    }
    val fields = asked.handler.parameters().mapIndexed { index, type -> screenField(asked.handlerAt, index + 1, type) }
    if (fields.count { it.type == pin } != 1) refuse("the delete isn't handed one pin")
    val busField = screenField(asked.showAt, 1, shown.parameters()[1])
    val bus = fields.indices.filter { "${fields[it]}" == "$busField" }.exactly("the alert's event bus")
    val parts = componentParts(screen!!, fields.map { if (it.type == pin) null else it })
    val component = parts.filterNotNull().map { it.provider?.definingClass ?: it.getter.definingClass }.distinct().exactly("Pinterest's component")

    // The click runs only on a pin you can edit, and words an idea pin its own way.
    val checks = body.take(pinAt).filter { it.isStaticCall() }.mapNotNull { it.called() }.filter { it.returnType == "Z" && it.parameters() == listOf(pin) }
        .distinctBy { "$it" }
    val (edits, others) = checks.partition { check -> check.definition()?.fields().orEmpty().any { it.name == EDIT_PINS } }
    val ideaPin = others.exactly("the idea pin check")
    val askedAt = body.indices.filter { it < pinAt && "${body[it].called()}" == "$ideaPin" }.exactly("the idea pin check's call")
    val testAt = code.readers(askedAt + 1).exactly("the idea pin check's test")
    val (whenPin, whenIdea) = code.branches(testAt)
    if (!code.reaches(whenPin, pinAt) || code.reaches(whenPin, ideaAt) || !code.reaches(whenIdea, ideaAt) || code.reaches(whenIdea, pinAt)) {
        refuse("the idea pin check no longer picks the alert")
    }
    // Being able to edit a pin starts with being the one who pinned it, which asks for the signed-in account first.
    val ownPin = edits.exactly("the edit check").definition()!!.calls().firstOrNull { it.returnType == "Z" && it.parameters() == listOf(pin) }
        ?: refuse("the edit check no longer asks whose pin it is")
    val account = ownPin.definition()?.calls()?.firstOrNull { it.parameterTypes.isEmpty() && isAppClass(it.returnType) }?.definition()
        ?: refuse("the owner check no longer asks for the signed-in account")
    // That account comes from the same component, so its method shows how to reach the component from anywhere.
    if (account.instructions().none { it.opcode == Opcode.CHECK_CAST && it.typeNamed() == component }) refuse("the signed-in account isn't $component's")
    val context = account.calls().filter { it.parameterTypes.isEmpty() && it.returnType == CONTEXT }.distinctBy { "$it" }.exactly("the app context")
    val entry = account.calls().filter { it.returnType == "Ljava/lang/Object;" && it.parameters() == listOf(CONTEXT, "Ljava/lang/Class;") }
        .distinctBy { "$it" }.exactly("the component lookup")
    val entryPoint = account.instructions().filter { it.opcode == Opcode.CONST_CLASS }.mapNotNull { it.typeNamed() }.distinct()
        .exactly("the component's entry point")

    // The stub keeps every value in a register an invoke can name.
    if (maxOf(parts.size + 1, asked.values.size + 3) > 15 || asked.values.takeLast(2).any { it is AlertValue.Text }) {
        refuse("the delete takes more than a stub can hold")
    }
    for (method in listOf(ownPin, ideaPin, context, entry, asked.text, shown)) requirePublic(method, static = true)
    for (method in listOf(asked.handler, asked.model, asked.alert, asked.confirm, asked.cancel)) requirePublic(method, static = false)
    for (field in listOf(asked.dialog, asked.confirmField, asked.cancelField)) requirePublic(field, static = false)
    for (part in parts.filterNotNull()) {
        part.provider?.let { requirePublic(it, static = false) }
        requirePublic(part.getter, static = false)
        requirePublic(part.type)
    }
    for (type in listOf(entryPoint, component, pin)) requirePublic(type)
    return LongPressDelete(pin, ownPin, ideaPin, context, entry, entryPoint, component, asked.handler, parts, bus, asked.text, asked.model,
        asked.values, askedIdea.values, asked.alert, asked.dialog, asked.confirm, asked.confirmField, asked.cancel, asked.cancelField,
        asked.keys, askedIdea.keys, shown)
}

/**
 * Where the edit screen's [fields] come from: the one constructor on its class chain that fills them
 * all, each from the same component object, either `component.provider.get()` or `component.part()`.
 */
private fun componentParts(screen: String, fields: List<FieldReference?>): List<ComponentPart?> {
    fun Method.fills(field: FieldReference) = instructions().any { it.opcode == Opcode.IPUT_OBJECT && "${it.fieldNamed()}" == "$field" }
    val maker = superclassChain(screen).mapNotNull { classDefByOrNull(it) }.flatMap { it.methods }
        .filter { method -> fields.filterNotNull().all { method.fills(it) } }.toList().exactly("where the edit screen gets its parts")
    val code = WrittenBy(maker)
    val body = code.body
    return fields.map { field ->
        if (field == null) return@map null
        val what = "the edit screen's ${field.type}"
        val at = body.indices.filter { body[it].opcode == Opcode.IPUT_OBJECT && "${body[it].fieldNamed()}" == "$field" }.exactly(what)
        var from = code.writer(at, (body[at] as TwoRegisterInstruction).registerA, what)
        if (body[from].opcode == Opcode.CHECK_CAST) {
            if (body[from].typeNamed() != field.type) refuse("$what is another type")
            from = code.writer(from, (body[from] as OneRegisterInstruction).registerA, what)
        }
        val asked = code.callFor(from, what)
        val getter = body[asked].called()!!
        val onInterface = body[asked].opcode == Opcode.INVOKE_INTERFACE
        if (getter.parameterTypes.isNotEmpty() || !onInterface && body[asked].opcode != Opcode.INVOKE_VIRTUAL) refuse("$what comes from another kind of call")
        if (getter.returnType == field.type) return@map ComponentPart(null, getter, onInterface, field.type)
        val held = body[code.writer(asked, body[asked].argumentRegister(0), what)]
        if (getter.returnType != "Ljava/lang/Object;" || held.opcode != Opcode.IGET_OBJECT) refuse("$what has no provider")
        ComponentPart(held.fieldNamed(), getter, onInterface, field.type)
    }
}

/** [longPressDelete], or null with a line in the patch log. A build without it gets every other button. */
internal fun longPressDeleteOrNull(menu: LongPressMenu): LongPressDelete? = try {
    longPressDelete(menu)
} catch (missing: PatchException) {
    patchLog.warning("Long-press download: the Delete button left out (${missing.message})")
    null
}

/**
 * The owner check, and Pinterest's edit screen's Delete without the screen: the same alert with the
 * same words, whose confirm is the same delete handed the same parts, posted on the same bus. The
 * stub only builds and shows it. Nothing is deleted until the alert's own button runs Pinterest's code.
 */
internal fun applyLongPressDelete(found: LongPressDelete) {
    writeStub(LONG_PRESS, OWN_PIN_STUB, 1, """
        check-cast p0, ${found.pin}
        invoke-static { p0 }, ${found.ownPin}
        move-result p0
        return p0
    """)
    // v0 the component, then the event bus. v1 the delete, v2 the alert, v3 the alert's words, then each
    // callback. The pin's own register keeps whether it's an idea pin once the delete has the pin.
    val parts = found.parts.withIndex().joinToString("\n") { (index, part) ->
        val into = "v${index + 2}"
        when {
            part == null -> "move-object/from16 $into, p1"
            part.provider == null -> "invoke-virtual { v0 }, ${part.getter}\nmove-result-object $into"
            else -> """
                iget-object $into, v0, ${part.provider}
                ${if (part.onInterface) "invoke-interface" else "invoke-virtual"} { $into }, ${part.getter}
                move-result-object $into
                check-cast $into, ${part.type}
            """
        }
    }
    val words = found.pinAlert.size
    val spare = words + 2
    fun id(values: List<AlertValue>, at: Int) = (values[at] as AlertValue.Text).id
    // The title and message are already in their registers, picked by the idea pin check. The last two
    // of the alert's words are numbers, so their registers hold each text's empty array and id first.
    val texts = found.pinAlert.withIndex().filter { it.value is AlertValue.Text }.joinToString("\n") { (index, value) ->
        val into = index + 4
        val from = if (index < 2) into else spare + 1
        """
            ${if (index < 2) "" else "sget v$from, ${(value as AlertValue.Text).id}"}
            invoke-static { v$spare, v$from }, ${found.text}
            move-result-object v$into
        """
    }
    val numbers = found.pinAlert.withIndex().filter { it.value is AlertValue.Fixed }.joinToString("\n") { (index, value) ->
        "${constant((value as AlertValue.Fixed).value)} v${index + 4}, ${value.value}"
    }
    val last = maxOf(found.parts.size + 1, words + 3)
    writeStub(LONG_PRESS, CONFIRM_DELETE_STUB, last + 3, """
        check-cast p1, ${found.pin}
        invoke-static { }, ${found.context}
        move-result-object v0
        const-class v1, ${found.entryPoint}
        invoke-static { v0, v1 }, ${found.entry}
        move-result-object v0
        check-cast v0, ${found.component}
        $parts
        new-instance v1, ${found.handler.definingClass}
        invoke-direct/range { v1 .. v${found.parts.size + 1} }, ${found.handler}
        move-object v0, v${found.bus + 2}
        new-instance v2, ${found.alert.definingClass}
        new-instance v3, ${found.model.definingClass}
        invoke-static/range { p1 .. p1 }, ${found.ideaPin}
        move-result v$spare
        move/from16 p1, v$spare
        if-eqz v$spare, :pin
        sget v4, ${id(found.ideaAlert, 0)}
        sget v5, ${id(found.ideaAlert, 1)}
        goto :words
        :pin
        sget v4, ${id(found.pinAlert, 0)}
        sget v5, ${id(found.pinAlert, 1)}
        :words
        const/4 v$spare, 0x0
        new-array v$spare, v$spare, [Ljava/lang/String;
        $texts
        $numbers
        invoke-direct/range { v3 .. v${words + 3} }, ${found.model}
        move-object/from16 v4, p0
        invoke-direct { v2, v4, v3 }, ${found.alert}
        move/from16 v4, p1
        if-eqz v4, :pin_keys
        ${constant(found.ideaKeys.confirm)} v4, ${found.ideaKeys.confirm}
        ${constant(found.ideaKeys.cancel)} v5, ${found.ideaKeys.cancel}
        goto :keys
        :pin_keys
        ${constant(found.pinKeys.confirm)} v4, ${found.pinKeys.confirm}
        ${constant(found.pinKeys.cancel)} v5, ${found.pinKeys.cancel}
        :keys
        iget-object v6, v2, ${found.dialog}
        new-instance v3, ${found.confirm.definingClass}
        invoke-direct { v3, v2, v1, v4 }, ${found.confirm}
        iput-object v3, v6, ${found.confirmField}
        new-instance v3, ${found.cancel.definingClass}
        invoke-direct { v3, v2, v5 }, ${found.cancel}
        iput-object v3, v6, ${found.cancelField}
        invoke-static { v2, v0 }, ${found.show}
        return-void
    """)
}

private fun constant(value: Int) = when (value) {
    in -8..7 -> "const/4"
    in Short.MIN_VALUE..Short.MAX_VALUE -> "const/16"
    else -> "const"
}
