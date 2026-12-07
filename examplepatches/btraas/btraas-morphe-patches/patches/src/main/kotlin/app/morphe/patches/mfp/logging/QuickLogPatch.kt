package app.morphe.patches.mfp.logging

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.mfp.misc.settings.settingsPatch
import app.morphe.patches.mfp.shared.Constants.COMPATIBILITY_MFP
import com.android.tools.smali.dexlib2.Opcode
import org.w3c.dom.Element
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/morphe/extension/mfp/patches/QuickLogPatch;"
private const val FOOD_ENTRY = "Lcom/myfitnesspal/shared/model/v1/FoodEntry;"
private const val DIARY_CHANGE_KIND = "Lcom/myfitnesspal/data/diary/DiaryChangeKind;"
/** HapticFeedbackConstants.CONFIRM. */
private const val CONFIRM_HAPTIC = 16

/**
 * The quick log that the + buttons use (search results, history, suggestions, "Yesterday's" meals):
 * logFood(date, time, meal, food id, food version, serving, servings, local food id): entry id.
 */
internal object QuickLogFoodFingerprint : Fingerprint(
    returnType = "Ljava/lang/Long;",
    parameters = listOf("Ljava/util/Date;", "L", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "I", "F", "J"),
    filters = listOf(string("logFoodToDiaryWithForcedVersionLookup")),
)

/** "Log Yesterday's meal again": copyMeal(from date, from meal, to date, to meal, source): copied. */
internal object CopyMealFingerprint : Fingerprint(
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf("L", "Ljava/lang/String;", "L", "Ljava/lang/String;", "Ljava/lang/String;"),
    filters = listOf(string("Failed to copy meal from ")),
)

