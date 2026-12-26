package app.template.patches.grok

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.GROK_COMPATIBILITY
import app.template.patches.shared.kotlinUnitInstanceField
import app.template.patches.shared.getFreeRegisterProvider
import app.template.patches.shared.ensureRegisters
import app.template.patches.shared.patchLog
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Hides Grok's subscription reminder surfaces by forcing the UI-only upsell flags
 * off: the Try Premium toolbar pill, the sidebar/settings Premium Upgrade banners,
 * the model-picker premium card and offer/upsell nags. Account state, model access,
 * generation and quotas remain server-enforced; this only removes the reminders.
 *
 * Switchable from Morphe settings at runtime; the flag dispatcher fails open, so
 * Grok's original flag value is used whenever no override applies.
 */
@Suppress("unused")
val grokHidePremiumRemindersPatch = patch(
    name = "Hide premium reminders",
    description = "Hides Grok's Try Premium pill, sidebar and settings Upgrade banners, " +
        "model-picker premium card and subscription offer nags. Chat, sign-in, account " +
        "state, model access and quotas are unchanged. Switchable from Morphe settings " +
        "at runtime.",
    default = true,
) {
    compatibleWith(GROK_COMPATIBILITY)
    dependsOn(grokFeatureFlagHookPatch)
    execute {
        enableGrokStatus("premiumReminders")
        val unitField = kotlinUnitInstanceField()

        // Drawer/sidebar upsell banner composables (blue pill with the Grok logo).
        // Both styles are shared by the drawer and settings banners; hide the whole
        // banner (container + text) rather than only its content lambda.
        listOf("Lb90/hc;", "Llg/u0;").forEach { owner ->
            mutableClassDefByOrNull(owner)
                ?.methods
                ?.firstOrNull {
                    it.name == "c" && it.returnType == "V" &&
                        it.parameterTypes.map { p -> p.toString() } == listOf(
                            "I", "Ljava/lang/String;", "Ljava/lang/String;",
                            "Ljp/p0;", "Lkotlin/jvm/functions/Function0;", "Lzp/p;"
                        )
                }
                ?.also { patchLog("Hide premium reminders: hooked upsell banner $owner") }
                ?.conditionalReturnVoid("premiumRemindersHidden")
        }
        mutableClassDefByOrNull("Llg/u0;")
            ?.methods
            ?.firstOrNull {
                it.name == "a" && it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf(
                        "I", "Ljava/lang/String;", "Ljava/lang/String;",
                        "Ljp/p0;", "Lkotlin/jvm/functions/Function0;", "Lzp/p;"
                    )
            }
            ?.also { patchLog("Hide premium reminders: hooked upsell banner lg.u0.a") }
            ?.conditionalReturnVoid("premiumRemindersHidden")

        // The banner card container in db0.b.n wraps the be.v1 branch above in a
        // clickable surface. Return early from that composable too so no invisible
        // clickable region is left behind at the top of the model selector.
        mutableClassDefByOrNull("Ldb0/b;")
            ?.methods
            ?.firstOrNull {
                it.name == "n" && it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf(
                        "I", "Ljp/p0;", "Lkotlin/jvm/functions/Function2;", "Lzp/p;"
                    )
            }
            ?.also { patchLog("Hide premium reminders: hooked model-selector banner container") }
            ?.conditionalReturnVoidWhenPremiumRemindersHidden()

        // Model-selector "Premium / Access to premium intelligence" upsell banner
        // lives in be.v1 lambda branch 3; hide the whole banner card while keeping
        // the model rows (including locked models) intact.
        mutableClassDefByOrNull("Lbe/v1;")
            ?.methods
            ?.firstOrNull {
                it.name == "invoke" && it.returnType == "Ljava/lang/Object;" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf(
                        "Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"
                    )
            }
            ?.also { patchLog("Hide premium reminders: hooked model-selector upsell banner") }
            ?.conditionalReturnUnitForModelSelectorUpsell(unitField)

        // Full-screen "Unlock the ultimate AI subscription" offer sheet (Cursor
        // account unification). Only this upsell composable is gated; the other
        // b90.ec helpers are generic buttons/cards used across the app.
        mutableClassDefByOrNull("Lb90/ec;")
            ?.methods
            ?.firstOrNull {
                it.name == "d" && it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf(
                        "Llg/a;", "Lkotlin/jvm/functions/Function0;", "Lzp/p;", "Ljp/p0;", "I"
                    )
            }
            ?.also { patchLog("Hide premium reminders: hooked subscription offer sheet") }
            ?.conditionalReturnVoid("premiumRemindersHidden")

        // Settings/sidebar Premium Upgrade card composable. Optional because R8 can
        // move it on older supported targets; when present it is hidden conditionally.
        mutableClassDefByOrNull("Lb90/fc;")
            ?.methods
            ?.firstOrNull {
                it.name == "a" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf(
                        "Lxo0/k;", "Lkotlin/jvm/functions/Function1;", "Lzp/p;", "Ljp/p0;", "I"
                    )
            }
            ?.also { patchLog("Hide premium reminders: hooked settings/sidebar upsell card") }
            ?.conditionalReturnVoid("premiumRemindersHidden")

        // Home suggestion chip renderer for "Try {tier}" (zg.a2 suggestion model).
        mutableClassDefByOrNull("Lz3/y;")
            ?.methods
            ?.firstOrNull {
                it.name == "a" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf(
                        "Loj0/b;", "Lzp/p;", "Ljp/p0;", "I"
                    )
            }
            ?.also { patchLog("Hide premium reminders: hooked zg.a2 suggestion chip renderer") }
            ?.conditionalReturnVoidForPremiumSuggestion()

        // Filter premium suggestion chips from the home list right after it is built.
        mutableClassDefByOrNull("Lvg/h;")
            ?.methods
            ?.firstOrNull {
                it.name == "s" && it.returnType == "V"
            }
            ?.also { patchLog("Hide premium reminders: hooked home suggestion list filter") }
            ?.filterPremiumSuggestionsAfterBuild()

        // Grok's main home screen also builds suggestion chips through z3.y.g;
        // filter there too so both home variants drop the premium chip.
        mutableClassDefByOrNull("Lz3/y;")
            ?.methods
            ?.firstOrNull {
                it.name == "g" && it.returnType == "V"
            }
            ?.also { patchLog("Hide premium reminders: hooked home z3.y.g suggestion filter") }
            ?.filterPremiumSuggestionsAfterBuild()

        // Home/composer suggestion chip renderer (1.2.67 uses b90.i1.a for the
        // "Try {tier}" chip fed by the zg.a2 suggestion model).
        mutableClassDefByOrNull("Lb90/i1;")
            ?.methods
            ?.firstOrNull {
                it.name == "a" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf(
                        "Ly3/y3;", "Lkotlin/jvm/functions/Function1;", "Lzp/p;", "Ljp/p0;", "I"
                    )
            }
            ?.also { patchLog("Hide premium reminders: hooked b90.i1 suggestion chip renderer") }
            ?.conditionalReturnVoidForPremiumSuggestion()
    }
}

