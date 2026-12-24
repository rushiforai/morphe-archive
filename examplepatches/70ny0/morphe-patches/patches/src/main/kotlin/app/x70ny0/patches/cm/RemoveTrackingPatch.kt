package app.x70ny0.patches.cm

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.APPLICATION
import app.x70ny0.patches.shared.CONTEXT
import app.x70ny0.patches.shared.STRING
import app.x70ny0.patches.shared.manifestPatch
import app.x70ny0.patches.shared.noOp

private const val CHARTBEAT_TRACKER = "Lcom/chartbeat/androidsdk/Tracker;"
private const val GEMIUS_EVENT = "Lcom/gemius/sdk/audience/AudienceEvent;"
private const val COFINA_PLUGIN =
    "Lcom/mobinteg/medialivre/cmjornal/core/analytics/plugins/AnalyticsCofinaPlugin;"
private const val ACRA = "Lorg/acra/ACRA;"

// ACRA ships three components that run its crash sender. Removing them and no-opping init stops
// any crash report leaving the device.
private val trackingManifestPatch = manifestPatch(
    remove = setOf(
        "org.acra.sender.LegacySenderService",
        "org.acra.sender.JobSenderService",
        "org.acra.attachment.AcraContentProvider",
    ),
)

@Suppress("unused")
val removeTrackingPatch = patch(
    name = "Remove tracking",
    description = "Silences Chartbeat, Gemius audience measurement, the Cofina analytics beacon " +
        "and ACRA crash reporting, so none of them is set up or contacted.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CM)

    dependsOn(trackingManifestPatch)

    execute {
        // Chartbeat: The tracker is never set up, so nothing is measured or sent.
        noOp(CHARTBEAT_TRACKER, "setupTracker", STRING, STRING, CONTEXT)

        // Gemius audience measurement: No event is ever sent or flushed.
        noOp(GEMIUS_EVENT, "sendEvent")
        noOp(GEMIUS_EVENT, "flushBuffer", "Z")

        // Cofina's own HTTP analytics beacon: Both trackEvent forms do nothing.
        noOp(COFINA_PLUGIN, "trackEvent", CONTEXT, STRING, STRING, STRING)
        noOp(COFINA_PLUGIN, "trackEvent", CONTEXT, STRING, "Ljava/util/Map;", "Z")

        // ACRA crash reporting: None of the init overloads starts it.
        noOp(ACRA, "init", APPLICATION)
        noOp(ACRA, "init", APPLICATION, "Ljq/i;")
        noOp(ACRA, "init", APPLICATION, "Ljq/i;", "Z")
        noOp(ACRA, "init", APPLICATION, "Ljq/h;")
        noOp(ACRA, "init", APPLICATION, "Ljq/h;", "Z")
    }
}
