package app.template.patches.samsungkeyboard.features

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.samsungkeyboard.controls.KeyboardServiceWindowHiddenFingerprint
import app.template.patches.samsungkeyboard.controls.SAMSUNG_CONTROLS_PACKAGE
import app.template.patches.samsungkeyboard.controls.SamsungKeyboardControlsCategory
import app.template.patches.samsungkeyboard.controls.keyboardServiceHookPatch
import app.template.patches.samsungkeyboard.controls.samsungKeyboardControls
import app.template.patches.samsungkeyboard.hide.ADD_BUTTON_LOG
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.HevalPageFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private val log = java.util.logging.Logger.getLogger("SamsungKeyboard")

/** The Patch settings id; `controls/TextEditing.java` reads the same one. */
internal const val TEXT_EDITING = "samsungkeyboard.text_editing"

/** The page where the user picks the buttons and their order; it keeps its own value (`controls/EditOrder.java`). */
internal const val TEXT_EDITING_PAGE_CLASS = "app.template.extension.samsungkeyboard.controls.TextEditingPage"

internal val TEXT_EDITING_PAGE = HevalPageFeature(
    id = "samsungkeyboard.text_editing_page",
    name = "Text editing buttons and their order",
    description = "Choose which buttons are shown, Undo, Redo and Change case included, and in which order.",
    category = SamsungKeyboardControlsCategory.TOOLBAR,
    page = TEXT_EDITING_PAGE_CLASS,
    dependencies = listOf(TEXT_EDITING),
    icon = "list",
)

/** Our toolbar item, written in Java and finished here. */
internal const val TEXT_EDITING_BEE = "${SAMSUNG_CONTROLS_PACKAGE}TextEditingBee;"
private const val TEXT_EDITING_POPUP = "${SAMSUNG_CONTROLS_PACKAGE}TextEditing;"

/** The toolbar's "Keyboard size" item: a plain item with an icon and a name, the model for ours. */
internal const val MODEL_BEE_ID = "kbd_adjust_size"

/** Logged where the toolbar accepts an item that is not in its own list, because it is a shortcut item. */
internal const val SHORTCUT_BEE_LOG = "is a short cut bee"

/** Logged by the keyboard's own gesture executor, the one behind the two-finger undo and redo swipes. */
internal const val GESTURE_EXECUTE_LOG = "GestureAction execute: "

/** The actions of that executor: a plug-in interface of Samsung's Keys Cafe, so its names are kept. */
internal const val GESTURE_ACTION = "Lcom/samsung/android/honeyboard/plugins/keyscafe/oreoshake/constants/OreoShakeAction;"

/** One language of the keyboard, with its code ("en"). */
private const val LANGUAGE = "Lcom/samsung/android/honeyboard/base/languagepack/language/Language;"
private const val LAZY = "Lkotlin/Lazy;"

private const val CONTEXT = "Landroid/content/Context;"
private const val LIST = "Ljava/util/List;"
private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"

private fun Instruction.call() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Method.code() = implementation?.instructions?.toList().orEmpty()
private fun Method.sig() = "$definingClass->$name"
private fun Method.params() = parameterTypes.map(CharSequence::toString)
private fun Method.shape() = "$name(${params().joinToString("")})$returnType"
private fun MethodReference.params() = parameterTypes.map(CharSequence::toString)

private fun BytecodePatchContext.mutable(method: Method): MutableMethod =
    mutableClassDefBy(method.definingClass).methods.single {
        it.name == method.name && it.returnType == method.returnType && it.params() == method.params()
    }

/** The app's methods with a string matching [test], outside our extensions. */
private fun BytecodePatchContext.methodsWithString(test: (String) -> Boolean): List<Method> {
    val found = mutableListOf<Method>()
    classDefForEach { c ->
        if (!c.type.startsWith("Lapp/template/extension/")) {
            c.methods.filterTo(found) { m -> m.code().any { it.string()?.let(test) == true } }
        }
    }
    return found
}

/** What a toolbar item is made of, read from the model item ([MODEL_BEE_ID]). */
private class BeeParts(
    val model: String,
    val base: ClassDef,
    val getInfo: Method,
    /** `new Builder(context, icon, name)`, its optional `.description(name)` and `.build()`. */
    val newBuilder: MethodReference,
    val describe: MethodReference?,
    val build: MethodReference,
)

