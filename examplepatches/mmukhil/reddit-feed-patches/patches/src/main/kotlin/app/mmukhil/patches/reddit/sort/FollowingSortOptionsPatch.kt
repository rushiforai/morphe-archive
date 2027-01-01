package app.mmukhil.patches.reddit.sort

import app.mmukhil.patches.shared.Constants.COMPATIBILITY_REDDIT
import app.mmukhil.patches.shared.addField
import app.mmukhil.patches.shared.addStaticMethod
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val LIST_CLASS = "Ljava/util/List;"
private const val STRING_CLASS = "Ljava/lang/String;"

/**
 * Time ranges of Top and the names of their existing texts, in the order of the menu.
 */
private val topTimeFrames = listOf(
    "HOUR" to "label_past_hour",
    "DAY" to "label_past_24_hours",
    "WEEK" to "label_past_week",
    "MONTH" to "label_past_month",
    "YEAR" to "label_past_year",
    "ALL" to "label_all_time"
)

/**
 * The Following feed has a sort menu with only Best and New, behind a feature flag.
 * Loading the feed already supports every sort and a time range, but the menu only knows the sort.
 *
 * The options of the menu get an optional time range, and the picked time range is kept next to the menu
 * from where it is saved together with the sort.
 */
@Suppress("unused")
val followingSortOptionsPatch = patch(
    name = "Following feed sort options",
    description = "Adds Hot, Top and Rising to the sort menu of the Following feed. " +
            "Top can be sorted by the past hour, 24 hours, week, month, year or all time.",
    default = true
) {
    compatibleWith(COMPATIBILITY_REDDIT)

    execute {
        val optionMatches = SortMenuOptionsFingerprint.instructionMatches
        val menuClass = SortMenuOptionsFingerprint.classDef
        val menuType = menuClass.type
        val optionConstructor =
            optionMatches[1].getInstruction<ReferenceInstruction>().reference as MethodReference
        val optionType = optionConstructor.definingClass

        // region Add the time range to the menu and its options.

        val optionClass = mutableClassDefBy(optionType)
        val sortField = "$optionType->${optionClass.fields.single { it.type == SORT_TYPE_CLASS }.name}:$SORT_TYPE_CLASS"
        val labelField = "$optionType->${optionClass.fields.single { it.type == "I" }.name}:I"

        val timeFrameField = optionClass.addField("timeFrame", TIME_FRAME_CLASS)
        val timeFrameLabelField = optionClass.addField("timeFrameLabel", "I")
        // Set by clicks and read when the sort is saved, which can be on another thread.
        val pickedTimeFrameField = menuClass.addField(
            "pickedTimeFrame", TIME_FRAME_CLASS, AccessFlags.STATIC.value or AccessFlags.VOLATILE.value
        )

        fun createOption(sort: String, label: String, timeFrame: Pair<String, String>? = null) = """
            new-instance v2, $optionType
            sget-object v3, $SORT_TYPE_CLASS->$sort:$SORT_TYPE_CLASS
            const v4, ${resourceId(ResourceType.STRING, label)}
            invoke-direct { v2, v3, v4 }, $optionConstructor
        """ + timeFrame?.let { (name, timeFrameLabel) ->
            """
                sget-object v3, $TIME_FRAME_CLASS->$name:$TIME_FRAME_CLASS
                iput-object v3, v2, $timeFrameField
                const v4, ${resourceId(ResourceType.STRING, timeFrameLabel)}
                iput v4, v2, $timeFrameLabelField
            """
        }.orEmpty()

        // Same order as the website: Best, Hot, New, Top, Rising.
        val appendOption = "invoke-virtual { v0, v2 }, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z\n"
        val addOptionsMethod = menuClass.addStaticMethod(
            "addOptions", listOf(LIST_CLASS), LIST_CLASS, 5,
            """
                new-instance v0, Ljava/util/ArrayList;
                invoke-direct { v0, p0 }, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V
                ${createOption("HOT", "label_sort_hot")}
                const/4 v1, 0x1
                invoke-virtual { v0, v1, v2 }, Ljava/util/ArrayList;->add(ILjava/lang/Object;)V
                ${topTimeFrames.joinToString("") { createOption("TOP", "label_sort_top", it) + appendOption }}
                ${createOption("RISING", "label_sort_rising")}
                $appendOption
                return-object v0
            """
        )

        val listMatch = optionMatches.last()
        val listRegister = listMatch.getInstruction<OneRegisterInstruction>().registerA
        SortMenuOptionsFingerprint.method.addInstructions(
            listMatch.index,
            """
                invoke-static { v$listRegister }, $addOptionsMethod
                move-result-object v$listRegister
            """
        )

        // endregion

        // region Mark the current option.

        // The menu compares the sort of the option with the current sort.
        // Options of Top with another time range have no sort for this comparison.
        val sortIfPickedMethod = menuClass.addStaticMethod(
            "sortIfPicked", listOf(optionType), SORT_TYPE_CLASS, 2,
            """
                iget-object v0, p0, $timeFrameField
                if-eqz v0, :use_sort
                sget-object v1, $pickedTimeFrameField
                if-eq v0, v1, :use_sort
                const/4 v0, 0x0
                return-object v0
                :use_sort
                iget-object v0, p0, $sortField
                return-object v0
            """
        )

        val (textMatch, optionSortMatch, _, clickMatch) = SortMenuFingerprint.instructionMatches
        val textType = textMatch.getInstruction<ReferenceInstruction>().reference.toString()
        val clickType = clickMatch.getInstruction<ReferenceInstruction>().reference.toString()

        optionSortMatch.getInstruction<TwoRegisterInstruction>().let {
            SortMenuFingerprint.method.addInstructions(
                optionSortMatch.index + 1,
                """
                    invoke-static { v${it.registerB} }, $sortIfPickedMethod
                    move-result-object v${it.registerA}
                """
            )
        }

        // endregion

        // region Show the time range in the text of the option.

        mutableClassDefBy(textType).findFieldAccess(labelField).let { (method, index) ->
            val conditionInstruction = method.getInstruction(index - 1)
            val labelInstruction = method.getInstruction<TwoRegisterInstruction>(index)
            val getStringInstruction = method.getInstruction<FiveRegisterInstruction>(index + 1)
            val getStringMethod = method.getInstruction<ReferenceInstruction>(index + 1).reference as MethodReference
            val textRegister = method.getInstruction<OneRegisterInstruction>(index + 2).registerA

            if (conditionInstruction.opcode != Opcode.IF_EQZ || getStringMethod.returnType != STRING_CLASS) {
                throw PatchException("Unexpected code for the text of a sort option")
            }
            // Only used by the condition, so it is free after it.
            val freeRegister = (conditionInstruction as OneRegisterInstruction).registerA
            val composerType = getStringMethod.parameterTypes.first().toString()

            val addTimeFrameMethod = menuClass.addStaticMethod(
                "addTimeFrame", listOf(optionType, composerType, STRING_CLASS), STRING_CLASS, 2,
                """
                    iget v0, p0, $timeFrameLabelField
                    if-eqz v0, :no_time_frame
                    invoke-static { p1, v0 }, $getStringMethod
                    move-result-object v0
                    const-string v1, ": "
                    invoke-virtual { p2, v1 }, $STRING_CLASS->concat($STRING_CLASS)$STRING_CLASS
                    move-result-object v1
                    invoke-virtual { v1, v0 }, $STRING_CLASS->concat($STRING_CLASS)$STRING_CLASS
                    move-result-object v0
                    return-object v0
                    :no_time_frame
                    return-object p2
                """
            )

            method.addInstructions(
                index + 3,
                """
                    invoke-static { v$freeRegister, v${getStringInstruction.registerC}, v$textRegister }, $addTimeFrameMethod
                    move-result-object v$textRegister
                """
            )
            // The label replaces the option in the same register.
            method.addInstructions(index, "move-object v$freeRegister, v${labelInstruction.registerB}")
        }

        // endregion

        // region Keep the picked time range.

        val pickTimeFrameMethod = menuClass.addStaticMethod(
            "pickTimeFrame", listOf(optionType), "Z", 2,
            """
                iget-object v0, p0, $timeFrameField
                sget-object v1, $pickedTimeFrameField
                sput-object v0, $pickedTimeFrameField
                if-eqz v0, :not_changed
                if-eq v0, v1, :not_changed
                const/4 v0, 0x1
                return v0
                :not_changed
                const/4 v0, 0x0
                return v0
            """
        )

        mutableClassDefBy(clickType).findFieldAccess(sortField).let { (method, index) ->
            val sortInstruction = method.getInstruction<TwoRegisterInstruction>(index)
            val compareInstruction = method.getInstruction(index + 1)
            if (compareInstruction.opcode != Opcode.IF_EQ) {
                throw PatchException("Unexpected code for the click on a sort option")
            }
            val optionSortRegister = sortInstruction.registerA
            val currentSortRegister = (compareInstruction as TwoRegisterInstruction).let {
                if (it.registerA == optionSortRegister) it.registerB else it.registerA
            }

            // Clicks on the current sort are ignored. Clear the current sort if the time range is another one.
            method.addInstructions(
                index,
                """
                    invoke-static { v${sortInstruction.registerB} }, $pickTimeFrameMethod
                    move-result v$optionSortRegister
                    if-eqz v$optionSortRegister, :same_time_frame
                    const/4 v$currentSortRegister, 0x0
                    :same_time_frame
                    nop
                """
            )
        }

        // endregion

        // region Load and save the time range.

        LoadFollowingSortFingerprint.let {
            val loadInstruction = it.instructionMatches[2].getInstruction<FiveRegisterInstruction>()
            val sortMatch = it.instructionMatches[4]
            val savedSortRegister = sortMatch.getInstruction<TwoRegisterInstruction>().registerB
            val savedSortType =
                (sortMatch.getInstruction<ReferenceInstruction>().reference as FieldReference).definingClass
            val savedTimeFrameField = classDefBy(savedSortType).fields.single { field ->
                field.type == TIME_FRAME_CLASS
            }
            // Name of the feed, only used to load the sort.
            val freeRegister = loadInstruction.registerD

            it.method.addInstructions(
                sortMatch.index,
                """
                    iget-object v$freeRegister, v$savedSortRegister, $savedSortType->${savedTimeFrameField.name}:$TIME_FRAME_CLASS
                    sput-object v$freeRegister, $pickedTimeFrameField
                """
            )
        }

        val timeFrameOfSortMethod = menuClass.addStaticMethod(
            "timeFrameOfSort", listOf(SORT_TYPE_CLASS), TIME_FRAME_CLASS, 1,
            """
                sget-object v0, $SORT_TYPE_CLASS->TOP:$SORT_TYPE_CLASS
                if-ne p0, v0, :no_time_frame
                sget-object v0, $pickedTimeFrameField
                return-object v0
                :no_time_frame
                const/4 v0, 0x0
                return-object v0
            """
        )

        SaveFollowingSortFingerprint.let {
            val constructorMatch = it.instructionMatches[1]
            val constructorInstruction = constructorMatch.getInstruction<FiveRegisterInstruction>()

            it.method.addInstructions(
                constructorMatch.index,
                """
                    invoke-static { v${constructorInstruction.registerD} }, $timeFrameOfSortMethod
                    move-result-object v${constructorInstruction.registerE}
                """
            )
        }

        // endregion

        // region Show the menu without its feature flag.

        // The flag first checks if the tabs of the home feed are shown. Return that result.
        val flagReference = FollowingSortEnabledFingerprint.instructionMatches[2]
            .getInstruction<ReferenceInstruction>().reference as MethodReference
        mutableClassDefBy(flagReference.definingClass).methods.single {
            it.name == flagReference.name && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }.apply {
            val tabsResult = getInstruction(1)
            if (getInstruction(0).opcode != Opcode.INVOKE_VIRTUAL || tabsResult.opcode != Opcode.MOVE_RESULT) {
                throw PatchException("Unexpected code for the feature flag of the sort menu")
            }
            addInstructions(2, "return v${(tabsResult as OneRegisterInstruction).registerA}")
        }

        // endregion
    }
}

/**
 * @return The only method with an access of the field, and the index of the access.
 */
private fun MutableClass.findFieldAccess(field: String): Pair<MutableMethod, Int> {
    val accesses = methods.flatMap { method ->
        if (method.implementation == null) return@flatMap emptyList()
        method.instructions.mapIndexedNotNull { index, instruction ->
            (method to index).takeIf {
                (instruction as? ReferenceInstruction)?.reference?.toString() == field
            }
        }
    }
    return accesses.singleOrNull() ?: throw PatchException("Expected one access of $field in $type: ${accesses.size}")
}
