package app.morphe.patches.linkex

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.linkex.Constants.COMPATIBILITY_LINKEX

internal object InAppReviewNoContextFingerprint : Fingerprint(
    returnType = "Z",
    strings = listOf(
        "InAppReviewPlugin",
        "noContextOrActivity: called",
    ),
)

internal object InAppUpdateStartFlowFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(
        "UPDATE_NOT_STARTED",
        "START_UPDATE_FAILED",
    ),
)

@Suppress("unused")
val disableUpdateAndReviewPatch =
    bytecodePatch(
        name = "Disable In-App Update & Review Prompts",
        description = "Disables Google Play in-app update prompts and in-app review dialogs.",
    ) {
        compatibleWith(COMPATIBILITY_LINKEX)

        execute {
            // Make InAppReviewPlugin report unavailable / skip review flow cleanly
            InAppReviewNoContextFingerprint.methodOrNull?.addInstructions(
                0,
                """
                const/4 v0, 0x1
                return v0
                """.trimIndent(),
            )

            // Skip launching the Play in-app update intent flow
            InAppUpdateStartFlowFingerprint.methodOrNull?.addInstructions(
                0,
                """
                return-void
                """.trimIndent(),
            )
        }
    }
