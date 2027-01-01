package me.toidicakhia.patches.calc991

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.CALC991_APKS_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CALC991_COMPATIBILITY
import me.toidicakhia.patches.util.addMetaData
import org.w3c.dom.Element

private const val PATCH_NAME = "Calc991 Disable analytics / telemetry"
private const val ANDROID_MANIFEST = "AndroidManifest.xml"

/**
 * Firebase reads these switches before the app process runs any code, so they
 * stay effective even though the app never calls setAnalyticsCollectionEnabled().
 */
private val TELEMETRY_META_DATA = mapOf(
    "firebase_data_collection_default_enabled" to "false",
    "firebase_analytics_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_performance_collection_enabled" to "false",
    "firebase_sessions_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "google_analytics_automatic_screen_reporting_enabled" to "false",
)

private val TELEMETRY_COMPONENTS = setOf(
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.firebase.sessions.SessionLifecycleService",
)

/**
 * Fire the component registrars into no-ops. Crashlytics and Sessions create
 * their preference/session files and queue transport work even when their
 * manifest collection flags are false, so their components are not registered
 * with FirebaseApp at all. Analytics Connector only bridges Google Analytics
 * with Firebase and is unused without analytics.
 */
private val TELEMETRY_REGISTRARS = listOf(
    "Lcom/google/firebase/crashlytics/CrashlyticsRegistrar;",
    "Lcom/google/firebase/sessions/FirebaseSessionsRegistrar;",
    "Lcom/google/firebase/analytics/connector/internal/AnalyticsConnectorRegistrar;",
)

/** ComponentDiscoveryService meta-data names for the registrars above. */
private val TELEMETRY_REGISTRAR_KEYS = setOf(
    "com.google.firebase.components:com.google.firebase.crashlytics.CrashlyticsRegistrar",
    "com.google.firebase.components:com.google.firebase.sessions.FirebaseSessionsRegistrar",
    "com.google.firebase.components:com.google.firebase.analytics.connector.internal.AnalyticsConnectorRegistrar",
)

/**
 * Central Firebase Analytics event queue (`FirebaseAnalyticsImpl.zza(zzb)`).
 * The app logs events by building the internal event runnable directly and
 * handing it to this method, bypassing FirebaseAnalytics.logEvent, so stubbing
 * the public API would not stop it. No-op the queue itself.
 */
private val AnalyticsQueueFingerprint = Fingerprint(
    definingClass = "Lygffpsehbd/rx/r7;",
    name = "c",
    parameters = listOf("Lygffpsehbd/rx/n7;"),
    returnType = "V",
)

@Suppress("unused")
val calc991DisableAnalyticsPatch = patch(
    name = "Disable analytics / telemetry",
    description = "Disables Firebase Analytics, Crashlytics, Sessions and Google Analytics " +
        "collection, removes the AppMeasurement upload services and drops every queued " +
        "Firebase Analytics event before it reaches the measurement SDK. Remote Config, " +
        "Firebase Auth and Firestore stay available.",
    default = true,
) {
    compatibleWith(CALC991_COMPATIBILITY, CALC991_APKS_COMPATIBILITY)
    dependsOn(pairIpBypassPatch)

    execute {
        var removedComponents = 0
        var removedRegistrars = 0
        document(ANDROID_MANIFEST).use { manifest ->
            TELEMETRY_META_DATA.forEach { (name, value) -> manifest.addMetaData(name, value) }

            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("$PATCH_NAME: AndroidManifest.xml has no application element")
            val children = (0 until application.childNodes.length)
                .mapNotNull { application.childNodes.item(it) as? Element }
            for (child in children) {
                val name = child.getAttribute("android:name")
                if (child.tagName in setOf("activity", "activity-alias", "service", "receiver", "provider") &&
                    name in TELEMETRY_COMPONENTS
                ) {
                    application.removeChild(child)
                    removedComponents++
                    continue
                }
                // Drop the telemetry registrars from Firebase's ComponentDiscoveryService
                // so Crashlytics/Sessions classes are never loaded at all.
                if (child.tagName == "service" &&
                    name == "com.google.firebase.components.ComponentDiscoveryService"
                ) {
                    val metas = (0 until child.childNodes.length)
                        .mapNotNull { child.childNodes.item(it) as? Element }
                        .filter { it.tagName == "meta-data" &&
                            it.getAttribute("android:name") in TELEMETRY_REGISTRAR_KEYS }
                    for (meta in metas) {
                        child.removeChild(meta)
                        removedRegistrars++
                    }
                }
            }
        }
        if (removedComponents == 0) {
            throw PatchException("$PATCH_NAME: telemetry services/receivers not found in AndroidManifest.xml")
        }
        if (removedRegistrars == 0) {
            throw PatchException("$PATCH_NAME: telemetry ComponentRegistrar metadata not found in AndroidManifest.xml")
        }

        // Unregister Crashlytics, Sessions and Analytics Connector from FirebaseApp.
        for (registrarType in TELEMETRY_REGISTRARS) {
            val registrar = mutableClassDefBy(registrarType)
            val getComponents = registrar.methods.firstOrNull {
                it.name == "getComponents" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/util/List;"
            } ?: throw PatchException("$PATCH_NAME: $registrarType.getComponents() not found")
            getComponents.addInstructions(
                0,
                """
                    invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
            )
        }

        // Drop every Firebase Analytics event queued by the app or SDK wrappers.
        AnalyticsQueueFingerprint.matchSingle().method.addInstructions(0, "return-void")
    }
}
