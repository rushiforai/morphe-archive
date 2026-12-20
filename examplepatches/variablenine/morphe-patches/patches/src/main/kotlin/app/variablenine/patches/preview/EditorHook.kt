package app.variablenine.patches.preview

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.util.MethodUtil

// Reddit's editor for comments is drawn by Jetpack Compose, whose classes have other
// names in every version of the app. Nothing here goes by a name of Compose's. Each place
// is found by what it does, and by the few words Compose's classes say of themselves.
//
// Two kinds of places are changed.
//
// One is where Compose turns a text it is about to draw into the form Android lays out
// (AndroidParagraphIntrinsics, in Compose's sources). Every text in the app passes there.
// The extension gets a look at it and hands back the same text, or, for the comment that
// is being written, the same letters with the marks of how they will be drawn.
//
// The other is the editor, which tells the extension which text is its own: where it is
// put together with the text it shows (a TextFieldValue), and where it gets the place it
// keeps its text in (a TextFieldState). The app has both forms.

private const val OURS = "Lapp/variablenine/archive/"
internal const val PREVIEW = "${OURS}editor/Preview;"
private const val CHARS = "Ljava/lang/CharSequence;"
private const val PAINT = "Landroid/text/TextPaint;"
private const val LIST = "Ljava/util/List;"
private const val OBJECT = "Ljava/lang/Object;"

private val STYLED = ImmutableMethodReference(PREVIEW, "styled", listOf(CHARS), CHARS)
private val VALUE = ImmutableMethodReference(PREVIEW, "value", listOf(OBJECT), "V")
private val STATE = ImmutableMethodReference(PREVIEW, "state", listOf(OBJECT), "V")

/** What Compose's value of a text field says of itself, and its state. Compiled in as they stand. */
private const val VALUE_SAYS = "TextFieldValue(text='"
private const val STATE_SAYS = "TextFieldState(selection="

/** Where the app's code for writing a comment is. These names are the app's own, and it keeps them. */
private const val EDITORS = "Lcom/reddit/reply/"
private const val APP = "Lcom/reddit/"

private fun call(instruction: Instruction?): MethodReference? =
    (instruction as? ReferenceInstruction)?.reference as? MethodReference

/** Where a text is put into the form Android lays out: the instruction that stores it. */
internal class TextLayout(val classDef: ClassDef, val made: Method, val index: Int) {
    /** Hands the text to the extension on its way into the field, and stores what comes back. */
    fun hook() {
        val instructions = made.implementation!!.instructions.toList()
        val stores = instructions[index] as TwoRegisterInstruction
        if (call(instructions.getOrNull(index - 2))?.definingClass == PREVIEW) return
        val text = stores.registerA
        val method = mutableClassDefBy(classDef).methods.first { MethodUtil.methodSignaturesMatch(it, made) }
        // In place of the instruction that stores, which follows again after the call:
        // whatever jumps to it arrives at the call first.
        method.replaceInstruction(index, BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, text, 1, STYLED))
        method.addInstruction(index + 1, BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, text))
        method.addInstruction(
            index + 2,
            BuilderInstruction22c(
                Opcode.IPUT_OBJECT, text, stores.registerB, (stores as ReferenceInstruction).reference,
            ),
        )
    }
}

/**
 * Every place in the app that looks like the one where Compose makes a text ready for
 * Android: a constructor that takes a text, something, two lists and two more things,
 * stores exactly one sequence of characters in its own object, and afterwards hands that
 * sequence on together with the paint it will be drawn with, to be measured. There is to
 * be exactly one. Whoever calls this decides what any other number means.
 */
