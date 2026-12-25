package app.morphe.patches.mfp.goals

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import com.android.tools.smali.dexlib2.AccessFlags
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.mfp.misc.settings.settingsPatch
import app.morphe.patches.mfp.shared.Constants.COMPATIBILITY_MFP
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.string

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/mfp/patches/CustomWeeklyGoalPatch;"

/**
 * Weekly goal picker dialog. Builds one item per weekly goal option.
 */
internal object WeeklyGoalPickerFingerprint : Fingerprint(
    name = "onCreateDialog",
    returnType = "Landroid/app/Dialog;",
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lcom/myfitnesspal/feature/goals/ui/adapter/GoalItem\$Weight;",
            name = "LOSE_ONE_HALF_POUNDS"
        )
    )
)

/**
 * Formats the stored weekly goal for display, rounded to a standard option.
 */
internal object WeeklyGoalFormatFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    parameters = listOf("F"),
    filters = listOf(
        app.morphe.patcher.methodCall(
            returnType = "Lcom/myfitnesspal/feature/goals/ui/adapter/GoalItem\$Weight;",
            parameters = listOf("F"),
        )
    )
)

/**
 * Goals screen event bus subscriber, called with the option set in the Weekly Goal pop-up.
 */
internal object WeeklyGoalSelectedFingerprint : Fingerprint(
    name = "onWeightLossGoalDialogEvent",
    returnType = "V",
    parameters = listOf("L"),
)

/**
 * Calculates the daily calorie goal from the weekly goal, with a minimum of 1200 / 1500.
 */
internal object CalorieGoalFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf("I", "Z", "F", "F", "Ljava/lang/String;", "F"),
    filters = listOf(
        app.morphe.patcher.literal(1200.0f),
        app.morphe.patcher.literal(1500.0f),
    )
)

private const val GOAL_PACE =
    "Lcom/myfitnesspal/feature/welcomeback/util/GoalPaceInformation;"

/** Welcome back screen: goal pace id to pounds per week, from the app's options. */
internal object WelcomeBackPoundsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "F",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(app.morphe.patcher.methodCall(definingClass = GOAL_PACE, returnType = "F")),
)

/** Welcome back screen: pounds per week to goal pace id, "maintain_weight" if no option matches. */
internal object WelcomeBackIdFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf("F"),
    filters = listOf(app.morphe.patcher.methodCall(definingClass = GOAL_PACE, returnType = "F")),
)

/** Welcome back screen state, toString. Its constructor takes the Goal pace text third. */
internal object WelcomeBackStateFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(string("WelcomeBackData(currentWeightValue=")),
)

/** Welcome back bottom sheet (options, sheet, title, footer, selected id), toString. */
internal object WelcomeBackSheetFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(string("WelcomeBottomSheetData(optionList=")),
)

internal object WelcomeBackActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/myfitnesspal/feature/welcomeback/ui/activity/WelcomeBackActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

