/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.fakh.patches.github.shared.Constants.DELETE_BRANCHES
import app.fakh.patches.shared.methodsWith
import app.fakh.patches.shared.register
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val DELETE_CLASS = "Lapp/fakh/extension/github/BranchDelete;"

private const val SOURCE = "Lapp/fakh/extension/github/BranchDelete\$Source;"

private const val ACTIONS = "Lapp/fakh/extension/github/BranchDelete\$Actions;"

private const val SELECT = "Lapp/fakh/extension/github/BranchDelete\$Select;"

private const val CLICK = "Lapp/fakh/extension/github/BranchDelete\$Click;"

private const val BRANCH_SHEETS = "Lcom/github/android/repository/branches/"

private const val OBJECT_TYPE = "Ljava/lang/Object;"

private const val STRING_TYPE = "Ljava/lang/String;"

/** The branch picker screen, which every picker sheet draws. */
private class PickerScreen(val screen: MethodReference) {
    val sai get() = screen.parameterTypes[2].toString()
    val jbi get() = screen.parameterTypes[4].toString()
    val uai get() = screen.parameterTypes[7].toString()
    val composer get() = screen.parameterTypes[11].toString()
}

/** The picker screen, found from the sheets that draw it: the one 14-parameter function they all call. */
private fun pickerScreen(): PickerScreen {
    val sheets = listOf("BranchPickerBottomSheet", "BranchPickerWithContributeBottomSheet", "BranchPickerSaveableBottomSheet")
    val calls = mutableSetOf<MethodReference>()
    sheets.forEach { sheet ->
        val sheetClass = mutableClassDefBy("$BRANCH_SHEETS$sheet;")
        // The sheet's content is a lambda class that it builds and the screen is called from.
        val lambdas = sheetClass.methods.flatMap { it.instructions }.filter { it.opcode == Opcode.NEW_INSTANCE }
            .mapNotNull { it.typeReference }.filter { it != sheetClass.type }.distinct()
        lambdas.forEach { type ->
            // Types of the framework are not classes of the app.
            val lambda = runCatching { mutableClassDefBy(type) }.getOrNull() ?: return@forEach
            lambda.methods.flatMap { it.instructions }.forEach { instruction ->
                val called = instruction.method ?: return@forEach
                if (instruction.opcode == Opcode.INVOKE_STATIC_RANGE && called.returnType == "V" &&
                    called.parameterTypes.size == 14 && called.definingClass != type
                ) {
                    calls += called
                }
            }
        }
    }
    return PickerScreen(calls.singleOrNull() ?: throw PatchException("Expected one branch picker screen, found $calls"))
}

/** Adds the interface [type] to the extension class [name] and what it needs to be called by the app. */
private fun implement(name: String, type: String) {
    mutableClassDefBy(name).interfaces.add(type)
}