@Suppress("unused")
val preventDoubleLoggingPatch = bytecodePatch(
    name = "Prevent double logging",
    description = "Ignores a second tap on a quick log + button within 2 seconds, " +
            "so an item isn't logged twice by accident.",
) {
    compatibleWith(COMPATIBILITY_MFP)

    dependsOn(settingsPatch)

    execute {
        // Remember the entry id the quick log returns, to return it for a skipped repeat.
        QuickLogFoodFingerprint.method.apply {
            instructions.withIndex().filter { (_, it) -> it.opcode == Opcode.RETURN_OBJECT }
                .map { it.index }.reversed().forEach { index ->
                    val register = getInstruction<OneRegisterInstruction>(index).registerA
                    addInstruction(
                        index,
                        "invoke-static { v$register }, $EXTENSION_CLASS->rememberQuickLog(Ljava/lang/Long;)V"
                    )
                }
        }

        QuickLogFoodFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p1 .. p7 }, $EXTENSION_CLASS->beforeQuickLog(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IF)Ljava/lang/Long;
                move-result-object v0
                if-eqz v0, :log
                return-object v0
                :log
                nop
            """
        )

        CopyMealFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { p1, p2, p3, p4 }, $EXTENSION_CLASS->skipRepeatedCopyMeal(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :copy
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
                :copy
                nop
            """
        )

        // The + buttons give haptic feedback on the tap, before the log. Let the extension skip it
        // for an ignored repeat tap.
        fun Instruction.methodRef() = ((this as? ReferenceInstruction)?.reference as? MethodReference)
        fun MethodReference.takesInt() = parameterTypes.map(CharSequence::toString) == listOf("I")

        // Lists of foods (View based): button.performHapticFeedback(CONFIRM) in the click listener.
        fun confirmHaptics(method: Method): List<Int> {
            val instructions = method.implementation?.instructions?.toList() ?: return emptyList()
            return instructions.indices.filter { index ->
                val call = instructions[index]
                call.opcode == Opcode.INVOKE_VIRTUAL && call.methodRef()!!.let { it.name == "performHapticFeedback" && it.takesInt() } &&
                    instructions.subList(0, index).lastOrNull {
                        it is OneRegisterInstruction && it.registerA == (call as FiveRegisterInstruction).registerD
                    }.let { it is NarrowLiteralInstruction && it.narrowLiteral == CONFIRM_HAPTIC }
            }
        }

        // "Log Yesterday's meal again" (Compose): its click lambda is
        // haptics.perform(HapticFeedbackType.ContextClick), then onClick().
        // The haptics interface is the one of the class whose perform(type) calls View.performHapticFeedback.
        val hapticInterfaces = mutableSetOf<String>()
        val confirmListeners = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Landroidx/") || classDef.type.startsWith("Lcom/google/")) return@classDefForEach
            if (classDef.methods.any { it.name == "onClick" && confirmHaptics(it).isNotEmpty() }) confirmListeners += classDef.type
            if (classDef.interfaces.size == 1 && classDef.methods.any { method ->
                    method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                        method.implementation?.instructions?.any { it.methodRef()?.name == "performHapticFeedback" } == true
                }) hapticInterfaces += classDef.interfaces.single()
        }
        fun copyMealHaptics(method: Method): List<Int> {
            val instructions = method.implementation?.instructions?.toList() ?: return emptyList()
            return (1 until instructions.size - 1).filter { index ->
                instructions[index - 1].opcode == Opcode.SGET_BYTE &&
                    instructions[index].opcode == Opcode.INVOKE_INTERFACE &&
                    instructions[index].methodRef()!!.let { it.definingClass in hapticInterfaces && it.takesInt() } &&
                    instructions[index + 1].opcode == Opcode.INVOKE_INTERFACE &&
                    instructions[index + 1].methodRef()!!.let {
                        it.definingClass == "Lkotlin/jvm/functions/Function0;" && it.name == "invoke"
                    }
            }
        }
        val clickLambdas = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.interfaces.contains("Lkotlin/jvm/functions/Function0;") &&
                classDef.methods.any { it.name == "invoke" && copyMealHaptics(it).isNotEmpty() }
            ) clickLambdas += classDef.type
        }

        if (confirmListeners.isEmpty()) throw PatchException("Quick log + button haptic not found")
        if (clickLambdas.isEmpty()) throw PatchException("Log Yesterday's meal again haptic not found")
        confirmListeners.forEach { type ->
            mutableClassDefBy(type).methods.filter { it.name == "onClick" }.forEach { method ->
                confirmHaptics(method).forEach { index ->
                    val call = method.getInstruction<FiveRegisterInstruction>(index)
                    method.replaceInstruction(
                        index,
                        "invoke-static { v${call.registerC}, v${call.registerD} }, $EXTENSION_CLASS->quickLogHaptic(Landroid/view/View;I)Z"
                    )
                }
            }
        }
        clickLambdas.forEach { type ->
            mutableClassDefBy(type).methods.filter { it.name == "invoke" }.forEach { method ->
                copyMealHaptics(method).forEach { index ->
                    val haptic = method.getInstruction<FiveRegisterInstruction>(index)
                    val onClick = method.getInstruction<FiveRegisterInstruction>(index + 1)
                    method.replaceInstruction(
                        index,
                        "invoke-static { v${haptic.registerC}, v${haptic.registerD}, v${onClick.registerC} }, " +
                            "$EXTENSION_CLASS->copyMealHaptic(Ljava/lang/Object;ILjava/lang/Object;)V"
                    )
                }
            }
        }

        mutableClassDefBy(EXTENSION_CLASS).methods.first { it.name == "isPreventDoubleLoggingIncluded" }
            .returnEarly(true)
    }
}

private val quickLogUndoResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            application.appendChild(document.createElement("activity").apply {
                setAttribute("android:name", "app.morphe.extension.mfp.patches.QuickLogRefreshActivity")
                setAttribute("android:exported", "false")
                setAttribute("android:theme", "@style/Mfp.Theme.TranslucentOverlay")
            })
        }
    }
}

