package app.yair.patches.mysudo.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.yair.patches.mysudo.shared.Constants.COMPATIBILITY_MYSUDO
import app.yair.patches.mysudo.shared.UNIT

@Suppress("unused")
val disableInstallTrackingPatch = patch(
    name = "Disable install tracking",
    description = "MySudo no longer records which ad or link you installed or opened the app from.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MYSUDO)

    execute {
        listOf(CaptureLinkFingerprint, CaptureInstallFingerprint).forEach {
            it.method.addInstructions(
                0,
                """
                    sget-object t0, $UNIT
                    return-object t0
                """,
            )
        }
        listOf(SendInstallAtStartFingerprint, SendInstallOnOpenFingerprint).forEach {
            it.method.addInstructions(0, "return-void")
        }
    }
}
