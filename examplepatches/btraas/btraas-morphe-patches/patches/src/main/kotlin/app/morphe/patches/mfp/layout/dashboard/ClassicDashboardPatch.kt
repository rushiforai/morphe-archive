package app.morphe.patches.mfp.layout.dashboard

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.string
import app.morphe.patches.mfp.misc.settings.settingsPatch
import app.morphe.patches.mfp.shared.Constants.COMPATIBILITY_MFP
import app.morphe.patches.mfp.shared.Constants.TAB_BAR_VIEW
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/morphe/extension/mfp/patches/ClassicDashboard;"
private const val DATA_CLASS = "Lapp/morphe/extension/mfp/patches/ClassicDashboardData;"
private const val MAIN_ACTIVITY = "Lcom/myfitnesspal/feature/main/ui/MainActivity;"
private const val FEATURE = "Lcom/myfitnesspal/queryenvoy/domain/model/subscriptions/entitlements/Feature;"

/**
 * The net carbs service's "net carbs mode is on" check:
 * setting on && net carbs available && the user has the Net Carbs Premium feature.
 */
internal object NetCarbsModeFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(returnType = "Z", parameters = listOf()),
        methodCall(definingClass = "this", returnType = "Z", parameters = listOf()),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = FEATURE, name = "NetCarbs"),
        methodCall(returnType = "Z", parameters = listOf(FEATURE)),
    ),
)

internal object MainActivityOnResumeFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "onResume",
    returnType = "V",
    parameters = listOf(),
)

private val classicDashboardResourcePatch = resourcePatch {
    execute {
        copyResources(
            "mfp-classic",
            ResourceGroup(
                "drawable",
                *listOf(
                    "ic_calories_base_goal", "ic_calories_food", "ic_calories_burned", "ic_user_steps",
                    "ic_user_steps_goal_achieved", "ic_user_exercise_goal_achieved", "ic_exercise_burned",
                    "ic_exercise_time", "ic_union", "ic_weight_default", "steps_chart_preview", "ic_sleep",
                    "ic_recipes", "ic_workouts", "ic_apps", "ic_friends", "ic_plus_transparent",
                    "ic_system_chevron_right", "ic_bell_no_notifications",
                    "ic_goal_selected", "ic_bottom_nav_dashboard", "ic_bottom_nav_dashboard_selected",
                ).map { "morphe_classic_$it.xml" }.toTypedArray()
            )
        )
    }
}

