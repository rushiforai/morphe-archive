package app.template.patches.copilot.upsells

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COPILOT_COMPATIBILITY
import app.template.patches.shared.conditionalReturnFalse
import app.template.patches.shared.enablePhaseAiStatus
import app.template.patches.shared.patchLog
import app.template.patches.shared.requireExactlyOneMatch

private fun Fingerprint.requireUniqueMethod(what: String) =
    requireExactlyOneMatch(matchAllOrNull(), what).method

private const val COPILOT_HOOKS = "Lapp/template/extension/phaseai/copilot/CopilotHooks;"
private const val COPILOT_STATUS = "Lapp/template/extension/phaseai/copilot/CopilotSettingsStatus;"

internal val copilotUpsellNudgeGate = Fingerprint(
    definingClass = "Lcom/microsoft/office/inapppurchase/AIUpsellNudgeManager;",
    name = "canShowNudge",
    returnType = "Z",
    parameters = emptyList(),
)

internal val copilotFeatureUpsellSheet = Fingerprint(
    definingClass = "Lcom/microsoft/office/inapppurchase/OfficeFeatureUpsellBottomSheet;",
    name = "isUpsellEnabled",
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * Hides client-side Copilot AI upsell nudges and the premium feature upsell sheet.
 * Server-driven Cowork/Premium trial banners and actual subscriptions are untouched;
 * this is cosmetic and never unlocks Copilot Pro.
 */
@Suppress("unused")
val copilotHideUpsellsPatch = patch(
    name = "Hide upgrade nudges",
    description = "Suppresses client-side Copilot AI upsell nudges and the premium feature " +
        "upsell bottom sheet. Does not unlock Copilot Pro/Cowork Premium or remove " +
        "server-driven trial/upgrade banners. Off by default.",
    default = false,
) {
    category("Quality of life")
    compatibleWith(COPILOT_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus(COPILOT_STATUS, "hideUpsells")
        copilotUpsellNudgeGate
            .requireUniqueMethod("Copilot AIUpsellNudgeManager.canShowNudge()")
            .conditionalReturnFalse(COPILOT_HOOKS, "upsellsHidden")
        copilotFeatureUpsellSheet
            .requireUniqueMethod("Copilot OfficeFeatureUpsellBottomSheet.isUpsellEnabled()")
            .conditionalReturnFalse(COPILOT_HOOKS, "upsellsHidden")
        patchLog("Copilot client upsell nudges suppressed (toggle in Morphe settings)")
    }
}