@Suppress("unused")
val quickLogUndoPatch = bytecodePatch(
    name = "Undo quick log",
    description = "After a quick log with a + button, shows Undo for a few seconds to remove the item again.",
) {
    compatibleWith(COMPATIBILITY_MFP)

    dependsOn(settingsPatch, quickLogUndoResourcePatch)

    execute {
        // The diary day's method of the entry that reports this change (DELETE, UPDATE).
        fun findByChangeKind(dayClass: MutableClass, kind: String): MutableMethod? {
            val methods = dayClass.methods.filter { method ->
                method.parameterTypes.map(CharSequence::toString) == listOf(FOOD_ENTRY) &&
                    method.instructions.any {
                        it.opcode == Opcode.SGET_OBJECT &&
                            ((it as ReferenceInstruction).reference as FieldReference).let { field ->
                                field.definingClass == DIARY_CHANGE_KIND && field.name == kind
                            }
                    }
            }
            if (methods.size > 1) throw PatchException("Diary day has ${methods.size} methods reporting $kind")
            return methods.singleOrNull()
        }

        // The call day.add(entry) in a quick log and in a copied meal.
        fun addCalls(method: MutableMethod) = method.instructions.withIndex().filter { (_, it) ->
            it.opcode == Opcode.INVOKE_VIRTUAL &&
                ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
                    ref.returnType == "V" && ref.parameterTypes.map(CharSequence::toString) == listOf(FOOD_ENTRY)
                }
        }.map { it.index }

        fun callTarget(method: MutableMethod, index: Int) =
            (method.getInstruction<ReferenceInstruction>(index).reference as MethodReference).definingClass

        // The diary day is the class of the add call that also has the DELETE method.
        val quickLog = QuickLogFoodFingerprint.method
        val dayClass = addCalls(quickLog).map { callTarget(quickLog, it) }.distinct()
            .filter { type -> mutableClassDefByOrNull(type)?.let { findByChangeKind(it, "DELETE") } != null }
            .singleOrNull() ?: throw PatchException("Diary day class not found in the quick log")
        val dayClassDef = mutableClassDefBy(dayClass)

        for (method in listOf(quickLog, CopyMealFingerprint.method)) {
            val adds = addCalls(method).filter { callTarget(method, it) == dayClass }
            if (adds.size != 1) throw PatchException("Expected one diary day add call in ${method.name}, found ${adds.size}")
            val add = method.getInstruction<FiveRegisterInstruction>(adds.single())
            method.addInstruction(
                adds.single() + 1,
                "invoke-static { v${add.registerC}, v${add.registerD} }, $EXTENSION_CLASS->afterQuickLog(Ljava/lang/Object;Ljava/lang/Object;)V"
            )
        }

        val delete = findByChangeKind(dayClassDef, "DELETE") ?: throw PatchException("Diary day delete not found")
        mutableClassDefBy(EXTENSION_CLASS).methods.first { it.name == "deleteMethod" }.returnEarly(delete.name)

        // The diary service's "day changed" call, which refreshes the screens showing the day, as
        // the diary day's update of an entry makes it: diaryService.dayChanged(date).
        val update = findByChangeKind(dayClassDef, "UPDATE") ?: throw PatchException("Diary day update not found")
        val dayChanged = update.instructions.firstNotNullOfOrNull {
            if (it.opcode != Opcode.INVOKE_INTERFACE) null
            else ((it as ReferenceInstruction).reference as MethodReference).takeIf { ref ->
                ref.returnType == "V" && ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/Date;")
            }
        } ?: throw PatchException("Diary service day changed call not found")
        mutableClassDefBy(EXTENSION_CLASS).methods.first { it.name == "dayChangedMethod" }.returnEarly(dayChanged.name)

        // Follow the screen in front, to show Undo on it.
        (mutableClassDefByOrNull("Lcom/myfitnesspal/app/MyFitnessPalApp;")
            ?: throw PatchException("Application class not found")).methods.first {
            it.name == "onCreate" && it.parameterTypes.isEmpty()
        }.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onApplicationCreate(Landroid/app/Application;)V"
        )

        mutableClassDefBy(EXTENSION_CLASS).methods.first { it.name == "isUndoIncluded" }.returnEarly(true)
    }
}
