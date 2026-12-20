package app.variablenine.patches.archive

import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableExceptionHandler
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.ImmutableTryBlock
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21s
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

/**
 * The parts of the Reddit app's own code that the patch looks at before it changes
 * anything, for the stand-in app: classes of the same form, with made-up names, as the
 * app's are after its build has renamed them.
 */
internal object ReadingStub {

    private const val JSON_READER = "Lstub/a;"
    private const val STATIC = 0x0008 // AccessFlags.STATIC
    private val PUBLIC_STATIC = AccessFlags.PUBLIC.value or STATIC

    /** The names under which the app asks for the two lists, each mentioned by one class. */
    fun operations(vararg names: String = arrayOf("SubmittedPostsFeedSdui", "SubmittedComments")): Set<ClassDef> =
        names.mapIndexed { i, name ->
            classDef(
                "Lstub/op$i;",
                method("name", emptyList(), 1, listOf(constString(0, name), ImmutableInstruction10x(Opcode.RETURN_VOID))),
            )
        }.toSet()

    /**
     * Code that reads one kind of object.
     *
     * @param names     every field it knows
     * @param insistsOn the fields it reports as missing
     * @param report    the method the missing field is reported to, as class and parameter type
     */
    fun reader(
        type: String,
        names: List<String>,
        insistsOn: List<String>,
        report: Pair<String, String> = "Lstub/b;" to JSON_READER,
    ): ClassDef {
        val initialiser = names.map { constString(0, it) } + ImmutableInstruction10x(Opcode.RETURN_VOID)
        // One register to work with (v0), then the reader the method is handed (v1).
        val read = insistsOn.flatMap { name ->
            listOf(
                constString(0, name),
                ImmutableInstruction35c(
                    Opcode.INVOKE_STATIC, 2, 1, 0, 0, 0, 0,
                    ImmutableMethodReference(report.first, "c", listOf(report.second, "Ljava/lang/String;"), "V"),
                ),
            )
        } + ImmutableInstruction10x(Opcode.RETURN_VOID)
        return classDef(
            type,
            method("<clinit>", emptyList(), 1, initialiser, PUBLIC_STATIC or AccessFlags.CONSTRUCTOR.value),
            method("a", listOf(JSON_READER), 2, read),
        )
    }

    /** The app's code for the top line of a post, as it is in Reddit 2026.40.0. */
    fun metadataCell(type: String = "Lstub/uuu;", alsoInsistsOn: List<String> = emptyList()): ClassDef = reader(
        type,
        names = listOf(
            "id", "publisherAttribution", "createdAt", "authorName", "color", "detailsString", "detailsLink",
            "iconPath", "iconShape", "isJoinButtonShown", "joinSubredditId", "isOverflowButtonHidden", "mediaPath",
            "mediaDomain", "isRecommended", "statusIndicators", "isBrandAffiliate", "viewCount", "modUserNoteLabel",
            "trend",
        ) + alsoInsistsOn,
        insistsOn = listOf(
            "isBrandAffiliate", "statusIndicators", "isRecommended", "isOverflowButtonHidden", "isJoinButtonShown",
            "iconShape", "iconPath", "color", "createdAt", "id",
        ) + alsoInsistsOn,
    )

    /**
     * A constructor of the app's keeper of settings, as the app's build may have left it.
     *
     * @param registers all of them: the ones to work with, then the object that is being
     *                  made, then the parameters
     */
    class Made(
        val parameters: List<String>,
        val registers: Int,
        val catches: Boolean,
        val instructions: List<Instruction>,
    ) {
        companion object {
            private fun superCall(register: Int): Instruction = ImmutableInstruction35c(
                Opcode.INVOKE_DIRECT, 1, register, 0, 0, 0, 0,
                ImmutableMethodReference("Ljava/lang/Object;", "<init>", emptyList(), "V"),
            )

            private val leave: Instruction get() = ImmutableInstruction10x(Opcode.RETURN_VOID)

            /** As in Reddit 2026.40.0: no register besides the object (v0) and the parameters. */
            fun plain(vararg parameters: String = arrayOf("Ljava/lang/Object;")) =
                Made(parameters.toList(), 1 + parameters.size, false, listOf(superCall(0), leave))

            /** Two registers to work with below the object (v2), and two ways out, one of them jumped to. */
            fun twoWaysOut() = Made(
                listOf("Ljava/lang/Object;"), 4, false,
                // The call takes three code units and the jump two, so the second return is three units on.
                listOf(superCall(2), ImmutableInstruction21t(Opcode.IF_EQZ, 3, 3), leave, leave),
            )

            /** One register to work with below the object (v1), and no parameters. */
            fun oneToSpare() = Made(emptyList(), 2, false, listOf(superCall(1), leave))

            /** Nothing but the object: no second register for the call. */
            fun single() = Made(emptyList(), 1, false, listOf(superCall(0), leave))

            /** Catches what the constructor above it throws. */
            fun catching() = Made(listOf("Ljava/lang/Object;"), 2, true, listOf(superCall(0), leave))

            /** Puts something else where the object was, once it no longer needs the object. */
            fun reusingItsRegister() = Made(
                listOf("Ljava/lang/Object;"), 2, false,
                listOf(superCall(0), ImmutableInstruction11n(Opcode.CONST_4, 0, 0), leave),
            )

            /** The same with a number that takes two registers, the object's being the second. */
            fun reusingItsRegisterForAWideNumber() = Made(
                emptyList(), 2, false,
                listOf(superCall(1), ImmutableInstruction21s(Opcode.CONST_WIDE_16, 0, 0), leave),
            )
        }
    }

