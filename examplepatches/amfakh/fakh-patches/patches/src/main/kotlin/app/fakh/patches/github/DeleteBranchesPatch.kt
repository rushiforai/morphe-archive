/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.fakh.patches.github.shared.Constants.DELETE_BRANCHES
import app.fakh.patches.shared.methodsWith
import app.fakh.patches.shared.printingStart
import app.fakh.patches.shared.register
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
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

/** The types of a method's parameters. */
private fun MethodReference.types() = parameterTypes.map { it.toString() }

/** The code of a method of the app, as it is now. */
private fun codeOf(method: MethodReference) = mutableClassDefBy(method.definingClass).methods.first {
    it.name == method.name && it.parameterTypes == method.parameterTypes
}.instructions.toList()

/** The one abstract method of an app's function type, which the app's lambdas implement under a name of its own. */
private fun functionOf(type: String): Method {
    val definition = mutableClassDefBy(type)
    val own = definition.methods.filter { AccessFlags.ABSTRACT.isSet(it.accessFlags) }
    if (own.isNotEmpty()) return own.singleOrNull() ?: throw PatchException("Expected one function of $type")
    return definition.interfaces.firstNotNullOfOrNull { runCatching { functionOf(it) }.getOrNull() }
        ?: throw PatchException("No function in $type")
}

/** Makes the extension class [extension] an app function [type] whose call runs the class's own method [target]. */
private fun implement(extension: String, type: String, target: String) {
    val function = functionOf(type)
    val parameters = function.types()
    val owner = mutableClassDefBy(extension)
    if (type !in owner.interfaces) owner.interfaces.add(type)
    if (owner.methods.any { it.name == function.name && it.types() == parameters }) return
    addMethod(
        extension, function.name, parameters, function.returnType, parameters.size + 2,
        """
            invoke-virtual { p0${parameters.indices.joinToString("") { ", p${it + 1}" }} }, $extension->$target(${parameters.joinToString("")})${function.returnType}
            move-result-object v0
            return-object v0
        """,
    )
}

/** The UI toolkit's functions that the extension's stand-ins call, found by their shape and by what they contain. */
private class Compose(
    val composer: String,
    /** The app's icon button: an icon of a drawable, with the press and the ripple of a button. */
    val iconButton: MethodReference,
    val startGroup: String,
    val endGroup: String,
    val painter: MethodReference,
    val icon: MethodReference,
    val unspecified: FieldReference,
    val backHandler: MethodReference,
    val textCopy: MethodReference,
    val state: String,
)

