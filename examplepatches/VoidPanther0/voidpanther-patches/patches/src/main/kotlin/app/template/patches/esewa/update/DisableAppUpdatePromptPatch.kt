package app.template.patches.esewa.update

import app.morphe.patcher.patch.patch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.template.patches.shared.Constants.COMPATIBILITY_ESEWA

@Suppress("unused")
val disableAppUpdatePromptPatch = patch(
    name = "Disable app update prompt",
    description = "Makes the update check report that no update is required, ignoring the server response.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ESEWA)

    execute {
        CheckEsewaAppUpdateStatusFingerprint.method.addInstructions(
            0,
            """
                new-instance t0, Lcom/f1soft/esewa/mf/update/esewa/domain/usecase/EsewaAppUpdateStatus${'$'}NoUpdateRequired;
                const/4 t1, 0x0
                invoke-direct { t0, t1 }, Lcom/f1soft/esewa/mf/update/esewa/domain/usecase/EsewaAppUpdateStatus${'$'}NoUpdateRequired;-><init>(Z)V
                return-object t0
            """,
        )
    }
}
