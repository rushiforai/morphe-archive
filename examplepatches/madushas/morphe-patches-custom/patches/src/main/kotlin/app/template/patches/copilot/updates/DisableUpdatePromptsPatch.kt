package app.template.patches.copilot.updates

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COPILOT_COMPATIBILITY
import app.template.patches.shared.conditionalReturnFalse
import app.template.patches.shared.conditionalReturnVoid
import app.template.patches.shared.enablePhaseAiStatus
import app.template.patches.shared.patchLog
import app.template.patches.shared.requireExactlyOneMatch

private fun Fingerprint.requireUniqueMethod(what: String) =
    requireExactlyOneMatch(matchAllOrNull(), what).method

private const val COPILOT_HOOKS = "Lapp/template/extension/phaseai/copilot/CopilotHooks;"
private const val COPILOT_STATUS = "Lapp/template/extension/phaseai/copilot/CopilotSettingsStatus;"

internal val copilotForcedAppUpgrade = Fingerprint(
    definingClass = "Lcom/microsoft/office/plat/appupgrade/d;",
    name = "c",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

internal val copilotOptionalAppUpgrade = Fingerprint(
    definingClass = "Lcom/microsoft/office/plat/appupgrade/d;",
    name = "d",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

internal val copilotPlayAppUpdateNudge = Fingerprint(
    definingClass = "Lcom/microsoft/office/officemobile/appupdatenudge/f;",
    name = "d",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * Suppresses Microsoft Copilot's forced/optional app-upgrade dialogs (`appupgrade.d.c/d`)
 * and the Play Core in-app update nudge launcher (`appupdatenudge.f.d`). The app keeps working on the
 * installed build; manual updates from the store remain available. Runtime-switchable in
 * Morphe settings.
 */
@Suppress("unused")
val copilotDisableUpdatePromptsPatch = patch(
    name = "Disable update prompts",
    description = "Suppresses Microsoft Copilot's forced and optional app-upgrade dialogs " +
        "plus the Play Core in-app update nudge at launch. Manual store updates remain " +
        "available; the app keeps running on the installed build.",
    default = true,
) {
    category("Quality of life")
    compatibleWith(COPILOT_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus(COPILOT_STATUS, "updatePrompts")
        copilotForcedAppUpgrade
            .requireUniqueMethod("Copilot forced upgrade check appupgrade.d;->c(Context)Z")
            .conditionalReturnFalse(COPILOT_HOOKS, "updatePromptsDisabled")
        copilotOptionalAppUpgrade
            .requireUniqueMethod("Copilot optional upgrade check appupgrade.d;->d(Context)Z")
            .conditionalReturnFalse(COPILOT_HOOKS, "updatePromptsDisabled")
        copilotPlayAppUpdateNudge
            .requireUniqueMethod("Copilot Play update nudge launcher appupdatenudge.f;->d()V")
            .conditionalReturnVoid(COPILOT_HOOKS, "updatePromptsDisabled")
        patchLog("Copilot update prompts disabled (toggle in Morphe settings)")
    }
}
