package app.template.patches.nepaltelecom.analytics

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_NEPAL_TELECOM

private object SetAnalyticsCollectionEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setAnalyticsCollectionEnabled",
    returnType = "V",
    parameters = listOf("Z"),
)

@Suppress("unused")
val disableFirebaseAnalyticsCollectionRuntimePatch = patch(
    name = "Disable Firebase Analytics collection at runtime",
    description = "Forces Firebase Analytics collection to remain disabled at runtime.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NEPAL_TELECOM)

    execute {
        SetAnalyticsCollectionEnabledFingerprint.method.addInstructions(0, "const/4 p1, 0x0")
    }
}
