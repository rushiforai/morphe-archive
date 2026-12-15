package app.zdrgon.patches.structured.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.zdrgon.patches.structured.shared.Constants.COMPATIBILITY_STRUCTURED
import java.util.logging.Logger
import org.w3c.dom.Element

/**
 * Structured — Remove telemetry.
 *
 * Census (full detail in the workdir RECON.md, re-verified
 * 2026-12-08 against the exact 4.1.0 XAPK — the reporting stack
 * changed since 3.0.8): Sentry (608 classes, auto-started by its
 * two manifest providers), Firebase Analytics (the stock
 * manifest already sets firebase_analytics_collection_enabled to
 * false, but the AppMeasurement service, job service and
 * receiver still run and are enabled), and the Google
 * datatransport upload plumbing both ride on. TelemetryDeck,
 * present in 3.0.8, is GONE in 4.1.0 (zero classes, no provider),
 * so it is no longer in the target list. PostHog (108 classes)
 * is present in code only — no manifest provider or meta-data
 * auto-starts it — and is not intercepted by this patch, the
 * same honest limit the 3.0.8 patch stated for in-code SDK
 * calls.
 *
 * The eight components below are disabled in the manifest. All
 * eight were verified present in this exact manifest. A missing
 * component is a hard failure: a build that changed the
 * manifest must not silently ship with the reporting still
 * enabled.
 *
 * Honest scope: this stops the auto-started reporting and the
 * background upload scheduling. Code that calls an SDK directly
 * is not intercepted (an SDK that was never initialised no-ops),
 * and the app's own account/sync traffic is the product itself
 * and is not touched. Deliberately left alone: FirebaseInitProvider
 * and ComponentDiscoveryService (init plumbing), the Firebase
 * messaging service and receiver (push notifications are the
 * app's function), WorkManager, Room, Glance widget and the
 * app's own notification components, and the PairIP
 * LicenseContentProvider (its check is covered by the
 * "Bypass PairIP license check" patch).
 */
@Suppress("unused")
val removeTelemetryPatch = resourcePatch(
    name = "Remove telemetry",
    description = "Stops the app sending usage reports: the Sentry auto-start providers, the Firebase measurement services and the background upload services are turned off in the app's settings file. Planning, reminders, widgets and all other features still work.",
    default = true
) {
    compatibleWith(COMPATIBILITY_STRUCTURED)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        val targets = setOf(
            "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
            "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
            "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
            "com.google.android.gms.measurement.AppMeasurementService",
            "com.google.android.gms.measurement.AppMeasurementJobService",
            "com.google.android.gms.measurement.AppMeasurementReceiver",
            "io.sentry.android.core.SentryInitProvider",
            "io.sentry.android.core.SentryPerformanceProvider"
        )

        document("AndroidManifest.xml").use { doc ->
            var disabled = 0
            for (tag in listOf("service", "receiver", "activity", "provider")) {
                val elements = doc.getElementsByTagName(tag)
                for (i in 0 until elements.length) {
                    val element = elements.item(i) as Element
                    if (element.getAttribute("android:name") in targets) {
                        element.setAttribute("android:enabled", "false")
                        disabled++
                    }
                }
            }
            if (disabled != targets.size) {
                throw PatchException(
                    "Structured telemetry: disabled $disabled of ${targets.size} reporting " +
                        "components in the manifest; refusing to ship with the reporting " +
                        "partly enabled."
                )
            }
            logger.info("Structured telemetry: all ${targets.size} reporting components disabled in the manifest.")
        }
    }
}
