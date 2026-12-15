package app.leoo0x1.patches.discord.hardening

import app.leoo0x1.patches.discord.shared.Constants.COMPATIBILITY_DISCORD
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/**
 * Firebase Analytics and Google Analytics are present only as library components:
 * Discord's own code never uses them, and nothing starts their upload path at startup.
 * The `datatransport` (CCT) machinery is what uploads their events.
 */
private val ANALYTICS_COMPONENTS = listOf(
    "receiver" to "com.google.android.gms.analytics.AnalyticsReceiver",
    "service" to "com.google.android.gms.analytics.AnalyticsService",
    "service" to "com.google.android.gms.analytics.AnalyticsJobService",
    "service" to "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
    "service" to "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
    "receiver" to "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
)

/**
 * Removes the Google Analytics upload components. They are disabled by default in this
 * build, but the surface stays registered and a library update could arm it.
 */
@Suppress("unused")
val removeGoogleAnalyticsPatch = patch(
    name = "Remove Google Analytics components",
    description = "Removes the Firebase and Google Analytics background services and the " +
        "datatransport upload machinery that ships with them. Push notifications are not " +
        "affected; check the app after applying in case a library expects the component.",
    default = false
) {
    compatibleWith(COMPATIBILITY_DISCORD)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            ANALYTICS_COMPONENTS.forEach { (tag, name) ->
                manifest.elements(tag)
                    .filter { it.attribute("android:name") == name }
                    .toList()
                    .forEach { it.remove() }
            }
        }
    }
}
