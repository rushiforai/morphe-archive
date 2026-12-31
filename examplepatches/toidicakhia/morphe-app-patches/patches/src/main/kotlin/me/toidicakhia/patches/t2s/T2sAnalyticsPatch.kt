package me.toidicakhia.patches.t2s

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.T2S_COMPATIBILITY
import me.toidicakhia.patches.util.addMetaData

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

/**
 * The manifest already sets firebase_analytics_collection_enabled and
 * firebase_crashlytics_collection_enabled to false, but the app's own
 * Firebase wrapper re-enables Analytics measurement at runtime. These
 * switches keep Firebase from collecting anything before app code runs.
 */
internal val t2sAnalyticsManifestPatch = patch {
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

@Suppress("unused")
val t2sDisableAnalyticsPatch = patch(
    name = "Disable analytics / telemetry",
    description = "Disables Firebase Analytics event logging and Crashlytics crash reporting.",
    default = true,
) {
    compatibleWith(T2S_COMPATIBILITY)
    dependsOn(t2sAnalyticsManifestPatch)

    execute {
        // Ll/gu1 is the app's Firebase Analytics wrapper: every feature event
        // (selected TTS engine, TTS preferences, screens, purchase actions)
        // ends up in one of these methods before reaching FirebaseAnalytics.
        listOf(
            T2sAnalyticsTtsEngineFingerprint,
            T2sAnalyticsPreferenceFingerprint,
            T2sAnalyticsScreenFingerprint,
            T2sAnalyticsNamedEventFingerprint,
            T2sAnalyticsDispatchEventFingerprint,
        ).forEach { fingerprint -> fingerprint.matchSingle().method.returnEarly() }

        // Once any event has been recorded this observer calls
        // FirebaseAnalytics.setMeasurementEnabled(true), turning collection
        // back on despite the manifest flag, so drop it as well.
        T2sAnalyticsEnableObserverFingerprint.matchSingle().method.returnEarly()

        // Ll/iu1 is the Crashlytics/logger wrapper. Its constructor installs an
        // uncaught-exception handler that writes a "crashing" report and turns
        // Crashlytics collection on. Keep only the superclass constructor call
        // (required by the JVM verifier for constructors) and return before the
        // handler and Crashlytics setup; stub the remaining forwarding methods
        // (they return void and are never needed once collection is off, so the
        // null F field is never dereferenced).
        T2sCrashlyticsInitFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-direct {p0, p1}, Ll/lq6;-><init>(Landroid/content/Context;)V
                return-void
            """.trimIndent(),
        )
        listOf(
            T2sCrashlyticsReportThrowableFingerprint,
            T2sCrashlyticsReportThrowableInternalFingerprint,
            T2sCrashlyticsLogFingerprint,
            T2sCrashlyticsKeyValueFingerprint,
            T2sCrashlyticsCollectionEnabledFingerprint,
        ).forEach { fingerprint -> fingerprint.matchSingle().method.returnEarly() }
    }
}
