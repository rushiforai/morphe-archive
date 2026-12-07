package app.artur9010.patches.eufymake.telemetry

import app.artur9010.patches.eufymake.shared.DartSnapshot
import app.artur9010.patches.shared.Constants.COMPATIBILITY_EUFYMAKE
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element
import org.w3c.dom.Node

/**
 * Collection flags the bundled Firebase SDKs read by themselves. Anker Make already ships most of
 * them disabled; the performance and sessions flags are not, and the rest is re-asserted in case a
 * later build flips one back on.
 */
private val MANIFEST_FLAGS = mapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_performance_collection_enabled" to "false",
    "firebase_performance_logcat_enabled" to "false",
    "firebase_sessions_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_automatic_screen_reporting_enabled" to "false",
)

/**
 * Auto-initialising ShenCe (SensorsData) analytics provider. The SDK is also driven from Dart, so
 * this alone is not enough; the ingestion URLs below cover that side.
 */
private const val SENSORS_DATA_PROVIDER =
    "com.sensorsdata.analytics.android.sdk.data.SensorsDataContentProvider"

/**
 * ShenCe ingestion endpoints, as compiled into `fdm_base/data_center/sensors_analytics_manager.dart`.
 * The SDK is handed one of these as its server URL, so the host is what carries the events.
 */
private val SENSORS_DATA_ENDPOINTS = listOf(
    "https://dts-log.anker.com/sa?project=default",
    "https://dts-log.anker.com/sa?project=production",
    "https://dts-log-eu.anker.com/sa?project=default",
    "https://dts-log-eu.anker.com/sa?project=production",
)

/** Same length as `anker.com`, and a host that cannot resolve. */
private const val DEAD_DOMAIN = "anker.inv"

@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Disables ShenCe (SensorsData) event reporting and the Firebase Analytics, " +
        "Crashlytics, Performance and Sessions collection flags. Push notifications keep " +
        "working; scheduled log uploads to Anker support are left alone.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_EUFYMAKE)

    execute {
        disableManifestCollection()

        DartSnapshot.replaceLiterals(
            appName = "Anker Make",
            version = "5.1.0_9454",
            replacements = SENSORS_DATA_ENDPOINTS.associateWith {
                // Only the host changes; the byte length is preserved for the AOT snapshot.
                it.replace("anker.com", DEAD_DOMAIN)
            },
        )
    }
}

private fun disableManifestCollection() {
    document("AndroidManifest.xml").use { manifest ->
        val application = manifest.getElementsByTagName("application").item(0) as? Element
            ?: throw PatchException("AndroidManifest.xml has no <application>")

        val metaData = application.getElementsByTagName("meta-data")
        val entries = (0 until metaData.length).map { metaData.item(it) as Element }
        MANIFEST_FLAGS.forEach { (name, value) ->
            val entry = entries.firstOrNull { it.getAttribute("android:name") == name }
                ?: manifest.createElement("meta-data").also { created ->
                    created.setAttribute("android:name", name)
                    application.appendChild(created)
                }
            entry.setAttribute("android:value", value)
        }

        val providers = application.getElementsByTagName("provider")
        (0 until providers.length)
            .map { providers.item(it) as Element }
            .firstOrNull { it.getAttribute("android:name") == SENSORS_DATA_PROVIDER }
            ?.let { provider ->
                (provider.parentNode as? Node)?.removeChild(provider)
            }
    }
}
