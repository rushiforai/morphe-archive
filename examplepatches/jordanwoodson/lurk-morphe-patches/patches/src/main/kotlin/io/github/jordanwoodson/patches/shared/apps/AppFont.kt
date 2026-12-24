package io.github.jordanwoodson.patches.shared.apps

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.addInstructions
import io.github.jordanwoodson.patches.shared.argumentRegister
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.replaceInstruction
import io.github.jordanwoodson.patches.shared.settings.ChoiceSetting
import io.github.jordanwoodson.patches.shared.settings.Section

private const val APP_FONT = "Lio/github/jordanwoodson/extension/shared/AppFont;"
private const val TYPEFACE = "Landroid/graphics/Typeface;"
private const val PAINT = "Landroid/graphics/Paint;"
private const val TEXT_PAINT = "Landroid/text/TextPaint;"
private const val TEXT_VIEW = "Landroid/widget/TextView;"
private const val REACT_FONTS = "Lcom/facebook/react/common/assets/ReactFontManager;"
private const val REACT_TYPEFACES = "Lcom/facebook/react/views/text/ReactTypefaceUtils;"
private const val REACT_TEXT = "Lcom/facebook/react/views/text/ReactTextViewManager;"

/** AppCompat's own text views, which layouts, Material and React Native build on. An app has the ones it uses. */
private val APPCOMPAT_VIEWS = listOf(
    "TextView", "Button", "EditText", "CheckedTextView", "CheckBox", "RadioButton", "AutoCompleteTextView",
    "MultiAutoCompleteTextView",
).map { "Landroidx/appcompat/widget/AppCompat$it;" }

/** The settings of App font in [app], the same in every app. [more] is what App font leaves alone there. */
internal fun appFontSettings(app: String, more: String = "") = listOf(
    ChoiceSetting("app_font", "App font",
        "The font of the whole app. Your own can be a TTF or OTF file of up to 64 MB.$more", Section.INTERFACE, "0",
        listOf("$app's font" to "0", "Phone's font" to "1", "Your own font file" to "2"), restart = true, fontFile = "2"),
    ChoiceSetting("emoji_font", "Emojis",
        "The emojis in the whole app, also in chat. Your own can be a TTF or OTF file of up to 64 MB. With the app's own " +
            "font this needs Android 12 or later.", Section.INTERFACE, "0",
        listOf("Phone's emojis" to "0", "Your own font file" to "1"), restart = true, fontFile = "1"),
)

/**
 * Sends every typeface the app sets through the extension, which answers one of the chosen font: the app's own calls
 * of setTypeface on a Paint (Compose, React Native and spans draw with one) or on a text view, and the calls Android's
 * TextView makes itself for a layout's font, through overrides in AppCompat's text views. A new TextPaint starts with
 * the chosen font: React Native measures text without a font of its own with one it sets no typeface on, while the view
 * that draws it has the chosen font, and the text would be cut. [skip] names packages whose calls stay, as
 * "Lcom/example/".
 */
internal fun BytecodePatchContext.replaceTypefaces(vararg skip: String) {
    val textViews = mutableMapOf<String, Boolean>()
    fun inherits(type: String, wanted: String): Boolean {
        var current: String? = type
        while (current != null) {
            if (current == wanted) return true
            // Android's own text views and paints aren't in the APK.
            if (current.startsWith("Landroid/")) {
                return if (wanted == PAINT) current == TEXT_PAINT else current.startsWith("Landroid/widget/")
            }
            current = classDefByOrNull(current)?.superclass
        }
        return false
    }

    /** The extension's stand-in for this call, or null for any other instruction. */
    fun Instruction.standIn(): String? {
        if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return null
        val call = (this as ReferenceInstruction).reference as? MethodReference ?: return null
        if (call.name != "setTypeface") return null
        val parameters = call.parameterTypes.joinToString("")
        return when {
            call.returnType == TYPEFACE && parameters == TYPEFACE && inherits(call.definingClass, PAINT) ->
                "$APP_FONT->setTypeface($PAINT$TYPEFACE)$TYPEFACE"
            call.returnType == "V" && (parameters == TYPEFACE || parameters == TYPEFACE + "I") &&
                textViews.getOrPut(call.definingClass) { inherits(call.definingClass, TEXT_VIEW) } ->
                "$APP_FONT->setTypeface($TEXT_VIEW$parameters)V"
            else -> null
        }
    }

    /** The new TextPaint of a constructor call, which draws and measures in Android's default until it gets a typeface. */
    fun Instruction.newPaint(): Int? {
        if (opcode != Opcode.INVOKE_DIRECT && opcode != Opcode.INVOKE_DIRECT_RANGE) return null
        val call = (this as ReferenceInstruction).reference as? MethodReference ?: return null
        // A copy of another paint has that one's typeface.
        val fresh = call.definingClass == TEXT_PAINT && call.name == "<init>" && call.parameterTypes.joinToString("") in setOf("", "I")
        return if (fresh) callRegisters()[0] else null
    }

    val callers = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lio/github/jordanwoodson/") || skip.any { classDef.type.startsWith(it) }) return@classDefForEach
        val calls = classDef.methods.any { method ->
            method.implementation?.instructions?.any { it.standIn() != null || it.newPaint() != null } == true
        }
        if (calls) callers += classDef.type
    }
    var paints = 0
    for (type in callers) {
        for (method in mutableClassDefBy(type).methods) {
            val code = method.implementation?.instructions?.toList() ?: continue
            // From the end, so an added call moves nothing that is still to be looked at.
            for (index in code.indices.reversed()) {
                val instruction = code[index]
                instruction.newPaint()?.let { method.addInstructions(index + 1, invokeStatic("$APP_FONT->created($PAINT)V", it)) }
                val standIn = instruction.standIn() ?: continue
                method.replaceInstruction(index, invokeStatic(standIn, *instruction.callRegisters()))
                if (PAINT in standIn) paints++
            }
        }
    }
    if (paints == 0) throw PatchException("Lurk: the app sets no typeface on a Paint any more")
    Locators.record("app_font.callers", callers.sorted().joinToString(" "))

    val views = APPCOMPAT_VIEWS.filter { classDefByOrNull(it) != null }
    if (views.none { it.endsWith("TextView;") }) throw PatchException("Lurk: AppCompat's text view is missing or renamed")
    for (view in views) for (parameters in listOf(TYPEFACE, TYPEFACE + "I")) mutableClassDefBy(view).askForTypeface(parameters)

    if (classDefByOrNull(REACT_TEXT) != null) {
        val create = mutableClassDefBy(REACT_TEXT).methods.singleOrNull {
            it.name == "createViewInstance" && inherits(it.returnType, TEXT_VIEW)
        } ?: throw PatchException("Lurk: React Native makes its text views another way")
        create.beforeReturns { invokeStatic("$APP_FONT->drawAsMeasured($TEXT_VIEW)V", it) }
    }
}

