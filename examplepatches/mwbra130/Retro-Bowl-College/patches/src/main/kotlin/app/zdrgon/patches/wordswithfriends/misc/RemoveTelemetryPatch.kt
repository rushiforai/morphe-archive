package app.zdrgon.patches.wordswithfriends.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.zdrgon.patches.wordswithfriends.shared.Constants.COMPATIBILITY_WORDS_WITH_FRIENDS
import java.util.logging.Logger
import org.w3c.dom.Element

/**
 * Words With Friends 2 — Remove telemetry.
 *
 * Census (verified 2026-11-26 against the exact 64.00.02 XAPK;
 * full detail in the workdir RECON.md):
 *
 *   - AppsFlyer: install attribution and in-app events, plus a
 *     purchase-validation connector. The connector is
 *     function-adjacent (Zynga validates purchases with it), and
 *     AppsFlyer is started from game code, not from a manifest
 *     component — there is no manifest cut that stops AppsFlyer
 *     without risking purchase validation, so it is left running
 *     and documented here rather than silently claimed as cut.
 *   - Google Analytics / Firebase Analytics: the gms
 *     AppMeasurement components (service, receiver, job service)
 *     are the Java measurement pipeline; Firebase Analytics is
 *     additionally deactivated by meta-data below. A native
 *     Firebase C++ analytics lib ships in the arm64 split and is
 *     driven from game code — not reachable from the manifest,
 *     not claimed as cut.
 *   - Bugsnag crash reporting: auto-started by its manifest
 *     content provider; that provider is disabled below. Bugsnag
 *     also has a Unity-side plugin the game can start manually —
 *     not reachable from the manifest, not claimed as cut.
 *   - LiveRamp ATS (identity resolution for ad targeting):
 *     auto-started by LRInitProvider; disabled below. Pointless
 *     once ads are gone, and pure telemetry besides.
 *   - Facebook SDK telemetry: the manifest sets
 *     AutoLogAppEventsEnabled=true and
 *     AdvertiserIDCollectionEnabled=true; both are set to false
 *     below. Facebook login (app function) is untouched.
 *   - Advertising ID: the app holds the Play AD_ID permission
 *     plus the AdServices ad-id, attribution and topics
 *     permissions. All four are removed below — with ads removed,
 *     nothing in the app needs an advertising identifier.
 *   - Google datatransport / CCT: the report-upload trio Firebase
 *     components register with; disabled below.
 *   - SafeDK wraps the Application class itself (ad-mediation
 *     monitoring); it cannot be disabled without replacing the
 *     Application class and is left, documented.
 *   - Firebase Cloud Messaging (your-turn notifications) is app
 *     function and is left fully enabled, as are Zynga's own
 *     account/game servers (api.zynga.com carries gameplay and
 *     first-party analytics on the same host — no clean cut
 *     exists and none is claimed).
 *
 * Every edit is verified as it is applied: a build whose manifest
 * differs fails the patch instead of silently shipping with part
 * of the telemetry still enabled.
 */
@Suppress("unused")
val removeTelemetryPatch = resourcePatch(
    name = "Remove telemetry",
    description = "Turns off Google Analytics and Firebase Analytics collection and Facebook auto-logging, and removes the advertising ID permissions. Some tracking runs inside the game code or through the app's own wrapper and cannot be reached by a patch. Gameplay, account sign-in and turn notifications still work.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WORDS_WITH_FRIENDS)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        val disabledComponents = setOf(

            "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
            "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
            "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",

            "com.google.android.gms.measurement.AppMeasurementService",
            "com.google.android.gms.measurement.AppMeasurementReceiver",
            "com.google.android.gms.measurement.AppMeasurementJobService",

            "com.bugsnag.android.internal.BugsnagContentProvider",

            "com.liveramp.ats.LRInitProvider",
        )

        val removedPermissions = setOf(
            "com.google.android.gms.permission.AD_ID",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
        )

        val metaDataOff = mapOf(
            "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
            "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
            "google_analytics_adid_collection_enabled" to "false",
            "firebase_analytics_collection_deactivated" to "true",
        )

        document("AndroidManifest.xml").use { doc ->
            var disabled = 0
            for (tag in listOf("service", "receiver", "activity", "provider")) {
                val elements = doc.getElementsByTagName(tag)
                for (i in 0 until elements.length) {
                    val el = elements.item(i) as Element
                    if (el.getAttribute("android:name") in disabledComponents) {
                        el.setAttribute("android:enabled", "false")
                        disabled++
                    }
                }
            }
            if (disabled != disabledComponents.size) {
                throw PatchException(
                    "Words With Friends telemetry: disabled $disabled of " +
                        "${disabledComponents.size} reporting components; refusing " +
                        "to ship with the telemetry machinery partly enabled."
                )
            }

            val permissions = doc.getElementsByTagName("uses-permission")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until permissions.length) {
                val el = permissions.item(i) as Element
                if (el.getAttribute("android:name") in removedPermissions) {
                    toRemove.add(el)
                }
            }
            if (toRemove.size != removedPermissions.size) {
                throw PatchException(
                    "Words With Friends telemetry: found ${toRemove.size} of " +
                        "${removedPermissions.size} advertising-ID permissions; " +
                        "refusing to ship with any of them still granted."
                )
            }
            for (el in toRemove) {
                el.parentNode.removeChild(el)
            }

            val applications = doc.getElementsByTagName("application")
            if (applications.length != 1) {
                throw PatchException(
                    "Words With Friends telemetry: expected exactly one " +
                        "<application> element, found ${applications.length}."
                )
            }
            val app = applications.item(0) as Element
            val metaData = app.getElementsByTagName("meta-data")
            val byName = HashMap<String, Element>()
            for (i in 0 until metaData.length) {
                val el = metaData.item(i) as Element
                byName[el.getAttribute("android:name")] = el
            }
            for ((name, value) in metaDataOff) {
                val existing = byName[name]
                if (existing != null) {
                    existing.setAttribute("android:value", value)
                } else {
                    val el = doc.createElement("meta-data")
                    el.setAttribute("android:name", name)
                    el.setAttribute("android:value", value)
                    app.appendChild(el)
                }
            }

            logger.info(
                "Words With Friends telemetry: $disabled reporting components " +
                    "disabled, ${toRemove.size} ad-ID permissions removed, " +
                    "${metaDataOff.size} collection switches set."
            )
        }
    }
}
