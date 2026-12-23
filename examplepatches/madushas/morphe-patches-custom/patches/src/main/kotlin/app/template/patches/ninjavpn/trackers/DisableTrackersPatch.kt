package app.template.patches.ninjavpn.trackers

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.ninjavpn.NinjaAnalyticsMeasurementTask
import app.template.patches.ninjavpn.NinjaEventUpload
import app.template.patches.ninjavpn.callsMethod
import app.template.patches.ninjavpn.forceMoveResultAfter
import app.template.patches.ninjavpn.requireUniqueMethod
import app.template.patches.shared.Constants.NINJAVPN_COMPATIBILITY
import app.template.patches.shared.patchLog
import app.template.patches.shared.returnVoid
import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * Telemetry components declared by Ninja VPN 1.4.8:
 * Google Analytics for Firebase (measurement) and its DataTransport uploader.
 */
internal val NINJA_TRACKER_COMPONENTS = listOf(
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
)

/**
 * Documented Firebase collection opt-outs. Firebase core stays initialised because the
 * app constructs `FirebaseAnalytics.getInstance(...)` during Dashboard creation; the
 * measurement upload paths are switched off instead.
 */
internal val NINJA_TRACKER_OPT_OUTS = mapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_data_collection_default_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "google_analytics_automatic_screen_reporting_enabled" to "false",
)

internal const val NINJA_INSTALL_REFERRER_PERMISSION =
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE"

/**
 * Disables telemetry in Ninja VPN 1.4.8.
 *
 * ## What is in the build (recon)
 * The only third-party analytics is **Google Analytics for Firebase** (measurement +
 * DataTransport + Install Referrer). There is no Adjust, AppsFlyer, Facebook, Sentry,
 * Amplitude, PostHog, Mixpanel or Segment SDK. The app additionally has its own event
 * logger, `Lvj;->e(String, String, HashMap)`, which queues events locally and uploads
 * them to the Ninja edge (`w64.g(..., "event", ...)`); it carries crash reports,
 * connect reports and "render" timings.
 *
 * ## What this patch does
 *  - Firebase measurement is forced off (`Ld03;->a()V` passes `false` to
 *    `setMeasurementEnabled`) in addition to the manifest opt-out flags;
 *  - the measurement/DataTransport manifest components are disabled;
 *  - the install-referrer permission is removed (the app also sends the referrer to
 *    its own edge, see the "Disable prompts" patch);
 *  - the app's own `vj.e` event upload is turned into a no-op (local-only diagnostics
 *    are lost too, by design).
 */
@Suppress("unused")
val ninjaDisableTrackersPatch = patch(
    name = "Disable trackers",
    description = "Turns off Google Analytics for Firebase measurement and DataTransport, " +
        "applies the documented Firebase collection opt-outs, removes the install-referrer " +
        "permission and stops Ninja VPN's own event upload. Core Firebase stays initialized.",
    default = true,
) {
    category("Trackers")
    compatibleWith(NINJAVPN_COMPATIBILITY)

    execute {
        NinjaAnalyticsMeasurementTask
            .requireUniqueMethod("d03.a() measurement toggle")
            .forceMoveResultAfter(
                "d03.a() Boolean.booleanValue result",
                callsMethod("Ljava/lang/Boolean;", "booleanValue", "Z"),
                0,
            )

        NinjaEventUpload.requireUniqueMethod("vj.e event upload").returnVoid()

        document("AndroidManifest.xml").use(::applyNinjaTrackerManifest)
        patchLog("Ninja VPN telemetry disabled")
    }
}

/** Manifest cleanup shared with the unit tests (single pass: removing a permission twice is a fail-closed error). */
internal fun applyNinjaTrackerManifest(document: Document) {
    val elements = document.getElementsByTagName("*")
    val disabled = mutableSetOf<String>()
    for (i in 0 until elements.length) {
        val element = elements.item(i) as? Element ?: continue
        val name = element.getAttribute("android:name")
        if (name !in NINJA_TRACKER_COMPONENTS) continue
        element.setAttribute("android:enabled", "false")
        if (element.getAttribute("android:exported").isNotEmpty()) {
            element.setAttribute("android:exported", "false")
        }
        disabled += name
    }
    val missingComponents = NINJA_TRACKER_COMPONENTS.filterNot { it in disabled }
    if (missingComponents.isNotEmpty()) {
        throw PatchException(
            "Disable trackers: telemetry manifest components not found: " +
                missingComponents.joinToString(", "),
        )
    }

    val application = document.getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("Disable trackers: manifest has no application element")
    val metadata = document.getElementsByTagName("meta-data")
    val handled = mutableSetOf<String>()
    for (i in 0 until metadata.length) {
        val element = metadata.item(i) as? Element ?: continue
        val name = element.getAttribute("android:name")
        if (name in NINJA_TRACKER_OPT_OUTS) {
            element.setAttribute("android:value", NINJA_TRACKER_OPT_OUTS.getValue(name))
            handled += name
        }
    }
    for ((name, value) in NINJA_TRACKER_OPT_OUTS) {
        if (name in handled) continue
        val meta = document.createElement("meta-data")
        meta.setAttribute("android:name", name)
        meta.setAttribute("android:value", value)
        application.appendChild(meta)
    }

    var referrerRemoved = false
    val permissions = document.getElementsByTagName("uses-permission")
    for (i in permissions.length - 1 downTo 0) {
        val element = permissions.item(i) as? Element ?: continue
        if (element.getAttribute("android:name") == NINJA_INSTALL_REFERRER_PERMISSION) {
            element.parentNode.removeChild(element)
            referrerRemoved = true
        }
    }
    if (!referrerRemoved) {
        throw PatchException(
            "Disable trackers: $NINJA_INSTALL_REFERRER_PERMISSION not found in the manifest",
        )
    }
}
