package app.template.patches.nepaltelecom.messaging

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_NEPAL_TELECOM

private object SetMessagingAutoInitEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/messaging/FirebaseMessaging;",
    name = "setAutoInitEnabled",
    returnType = "V",
    parameters = listOf("Z"),
)

@Suppress("unused")
val disableFirebaseMessagingAutoInitRuntimePatch = patch(
    name = "Disable Firebase Messaging auto init at runtime",
    description = "Forces Firebase Messaging automatic initialization to remain disabled at runtime.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NEPAL_TELECOM)

    execute {
        SetMessagingAutoInitEnabledFingerprint.method.addInstructions(0, "const/4 p1, 0x0")
    }
}
