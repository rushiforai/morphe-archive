package app.morphe.patches.mfp.layout.diary

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patches.mfp.misc.settings.settingsPatch
import app.morphe.patches.mfp.shared.Constants.COMPATIBILITY_MFP
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/mfp/patches/ClassicDiary;"

private const val SHEET_EXTENSION_CLASS =
    "Lapp/morphe/extension/mfp/patches/CompleteDiarySheet;"

private const val EXERCISE_ENTRY =
    "Lcom/myfitnesspal/shared/model/v2/MfpExerciseEntry;"

internal object ClassicDiaryOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/myfitnesspal/feature/diary/ui/diaryV2/DiaryV2Activity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

@Suppress("unused")
val classicDiaryPatch = bytecodePatch(
    name = "Classic diary",
    description = "Adds an option to show the diary in the classic layout from before April 2026: " +
        "\"Goal - Food + Exercise = Remaining\" etc."
) {
    compatibleWith(COMPATIBILITY_MFP)

    dependsOn(settingsPatch)

    execute {
        // Draw the classic layout over the diary screen once its content is set.
        ClassicDiaryOnCreateFingerprint.method.apply {
            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            addInstructions(
                returnIndex,
                "invoke-static { p0 }, $EXTENSION_CLASS->onDiaryCreated(Landroid/app/Activity;)V"
            )
        }

        /** Sets the string an extension method returns, which is a placeholder until now. */
        fun setExtensionString(extensionClass: String, methodName: String, value: String) {
            mutableClassDefBy(extensionClass).methods.first { it.name == methodName }.apply {
                val index = instructions.indexOfFirst { it.opcode == Opcode.CONST_STRING }
                val register = getInstruction<OneRegisterInstruction>(index).registerA
                replaceInstruction(index, "const-string v$register, \"$value\"")
            }
        }

        fun javaName(type: String) = type.substring(1, type.length - 1).replace('/', '.')

        // Name of the diary view model method that opens food logging for a meal.
        val logFoodMethodName = Fingerprint(
            returnType = "V",
            parameters = listOf("Ljava/lang/String;"),
            filters = listOf(string("diary_log_cta_tapped"))
        ).originalMethod.name
        setExtensionString(EXTENSION_CLASS, "logFoodMethodName", logFoodMethodName)

        // Diary event classes that take arguments, found by their text.
        val eventClasses = listOf(
            "FoodRowLongPressed(foodEntryId=",
            "ToggleRowSelection(foodEntryId=",
            "MoveToMeal(foodEntryId=",
        ).joinToString(";") { prefix ->
            val type = Fingerprint(
                name = "toString",
                returnType = "Ljava/lang/String;",
                filters = listOf(string(prefix))
            ).originalClassDef.type
            prefix.substringBefore('(') + "=" + javaName(type)
        }
        setExtensionString(EXTENSION_CLASS, "eventClassNames", eventClasses)

        // The diary service methods that get an exercise entry by its local id and delete it,
        // found by their text. Passed as "service class,get method,delete method".
        val deleteExercise = Fingerprint(
            returnType = "Z",
            parameters = listOf(EXERCISE_ENTRY),
            filters = listOf(string("SYNCV2: public deleteExerciseEntryLocally local id = %s"))
        ).originalMethod
        val getExercise = Fingerprint(
            definingClass = deleteExercise.definingClass,
            returnType = EXERCISE_ENTRY,
            parameters = listOf("J"),
            filters = listOf(string("SELECT * FROM exercise_entries WHERE id = ?"))
        ).originalMethod
        setExtensionString(
            EXTENSION_CLASS,
            "exerciseServiceNames",
            "${javaName(deleteExercise.definingClass)},${getExercise.name},${deleteExercise.name}"
        )

        // The app's "Diary complete!" sheet, the Compose function of the class that draws the
        // complete diary header: sheet(onDismiss, onViewProgress, modifier, composer, changed).
        val sheetClass = Fingerprint(filters = listOf(string("complete_diary_header")))
            .matchAllOrNull()!!.map { it.originalClassDef }.distinct().single()
        val sheet = sheetClass.methods.single { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
                method.parameterTypes.map(CharSequence::toString).let { types ->
                    types.size == 5 && types[0] == "Lkotlin/jvm/functions/Function0;" &&
                        types[1] == "Lkotlin/jvm/functions/Function0;" && types[4] == "I"
                }
        }
        setExtensionString(SHEET_EXTENSION_CLASS, "sheetFunction", "${javaName(sheetClass.type)},${sheet.name}")

        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