private fun MutableMethod.conditionalReturnVoidWhenPremiumRemindersHidden() {
    val flag = getFreeRegisterProvider(0, 2).getFreeRegister()
    addInstructionsWithLabels(
        0,
        """
        invoke-static {}, Lapp/template/extension/phaseai/grok/GrokHooks;->isPremiumRemindersHidden()Z
        move-result v$flag
        if-eqz v$flag, :morphe_keep_banner_container
        return-void
        """.trimIndent(),
        ExternalLabel("morphe_keep_banner_container", getInstruction(0)),
    )
}

private fun MutableMethod.conditionalReturnUnitForModelSelectorUpsell(unitField: String) {
    val resultRegister = runCatching {
        getFreeRegisterProvider(0, 2).getFreeRegister()
    }.getOrElse { return }
    addInstructionsWithLabels(
        0,
        """
        iget-byte v$resultRegister, p0, Lbe/v1;->a:B
        invoke-static {v$resultRegister}, Lapp/template/extension/phaseai/grok/GrokHooks;->hideModelSelectorUpsell(I)Z
        move-result v$resultRegister
        if-eqz v$resultRegister, :morphe_keep_model_selector_upsell
        sget-object v$resultRegister, $unitField
        return-object v$resultRegister
        """.trimIndent(),
        ExternalLabel("morphe_keep_model_selector_upsell", getInstruction(0)),
    )
}

private fun MutableMethod.filterPremiumSuggestionsAfterBuild() {
    val implementation = implementation ?: return
    val instructions = implementation.instructions.toList()
    for (index in instructions.indices) {
        val instruction = instructions[index]
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        if (reference?.definingClass != "Lz3/y;" || reference.name != "i") continue
        val resultInstruction = instructions.getOrNull(index + 1) as? OneRegisterInstruction ?: continue
        addInstructions(
            index + 2,
            """
            invoke-static {v${resultInstruction.registerA}}, Lapp/template/extension/phaseai/grok/GrokHooks;->filterPremiumSuggestions(Ljava/util/List;)Ljava/util/List;
            move-result-object v${resultInstruction.registerA}
            """.trimIndent(),
        )
        return
    }
}

private fun MutableMethod.conditionalReturnVoidForPremiumSuggestion() {
    val resultRegister = runCatching {
        getFreeRegisterProvider(0, 1).getFreeRegister()
    }.getOrElse {
        // Methods with every original local live need one extra scratch local; grow the
        // register frame before assembling the injection so p0 still resolves correctly.
        val implementation = implementation ?: return
        val oldCount = implementation.registerCount
        val scratch = oldCount - parameterTypes.size
        ensureRegisters(oldCount + 1)
        scratch
    }
    addInstructions(
        0,
        """
        invoke-static {p0}, Lapp/template/extension/phaseai/grok/GrokHooks;->hidePremiumSuggestion(Ljava/lang/Object;)Z
        move-result v$resultRegister
        if-eqz v$resultRegister, :morphe_original_premium_suggestion
        return-void
        :morphe_original_premium_suggestion
        """.trimIndent(),
    )
}