    /**
     * The object that keeps the account's settings. What the patch knows it by is its
     * method that says whether mature content is shown, here under the name [getter].
     */
    fun settings(
        type: String = "Lstub/keeper;",
        getter: String = "j",
        vararg constructors: Made = arrayOf(Made.plain()),
    ): ClassDef = classDef(
        type,
        *constructors.map { made ->
            val catches = if (made.catches) {
                // Around the call of the constructor above, caught where this one returns.
                listOf(ImmutableTryBlock(0, 3, listOf(ImmutableExceptionHandler(null, 3))))
            } else {
                null
            }
            ImmutableMethod(
                "",
                "<init>",
                made.parameters.map { ImmutableMethodParameter(it, null, null) },
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
                null,
                null,
                ImmutableMethodImplementation(made.registers, made.instructions, catches, null),
            )
        }.toTypedArray(),
        saysWhetherMatureIsShown(getter),
    )

    /**
     * Things that look like the keeper of settings in one respect and are not it. A
     * patch that took one of them for it would ask the wrong question.
     */
    fun lookalikes(type: String = "Lstub/lookalikes;"): ClassDef = classDef(
        type,
        // Not asked of an object.
        saysWhetherMatureIsShown("a", flags = PUBLIC_STATIC, registers = 1),
        // Knows the name of the setting and never asks the account.
        saysWhetherMatureIsShown("b", asksTheAccount = false),
        // Asks the account and does not know the setting by its stored name.
        saysWhetherMatureIsShown("c", knowsTheName = false),
        // Takes something.
        saysWhetherMatureIsShown("d", parameters = listOf("I"), registers = 3),
    )

    private fun saysWhetherMatureIsShown(
        name: String,
        flags: Int = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
        parameters: List<String> = emptyList(),
        registers: Int = 2,
        knowsTheName: Boolean = true,
        asksTheAccount: Boolean = true,
    ): ImmutableMethod {
        val instructions = ArrayList<Instruction>()
        if (knowsTheName) instructions += constString(0, "nsfw_over18_enabled")
        instructions += ImmutableInstruction11n(Opcode.CONST_4, 0, 0)
        if (asksTheAccount) {
            instructions += ImmutableInstruction35c(
                Opcode.INVOKE_VIRTUAL, 1, 0, 0, 0, 0, 0,
                ImmutableMethodReference("Lcom/reddit/domain/model/AccountPreferences;", "getOver18", emptyList(), "Z"),
            )
            instructions += ImmutableInstruction11x(Opcode.MOVE_RESULT, 0)
        }
        instructions += ImmutableInstruction11x(Opcode.RETURN, 0)
        return ImmutableMethod(
            "",
            name,
            parameters.map { ImmutableMethodParameter(it, null, null) },
            "Z",
            flags,
            null,
            null,
            ImmutableMethodImplementation(registers, instructions, null, null),
        )
    }

    const val MENU = "Lstub/menu;"
    const val CHOICE = "Lstub/choice;"
    private const val ENTRY = "Lstub/entry;"

