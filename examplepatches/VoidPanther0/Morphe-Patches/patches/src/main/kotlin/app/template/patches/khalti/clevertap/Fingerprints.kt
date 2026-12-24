package app.template.patches.khalti.clevertap

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/*
 * CleverTap's Application.onCreate registers the activity lifecycle callbacks
 * that drive session and in-app tracking. The registration is followed by a
 * log line with this exact text, so the pair is stable even if the callback
 * field is renamed.
 */
object CleverTapLifecycleRegistrationFingerprint : Fingerprint(
    definingClass = "Lcom/clevertap/android/sdk/Application;",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/app/Application;",
            name = "registerActivityLifecycleCallbacks",
        ),
        string("Activity Lifecycle Callback successfully registered"),
    ),
)
