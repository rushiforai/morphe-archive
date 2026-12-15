package app.zdrgon.patches.mantis.misc

import app.morphe.patcher.patch.resourcePatch
import app.zdrgon.patches.mantis.shared.Constants.COMPATIBILITY_MANTIS
import org.w3c.dom.Element

private val COLLECTION_FLAGS = listOf(
    "firebase_analytics_collection_enabled",
    "google_analytics_adid_collection_enabled",
    "firebase_crashlytics_collection_enabled",
    "google_analytics_default_allow_ad_personalization_signals",
    "google_analytics_default_allow_ad_storage",
    "google_analytics_default_allow_ad_user_data",
    "google_analytics_default_allow_analytics_storage",
)

private val REPORTING_COMPONENTS = setOf(
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.firebase.sessions.SessionLifecycleService",
    "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
)

private val AD_ID_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

@Suppress("unused")
val removeTelemetryPatch = resourcePatch(
    name = "Remove telemetry",
    description = "Stops Firebase analytics and crash reporting and removes the advertising ID permissions. Sign-in, push notifications and the rest of the app keep working.",
    default = true
) {
    compatibleWith(COMPATIBILITY_MANTIS)
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement ?: return@use
            val applications = doc.getElementsByTagName("application")
            if (applications.length == 1) {
                val application = applications.item(0) as Element
                val existing = application.getElementsByTagName("meta-data")
                for (flag in COLLECTION_FLAGS) {
                    var found: Element? = null
                    for (i in 0 until existing.length) {
                        val element = existing.item(i) as Element
                        if (element.getAttribute("android:name") == flag) found = element
                    }
                    val meta = found ?: doc.createElement("meta-data").also { application.appendChild(it) }
                    meta.setAttribute("android:name", flag)
                    meta.setAttribute("android:value", "false")
                }
            }
            val all = doc.getElementsByTagName("*")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until all.length) {
                val element = all.item(i) as Element
                val name = element.getAttribute("android:name")
                if (name in REPORTING_COMPONENTS) element.setAttribute("android:enabled", "false")
                if (element.tagName.startsWith("uses-permission") && name in AD_ID_PERMISSIONS) toRemove += element
            }
            toRemove.forEach { it.parentNode?.removeChild(it) }
        }
    }
}
