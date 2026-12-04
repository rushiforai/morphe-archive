package app.fyfix.patches.vneditor.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.vneditor.shared.Constants.COMPATIBILITY_VN

/**
 * Adapted from Paresh-Maheshwari/paresh-patches (GPLv3).
 *
 * Everything gated behind the VN Pro entitlement is client-side checked
 * through the premium flag hooked below: premium filters, effects,
 * transitions, templates, fonts, stickers and graphics, custom LUT (.cube)
 * import, chroma key and mask tools, project folders, project/sharing
 * limits, export presets, and the Pro tab and upgrade prompts in the UI.
 *
 * Cloud-side features (AI credits, VN Cloud sync, account-bound purchases)
 * stay locked because they are verified server-side.
 */
@Suppress("unused")
val vnPremiumPatch = bytecodePatch(
    name = "Unlock VN Premium",
    description = "Spoofs the VN Pro entitlement check. Unlocks premium filters, effects, " +
        "transitions, templates, fonts and stickers, custom LUT import, chroma key and masks, " +
        "project folders, removes project and sharing limits, unlocks export presets, " +
        "and hides the Pro tab and upgrade prompts. Server-side features " +
        "(AI credits, cloud sync) stay locked.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VN)

    execute {
        // Return true for isPremium — unlocks watermark removal, export quality, template limits.
        IsPremiumFingerprint.method.addInstructions(0, """
            const/4 v0, 0x1
            return v0
        """)

        // Hide Pro/Crown tab — force parameter to false so original code sets GONE.
        SetShowProItemFingerprint.method.addInstructions(0, """
            const/4 p1, 0x0
        """)
    }
}
