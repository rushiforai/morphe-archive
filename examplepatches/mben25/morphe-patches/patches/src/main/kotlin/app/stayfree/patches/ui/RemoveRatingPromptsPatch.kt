package app.stayfree.patches.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.stayfree.patches.shared.Constants.COMPATIBILITY_STAYFREE
import app.stayfree.patches.shared.resource.restoreServiceFilesPatch

@Suppress("unused")
val removeRatingPromptsPatch = bytecodePatch(
    name = "Remove rating and survey popups",
    description = "Never shows the \"Rate StayFree\" dialog, the Play Store review sheet or the " +
        "\"Thanks for using StayFree… Take the survey\" popup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_STAYFREE)
    dependsOn(restoreServiceFilesPatch)

    execute {
        // No prompt shown: covers the rating dialog, the Play review sheet and the demographic prompt.
        ShowPromoFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        // Rollout -1 makes the Compose dialog take its own "not for this user" branch.
        StayFreeSurveyRolloutFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, -0x1
                return v0
            """,
        )

        // Answer isAvailable/requestReview with false without opening the review sheet;
        // keep openStoreListing (a deliberate "Rate us" tap) working.
        InAppReviewMethodCallFingerprint.method.addInstructionsWithLabels(
            0,
            """
                iget-object v0, p1, Lio/flutter/plugin/common/MethodCall;->method:Ljava/lang/String;
                const-string v1, "openStoreListing"
                invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v1
                if-nez v1, :keep
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                invoke-interface {p2, v0}, Lio/flutter/plugin/common/MethodChannel${'$'}Result;->success(Ljava/lang/Object;)V
                return-void
                :keep
                nop
            """,
        )
    }
}
