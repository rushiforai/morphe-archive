package app.akkay.patches.adguard

import app.akkay.patches.shared.Constants.COMPATIBILITY_ADGUARD
import app.akkay.patches.shared.Constants.COMPATIBILITY_ADGUARD_TV
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

@Suppress("unused")
val disableUpdateCheckPatch = patch(
    name = "Disable Update Check",
    description = "Disables periodic app update checking while keeping filter, DNS, and other background updates intact.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ADGUARD)
    compatibleWith(COMPATIBILITY_ADGUARD_TV)

    execute {
        AppUpdateCheckFingerprint.method.addInstructions(
            0,
            """
                return-void
            """.trimIndent()
        )
    }
}
