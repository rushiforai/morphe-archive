package app.morphe.patches.mfp.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.anyInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.mfp.misc.flag.featureFlagHookPatch
import app.morphe.patches.mfp.misc.settings.settingsPatch
import app.morphe.patches.mfp.shared.Constants.COMPATIBILITY_MFP
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.Opcode

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/mfp/patches/HidePremiumPromotionsPatch;"

internal object UpsellActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/myfitnesspal/feature/upsell/UpsellActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_SUPER,
            name = "onCreate",
            parameters = listOf("Landroid/os/Bundle;"),
        )
    )
)

@Suppress("unused")
val hidePremiumPromotionsPatch = bytecodePatch(
    name = "Hide premium promotions",
    description = "Adds an option to hide premium pop-ups shown at launch and after registration, promo cards and nudges."
) {
    compatibleWith(COMPATIBILITY_MFP)

    // Promotion remote feature flags are turned off by the flag hook.
    dependsOn(settingsPatch, featureFlagHookPatch)

    execute {
        // Close the upsell screen when it was opened automatically.
        UpsellActivityOnCreateFingerprint.let {
            it.method.addInstructionsWithLabels(
                it.instructionMatches.first().index + 1,
                """
                    invoke-static { p0 }, $EXTENSION_CLASS->closeAutomaticUpsell(Landroid/app/Activity;)Z
                    move-result v0
                    if-eqz v0, :show
                    return-void
                    :show
                    nop
                """
            )
        }

        // Hide the "Go Premium" buttons: the Today header pill and the small and large
        // buttons used elsewhere. Each is a composable identified by its test tag.
        // Returning before the composable starts its restart group is safe.
        listOf("GoPremiumHeader", "GoPremiumSmall", "GoPremiumLarge").forEach { testTag ->
            Fingerprint(
                accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
                returnType = "V",
                filters = listOf(string(testTag))
            ).method.addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $EXTENSION_CLASS->hideGoPremiumButton()Z
                    move-result v0
                    if-eqz v0, :show
                    return-void
                    :show
                    nop
                """
            )
        }

        // Goals screen "Go Premium. Get Results" footer. It is added as a list footer only
        // when the user is not premium, and removed when that value is true.
        // Override the value only at this check.
        GoalsPremiumFooterFingerprint.let {
            it.method.apply {
                val index = it.instructionMatches.first().index
                val register = getInstruction<TwoRegisterInstruction>(index).registerA

                addInstructions(
                    index + 1,
                    """
                        invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->hideGoalsPremiumFooter(Z)Z
                        move-result v$register
                    """
                )
            }
        }

        // Hide premium features: remove Goals rows marked with a crown before they are
        // added to the list adapter (adapter.addAll(state.rows) in the same method).
        GoalsPremiumFooterFingerprint.method.apply {
            val addAllIndex = instructions.indexOfFirst {
                (it.opcode == Opcode.INVOKE_VIRTUAL || it.opcode == Opcode.INVOKE_INTERFACE) &&
                    ((it as ReferenceInstruction).reference as MethodReference).name == "addAll"
            }
            val rowsRegister = getInstruction<FiveRegisterInstruction>(addAllIndex).registerD

            addInstructions(
                addAllIndex,
                """
                    invoke-static/range { v$rowsRegister .. v$rowsRegister }, $EXTENSION_CLASS->filterLockedGoalRows(Ljava/util/List;)Ljava/util/List;
                    move-result-object v$rowsRegister
                """
            )
        }

        // Premium feature highlight pop-ups ("Timestamps for Food Entries", Add Food) are added
        // to their own window, so they are handled where they are added.
        TimestampHighlightFingerprint.let {
            it.method.apply {
                val index = it.instructionMatches.last().index
                val call = getInstruction<FiveRegisterInstruction>(index)
                replaceInstruction(
                    index,
                    "invoke-static { v${call.registerC}, v${call.registerD}, v${call.registerE} }, " +
                        "$EXTENSION_CLASS->addFeatureHighlight(Landroid/view/WindowManager;Landroid/view/View;Landroid/view/ViewGroup\$LayoutParams;)V"
                )
            }
        }

        // Hide premium features: "Foods Highest in ..." card with "Analyze My Foods" (Nutrition).
        // The card composable creates the lambda class holding the "NonPremiumFoodsList" content.
        val foodsListContentType = Fingerprint(
            filters = listOf(string("NonPremiumFoodsList"))
        ).originalClassDef.type

        Fingerprint(
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
            returnType = "V",
            parameters = listOf("L", "I", "L", "Lkotlin/jvm/functions/Function0;", "L", "I"),
            filters = listOf(
                app.morphe.patcher.newInstance(foodsListContentType)
            )
        ).method.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $EXTENSION_CLASS->hideFoodsHighestCard()Z
                move-result v0
                if-eqz v0, :show
                return-void
                :show
                nop
            """
        )

        // More menu "Go Premium" / free trial row: removed after the last item (HELP) is added.
        app.morphe.patches.mfp.misc.settings.MoreMenuItemsFingerprint.let {
            it.method.apply {
                val addIndex = it.instructionMatches.first().index + 1
                val listRegister = getInstruction<FiveRegisterInstruction>(addIndex).registerC
                addInstructions(
                    addIndex + 2,
                    "invoke-static { v$listRegister }, $EXTENSION_CLASS->removeGoPremiumMenuItems(Ljava/util/List;)V"
                )
            }
        }

        // Calorie and Macro Goals "Craving flexibility? Add a daily goal!" card. The rows of
        // the "Custom Daily Goals" section are built in a list that is then added to the
        // screen's rows: rows.addAll(section). Empty that section when the feature is locked.
        CustomDailyGoalsRowsFingerprint.let {
            it.method.apply {
                val featureIndex = it.instructionMatches.first().index
                val unlockedIndex = (featureIndex until instructions.size).first { index ->
                    getInstruction(index).opcode == Opcode.MOVE_RESULT
                }
                val unlockedRegister = getInstruction<OneRegisterInstruction>(unlockedIndex).registerA

                val addAllIndexes = (featureIndex until instructions.size).filter { index ->
                    val instruction = getInstruction(index)
                    (instruction.opcode == Opcode.INVOKE_VIRTUAL || instruction.opcode == Opcode.INVOKE_INTERFACE) &&
                        ((instruction as ReferenceInstruction).reference as MethodReference).name == "addAll"
                }
                // section.addAll(goals) when unlocked, rows.addAll(top), rows.addAll(section).
                val sectionAddIndex = addAllIndexes[2]
                val sectionRegister = getInstruction<FiveRegisterInstruction>(sectionAddIndex).registerD

                addInstruction(
                    sectionAddIndex,
                    "invoke-static { v$sectionRegister }, $EXTENSION_CLASS->filterCustomDailyGoalsSection(Ljava/util/List;)V"
                )
                addInstruction(
                    unlockedIndex + 1,
                    "invoke-static { v$unlockedRegister }, $EXTENSION_CLASS->setCustomDailyGoalsUnlocked(Z)V"
                )
            }
        }

        // Hide premium features: Progress tab header "Export" icon button.
        // The header calls IconButton(onClick, modifier, enabled, ..., content = Export icon, ...),
        // the last static call that takes a Function0 first and a Function2 sixth.
        ProgressHubHeaderFingerprint.method.apply {
            val callIndex = instructions.indexOfLast {
                if (it.opcode != Opcode.INVOKE_STATIC_RANGE) return@indexOfLast false
                val params = ((it as ReferenceInstruction).reference as MethodReference).parameterTypes
                params.size == 9 &&
                    params[0].toString() == "Lkotlin/jvm/functions/Function0;" &&
                    params[2].toString() == "Z"
            }
            val call = getInstruction<RegisterRangeInstruction>(callIndex)
            val contentRegister = call.startRegister + 5
            val loadIndex = (callIndex - 1 downTo 0).first {
                val instruction = getInstruction(it)
                instruction.opcode == Opcode.SGET_OBJECT &&
                    (instruction as OneRegisterInstruction).registerA == contentRegister
            }
            val field = getInstruction<ReferenceInstruction>(loadIndex).reference as FieldReference

            addInstructionsWithLabels(
                callIndex,
                """
                    invoke-static { }, $EXTENSION_CLASS->hideProgressExport()Z
                    move-result v$contentRegister
                    if-nez v$contentRegister, :skip
                    sget-object v$contentRegister, $field
                """,
                ExternalLabel("skip", getInstruction(callIndex + 1))
            )
        }

        // Hide premium features: the Macronutrients editor's locked Grams page. Its tab is hidden
        // by the view cleaner; a swipe to the page goes back to Percentage instead of opening
        // the premium upsell.
        MacroPageSelectedFingerprint.method.apply {
            val activityField = instructions.first {
                it.opcode == Opcode.IGET_OBJECT &&
                    ((it as ReferenceInstruction).reference as FieldReference).type == MACRO_EDITOR_ACTIVITY
            }.let { (it as ReferenceInstruction).reference as FieldReference }
            fun activityMethod(predicate: (MethodReference) -> Boolean) = instructions.firstNotNullOf {
                val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
                reference?.takeIf { ref -> ref.definingClass == MACRO_EDITOR_ACTIVITY && predicate(ref) }
            }
            val selectPage = activityMethod { it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("I") }
            val entitlement = activityMethod { it.returnType == ENTITLEMENT && it.parameterTypes.isEmpty() }

            addInstructionsWithLabels(
                0,
                """
                    const/4 v0, 0x1
                    if-ne p1, v0, :show
                    invoke-static { }, $EXTENSION_CLASS->hidePremiumFeatures()Z
                    move-result v0
                    if-eqz v0, :show
                    iget-object v0, p0, $activityField
                    invoke-virtual { v0 }, $entitlement
                    move-result-object v1
                    sget-object v0, $ENTITLEMENT->Locked:$ENTITLEMENT
                    if-ne v1, v0, :show
                    iget-object v0, p0, $activityField
                    const-string v1, "${selectPage.name}"
                    invoke-static { v0, v1 }, $EXTENSION_CLASS->selectFirstMacroPage(Landroid/app/Activity;Ljava/lang/String;)V
                    return-void
                    :show
                    nop
                """
            )
        }

        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}

private const val MACRO_EDITOR_ACTIVITY =
    "Lcom/myfitnesspal/feature/goals/ui/customDailyGoals/macros/MacroGoalEditorActivity;"
private const val ENTITLEMENT =
    "Lcom/myfitnesspal/queryenvoy/domain/model/subscriptions/entitlements/Entitlement;"

/**
 * Macronutrients editor page change listener: selecting the locked Grams page opens the upsell.
 */
internal object MacroPageSelectedFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        app.morphe.patcher.fieldAccess(
            definingClass = "Lcom/myfitnesspal/data/premium/navigation/UpsellEntryPoint;",
            name = "MACROS_BY_GRAM",
        ),
    ),
)

