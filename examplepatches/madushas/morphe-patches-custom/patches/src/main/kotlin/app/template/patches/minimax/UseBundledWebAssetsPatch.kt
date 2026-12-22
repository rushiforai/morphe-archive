package app.template.patches.minimax

import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.MINIMAX_COMPATIBILITY
import app.template.patches.shared.conditionalReturnFalse
import app.template.patches.shared.conditionalReturnTrue
import app.template.patches.shared.enablePhaseAiStatus

private const val MINIMAX_HOOKS = "Lapp/template/extension/phaseai/minimax/MiniMaxHooks;"

/** Pins Next.js content to the reviewed local bundle instead of independently updated web code. */
@Suppress("unused")
val miniMaxUseBundledWebAssetsPatch = patch(
    name = "Use bundled web assets",
    description = "Makes Qb/a.d(bundleName) true for local asset bundles and disables " +
        "AppSettingUltron.support_offline_update, keeping MiniMax's Next.js UI on the packaged " +
        "version instead of independently delivered updates. Switchable from Morphe settings at " +
        "runtime; turning it off restores the original remote-update path. No JavaScript is modified.",
    default = true,
) {
    compatibleWith(MINIMAX_COMPATIBILITY)

    execute {
        enablePhaseAiStatus("Lapp/template/extension/phaseai/minimax/MiniMaxSettingsStatus;", "bundledWebAssets")
        offlineBundleGate.method.conditionalReturnTrue(MINIMAX_HOOKS, "bundledWebAssetsEnabled")
        offlineUpdateSetting.method.conditionalReturnFalse(MINIMAX_HOOKS, "bundledWebAssetsEnabled")
    }
}
