package app.fyfix.patches.vneditor.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.vneditor.shared.Constants.COMPATIBILITY_VN

/**
 * Spoofs the VN Pro entitlement everywhere it is checked client-side.
 *
 * Everything gated behind the VN Pro entitlement is client-side checked
 * through the gates hooked below: premium filters, effects, transitions,
 * templates, fonts, stickers and graphics, custom LUT (`.cube`) import,
 * chroma key and mask tools, project folders, the 100-project cap, the
 * one-share-per-day limit and export presets.
 *
 * The Pro tab and upgrade prompts are handled by [hideProUiPatch] so they
 * can be hidden without unlocking anything.
 *
 * Cloud-side features (AI credits, VN Cloud sync, account-bound purchases)
 * stay locked because they are verified server-side.
 */
@Suppress("unused")
val vnPremiumPatch = bytecodePatch(
    name = "Unlock VN Premium",
    description = "Spoofs the VN Pro entitlement check. Unlocks premium filters, effects, " +
        "transitions, templates, fonts and stickers, custom LUT import, chroma key and masks, " +
        "project folders, removes the project and sharing limits, and unlocks export presets. " +
        "Server-side features (AI credits, cloud sync) stay locked.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VN)

    execute {
        // PremiumServiceImpl.e() — used across export ads / feature gates.
        PremiumServiceIsProFingerprint.method.addInstructions(0, """
            const/4 v0, 0x1
            return v0
        """)

        // PremiumManage.isPro — CreateViewState.showUpgrade + draft AdsLayout filter.
        PremiumManageIsProFingerprint.method.addInstructions(0, """
            const/4 v0, 0x1
            return v0
        """)
    }
}
