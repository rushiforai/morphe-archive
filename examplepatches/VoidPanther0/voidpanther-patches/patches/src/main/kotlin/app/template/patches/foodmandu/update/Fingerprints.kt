package app.template.patches.foodmandu.update

import app.morphe.patcher.Fingerprint

/*
 * Play Core requestUpdateFlow success handler emits AppUpdateResult states.
 * Returning early prevents the app from receiving in-app update availability.
 */
object RequestUpdateFlowOnSuccessFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/play/core/ktx/AppUpdateManagerKtxKt\$requestUpdateFlow\$1\$1;",
    name = "onSuccess",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
)
