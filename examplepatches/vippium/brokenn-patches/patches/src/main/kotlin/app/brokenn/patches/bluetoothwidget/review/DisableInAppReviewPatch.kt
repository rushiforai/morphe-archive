package app.brokenn.patches.bluetoothwidget.review

import app.brokenn.patches.bluetoothwidget.shared.Constants.COMPATIBILITY_BLUETOOTH_WIDGET
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val disableInAppReviewPatch = bytecodePatch(
    name = "Disable in-app review",
    description = "Stops the Play Store rating card from appearing in the app.",
) {
    compatibleWith(COMPATIBILITY_BLUETOOTH_WIDGET)

    execute {

        LaunchReviewFlowFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                invoke-static {v0}, Lcom/google/android/gms/tasks/Tasks;->forResult(Ljava/lang/Object;)Lcom/google/android/gms/tasks/Task;
                move-result-object v0
                return-object v0
            """,
        )
    }
}