private fun composeApi(composer: String): Compose {
    // A scan of the signatures is the only way to find the app's own icon button: it has no string or field of its own.
    val iconButton = Fingerprint(custom = { method, _ ->
        val p = method.types()
        method.returnType == "V" && AccessFlags.STATIC.isSet(method.accessFlags) && p.size == 11 && p[1] == "I" &&
            p[2] == STRING_TYPE && p[3] == "J" && p[4] == "J" && p[5] == "Z" && p[6] == "Z" && p[8] == composer &&
            p[9] == "I" && p[10] == "I"
    }).matchAllOrNull().orEmpty().map { it.originalMethod }.singleOrNull()
        ?: throw PatchException("Expected one icon button")
    val body = codeOf(iconButton)
    // The button draws its content between the start and the end of a group of the composer.
    val composerCalls = body.mapNotNull { it.method }.filter { it.definingClass == composer }
    val start = composerCalls.filter { it.types() == listOf("I") && it.returnType == "V" }.map { it.name }.distinct()
    val end = composerCalls.filter { it.types() == listOf("Z") && it.returnType == "V" }.map { it.name }.distinct()
    // The icon is drawn by a lambda the button builds, from the drawable's painter.
    val lambdas = body.filter { it.opcode == Opcode.NEW_INSTANCE }.mapNotNull { it.typeReference }.distinct()
    val calls = lambdas.mapNotNull { runCatching { mutableClassDefBy(it) }.getOrNull() }
        .flatMap { it.methods.flatMap { method -> method.instructions.toList() } }
        .filter { it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE }
        .mapNotNull { it.method }
    val icon = calls.filter {
        val p = it.types()
        it.returnType == "V" && p.size == 7 && p[1] == STRING_TYPE && p[3] == "J" && p[4] == composer && p[5] == "I" && p[6] == "I"
    }.distinctBy { it.definingClass + it.name }.singleOrNull() ?: throw PatchException("Expected one icon")
    val painter = calls.filter { it.types() == listOf("I", "I", composer) && it.returnType == icon.types()[0] }
        .distinctBy { it.definingClass + it.name }.singleOrNull() ?: throw PatchException("Expected one painter")
    // The icon tells a tint that was not given from one that was by comparing it with this color.
    val unspecified = codeOf(icon).filter { it.opcode == Opcode.SGET_WIDE }.mapNotNull { it.field }
        .distinctBy { it.definingClass + it.name }.singleOrNull() ?: throw PatchException("Expected one unspecified color")
    val backHandler = methodsWith(string("No NavigationEventDispatcherOwner was provided", StringComparisonType.STARTS_WITH))
        .map { it.second }.filter { method ->
            val p = method.types()
            method.returnType == "V" && AccessFlags.STATIC.isSet(method.accessFlags) && p.size == 5 && p[0] == "I" &&
                p[1] == "I" && p[3] == composer && p[4] == "Z"
        }.singleOrNull() ?: throw PatchException("Expected one back handler")
    // The copy of a text style, with the color and the other attributes it can take, is a function of its own class.
    val textCopy = Fingerprint(custom = { method, _ ->
        val p = method.types()
        AccessFlags.STATIC.isSet(method.accessFlags) && p.size == 12 && method.returnType == p[0] &&
            method.definingClass == p[0] && p[1] == "J" && p[2] == "J" && p[6] == "J" && p[7] == "I" && p[8] == "J" &&
            p[11] == "I"
    }).matchAllOrNull().orEmpty().map { it.originalMethod }.singleOrNull() ?: throw PatchException("Expected one text style copy")
    val state = printingStart("MutableIntState(value=").singleOrNull() ?: throw PatchException("Expected one int state")
    return Compose(
        composer, iconButton, start.singleOrNull() ?: throw PatchException("Group start not found: $start"),
        end.singleOrNull() ?: throw PatchException("Group end not found: $end"), painter, icon, unspecified, backHandler,
        textCopy, state,
    )
}