private fun BytecodePatchContext.beeParts(what: String): BeeParts {
    val model = methodsWithString { it == MODEL_BEE_ID }.singleOrNull { it.name == "getBeeId" }
        ?: throw PatchException("$what: no single toolbar item with the id $MODEL_BEE_ID")
    val modelClass = classDefBy(model.definingClass)
    val base = modelClass.superclass?.let { classDefByOrNull(it) }
        ?: throw PatchException("$what: the item ${modelClass.type} has no base class in the app")
    val getInfo = modelClass.methods.singleOrNull { it.name == "getBeeInfo" && it.parameterTypes.isEmpty() }
        ?: throw PatchException("$what: ${modelClass.type} has no getBeeInfo()")
    val calls = modelClass.methods.singleOrNull { it.name == "<init>" && it.params() == listOf(CONTEXT) }?.code().orEmpty().mapNotNull { it.call() }
    val newBuilder = calls.singleOrNull { it.name == "<init>" && it.params() == listOf(CONTEXT, "I", "I") }
        ?: throw PatchException("$what: ${modelClass.type} does not build its info from an icon and a name")
    val builder = newBuilder.definingClass
    val describe = calls.singleOrNull { it.definingClass == builder && it.params() == listOf("I") && it.returnType == builder }
    val build = calls.singleOrNull { it.definingClass == builder && it.params().isEmpty() && it.returnType == getInfo.returnType }
        ?: throw PatchException("$what: $builder has no method that builds ${getInfo.returnType}")

    // Our class is in another package: everything it uses must be public.
    for (type in listOf(base.type, builder, getInfo.returnType)) {
        if (!AccessFlags.PUBLIC.isSet(classDefBy(type).accessFlags)) throw PatchException("$what: $type is not public")
    }
    for (used in listOfNotNull(newBuilder, describe, build)) {
        val declared = classDefBy(builder).methods.singleOrNull { it.name == used.name && it.params() == used.params() && it.returnType == used.returnType }
        if (declared == null || !AccessFlags.PUBLIC.isSet(declared.accessFlags)) throw PatchException("$what: $used is not public")
    }
    val baseInit = base.methods.singleOrNull { it.name == "<init>" && it.params() == listOf(CONTEXT) }
    if (baseInit == null || !AccessFlags.PUBLIC.isSet(baseInit.accessFlags)) throw PatchException("$what: ${base.type} has no public constructor with a context")
    return BeeParts(modelClass.type, base, getInfo, newBuilder, describe, build)
}

/** Fails unless [ours] implements exactly what [base] leaves open, so an item the keyboard asks can always answer. */
private fun BytecodePatchContext.requireComplete(base: ClassDef, ours: Set<String>, what: String) {
    val abstract = mutableSetOf<String>()
    val concrete = mutableSetOf<String>()
    val final = mutableSetOf<String>()
    val queue = ArrayDeque(listOf(base.type))
    val seen = mutableSetOf<String>()
    while (queue.isNotEmpty()) {
        val c = queue.removeFirst().takeIf(seen::add)?.let { classDefByOrNull(it) } ?: continue
        for (m in c.virtualMethods) {
            (if (AccessFlags.ABSTRACT.isSet(m.accessFlags)) abstract else concrete) += m.shape()
            if (AccessFlags.FINAL.isSet(m.accessFlags)) final += m.shape()
        }
        c.superclass?.let(queue::add)
        queue.addAll(c.interfaces)
    }
    val open = abstract - concrete - ours
    if (open.isNotEmpty()) throw PatchException("$what: a toolbar item now also needs $open")
    val unknown = ours - abstract - concrete
    if (unknown.isNotEmpty()) throw PatchException("$what: a toolbar item no longer has $unknown")
    val clash = ours intersect final
    if (clash.isNotEmpty()) throw PatchException("$what: ${base.type} does not let an item change $clash")
}

/** What gives the keyboard's language: the service's settings holder (a lazy field), its class and the getter in it. */
private class CurrentLanguage(val service: String, val holder: FieldReference, val config: String, val getter: Method)

/**
 * HoneyBoardService.getBoardConfig() returns the keyboard's settings, a class without a name of its own; the property
 * names Kotlin keeps in it tell that its one language property is "currentLang".
 */