/** Replaces the extension's `native` stand-ins with bodies that call the app's own functions. */
private fun fillStubs(screen: PickerScreen, button: MethodReference) {
    val extension = mutableClassDefBy(DELETE_CLASS)
    extension.methods.removeIf {
        it.name in setOf("icon", "slot", "callback", "contributeButton", "newState", "readState", "setState", "drawBox", "back", "restyle")
    }
    val composer = screen.composer
    val tag = "Ljava/lang/Object;"
    addMethod(
        DELETE_CLASS, "icon", listOf(tag, "I", tag, "I"), "V", 12,
        """
            check-cast p2, ${screen.sai}
            check-cast p0, $composer
            # A group of its own per icon, so that a button keeps no press or ripple of the one it replaces.
            invoke-virtual { p0, p3 }, $composer->b0(I)V
            sget-object v0, Lodo;->q:Lodo;
            const/4 v1, 0x0
            const/4 v2, 0x0
            const/4 v3, 0x0
            move-object v4, p2
            const/16 v5, 0xf
            invoke-static/range { v0 .. v5 }, Lue6;->p(Lrdo;ZLjava/lang/String;Lwry;${screen.sai}I)Lrdo;
            move-result-object v2
            const/high16 v3, 0x41400000
            invoke-static { v2, v3 }, Lqp90;->t(Lrdo;F)Lrdo;
            move-result-object v2
            const/4 v3, 0x0
            invoke-static { p1, v3, p0 }, Ltpp;->E(II$composer)Lrbq;
            move-result-object v0
            const/4 v1, 0x0
            sget-object v3, Lxbi;->c:Ldte;
            invoke-virtual { p0, v3 }, $composer->j(Lnds;)Ljava/lang/Object;
            move-result-object v3
            check-cast v3, Lihi;
            iget-wide v3, v3, Lihi;->G:J
            move-object v5, p0
            const/4 v6, 0x0
            const/4 v7, 0x0
            invoke-static/range { v0 .. v7 }, Ltij;->b(Lrbq;Ljava/lang/String;Lrdo;J${composer}II)V
            const/4 v1, 0x0
            invoke-virtual { p0, v1 }, $composer->q(Z)V
            return-void
        """,
        static = true,
    )
    // A copy of a text style with another color: the app's TextStyle.copy, as named in 1.287.0.
    addMethod(
        DELETE_CLASS, "restyle", listOf(tag, "J"), tag, 19,
        """
            check-cast p0, Leh30;
            move-object/from16 v0, p0
            move-wide/from16 v1, p1
            const-wide/16 v3, 0x0
            const/4 v5, 0x0
            const/4 v6, 0x0
            const/4 v7, 0x0
            const-wide/16 v8, 0x0
            const/4 v10, 0x0
            const-wide/16 v11, 0x0
            const/4 v13, 0x0
            const/4 v14, 0x0
            const v15, 0xFFFFFE
            invoke-static/range { v0 .. v15 }, Leh30;->b(Leh30;JJLx1i;Ls1i;Lv0i;JIJLatq;Lr8l;I)Leh30;
            move-result-object v0
            return-object v0
        """,
        static = true,
    )
    // The app's back handler (BackHandler(enabled, onBack)), as named in 1.287.0.
    addMethod(
        DELETE_CLASS, "back", listOf(tag, tag), "V", 5,
        """
            check-cast p0, $composer
            check-cast p1, ${screen.sai}
            const/4 v0, 0x0
            const/4 v1, 0x0
            const/4 v2, 0x1
            invoke-static { v0, v1, p1, p0, v2 }, Lhuj;->c(II${screen.sai}${composer}Z)V
            return-void
        """,
        static = true,
    )
    // A check box of the app, in the place of a row's badge: padded as the badge is, and in the colors it has.
    addMethod(
        DELETE_CLASS, "drawBox", listOf(tag, "I"), "V", 10,
        """
            check-cast p0, $composer
            sget-object v0, Lodo;->q:Lodo;
            const/high16 v1, 0x41000000
            const/4 v2, 0x0
            const/4 v3, 0x2
            invoke-static { v0, v1, v2, v3 }, Lqp90;->v(Lrdo;FFI)Lrdo;
            move-result-object v2
            const/4 v3, 0x0
            invoke-static { p1, v3, p0 }, Ltpp;->E(II$composer)Lrbq;
            move-result-object v0
            const/4 v1, 0x0
            sget-wide v3, Lln8;->g:J
            move-object v5, p0
            const/4 v6, 0x0
            const/4 v7, 0x0
            invoke-static/range { v0 .. v7 }, Ltij;->b(Lrbq;Ljava/lang/String;Lrdo;J${composer}II)V
            return-void
        """,
        static = true,
    )
    // A mutableStateOf of the UI toolkit, as named in 1.287.0.
    addMethod(
        DELETE_CLASS, "newState", listOf(), tag, 4,
        """
            new-instance v0, Ladq;
            const/4 v1, 0x0
            invoke-static { v1 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v1
            sget-object v2, Lity;->D:Lity;
            invoke-direct { v0, v1, v2 }, Ladq;-><init>(Ljava/lang/Object;Lgj10;)V
            return-object v0
        """,
        static = true,
    )
    addMethod(
        DELETE_CLASS, "readState", listOf(tag), "V", 2,
        """
            check-cast p0, Ladq;
            invoke-virtual { p0 }, Ladq;->getValue()Ljava/lang/Object;
            return-void
        """,
        static = true,
    )
    addMethod(
        DELETE_CLASS, "setState", listOf(tag, "I"), "V", 3,
        """
            check-cast p0, Ladq;
            invoke-static { p1 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v0
            invoke-virtual { p0, v0 }, Ladq;->setValue(Ljava/lang/Object;)V
            return-void
        """,
        static = true,
    )
    addMethod(
        DELETE_CLASS, "slot", listOf(tag, tag, tag, tag), "V", 4,
        """
            check-cast p0, ${screen.jbi}
            invoke-interface { p0, p1, p2, p3 }, ${screen.jbi}->f($tag$tag$tag)$tag
            return-void
        """,
        static = true,
    )
    addMethod(
        DELETE_CLASS, "callback", listOf(tag, tag), tag, 3,
        """
            check-cast p0, ${screen.uai}
            invoke-interface { p0, p1 }, ${screen.uai}->h($tag)$tag
            move-result-object v0
            return-object v0
        """,
        static = true,
    )
    val types = button.parameterTypes.map { it.toString() }
    addMethod(
        DELETE_CLASS, "contributeButton", listOf(tag, "Z", tag, tag, tag, tag, tag, "I", "I"), "V", 9,
        """
            check-cast p0, ${types[0]}
            check-cast p2, ${types[2]}
            check-cast p3, ${types[3]}
            check-cast p4, ${types[4]}
            check-cast p5, ${types[5]}
            check-cast p6, ${types[6]}
            invoke-static/range { p0 .. p8 }, ${button.smali}
            return-void
        """,
        static = true,
    )
}

