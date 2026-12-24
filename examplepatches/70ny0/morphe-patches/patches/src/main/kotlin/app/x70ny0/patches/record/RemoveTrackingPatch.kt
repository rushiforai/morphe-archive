package app.x70ny0.patches.record

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.APPLICATION
import app.x70ny0.patches.shared.CONTEXT
import app.x70ny0.patches.shared.STRING
import app.x70ny0.patches.shared.manifestPatch
import app.x70ny0.patches.shared.noOp

private const val GEMIUS_EVENT = "Lcom/gemius/sdk/audience/AudienceEvent;"
private const val FLURRY_BUILDER = "Lcom/flurry/android/FlurryAgent\$Builder;"
private const val FLURRY_AGENT = "Lcom/flurry/android/FlurryAgent;"
private const val GA_TRACKER = "Lcom/google/android/gms/analytics/Tracker;"
private const val ACRA = "Lorg/acra/ACRA;"
private const val CORE_CONFIG = "Lorg/acra/config/CoreConfiguration;"
private const val CORE_CONFIG_BUILDER = "Lorg/acra/config/CoreConfigurationBuilder;"
private const val COFINA_ANALYTICS = "Lcom/mobinteg/record/services/Analytics;"

// Legacy Google Analytics and ACRA ship their own components. Removing them and no-opping the SDK
// entry points stops any hit or crash report leaving the device.
private val trackingManifestPatch = manifestPatch(
    remove = setOf(
        "com.google.android.gms.analytics.AnalyticsReceiver",
        "com.google.android.gms.analytics.AnalyticsService",
        "com.google.android.gms.analytics.AnalyticsJobService",
        "org.acra.sender.LegacySenderService",
        "org.acra.sender.JobSenderService",
        "org.acra.attachment.AcraContentProvider",
    ),
)

@Suppress("unused")
val removeTrackingPatch = patch(
    name = "Remove tracking",
    description = "Silences Gemius audience measurement, Flurry, legacy Google Analytics, the " +
        "Cofina analytics beacon and ACRA crash reporting, so none of them is set up or " +
        "contacted.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RECORD)

    dependsOn(trackingManifestPatch)

    execute {
        // Gemius audience measurement: No event is ever sent or flushed.
        noOp(GEMIUS_EVENT, "sendEvent")
        noOp(GEMIUS_EVENT, "flushBuffer", "Z")

        // Flurry: The agent is never built and no session starts, so nothing is logged.
        noOp(FLURRY_BUILDER, "build", CONTEXT, STRING)
        noOp(FLURRY_AGENT, "onStartSession", CONTEXT)

        // Legacy Google Analytics: The tracker sends no hit.
        noOp(GA_TRACKER, "send", "Ljava/util/Map;")

        // Cofina's own HTTP analytics beacon: The private sender does nothing.
        noOp(COFINA_ANALYTICS, "sendAnalytics", CONTEXT, STRING, STRING, STRING)

        // ACRA crash reporting: None of the init overloads starts it.
        noOp(ACRA, "init", APPLICATION)
        noOp(ACRA, "init", APPLICATION, CORE_CONFIG_BUILDER)
        noOp(ACRA, "init", APPLICATION, CORE_CONFIG_BUILDER, "Z")
        noOp(ACRA, "init", APPLICATION, CORE_CONFIG)
        noOp(ACRA, "init", APPLICATION, CORE_CONFIG, "Z")
    }
}
