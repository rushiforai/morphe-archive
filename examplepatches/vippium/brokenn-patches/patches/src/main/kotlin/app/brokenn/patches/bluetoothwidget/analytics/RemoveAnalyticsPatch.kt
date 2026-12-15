package app.brokenn.patches.bluetoothwidget.analytics

import app.brokenn.patches.bluetoothwidget.shared.Constants.COMPATIBILITY_BLUETOOTH_WIDGET
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private val ANALYTICS_SWITCHES = mapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "google_analytics_automatic_screen_reporting_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
)

private val removeAnalyticsManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.documentElement
                .getElementsByTagName("application").item(0) as? Element
                ?: throw IllegalStateException("Remove Firebase analytics: no <application> in manifest")

            val metaData = application.getElementsByTagName("meta-data")
            val declared = buildMap {
                for (index in 0 until metaData.length) {
                    val meta = metaData.item(index) as? Element ?: continue
                    put(meta.getAttribute("android:name"), meta)
                }
            }

            for ((name, value) in ANALYTICS_SWITCHES) {
                val existing = declared[name]
                if (existing != null) {
                    existing.setAttribute("android:value", value)
                    continue
                }
                val meta = manifest.createElement("meta-data")
                meta.setAttribute("android:name", name)
                meta.setAttribute("android:value", value)
                application.appendChild(meta)
            }
        }
    }
}

@Suppress("unused")
val removeAnalyticsPatch = bytecodePatch(
    name = "Remove Firebase analytics",
    description = "Disables Firebase Analytics and Crashlytics event, screen and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_BLUETOOTH_WIDGET)

    dependsOn(removeAnalyticsManifestPatch)

    execute {
        listOf(
            AnalyticsLogEventFingerprint,
            AnalyticsUserPropertyFingerprint,
            AnalyticsUserIdFingerprint,
            CrashlyticsLogFingerprint,
            CrashlyticsRecordExceptionFingerprint,
            CrashlyticsUserIdFingerprint,
        ).forEach { it.method.addInstructions(0, "return-void") }
    }
}
