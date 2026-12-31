package me.toidicakhia.patches.tv360smarttv

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.TV360_SMARTTV_COMPATIBILITY
import me.toidicakhia.patches.util.addMetaData

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

private val WORKER_SUCCESS_RESULT = """
    invoke-static {}, Landroidx/work/ListenableWorker${'$'}Result;->success()Landroidx/work/ListenableWorker${'$'}Result;
    move-result-object v0
    return-object v0
""".trimIndent()

/**
 * Firebase reads these flags before the app's Application starts, so they stay
 * effective even for SDK auto-events. Push messaging stays enabled because
 * TV360's NotificationService still needs Firebase Cloud Messaging.
 */
internal val tv360SmartTvAnalyticsManifestPatch = patch {
    execute {
        document(ANDROID_MANIFEST).use { document ->
            document.addMetaData("firebase_data_collection_default_enabled", "false")
            document.addMetaData("firebase_analytics_collection_enabled", "false")
            document.addMetaData("firebase_crashlytics_collection_enabled", "false")
            document.addMetaData("firebase_performance_collection_enabled", "false")
            document.addMetaData("google_analytics_adid_collection_enabled", "false")
            document.addMetaData("google_analytics_ssaid_collection_enabled", "false")
        }
    }
}

/**
 * Stops the app's telemetry upload paths: Firebase Analytics/Crashlytics/
 * Performance collection via manifest flags, TV360's KPI and API-error log
 * WorkManager workers, and the Bitmovin player analytics worker.
 */
@Suppress("unused")
val tv360SmartTvDisableAnalyticsPatch = patch(
    name = "Disable analytics / telemetry",
    description = "Disables Firebase Analytics, Crashlytics and Performance collection, TV360 KPI/API-error log uploads and Bitmovin player analytics while keeping Firebase Cloud Messaging notifications.",
    default = true,
) {
    compatibleWith(TV360_SMARTTV_COMPATIBILITY)
    dependsOn(tv360SmartTvAnalyticsManifestPatch)

    execute {
        KpiLogWorkerFingerprint.matchSingle().method.addInstructions(0, WORKER_SUCCESS_RESULT)
        ApiErrorLogWorkerFingerprint.matchSingle().method.addInstructions(0, WORKER_SUCCESS_RESULT)
        ApiErrorPeriodicLogWorkerFingerprint.matchSingle().method.addInstructions(0, WORKER_SUCCESS_RESULT)
        BitmovinAnalyticsWorkerFingerprint.matchSingle().method.addInstructions(0, WORKER_SUCCESS_RESULT)
    }
}