/** Runs [code] with the register of the returned object at each return, in its place, so a jump to it runs the code too. */
private fun MutableMethod.beforeReturns(code: (Int) -> String) {
    val returns = implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }
    for (index in returns.reversed()) {
        val register = getInstruction<OneRegisterInstruction>(index).registerA
        replaceInstruction(index, code(register))
        addInstructions(index + 1, "return-object v$register")
    }
}

private fun Instruction.callRegisters(): IntArray = when (this) {
    is RegisterRangeInstruction -> IntArray(registerCount) { startRegister + it }
    is FiveRegisterInstruction -> intArrayOf(registerC, registerD, registerE).copyOf(registerCount)
    else -> throw PatchException("Lurk: unexpected call $opcode")
}

/** setTypeface([parameters]) of this text view asks the extension first; it is added when the class has none. */
private fun MutableClass.askForTypeface(parameters: String) {
    fun ask(register: Int) = invokeStatic("$APP_FONT->typeface($TYPEFACE)$TYPEFACE", register) + "\nmove-result-object v$register"
    val own = methods.singleOrNull { it.name == "setTypeface" && it.parameterTypes.joinToString("") == parameters }
    if (own != null) {
        own.addInstructions(0, ask(own.argumentRegister(0, TYPEFACE)))
        return
    }
    val types = if (parameters == TYPEFACE) listOf(TYPEFACE) else listOf(TYPEFACE, "I")
    val registers = types.size + 1
    methods.add(
        ImmutableMethod(
            type, "setTypeface", types.map { ImmutableMethodParameter(it, null, null) }, "V",
            AccessFlags.PUBLIC.value, null, null, MutableMethodImplementation(registers),
        ).toMutable().apply {
            addInstructions(0, """
                ${ask(1)}
                invoke-super { ${(0 until registers).joinToString { "v$it" }} }, $superclass->setTypeface($parameters)V
                return-void
            """)
        },
    )
}

/**
 * Tells the extension which typefaces React Native loads for a font of icons, by the family's name. The name is told at
 * the start, where its register still holds it, and the typeface at each return. With Android's bold text on, React
 * Native makes a bolder typeface from each one, which wouldn't be known as one of icons: those keep their weight.
 */
internal fun BytecodePatchContext.markIconFonts() {
    fun Method.loads() = name == "getTypeface" && returnType == TYPEFACE && parameterTypes.size == 3 &&
        parameterTypes[0].toString() == "Ljava/lang/String;" && !parameterTypes[1].toString().let { it == "I" }
    val load = mutableClassDefBy(REACT_FONTS).methods.singleOrNull { it.loads() }
        ?: throw PatchException("Lurk: React Native's font manager changed")
    load.beforeReturns { invokeStatic("$APP_FONT->loaded($TYPEFACE)V", it) }
    load.addInstructions(0, invokeStatic("$APP_FONT->family(Ljava/lang/String;)V", load.argumentRegister(0, "Ljava/lang/String;")))

    val adjust = mutableClassDefBy(REACT_TYPEFACES).methods.singleOrNull {
        it.name == "applyFontWeightAdjustment" && AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.parameterTypes.joinToString("") == TYPEFACE + "I"
    } ?: throw PatchException("Lurk: React Native adjusts font weights another way")
    val adjustment = adjust.argumentRegister(1, "I")
    adjust.addInstructions(0, invokeStatic("$APP_FONT->adjustment(${TYPEFACE}I)I", adjust.argumentRegister(0, TYPEFACE), adjustment) +
        "\nmove-result v$adjustment")
}
