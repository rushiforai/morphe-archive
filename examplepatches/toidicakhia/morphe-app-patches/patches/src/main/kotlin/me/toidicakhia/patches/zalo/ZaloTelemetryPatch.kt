package me.toidicakhia.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.ZALO_APKS_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.ZALO_COMPATIBILITY
import me.toidicakhia.patches.util.addMetaData
import org.w3c.dom.Element

private const val PATCH_NAME = "Zalo Disable analytics / telemetry"
private const val ANDROID_MANIFEST = "AndroidManifest.xml"

internal val ZALO_TELEMETRY_META_DATA = mapOf(
    "firebase_data_collection_default_enabled" to "false",
    "firebase_analytics_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_performance_collection_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true",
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

@Suppress("unused")
val zaloDisableTelemetryPatch = patch(
    name = "Disable analytics / telemetry",
    description = "Disables Firebase Analytics, Crashlytics, Performance and Sessions collection " +
        "and removes the measurement/session services while keeping Firebase Messaging (FCM) for push.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY, ZALO_APKS_COMPATIBILITY)

    execute {
        var removedComponents = 0
        document(ANDROID_MANIFEST).use { manifest ->
            ZALO_TELEMETRY_META_DATA.forEach { (name, value) -> manifest.addMetaData(name, value) }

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
                }
            }
        }
        if (removedComponents == 0) {
            throw PatchException("$PATCH_NAME: measurement/session components not found in AndroidManifest.xml")
        }

        // Zalo's jp6 helper calls setCrashlyticsCollectionEnabled(true) at
        // startup, overriding the manifest false flag and any existing true
        // preference from a prior stock install. Force the boolean overload
        // to delegate with Boolean.FALSE so Crashlytics stays disabled.
        val toggle = ZaloCrashlyticsCollectionToggleFingerprint.matchSingle().method
        val implementation = toggle.implementation
            ?: throw PatchException("$PATCH_NAME: FirebaseCrashlytics.setCrashlyticsCollectionEnabled has no implementation")
        val count = implementation.instructions.count()
        if (count == 0) {
            throw PatchException("$PATCH_NAME: FirebaseCrashlytics.setCrashlyticsCollectionEnabled is empty")
        }
        repeat(count) { toggle.removeInstruction(0) }
        toggle.addInstructions(
            0,
            """
                sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                invoke-virtual {p0, p1}, Lcom/google/firebase/crashlytics/FirebaseCrashlytics;->setCrashlyticsCollectionEnabled(Ljava/lang/Boolean;)V
                return-void
            """.trimIndent(),
        )
    }
}
