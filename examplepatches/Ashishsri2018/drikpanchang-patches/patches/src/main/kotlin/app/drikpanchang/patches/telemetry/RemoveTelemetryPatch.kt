package app.drikpanchang.patches.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.returnEarly
import app.drikpanchang.patches.shared.Constants.COMPATIBILITY_DRIKPANCHANG

// FirebaseInitProvider and ComponentDiscoveryService are intentionally kept:
// DpApplication.onCreate and DpActivity call Firebase components (Crashlytics,
// Remote Config, FCM) through FirebaseApp and crash if it is uninitialized.
private val TELEMETRY_COMPONENTS = setOf(
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.firebase.sessions.SessionLifecycleService",
    "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
)

private val TELEMETRY_PERMISSIONS = setOf(
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
)

// Obfuscated FirebaseCrashlytics: recordException.
internal object CrashlyticsRecordExceptionFingerprint : Fingerprint(
    definingClass = "Lhg1;",
    name = "b",
    returnType = "V",
    parameters = listOf("Ljava/lang/Throwable;")
)

// Obfuscated FirebaseCrashlytics: setCustomKey.
internal object CrashlyticsCustomKeyFingerprint : Fingerprint(
    definingClass = "Lhg1;",
    name = "c",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;")
)

internal object AnalyticsSetCurrentScreenFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setCurrentScreen",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Ljava/lang/String;",
        "Ljava/lang/String;"
    )
)

@Suppress("unused")
val removeTelemetryPatch = patch(
    name = "Remove telemetry",
    description = "Disables Firebase Crashlytics reporting, Analytics screen reporting and the measurement, sessions and data-transport upload components; removes the install-referrer permission. Firebase initialization is kept so FCM push reminders keep working.",
    default = true
) {
    compatibleWith(COMPATIBILITY_DRIKPANCHANG)

    execute {
        // hg1.a() (Crashlytics.getInstance equivalent) is left intact: call
        // sites chain b/c on its result without a null check (NPE otherwise).
        CrashlyticsRecordExceptionFingerprint.method.returnEarly()
        CrashlyticsCustomKeyFingerprint.method.returnEarly()
        AnalyticsSetCurrentScreenFingerprint.method.returnEarly()

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("uses-permission").toList()
                .filter { it.attribute("android:name").orEmpty() in TELEMETRY_PERMISSIONS }
                .forEach { it.remove() }

            for (tag in listOf("provider", "service", "receiver")) {
                manifest.elements(tag).toList()
                    .filter { it.attribute("android:name").orEmpty() in TELEMETRY_COMPONENTS }
                    .forEach { it.setAttribute("android:enabled", "false") }
            }
        }
    }
}
