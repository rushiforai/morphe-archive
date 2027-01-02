package me.toidicakhia.patches.chessdna

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.CHESSDNA_APKS_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CHESSDNA_COMPATIBILITY
import me.toidicakhia.patches.util.addMetaData
import org.w3c.dom.Element

private const val PATCH_NAME = "Chess DNA Disable analytics / telemetry"
private const val ANDROID_MANIFEST = "AndroidManifest.xml"

/**
 * Firebase reads these switches before the app process runs any code, so they
 * stay effective even though the Flutter app never calls
 * `setAnalyticsCollectionEnabled()`.
 */
internal val CHESSDNA_TELEMETRY_META_DATA = mapOf(
    "firebase_data_collection_default_enabled" to "false",
    "firebase_analytics_collection_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "google_analytics_automatic_screen_reporting_enabled" to "false",
)

/**
 * Measurement components declared by the Firebase Analytics dependency. They
 * are removed while Firebase Messaging, Installations and Transport (needed
 * by FCM and OneSignal push) stay registered.
 */
private val TELEMETRY_COMPONENTS = setOf(
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
)

/**
 * Analytics Connector only bridges Google Analytics with Firebase. It is not
 * used by FCM and is dropped from ComponentDiscoveryService metadata.
 */
private const val ANALYTICS_COMPONENT_DISCOVERY_SERVICE =
    "com.google.firebase.components.ComponentDiscoveryService"
private const val ANALYTICS_CONNECTOR_REGISTRAR_KEY =
    "com.google.firebase.components:com.google.firebase.analytics.connector.internal.AnalyticsConnectorRegistrar"

/**
 * Central Firebase Analytics task queue: `W3.a(T3)` dispatches every queued
 * event/command to the measurement executor. No-oping it drops all Analytics
 * tasks before they reach the measurement SDK while the Flutter Analytics
 * plugin's futures still complete, so the WebView and Dart code do not hang.
 */
internal object ChessDnaAnalyticsQueueFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/internal/measurement/W3;",
    name = "a",
    parameters = listOf("Lcom/google/android/gms/internal/measurement/T3;"),
    returnType = "V",
)

@Suppress("unused")
val chessDnaDisableAnalyticsPatch = patch(
    name = "Disable analytics / telemetry",
    description = "Disables Firebase Analytics and Google Analytics collection, removes the AppMeasurement " +
        "upload services and drops queued Firebase Analytics tasks while keeping Firebase Messaging (FCM) " +
        "and OneSignal push notifications.",
    default = true,
) {
    compatibleWith(CHESSDNA_COMPATIBILITY, CHESSDNA_APKS_COMPATIBILITY)
    dependsOn(chessDnaBypassPairIpPatch)

    execute {
        var removedComponents = 0
        var removedRegistrars = 0
        document(ANDROID_MANIFEST).use { manifest ->
            CHESSDNA_TELEMETRY_META_DATA.forEach { (name, value) -> manifest.addMetaData(name, value) }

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
                if (child.tagName == "service" && name == ANALYTICS_COMPONENT_DISCOVERY_SERVICE) {
                    val metas = (0 until child.childNodes.length)
                        .mapNotNull { child.childNodes.item(it) as? Element }
                        .filter {
                            it.tagName == "meta-data" &&
                                it.getAttribute("android:name") == ANALYTICS_CONNECTOR_REGISTRAR_KEY
                        }
                    for (meta in metas) {
                        child.removeChild(meta)
                        removedRegistrars++
                    }
                }
            }
        }
        if (removedComponents == 0) {
            throw PatchException("$PATCH_NAME: measurement components not found in AndroidManifest.xml")
        }
        if (removedRegistrars == 0) {
            throw PatchException("$PATCH_NAME: Analytics Connector registrar not found in AndroidManifest.xml")
        }

        // Drop every Firebase Analytics task queued by the app or SDK wrappers.
        ChessDnaAnalyticsQueueFingerprint.matchSingle().method.addInstructions(0, "return-void")
    }
}