    /**
     * The app's sort menu: an entry and a choice, which say what they are when printed,
     * and the menu, which is made from a screen, a list and two entries.
     *
     * @param menuRegisters all registers of the menu's constructor. It takes eight things,
     *                      so with more than seven to work with they lie too high for a call
     * @param menuCatches   whether that constructor catches
     * @param menus         how many classes are made like the menu
     */
    fun sortMenu(menuRegisters: Int = 20, menuCatches: Boolean = false, menus: Int = 1): Set<ClassDef> {
        fun says(text: String) =
            method("toString", emptyList(), 2, listOf(constString(0, text), ImmutableInstruction10x(Opcode.RETURN_VOID)),
                AccessFlags.PUBLIC.value)
        fun made(parameters: List<String>, registers: Int, catches: Boolean = false) = ImmutableMethod(
            "",
            "<init>",
            parameters.map { ImmutableMethodParameter(it, null, null) },
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
            null,
            null,
            ImmutableMethodImplementation(
                registers,
                listOf(
                    ImmutableInstruction35c(
                        Opcode.INVOKE_DIRECT, 1, registers - parameters.size - 1, 0, 0, 0, 0,
                        ImmutableMethodReference("Ljava/lang/Object;", "<init>", emptyList(), "V"),
                    ),
                    ImmutableInstruction10x(Opcode.RETURN_VOID),
                ),
                if (catches) listOf(ImmutableTryBlock(0, 3, listOf(ImmutableExceptionHandler(null, 3)))) else null,
                null,
            ),
        )
        val menuTakes = listOf(
            "Ljava/lang/Object;", "Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/String;",
            "Ljava/util/ArrayList;", ENTRY, ENTRY, "Ljava/lang/Object;",
        )
        return setOf(
            classDef(
                ENTRY,
                made(listOf("Ljava/lang/Integer;", "I", "Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Integer;"), 6),
                says("SortOption(iconAttrResId="),
            ),
            // No register besides the object (v0) and what it is made from (v1, v2).
            classDef(CHOICE, made(listOf(ENTRY, "Ljava/lang/Object;"), 3), says("SortSelection(sortOption=")),
        ) + (0 until menus).map { i ->
            classDef(if (i == 0) MENU else "Lstub/menu$i;", made(menuTakes, menuRegisters, menuCatches))
        }
    }

    const val MORPHE_SCREEN = "Lapp/morphe/extension/reddit/settings/preference/RedditPreferenceFragment;"

    /**
     * Stands in for the settings screen of the official Morphe patches, as far as these
     * patches look at it: a class by that name with a method that builds the screen. That
     * method has three registers, so the screen itself arrives in v2.
     *
     * @param goesOverItsPages    whether the method asks which form the screen has before it returns
     * @param reusesItsRegister   whether the method puts something else where the screen arrived
     * @param twoWaysOut          whether it returns in two places
     */
    fun morpheScreen(
        goesOverItsPages: Boolean = true,
        reusesItsRegister: Boolean = false,
        twoWaysOut: Boolean = false,
    ): ClassDef {
        val leave = ImmutableInstruction10x(Opcode.RETURN_VOID)
        val instructions = ArrayList<Instruction>()
        instructions += ImmutableInstruction11n(Opcode.CONST_4, if (reusesItsRegister) 2 else 0, 0)
        if (twoWaysOut) {
            // if-eqz v0 over the first way out
            instructions += ImmutableInstruction21t(Opcode.IF_EQZ, 0, 3)
            instructions += leave
        }
        if (goesOverItsPages) {
            instructions += ImmutableInstruction35c(
                Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0,
                ImmutableMethodReference("Lstub/style;", "isModernStyle", emptyList(), "Z"),
            )
            instructions += ImmutableInstruction11x(Opcode.MOVE_RESULT, 0)
        }
        instructions += leave
        return classDef(MORPHE_SCREEN, method("initialize", emptyList(), 3, instructions, AccessFlags.PROTECTED.value))
    }

    private fun constString(register: Int, text: String): Instruction =
        ImmutableInstruction21c(Opcode.CONST_STRING, register, ImmutableStringReference(text))

    private fun method(
        name: String,
        parameters: List<String>,
        registers: Int,
        instructions: List<Instruction>,
        flags: Int = PUBLIC_STATIC,
    ) = ImmutableMethod(
        "",
        name,
        parameters.map { ImmutableMethodParameter(it, null, null) },
        "V",
        flags,
        null,
        null,
        ImmutableMethodImplementation(registers, instructions, null, null),
    )

    private fun classDef(type: String, vararg methods: ImmutableMethod): ClassDef = ImmutableClassDef(
        type,
        AccessFlags.PUBLIC.value,
        "Ljava/lang/Object;",
        null,
        null,
        null,
        null,
        methods.map { ImmutableMethod(type, it.name, it.parameters, it.returnType, it.accessFlags, null, null, it.implementation) },
    )
}