/**
 * Calorie and Macro Goals rows. Checks if custom daily goals are unlocked, then builds the
 * "Custom Daily Goals" section after the sorted daily goals.
 */
internal object CustomDailyGoalsRowsFingerprint : Fingerprint(
    filters = listOf(
        methodCall(definingClass = "Ljava/util/Comparator;", name = "comparingInt"),
        app.morphe.patcher.fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lcom/myfitnesspal/queryenvoy/domain/model/subscriptions/entitlements/Feature;",
            name = "CustomDailyGoals",
        ),
    )
)

/**
 * Progress tab header row (title and "Export" button).
 */
internal object ProgressHubHeaderFingerprint : Fingerprint(
    filters = listOf(
        string("ProgressHubHeaderRowProgress"),
        string("ProgressHubHeaderProgress"),
    )
)

/**
 * Shows the Add Food "Timestamps for Food Entries" feature highlight in its own window.
 */
internal object TimestampHighlightFingerprint : Fingerprint(
    name = "run",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        // Fields of the highlight's host include the timestamp row.
        app.morphe.patcher.fieldAccess(type = "Lcom/myfitnesspal/feature/timestamp/view/TimestampRowView;"),
        // WindowManager.addView() is declared on ViewManager.
        methodCall(
            definingClass = "Landroid/view/ViewManager;",
            name = "addView",
        ),
    ),
    custom = { _, classDef -> classDef.interfaces.contains("Ljava/lang/Runnable;") }
)

/**
 * Shows or removes the Goals screen premium list footer, based on a boolean read from the
 * screen state: `if (state.isPremium != shown) { add or remove footer }`.
 */
internal object GoalsPremiumFooterFingerprint : Fingerprint(
    filters = listOf(
        opcode(Opcode.IGET_BOOLEAN),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            definingClass = "Ljava/lang/Boolean;",
            name = "valueOf",
            location = MatchAfterImmediately()
        ),
        methodCall(name = "addFooterView"),
        methodCall(name = "removeFooterView"),
    )
)
