package app.template.patches.hamrobazar.crashlytics

import app.morphe.patcher.Fingerprint

/*
 * CrashlyticsRegistrar.getComponents() registers Crashlytics services with Firebase.
 * Returning an empty component list prevents registration.
 */
object CrashlyticsRegistrarGetComponentsFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/crashlytics/CrashlyticsRegistrar;",
    name = "getComponents",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
)
