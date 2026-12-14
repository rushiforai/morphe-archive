package app.adrianoowo.patches.creative.signin

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal val AutoLaunchSignInFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("IS_LAUNCH_APP_TRIGGERED"),
    filters = listOf(
        string("IS_LAUNCH_APP_TRIGGERED"),
        methodCall(
            definingClass = "Landroid/content/Intent;",
            name = "putExtra",
        ),
        methodCall(
            definingClass = "Landroid/content/Context;",
            name = "startActivity",
        ),
    ),
)
