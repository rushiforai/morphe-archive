package app.notknownn.patches.youcut

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.xml.ResourceXml
import app.notknownn.patches.youcut.Constants.COMPATIBILITY_YOUCUT

@Suppress("unused")
val youcutTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Disables analytics and crash reporting.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOUCUT)

    execute {
        // fi.1/a.a(Bundle, String)V - every event the app's own pipeline sends (1.730.1226: di/a).
        AnalyticsEventFingerprint.method.addInstructions(0, "return-void")

        // fi.1/a.b(UtAnalyticsException)V - every exception the app's own pipeline reports.
        AnalyticsExceptionFingerprint.method.addInstructions(0, "return-void")

        // instashot/v.a(String, Object[], Object[])V - the second GA4 sink (gg/a.a / gg/a.b / gg/a.d route here; 1.730.1226 had a leading Context parameter).
        SecondaryAnalyticsSinkFingerprint.method.addInstructions(0, "return-void")

        // AppTrack.kt facade - a(...) and b(...). Pure delegates; killing them also stops the
        // Koin resolution of Bh/c on the tracking path. c(...) is a literal-free delegate that
        // cannot be fingerprinted unambiguously, and is covered by the two sink hooks above.
        AppTrackEventFingerprint.method.addInstructions(0, "return-void")
        AppTrackContentFingerprint.method.addInstructions(0, "return-void")

        // GA4 automatic collection (session_start, first_open, screen views) and Crashlytics
        // collection are only reachable through ApplicationInfo.metaData, since
        // FirebaseAnalytics.setAnalyticsCollectionEnabled does not exist in this build. The readers
        // are verified: zzam.d(String) -> metaData.getBoolean for GA4, ve/I.a(Context) ->
        // metaData.getBoolean for Crashlytics.
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.addBooleanMetaData("firebase_analytics_collection_enabled")
            manifest.addBooleanMetaData("firebase_crashlytics_collection_enabled")
        }
    }
}

/**
 * Sets `android:value="false"` on a `<meta-data>` in `<application>`, adding the element if the
 * build does not already declare it. Idempotent, so it composes with any other patch that touches
 * the manifest.
 */
private fun ResourceXml.addBooleanMetaData(name: String) {
    val application = root.children("application").singleOrNull()
        ?: throw PatchException("AndroidManifest.xml has no <application> element")

    val existing = application.children("meta-data")
        .firstOrNull { it.attribute("android:name") == name }

    if (existing != null) {
        existing.setAttribute("android:value", "false")
    } else {
        application.appendChild("meta-data") {
            setAttribute("android:name", name)
            setAttribute("android:value", "false")
        }
    }
}
