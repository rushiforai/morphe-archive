package app.template.patches.smartwod.telemetry

import app.morphe.patcher.Fingerprint

// React Native Firebase's Crashlytics module (the class and its @ReactMethod names are kept for
// React Native's reflection). sendUnsentReports() uploads the reports queued while collection is
// off, so it must not run.
object RnCrashlyticsSendUnsentReportsFingerprint : Fingerprint(
    definingClass = "Lio/invertase/firebase/crashlytics/ReactNativeFirebaseCrashlyticsModule;",
    name = "sendUnsentReports",
    returnType = "V",
    parameters = listOf(),
    custom = { method, _ -> method.implementation != null },
)