private fun BytecodePatchContext.currentLanguage(service: ClassDef, what: String): CurrentLanguage {
    val read = service.methods.singleOrNull { it.name == "getBoardConfig" && it.parameterTypes.isEmpty() }
        ?: throw PatchException("$what: ${service.type} has no getBoardConfig()")
    val holder = read.code().firstOrNull()?.takeIf { it.opcode == Opcode.IGET_OBJECT }?.fieldRef()?.takeIf { it.definingClass == service.type && it.type == LAZY }
        ?: throw PatchException("$what: ${read.sig()} does not read a lazy field")
    val config = classDefBy(read.returnType)
    val properties = config.methods.singleOrNull { it.name == "<clinit>" }?.code().orEmpty().mapNotNull { it.string() }.filter { it.endsWith("()$LANGUAGE") }
    val getter = config.methods.singleOrNull { m ->
        m.returnType == LANGUAGE && m.parameterTypes.isEmpty() && m.code().any { it.call()?.let { c -> c.definingClass == "Lkotlin/properties/ReadWriteProperty;" && c.name == "getValue" } == true }
    }
    if (properties != listOf("getCurrentLang()$LANGUAGE") || getter == null) throw PatchException("$what: ${config.type} keeps the language in another way: $properties")
    config.requirePublic(what, methods = listOf(getter.descriptor()))
    classDefBy(LANGUAGE).requirePublic(what, methods = listOf("getLanguageCode()$STRING"))
    return CurrentLanguage(service.type, holder, config.type, getter)
}

/** The gesture executor and the static field that holds its only instance, both checked to be public. */
internal fun BytecodePatchContext.gestureExecutor(what: String): Pair<Method, FieldReference> {
    val executors = methodsWithString { it == GESTURE_EXECUTE_LOG }.filter { it.returnType == "V" && it.params() == listOf(GESTURE_ACTION) }
    val execute = executors.singleOrNull()
        ?: throw PatchException("$what: expected one gesture executor ($GESTURE_EXECUTE_LOG), found ${executors.map { it.sig() }}")
    val owner = classDefBy(execute.definingClass)
    val instance = owner.staticFields.singleOrNull { it.type == owner.type }
        ?: throw PatchException("$what: ${owner.type} has no single instance")
    owner.requirePublic(what, methods = listOf(execute.descriptor()), fields = listOf(instance.name))
    return execute to instance
}

/** Fails unless the enum [type] of Samsung's gesture interface is there, public, and still has all [names]. */
internal fun BytecodePatchContext.requireGestureNames(type: String, names: Collection<String>, what: String) {
    val enum = classDefByOrNull(type) ?: throw PatchException("$what: $type not found")
    enum.requirePublic(what, methods = listOf("valueOf($STRING)$type"), fields = names.toList())
}

