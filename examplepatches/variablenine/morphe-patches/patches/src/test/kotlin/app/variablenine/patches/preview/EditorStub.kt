package app.variablenine.patches.preview

import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction12x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

/**
 * The parts of the Reddit app that the preview patch looks at, for the stand-in app:
 * classes of the same form as the app's, with made-up names where the app's are made up
 * by its build, and the app's own where it keeps them.
 */
internal object EditorStub {

    private const val CHARS = "Ljava/lang/CharSequence;"
    private const val OBJECT = "Ljava/lang/Object;"
    private const val LIST = "Ljava/util/List;"
    private val LEAVE = ImmutableInstruction10x(Opcode.RETURN_VOID)

    /** Compose's value of a text field and its state, by what they say of themselves. */
    const val VALUE = "Lstub/tfv;"
    const val STATE = "Lstub/tfs;"

    /** Where Compose makes a text ready for Android. */
    const val LAYOUT = "Lstub/intrinsics;"

    /** The app's editor for comments. This name is the app's own. */
    const val EDITOR = "Lcom/reddit/reply/stub/Composer;"
    const val ELSEWHERE = "Lcom/reddit/other/stub/Composer;"

    /** Everything the patch needs, among things that look like it. */
    fun classes(): Set<ClassDef> = says() + layout() + lookalikes() + editor()

    fun says(): Set<ClassDef> = setOf(
        saying(VALUE, "TextFieldValue(text='"),
        saying(STATE, "TextFieldState(selection="),
    )

    private fun saying(type: String, words: String) = classDef(
        type,
        emptyList(),
        method(
            "toString", emptyList(), "V", 2,
            listOf(ImmutableInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(words)), LEAVE),
            AccessFlags.PUBLIC.value,
        ),
    )

    /**
     * A class made like the one in which Compose makes a text ready: its constructor
     * takes the text and five other things (they arrive in v4 to v9, the object in v3),
     * stores a sequence of characters and has it measured. A jump leads to the
     * instruction that stores.
     *
     * @param stores   how many times a sequence of characters is stored
     * @param measured whether it is handed on with a paint afterwards
     */
    fun layout(type: String = LAYOUT, stores: Int = 1, measured: Boolean = true): ClassDef {
        val field = ImmutableFieldReference(type, "r", CHARS)
        val store = ImmutableInstruction22c(Opcode.IPUT_OBJECT, 0, 3, field)
        val instructions = ArrayList<Instruction>()
        instructions += ImmutableInstruction35c(
            Opcode.INVOKE_DIRECT, 1, 3, 0, 0, 0, 0, ImmutableMethodReference(OBJECT, "<init>", emptyList(), "V"),
        )
        instructions += ImmutableInstruction12x(Opcode.MOVE_OBJECT, 0, 4)
        instructions += ImmutableInstruction11n(Opcode.CONST_4, 1, 0)
        // if-eqz v1, over the nop to the instruction that stores
        instructions += ImmutableInstruction21t(Opcode.IF_EQZ, 1, 3)
        instructions += ImmutableInstruction10x(Opcode.NOP)
        repeat(stores) { instructions += store }
        instructions += if (measured) {
            ImmutableInstruction35c(
                Opcode.INVOKE_STATIC, 2, 0, 1, 0, 0, 0,
                ImmutableMethodReference("Lstub/measure;", "of", listOf(CHARS, "Landroid/text/TextPaint;"), "V"),
            )
        } else {
            ImmutableInstruction35c(
                Opcode.INVOKE_STATIC, 1, 0, 0, 0, 0, 0,
                ImmutableMethodReference("Lstub/measure;", "of", listOf(CHARS), "V"),
            )
        }
        instructions += LEAVE
        return classDef(
            type,
            listOf(ImmutableField(type, "r", CHARS, AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null, null)),
            method(
                "<init>",
                listOf("Ljava/lang/String;", "Lstub/style;", LIST, LIST, "Lstub/fonts;", "Lstub/density;"),
                "V", 10, instructions, AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
            ),
        )
    }

    /** Classes that have something of that place and are not it. */
    fun lookalikes(): Set<ClassDef> = setOf(
        layout("Lstub/storesOnly;", measured = false),
        layout("Lstub/storesTwice;", stores = 2),
        layout("Lstub/storesNothing;", stores = 0),
    )

    /**
     * A function of the editor that draws part of the screen. It is handed a wide number,
     * the text to show and a number (in v4 and v5, v6, v7), hands the text on to code
     * that is not the app's, and gets itself a state for a text field.
     */
    fun editor(type: String = EDITOR): ClassDef = classDef(
        type,
        emptyList(),
        method(
            "field", listOf("J", VALUE, "I"), "V", 8,
            listOf(
                ImmutableInstruction35c(
                    Opcode.INVOKE_STATIC, 1, 6, 0, 0, 0, 0,
                    ImmutableMethodReference("Lstub/compose;", "field", listOf(VALUE), "V"),
                ),
                ImmutableInstruction35c(
                    Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0,
                    ImmutableMethodReference("Lstub/compose;", "remember", emptyList(), STATE),
                ),
                ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                LEAVE,
            ),
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        ),
        // Handed the text as well, but it draws nothing with it: it only passes it around in the app.
        method(
            "passesOn", listOf(VALUE), "V", 1,
            listOf(
                ImmutableInstruction35c(
                    Opcode.INVOKE_STATIC, 1, 0, 0, 0, 0, 0,
                    ImmutableMethodReference("Lcom/reddit/reply/stub/Other;", "takes", listOf(VALUE), "V"),
                ),
                LEAVE,
            ),
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        ),
    )

    private fun method(
        name: String,
        parameters: List<String>,
        returns: String,
        registers: Int,
        instructions: List<Instruction>,
        flags: Int,
    ) = ImmutableMethod(
        "",
        name,
        parameters.map { ImmutableMethodParameter(it, null, null) },
        returns,
        flags,
        null,
        null,
        ImmutableMethodImplementation(registers, instructions, null, null),
    )

    private fun classDef(type: String, fields: List<ImmutableField>, vararg methods: ImmutableMethod): ClassDef =
        ImmutableClassDef(
            type,
            AccessFlags.PUBLIC.value,
            OBJECT,
            null,
            null,
            null,
            fields,
            methods.map {
                ImmutableMethod(type, it.name, it.parameters, it.returnType, it.accessFlags, null, null, it.implementation)
            },
        )
}
