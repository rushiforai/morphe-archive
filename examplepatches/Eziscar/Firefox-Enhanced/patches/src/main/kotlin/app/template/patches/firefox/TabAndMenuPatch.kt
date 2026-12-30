package app.template.patches.firefox

import app.template.patches.shared.Constants.APP_FIREFOX
import app.template.patches.shared.Constants.APP_NIGHTLY
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val HOLD = "Lapp/template/extension/TabHold;"
private const val LABELS = "Lapp/template/extension/MenuLabels;"

private val NIGHTLY = Compatibility(
    name = "Firefox Nightly",
    packageName = "org.mozilla.fenix",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF7139,
    targets = listOf(AppTarget(version = null, isExperimental = true)),
)

@Suppress("unused")
val holdTabsPatch = patch(
    name = "Hold tabs button for new tab",
    description = "Holding the tabs button opens a new tab. Tapping it still opens the tabs.",
    default = true,
) {
    compatibleWith(APP_FIREFOX, APP_NIGHTLY)

    extendWith("extensions/extension.mpe")

    execute {
        // The type that pairs a long press with its popup menu. Its name changes every build.
        var pair = ""
        var heldEvent = ""

        listOf(
            "Lorg/mozilla/fenix/components/toolbar/BrowserToolbarMiddleware;" to "buildAction\$app",
            "Lorg/mozilla/fenix/home/toolbar/BrowserToolbarMiddleware;" to "buildHomeAction\$app",
        ).forEach { (type, name) ->
            val method = mutableClassDefBy(type).methods.firstOrNull { it.name == name }
                ?: throw PatchException("$name not found.")
            val code = method.instructionsOrNull?.toList() ?: throw PatchException("$name is empty.")
            val start = code.indexOfFirst {
                it.opcode == Opcode.NEW_INSTANCE &&
                    ((it as ReferenceInstruction).reference as TypeReference).type
                        .endsWith("TabCounterInteractions\$TabCounterLongClicked;")
            }
            if (start < 0) throw PatchException("Tabs button not found in $name.")
            // The button itself is built by the first range call after that.
            val end = (start until code.size).firstOrNull { code[it] is Instruction3rc }
                ?: throw PatchException("Tabs button call not found in $name.")
            val index = (start until end).lastOrNull {
                val call = code[it] as? Instruction35c
                val target = call?.reference as? MethodReference
                target != null && target.name == "<init>" && target.parameterTypes.size == 2
            } ?: throw PatchException("Long press setup not found in $name.")

            val call = code[index] as Instruction35c
            val target = call.reference as MethodReference
            pair = target.definingClass
            heldEvent = target.parameterTypes[0].toString()
            val event = call.registerD
            val menu = call.registerE
            // Arguments are: button, tab count, description, private browsing, ...
            val isPrivate = (code[end] as Instruction3rc).startRegister + 3
            method.addInstructions(
                index,
                """
                    invoke-static { v$event, v$isPrivate }, $HOLD->event(Ljava/lang/Object;Z)Ljava/lang/Object;
                    move-result-object v$event
                    check-cast v$event, ${target.parameterTypes[0]}
                    invoke-static { v$menu }, $HOLD->menu(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$menu
                    check-cast v$menu, ${target.parameterTypes[1]}
                """,
            )
        }

        // Wherever a held button's event is read, say so, and don't open the empty popup.
        // The tabs button has its own drawing code, apart from the other buttons.
        fun heldRead(instruction: Instruction): Boolean {
            if (instruction.opcode != Opcode.IGET_OBJECT) return false
            val field = (instruction as ReferenceInstruction).reference as FieldReference
            return field.definingClass == pair && field.type == heldEvent
        }
        val handlers = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type != pair && classDef.methods.any { method ->
                    method.name == "invoke" && method.instructionsOrNull?.any(::heldRead) == true
                }
            ) {
                handlers.add(classDef.type)
            }
        }
        var hooks = 0
        handlers.forEach { type ->
            mutableClassDefBy(type).methods.filter { it.name == "invoke" }.forEach methods@{ method ->
                val code = method.instructionsOrNull?.toList() ?: return@methods
                // From the end, so earlier positions stay correct.
                code.indices.filter { heldRead(code[it]) }.reversed().forEach reads@{ read ->
                    val index = (read until code.size).firstOrNull {
                        ((code[it] as? ReferenceInstruction)?.reference as? MethodReference)?.name ==
                            "setValue"
                    } ?: return@reads
                    val call = code[index] as? Instruction35c ?: return@reads
                    val interaction = (code[read] as TwoRegisterInstruction).registerB
                    method.removeInstruction(index)
                    method.addInstructions(
                        index,
                        "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                            "$HOLD->open(Ljava/lang/Object;Ljava/lang/Object;)V",
                    )
                    method.addInstructions(
                        read,
                        "invoke-static/range { v$interaction .. v$interaction }, " +
                            "$HOLD->held(Ljava/lang/Object;)V",
                    )
                    hooks++
                }
            }
        }
        if (hooks == 0) throw PatchException("Long press handler not found.")
    }
}

@Suppress("unused")
val menuLabelsPatch = patch(
    name = "Option to remove menu labels",
    description = "Adds a switch under the hidden sections on the Customize menu screen that leaves " +
        "only icons on the menu's icon rows.",
    default = true,
) {
    compatibleWith(APP_FIREFOX, APP_NIGHTLY)

    dependsOn(composeViewsPatch)

    extendWith("extensions/extension.mpe")

    execute {
        var grid = ""
        classDefForEach { classDef ->
            if (classDef.sourceFile == "MenuGridItem.kt") grid = classDef.type
        }
        if (grid.isEmpty()) throw PatchException("Menu icon button not found.")
        val draw = mutableClassDefBy(grid).methods.firstOrNull { it.parameterTypes.size >= 10 }
            ?: throw PatchException("Menu icon button drawing not found.")
        draw.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, $LABELS->title(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p0
                check-cast p0, ${draw.parameterTypes[0]}
            """,
        )

        // The switch is one more item of the "Customize menu" list, after the hidden sections.
        var builder: MethodReference? = null
        classDefForEach { classDef ->
            if (classDef.sourceFile != "CustomizeMenu.kt") return@classDefForEach
            classDef.methods.firstOrNull {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" &&
                    it.parameterTypes.size == 9 && it.parameterTypes[1].toString() == "Ljava/util/List;"
            }?.let { builder = it }
        }
        val sections = builder ?: throw PatchException("Customize menu list not found.")
        fun calls(instruction: Instruction): Boolean {
            val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            return call != null && call.definingClass == sections.definingClass &&
                call.name == sections.name && call.parameterTypes.size == 9
        }
        val screens = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.methods.any { it.instructionsOrNull?.any(::calls) == true }) {
                screens.add(classDef.type)
            }
        }
        var added = 0
        screens.forEach { type ->
            mutableClassDefBy(type).methods.forEach methods@{ method ->
                val code = method.instructionsOrNull?.toList() ?: return@methods
                val last = code.indexOfLast(::calls)
                if (last < 0) return@methods
                val list = when (val call = code[last]) {
                    is Instruction3rc -> call.startRegister
                    is Instruction35c -> call.registerC
                    else -> return@methods
                }
                method.addInstructions(
                    last + 1,
                    "invoke-static/range { v$list .. v$list }, $LABELS->addRow(Ljava/lang/Object;)V",
                )
                added++
            }
        }
        if (added == 0) throw PatchException("Customize menu screen not found.")
    }
}
