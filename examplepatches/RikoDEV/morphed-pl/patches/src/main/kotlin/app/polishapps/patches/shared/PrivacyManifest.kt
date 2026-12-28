package app.polishapps.patches.shared

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private val manifestFlags = mapOf(
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_analytics_collection_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true",
    "firebase_performance_collection_enabled" to "false",
    "delivery_metrics_exported_to_big_query_enabled" to "false",
    "android.webkit.WebView.MetricsOptOut" to "true",
)

/** Firebase's datatransport uploads delivery logs through this backend. */
private const val CCT_BACKEND = "backend:com.google.android.datatransport.cct.CctBackendFactory"

private val advertisingPermissions = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
)

/** Switches off Firebase collection and the datatransport upload, and removes the advertising permissions. */
internal fun privacyManifestPatch(
    compatibility: Compatibility,
    extraFlags: Map<String, String> = emptyMap(),
) = resourcePatch {
    compatibleWith(compatibility)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AndroidManifest.xml has no <application>")

            fun elements(tag: String) = manifest.getElementsByTagName(tag).let { nodes ->
                (0 until nodes.length).map { nodes.item(it) as Element }
            }

            val metaData = elements("meta-data")
            (manifestFlags + extraFlags).forEach { (name, value) ->
                val element = metaData.firstOrNull { it.getAttribute("android:name") == name && it.parentNode == application }
                    ?: manifest.createElement("meta-data").also { created ->
                        created.setAttribute("android:name", name)
                        application.appendChild(created)
                    }
                element.setAttribute("android:value", value)
            }

            val backend = metaData.firstOrNull { it.getAttribute("android:name") == CCT_BACKEND }
                ?: throw PatchException("$CCT_BACKEND not found in AndroidManifest.xml")
            backend.parentNode.removeChild(backend)

            val permissions = elements("uses-permission")
                .filter { it.getAttribute("android:name") in advertisingPermissions }
            if (permissions.isEmpty()) throw PatchException("No advertising permissions found in AndroidManifest.xml")
            permissions.forEach { it.parentNode.removeChild(it) }
        }
    }
}
