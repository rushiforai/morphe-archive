/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string

/** The callback that shows the "User Experience Improvement Plan" dialog; it stamps "join_improvement_plan" once it has. */
private val improvementPlanDialogFingerprint = Fingerprint(
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(string("join_improvement_plan")),
)

internal val hideImprovementPlanPatch = bytecodePatch {
    execute {
        // Returning false tells the dialog queue that nothing was shown.
        improvementPlanDialogFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """,
        )
    }
}
