package app.fyfix.patches.vneditor.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.vneditor.shared.Constants.COMPATIBILITY_VN

/**
 * Hides the Pro/crown tab in the bottom navigation bar.
 *
 * Standalone so it can be used without the premium unlock: the navigation
 * layout receives "show Pro item = false", which is exactly what the stock
 * app passes once a VN Pro subscription is active, so no upgrade banner or
 * crown entry point is drawn.
 */
@Suppress("unused")
val hideProUiPatch = bytecodePatch(
    name = "Hide Pro tab & upgrade prompts",
    description = "Hides the Pro tab in the bottom navigation bar so the upgrade " +
        "entry point disappears. Works standalone or together with Unlock VN Premium.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VN)

    execute {
        // Force the show-Pro parameter to false so the original code sets the tab GONE.
        SetShowProItemFingerprint.method.addInstructions(0, """
            const/4 p1, 0x0
        """)
    }
}
