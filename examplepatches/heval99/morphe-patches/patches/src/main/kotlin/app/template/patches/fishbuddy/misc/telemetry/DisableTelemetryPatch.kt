package app.template.patches.fishbuddy.misc.telemetry

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_FISHBUDDY
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

// Mapbox Maps' Java telemetry bridge: every concrete method that builds or sends an event. The
// names are the SDK's own MapTelemetry interface plus its internal senders (the class is kept).
private val MAPBOX_VOID_SENDERS = listOf(
    "onAppUserTurnstileEvent",
    "onPerformanceEvent",
    "sendMapLoadEvent",
    "sendEvent",
)

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Disables analytics, session recording and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_FISHBUDDY)

    execute {
        // 1. LogRocket session replay: the SDK is never constructed, as when the user opts out of
        // session recording in the app's own settings. The app's start helper and the SDK's
        // maybeGetInstance() callers already handle "no instance".
        LogRocketInitFingerprint.method.returnEarly()

        // 1b. LogRocket's startup provider no longer installs its crash handler or uploads leftover
        // crash files; it still reports a successful start so the app's provider list is unchanged.
        val initProvider = LogRocketInitProviderFingerprint.method
        if (initProvider.implementation == null) {
            throw PatchException("Disable telemetry: $LOGROCKET_INIT_PROVIDER->onCreate has no implementation")
        }
        initProvider.returnEarly(true)

        // 2. Firebase Analytics (and the ad ID), Crashlytics and Sessions read as off, as the
        // manifest switches would set them but in the bytecode (no resource re-encode, rule 12).
        // Firebase Performance is not bundled; Messaging, Installations, Remote Config, Auth,
        // Firestore and App Check are untouched.
        forceFirebaseManifestSwitches(
            app = "FishBuddy",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = false,
        )

        // 3. Mapbox Maps telemetry (Java layer): turnstile, map-load and performance events are
        // never built or sent, and shouldSendEvents() answers false. Map rendering is unaffected.
        val mapbox = mutableClassDefBy(MAPBOX_TELEMETRY)
        for (name in MAPBOX_VOID_SENDERS) {
            val senders = mapbox.methods.filter { it.name == name && it.returnType == "V" && it.implementation != null }
            if (senders.isEmpty()) throw PatchException("Disable telemetry: no concrete $MAPBOX_TELEMETRY->$name")
            senders.forEach { it.returnEarly() }
        }
        MapboxShouldSendEventsFingerprint.method.returnEarly(false)
    }
}