internal fun textLayouts(): List<TextLayout> {
    val places = ArrayList<TextLayout>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(OURS)) return@classDefForEach
        if (classDef.fields.none { it.type == CHARS && !AccessFlags.STATIC.isSet(it.accessFlags) }) {
            return@classDefForEach
        }
        for (method in classDef.methods) {
            if (method.name != "<init>") continue
            val takes = method.parameterTypes.map { it.toString() }
            if (takes.size != 6 || takes[0] != "Ljava/lang/String;" || takes[2] != LIST || takes[3] != LIST) continue
            if (!takes[1].startsWith("L") || !takes[4].startsWith("L") || !takes[5].startsWith("L")) continue
            val instructions = method.implementation?.instructions?.toList() ?: continue
            val stores = instructions.withIndex().filter { (_, instruction) ->
                val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                instruction.opcode == Opcode.IPUT_OBJECT && field != null &&
                    field.definingClass == classDef.type && field.type == CHARS
            }
            if (stores.size != 1) continue
            val index = stores.single().index
            // Kept in a register the instructions around it can name.
            if ((instructions[index] as TwoRegisterInstruction).registerA > 255) continue
            val measured = instructions.drop(index + 1).any { later ->
                val takesThen = call(later)?.parameterTypes?.map { it.toString() } ?: return@any false
                takesThen.firstOrNull() == CHARS && PAINT in takesThen
            }
            if (measured) places += TextLayout(classDef, method, index)
        }
    }
    return places
}

/** A place in the editor that can tell the extension which text is the editor's. */
internal class EditorPlace(
    val classDef: ClassDef,
    val method: Method,
    /** In front of which instruction the extension is told. */
    val index: Int,
    /** Where the thing it is told about is at that point. */
    val register: Int,
    private val told: MethodReference,
) {
    fun hook() {
        val instructions = method.implementation!!.instructions.toList()
        if (call(instructions.getOrNull(index))?.definingClass == PREVIEW) return
        mutableClassDefBy(classDef).methods.first { MethodUtil.methodSignaturesMatch(it, method) }
            .addInstruction(index, BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, register, 1, told))
    }
}

/** The one class of the app that says this of itself, if there is exactly one. */
private fun saying(words: String): String? =
    classDefByStrings(words).filterNot { it.type.startsWith(OURS) }.singleOrNull()?.type

/**
 * The places in the app's code for writing a comment where the editor's text is known.
 *
 * One kind is a function that draws part of the screen, is handed the text to show as a
 * value, and hands that value on to code that is not the app's own, which draws the
 * field: at its start the value is in the register it arrived in. The other kind is any
 * call there that returns a state for a text field: behind the instruction that takes
 * what the call returned.
 *
 * In the order in which they are to be changed: within a method from its end to its start,
 * so that the places before one that was changed are where they were counted.
 */
internal fun editorPlaces(): List<EditorPlace> {
    val value = saying(VALUE_SAYS)
    val state = saying(STATE_SAYS)
    val places = ArrayList<EditorPlace>()
    if (value == null && state == null) return places
    classDefForEach { classDef ->
        if (!classDef.type.startsWith(EDITORS)) return@classDefForEach
        for (method in classDef.methods) {
            val code = method.implementation ?: continue
            val instructions = code.instructions.toList()
            val inMethod = ArrayList<EditorPlace>()
            if (state != null) {
                instructions.forEachIndexed { index, instruction ->
                    if (call(instruction)?.returnType != state) return@forEachIndexed
                    val takes = instructions.getOrNull(index + 1) ?: return@forEachIndexed
                    if (takes.opcode != Opcode.MOVE_RESULT_OBJECT) return@forEachIndexed
                    inMethod += EditorPlace(
                        classDef, method, index + 2, (takes as OneRegisterInstruction).registerA, STATE,
                    )
                }
            }
            inMethod.reverse()
            val takes = method.parameterTypes.map { it.toString() }
            if (value != null && AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
                takes.count { it == value } == 1 &&
                instructions.any { instruction ->
                    val called = call(instruction) ?: return@any false
                    (instruction.opcode == Opcode.INVOKE_STATIC || instruction.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                        !called.definingClass.startsWith(APP) && called.returnType == "V" &&
                        called.parameterTypes.firstOrNull()?.toString() == value
                }
            ) {
                var register = code.registerCount - MethodUtil.getParameterRegisterCount(method)
                for (type in takes) {
                    if (type == value) break
                    register += if (type == "J" || type == "D") 2 else 1
                }
                inMethod += EditorPlace(classDef, method, 0, register, VALUE)
            }
            places += inMethod
        }
    }
    return places
}
