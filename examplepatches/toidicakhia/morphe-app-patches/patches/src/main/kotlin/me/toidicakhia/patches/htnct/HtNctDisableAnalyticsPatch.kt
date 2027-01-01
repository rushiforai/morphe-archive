package me.toidicakhia.patches.htnct

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import me.toidicakhia.patches.shared.Constants.HTNCT_COMPATIBILITY
import me.toidicakhia.patches.util.addMetaData

private const val ANDROID_MANIFEST = "AndroidManifest.xml"
private const val LOG_WORKER_TYPE = "Lht/nct/ui/worker/log/MutopiaLogWorker;"
private const val LOG_WORKER_JOB_FIELD = "j"

/**
 * Firebase, Crashlytics, Sessions, Google Analytics and Facebook read these
 * flags during SDK initialization, before the app's own code can turn them
 * off. Leave Firebase Messaging auto-init enabled so notifications still work.
 */
private val analyticsManifestPatch = patch {
    execute {
        document(ANDROID_MANIFEST).use { document ->
            document.addMetaData("firebase_data_collection_default_enabled", "false")
            document.addMetaData("firebase_analytics_collection_enabled", "false")
            document.addMetaData("firebase_crashlytics_collection_enabled", "false")
            document.addMetaData("firebase_performance_collection_enabled", "false")
            document.addMetaData("firebase_sessions_enabled", "false")
            document.addMetaData("google_analytics_adid_collection_enabled", "false")
            document.addMetaData("delivery_metrics_exported_to_big_query_enabled", "false")
            document.addMetaData("com.facebook.sdk.AutoInitEnabled", "false")
            document.addMetaData("com.facebook.sdk.AutoLogAppEventsEnabled", "false")
            document.addMetaData("com.facebook.sdk.AdvertiserIDCollectionEnabled", "false")
        }
    }
}

@Suppress("unused")
val htNctDisableAnalyticsPatch = patch(
    name = "Disable analytics / telemetry",
    description = "Disables the app's log uploader plus Firebase Analytics, Crashlytics, Sessions and Facebook event collection.",
    default = true,
) {
    compatibleWith(HTNCT_COMPATIBILITY)
    dependsOn(analyticsManifestPatch)

    execute {
        // App log batches return before any payload is formatted or uploaded.
        HtNctLogBatchFingerprint.matchSingle().method.returnEarly()

        // xe8.invokeSuspend is shared by many coroutine lambdas, so only the
        // log-upload case can be short-circuited here: it reads
        // MutopiaLogWorker.j before starting the log worker job and enqueuing
        // the upload request. Return Unit at that point instead of returning
        // early from the whole method, which would break the other cases.
        val uploadCoroutine = HtNctLogQueueFingerprint.matchSingle().method
        val uploadStart = uploadCoroutine.indexOfFirstInstructionOrThrow {
            opcode == Opcode.SGET_OBJECT &&
                (this as? ReferenceInstruction)?.reference?.let { ref ->
                    ref is FieldReference &&
                        ref.definingClass == LOG_WORKER_TYPE &&
                        ref.name == LOG_WORKER_JOB_FIELD
                } == true
        }
        uploadCoroutine.addInstructions(
            uploadStart,
            """
                sget-object v0, Ljaf;->a:Ljaf;
                return-object v0
            """.trimIndent(),
        )
    }
}
