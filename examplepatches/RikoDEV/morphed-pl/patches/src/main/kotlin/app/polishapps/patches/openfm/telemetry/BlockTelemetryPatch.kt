package app.polishapps.patches.openfm.telemetry

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.polishapps.patches.inpost.shared.singleMethod
import app.polishapps.patches.inpost.shared.strings
import app.polishapps.patches.olx.shared.MethodSpec
import app.polishapps.patches.olx.shared.stubReturn
import app.polishapps.patches.olx.shared.stubVoid
import app.polishapps.patches.openfm.shared.enableWebFilter
import app.polishapps.patches.openfm.shared.webFilterPatch
import app.polishapps.patches.shared.Constants.COMPATIBILITY_OPEN_FM
import app.polishapps.patches.shared.prependReturn
import org.w3c.dom.Element

private val manifestFlags = mapOf(
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_analytics_collection_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "delivery_metrics_exported_to_big_query_enabled" to "false",
    "android.webkit.WebView.MetricsOptOut" to "true",
)

/** Firebase's datatransport uploads delivery logs through this backend. */
private const val CCT_BACKEND = "backend:com.google.android.datatransport.cct.CctBackendFactory"

/** Reads app launch data for Sentry before the app runs. */
private const val SENTRY_PROVIDER = "io.sentry.android.core.SentryPerformanceProvider"

private val advertisingPermissions = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
)

private val manifestPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_OPEN_FM)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AndroidManifest.xml has no <application>")

            fun elements(tag: String) = manifest.getElementsByTagName(tag).let { nodes ->
                (0 until nodes.length).map { nodes.item(it) as Element }
            }

            val metaData = elements("meta-data")
            manifestFlags.forEach { (name, value) ->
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

            val sentry = elements("provider").firstOrNull { it.getAttribute("android:name") == SENTRY_PROVIDER }
                ?: throw PatchException("$SENTRY_PROVIDER not found in AndroidManifest.xml")
            sentry.parentNode.removeChild(sentry)

            val permissions = elements("uses-permission")
                .filter { it.getAttribute("android:name") in advertisingPermissions }
            if (permissions.isEmpty()) throw PatchException("No advertising permissions found in AndroidManifest.xml")
            permissions.forEach { it.parentNode.removeChild(it) }
        }
    }
}

private const val SINGULAR = "Lcom/singular/sdk/Singular;"

@Suppress("unused")
val blockTelemetryPatch = bytecodePatch(
    name = "Block telemetry",
    description = "Blocks Singular attribution and analytics, Sentry crash reporting, Firebase Analytics, " +
        "and the web app's trackers (WP statistics, Google Tag Manager and Analytics, Facebook, Gemius, " +
        "Mux and Sentry), and removes the advertising ID permissions. Push notifications keep working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OPEN_FM)

    dependsOn(manifestPatch, webFilterPatch)

    execute {
        enableWebFilter("blockTelemetry")

        // Without init() the SDK has no instance. Every public entry point is stubbed as well, so that
        // nothing is queued or logged.
        stubReturn(SINGULAR, 0, MethodSpec("init"))
        stubReturn(SINGULAR, 0, MethodSpec("event"), MethodSpec("eventJSON"))
        stubReturn(SINGULAR, 0, MethodSpec("revenue"), MethodSpec("customRevenue"), MethodSpec("setGlobalProperty"))
        stubVoid(
            SINGULAR,
            "adRevenue",
            "setCustomUserId",
            "unsetCustomUserId",
            "setDeviceCustomUserId",
            "setFCMDeviceToken",
            "limitDataSharing",
            "onActivityPaused",
            "onActivityResumed",
        )

        // The app starts Sentry itself, from this method of the Application class.
        singleMethod("Sentry start in the Application class") { classDef, method ->
            classDef.type.endsWith("/OpenFMApplication;") &&
                method.returnType == "V" &&
                method.parameterTypes.isEmpty() &&
                method.strings().any { "sentry-openfm" in it }
        }.prependReturn("return-void")
    }
}
