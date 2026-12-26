package app.template.patches.ncellapp.telemetry

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_NCELL_APP

@Suppress("unused")
val disableClarityPatch = patch(
    name = "Disable Ncell Microsoft Clarity",
    description = "Prevents Microsoft Clarity session replay from initializing.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NCELL_APP)

    execute {
        listOf(
            ClarityInitializeActivityFingerprint.method,
            ClarityInitializeContextFingerprint.method,
        ).forEach { method ->
            method.addInstructions(
                0,
                """
                    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                    return-object v0
                """,
            )
        }
    }
}
