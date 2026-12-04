package app.yologurt.patches.rsexplorer.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.yologurt.patches.rsexplorer.shared.Constants.COMPATIBILITY_RS_EXPLORER
import org.w3c.dom.Element

/**
 * Firebase's own settings for turning off data collection, read from the manifest.
 */
private val firebaseSettings = mapOf(
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_analytics_collection_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "google_analytics_default_allow_analytics_storage" to "false",
    "google_analytics_default_allow_ad_storage" to "false",
    "google_analytics_default_allow_ad_user_data" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_sessions_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true",
)

/**
 * AppMetrica (Yandex) sends everything through its own service, so it can't send anything
 * with the service turned off.
 */
private val disabledComponents = setOf(
    "io.appmetrica.analytics.internal.AppMetricaService",
    "io.appmetrica.analytics.internal.PreloadInfoContentProvider",
)

private val removedPermissions = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

private const val TIKTOK_SDK = "Lcom/tiktok/TikTokBusinessSdk;"

/**
 * Starts ByteDance's crash and performance monitoring (APM Insight), from the Pangle ad SDK.
 */
internal object ApmMonitorStartFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Lcom/apm/insight/MonitorCrash;", name = "init"),
    )
)

private fun Element.elements(tag: String) = getElementsByTagName(tag).let { list ->
    (0 until list.length).map { list.item(it) as Element }
}

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Turns off Firebase, AppMetrica, TikTok and ByteDance tracking, and removes access to your advertising ID.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RS_EXPLORER)
    category("Other")

    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val application = manifest.elements("application").first()

            manifest.elements("uses-permission")
                .filter { it.getAttribute("android:name") in removedPermissions }
                .forEach { it.parentNode.removeChild(it) }

            (application.elements("service") + application.elements("provider") + application.elements("receiver"))
                .filter { it.getAttribute("android:name") in disabledComponents }
                .forEach { it.setAttribute("android:enabled", "false") }

            val metaData = application.elements("meta-data").filter { it.parentNode == application }
            firebaseSettings.forEach { (name, value) ->
                val element = metaData.firstOrNull { it.getAttribute("android:name") == name }
                    ?: document.createElement("meta-data").also {
                        it.setAttribute("android:name", name)
                        application.appendChild(it)
                    }
                element.removeAttribute("android:resource")
                element.setAttribute("android:value", value)
            }
        }

        // TikTok's SDK never starts, so it never logs or sends events.
        mutableClassDefByOrNull(TIKTOK_SDK)?.methods
            ?.filter { it.name == "initializeSdk" && it.returnType == "V" }
            ?.forEach { it.addInstruction(0, "return-void") }

        // The ByteDance monitor never starts.
        ApmMonitorStartFingerprint.methodOrNull?.addInstruction(0, "return-void")
    }
}
