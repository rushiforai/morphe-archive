// Adapted from kveld9 Extra Patches for vi11ain Patches, 2026-12-20.
package app.morphe.patches.moovit

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.Constants

private val rateUsBottomSheetFingerprint = Fingerprint(
    definingClass = "Lcom/moovit/app/gcm/popup/rate/RateUsBottomSheetDialogFragment;",
    name = "onViewCreated",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    returnType = "V",
)

@Suppress("unused")
val moovitRemoveRateUsPatch = bytecodePatch(
    name = "Remove Rate Us Prompts",
    description = "Suppresses the in-app rating prompt and its store redirect.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_MOOVIT)

    execute {
        rateUsBottomSheetFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual {p0}, Landroidx/fragment/app/i;->dismiss()V
                return-void
            """.trimIndent(),
        )

        println("[Remove Rate Us Prompts] Applied 1 hook -> rate prompts suppressed.")
    }
}
