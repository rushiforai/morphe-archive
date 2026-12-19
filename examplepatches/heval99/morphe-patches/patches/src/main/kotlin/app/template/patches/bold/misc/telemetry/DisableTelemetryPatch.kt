package app.template.patches.bold.misc.telemetry

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_BOLD
import app.template.patches.shared.misc.telemetry.forceAnalyticsDeactivated

private const val MEASUREMENT_SDK = "Lcom/google/android/gms/measurement/api/AppMeasurementSdk;"
private const val PERF_CONFIG = "Lcom/google/firebase/perf/config/ConfigResolver;"
private const val CRASHLYTICS_COLLECTION_KEY = "firebase_crashlytics_collection_enabled"

/**
 * Bold's only telemetry is Firebase: Analytics, Crashlytics and Performance Monitoring (no other
 * tracker SDK is bundled).
 * 1. Analytics: the "firebase_analytics_collection_deactivated" manifest read answers true (shared
 *    with Sofascore, FotMob and EX File Manager), and AppMeasurementSdk.logEvent returns at once.
 * 2. Crashlytics: its data-collection arbiter (the only class holding the collection-enabled key)
 *    answers false for every no-arg boolean, so no report is sent.
 * 3. Performance Monitoring: ConfigResolver.isPerformanceMonitoringEnabled() answers false, so no
 *    trace, network metric or gauge is collected.
 * Push (Firebase Messaging) and Remote Config are untouched.
 */
@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Disables analytics, crash reporting and performance monitoring.",
) {
    compatibleWith(COMPATIBILITY_BOLD)

    execute {
        // 1. Firebase Analytics.
        forceAnalyticsDeactivated()
        val logEvents = mutableClassDefBy(MEASUREMENT_SDK).methods.filter {
            it.name == "logEvent" && it.returnType == "V" && it.implementation != null
        }
        if (logEvents.isEmpty()) throw PatchException("$MEASUREMENT_SDK has no concrete logEvent")
        logEvents.forEach { it.returnEarly() }

        // 2. Crashlytics.
        val holders = classDefByStrings(CRASHLYTICS_COLLECTION_KEY).toList()
        if (holders.isEmpty()) throw PatchException("No class holds \"$CRASHLYTICS_COLLECTION_KEY\"")
        for (classDef in holders) {
            mutableClassDefBy(classDef).methods
                .filter { it.implementation != null && it.returnType == "Z" && it.parameterTypes.isEmpty() }
                .forEach { it.returnEarly(false) }
        }

        // 3. Firebase Performance.
        mutableClassDefBy(PERF_CONFIG).methods.singleOrNull {
            it.name == "isPerformanceMonitoringEnabled" && it.returnType == "Z" &&
                it.parameterTypes.isEmpty() && it.implementation != null
        }?.returnEarly(false) ?: throw PatchException("$PERF_CONFIG.isPerformanceMonitoringEnabled()Z not found")
    }
}
