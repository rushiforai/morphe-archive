package app.template.patches.vianet.dashboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_VIANET

@Suppress("unused")
val suppressRouterRestartDialogPatch = patch(
    name = "Suppress Vianet router restart dialog",
    description = "Returns from the default dashboard click path before the router-restart \"Attention\" dialog is built. Other click cases and server-side router controls are unchanged.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VIANET)

    execute {
        DashboardAttentionDialogFingerprint.let { fingerprint ->
            // The packed-switch falls through to the default dialog path; matched cases jump away.
            val packedSwitch = fingerprint.instructionMatches.first()
            fingerprint.method.addInstructions(packedSwitch.index + 1, "return-void")
        }
    }
}