@Suppress("unused")
val textEditingButtonsPatch = samsungKeyboardControls.featurePatch(
    HevalFeature(
        id = TEXT_EDITING,
        name = "Text editing buttons",
        description = "Adds a toolbar item with cursor, select, copy and paste buttons.",
        category = SamsungKeyboardControlsCategory.TOOLBAR,
        default = true,
        // The toolbar's items are made once, when the keyboard starts.
        restartRequired = true,
        icon = "text",
    ),
    default = false,
    dependencies = setOf(keyboardServiceHookPatch),
) {
    val what = "Text editing buttons"

    // Validate every site first, then edit.
    // 1. The item's base class and the way an item gets its icon and name.
    val parts = beeParts(what)
    val bee = mutableClassDefBy(TEXT_EDITING_BEE)
    classDefBy("L${TEXT_EDITING_PAGE_CLASS.replace('.', '/')};")
    val written = listOf("getBeeId()$STRING", "execute()V", "finish()V", "updateBeeVisibility()V")
    val missing = written - bee.methods.map { it.shape() }.toSet()
    if (missing.isNotEmpty()) throw PatchException("$what: $TEXT_EDITING_BEE has no $missing")
    requireComplete(parts.base, (written + parts.getInfo.shape()).toSet(), what)

    // 2. The toolbar's constructor registers every item; ours goes into its list right after the model item. The
    //    registration method itself drops items that are not in Samsung's default order, so the list is filled directly.
    val register = methodsWithString { it == ADD_BUTTON_LOG }.singleOrNull { it.returnType == "V" && it.parameterTypes.size == 1 }
        ?: throw PatchException("$what: the toolbar's item registration ($ADD_BUTTON_LOG) was not found")
    val itemList = register.code().let { code ->
        val logged = code.indexOfFirst { it.string() == ADD_BUTTON_LOG }
        val add = (logged + 1 until code.size).firstOrNull { code[it].call()?.let { r -> r.definingClass == LIST && r.name == "add" } == true }
        add?.let { code[it - 1] }?.takeIf { it.opcode == Opcode.IGET_OBJECT }?.fieldRef()?.takeIf { it.type == LIST && it.definingClass == register.definingClass }
            ?: throw PatchException("$what: the toolbar's item list was not found in ${register.sig()}")
    }
    val toolbar = classDefBy(register.definingClass).methods.singleOrNull { m ->
        m.name == "<init>" && m.params().firstOrNull() == CONTEXT && m.code().any { it.opcode == Opcode.NEW_INSTANCE && (it as ReferenceInstruction).reference.toString() == parts.model }
    }?.let { mutable(it) } ?: throw PatchException("$what: ${register.definingClass} does not make the $MODEL_BEE_ID item in its constructor")
    val toolbarCode = toolbar.code()
    val made = toolbarCode.indices.single { toolbarCode[it].opcode == Opcode.NEW_INSTANCE && (toolbarCode[it] as ReferenceInstruction).reference.toString() == parts.model }
    val scratch = (toolbarCode[made] as OneRegisterInstruction).registerA
    val contextRegister = toolbar.implementation!!.registerCount - toolbar.parameterTypes.size
    // The model item is made from the context, registered, and its register is given the next item: free in between.
    val shapeOk = (toolbarCode[made + 1] as? FiveRegisterInstruction)?.let { it.registerCount == 2 && it.registerC == scratch && it.registerD == contextRegister } == true &&
        toolbarCode[made + 2].call()?.let { it.definingClass == register.definingClass && it.name == register.name } == true &&
        (toolbarCode[made + 2] as? FiveRegisterInstruction)?.let { it.registerCount == 2 && it.registerC == contextRegister - 1 && it.registerD == scratch } == true &&
        toolbarCode[made + 3].opcode == Opcode.NEW_INSTANCE && (toolbarCode[made + 3] as OneRegisterInstruction).registerA == scratch
    if (!shapeOk) throw PatchException("$what: ${toolbar.sig()} registers the $MODEL_BEE_ID item in another way")
    toolbar.requireNoBranchTargetAt(made + 3, what)

    // 3. The toolbar's layout asks of an item outside its own order whether it is a shortcut item, else it is left out.
    val layout = methodsWithString { it.contains(SHORTCUT_BEE_LOG) }.singleOrNull()?.let { mutable(it) }
        ?: throw PatchException("$what: the toolbar's layout ($SHORTCUT_BEE_LOG) was not found")
    val layoutCode = layout.code()
    val accepted = layoutCode.indexOfFirst { it.string()?.contains(SHORTCUT_BEE_LOG) == true }
    val test = (accepted downTo 0).first { layoutCode[it].opcode == Opcode.INSTANCE_OF }
    val answer = (layoutCode[test] as TwoRegisterInstruction).registerA
    val item = (layoutCode[test] as TwoRegisterInstruction).registerB
    if (layoutCode[test + 1].opcode != Opcode.IF_EQZ || (layoutCode[test + 1] as OneRegisterInstruction).registerA != answer || answer == item) {
        throw PatchException("$what: the shortcut item test of ${layout.sig()} has another shape")
    }
    layout.requireNoBranchTargetAt(test + 1, what)

    // 4. Where the keyboard goes away.
    val hidden = KeyboardServiceWindowHiddenFingerprint.method

    // 5. The keyboard's own undo and redo.
    val (execute, executor) = gestureExecutor(what)
    requireGestureNames(GESTURE_ACTION, listOf("UNDO", "REDO"), what)

    // 6. The keyboard's language, for "Change case".
    val language = currentLanguage(classDefBy(hidden.definingClass), what)

    // Finish our class: the base class, the item's info, a constructor and the method that makes one.
    val info = parts.getInfo.returnType
    val infoField = "$TEXT_EDITING_BEE->info:$info"
    bee.setSuperClass(parts.base.type)
    bee.methods.remove(bee.methods.single { it.name == "<init>" })
    bee.fields.add(
        ImmutableField(TEXT_EDITING_BEE, "info", info, AccessFlags.PRIVATE.value or AccessFlags.FINAL.value, null, null, null).toMutable(),
    )
    fun addMethod(name: String, parameters: List<String>, returnType: String, flags: Int, registers: Int, code: String) {
        val method = ImmutableMethod(
            TEXT_EDITING_BEE, name, parameters.map { ImmutableMethodParameter(it, null, null) }, returnType, flags,
            null, null, MutableMethodImplementation(registers),
        ).toMutable()
        method.addInstructionsChecked(0, code)
        bee.methods.add(method)
    }
    // p1 = context, p2 = icon, p3 = name.
    addMethod(
        "<init>", listOf(CONTEXT, "I", "I"), "V", AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value, 5,
        """
            invoke-direct {p0, p1}, ${parts.base.type}-><init>($CONTEXT)V
            new-instance v0, ${parts.newBuilder.definingClass}
            invoke-direct {v0, p1, p2, p3}, ${parts.newBuilder}
        """ + (parts.describe?.let {
            """
            invoke-virtual {v0, p3}, $it
            move-result-object v0
            """
        } ?: "") + """
            invoke-virtual {v0}, ${parts.build}
            move-result-object v0
            iput-object v0, p0, $infoField
            return-void
        """,
    )
    addMethod(
        "getBeeInfo", emptyList(), info, AccessFlags.PUBLIC.value, 2,
        """
            iget-object v0, p0, $infoField
            return-object v0
        """,
    )
    bee.methods.remove(bee.methods.single { it.shape() == "create(${CONTEXT}II)$OBJECT" })
    addMethod(
        "create", listOf(CONTEXT, "I", "I"), OBJECT, AccessFlags.PRIVATE.value or AccessFlags.STATIC.value, 4,
        """
            new-instance v0, $TEXT_EDITING_BEE
            invoke-direct {v0, p0, p1, p2}, $TEXT_EDITING_BEE-><init>(${CONTEXT}II)V
            return-object v0
        """,
    )

    // The toolbar gets our item; TextEditingBee.add does nothing while the switch is off.
    toolbar.addInstructionsChecked(
        made + 3,
        """
            iget-object v$scratch, v${contextRegister - 1}, $itemList
            invoke-static {v$contextRegister, v$scratch}, $TEXT_EDITING_BEE->add($CONTEXT$LIST)V
        """,
    )
    // The layout accepts our item too; every other item keeps the keyboard's own answer.
    layout.addInstructionsChecked(
        test + 1,
        """
            invoke-static {v$answer, v$item}, $TEXT_EDITING_BEE->accepted(Z$OBJECT)Z
            move-result v$answer
        """,
    )
    // Undo and Redo go through the gesture executor.
    finishStub(
        TEXT_EDITING_POPUP, "gesture($STRING)V", 1,
        """
            invoke-static {p0}, $GESTURE_ACTION->valueOf($STRING)$GESTURE_ACTION
            move-result-object p0
            sget-object v0, $executor
            invoke-virtual {v0, p0}, $execute
            return-void
        """,
    )
    // Change case asks for the language. The field is private: open it, nothing else reads it differently for that.
    mutableClassDefBy(language.service).fields.single { it.name == language.holder.name }.let {
        it.setAccessFlags(it.accessFlags and AccessFlags.PRIVATE.value.inv() or AccessFlags.PUBLIC.value)
    }
    finishStub(
        TEXT_EDITING_POPUP, "language(Landroid/inputmethodservice/InputMethodService;)$STRING", 0,
        """
            check-cast p0, ${language.service}
            iget-object p0, p0, ${language.holder}
            invoke-interface {p0}, $LAZY->getValue()$OBJECT
            move-result-object p0
            check-cast p0, ${language.config}
            invoke-virtual {p0}, ${language.getter}
            move-result-object p0
            invoke-virtual {p0}, $LANGUAGE->getLanguageCode()$STRING
            move-result-object p0
            return-object p0
        """,
    )
    // The buttons go away with the keyboard.
    hidden.addInstructionsChecked(0, "invoke-static {}, $TEXT_EDITING_POPUP->hide()V")
    samsungKeyboardControls.register(TEXT_EDITING_PAGE)
    log.info("$what: item added in ${toolbar.sig()}, accepted in ${layout.sig()} (base ${parts.base.type}, info $info)")
}
