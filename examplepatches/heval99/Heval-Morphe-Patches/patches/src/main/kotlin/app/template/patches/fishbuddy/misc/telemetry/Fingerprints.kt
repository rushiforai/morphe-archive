package app.template.patches.fishbuddy.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal const val LOGROCKET_CORE = "Lcom/logrocket/core/LogRocketCore;"
internal const val MAPBOX_TELEMETRY = "Lcom/mapbox/maps/module/telemetry/MapTelemetryImpl;"

// LogRocket's one initialiser: the static method that constructs the core. The app calls it from
// FishBuddyApplication.attachBaseContext (through the SDK's start helper) unless the user opted out
// of session recording, and that helper already treats a failed init as "no recording", so a
// skipped init is a state the app handles itself. R8 renamed the method (stock: f), so it is found
// by the constructor call, which has no other caller.
internal object LogRocketInitFingerprint : Fingerprint(
    definingClass = LOGROCKET_CORE,
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = LOGROCKET_CORE, name = "<init>"),
    ),
)

// LogRocket's startup ContentProvider (kept by name, the manifest references it). Its onCreate()
// installs the SDK's uncaught-exception wrapper and runs a task that uploads leftover crash files.
internal const val LOGROCKET_INIT_PROVIDER = "Lcom/logrocket/core/ApplicationInitProvider;"

internal object LogRocketInitProviderFingerprint : Fingerprint(
    definingClass = LOGROCKET_INIT_PROVIDER,
    name = "onCreate",
    returnType = "Z",
    parameters = listOf(),
)

// Mapbox Maps' Java telemetry bridge (kept by name, it is the SDK's service class).
internal object MapboxShouldSendEventsFingerprint : Fingerprint(
    definingClass = MAPBOX_TELEMETRY,
    name = "shouldSendEvents",
    returnType = "Z",
    parameters = listOf(),
)
