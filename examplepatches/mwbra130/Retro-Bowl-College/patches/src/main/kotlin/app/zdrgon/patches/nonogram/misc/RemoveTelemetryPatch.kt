package app.zdrgon.patches.nonogram.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.zdrgon.patches.nonogram.shared.Constants.COMPATIBILITY_NONOGRAM
import java.util.logging.Logger
import org.w3c.dom.Element

/**
 * Nonogram.com — Remove telemetry.
 *
 * Census (verified 2026-11-28 against the exact 5.35.0 arm64 XAPK;
 * full detail in the workdir RECON.md):
 *
 *  - Firebase Analytics + Crashlytics + Sessions — PRESENT as
 *    SDKs (measurement service/receiver/job service, Sessions
 *    lifecycle service and the datatransport CCT upload plumbing
 *    are all in the manifest), but stock already ships
 *    firebase_analytics_collection_enabled=false and
 *    firebase_crashlytics_collection_enabled=false. What stock
 *    leaves ON is google_analytics_adid_collection_enabled=true:
 *    flipped to false here. The three AppMeasurement components,
 *    the Firebase Sessions lifecycle service and the three
 *    datatransport upload components are disabled here, so the
 *    measurement/session pipelines have no background upload
 *    path left.
 *  - Adjust — PRESENT (attribution; app token in the manifest as
 *    com.easybrain.AdjustAppToken). Its one manifest component,
 *    SystemLifecycleContentProvider, is disabled here. Adjust is
 *    also started from game code, so this cuts its lifecycle
 *    plumbing, not a guaranteed full stop — stated in the patch
 *    description.
 *  - Facebook SDK — PRESENT, but stock already ships
 *    AutoInitEnabled=false, AutoLogAppEventsEnabled=false and
 *    AdvertiserIDCollectionEnabled=false; its ads role (Meta
 *    Audience Network) is mediation function behind 'Remove ads',
 *    not telemetry plumbing to cut here.
 *  - Easybrain first-party analytics ("fairfax", api key in the
 *    manifest) and APMInsight (ByteDance crash/APM native libs in
 *    the arm64 split) — PRESENT and left running: fairfax is the
 *    developer's own event pipeline driven from the Unity side
 *    with no manifest surface, and APMInsight has no manifest
 *    components at all. Documented here, not cut, same call as
 *    FreeYourMusic's Hernas.
 *  - Zendesk — support SDK (help center), app function, untouched.
 *    Firebase Messaging — push, untouched.
 *  - Sentry / Amplitude / Mixpanel / Segment / AppsFlyer /
 *    AppMetrica: ABSENT.
 *
 * Every edit is count-checked: a build whose manifest differs
 * fails the patch instead of silently shipping with part of the
 * reporting machinery still enabled.
 */
@Suppress("unused")
val removeTelemetryPatch = resourcePatch(
    name = "Remove telemetry",
    description = "Turns off advertising ID collection and the Firebase measurement and upload services, and stops Adjust from starting. Some trackers start from the game code itself and cannot all be stopped; this removes the collection and upload paths listed here. Push notifications and the help center still work.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NONOGRAM)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        val metaFlips = mapOf(
            "google_analytics_adid_collection_enabled" to ("true" to "false"),
        )

        val componentTargets = setOf(
            "com.google.android.gms.measurement.AppMeasurementService",
            "com.google.android.gms.measurement.AppMeasurementReceiver",
            "com.google.android.gms.measurement.AppMeasurementJobService",
            "com.google.firebase.sessions.SessionLifecycleService",
            "com.adjust.sdk.SystemLifecycleContentProvider",
            "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
            "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
            "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
        )

        document("AndroidManifest.xml").use { doc ->
            var flipped = 0
            val metas = doc.getElementsByTagName("meta-data")
            for (i in 0 until metas.length) {
                val element = metas.item(i) as Element
                val name = element.getAttribute("android:name")
                val flip = metaFlips[name] ?: continue
                val (stock, newValue) = flip
                if (element.getAttribute("android:value") != stock) {
                    throw PatchException(
                        "Nonogram telemetry: meta-data $name is " +
                            "'${element.getAttribute("android:value")}', expected '$stock' " +
                            "(stock 5.35.0); refusing to patch."
                    )
                }
                element.setAttribute("android:value", newValue)
                flipped++
            }
            if (flipped != metaFlips.size) {
                throw PatchException(
                    "Nonogram telemetry: flipped $flipped of ${metaFlips.size} analytics " +
                        "meta-data flags; refusing to ship with analytics partly enabled."
                )
            }

            var disabled = 0
            for (tag in listOf("service", "receiver", "activity", "provider")) {
                val elements = doc.getElementsByTagName(tag)
                for (i in 0 until elements.length) {
                    val element = elements.item(i) as Element
                    if (element.getAttribute("android:name") in componentTargets) {
                        element.setAttribute("android:enabled", "false")
                        disabled++
                    }
                }
            }
            if (disabled != componentTargets.size) {
                throw PatchException(
                    "Nonogram telemetry: disabled $disabled of ${componentTargets.size} " +
                        "measurement/session/Adjust/datatransport components in the manifest; " +
                        "refusing to ship with the reporting plumbing partly enabled."
                )
            }
            logger.info(
                "Nonogram telemetry: ${metaFlips.size} analytics flag flipped, " +
                    "${componentTargets.size} telemetry components disabled in the manifest."
            )
        }
    }
}