/** Replaces the extension's `native` stand-ins with bodies that call the app's own functions. */
private fun fillStubs(screen: PickerScreen, compose: Compose, button: MethodReference) {
    val extension = mutableClassDefBy(DELETE_CLASS)
    extension.methods.removeIf {
        it.name in setOf("icon", "slot", "callback", "contributeButton", "newState", "readState", "setState", "drawBox", "back", "restyle")
    }
    val composer = compose.composer
    val tag = "Ljava/lang/Object;"
    val clickType = compose.iconButton.types()[7]
    val textStyle = compose.textCopy.definingClass
    // The registers from 16 up are reached with the moves that take a wider register.
    addMethod(
        DELETE_CLASS, "icon", listOf(tag, "I", tag, "I", STRING_TYPE), "V", 18,
        """
            check-cast p0, $composer
            check-cast p2, $clickType
            check-cast p4, $STRING_TYPE
            # A group of its own per icon, so that a button keeps no press or ripple of the one it replaces.
            move/from16 v0, p3
            invoke-virtual { p0, v0 }, $composer->${compose.startGroup}(I)V
            const/4 v0, 0x0
            move v1, p1
            move-object/from16 v2, p4
            const-wide/16 v3, 0x0
            const-wide/16 v5, 0x0
            const/4 v7, 0x0
            const/4 v8, 0x1
            move-object v9, p2
            move-object v10, p0
            const/4 v11, 0x0
            # The modifier, both colors and the visibility are the button's own.
            const/16 v12, 0x39
            invoke-static/range { v0 .. v12 }, ${compose.iconButton.smali}
            const/4 v0, 0x0
            invoke-virtual { p0, v0 }, $composer->${compose.endGroup}(Z)V
            return-void
        """,
        static = true,
    )
    // A copy of a text style with another color.
    addMethod(
        DELETE_CLASS, "restyle", listOf(tag, "J"), tag, 19,
        """
            check-cast p0, $textStyle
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
            invoke-static/range { v0 .. v15 }, ${compose.textCopy.smali}
            move-result-object v0
            return-object v0
        """,
        static = true,
    )
    // The app's back handler, with the click as the one it calls.
    addMethod(
        DELETE_CLASS, "back", listOf(tag, tag), "V", 5,
        """
            check-cast p0, $composer
            check-cast p1, ${compose.backHandler.types()[2]}
            const/4 v0, 0x0
            const/4 v1, 0x0
            const/4 v2, 0x1
            invoke-static { v0, v1, p1, p0, v2 }, ${compose.backHandler.smali}
            return-void
        """,
        static = true,
    )
    // A check box of the app, in the place of a row's badge: the drawable keeps its own colors, and its width holds the
    // space the badge has around it.
    addMethod(
        DELETE_CLASS, "drawBox", listOf(tag, "I"), "V", 10,
        """
            check-cast p0, $composer
            const/4 v1, 0x0
            invoke-static { p1, v1, p0 }, ${compose.painter.smali}
            move-result-object v0
            const/4 v1, 0x0
            const/4 v2, 0x0
            sget-wide v3, ${compose.unspecified.smali}
            move-object v5, p0
            const/4 v6, 0x0
            const/4 v7, 0x4
            invoke-static/range { v0 .. v7 }, ${compose.icon.smali}
            return-void
        """,
        static = true,
    )
    // A state the header reads, so that it is drawn again when the state is written.
    addMethod(
        DELETE_CLASS, "newState", listOf(), tag, 3,
        """
            new-instance v0, ${compose.state}
            const/4 v1, 0x0
            invoke-direct { v0, v1 }, ${compose.state}-><init>(I)V
            return-object v0
        """,
        static = true,
    )
    addMethod(
        DELETE_CLASS, "readState", listOf(tag), "V", 2,
        """
            check-cast p0, ${compose.state}
            invoke-virtual { p0 }, ${compose.state}->getValue()Ljava/lang/Object;
            return-void
        """,
        static = true,
    )
    addMethod(
        DELETE_CLASS, "setState", listOf(tag, "I"), "V", 3,
        """
            check-cast p0, ${compose.state}
            invoke-static { p1 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v0
            invoke-virtual { p0, v0 }, ${compose.state}->setValue(Ljava/lang/Object;)V
            return-void
        """,
        static = true,
    )
    val slot = functionOf(screen.jbi)
    addMethod(
        DELETE_CLASS, "slot", listOf(tag, tag, tag, tag), "V", 4,
        """
            check-cast p0, ${screen.jbi}
            invoke-interface { p0, p1, p2, p3 }, ${screen.jbi}->${slot.name}($tag$tag$tag)$tag
            return-void
        """,
        static = true,
    )
    val callback = functionOf(screen.uai)
    addMethod(
        DELETE_CLASS, "callback", listOf(tag, tag), tag, 3,
        """
            check-cast p0, ${screen.uai}
            invoke-interface { p0, p1 }, ${screen.uai}->${callback.name}($tag)$tag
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
        val compose = composeApi(screen.composer)
        implement(ACTIONS, screen.jbi, "draw")
        implement(SELECT, screen.uai, "select")
        // A click is a function of every type the app takes one as.
        listOf(screen.sai, compose.iconButton.types()[7], compose.backHandler.types()[2]).distinct()
            .forEach { implement(CLICK, it, "invoke") }
        hookPickerSource()
        hookScreen(screen)
        val button = hookContribute()
        fillStubs(screen, compose, button)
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
            <vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="32dp"
                android:height="16dp" android:viewportWidth="32" android:viewportHeight="16">
                <group android:translateX="8">
                    <path android:fillColor="$fill" android:strokeColor="$stroke" android:strokeWidth="1" android:pathData="$box" />
                    ${tickColor?.let { """<path android:fillColor="$it" android:fillType="evenOdd" android:pathData="$tick" />""" } ?: ""}
                </group>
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