private val deleteBranchesHooks = bytecodePatch {
    dependsOn(branchPickerPatch)

    execute {
        val screen = pickerScreen()
        implement(ACTIONS, screen.jbi)
        implement(SELECT, screen.uai)
        implement(CLICK, screen.sai)
        hookPickerSource()
        hookScreen(screen)
        val button = hookContribute()
        fillStubs(screen, button)
    }
}

/** Gives the extension the picker's current branch and a way to read its branches again. */
private fun hookPickerSource() {
    val picker = branchPickers().single()
    val constructor = picker.methods.single { method ->
        method.name == "<init>" && method.instructions.any { it.string == "EXTRA_CURRENT_BRANCH" }
    }
    val code = constructor.instructions
    val current = code.drop(code.indexOfFirst { it.string == "EXTRA_CURRENT_BRANCH" }).firstNotNullOfOrNull {
        it.field?.takeIf { field -> it.opcode == Opcode.IPUT_OBJECT && field.definingClass == picker.type }
    } ?: throw PatchException("Current branch of the picker not found")
    val reload = code.firstNotNullOfOrNull {
        it.method?.takeIf { method ->
            method.definingClass == picker.type && method.name != "<init>" && method.parameterTypes.isEmpty() &&
                method.returnType == "V"
        }
    } ?: throw PatchException("Branch reload of the picker not found")
    // The value of a state holder is read with the same call wherever the picker reads one.
    val read = picker.methods.flatMap { it.instructions }.firstOrNull {
        it.method?.let { method -> method.name == "getValue" && method.returnType == OBJECT_TYPE } == true
    } ?: throw PatchException("State read of the picker not found")

    mutableClassDefBy(picker.type).interfaces.add(SOURCE)
    addMethod(
        picker.type, "fakhCurrent", emptyList(), STRING_TYPE, 2,
        """
            iget-object v0, p0, ${current.smali}
            ${read.opcode.name} { v0 }, ${read.method!!.smali}
            move-result-object v0
            check-cast v0, $STRING_TYPE
            return-object v0
        """,
    )
    addMethod(
        picker.type, "fakhReload", emptyList(), "V", 2,
        """
            invoke-virtual { p0 }, ${picker.type}->${reload.name}()V
            return-void
        """,
    )
}

/** Has the picker screen check a branch while editing, and draw the app's header buttons after its own. */
private fun hookScreen(screen: PickerScreen) {
    val owner = mutableClassDefBy(screen.screen.definingClass)
    val method = owner.methods.first {
        it.name == screen.screen.name && it.parameterTypes == screen.screen.parameterTypes
    }
    val body = method.instructions
    // The header, with the title and the buttons, is the one call that takes both slots.
    val headers = body.withIndex().filter { (_, instruction) ->
        val called = instruction.method
        instruction.opcode == Opcode.INVOKE_STATIC_RANGE && called != null && called.parameterTypes.size == 16 &&
            called.parameterTypes[9].toString() == screen.jbi
    }
    if (headers.isEmpty()) throw PatchException("Header of the branch picker not found")
    // From the end, so the first index stays right.
    headers.sortedByDescending { it.index }.forEach { (at, instruction) ->
        // The buttons are the tenth argument, after the 5 one-register ones and the 3 longs.
        val register = (instruction as RegisterRangeInstruction).startRegister + 12
        if (register > 255) throw PatchException("Unexpected header registers")
        method.addInstructions(
            at,
            """
                invoke-static/range { v$register .. v$register }, $DELETE_CLASS->actions($OBJECT_TYPE)$OBJECT_TYPE
                move-result-object v$register
                check-cast v$register, ${screen.jbi}
            """,
        )
    }
    // The click of a row is the ninth argument, which every use of it below goes through.
    val clickRegister = method.parameterRegister(8)
    if (clickRegister > 255) throw PatchException("Unexpected row click registers")
    method.addInstructions(
        0,
        """
            invoke-static/range { v$clickRegister .. v$clickRegister }, $DELETE_CLASS->select($OBJECT_TYPE)$OBJECT_TYPE
            move-result-object v$clickRegister
            check-cast v$clickRegister, ${screen.uai}
        """,
    )
}

