package app.akkay.patches.filemanager

import app.akkay.patches.shared.Constants.COMPATIBILITY_FILEMANAGER
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

private val collectionFlags = mapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_data_collection_default_enabled" to "false",
    "firebase_sessions_enabled" to "false"
)

// ACCESS_ADSERVICES_AD_ID and ACCESS_ADSERVICES_TOPICS are kept on purpose: ads stay enabled,
// and the ads SDK was not confirmed to handle those permissions being denied.
private val identifierPermissions = setOf(
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION"
)

// Firebase starts from a content provider, before any app code runs, so the bytecode changes
// alone would not stop collection on the first launch.
internal val disableTelemetryManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            // Copied to a list because the NodeList is live and elements are added and removed below.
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

            // AD_ID is declared under both tag names.
            listOf("uses-permission", "uses-permission-sdk-23")
                .flatMap(::elements)
                .filter { it.getAttribute("android:name") in identifierPermissions }
                .forEach { it.parentNode.removeChild(it) }
        }
    }
}

@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Disable Telemetry",
    description = "Disables Firebase Analytics, Crashlytics, Sessions, Remote Config, usage diagnostics, and identifier tracking permissions.",
    default = true
) {
    compatibleWith(COMPATIBILITY_FILEMANAGER)

    dependsOn(disableTelemetryManifestPatch)

    execute {
        listOf(
            UsageDiagnosticsEnabledFingerprint,
            RemoteConfigSupportedFingerprint,
            ShowDiagnosticsSettingFingerprint
        ).forEach { fingerprint ->
            fingerprint.method.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return v0
                """
            )
        }

        listOf(
            FirebaseAnalyticsInitFingerprint,
            RecordExceptionFingerprint,
            RecordTaggedExceptionFingerprint
        ).forEach { fingerprint ->
            fingerprint.method.addInstructions(0, "return-void")
        }
    }
}
