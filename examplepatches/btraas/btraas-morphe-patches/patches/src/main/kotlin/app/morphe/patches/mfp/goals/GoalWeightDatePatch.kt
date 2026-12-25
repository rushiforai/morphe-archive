package app.morphe.patches.mfp.goals

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.mfp.misc.extension.sharedExtensionPatch
import app.morphe.patches.mfp.shared.Constants.COMPATIBILITY_MFP

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/mfp/patches/GoalWeightDatePatch;"

/** The Goals screen fragment's onViewCreated: its class has the Weekly Goal event subscriber. */
internal object GoalsScreenViewCreatedFingerprint : Fingerprint(
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    custom = { method, classDef ->
        classDef.methods.any { it.name == "onWeightLossGoalDialogEvent" } && method.name == "onViewCreated"
    }
)

@Suppress("unused")
val goalWeightDatePatch = bytecodePatch(
    name = "Goal weight date",
    description = "Adds an optional goal weight date row to the Goals screen, saved on the device.",
) {
    compatibleWith(COMPATIBILITY_MFP)

    dependsOn(sharedExtensionPatch)

    execute {
        GoalsScreenViewCreatedFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->onGoalsViewCreated(Landroid/view/View;)V"
        )
    }
}