/** Has the app's Contribute button report its click to the extension, which draws an icon for it. */
private fun hookContribute(): MethodReference {
    val (owner, method) = methodsWith(string("onContributeClicked")).singleOrNull()
        ?.let { (classDef, target) -> classDef.type to target }
        ?: throw PatchException("Expected one Contribute button")
    val mutable = mutableClassDefBy(owner).methods.first {
        it.name == method.name && it.parameterTypes == method.parameterTypes
    }
    val body = mutable.instructions
    val named = body.indexOfFirst { it.string == "onContributeClicked" }
    val buttonAt = (named until body.size).firstOrNull { at ->
        val called = body[at].method
        body[at].opcode == Opcode.INVOKE_STATIC_RANGE && called != null && called.returnType == "V" &&
            called.parameterTypes.size == 9 && called.parameterTypes[4].toString() == STRING_TYPE
    } ?: throw PatchException("Contribute button call not found")
    val button = body[buttonAt].method!!
    val range = body[buttonAt] as RegisterRangeInstruction
    val last = range.startRegister + range.registerCount - 1
    mutable.replaceInstruction(
        buttonAt,
        "invoke-static/range { v${range.startRegister} .. v$last }, $DELETE_CLASS->drawContribute" +
            "($OBJECT_TYPE" + "Z" + "$OBJECT_TYPE$OBJECT_TYPE$OBJECT_TYPE$OBJECT_TYPE$OBJECT_TYPE" + "II)V",
    )
    return button
}

@Suppress("unused")
val deleteBranchesPatch = patch(
    name = "Delete branches",
    description = "Adds an edit button to the branch picker that checks branches and deletes them from GitHub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Feature")
    dependsOn(githubSettingsPatch, deleteBranchesHooks)

    execute {
        // The app's check boxes keep their colors in the drawable, so these take them from the palette that Material
        // You recolors, and the disabled one is gray.
        val box = "M4,0.5L12,0.5A3.5,3.5 0,0 1,15.5 4L15.5,12A3.5,3.5 0,0 1,12 15.5L4,15.5A3.5,3.5 0,0 1,0.5 12L0.5,4A3.5,3.5 0,0 1,4 0.5z"
        val tick = "M11.8536,5.1504C11.9473,5.2469 12,5.3776 12,5.5139C12,5.6502 11.9473,5.781 11.8536,5.8774L7.0124,10.8496C6.9185,10.9459 6.7912,11 6.6585,11C6.5258,11 6.3985,10.9459 6.3046,10.8496L4.1344,8.6207C4.0459,8.5232 3.9978,8.3942 4.0001,8.261C4.0024,8.1277 4.0549,8.0006 4.1467,7.9063C4.2384,7.8121 4.3622,7.7581 4.492,7.7557C4.6217,7.7534 4.7473,7.8028 4.8422,7.8937L6.6585,9.7591L11.1458,5.1504C11.2396,5.0541 11.3669,5 11.4997,5C11.6323,5 11.7597,5.0541 11.8536,5.1504Z"
        fun vector(fill: String, stroke: String, tickColor: String?) = """
            <vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="16dp"
                android:height="16dp" android:viewportWidth="16" android:viewportHeight="16">
                <path android:fillColor="$fill" android:strokeColor="$stroke" android:strokeWidth="1" android:pathData="$box" />
                ${tickColor?.let { """<path android:fillColor="$it" android:fillType="evenOdd" android:pathData="$tick" />""" } ?: ""}
            </vector>
        """.trimIndent()
        val res = resourceFile("res")
        mapOf(
            "drawable" to listOf(
                "fakh_checkbox_on" to vector("@color/blue_000", "@color/blue_200", "@color/blue_500"),
                "fakh_checkbox_off" to vector("@color/blue_000", "@color/blue_200", null),
                "fakh_checkbox_disabled" to vector("@color/gray_200", "@color/gray_300", null),
            ),
            "drawable-night-v8" to listOf(
                "fakh_checkbox_on" to vector("@color/blue_900", "@color/blue_400", "@color/blue_400"),
                "fakh_checkbox_off" to vector("@color/blue_900", "@color/blue_400", null),
                "fakh_checkbox_disabled" to vector("#ff242528", "@color/gray_450", null),
            ),
        ).forEach { (folder, files) ->
            files.forEach { (name, xml) ->
                res.resolve("$folder/$name.xml").apply { parentFile.mkdirs() }.writeText(xml)
            }
        }
        register(DELETE_BRANCHES)
    }
}