@Suppress("unused")
val customWeeklyGoalPatch = bytecodePatch(
    name = "Custom weekly goal",
    description = "Adds options to enter a custom weekly goal, such as losing 1.25 lb per week, " +
        "to the Weekly Goal pop-up and the Welcome back screen's Goal pace."
) {
    compatibleWith(COMPATIBILITY_MFP)

    dependsOn(settingsPatch)

    execute {
        // Add the custom option when the picker stores its item list: this.items = list.
        WeeklyGoalPickerFingerprint.method.apply {
            val storeIndex = instructions.indexOfFirst {
                it.opcode == Opcode.IPUT_OBJECT &&
                    ((it as ReferenceInstruction).reference as FieldReference).type == "Ljava/util/ArrayList;"
            }
            val listRegister = getInstruction<TwoRegisterInstruction>(storeIndex).registerA

            addInstruction(
                storeIndex,
                "invoke-static/range { v$listRegister .. v$listRegister }, " +
                    "$EXTENSION_CLASS->addCustomOptions(Ljava/util/ArrayList;)V"
            )
        }

        // Display: the app rounds the stored goal to the nearest standard option.
        WeeklyGoalFormatFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0, p1 }, $EXTENSION_CLASS->formatWeeklyGoal(Ljava/lang/Object;F)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :original
                return-object v0
                :original
                nop
            """
        )

        // Ask for the amount when a "custom amount" option is set.
        WeeklyGoalSelectedFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0, p1 }, $EXTENSION_CLASS->onWeeklyGoalSelected(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """
        )

        // No minimum daily calorie goal (1200 / 1500) for custom weekly goals.
        CalorieGoalFingerprint.method.apply {
            val floors = setOf(1200.0f.toRawBits(), 1500.0f.toRawBits())
            val weeklyGoalRegister = "p5" // static (sex, isFemale, weight, height, age, weeklyGoal)
            instructions
                .withIndex()
                .filter { (_, instruction) ->
                    // 1200f fits const/high16, 1500f (0x44BB8000) needs a full const.
                    (instruction.opcode == Opcode.CONST_HIGH16 || instruction.opcode == Opcode.CONST) &&
                        (instruction as com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction)
                            .wideLiteral.toInt() in floors
                }
                .map { it.index }
                .reversed()
                .forEach { index ->
                    val register = getInstruction<OneRegisterInstruction>(index).registerA
                    addInstructions(
                        index + 1,
                        """
                            invoke-static { v$register, $weeklyGoalRegister }, $EXTENSION_CLASS->calorieFloor(FF)F
                            move-result v$register
                        """
                    )
                }
        }

        // Fasting adjustment: lower a custom loss goal that would need negative calories.
        CalorieGoalFingerprint.let { calorieGoal ->
            val calculatorType = calorieGoal.originalClassDef.type

            // No free registers at the start of this method: only parameters are used.
            calorieGoal.method.addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p5 }, $EXTENSION_CLASS->adjustWeeklyGoal(IZFFLjava/lang/String;F)F
                    move-result p5
                """
            )

            // Goal preferences: calculates the daily calorie goal from the stored weekly goal.
            Fingerprint(
                returnType = "F",
                parameters = listOf("L"),
                filters = listOf(
                    app.morphe.patcher.methodCall(
                        definingClass = calculatorType,
                        name = calorieGoal.originalMethod.name,
                    )
                )
            ).method.apply {
                // The 'this' register is reused later in the method, so capture it at the start.
                val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN }
                addInstructions(
                    returnIndex,
                    "invoke-static { }, $EXTENSION_CLASS->afterCalorieGoalCalculated()V"
                )
                addInstructions(
                    0,
                    "invoke-static { p0 }, $EXTENSION_CLASS->beforeCalorieGoalCalculated(Ljava/lang/Object;)V"
                )
            }
        }

        // Welcome back screen: custom amounts in its Goal pace sheet.
        WelcomeBackPoundsFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->welcomeBackPounds(Ljava/lang/String;)Ljava/lang/Float;
                move-result-object v0
                if-eqz v0, :original
                invoke-virtual { v0 }, Ljava/lang/Float;->floatValue()F
                move-result v0
                return v0
                :original
                nop
            """
        )
        WelcomeBackIdFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->welcomeBackId(F)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :original
                return-object v0
                :original
                nop
            """
        )

        val stateType = WelcomeBackStateFingerprint.originalClassDef.type
        mutableClassDefBy(stateType).methods.filter { it.name == "<init>" && it.parameterTypes.size == 8 }
            .singleOrNull()?.apply {
                val textType = parameterTypes[2].toString()
                addInstructions(
                    0,
                    """
                        invoke-static/range { p3 .. p3 }, $EXTENSION_CLASS->welcomeBackPaceText(Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object p3
                        check-cast p3, $textType
                    """
                )
            } ?: throw PatchException("Welcome back state constructor not found")

        // The screen's event handler builds the bottom sheets and handles a selected option.
        val sheetType = WelcomeBackSheetFingerprint.originalClassDef.type
        val handler = Fingerprint(
            name = "invoke",
            returnType = "Ljava/lang/Object;",
            parameters = listOf("Ljava/lang/Object;"),
            custom = { method, _ ->
                method.implementation?.instructions?.any { instruction ->
                    instruction.opcode == Opcode.NEW_INSTANCE &&
                        ((instruction as ReferenceInstruction).reference as TypeReference).type == sheetType
                } == true
            }
        ).method
        handler.apply {
            instructions.withIndex().filter { (_, instruction) ->
                instruction.opcode == Opcode.INVOKE_DIRECT_RANGE &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).let {
                        it.definingClass == sheetType && it.name == "<init>"
                    }
            }.map { it.index }.reversed().forEach { index ->
                val start = getInstruction<RegisterRangeInstruction>(index).startRegister
                addInstruction(
                    index,
                    "invoke-static/range { v${start + 1} .. v${start + 5} }, " +
                        "$EXTENSION_CLASS->addWelcomeBackOptions(Ljava/util/ArrayList;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)V"
                )
            }
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p1 }, $EXTENSION_CLASS->onWelcomeBackEvent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v0
                    if-eqz v0, :original
                    return-object v0
                    :original
                    nop
                """
            )
        }

        WelcomeBackActivityOnCreateFingerprint.method.apply {
            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            addInstruction(
                returnIndex,
                "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onWelcomeBackCreated(Landroid/app/Activity;)V"
            )
        }

        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
