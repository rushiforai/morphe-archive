package app.template.patches.copilot.onboarding

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.COPILOT_COMPATIBILITY
import app.template.patches.shared.enablePhaseAiStatus
import app.template.patches.shared.getFreeRegisterProvider
import app.template.patches.shared.patchLog

private const val COPILOT_HOOKS = "Lapp/template/extension/phaseai/copilot/CopilotHooks;"
private const val COPILOT_STATUS = "Lapp/template/extension/phaseai/copilot/CopilotSettingsStatus;"

internal val copilotOnboardingDecision = Fingerprint(
    definingClass = "Lcom/microsoft/copilot/core/features/fre/domain/usecase/c;",
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lcom/microsoft/copilot/core/features/fre/domain/usecase/c;",
        "Lcom/microsoft/copilot/core/features/fre/domain/f;",
        "Lkotlin/coroutines/jvm/internal/c;",
    ),
)

/**
 * Skips Copilot's own first-run/welcome FRE decision pipeline by returning Boolean.FALSE
 * when the runtime toggle is enabled. Legal, privacy, consent and account sign-in screens
 * are separate flows and are never touched.
 */
@Suppress("unused")
val copilotSkipOnboardingPatch = patch(
    name = "Skip Copilot onboarding",
    description = "Suppresses Copilot's first-run welcome/FRE decision pipeline. Privacy, " +
        "sign-in, consent and legal screens are untouched; verify after app updates. " +
        "Off by default.",
    default = false,
) {
    category("Quality of life")
    compatibleWith(COPILOT_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus(COPILOT_STATUS, "skipOnboarding")
        val method = copilotOnboardingDecision.matchOrNull()?.method
            ?: throw PatchException("Missing Copilot FRE onboarding decision method")
        method.instrumentCopilotSkipOnboarding()
        patchLog("Copilot onboarding FRE decision can be skipped (toggle in Morphe settings)")
    }
}

internal fun MutableMethod.instrumentCopilotSkipOnboarding() {
    val register = runCatching { getFreeRegisterProvider(0, 1).getFreeRegister() }.getOrNull()
        ?: throw PatchException("Copilot onboarding hook has no free register")
    addInstructions(
        0,
        """
        invoke-static {}, $COPILOT_HOOKS->skipOnboarding()Z
        move-result v$register
        if-eqz v$register, :morphe_copilot_stock_onboarding
        sget-object v$register, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
        return-object v$register
        :morphe_copilot_stock_onboarding
        """.trimIndent(),
    )
}
