// Ported from xob0t/morphe-patches (GPLv3), app/privacy/patches/analytics/DisableFirebaseTelemetryPatch.kt.
package app.privacy.patches.analytics

import app.morphe.patcher.patch.resourcePatch
import app.shared.*
import org.w3c.dom.Element

@Suppress("unused")
val disableFirebaseTelemetryPatch = resourcePatch(
    name = "Disable Firebase telemetry",
    description = "Disables Firebase telemetry collection flags and DataTransport sender entry points.",
    default = false,
) {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.documentElement.childrenNamed("application").single() as Element

            application.disableFirebaseAnalyticsCollection()

            val disabledComponents = application.disableComponentsByName(
                "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
                "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
                "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
                "com.google.firebase.sessions.SessionLifecycleService",
            )

            println(
                "Disable Firebase telemetry: disabled $disabledComponents manifest components.",
            )
        }
    }
}
