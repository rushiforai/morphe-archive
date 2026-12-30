package app.akkay.patches.sai

import app.akkay.patches.shared.Constants.COMPATIBILITY_SAI
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import org.w3c.dom.Element

private val collectionFlags = mapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_data_collection_default_enabled" to "false",
    "firebase_sessions_enabled" to "false"
)

private val trackingPermissions = setOf(
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION"
)

internal val disableTelemetryManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            fun elements(tagName: String): List<Element> {
                val nodes = document.getElementsByTagName(tagName)
                return (0 until nodes.length).map { nodes.item(it) as Element }
            }

            val application = elements("application").first()

            collectionFlags.forEach { (name, value) ->
                val metaData = elements("meta-data").firstOrNull {
                    it.parentNode == application && it.getAttribute("android:name") == name
                } ?: document.createElement("meta-data").also {
                    it.setAttribute("android:name", name)
                    application.appendChild(it)
                }
                metaData.setAttribute("android:value", value)
            }

            listOf("uses-permission", "uses-permission-sdk-23")
                .flatMap(::elements)
                .filter { it.getAttribute("android:name") in trackingPermissions }
                .forEach { it.parentNode.removeChild(it) }

            // Remove OneSignal startup initializer metadata and components.
            elements("meta-data")
                .filter {
                    it.getAttribute("android:name") ==
                        "com.onesignal.core.internal.application.impl.ActivityLifecycleInitializer"
                }
                .forEach { it.parentNode.removeChild(it) }

            listOf("activity", "service", "receiver")
                .flatMap(::elements)
                .filter { it.getAttribute("android:name").startsWith("com.onesignal.") }
                .forEach { it.parentNode.removeChild(it) }
        }
    }
}

@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Disable Telemetry",
    description = "Disables OneSignal, Firebase Analytics, Firebase Crashlytics, Firebase Sessions, and identifier tracking permissions.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SAI)

    dependsOn(disableTelemetryManifestPatch)

    execute {
        OneSignalInitFingerprint.method.returnEarly()
        FirebaseAnalyticsLogEventFingerprint.method.returnEarly()
        CrashlyticsRecordExceptionFingerprint.method.returnEarly()
    }
}