@Suppress("unused")
val classicDashboardPatch = bytecodePatch(
    name = "Classic dashboard",
    description = "Adds an option to show the dashboard from before April 2026, replacing the Today tab."
) {
    compatibleWith(COMPATIBILITY_MFP)

    dependsOn(settingsPatch, classicDashboardResourcePatch)

    execute {
        // The extension finds the tab bar view by its class name.
        if (classDefByOrNull(TAB_BAR_VIEW) == null) throw PatchException("Tab bar view $TAB_BAR_VIEW not found")

        // Show the dashboard over the Today tab of the main screen.
        MainActivityOnResumeFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS->attach(Landroid/app/Activity;)V"
        )

        val names = linkedMapOf<String, String>()

        // App component: the Dagger component held by the application, and its providers
        // of the legacy services, found where screens inject them into readable fields.
        fun provider(definingClass: String, fieldName: String): FieldReference {
            val method = Fingerprint(
                filters = listOf(fieldAccess(opcode = Opcode.IPUT_OBJECT, definingClass = definingClass, name = fieldName))
            ).method
            val put = method.instructions.indexOfFirst {
                it.opcode == Opcode.IPUT_OBJECT &&
                    ((it as ReferenceInstruction).reference as FieldReference).let { f ->
                        f.definingClass == definingClass && f.name == fieldName
                    }
            }
            return (put downTo 0).firstNotNullOf { index ->
                val instruction = method.getInstruction(index)
                if (instruction.opcode != Opcode.IGET_OBJECT) null
                else (instruction as ReferenceInstruction).reference as FieldReference
            }
        }

        val diary = provider("Lcom/myfitnesspal/feature/diary/ui/activity/CompleteDiaryActivity;", "diaryService")
        val component = diary.definingClass
        names["component"] = mutableClassDefBy("Lcom/myfitnesspal/app/MyFitnessPalApp;").fields
            .first { it.type == component }.name
        names["diary"] = diary.name
        names["weight"] = provider("Lcom/myfitnesspal/feature/diary/ui/activity/CompleteDiaryActivity;", "userWeightService").name
        names["session"] = provider("Lcom/myfitnesspal/feature/goals/ui/customDailyGoals/macros/MacroGoalEditorActivity;", "session").name
        names["progress"] = provider("Lcom/myfitnesspal/feature/progress/ui/activity/ShareProgressActivity;", "progressService").name
        names["messages"] = provider("Lcom/myfitnesspal/feature/friends/ui/messages/DetailedMessageActivity;", "messageService").name

        // Diary day (legacy DiaryDay): consumed nutrient, goal, exercise calories and minutes.
        val consumed = Fingerprint(
            returnType = "F",
            parameters = listOf("I"),
            filters = listOf(string("unknown_meal_name"))
        )
        val dayClass = consumed.originalClassDef
        names["day"] = dayClass.type.substring(1, dayClass.type.length - 1).replace('/', '.')
        names["consumed"] = consumed.originalMethod.name
        names["goal"] = dayClass.methods.first {
            it.returnType == "F" && it.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                it.name != consumed.originalMethod.name
        }.name
        names["burned"] = dayClass.methods.first { method ->
            method.returnType == "F" && method.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                method.implementation?.instructions?.any {
                    (it as? ReferenceInstruction)?.reference.let { ref ->
                        ref is FieldReference && ref.definingClass == "Lcom/myfitnesspal/shared/model/v1/ExerciseEntry;"
                    }
                } == true
        }.name
        // Loads the day's entries, water, notes and goal from the database.
        names["load"] = Fingerprint(
            definingClass = dayClass.type,
            returnType = "V",
            parameters = listOf(),
            filters = listOf(string("Failed to load from database"))
        ).originalMethod.name
        names["minutes"] = dayClass.methods.first {
            it.returnType == "F" && it.parameterTypes.isEmpty()
        }.name

        // User weight service: goal weight in pounds (falls back to 100 lb).
        names["goalWeight"] = Fingerprint(
            returnType = "F",
            parameters = listOf(),
            filters = listOf(literal(100.0f)),
            custom = { _, classDef ->
                classDef.methods.any { it.returnType == "Lcom/myfitnesspal/platform/units/Weight;" && it.parameterTypes.isEmpty() }
            }
        ).originalMethod.name

        // The Today tab (a Kotlin object of the sealed main tab class), relabeled Dashboard.
        names["todayTab"] = Fingerprint(
            name = "toString",
            returnType = "Ljava/lang/String;",
            parameters = listOf(),
            filters = listOf(string("MANAGE_MY_DAY")),
            custom = { _, classDef -> classDef.staticFields.any { it.type == classDef.type } }
        ).originalClassDef.type.let { it.substring(1, it.length - 1).replace('/', '.') }

        // Workout routines: opened by the More menu through the gym workouts SDK singleton.
        app.morphe.patches.mfp.misc.settings.MoreMenuItemClickFingerprint.method.apply {
            val sdk = "Lio/uacf/gymworkouts/ui/sdk/UacfGymWorkoutsUiSdkImpl;"
            val castIndex = instructions.indexOfFirst {
                it.opcode == Opcode.CHECK_CAST && (it as ReferenceInstruction).reference.toString() == sdk
            }
            val getter = (castIndex downTo 0).firstNotNullOf { index ->
                val instruction = getInstruction(index)
                if (instruction.opcode != Opcode.INVOKE_STATIC) null
                else (instruction as ReferenceInstruction).reference as MethodReference
            }
            val open = instructions.drop(castIndex).firstNotNullOf {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { ref ->
                    ref.definingClass == sdk && ref.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;")
                }
            }
            names["workouts"] = listOf(
                getter.definingClass.substring(1, getter.definingClass.length - 1).replace('/', '.'),
                getter.name,
                open.name,
            ).joinToString(",")
        }

        // Net carbs: the app's net carbs service (injected into screens as netCarbsService),
        // its "mode on" check, and the Premium check of a feature.
        // Screens get it from the app component (component.provider), or through a setter.
        names["netCarbs"] = Fingerprint(
            filters = listOf(fieldAccess(opcode = Opcode.IPUT_OBJECT, name = "netCarbsService"))
        ).matchAllOrNull()!!.firstNotNullOf { match ->
            val put = match.instructionMatches.first().index
            (put downTo 0).firstNotNullOfOrNull { index ->
                val instruction = match.method.getInstruction(index)
                if (instruction.opcode != Opcode.IGET_OBJECT) null
                else ((instruction as ReferenceInstruction).reference as FieldReference)
                    .takeIf { it.definingClass == component }?.name
            }
        }
        NetCarbsModeFingerprint.let { fingerprint ->
            fun called(index: Int) = (fingerprint.method.getInstruction<ReferenceInstruction>(
                fingerprint.instructionMatches[index].index).reference as MethodReference).name
            names["netCarbsEnabled"] = fingerprint.originalMethod.name
            names["premiumHas"] = called(3)
        }
        names["feature"] = FEATURE.substring(1, FEATURE.length - 1).replace('/', '.')

        val text = names.entries.joinToString(";") { "${it.key}=${it.value}" }
        mutableClassDefBy(DATA_CLASS).methods.first { it.name == "names" }.apply {
            val index = instructions.indexOfFirst { it.opcode == Opcode.CONST_STRING }
            val register = getInstruction<OneRegisterInstruction>(index).registerA
            replaceInstruction(index, "const-string v$register, \"$text\"")
        }

        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
