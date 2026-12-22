package app.template.patches.minimax

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.MINIMAX_COMPATIBILITY
import app.template.patches.shared.clearBody
import app.template.patches.shared.ensureRegisters
import app.template.patches.shared.enablePhaseAiStatus

/** Optional model/media UI experiment; no entitlement, credit or generation changes. */

@Suppress("unused")
val miniMaxShowGatedModelsPatch = patch(
    name = "Show gated models (UI only)",
    description = "Makes lg/v.n() and lg/u.F() follow the Morphe settings toggle to expose the " +
        "local model/media picker options. UI experiment only: premium models, credits, uploads " +
        "and generation quotas remain server-enforced.",
    default = true,
) {
    compatibleWith(MINIMAX_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus("Lapp/template/extension/phaseai/minimax/MiniMaxSettingsStatus;", "gatedModels")
        applyMiniMaxModelUi(modelPickerGate.method, mediaPickerGate.method)
    }
}

internal fun applyMiniMaxModelUi(modelMethod: MutableMethod, mediaMethod: MutableMethod) {
    modelMethod.apply {
        clearBody()
        ensureRegisters(1)
        addInstructions(
            0,
            """
            invoke-static {}, Lapp/template/extension/phaseai/minimax/MiniMaxHooks;->gatedModelsShown()Z
            move-result v0
            return v0
            """.trimIndent(),
        )
    }
    mediaMethod.apply {
        clearBody()
        ensureRegisters(1)
        addInstructions(
            0,
            """
            invoke-static {}, Lapp/template/extension/phaseai/minimax/MiniMaxHooks;->gatedModelsShown()Z
            move-result v0
            return v0
            """.trimIndent(),
        )
    }
}
