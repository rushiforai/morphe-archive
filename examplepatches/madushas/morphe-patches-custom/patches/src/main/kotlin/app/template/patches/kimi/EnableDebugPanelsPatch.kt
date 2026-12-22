package app.template.patches.kimi

import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.KIMI_COMPATIBILITY
import app.template.patches.shared.conditionalReturnTrue

/**
 * Exposes Kimi's hidden developer surfaces (release builds hide them behind an
 * internal build flavor and a MMKV seed): the debug panel with its task/model
 * routes and the ASR debug panel. Both are developer tools, so each switch is
 * off by default; the app keeps its release behavior with the switches off.
 *
 * Note: the same flavor check also guards Kimi's app-environment overrides, which
 * stay untouched — no environment value is written, so the production endpoints
 * keep serving.
 */
@Suppress("unused")
val kimiEnableDebugPanelsPatch = patch(
    name = "Enable debug panels",
    description = "Reveals Kimi's hidden debug panel (model and task route list, dev routes) " +
        "and the ASR debug panel. Both are developer surfaces and off by default; turning " +
        "one on is a support/debug tool, not a feature unlock. Endpoints and purchases " +
        "are unaffected. Switchable from Morphe settings at runtime.",
    default = true,
) {
    compatibleWith(KIMI_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        // Publish the "installed" flag that makes these rows visible in Morphe settings.
        enableKimiStatus("debugPanels")
        kimiInternalFlavor.method.apply {
            conditionalReturnTrue(
                "Lapp/template/extension/phaseai/kimi/KimiHooks;",
                "debugPanelEnabled",
            )
        }
        kimiAsrDebugPanel.method.apply {
            conditionalReturnTrue(
                "Lapp/template/extension/phaseai/kimi/KimiHooks;",
                "asrDebugPanelEnabled",
            )
        }
    }
}