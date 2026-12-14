package app.adrianoowo.patches.creative.updates

import app.adrianoowo.patches.creative.shared.Constants.COMPATIBILITY_CREATIVE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

@Suppress("unused")
val disableUpdateDialogsPatch = patch(
    name = "Disable update dialogs",
    description = "Disables recurring app update and firmware update popup prompts while keeping manual firmware checks working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CREATIVE)

    execute {
        ShouldShowUpdateDialogFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
    }
}
