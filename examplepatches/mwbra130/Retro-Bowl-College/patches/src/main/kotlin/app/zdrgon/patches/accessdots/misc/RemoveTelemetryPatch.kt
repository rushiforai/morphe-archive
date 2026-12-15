package app.zdrgon.patches.accessdots.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.zdrgon.patches.accessdots.shared.Constants.COMPATIBILITY_ACCESS_DOTS
import java.util.logging.Logger
import org.w3c.dom.Element

/**
 * Access Dots — Remove telemetry.
 *
 * Census (verified 2026-11-26 against the exact AD_4.6_BETA XAPK;
 * full detail in the workdir RECON.md):
 *
 *   The telemetry is all Firebase and all SDK-automatic — app code
 *   makes no direct FirebaseAnalytics.logEvent or Crashlytics calls.
 *   Present: Firebase Analytics, Crashlytics, Sessions
 *   (SessionLifecycleService declared in the manifest), Installations,
 *   RemoteConfig, and the Google datatransport CCT upload plumbing
 *   (backend discovery, job scheduler service, alarm receiver, all
 *   manifest-declared) that Firebase reporting rides on. The manifest
 *   also carries four advertising-ID permissions (GMS AD_ID plus
 *   three AdServices permissions). There is no FCM and no other
 *   analytics SDK (no Sentry / Amplitude / Mixpanel / Adjust /
 *   AppsFlyer); the dev's own install-referrer library reads the
 *   Play referrer through a binding permission, not an identifier
 *   this patch can remove.
 *
 * What this patch cuts — every telemetry surface the manifest
 * controls, same shape as the WTMP / Carista sets:
 *
 * 1. Firebase collection switches the SDKs themselves honor:
 *    firebase_analytics_collection_enabled=false and
 *    firebase_crashlytics_collection_enabled=false meta-data, so
 *    Analytics collects nothing and Crashlytics sends no reports;
 *    plus google_analytics_adid_collection_enabled=false and the
 *    four google_analytics_default_allow_* consent defaults false.
 * 2. The upload machinery is disabled: the Firebase Sessions
 *    lifecycle service and the three Google datatransport
 *    components that carry Firebase reporting out in the background.
 *    (This manifest declares no com.google.android.gms.measurement
 *    components — Analytics here initializes through
 *    FirebaseInitProvider only — so there are none to disable; the
 *    count check below covers exactly the four components present.)
 * 3. All four advertising-ID permissions are removed, so no SDK in
 *    the app can obtain the advertising ID at all.
 *
 * Deliberately left alone, and why:
 * - FirebaseInitProvider, RemoteConfig, Firestore and Auth: the
 *   app's billing library reads its license cache config and the
 *   framework reads its configuration through them; killing Firebase
 *   initialization outright risks exceptions on those paths. With
 *   collection off and the upload machinery disabled, nothing is
 *   reported either way.
 * - The accessibility service and the app's own function generally:
 *   untouched.
 *
 * Every edit is verified as it is applied: a build whose manifest
 * differs fails the patch instead of silently shipping with part
 * of the telemetry still live.
 */
@Suppress("unused")
val removeTelemetryPatch = resourcePatch(
    name = "Remove telemetry",
    description = "Turns off Firebase Analytics and Crashlytics collection and removes the advertising ID permissions. The app itself sends no usage data of its own.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ACCESS_DOTS)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        val collectionFlags = linkedMapOf(
            "firebase_analytics_collection_enabled" to "false",
            "firebase_crashlytics_collection_enabled" to "false",
            "google_analytics_adid_collection_enabled" to "false",
            "google_analytics_default_allow_analytics_storage" to "false",
            "google_analytics_default_allow_ad_storage" to "false",
            "google_analytics_default_allow_ad_user_data" to "false",
            "google_analytics_default_allow_ad_personalization_signals" to "false",
        )
        val disabledComponents = setOf(

            "com.google.firebase.sessions.SessionLifecycleService",

            "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
            "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
            "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
        )
        val adIdPermissions = setOf(
            "com.google.android.gms.permission.AD_ID",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
        )

        document("AndroidManifest.xml").use { doc ->

            val applications = doc.getElementsByTagName("application")
            if (applications.length != 1) {
                throw PatchException("Access Dots telemetry: expected exactly one <application> element, found ${applications.length}.")
            }
            val application = applications.item(0) as Element
            val existing = mutableMapOf<String, Element>()
            val metaData = application.getElementsByTagName("meta-data")
            for (i in 0 until metaData.length) {
                val el = metaData.item(i) as Element
                existing[el.getAttribute("android:name")] = el
            }
            for ((key, value) in collectionFlags) {
                val el = existing[key] ?: doc.createElement("meta-data").also {
                    it.setAttribute("android:name", key)
                    application.appendChild(it)
                }
                el.setAttribute("android:value", value)
            }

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
                    "Access Dots telemetry: disabled $disabled of ${disabledComponents.size} " +
                        "reporting components; refusing to ship with the telemetry " +
                        "machinery partly enabled."
                )
            }

            val toRemove = mutableListOf<Element>()
            val permissions = doc.getElementsByTagName("uses-permission")
            for (i in 0 until permissions.length) {
                val el = permissions.item(i) as Element
                if (el.getAttribute("android:name") in adIdPermissions) toRemove += el
            }
            if (toRemove.size != adIdPermissions.size) {
                throw PatchException(
                    "Access Dots telemetry: found ${toRemove.size} of ${adIdPermissions.size} " +
                        "advertising ID permissions; refusing to ship a partial removal."
                )
            }
            toRemove.forEach { it.parentNode.removeChild(it) }

            logger.info("Access Dots telemetry: collection flags set, $disabled reporting components disabled, ${toRemove.size} AD_ID permissions removed.")
        }
    }
}
